package com.evandev.spicedcider.content.roe;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class RoeBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = box(0.0, 0.0, 0.0, 16.0, 1.5, 16.0);
    private static final int MIN_HATCH_TICKS = 3600;
    private static final int MAX_HATCH_TICKS = 12000;

    private final FishRoes.Species species;

    public RoeBlock(FishRoes.Species species, Properties properties) {
        super(properties);
        this.species = species;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return null;
    }

    public FishRoes.Species species() {
        return this.species;
    }

    public RoeMedium medium() {
        return this.species.medium();
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canLayAt(level, pos, this.medium());
    }

    public static boolean canLayAt(LevelReader level, BlockPos pos, RoeMedium medium) {
        FluidState below = level.getFluidState(pos.below());
        return below.isSource() && medium.matches(below) && level.getFluidState(pos).isEmpty();
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!oldState.is(this)) {
            level.scheduleTick(pos, this, Mth.nextInt(level.getRandom(), MIN_HATCH_TICKS, MAX_HATCH_TICKS));
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return !this.canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!this.canSurvive(state, level, pos)) {
            level.destroyBlock(pos, false);
            return;
        }
        CompoundTag parent = level.getBlockEntity(pos) instanceof RoeBlockEntity roe ? roe.parent() : null;
        level.destroyBlock(pos, false);
        level.playSound(null, pos, SoundEvents.FROGSPAWN_HATCH, SoundSource.BLOCKS, 1.0F, 1.0F);
        this.hatch(level, pos, random, parent);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity.getType() == EntityType.FALLING_BLOCK) {
            level.destroyBlock(pos, false);
        }
    }

    private void hatch(ServerLevel level, BlockPos pos, RandomSource random, @Nullable CompoundTag parent) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(this.species.fish()).orElse(null);
        if (type == null) return;
        int count = this.species.large() ? Mth.nextInt(random, 1, 2) : Mth.nextInt(random, 2, 4);
        double half = type.getWidth() / 2.0;
        for (int i = 0; i < count; i++) {
            if (!(type.create(level) instanceof Mob fish)) return;
            double x = pos.getX() + Mth.clamp(random.nextDouble(), half, 1.0 - half);
            double z = pos.getZ() + Mth.clamp(random.nextDouble(), half, 1.0 - half);
            fish.moveTo(x, pos.getY() - 0.5, z, random.nextInt(360), 0.0F);
            fish.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.BREEDING, null);
            if (parent != null && fish instanceof Bucketable bucketable) {
                bucketable.loadFromBucketTag(parent.copy());
            }
            fish.setPersistenceRequired();
            level.addFreshEntityWithPassengers(fish);
        }
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RoeBlockEntity(pos, state);
    }
}
