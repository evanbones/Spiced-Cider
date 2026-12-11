package com.evandev.spicedcider.content.roe;

import com.evandev.spicedcider.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class RoeBlockEntity extends BlockEntity {
    @Nullable
    private CompoundTag parent;

    public RoeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROE.get(), pos, state);
    }

    @Nullable
    public CompoundTag parent() {
        return this.parent;
    }

    public void setParent(@Nullable CompoundTag parent) {
        this.parent = parent;
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.parent != null) tag.put("Parent", this.parent);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.parent = tag.contains("Parent") ? tag.getCompound("Parent") : null;
    }
}
