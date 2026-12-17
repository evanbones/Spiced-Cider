package com.evandev.spicedcider.entities.lumberjackdwarf;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

public class ChopTreeGoal extends Goal {
    private static final int SEARCH_COOLDOWN = 60;
    private static final int REST_AFTER_FELLING = 100;
    private static final int SEARCH_HEIGHT = 6;
    private static final int MAX_CANDIDATES = 3;
    private static final int GIVE_UP_TICKS = 400;
    private static final int TRUNK_LOG_CHOPS = 4;
    private static final int MIN_CHOPS = 4;
    private static final int MAX_CHOPS = 24;
    private static final double REACH = 1.9;
    private static final double WALK_SPEED = 0.8;

    private final LumberjackDwarf golem;
    @Nullable
    private BlockPos base;
    private BlockPos stand = BlockPos.ZERO;
    private int nextSearch;
    private int chopsNeeded;
    private int chops;
    private int swingCooldown;
    private int impactIn;
    private int walkingTicks;

    public ChopTreeGoal(LumberjackDwarf golem) {
        this.golem = golem;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!golem.hasAxe() || golem.isLeashed() || golem.tickCount < nextSearch || !(golem.level() instanceof ServerLevel level)) {
            return false;
        }
        nextSearch = golem.tickCount + SEARCH_COOLDOWN + golem.getRandom().nextInt(20);
        for (BlockPos candidate : nearbyTrunks(level)) {
            TreeFelling.Tree tree = TreeFelling.find(level, candidate);
            if (tree == null) {
                continue;
            }
            Path path = pathBeside(level, candidate);
            if (path == null) {
                continue;
            }
            base = candidate;
            stand = path.getTarget();
            chopsNeeded = tree.logsBesideBase() > 0 ? TRUNK_LOG_CHOPS : Mth.clamp(tree.logs(), MIN_CHOPS, MAX_CHOPS);
            golem.getNavigation().moveTo(path, WALK_SPEED);
            return true;
        }
        return false;
    }

    @Nullable
    private Path pathBeside(ServerLevel level, BlockPos trunk) {
        List<BlockPos> sides = new ArrayList<>();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            sides.add(trunk.relative(direction));
        }
        sides.sort(Comparator.comparingDouble(pos -> pos.distToCenterSqr(golem.position())));
        for (BlockPos side : sides) {
            if (!level.getBlockState(side).getCollisionShape(level, side).isEmpty()) {
                continue;
            }
            Path path = golem.getNavigation().createPath(side, 0);
            if (path != null && path.canReach()) {
                return path;
            }
        }
        return null;
    }

    private List<BlockPos> nearbyTrunks(ServerLevel level) {
        BlockPos home = golem.getHome();
        int radius = LumberjackDwarf.HOME_RADIUS;
        BlockPos min = home.offset(-radius, -SEARCH_HEIGHT, -radius);
        BlockPos max = home.offset(radius, SEARCH_HEIGHT, radius);
        List<BlockPos> trunks = new ArrayList<>();
        if (!level.hasChunksAt(min, max)) {
            return trunks;
        }
        BlockPos.MutableBlockPos below = new BlockPos.MutableBlockPos();
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            int dx = pos.getX() - home.getX();
            int dz = pos.getZ() - home.getZ();
            if (dx * dx + dz * dz > radius * radius || !level.getBlockState(pos).is(BlockTags.LOGS)) {
                continue;
            }
            BlockState ground = level.getBlockState(below.setWithOffset(pos, 0, -1, 0));
            if (!ground.is(BlockTags.LOGS) && ground.isSolidRender(level, below)) {
                trunks.add(pos.immutable());
            }
        }
        trunks.sort(Comparator.comparingDouble(pos -> pos.distToCenterSqr(golem.position())));
        return trunks.size() > MAX_CANDIDATES ? trunks.subList(0, MAX_CANDIDATES) : trunks;
    }

    @Override
    public boolean canContinueToUse() {
        return base != null && golem.hasAxe() && !golem.isLeashed() && walkingTicks < GIVE_UP_TICKS
                && golem.level().getBlockState(base).is(BlockTags.LOGS);
    }

    @Override
    public void start() {
        chops = 0;
        swingCooldown = 10;
        impactIn = 0;
        walkingTicks = 0;
    }

    @Override
    public void stop() {
        if (base != null && golem.level() instanceof ServerLevel level) {
            level.destroyBlockProgress(golem.getId(), base, -1);
        }
        base = null;
        golem.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (base == null || !(golem.level() instanceof ServerLevel level)) {
            return;
        }
        Vec3 trunk = Vec3.atBottomCenterOf(base);
        golem.getLookControl().setLookAt(trunk.x, trunk.y + 0.5, trunk.z, 30.0F, 30.0F);
        double dx = trunk.x - golem.getX();
        double dz = trunk.z - golem.getZ();
        if (dx * dx + dz * dz > REACH * REACH || Math.abs(trunk.y - golem.getY()) > 2.0) {
            if (++walkingTicks % 20 == 0 || golem.getNavigation().isDone()) {
                golem.getNavigation().moveTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, WALK_SPEED);
            }
            return;
        }
        golem.getNavigation().stop();
        if (impactIn > 0) {
            if (--impactIn == 0) {
                strike(level);
            }
            return;
        }
        if (--swingCooldown <= 0) {
            golem.startChopAnimation();
            impactIn = LumberjackDwarf.CHOP_IMPACT_TICK;
            swingCooldown = swingInterval(level.getBlockState(base));
        }
    }

    private int swingInterval(BlockState log) {
        float speed = golem.getMainHandItem().getDestroySpeed(log);
        return Mth.clamp(Math.round(44.0F - 2.5F * speed), 18, 40);
    }

    private void strike(ServerLevel level) {
        BlockPos pos = base;
        BlockState log = level.getBlockState(pos);
        SoundType sound = log.getSoundType();
        level.playSound(null, pos, sound.getHitSound(), SoundSource.NEUTRAL, 1.0F, sound.getPitch() * 0.8F);
        Vec3 face = Vec3.atCenterOf(pos).add(golem.position().subtract(Vec3.atBottomCenterOf(pos)).multiply(1.0, 0.0, 1.0).normalize().scale(0.55));
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, log), face.x, face.y, face.z, 8, 0.1, 0.15, 0.1, 0.0);
        chops++;
        if (chops < chopsNeeded) {
            level.destroyBlockProgress(golem.getId(), pos, Math.min(9, chops * 10 / chopsNeeded));
            golem.getMainHandItem().hurtAndBreak(1, golem, EquipmentSlot.MAINHAND);
            return;
        }
        level.destroyBlockProgress(golem.getId(), pos, -1);
        ItemStack axe = golem.getMainHandItem();
        TreeFelling.fell(level, golem, pos, axe);
        base = null;
        nextSearch = golem.tickCount + REST_AFTER_FELLING;
    }
}
