package com.evandev.spicedcider.mixin.everycomp;

import com.evandev.spicedcider.mixin.minecraft.BoatItemAccessor;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.BoatItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("everycomp")
@IfModLoaded("boatload")
@Mixin(targets = {
        "net.mehvahdjukaar.every_compat.modules.neoforge.abnormal.WoodLargeBoat",
        "net.mehvahdjukaar.every_compat.modules.neoforge.abnormal.WoodFurnaceBoat"
}, remap = false)
public abstract class BoatloadRaftTypeMixin {

    @Shadow(remap = false)
    public abstract WoodType getWoodType();

    @Inject(method = "<init>(Lnet/minecraft/world/level/Level;DDDLnet/mehvahdjukaar/moonlight/api/set/wood/WoodType;)V", at = @At("RETURN"))
    private void spicedcider$matchBaseBoatOnCreate(CallbackInfo ci) {
        spicedcider$matchBaseBoat();
    }

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void spicedcider$matchBaseBoatOnLoad(CallbackInfo ci) {
        spicedcider$matchBaseBoat();
    }

    @Unique
    private void spicedcider$matchBaseBoat() {
        WoodType wood = getWoodType();
        if (wood == null || !(wood.getItemOfThis("boat") instanceof BoatItem boatItem)) return;
        Boat.Type base = ((BoatItemAccessor) boatItem).spicedcider$type();
        if (base != null) ((Boat) (Object) this).setVariant(base);
    }
}
