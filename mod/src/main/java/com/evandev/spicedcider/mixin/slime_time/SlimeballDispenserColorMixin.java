package com.evandev.spicedcider.mixin.slime_time;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.common.entities.SlimeBallEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("slime_time")
@IfModLoaded("supplementaries")
@Mixin(targets = "net.mehvahdjukaar.supplementaries.common.block.dispenser.ThrowableSlimeballBehavior", remap = false)
public class SlimeballDispenserColorMixin {

    @ModifyReturnValue(method = "getProjectileEntity", at = @At("RETURN"))
    private Projectile spicedcider$keepColor(Projectile projectile, @Local(argsOnly = true) ItemStack stack) {
        if (projectile instanceof SlimeBallEntity slimeball) slimeball.setItem(stack.copyWithCount(1));
        return projectile;
    }
}
