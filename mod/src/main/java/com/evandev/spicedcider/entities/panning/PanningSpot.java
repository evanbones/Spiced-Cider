package com.evandev.spicedcider.entities.panning;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.panning.PanningSpotVisibility;
import com.evandev.spicedcider.content.item.PanItem;
import com.evandev.spicedcider.registry.ModCriteria;
import com.evandev.spicedcider.registry.ModParticleTypes;
import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class PanningSpot extends Entity {
    public static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "gameplay/panning"));
    public static final double REACH = 6.0;
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(PanningSpot.class, EntityDataSerializers.INT);
    private static final int LIFETIME = 1200;
    private static final int FADE_TICKS = 200;
    private static final float SPARKLE_CHANCE = 0.2F;
    private static final int SHIMMER_CHANCE = 80;

    public PanningSpot(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(AGE, 0);
    }

    private int age() {
        return this.entityData.get(AGE);
    }

    @Override
    public void tick() {
        super.tick();
        Level level = this.level();
        if (!level.isClientSide()) {
            if (!this.beingPanned()) this.entityData.set(AGE, this.age() + 1);
            if (this.age() >= LIFETIME || !isOpenWater(level, this.blockPosition().below())) {
                this.fizzle();
                this.discard();
            }
            return;
        }
        if (!PanningSpotVisibility.visible()) return;
        float fade = Math.max(0.1F, Math.min(1.0F, (float) (LIFETIME - this.age()) / FADE_TICKS));
        if (this.random.nextFloat() < SPARKLE_CHANCE * fade) {
            level.addParticle(ModParticleTypes.PANNING_SPARKLE.get(), this.getX() + (this.random.nextDouble() - 0.5) * 0.9, this.getY() + 0.02,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.9, 0.0, 0.01, 0.0);
        }
        if (this.random.nextFloat() * SHIMMER_CHANCE < fade) {
            level.playLocalSound(this.getX(), this.getY(), this.getZ(), ModSounds.PANNING_SPOT_SHIMMER.get(), SoundSource.AMBIENT,
                    0.5F, 0.9F + this.random.nextFloat() * 0.3F, false);
        }
    }

    public static boolean isOpenWater(Level level, BlockPos pos) {
        return level.getFluidState(pos).isSourceOfType(Fluids.WATER) && level.getFluidState(pos.above()).isEmpty();
    }

    private boolean beingPanned() {
        for (Player player : this.level().players()) {
            if (PanItem.isPanning(player, this)) return true;
        }
        return false;
    }

    private void fizzle() {
        if (!(this.level() instanceof ServerLevel server)) return;
        server.sendParticles(ParticleTypes.BUBBLE_POP, this.getX(), this.getY() + 0.05, this.getZ(), 8, 0.3, 0.02, 0.3, 0.02);
        server.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.AMBIENT, 0.6F, 1.2F + this.random.nextFloat() * 0.3F);
    }

    @Override
    public boolean isPickable() {
        return !this.level().isClientSide() || PanningSpotVisibility.visible();
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public @NotNull InteractionResult interact(Player player, @NotNull InteractionHand hand) {
        if (hand == InteractionHand.OFF_HAND) return InteractionResult.PASS;
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof PanItem)) {
            if (!player.level().isClientSide()) {
                player.displayClientMessage(Component.translatable("message.spicedcider.panning_spot.need_pan").withStyle(ChatFormatting.GOLD), true);
            }
            return InteractionResult.PASS;
        }
        player.startUsingItem(hand);
        PanItem.startPanning(player, this);
        return InteractionResult.sidedSuccess(player.level().isClientSide());
    }

    public void pan(Player player, ItemStack pan, InteractionHand hand) {
        if (!(this.level() instanceof ServerLevel server)) return;
        pan.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        LootParams params = new LootParams.Builder(server)
                .withParameter(LootContextParams.ORIGIN, this.position())
                .withParameter(LootContextParams.TOOL, pan)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                .withLuck(player.getLuck())
                .create(LootContextParamSets.FISHING);
        List<ItemStack> drops = server.getServer().reloadableRegistries().getLootTable(LOOT).getRandomItems(params);
        server.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.1, this.getZ(), 24, 0.3, 0.05, 0.3, 0.1);
        server.sendParticles(ParticleTypes.BUBBLE_POP, this.getX(), this.getY() + 0.1, this.getZ(), 8, 0.25, 0.02, 0.25, 0.02);
        server.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 0.5F, 1.2F + this.random.nextFloat() * 0.2F);
        if (!drops.isEmpty() && player instanceof ServerPlayer serverPlayer) ModCriteria.PANNED.get().trigger(serverPlayer);
        for (ItemStack drop : drops) {
            if (!player.getInventory().add(drop)) player.drop(drop, false);
        }
        this.discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(AGE, tag.getInt("Age"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Age", this.age());
    }
}
