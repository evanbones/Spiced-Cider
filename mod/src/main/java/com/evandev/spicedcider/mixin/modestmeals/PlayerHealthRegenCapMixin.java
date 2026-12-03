package com.evandev.spicedcider.mixin.modestmeals;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("modest_meals")
@Mixin(targets = "com.evandev.modest_meals.regen.PlayerHealthRegen", remap = false)
public class PlayerHealthRegenCapMixin {
    @Shadow
    @Final
    private Player player;

    @Shadow
    private int consumedNutrition;

    @ModifyReturnValue(method = "hasHealthRoom", at = @At("RETURN"))
    private boolean spicedcider$countDigestingHealth(boolean room) {
        if (!room || !SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.foodOvereatingCap, false)) return room;
        return player.getHealth() + consumedNutrition < player.getMaxHealth();
    }
}
