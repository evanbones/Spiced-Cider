package com.evandev.spicedcider.mixin.shutterup;

import com.evandev.spicedcider.compat.shutterup.ShutterToggle;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.tazer.offgrid.world.Cell;
import dev.tazer.offgrid.world.OffgridLevel;
import dev.tazer.offgrid.world.Overlay;
import dev.tazer.offgrid.world.OverlayContext;
import dev.tazer.offgrid.world.OverlayShapes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("shutterup")
@IfModLoaded("offgrid")
@Mixin(targets = "com.evandev.shutterup.block.ShutterBlock", remap = false)
public abstract class ShutterOverlayPropagationMixin extends Block implements ShutterToggle {
    @Shadow
    @Final
    public BlockSetType type;

    public ShutterOverlayPropagationMixin(Properties properties) {
        super(properties);
    }

    @Shadow
    public abstract void toggleWithConnected(BlockState state, Level level, BlockPos pos, boolean open, @Nullable Player player, boolean propagate);

    @Override
    public boolean spicedcider$opensByHand() {
        return this.type.canOpenByHand();
    }

    @Override
    public void spicedcider$toggleAlone(BlockState state, Level level, BlockPos pos, boolean open) {
        this.toggleWithConnected(state, level, pos, open, null, false);
    }

    @Inject(method = "toggleWithConnected", at = @At("TAIL"))
    private void spicedcider$propagateThroughOverlays(BlockState state, Level level, BlockPos pos, boolean open, @Nullable Player player, boolean propagate, CallbackInfo ci) {
        if (!propagate || level.isClientSide) return;
        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        AttachFace face = state.getValue(BlockStateProperties.ATTACH_FACE);
        Direction.Axis axis = face == AttachFace.WALL ? Direction.Axis.Y : facing.getClockWise().getAxis();
        boolean byHand = this.type.canOpenByHand();
        for (Direction dir : Direction.values()) {
            if (dir.getAxis() != axis) continue;
            BlockPos current = pos.relative(dir);
            for (int i = 0; i < 64; i++, current = current.relative(dir)) {
                BlockPos at = current;
                BlockState real = OverlayContext.outside(() -> level.getBlockState(at));
                if (spicedcider$matches(real, facing, face, byHand)) {
                    if (real.getValue(BlockStateProperties.OPEN) != open) {
                        OverlayContext.runOutside(() -> ((ShutterToggle) real.getBlock()).spicedcider$toggleAlone(real, level, at, open));
                    }
                    continue;
                }
                Overlay overlay = spicedcider$shutterOverlay(level, at, facing, face, byHand);
                if (overlay == null) break;
                if (overlay.getState().getValue(BlockStateProperties.OPEN) != open) {
                    BlockState overlayState = overlay.getState();
                    OverlayContext.run(level, at, overlay, () -> ((ShutterToggle) overlayState.getBlock()).spicedcider$toggleAlone(overlayState, level, at, open));
                }
            }
        }
    }

    @ModifyReturnValue(method = "calculateBlockedState", at = @At("RETURN"))
    private BlockState spicedcider$overlayLeavesRest(BlockState result, BlockState state, BlockGetter level, BlockPos pos) {
        OverlayContext.Frame frame = OverlayContext.current();
        if (frame == null || !frame.getHost().equals(pos)) return result;
        Property<?> left = result.getBlock().getStateDefinition().getProperty("blocked_left");
        Property<?> right = result.getBlock().getStateDefinition().getProperty("blocked_right");
        if (!(left instanceof BooleanProperty blockedLeft) || !(right instanceof BooleanProperty blockedRight)) return result;
        Overlay self = frame.getOverlay();
        Vec3 offset = self.getOffset();
        AABB plate = result.setValue(BlockStateProperties.OPEN, false).getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).bounds()
                .move(pos.getX() + offset.x, pos.getY() + offset.y, pos.getZ() + offset.z);
        Direction facing = result.getValue(BlockStateProperties.HORIZONTAL_FACING);
        return result.setValue(blockedLeft, spicedcider$leafBlocked(level, plate, facing.getCounterClockWise(), self))
                .setValue(blockedRight, spicedcider$leafBlocked(level, plate, facing.getClockWise(), self));
    }

    @Unique
    private static boolean spicedcider$leafBlocked(BlockGetter level, AABB plate, Direction side, Overlay self) {
        double reach = 6.0 / 16.0;
        Direction.Axis axis = side.getAxis();
        boolean positive = side.getAxisDirection() == Direction.AxisDirection.POSITIVE;
        double edge = positive ? plate.max(axis) : plate.min(axis);
        double from = positive ? edge : edge - reach;
        double to = positive ? edge + reach : edge;
        AABB region = new AABB(
                axis == Direction.Axis.X ? from : plate.minX, axis == Direction.Axis.Y ? from : plate.minY, axis == Direction.Axis.Z ? from : plate.minZ,
                axis == Direction.Axis.X ? to : plate.maxX, axis == Direction.Axis.Y ? to : plate.maxY, axis == Direction.Axis.Z ? to : plate.maxZ
        ).deflate(1.0E-4);
        VoxelShape regionShape = Shapes.create(region);
        for (BlockPos cell : BlockPos.betweenClosed(BlockPos.containing(region.minX, region.minY, region.minZ), BlockPos.containing(region.maxX, region.maxY, region.maxZ))) {
            BlockPos at = cell.immutable();
            VoxelShape real = OverlayContext.outside(() -> level.getBlockState(at).getCollisionShape(level, at));
            if (Shapes.joinIsNotEmpty(real.move(at.getX(), at.getY(), at.getZ()), regionShape, BooleanOp.AND)) return true;
            Cell offgrid = OffgridLevel.findCell(level, at);
            if (offgrid == null) continue;
            for (Overlay overlay : offgrid.overlays()) {
                if (overlay == self) continue;
                VoxelShape shape = OverlayShapes.of(overlay.getState(), overlay.getOffset());
                if (Shapes.joinIsNotEmpty(shape.move(at.getX(), at.getY(), at.getZ()), regionShape, BooleanOp.AND)) return true;
            }
        }
        return false;
    }

    @Unique
    @Nullable
    private static Overlay spicedcider$shutterOverlay(Level level, BlockPos pos, Direction facing, AttachFace face, boolean byHand) {
        for (Overlay overlay : OffgridLevel.of(level).getOverlays(pos)) {
            if (spicedcider$matches(overlay.getState(), facing, face, byHand)) return overlay;
        }
        return null;
    }

    @Unique
    private static boolean spicedcider$matches(BlockState state, Direction facing, AttachFace face, boolean byHand) {
        return state.getBlock() instanceof ShutterToggle shutter
                && state.getValue(BlockStateProperties.HORIZONTAL_FACING) == facing
                && state.getValue(BlockStateProperties.ATTACH_FACE) == face
                && shutter.spicedcider$opensByHand() == byHand;
    }
}
