package com.evandev.spicedcider.compat.slimebiome;

import cc.cassian.slime.api.SlimeColor;
import com.snowdropp.slimebiome.blocks.OozeCoatingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class ColoredOozeCoatingBlock extends OozeCoatingBlock {
    private final SlimeColor color;

    public ColoredOozeCoatingBlock(SlimeColor color, Properties properties) {
        super(properties);
        this.color = color;
    }

    @Override
    public Direction trySpawnSlime(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Direction direction = super.trySpawnSlime(state, level, pos, random);
        if (direction != null) ColoredOozes.colorNewSlimes(level, pos, this.color);
        return direction;
    }
}
