package com.evandev.spicedcider.content.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.neoforged.neoforge.event.EventHooks;

public class TreeWithMobsFeature extends Feature<TreeWithMobsConfiguration> {
    public TreeWithMobsFeature() {
        super(TreeWithMobsConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<TreeWithMobsConfiguration> context) {
        TreeWithMobsConfiguration config = context.config();
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!config.feature().value().place(level, context.chunkGenerator(), random, origin)) return false;
        if (random.nextFloat() < config.chance() && level.getBiome(origin).is(config.biomes())) {
            BuiltInRegistries.ENTITY_TYPE.getOptional(config.entity()).ifPresent(type -> spawnGroup(level, random, origin, type, config));
        }
        return true;
    }

    private static void spawnGroup(WorldGenLevel level, RandomSource random, BlockPos origin, EntityType<?> type, TreeWithMobsConfiguration config) {
        int attempts = config.attempts().sample(random);
        int spawned = 0;
        for (int i = 0; i < attempts && spawned < config.maxGroupSize(); i++) {
            double x = origin.getX() + 0.5 + (random.nextDouble() - random.nextDouble()) * config.radius();
            double y = origin.getY() + random.nextInt(3) - 1;
            double z = origin.getZ() + 0.5 + (random.nextDouble() - random.nextDouble()) * config.radius();
            BlockPos pos = BlockPos.containing(x, y, z);
            if (!level.getBlockState(pos.below()).isSolidRender(level, pos.below()) || !level.noCollision(type.getSpawnAABB(x, pos.getY(), z))) continue;
            Entity entity = type.create(level.getLevel());
            if (!(entity instanceof Mob mob)) return;
            mob.moveTo(x, pos.getY(), z, random.nextFloat() * 360.0F, 0.0F);
            EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null);
            if (mob instanceof AgeableMob ageable && random.nextInt(4) == 0) ageable.setBaby(true);
            level.addFreshEntityWithPassengers(mob);
            spawned++;
        }
    }
}
