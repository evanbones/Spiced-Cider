package com.evandev.spicedcider.mixin.create;

import com.evandev.spicedcider.compat.create.HoneyGlue;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("create")
@Mixin(targets = "com.simibubi.create.content.contraptions.glue.SuperGlueItem")
public class SuperGlueItemHoneyParticlesMixin {

    @ModifyExpressionValue(method = "spawnParticles", at = @At(value = "FIELD", target = "Lnet/minecraft/world/item/Items;SLIME_BALL:Lnet/minecraft/world/item/Item;"))
    private static Item spicedcider$honeyParticles(Item original) {
        return HoneyGlue.isHoney() ? Items.HONEY_BLOCK : original;
    }
}
