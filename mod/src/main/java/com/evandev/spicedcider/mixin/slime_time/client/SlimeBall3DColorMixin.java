package com.evandev.spicedcider.mixin.slime_time.client;

import cc.cassian.slime.api.SlimeColor;
import cc.cassian.slime.registry.SlimeDataComponents;
import com.evandev.spicedcider.SpicedCider;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.amendments.client.renderers.Small3DBallRenderer;
import net.mehvahdjukaar.supplementaries.common.entities.SlimeBallEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("slime_time")
@IfModLoaded("supplementaries")
@IfModLoaded("amendments")
@Mixin(Small3DBallRenderer.class)
public class SlimeBall3DColorMixin {

    @WrapOperation(method = "renderBall", at = @At(value = "INVOKE", target = "Lnet/mehvahdjukaar/amendments/client/renderers/Small3DBallRenderer;getTextureLocation(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/resources/ResourceLocation;"))
    private ResourceLocation spicedcider$slimeColor(Small3DBallRenderer renderer, Entity entity, Operation<ResourceLocation> original) {
        if (entity instanceof SlimeBallEntity slimeball) {
            SlimeColor color = slimeball.getItem().get(SlimeDataComponents.DYED_COLOR);
            if (color != null && color != SlimeColor.LIME) {
                return ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/entity/slimeball/" + color.getSerializedName() + ".png");
            }
        }
        return original.call(renderer, entity);
    }
}
