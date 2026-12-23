package com.evandev.spicedcider.content.block;

import com.evandev.spicedcider.client.ClientGround;
import com.evandev.spicedcider.compat.vanillabackport.VanillaBackportCompat;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FirefliesBlock extends Block {
    public static final MapCodec<FirefliesBlock> CODEC = simpleCodec(FirefliesBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static boolean markersVisible;

    public FirefliesBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    private static boolean naturalNight(Level level) {
        long time = level.getDayTime() % 24000L;
        return !level.dimensionType().hasFixedTime() && time >= 13000L && time < 23000L;
    }

    public static boolean glowing(Level level, BlockPos pos) {
        return level.isNight() || level.getMaxLocalRawBrightness(pos) <= 13;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        if (!context.getLevel().getBlockState(context.getClickedPos()).isAir()) return null;
        return defaultBlockState().setValue(LIT, glowing(context.getLevel(), context.getClickedPos()));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, 20);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean lit = glowing(level, pos);
        if (lit != state.getValue(LIT)) level.setBlock(pos, state.setValue(LIT, lit), Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, this, 80 + random.nextInt(40));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (markersVisible) level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK_MARKER, state), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
        if (!state.getValue(LIT)) return;
        if (random.nextInt(30) == 0 && naturalNight(level) && ClientGround.height(level, pos.getX(), pos.getZ()) <= pos.getY()) {
            VanillaBackportCompat.playFireflyIdle(level, pos);
        }
        if (random.nextFloat() > 0.45F) return;
        VanillaBackportCompat.spawnFirefly(level,
                pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 3.0,
                pos.getY() + random.nextDouble() * 1.5,
                pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 3.0);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return context.isHoldingItem(asItem()) ? Shapes.block() : Shapes.empty();
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return !context.getItemInHand().is(asItem());
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return true;
    }
}
