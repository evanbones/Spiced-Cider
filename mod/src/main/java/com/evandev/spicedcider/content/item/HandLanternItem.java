package com.evandev.spicedcider.content.item;

import com.evandev.spicedcider.compat.curios.CuriosCompat;
import com.evandev.spicedcider.registry.ModDataComponents;
import com.evandev.spicedcider.registry.ModItems;
import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class HandLanternItem extends Item {
    public HandLanternItem(Properties properties) {
        super(properties);
    }

    public static boolean isLit(ItemStack stack) {
        return stack.is(ModItems.HAND_LANTERN.get()) && stack.getOrDefault(ModDataComponents.LIT.get(), false);
    }

    public static boolean holdsLit(Entity entity) {
        return entity instanceof LivingEntity living && (isLit(living.getMainHandItem()) || isLit(living.getOffhandItem()));
    }

    public static boolean wearsLit(Entity entity) {
        return entity instanceof LivingEntity living && MiningHelmetItem.isLit(living.getItemBySlot(EquipmentSlot.HEAD));
    }

    public static ItemStack beltLantern(Entity entity) {
        return entity instanceof Player player ? CuriosCompat.findEquipped(player, stack -> stack.is(ModItems.HAND_LANTERN.get())) : ItemStack.EMPTY;
    }

    public static boolean beltLit(Entity entity) {
        return isLit(beltLantern(entity));
    }

    public static boolean castsLight(Entity entity) {
        return holdsLit(entity) || wearsLit(entity) || beltLit(entity);
    }

    public static void toggle(Level level, Player player, ItemStack stack, Player except) {
        stack.set(ModDataComponents.LIT.get(), !stack.getOrDefault(ModDataComponents.LIT.get(), false));
        level.playSound(except, player.getX(), player.getY(), player.getZ(), ModSounds.HAND_LANTERN_TOGGLE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        toggle(level, player, stack, player);
        return InteractionResultHolder.consume(stack);
    }
}
