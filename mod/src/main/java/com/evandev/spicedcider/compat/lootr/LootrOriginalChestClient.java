package com.evandev.spicedcider.compat.lootr;

import com.evandev.spicedcider.mixin.minecraft.client.ChestRendererMaterialInvoker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;

public final class LootrOriginalChestClient {
    private static final boolean BLUEPRINT = ModList.get().isLoaded("blueprint");
    private static final Map<Block, Optional<BlockEntity>> STAND_INS = new IdentityHashMap<>();

    @Nullable
    public static Material material(BlockEntity lootr) {
        Block block = LootrOriginalChest.of(lootr);
        if (block == null) return null;
        BlockEntity standIn = STAND_INS.computeIfAbsent(block, b -> Optional.ofNullable(LootrOriginalChest.standIn(b))).orElse(null);
        if (standIn == null) return null;
        BlockEntityRenderer<BlockEntity> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(standIn);
        if (BLUEPRINT) {
            Material material = BlueprintChestMaterial.of(renderer, standIn);
            if (material != null) return material;
        }
        if (!(renderer instanceof ChestRenderer<?>)) return null;
        return ((ChestRendererMaterialInvoker) renderer).spicedcider$getMaterial(standIn, ChestType.SINGLE);
    }
}
