package com.evandev.spicedcider.mixin.slime_time;

import com.evandev.spicedcider.compat.slimetime.SplatColor;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.common.entities.SlimeBallEntity;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("slime_time")
@IfModLoaded("supplementaries")
@Mixin(SlimeBallEntity.class)
public class SlimeBallEntitySplatColorMixin {

    @WrapMethod(method = "onHitEntity")
    private void spicedcider$splatColor(EntityHitResult result, Operation<Void> original) {
        SplatColor.begin(((SlimeBallEntity) (Object) this).getItem());
        try {
            original.call(result);
        } finally {
            SplatColor.end();
        }
    }
}
