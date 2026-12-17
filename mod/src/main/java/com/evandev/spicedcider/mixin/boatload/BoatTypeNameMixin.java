package com.evandev.spicedcider.mixin.boatload;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("boatload")
@Mixin(Boat.class)
public class BoatTypeNameMixin {

    @WrapMethod(method = "getTypeName")
    private Component spicedcider$plainNameWithoutChest(Operation<Component> original) {
        Boat boat = (Boat) (Object) this;
        if (boat instanceof ChestBoat) return original.call();
        return Component.translatable(boat.getDropItem().getDescriptionId());
    }
}
