package com.evandev.spicedcider.mixin.snowyspirit;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.snowyspirit.common.entity.ContainerHolderEntity;
import net.minecraft.world.entity.player.Player;
import noobanidus.mods.lootr.common.data.LootrInventory;
import noobanidus.mods.lootr.common.api.data.ILootrInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("snowyspirit")
@IfModLoaded("lootr")
@Mixin(LootrInventory.class)
public abstract class LootrInventorySledMixin {

    @Shadow
    public abstract ILootrInfo getInfo();

    @ModifyReturnValue(method = "stillValid", at = @At("RETURN"))
    private boolean spicedcider$sledStaysOpen(boolean original, Player player) {
        return original || this.getInfo().getInfoContainer() instanceof ContainerHolderEntity sled
                && player.level() == sled.level() && sled.stillValid(player);
    }
}
