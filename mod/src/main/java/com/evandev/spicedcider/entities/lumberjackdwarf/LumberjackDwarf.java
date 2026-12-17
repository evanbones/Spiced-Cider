package com.evandev.spicedcider.entities.lumberjackdwarf;

import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import org.jetbrains.annotations.Nullable;

public class LumberjackDwarf extends AbstractGolem {
    public static final int HOME_RADIUS = 16;
    public static final int CHOP_ANIMATION_TICKS = 16;
    public static final int CHOP_IMPACT_TICK = 9;
    private static final byte CHOP_EVENT = 4;
    private static final float LOG_HEAL = 5.0F;

    private static final EntityDataAccessor<BlockState> LOG = SynchedEntityData.defineId(LumberjackDwarf.class, EntityDataSerializers.BLOCK_STATE);

    @Nullable
    private BlockPos home;
    private boolean wasLeashed;
    private int chopAnimationTick;

    public LumberjackDwarf(EntityType<? extends LumberjackDwarf> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 1.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
    }

    public static boolean isAxe(ItemStack stack) {
        return stack.is(ItemTags.AXES) || stack.canPerformAction(ItemAbilities.AXE_DIG);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(2, new ChopTreeGoal(this));
        goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.6));
        goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        startChopAnimation();
        boolean hit = super.doHurtTarget(target);
        if (hit && hasAxe()) {
            getMainHandItem().hurtAndBreak(1, this, EquipmentSlot.MAINHAND);
        }
        return hit;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LOG, Blocks.OAK_LOG.defaultBlockState());
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        if (isLeashed()) {
            wasLeashed = true;
            return;
        }
        if (wasLeashed || home == null) {
            home = blockPosition();
            wasLeashed = false;
        }
        if (!hasRestriction() || !home.equals(getRestrictCenter())) {
            restrictTo(home, HOME_RADIUS);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (chopAnimationTick > 0) {
            chopAnimationTick--;
        }
    }

    public void startChopAnimation() {
        level().broadcastEntityEvent(this, CHOP_EVENT);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == CHOP_EVENT) {
            chopAnimationTick = CHOP_ANIMATION_TICKS;
        } else {
            super.handleEntityEvent(id);
        }
    }

    public float chopProgress(float partialTick) {
        if (chopAnimationTick <= 0) {
            return 0.0F;
        }
        return Mth.clamp(1.0F - (chopAnimationTick - partialTick) / CHOP_ANIMATION_TICKS, 0.0F, 1.0F);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return super.mobInteract(player, hand);
        }
        ItemStack stack = player.getItemInHand(hand);
        boolean client = level().isClientSide;
        if (isAxe(stack)) {
            if (!client) {
                ItemStack old = getMainHandItem();
                setItemSlot(EquipmentSlot.MAINHAND, stack.consumeAndReturn(1, player));
                giveBack(player, old);
                playSound(ModSounds.LUMBERJACK_DWARF_HAPPY.get());
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (stack.isEmpty() && player.isShiftKeyDown() && hasAxe()) {
            if (!client) {
                ItemStack old = getMainHandItem();
                setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                giveBack(player, old);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (stack.is(ItemTags.LOGS) && getHealth() < getMaxHealth()) {
            if (!client) {
                heal(LOG_HEAL);
                playSound(getLog().getSoundType().getPlaceSound());
                playSound(ModSounds.LUMBERJACK_DWARF_HAPPY.get());
                stack.consume(1, player);
            }
            return InteractionResult.sidedSuccess(client);
        }
        return super.mobInteract(player, hand);
    }

    private static void giveBack(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (player.getMainHandItem().isEmpty()) {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        } else {
            player.getInventory().placeItemBackInInventory(stack);
        }
    }

    public boolean hasAxe() {
        return isAxe(getMainHandItem());
    }

    public BlockState getLog() {
        return entityData.get(LOG);
    }

    public void setLog(BlockState log) {
        entityData.set(LOG, log);
    }

    public BlockPos getHome() {
        return home != null ? home : blockPosition();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        spawnAtLocation(getLog().getBlock());
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        ItemStack held = getMainHandItem();
        if (!held.isEmpty()) {
            spawnAtLocation(held);
            setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
    }

    @Override
    protected float getEquipmentDropChance(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND ? 0.0F : super.getEquipmentDropChance(slot);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.LUMBERJACK_DWARF_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.LUMBERJACK_DWARF_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LUMBERJACK_DWARF_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(getLog().getSoundType().getStepSound(), 0.3F, 0.8F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("log", NbtUtils.writeBlockState(getLog()));
        if (home != null) {
            tag.put("home", NbtUtils.writeBlockPos(home));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("log")) {
            BlockState log = NbtUtils.readBlockState(level().holderLookup(Registries.BLOCK), tag.getCompound("log"));
            if (log.is(BlockTags.LOGS)) {
                setLog(log);
            }
        }
        home = NbtUtils.readBlockPos(tag, "home").orElse(null);
    }
}
