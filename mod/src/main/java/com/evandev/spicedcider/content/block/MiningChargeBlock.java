package com.evandev.spicedcider.content.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MiningChargeBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public static final int FUSE = 80;
    public static final int DEPTH = 14;
    public static final int MAX_DEPTH = 28;
    public static final double BUDGET = 90.0;
    public static final double AIR_COST = 0.3;
    public static final double START_RADIUS = 1.3;
    public static final double END_RADIUS = 4.6;
    public static final float MAX_RESISTANCE = 64.0F;
    public static final float MAX_DAMAGE = 44.0F;
    public static final float VISUAL_POWER = 6.0F;

    private static final ExplosionDamageCalculator CALCULATOR = new ExplosionDamageCalculator();
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        SHAPES.put(Direction.NORTH, Block.box(3, 3, 0, 13, 13, 6));
        SHAPES.put(Direction.SOUTH, Block.box(3, 3, 10, 13, 13, 16));
        SHAPES.put(Direction.WEST, Block.box(0, 3, 3, 6, 13, 13));
        SHAPES.put(Direction.EAST, Block.box(10, 3, 3, 16, 13, 13));
        SHAPES.put(Direction.DOWN, Block.box(3, 0, 3, 13, 6, 13));
        SHAPES.put(Direction.UP, Block.box(3, 10, 3, 13, 16, 13));
    }

    public MiningChargeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public void onCaughtFire(BlockState state, Level level, BlockPos pos, @Nullable Direction face, @Nullable LivingEntity igniter) {
        ignite(state, level, pos, igniter, FUSE);
    }

    private void ignite(BlockState state, Level level, BlockPos pos, @Nullable Entity igniter, int fuse) {
        if (level.isClientSide || state.getValue(LIT)) return;
        level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
        level.scheduleTick(pos, this, fuse);
        level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 0.8F);
        level.gameEvent(igniter, GameEvent.PRIME_FUSE, pos);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (oldState.is(this)) return;
        if (state.getValue(LIT)) {
            level.scheduleTick(pos, this, FUSE);
        } else if (level.hasNeighborSignal(pos)) {
            ignite(state, level, pos, null, FUSE);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level.hasNeighborSignal(pos)) {
            ignite(state, level, pos, null, FUSE);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.FLINT_AND_STEEL) && !stack.is(Items.FIRE_CHARGE) || state.getValue(LIT)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        ignite(state, level, pos, player, FUSE);
        if (stack.is(Items.FLINT_AND_STEEL)) {
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        } else {
            stack.consume(1, player);
        }
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (!level.isClientSide && projectile.isOnFire() && projectile.mayInteract(level, hit.getBlockPos())) {
            ignite(state, level, hit.getBlockPos(), projectile.getOwner(), FUSE);
        }
    }

    @Override
    public boolean dropFromExplosion(Explosion explosion) {
        return false;
    }

    @Override
    public void onBlockExploded(BlockState state, Level level, BlockPos pos, Explosion explosion) {
        if (state.getValue(LIT)) return;
        ignite(state, level, pos, explosion.getIndirectSourceEntity(), 10 + level.random.nextInt(20));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        Direction out = state.getValue(FACING).getOpposite();
        double x = pos.getX() + 0.5 + out.getStepX() * 0.1;
        double y = pos.getY() + 0.5 + out.getStepY() * 0.1;
        double z = pos.getZ() + 0.5 + out.getStepZ() * 0.1;
        level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.02, 0.0);
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0.0, 0.01, 0.0);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        level.removeBlock(pos, false);
        detonate(level, pos, state.getValue(FACING));
    }

    public static void detonate(ServerLevel level, BlockPos origin, Direction facing) {
        Vec3 center = Vec3.atCenterOf(origin);
        Explosion explosion = new Explosion(level, null, null, CALCULATOR, center.x, center.y, center.z, 4.0F, false,
                Explosion.BlockInteraction.DESTROY, ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE);
        if (EventHooks.onExplosionStart(level, explosion)) return;

        explosion.getToBlow().addAll(coneBlocks(level, explosion, origin, facing));

        Vec3 dir = Vec3.atLowerCornerOf(facing.getNormal());
        AABB area = new AABB(center, center.add(dir.scale(DEPTH + 1))).inflate(END_RADIUS + 1);
        List<Entity> entities = new ArrayList<>(level.getEntities(null, area));
        EventHooks.onExplosionDetonate(level, explosion, entities, (DEPTH + 1) * 2.0);

        DamageSource source = level.damageSources().explosion(explosion);
        Map<ServerPlayer, Vec3> knockback = new HashMap<>();
        for (Entity entity : entities) {
            if (entity.ignoreExplosion(explosion)) continue;
            Vec3 offset = entity.getBoundingBox().getCenter().subtract(center);
            double along = offset.dot(dir);
            double across = offset.subtract(dir.scale(along)).length();
            if (along < -1.5 || along > DEPTH + 1 || across > radiusAt(Math.max(along, 0)) + 1) continue;
            double impact = along < 0 ? 0.3 : 1.0 - along / (DEPTH + 1);
            entity.hurt(source, (float) (MAX_DAMAGE * impact + 1));
            Vec3 push = dir.scale(impact * 2.0);
            if (entity instanceof ServerPlayer player) {
                if (player.isSpectator() || player.isCreative() && player.getAbilities().flying) continue;
                knockback.put(player, push);
            } else {
                entity.hurtMarked = true;
            }
            entity.setDeltaMovement(entity.getDeltaMovement().add(push));
        }

        explosion.finalizeExplosion(false);

        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(center) < 4096.0) {
                player.connection.send(new ClientboundExplodePacket(center.x, center.y, center.z, VISUAL_POWER, List.of(), knockback.get(player),
                        Explosion.BlockInteraction.DESTROY, ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE));
            }
        }
        for (int d = 2; d <= DEPTH; d += 2) {
            Vec3 p = center.add(dir.scale(d));
            double spread = radiusAt(d) * 0.5;
            level.sendParticles(ParticleTypes.EXPLOSION, p.x, p.y, p.z, 3, spread, spread, spread, 0);
        }
    }

    private static double radiusAt(double depth) {
        return START_RADIUS + (END_RADIUS - START_RADIUS) * Math.min(depth, DEPTH) / DEPTH;
    }

    private static List<BlockPos> coneBlocks(ServerLevel level, Explosion explosion, BlockPos origin, Direction facing) {
        Map<BlockPos, Float> resistances = new HashMap<>();
        List<BlockPos> result = new ArrayList<>();
        Vec3 center = Vec3.atCenterOf(origin);
        int reach = (int) Math.ceil(END_RADIUS);
        RandomSource random = level.random;

        for (int d = 1; d <= MAX_DEPTH; d++) {
            double radius = radiusAt(d);
            boolean any = false;
            for (int a = -reach; a <= reach; a++) {
                for (int b = -reach; b <= reach; b++) {
                    double jitter = random.nextDouble() * 0.6 - 0.3;
                    if (a * a + b * b > (radius + jitter) * (radius + jitter)) continue;
                    BlockPos pos = offset(origin, facing, d, a, b);
                    if (!level.isInWorldBounds(pos)) continue;
                    double budget = BUDGET * (0.85 + random.nextDouble() * 0.3);
                    double cost = lineCost(level, explosion, center, Vec3.atCenterOf(pos), origin, budget, resistances);
                    if (cost > budget) continue;
                    any = true;
                    if (!level.getBlockState(pos).isAir()) result.add(pos);
                }
            }
            if (!any) break;
        }
        return result;
    }

    private static BlockPos offset(BlockPos origin, Direction facing, int depth, int a, int b) {
        BlockPos base = origin.relative(facing, depth);
        return switch (facing.getAxis()) {
            case X -> base.offset(0, b, a);
            case Y -> base.offset(a, 0, b);
            case Z -> base.offset(a, b, 0);
        };
    }

    private static float resistance(ServerLevel level, Explosion explosion, BlockPos pos, Map<BlockPos, Float> cache) {
        return cache.computeIfAbsent(pos, p -> {
            BlockState state = level.getBlockState(p);
            if (state.isAir() && level.getFluidState(p).isEmpty()) return -1.0F;
            float resistance = Math.max(state.getExplosionResistance(level, p, explosion),
                    level.getFluidState(p).getExplosionResistance(level, p, explosion));
            return resistance < MAX_RESISTANCE && CALCULATOR.shouldBlockExplode(explosion, level, p, state, 1.0F) ? resistance : Float.POSITIVE_INFINITY;
        });
    }

    private static double lineCost(ServerLevel level, Explosion explosion, Vec3 from, Vec3 to, BlockPos origin, double budget, Map<BlockPos, Float> cache) {
        Vec3 delta = to.subtract(from);
        int steps = Math.max(1, (int) Math.ceil(delta.length() / 0.3));
        double stepLength = delta.length() / steps;
        double cost = 0.0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int i = 1; i <= steps; i++) {
            Vec3 p = from.add(delta.scale((double) i / steps));
            cursor.set(p.x, p.y, p.z);
            if (cursor.equals(origin)) continue;
            float resistance = resistance(level, explosion, cursor.immutable(), cache);
            cost += (resistance < 0.0F ? AIR_COST : resistance + 0.3) * stepLength;
            if (cost > budget) return cost;
        }
        return cost;
    }
}
