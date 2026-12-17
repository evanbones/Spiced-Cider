package com.evandev.spicedcider.compat.create.framedpipe;

import com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.IExtraModelDataProvider;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class FramedPipeBlockEntity extends FluidPipeBlockEntity implements IExtraModelDataProvider {
    private BlockState mimic = Blocks.AIR.defaultBlockState();

    public FramedPipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public BlockState getMimic() {
        return mimic;
    }

    public void setMimic(@Nullable BlockState state) {
        mimic = state == null ? Blocks.AIR.defaultBlockState() : state;
        notifyUpdate();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!mimic.isAir()) tag.put("Mimic", NbtUtils.writeBlockState(mimic));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        BlockState old = mimic;
        mimic = tag.contains("Mimic") ? NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("Mimic")) : Blocks.AIR.defaultBlockState();
        if (clientPacket && old != mimic && level != null && level.isClientSide) {
            requestModelReload();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 8);
        }
    }

    @Override
    public void addExtraModelData(ExtraModelData.Builder builder) {
        builder.with(ModBlockProperties.MIMIC, mimic);
    }
}
