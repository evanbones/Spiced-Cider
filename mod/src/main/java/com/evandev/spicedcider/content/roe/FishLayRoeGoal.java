package com.evandev.spicedcider.content.roe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.LevelReader;

import java.util.EnumSet;

public class FishLayRoeGoal extends MoveToBlockGoal {
    private static final int FLOAT_UP_TICKS = 200;
    private static final double FLOAT_UP_RANGE = 8.0;

    private final PathfinderMob fish;
    private final FishRoes.Roe roe;

    public FishLayRoeGoal(PathfinderMob fish, FishRoes.Roe roe) {
        super(fish, 1.0, 12, 8);
        this.fish = fish;
        this.roe = roe;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return FishBreedingHelper.data(this.fish).pregnant && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return FishBreedingHelper.data(this.fish).pregnant && super.canContinueToUse();
    }

    @Override
    public double acceptedDistance() {
        return 1.6;
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        BlockPos above = pos.above();
        return level.getBlockState(above).isAir() && RoeBlock.canLayAt(level, above, this.roe.species().medium());
    }

    @Override
    public void tick() {
        super.tick();
        boolean floatUp = this.tryTicks > FLOAT_UP_TICKS && this.blockPos.closerToCenterThan(this.fish.position(), FLOAT_UP_RANGE);
        if ((this.isReachedTarget() || floatUp) && this.isValidTarget(this.fish.level(), this.blockPos)) {
            FishBreedingHelper.layRoe(this.fish, this.roe, this.blockPos.above());
        }
    }
}
