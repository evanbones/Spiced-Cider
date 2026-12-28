package com.evandev.spicedcider.mixin.slime_time;

import com.evandev.spicedcider.compat.slimetime.SplatColor;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Slime;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("slime_time")
@IfModLoaded("supplementaries")
@Mixin(Slime.class)
public class SlimeSplatColorMixin {

    @WrapMethod(method = "dealDamage")
    private void spicedcider$splatColor(LivingEntity target, Operation<Void> original) {
        SplatColor.begin((Slime) (Object) this);
        try {
            original.call(target);
        } finally {
            SplatColor.end();
        }
    }
}
