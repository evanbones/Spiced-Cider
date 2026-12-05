package com.evandev.spicedcider.mixin.lootr;

import com.evandev.spicedcider.compat.lootr.LootrOriginalChestClient;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.state.properties.ChestType;
import noobanidus.mods.lootr.common.block.entity.LootrChestBlockEntity;
import noobanidus.mods.lootr.neoforge.client.block.LootrChestBlockRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("lootr")
@Mixin(LootrChestBlockRenderer.class)
public abstract class LootrChestRendererOriginalMixin {
    @Inject(method = "getMaterial(Lnoobanidus/mods/lootr/common/block/entity/LootrChestBlockEntity;Lnet/minecraft/world/level/block/state/properties/ChestType;)Lnet/minecraft/client/resources/model/Material;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void spicedcider$originalMaterial(LootrChestBlockEntity chest, ChestType type, CallbackInfoReturnable<Material> cir) {
        Material material = LootrOriginalChestClient.material(chest);
        if (material != null) cir.setReturnValue(material);
    }
}
