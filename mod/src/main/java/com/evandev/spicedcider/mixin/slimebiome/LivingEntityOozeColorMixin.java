package com.evandev.spicedcider.mixin.slimebiome;

import com.evandev.spicedcider.compat.slimebiome.ColoredOozes;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Slime;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("slimebiome")
@IfModLoaded("slime_time")
@Mixin(LivingEntity.class)
public class LivingEntityOozeColorMixin {

    @WrapMethod(method = "remove")
    private void spicedcider$spreadOwnColor(Entity.RemovalReason reason, Operation<Void> original) {
        if (!((Object) this instanceof Slime slime) || slime.level().isClientSide()) {
            original.call(reason);
            return;
        }
        ColoredOozes.beginSpread(slime);
        try {
            original.call(reason);
        } finally {
            ColoredOozes.endSpread();
        }
    }
}
