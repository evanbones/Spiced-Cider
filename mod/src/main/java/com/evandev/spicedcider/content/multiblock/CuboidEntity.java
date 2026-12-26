package com.evandev.spicedcider.content.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

public interface CuboidEntity {
    ModelProperty<Cuboid.Shape> SHAPE = new ModelProperty<>();

    Cuboid cuboid();

    void cuboidChanged();

    @Nullable
    Object takeContents();

    @Nullable
    Object addContents(Object contents);

    void dropContents(Level level, BlockPos pos, Object contents);

    static ModelData modelData(Cuboid.Shape shape) {
        return ModelData.builder().with(SHAPE, shape).build();
    }

    static void refreshModel(BlockEntity be) {
        be.requestModelDataUpdate();
        Level level = be.getLevel();
        if (level == null) return;
        level.sendBlockUpdated(be.getBlockPos(), be.getBlockState(), be.getBlockState(), Block.UPDATE_ALL);
    }

    @Nullable
    static <T extends BlockEntity & CuboidEntity> T controller(@Nullable T part, Class<T> type) {
        if (part == null || part.cuboid().isController()) return part;
        Level level = part.getLevel();
        if (level == null) return null;
        BlockPos origin = part.cuboid().origin(part.getBlockPos());
        if (!level.isLoaded(origin)) return null;
        BlockEntity be = level.getBlockEntity(origin);
        return type.isInstance(be) ? type.cast(be) : null;
    }
}
