package com.evandev.spicedcider.mixin.everycomp;

import com.evandev.spicedcider.mixin.minecraft.BoatItemAccessor;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Supplier;

@IfModLoaded("everycomp")
@IfModLoaded("boatload")
@Mixin(targets = "net.mehvahdjukaar.every_compat.modules.neoforge.abnormal.BoatLoadModule", remap = false)
public class BoatloadRaftTypeMixin {

    @WrapOperation(method = "/^lambda\\$getBoatType\\$\\d+$/", at = @At(value = "NEW",
            target = "(Lnet/minecraft/resources/ResourceLocation;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Supplier;ZZ)Lcom/teamabnormals/boatload/core/api/BoatloadBoatType;"))
    private BoatloadBoatType spicedcider$matchBaseBoat(ResourceLocation id, Supplier<Item> planks, Supplier<Item> boat, Supplier<Item> chestBoat,
                                                      Supplier<Item> furnaceBoat, Supplier<Item> largeBoat, boolean fireproof, boolean raft,
                                                      Operation<BoatloadBoatType> original) {
        Item item = boat.get();
        boolean isRaft = raft || item != null && BuiltInRegistries.ITEM.getKey(item).getPath().endsWith("_raft");
        if (item instanceof BoatItem boatItem) {
            Boat.Type base = ((BoatItemAccessor) boatItem).spicedcider$type();
            if (base != null && base != Boat.Type.OAK) {
                return new BoatloadBoatType(id, base, planks, boat, chestBoat, furnaceBoat, largeBoat, fireproof, isRaft);
            }
        }
        return original.call(id, planks, boat, chestBoat, furnaceBoat, largeBoat, fireproof, isRaft);
    }
}
