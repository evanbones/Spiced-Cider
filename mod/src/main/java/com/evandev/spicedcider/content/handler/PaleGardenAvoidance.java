package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.worldgen.PaleGarden;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.EnumSet;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class PaleGardenAvoidance {
    public static final TagKey<EntityType<?>> IGNORES_AVOIDANCE = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "ignores_pale_garden_avoidance"));

    private static final int CHECK_INTERVAL = 10;
    private static final int EXIT_SEARCH_RADIUS = 12;

    public static boolean enabled() {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.paleGardenMonsterAvoidance, false);
    }

    public static boolean affects(Mob mob) {
        return mob instanceof Enemy
                && !mob.level().isClientSide()
                && enabled()
                && !mob.getType().is(IGNORES_AVOIDANCE)
                && mob.getSpawnType() != MobSpawnType.SPAWNER;
    }

    public static boolean inPaleGarden(Level level, int x, int y, int z) {
        return isPaleGardenQuart(level, QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z));
    }

    public static boolean inPaleGarden(Entity entity) {
        BlockPos pos = entity.blockPosition();
        return inPaleGarden(entity.level(), pos.getX(), pos.getY(), pos.getZ());
    }

    public static boolean isPaleGardenQuart(Level level, int quartX, int quartY, int quartZ) {
        return level.getNoiseBiome(quartX, quartY, quartZ).is(PaleGarden.BIOME);
    }

    private static boolean shouldDropTarget(Mob mob, LivingEntity target) {
        return inPaleGarden(target) || inPaleGarden(mob);
    }

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity target = event.getNewAboutToBeSetTarget();
        if (target == null || !(event.getEntity() instanceof Mob mob) || !affects(mob)) return;
        if (shouldDropTarget(mob, target)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob) || (mob.tickCount + mob.getId()) % CHECK_INTERVAL != 0) return;
        if (!affects(mob)) return;
        LivingEntity target = mob.getTarget();
        boolean hasBrainTarget = mob.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET);
        if (target == null && !hasBrainTarget) return;
        if (target == null) target = mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
        if (target == null || !shouldDropTarget(mob, target)) return;
        mob.setTarget(null);
        if (hasBrainTarget) mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof PathfinderMob mob) || !(mob instanceof Enemy)) return;
        if (mob.goalSelector.getAvailableGoals().stream().anyMatch(goal -> goal.getGoal() instanceof LeavePaleGardenGoal)) return;
        mob.goalSelector.addGoal(0, new LeavePaleGardenGoal(mob));
    }

    private static class LeavePaleGardenGoal extends Goal {
        private static final double SPEED = 1.15;

        private final PathfinderMob mob;
        private Path path;
        private int cooldown;

        LeavePaleGardenGoal(PathfinderMob mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            this.cooldown = reducedTickDelay(20);
            if (this.mob.isPassenger() || this.mob.isLeashed() || !affects(this.mob) || !inPaleGarden(this.mob)) return false;
            BlockPos exit = findExit();
            if (exit == null) return false;
            this.path = this.mob.getNavigation().createPath(exit, 1);
            return this.path != null;
        }

        @Override
        public boolean canContinueToUse() {
            return !this.mob.getNavigation().isDone() && inPaleGarden(this.mob) && affects(this.mob);
        }

        @Override
        public void start() {
            this.mob.getNavigation().moveTo(this.path, SPEED);
        }

        @Override
        public void stop() {
            this.path = null;
        }

        private BlockPos findExit() {
            Level level = this.mob.level();
            BlockPos pos = this.mob.blockPosition();
            int quartX = QuartPos.fromBlock(pos.getX());
            int quartY = QuartPos.fromBlock(pos.getY());
            int quartZ = QuartPos.fromBlock(pos.getZ());
            for (int radius = 1; radius <= EXIT_SEARCH_RADIUS; radius++) {
                BlockPos best = null;
                double bestDistance = Double.MAX_VALUE;
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                        for (int dy = -1; dy <= 1; dy++) {
                            if (isPaleGardenQuart(level, quartX + dx, quartY + dy, quartZ + dz)) continue;
                            BlockPos candidate = new BlockPos(QuartPos.toBlock(quartX + dx) + 2, QuartPos.toBlock(quartY + dy) + 2, QuartPos.toBlock(quartZ + dz) + 2);
                            double distance = candidate.distSqr(pos);
                            if (distance < bestDistance) {
                                bestDistance = distance;
                                best = candidate;
                            }
                        }
                    }
                }
                if (best != null) return best;
            }
            return null;
        }
    }
}
