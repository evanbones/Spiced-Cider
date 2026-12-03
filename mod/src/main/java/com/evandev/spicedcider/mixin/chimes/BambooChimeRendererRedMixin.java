package com.evandev.spicedcider.mixin.chimes;

import com.cicada.chimes.block.ChimesBlocks;
import com.cicada.chimes.block.entity.WindChimeBE;
import com.cicada.chimes.client.renderer.BambooBERenderer;
import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.chimes.RedBambooChimes;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Function;

@IfModLoaded("chimes")
@Mixin(value = BambooBERenderer.class, remap = false)
public class BambooChimeRendererRedMixin {
    @Unique
    private static final Material spicedcider$RED = spicedcider$material("red_bamboo_chimes");
    @Unique
    private static final Material spicedcider$RED_PRE = spicedcider$material("red_bamboo_chimes_pre");
    @Unique
    private static final Material spicedcider$RED_CARVED = spicedcider$material("red_bamboo_chimes_carved");
    @Unique
    private static final Material spicedcider$RED_CARVED_PRE = spicedcider$material("red_bamboo_chimes_carved_pre");

    @Unique
    private static Material spicedcider$material(String name) {
        return new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "block/" + name));
    }

    @WrapOperation(method = "render(Lcom/cicada/chimes/block/entity/WindChimeBE$BambooBE;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean spicedcider$redCountsAsBamboo(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || (block == ChimesBlocks.BAMBOO_WIND_CHIME && RedBambooChimes.isRed(state));
    }

    @WrapOperation(method = "render(Lcom/cicada/chimes/block/entity/WindChimeBE$BambooBE;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/Material;buffer(Lnet/minecraft/client/renderer/MultiBufferSource;Ljava/util/function/Function;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private VertexConsumer spicedcider$redTextures(Material material, MultiBufferSource buffers, Function<ResourceLocation, RenderType> type, Operation<VertexConsumer> original, @Local(argsOnly = true) WindChimeBE.BambooBE chime) {
        if (RedBambooChimes.isAnyRed(chime.getBlockState())) {
            if (material == BambooBERenderer.BAMBOO) material = spicedcider$RED;
            else if (material == BambooBERenderer.BAMBOO_PRE) material = spicedcider$RED_PRE;
            else if (material == BambooBERenderer.CARVED) material = spicedcider$RED_CARVED;
            else if (material == BambooBERenderer.CARVED_PRE) material = spicedcider$RED_CARVED_PRE;
        }
        return original.call(material, buffers, type);
    }
}
