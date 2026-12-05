package com.evandev.spicedcider.mixin.minecraft.client;

import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ChestRenderer.class)
public interface ChestRendererMaterialInvoker {
    @Invoker(value = "getMaterial", remap = false)
    Material spicedcider$getMaterial(BlockEntity blockEntity, ChestType chestType);
}
