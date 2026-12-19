package com.evandev.spicedcider.content.wallpaper;

import com.evandev.spicedcider.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class WallpaperBlockEntity extends BlockEntity {
    public static final ModelProperty<BlockState> BASE = new ModelProperty<>();
    public static final ModelProperty<Face[]> FACES = new ModelProperty<>();

    private BlockState base = Blocks.OAK_PLANKS.defaultBlockState();
    private final Face[] faces = new Face[4];

    public record Face(String design, SkirtingBoard bottom, SkirtingBoard top) {
        public Face withBoard(boolean upper, SkirtingBoard board) {
            return upper ? new Face(design, bottom, board) : new Face(design, board, top);
        }

        public SkirtingBoard board(boolean upper) {
            return upper ? top : bottom;
        }

        public List<ItemStack> items() {
            List<ItemStack> items = new ArrayList<>(3);
            items.add(new ItemStack(Wallpapers.roll(design)));
            if (bottom != SkirtingBoard.NONE) items.add(new ItemStack(Wallpapers.skirtingBoard(bottom)));
            if (top != SkirtingBoard.NONE) items.add(new ItemStack(Wallpapers.skirtingBoard(top)));
            return items;
        }
    }

    public WallpaperBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WALLPAPER.get(), pos, state);
    }

    public BlockState base() {
        return base;
    }

    public void setBase(BlockState base) {
        this.base = base;
        changed();
    }

    @Nullable
    public Face face(Direction direction) {
        return direction.getAxis().isHorizontal() ? faces[direction.get2DDataValue()] : null;
    }

    public void setFace(Direction direction, @Nullable Face face) {
        faces[direction.get2DDataValue()] = face;
        changed();
    }

    public boolean bare() {
        for (Face face : faces) if (face != null) return false;
        return true;
    }

    public List<ItemStack> contents() {
        List<ItemStack> items = new ArrayList<>();
        for (Face face : faces) if (face != null) items.addAll(face.items());
        return items;
    }

    private void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("base", NbtUtils.writeBlockState(base));
        CompoundTag sides = new CompoundTag();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Face face = faces[direction.get2DDataValue()];
            if (face == null) continue;
            CompoundTag entry = new CompoundTag();
            entry.putString("design", face.design());
            entry.putString("bottom", face.bottom().getSerializedName());
            entry.putString("top", face.top().getSerializedName());
            sides.put(direction.getSerializedName(), entry);
        }
        tag.put("faces", sides);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        base = NbtUtils.readBlockState(registries.lookupOrThrow(Registries.BLOCK), tag.getCompound("base"));
        CompoundTag sides = tag.getCompound("faces");
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            CompoundTag entry = sides.getCompound(direction.getSerializedName());
            String design = entry.getString("design");
            faces[direction.get2DDataValue()] = Wallpapers.DESIGNS.containsKey(design)
                    ? new Face(design, SkirtingBoard.byName(entry.getString("bottom")), SkirtingBoard.byName(entry.getString("top")))
                    : null;
        }
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 8);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        loadWithComponents(packet.getTag(), registries);
    }

    @Override
    public ModelData getModelData() {
        return ModelData.builder().with(BASE, base).with(FACES, faces.clone()).build();
    }
}
