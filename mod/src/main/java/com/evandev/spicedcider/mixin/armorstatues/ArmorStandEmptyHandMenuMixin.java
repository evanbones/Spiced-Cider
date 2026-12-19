package com.evandev.spicedcider.mixin.armorstatues;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("statuemenus")
@Mixin(targets = "fuzs.statuemenus.api.v1.helper.ArmorStandInteractHelper", remap = false)
public class ArmorStandEmptyHandMenuMixin {
    @WrapOperation(method = "tryOpenArmorStatueMenu(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/decoration/ArmorStand;Lnet/minecraft/world/inventory/MenuType;Lfuzs/statuemenus/api/v1/world/entity/decoration/ArmorStandDataProvider;)Lfuzs/puzzleslib/api/event/v1/core/EventResultHolder;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isShiftKeyDown()Z"), require = 0)
    private static boolean spicedcider$openWithoutSneaking(Player player, Operation<Boolean> original) {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.armorStandEmptyHandMenu, false) || original.call(player);
    }
}
