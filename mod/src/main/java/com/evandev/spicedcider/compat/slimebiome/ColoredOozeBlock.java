package com.evandev.spicedcider.compat.slimebiome;

import cc.cassian.slime.api.SlimeColor;
import cc.cassian.slime.registry.SlimeDataComponents;
import com.snowdropp.slimebiome.blocks.OozeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ColoredOozeBlock extends OozeBlock {
    private final SlimeColor color;

    public ColoredOozeBlock(SlimeColor color, Properties properties) {
        super(properties);
        this.color = color;
    }

    @Override
    public Direction trySpawnSlime(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Direction direction = super.trySpawnSlime(state, level, pos, random);
        if (direction != null) ColoredOozes.colorNewSlimes(level, pos, this.color);
        return direction;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextFloat() >= 0.04F || !level.getBlockState(pos.below()).isAir()) return;
        ItemStack slimeball = new ItemStack(Items.SLIME_BALL);
        slimeball.set(SlimeDataComponents.DYED_COLOR, this.color);
        ItemParticleOption particle = new ItemParticleOption(ParticleTypes.ITEM, slimeball);
        int count = random.nextIntBetweenInclusive(1, 3);
        for (int i = 0; i < count; i++) ParticleUtils.spawnParticleOnFace(level, pos, Direction.DOWN, particle, Vec3.ZERO, 0.0);
    }
}
