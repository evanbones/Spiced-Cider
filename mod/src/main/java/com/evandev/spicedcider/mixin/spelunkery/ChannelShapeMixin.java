package com.evandev.spicedcider.mixin.spelunkery;

import com.evandev.spicedcider.compat.spelunkery.ChannelWater;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.ordana.spelunkery.blocks.ChannelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@IfModLoaded("spelunkery")
@Mixin(ChannelBlock.class)
public abstract class ChannelShapeMixin {
    @Unique
    private static final Map<BlockState, VoxelShape> spicedcider$shapes = new ConcurrentHashMap<>();

    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
    private void spicedcider$insideShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        cir.setReturnValue(spicedcider$shapes.computeIfAbsent(state, ChannelShapeMixin::spicedcider$build));
    }

    @Unique
    private static VoxelShape spicedcider$build(BlockState state) {
        boolean n = state.getValue(ChannelBlock.NORTH) || ChannelWater.grated(state, Direction.NORTH);
        boolean e = state.getValue(ChannelBlock.EAST) || ChannelWater.grated(state, Direction.EAST);
        boolean s = state.getValue(ChannelBlock.SOUTH) || ChannelWater.grated(state, Direction.SOUTH);
        boolean w = state.getValue(ChannelBlock.WEST) || ChannelWater.grated(state, Direction.WEST);
        VoxelShape shape = Block.box(0, 12, 0, 16, 16, 16);
        if (n) shape = Shapes.or(shape, Block.box(2, 16, 0, 14, 22, 2));
        if (s) shape = Shapes.or(shape, Block.box(2, 16, 14, 14, 22, 16));
        if (w) shape = Shapes.or(shape, Block.box(0, 16, 2, 2, 22, 14));
        if (e) shape = Shapes.or(shape, Block.box(14, 16, 2, 16, 22, 14));
        if (n || w) shape = Shapes.or(shape, Block.box(0, 16, 0, 2, 22, 2));
        if (n || e) shape = Shapes.or(shape, Block.box(14, 16, 0, 16, 22, 2));
        if (s || e) shape = Shapes.or(shape, Block.box(14, 16, 14, 16, 22, 16));
        if (s || w) shape = Shapes.or(shape, Block.box(0, 16, 14, 2, 22, 16));
        return shape.optimize();
    }
}
