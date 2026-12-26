package com.evandev.spicedcider.compat.amendments;

import com.evandev.spicedcider.compat.reliablebackpacks.WornBackpackItems;
import com.evandev.spicedcider.content.item.musket.MusketItem;
import com.evandev.spicedcider.registry.ModDataComponents;
import com.evandev.spicedcider.registry.ModTags;
import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class HandcannonItem extends MusketItem {
    private static final ResourceLocation CANNON_FIRE = ResourceLocation.fromNamespaceAndPath("supplementaries", "block.cannon.fire");
    private static final double SPEED = 1.4;
    private static final double RECOIL = 0.4;
    private static final double MUZZLE = 1.2;
    private static final int COOLDOWN = 30;

    public HandcannonItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void shoot(Level level, Player player, ItemStack stack) {
        Vec3 direction = Vec3.directionFromRotation(player.getXRot(), player.getYRot());
        if (level instanceof ServerLevel server) {
            Item ammo = stack.get(ModDataComponents.MUSKET_AMMO.get());
            HandcannonCharge ball = new HandcannonCharge(level, player);
            ball.setItem(new ItemStack(ammo == null ? defaultAmmo() : ammo));
            Vec3 eye = player.getEyePosition();
            Vec3 muzzle = muzzle(level, player, eye, direction);
            ball.setPos(muzzle.x, muzzle.y - ball.getBbHeight() / 2.0, muzzle.z);
            ball.setDeltaMovement(direction.scale(SPEED));
            server.addFreshEntity(ball);
            smoke(server, player, eye, direction);
        }
        player.playSound(fireSound(), 2.0F, 1.3F);
        player.push(direction.scale(-RECOIL));
        player.getCooldowns().addCooldown(this, COOLDOWN);
    }

    private static SoundEvent fireSound() {
        return BuiltInRegistries.SOUND_EVENT.getOptional(CANNON_FIRE).orElseGet(ModSounds.MUSKET_FIRE);
    }

    public static boolean isOwnBlast(DamageSource source, Entity target) {
        return source.getDirectEntity() instanceof HandcannonCharge && source.getEntity() == target;
    }

    private static Vec3 muzzle(Level level, Player player, Vec3 eye, Vec3 direction) {
        Vec3 end = eye.add(direction.scale(MUZZLE));
        HitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.MISS ? end : hit.getLocation().subtract(direction.scale(0.4));
    }

    @Override
    protected ItemStack ammoFor(Player player) {
        ItemStack carried = carried(player);
        return carried.isEmpty() ? WornBackpackItems.find(player, ModTags.Items.HANDCANNON_AMMO) : carried;
    }

    private static ItemStack carried(Player player) {
        if (player.getOffhandItem().is(ModTags.Items.HANDCANNON_AMMO)) return player.getOffhandItem();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModTags.Items.HANDCANNON_AMMO)) return stack;
        }
        return ItemStack.EMPTY;
    }

    @Override
    protected Item defaultAmmo() {
        return Items.FIRE_CHARGE;
    }

    @Override
    protected Item takeAmmo(Player player, ItemStack gun) {
        ItemStack ammo = ammoFor(player);
        if (ammo.isEmpty()) return defaultAmmo();
        Item item = ammo.getItem();
        if (freeAmmo(player, gun)) return item;
        ItemStack carried = carried(player);
        if (carried.isEmpty()) WornBackpackItems.takeOne(player, ModTags.Items.HANDCANNON_AMMO);
        else carried.shrink(1);
        return item;
    }
}
