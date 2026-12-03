package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.worldgen.PaleGarden;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class PaleGardenAvoidance {
    public static final TagKey<EntityType<?>> IGNORES_AVOIDANCE = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "ignores_pale_garden_avoidance"));

    private static final int CHECK_INTERVAL = 10;
    private static final int EXIT_SEARCH_RADIUS = 16;
    private static final int EXIT_SEARCH_HEIGHT = 3;
    private static final int MAX_EXIT_CANDIDATES = 24;
    private static final int MAX_PATH_ATTEMPTS = 6;
    private static final double MIN_PARTIAL_GAIN = 4.0;
    private static final int EXIT_CLEARANCE = 1;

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
            this.path = findExitPath();
            if (this.path == null) {
                this.cooldown = reducedTickDelay(100);
                return false;
            }
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return !this.mob.getNavigation().isDone() && affects(this.mob);
        }

        @Override
        public void stop() {
            this.path = null;
        }

        @Override
        public void start() {
            this.mob.getNavigation().moveTo(this.path, SPEED);
        }


        private Path findExitPath() {
            Level level = this.mob.level();
            BlockPos pos = this.mob.blockPosition();
            int quartX = QuartPos.fromBlock(pos.getX());
            int quartY = QuartPos.fromBlock(pos.getY());
            int quartZ = QuartPos.fromBlock(pos.getZ());
            List<long[]> ring = new ArrayList<>();
            int attempts = 0;
            Path partial = null;
            double partialGain = MIN_PARTIAL_GAIN;
            for (int radius = 1; radius <= EXIT_SEARCH_RADIUS; radius++) {
                ring.clear();
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                        for (int dy = -EXIT_SEARCH_HEIGHT; dy <= EXIT_SEARCH_HEIGHT; dy++) {
                            int qx = quartX + dx, qy = quartY + dy, qz = quartZ + dz;
                            if (!level.hasChunk(QuartPos.toSection(qx), QuartPos.toSection(qz))) continue;
                            if (isPaleGardenQuart(level, qx, qy, qz) || nearPaleGarden(level, qx, qy, qz)) continue;
                            ring.add(new long[]{(long) dx * dx + (long) dy * dy * 4 + (long) dz * dz, qx, qy, qz});
                        }
                    }
                }
                ring.sort(Comparator.comparingLong(entry -> entry[0]));
                int checked = 0;
                for (long[] entry : ring) {
                    BlockPos standable = standableIn(level, (int) entry[1], (int) entry[2], (int) entry[3]);
                    if (standable != null) {
                        Path candidate = this.mob.getNavigation().createPath(standable, 0);
                        if (candidate != null && candidate.canReach()) return candidate;
                        if (candidate != null && candidate.getEndNode() != null) {
                            double gain = Math.sqrt(pos.distSqr(standable)) - Math.sqrt(candidate.getEndNode().asBlockPos().distSqr(standable));
                            if (gain > partialGain) {
                                partialGain = gain;
                                partial = candidate;
                            }
                        }
                        if (++attempts >= MAX_PATH_ATTEMPTS) return partial;
                    }
                    if (++checked >= MAX_EXIT_CANDIDATES) break;
                }
            }
            return partial;
        }

        private static boolean nearPaleGarden(Level level, int quartX, int quartY, int quartZ) {
            for (int dx = -EXIT_CLEARANCE; dx <= EXIT_CLEARANCE; dx++) {
                for (int dz = -EXIT_CLEARANCE; dz <= EXIT_CLEARANCE; dz++) {
                    if ((dx != 0 || dz != 0) && isPaleGardenQuart(level, quartX + dx, quartY, quartZ + dz)) return true;
                }
            }
            return false;
        }

        private BlockPos standableIn(Level level, int quartX, int quartY, int quartZ) {
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            int baseX = QuartPos.toBlock(quartX), baseY = QuartPos.toBlock(quartY), baseZ = QuartPos.toBlock(quartZ);
            for (int y = baseY; y < baseY + 4; y++) {
                for (int x = baseX; x < baseX + 4; x++) {
                    for (int z = baseZ; z < baseZ + 4; z++) {
                        cursor.set(x, y - 1, z);
                        if (!level.getBlockState(cursor).isFaceSturdy(level, cursor, Direction.UP)) continue;
                        cursor.set(x, y, z);
                        if (!level.getBlockState(cursor).getCollisionShape(level, cursor).isEmpty() || !level.getFluidState(cursor).isEmpty()) continue;
                        cursor.set(x, y + 1, z);
                        if (!level.getBlockState(cursor).getCollisionShape(level, cursor).isEmpty()) continue;
                        return new BlockPos(x, y, z);
                    }
                }
            }
            return null;
        }
    }
}
