package com.evandev.spicedcider.mixin.boatload.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.blueprint.client.renderer.HasBlueprintBoatType;
import com.teamabnormals.blueprint.core.registry.BlueprintBoatTypes;
import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import net.minecraft.world.entity.vehicle.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("boatload")
@Mixin(value = BoatloadChestUtil.class, remap = false)
public class BlueprintRaftChestMixin {

    @WrapOperation(method = "renderChest", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/vehicle/Boat;getVariant()Lnet/minecraft/world/entity/vehicle/Boat$Type;", remap = true))
    private static Boat.Type spicedcider$blueprintRaftVariant(Boat boat, Operation<Boat.Type> original) {
        if (boat instanceof HasBlueprintBoatType blueprint) {
            BlueprintBoatTypes.BlueprintBoatType type = blueprint.getBoatType();
            if (type != null && type.isRaft()) return Boat.Type.BAMBOO;
        }
        return original.call(boat);
    }
}
