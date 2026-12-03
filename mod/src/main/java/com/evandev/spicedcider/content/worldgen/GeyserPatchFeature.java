package com.evandev.spicedcider.content.worldgen;

import com.evandev.spicedcider.content.block.geyser.GeyserBlock;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public class GeyserPatchFeature extends Feature<GeyserPatchFeature.Config> {

    public GeyserPatchFeature() {
        super(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        Config config = context.config();
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int placed = 0;
        for (int i = 0; i < config.tries; i++) {
            int dx = random.nextInt(config.radius * 2 + 1) - config.radius;
            int dz = random.nextInt(config.radius * 2 + 1) - config.radius;
            if (dx * dx + dz * dz > config.radius * config.radius) continue;
            if (!findFloor(level, config, pos.set(origin.getX() + dx, origin.getY() + 2, origin.getZ() + dz))) continue;
            BlockPos below = pos.below();
            BlockState belowState = level.getBlockState(below);
            if (random.nextFloat() < config.triggerChance && belowState.getFluidState().isEmpty() && belowState.isSolidRender(level, below)) {
                level.setBlock(below, config.trigger, Block.UPDATE_CLIENTS);
            }
            BlockState state = config.state;
            if (state.getBlock() instanceof GeyserBlock geyser) state = geyser.withGeyserState(state, level, pos);
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            placed++;
        }
        return placed > 0;
    }

    private static boolean findFloor(WorldGenLevel level, Config config, BlockPos.MutableBlockPos pos) {
        for (int step = 0; step < 6; step++) {
            if (level.getBlockState(pos).is(config.replaceable) && GeyserBlock.passable(level, pos.above())) return true;
            pos.move(0, -1, 0);
        }
        return false;
    }

    public record Config(BlockState state, BlockState trigger, HolderSet<Block> replaceable, int radius, int tries, float triggerChance) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockState.CODEC.fieldOf("state").forGetter(Config::state),
                BlockState.CODEC.fieldOf("trigger").forGetter(Config::trigger),
                RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("replaceable").forGetter(Config::replaceable),
                Codec.intRange(0, 8).fieldOf("radius").forGetter(Config::radius),
                Codec.intRange(1, 64).fieldOf("tries").forGetter(Config::tries),
                Codec.floatRange(0, 1).fieldOf("trigger_chance").forGetter(Config::triggerChance)
        ).apply(instance, Config::new));
    }
}
