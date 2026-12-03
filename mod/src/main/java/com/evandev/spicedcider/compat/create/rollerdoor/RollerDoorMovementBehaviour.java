package com.evandev.spicedcider.compat.create.rollerdoor;

import com.evandev.spicedcider.mixin.cavernsandchasms.MovingDoorBlockEntityAccessor;
import com.evandev.spicedcider.mixin.cavernsandchasms.MovingDoorHeaderBlockEntityAccessor;
import com.evandev.spicedcider.networking.RollerDoorPayload;
import com.teamabnormals.caverns_and_chasms.common.block.holdable.MovingDoorType;
import net.neoforged.neoforge.network.PacketDistributor;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorMovementBehaviour;
import com.teamabnormals.caverns_and_chasms.common.block.entity.holdable.MovingDoorBlockEntity;
import com.teamabnormals.caverns_and_chasms.common.block.holdable.AbstractMovingDoorBlock;
import com.teamabnormals.caverns_and_chasms.common.block.holdable.RollerDoorBlock;
import com.teamabnormals.caverns_and_chasms.core.registry.CCSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class RollerDoorMovementBehaviour extends SlidingDoorMovementBehaviour {
    private static final double SPEED = 0.0625;
    private static final String OPENNESS = "SpicedRollerOpenness";
    private static final String LENGTH = "SpicedRollerLength";
    private static final String MOVING = "SpicedRollerMoving";

    @Override
    public void tick(MovementContext context) {
        StructureBlockInfo header = context.contraption.getBlocks().get(context.localPos);
        if (header == null || !(header.state().getBlock() instanceof AbstractMovingDoorBlock door) || !door.isHeader()) return;
        if (context.world.isClientSide()) {
            syncClient(context, header.state());
            return;
        }
        boolean open = !context.firstMovement && shouldOpen(context);
        double openness = context.data.contains(OPENNESS) ? context.data.getDouble(OPENNESS) : tag(header).getDouble("Openness");
        boolean moved = open ? opening(context, openness) : closing(context, openness);
        boolean wasMoving = context.data.getBoolean(MOVING);
        if (moved) {
            if (!wasMoving) playSound(context, CCSoundEvents.ROLLER_DOOR_START_ROLL.get());
            context.data.putBoolean(MOVING, true);
            sync(context);
        } else {
            if (wasMoving) {
                playSound(context, CCSoundEvents.ROLLER_DOOR_STOP_ROLL.get());
                context.data.putBoolean(MOVING, false);
                writeOpenness(context);
                sync(context);
            } else if (context.world.getGameTime() % 20 == 0) {
                sync(context);
            }
        }
    }

    private static boolean opening(MovementContext context, double openness) {
        if (openness < 1) {
            openness = Math.min(1, openness + SPEED);
            if (openness >= 1 && !segments(context.contraption, context.localPos, below(context)).isEmpty()) {
                retract(context);
                openness = 0;
            }
            context.data.putDouble(OPENNESS, openness);
            return true;
        }
        if (segments(context.contraption, context.localPos, below(context)).isEmpty()) return false;
        retract(context);
        context.data.putDouble(OPENNESS, 0);
        return true;
    }

    private static boolean closing(MovementContext context, double openness) {
        if (openness > 0) {
            context.data.putDouble(OPENNESS, Math.max(0, openness - SPEED));
            return true;
        }
        if (!extend(context)) return false;
        context.data.putDouble(OPENNESS, 1);
        return true;
    }

    private static Direction below(MovementContext context) {
        return below(context.contraption.getBlocks().get(context.localPos).state());
    }

    private static int stored(MovementContext context) {
        return tag(context.contraption.getBlocks().get(context.localPos)).getList("StoredDoors", Tag.TAG_STRING).size();
    }

    private static void sync(MovementContext context) {
        PacketDistributor.sendToPlayersTrackingEntity(context.contraption.entity, new RollerDoorPayload(context.contraption.entity.getId(),
                context.localPos, (float) context.data.getDouble(OPENNESS), stored(context)));
    }

    private static void writeOpenness(MovementContext context) {
        double openness = context.data.getDouble(OPENNESS);
        Contraption contraption = context.contraption;
        List<BlockPos> column = new ArrayList<>();
        column.add(context.localPos);
        column.addAll(segments(contraption, context.localPos, below(context)));
        for (BlockPos pos : column) {
            StructureBlockInfo info = contraption.getBlocks().get(pos);
            CompoundTag tag = tag(info);
            tag.putDouble("Openness", openness);
            contraption.entity.setBlock(pos, new StructureBlockInfo(info.pos(), info.state(), tag));
        }
    }

    @Override
    protected void tickOpen(MovementContext context, boolean currentlyOpen) {
    }

    @Override
    protected Direction getDoorFacing(MovementContext context) {
        Direction stateFacing = context.state.hasProperty(RollerDoorBlock.FACING) ? context.state.getValue(RollerDoorBlock.FACING) : Direction.NORTH;
        Direction originalFacing = Direction.get(Direction.AxisDirection.POSITIVE, stateFacing.getAxis());
        Vec3 diff = Vec3.atCenterOf(context.localPos)
                .add(Vec3.atLowerCornerOf(stateFacing.getNormal()).scale(-.45f))
                .subtract(context.contraption.bounds.getCenter());
        if (originalFacing.getAxis().choose(diff.x, diff.y, diff.z) < 0) originalFacing = originalFacing.getOpposite();
        Vec3 directionVec = context.rotation.apply(Vec3.atLowerCornerOf(originalFacing.getNormal()));
        return Direction.getNearest(directionVec.x, directionVec.y, directionVec.z);
    }

    private static Direction below(BlockState headerState) {
        return ((AbstractMovingDoorBlock) headerState.getBlock()).getAboveDirection(headerState).getOpposite();
    }

    private static List<BlockPos> segments(Contraption contraption, BlockPos headerPos, Direction below) {
        List<BlockPos> segments = new ArrayList<>();
        BlockPos pos = headerPos.relative(below);
        while (true) {
            StructureBlockInfo info = contraption.getBlocks().get(pos);
            if (info == null || !RollerDoorContraptions.isSegment(info.state())) return segments;
            segments.add(pos);
            pos = pos.relative(below);
        }
    }

    private static CompoundTag tag(StructureBlockInfo info) {
        return info.nbt() == null ? new CompoundTag() : info.nbt().copy();
    }

    private static boolean retract(MovementContext context) {
        Contraption contraption = context.contraption;
        BlockPos headerPos = context.localPos;
        StructureBlockInfo header = contraption.getBlocks().get(headerPos);
        Direction below = below(header.state());
        List<BlockPos> segments = segments(contraption, headerPos, below);
        CompoundTag headerTag = tag(header);
        if (segments.isEmpty()) return false;
        context.data.putInt(LENGTH, Math.max(context.data.getInt(LENGTH), segments.size()));
        List<CompoundTag> tags = new ArrayList<>();
        for (BlockPos pos : segments) tags.add(tag(contraption.getBlocks().get(pos)));
        ListTag stored = headerTag.getList("StoredDoors", Tag.TAG_STRING);
        stored.add(StringTag.valueOf(headerTag.getString("DoorType")));
        headerTag.put("StoredDoors", stored);
        headerTag.putString("DoorType", tags.get(0).getString("DoorType"));
        for (int i = 0; i < tags.size() - 1; i++) tags.get(i).putString("DoorType", tags.get(i + 1).getString("DoorType"));
        BlockPos last = segments.remove(segments.size() - 1);
        StructureBlockInfo lastInfo = contraption.getBlocks().get(last);
        contraption.entity.setBlock(last, new StructureBlockInfo(lastInfo.pos(), Blocks.AIR.defaultBlockState(), null));
        tags.remove(tags.size() - 1);
        writeColumn(contraption, headerPos, header, headerTag, segments, tags, 0);
        return true;
    }

    private static boolean extend(MovementContext context) {
        Contraption contraption = context.contraption;
        BlockPos headerPos = context.localPos;
        StructureBlockInfo header = contraption.getBlocks().get(headerPos);
        Direction below = below(header.state());
        CompoundTag headerTag = tag(header);
        ListTag stored = headerTag.getList("StoredDoors", Tag.TAG_STRING);
        List<BlockPos> segments = segments(contraption, headerPos, below);
        int length = context.data.contains(LENGTH) ? context.data.getInt(LENGTH) : segments.size() + stored.size();
        if (stored.isEmpty() || segments.size() >= length) return false;
        BlockPos next = headerPos.relative(below, segments.size() + 1);
        StructureBlockInfo occupant = contraption.getBlocks().get(next);
        if (occupant != null && !occupant.state().isAir()) return false;
        List<CompoundTag> tags = new ArrayList<>();
        for (BlockPos pos : segments) tags.add(tag(contraption.getBlocks().get(pos)));
        AbstractMovingDoorBlock door = (AbstractMovingDoorBlock) header.state().getBlock();
        BlockState segmentState = door.copyDirectionPropertiesTo(door.getNormalBlock().defaultBlockState(), header.state());
        CompoundTag newTag = new CompoundTag();
        if (door.getNormalBlock() instanceof EntityBlock entityBlock) {
            BlockEntity blockEntity = entityBlock.newBlockEntity(BlockPos.ZERO, segmentState);
            if (blockEntity != null) newTag = blockEntity.saveWithId(context.world.registryAccess());
        }
        tags.add(newTag);
        for (int i = tags.size() - 1; i > 0; i--) tags.get(i).putString("DoorType", tags.get(i - 1).getString("DoorType"));
        tags.get(0).putString("DoorType", headerTag.getString("DoorType"));
        headerTag.putString("DoorType", stored.getString(stored.size() - 1));
        stored.remove(stored.size() - 1);
        headerTag.put("StoredDoors", stored);
        Vec3i offset = next.subtract(headerPos);
        contraption.entity.setBlock(next, new StructureBlockInfo(header.pos().offset(offset), segmentState, newTag));
        segments.add(next);
        writeColumn(contraption, headerPos, header, headerTag, segments, tags, 1);
        return true;
    }

    private static void writeColumn(Contraption contraption, BlockPos headerPos, StructureBlockInfo header, CompoundTag headerTag,
                                    List<BlockPos> segments, List<CompoundTag> tags, double openness) {
        int count = segments.size();
        headerTag.putDouble("Openness", openness);
        if (count == 0) {
            headerTag.remove("BelowDoorType");
            headerTag.putBoolean("BelowIsBottom", false);
        } else {
            headerTag.putString("BelowDoorType", tags.get(0).getString("DoorType"));
            headerTag.putBoolean("BelowIsBottom", count == 1);
        }
        contraption.entity.setBlock(headerPos, new StructureBlockInfo(header.pos(), header.state(), headerTag));
        for (int i = 0; i < count; i++) {
            CompoundTag segmentTag = tags.get(i);
            segmentTag.putDouble("Openness", openness);
            if (i + 1 < count) {
                segmentTag.putString("BelowDoorType", tags.get(i + 1).getString("DoorType"));
                segmentTag.putBoolean("BelowIsBottom", i + 2 == count);
            } else {
                segmentTag.remove("BelowDoorType");
                segmentTag.putBoolean("BelowIsBottom", false);
            }
            StructureBlockInfo info = contraption.getBlocks().get(segments.get(i));
            contraption.entity.setBlock(segments.get(i), new StructureBlockInfo(info.pos(), info.state(), segmentTag));
        }
        contraption.invalidateColliders();
    }

    private static void syncClient(MovementContext context, BlockState headerState) {
        Contraption contraption = context.contraption;
        Direction below = below(headerState);
        List<BlockPos> column = new ArrayList<>();
        column.add(context.localPos);
        column.addAll(segments(contraption, context.localPos, below));
        List<MovingDoorBlockEntity> doors = new ArrayList<>();
        for (BlockPos pos : column) {
            if (contraption.getBlockEntityClientSide(pos) instanceof MovingDoorBlockEntity door) doors.add(door);
            else return;
        }
        RollerDoorPayload state = RollerDoorClientState.get(contraption.entity.getId(), context.localPos);
        int seen = Math.max(context.data.getInt(LENGTH), doors.size() - 1);
        context.data.putInt(LENGTH, seen);
        double openness = state != null ? state.openness() : doors.size() == 1 && seen > 0 ? 1 : 0;
        int stored = state != null ? state.stored() : seen - (doors.size() - 1);
        List<MovingDoorType> storedBlocks = ((MovingDoorHeaderBlockEntityAccessor) doors.get(0)).spicedcider$storedBlocks();
        if (storedBlocks.size() != stored) {
            storedBlocks.clear();
            for (int i = 0; i < stored; i++) storedBlocks.add(doors.get(0).getDoorType());
        }
        for (int i = 0; i < doors.size(); i++) {
            MovingDoorBlockEntityAccessor accessor = (MovingDoorBlockEntityAccessor) doors.get(i);
            boolean bottom = i + 1 == doors.size();
            double previous = accessor.spicedcider$visualOpenness();
            accessor.spicedcider$setBelowDoorType(bottom ? null : doors.get(i + 1).getDoorType());
            accessor.spicedcider$setBelowBottom(i + 2 == doors.size());
            accessor.spicedcider$setOpenness(openness);
            doors.get(i).syncVisuals();
            accessor.spicedcider$setVisualOpennessOld(Math.abs(previous - openness) > 0.5 ? openness : previous);
        }
    }

    private static void playSound(MovementContext context, SoundEvent sound) {
        context.world.playSound(null, BlockPos.containing(context.position), sound, SoundSource.BLOCKS, 0.5f, 1);
    }
}
