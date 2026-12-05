package com.evandev.spicedcider.compat.lootr;

import com.teamabnormals.blueprint.client.renderer.block.BlueprintChestBlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.jetbrains.annotations.Nullable;

final class BlueprintChestMaterial {
    @Nullable
    static Material of(BlockEntityRenderer<BlockEntity> renderer, BlockEntity standIn) {
        if (renderer instanceof BlueprintChestBlockEntityRenderer<?> blueprint && standIn instanceof ChestBlockEntity chest) {
            return ((BlueprintChestBlockEntityRenderer<ChestBlockEntity>) blueprint).getChestMaterial(chest, ChestType.SINGLE);
        }
        return null;
    }
}
