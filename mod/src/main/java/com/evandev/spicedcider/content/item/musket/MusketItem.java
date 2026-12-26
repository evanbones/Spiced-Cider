package com.evandev.spicedcider.content.item.musket;

import com.evandev.spicedcider.compat.reliablebackpacks.WornBackpackItems;
import com.evandev.spicedcider.registry.ModDataComponents;
import com.evandev.spicedcider.registry.ModItems;
import com.evandev.spicedcider.registry.ModSounds;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MusketItem extends Item {
    public static final int LOADING_STAGES = 3;
    public static final int TICKS_PER_STAGE = 10;
    public static final float BULLET_SPEED = 180.0F;
    public static final float BULLET_STD_DEV = 1.0F;
    public static final float DAMAGE = 16.0F;
    public static final float DAMAGE_PER_POWER_LEVEL = 0.5F;

    public MusketItem(Properties properties) {
        super(properties);
    }

    public static boolean isLoaded(ItemStack stack) {
        return stack.has(ModDataComponents.MUSKET_AMMO.get());
    }

    public static MusketAmmoItem.Type loadedType(ItemStack stack) {
        return stack.get(ModDataComponents.MUSKET_AMMO.get()) instanceof MusketAmmoItem ammo ? ammo.type() : MusketAmmoItem.Type.LEAD;
    }

    public static int getLoadingStage(ItemStack stack) {
        Byte stage = stack.get(ModDataComponents.MUSKET_LOADING_STAGE.get());
        return stage != null ? stage : 0;
    }

    public static void setLoadingStage(ItemStack stack, int stage) {
        if (stage > 0) stack.set(ModDataComponents.MUSKET_LOADING_STAGE.get(), (byte) stage);
        else stack.remove(ModDataComponents.MUSKET_LOADING_STAGE.get());
    }

    public static int reloadDuration(ItemStack stack) {
        return Math.max(0, 1 + LOADING_STAGES - getLoadingStage(stack)) * TICKS_PER_STAGE;
    }

    private static int level(Level level, ItemStack stack, ResourceKey<Enchantment> key) {
        Holder<Enchantment> holder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
        return EnchantmentHelper.getItemEnchantmentLevel(holder, stack);
    }

    public static boolean canUse(LivingEntity entity) {
        if (entity instanceof Player player && player.getAbilities().instabuild) return true;
        return !entity.isEyeInFluid(FluidTags.WATER) && !entity.isEyeInFluid(FluidTags.LAVA);
    }

    protected static boolean freeAmmo(Player player, ItemStack gun) {
        return player.getAbilities().instabuild || level(player.level(), gun, Enchantments.INFINITY) > 0;
    }

    public static ItemStack findAmmo(Player player) {
        ItemStack offhand = player.getOffhandItem();
        if (offhand.is(ModTags.Items.MUSKET_AMMO)) return offhand;
        ItemStack pouched = MusketPouch.selected(player);
        if (!pouched.isEmpty()) return pouched;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModTags.Items.MUSKET_AMMO)) return stack;
        }
        return WornBackpackItems.find(player, ModTags.Items.MUSKET_AMMO);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND || !canUse(player)) return InteractionResultHolder.pass(stack);
        if (isLoaded(stack)) {
            shoot(level, player, stack);
            stack.remove(ModDataComponents.MUSKET_AMMO.get());
            stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            player.releaseUsingItem();
            return InteractionResultHolder.consume(stack);
        }
        if (getLoadingStage(stack) == 0) {
            if (!freeAmmo(player, stack) && ammoFor(player).isEmpty()) return InteractionResultHolder.fail(stack);
            setLoadingStage(stack, 1);
        } else if (getLoadingStage(stack) == LOADING_STAGES) {
            setLoadingStage(stack, LOADING_STAGES + 1);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    protected void shoot(Level level, Player player, ItemStack stack) {
        if (!level.isClientSide) fire((ServerLevel) level, player, stack, Vec3.directionFromRotation(player.getXRot(), player.getYRot()), BULLET_STD_DEV, 1.0F);
        player.playSound(ModSounds.MUSKET_FIRE.get(), 3.5F, 1.0F);
    }

    protected ItemStack ammoFor(Player player) {
        return findAmmo(player);
    }

    protected Item defaultAmmo() {
        return ModItems.LEAD_CARTRIDGE.get();
    }

    protected Item takeAmmo(Player player, ItemStack gun) {
        ItemStack ammo = findAmmo(player);
        Item item = ammo.isEmpty() ? ModItems.LEAD_CARTRIDGE.get() : ammo.getItem();
        if (freeAmmo(player, gun) || ammo.isEmpty()) return item;
        if (!inInventory(player, ammo)) {
            Item pouched = MusketPouch.take(player);
            if (pouched != null) return pouched;
        }
        if (inInventory(player, ammo)) ammo.shrink(1);
        else WornBackpackItems.takeOne(player, ModTags.Items.MUSKET_AMMO);
        return item;
    }

    private static boolean inInventory(Player player, ItemStack ammo) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i) == ammo) return true;
        }
        return false;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int ticksLeft) {
        int usingTicks = getUseDuration(stack, entity) - ticksLeft;
        int previous = getLoadingStage(stack);
        int stage = previous + usingTicks / TICKS_PER_STAGE;
        if (stage < LOADING_STAGES && usingTicks == TICKS_PER_STAGE / 2) entity.playSound(ModSounds.MUSKET_LOAD_0.get(), 0.8F, 1.0F);
        if (usingTicks > 0 && usingTicks % TICKS_PER_STAGE == 0) {
            if (stage < LOADING_STAGES) entity.playSound(ModSounds.MUSKET_LOAD_1.get(), 0.8F, 1.0F);
            else if (stage == LOADING_STAGES) entity.playSound(ModSounds.MUSKET_LOAD_2.get(), 0.8F, 1.0F);
        }
        if (stage <= LOADING_STAGES || isLoaded(stack)) return;
        if (level.isClientSide) {
            ItemStack ammo = entity instanceof Player player ? ammoFor(player) : ItemStack.EMPTY;
            stack.set(ModDataComponents.MUSKET_AMMO.get(), ammo.isEmpty() ? defaultAmmo() : ammo.getItem());
            return;
        }
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), ModSounds.MUSKET_READY.get(), entity.getSoundSource(), 0.8F, 1.0F);
        Item ammo = entity instanceof Player player ? takeAmmo(player, stack) : defaultAmmo();
        stack.set(ModDataComponents.MUSKET_AMMO.get(), ammo);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int ticksLeft) {
        if (isLoaded(stack)) {
            setLoadingStage(stack, 0);
            return;
        }
        int usingTicks = getUseDuration(stack, entity) - ticksLeft;
        int previous = getLoadingStage(stack);
        int stage = previous + usingTicks / TICKS_PER_STAGE;
        setLoadingStage(stack, previous == 1 && stage == 1 ? 0 : stage);
    }

    public static void fire(ServerLevel level, LivingEntity shooter, ItemStack stack, Vec3 direction, float stdDev, float damageScale) {
        Vec3 origin = new Vec3(shooter.getX(), shooter.getEyeY(), shooter.getZ());
        MusketBallEntity ball = new MusketBallEntity(level);
        ball.setOwner(shooter);
        ball.setPos(origin);
        ball.setVelocity(BULLET_SPEED, addSpread(direction, shooter.getRandom(), stdDev));
        ball.setAmmo(loadedType(stack));
        ball.damage = (DAMAGE + DAMAGE_PER_POWER_LEVEL * level(level, stack, Enchantments.POWER)) * damageScale;
        ball.punch = level(level, stack, Enchantments.PUNCH);
        if (level(level, stack, Enchantments.FLAME) > 0) {
            ball.igniteForSeconds(100.0F);
            ball.setSharedFlagOnFire(true);
        }
        level.addFreshEntity(ball);
        smoke(level, shooter, origin, direction);
    }

    protected static void smoke(ServerLevel level, LivingEntity shooter, Vec3 origin, Vec3 direction) {
        Vec3 smoke = origin.add(smokeOffset(shooter));
        RandomSource random = shooter.getRandom();
        for (int i = 0; i < 10; i++) {
            double t = Math.pow(random.nextFloat(), 1.5);
            Vec3 p = smoke.add(direction.scale(1.25 + t)).add(new Vec3(random.nextFloat() - 0.5, random.nextFloat() - 0.5, random.nextFloat() - 0.5).scale(0.1));
            Vec3 v = direction.scale(0.1 * (1.0 - t));
            level.sendParticles(ParticleTypes.POOF, p.x, p.y, p.z, 0, v.x, v.y, v.z, 1.0);
        }
    }

    private static Vec3 smokeOffset(LivingEntity entity) {
        boolean right = entity.getMainArm() == HumanoidArm.RIGHT;
        Vec3 side = Vec3.directionFromRotation(0.0F, entity.getYRot() + (right ? 90 : -90));
        Vec3 down = Vec3.directionFromRotation(entity.getXRot() + 90.0F, entity.getYRot());
        return side.add(down).scale(0.15);
    }

    public static Vec3 addSpread(Vec3 direction, RandomSource random, float stdDev) {
        float error = (float) Math.toRadians(stdDev) * Math.min(4.0F, Math.abs((float) random.nextGaussian()));
        Vec3 n1;
        Vec3 n2;
        if (Math.abs(direction.x) < 1.0E-5 && Math.abs(direction.z) < 1.0E-5) {
            n1 = new Vec3(1.0, 0.0, 0.0);
            n2 = new Vec3(0.0, 0.0, 1.0);
        } else {
            n1 = new Vec3(-direction.z, 0.0, direction.x).normalize();
            n2 = direction.cross(n1);
        }
        float angle = Mth.TWO_PI * random.nextFloat();
        return direction.scale(Mth.cos(error)).add(n1.scale(Mth.sin(error) * Mth.sin(angle))).add(n2.scale(Mth.sin(error) * Mth.cos(angle)));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.CROSSBOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public int getEnchantmentValue() {
        return 14;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }
}
