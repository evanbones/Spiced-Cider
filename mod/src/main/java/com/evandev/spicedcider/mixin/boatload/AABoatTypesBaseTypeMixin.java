package com.evandev.spicedcider.mixin.boatload;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Locale;
import java.util.function.Supplier;

@IfModLoaded("boatload")
@IfModLoaded("abundant_atmosphere")
@Mixin(targets = "net.sheddmer.abundant_atmosphere.common.integration.boatload.AABoatTypes", remap = false)
public class AABoatTypesBaseTypeMixin {

    @WrapOperation(method = "<clinit>", at = @At(value = "INVOKE", target = "Lcom/teamabnormals/boatload/core/api/BoatloadBoatType;create(Lnet/minecraft/resources/ResourceLocation;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Supplier;)Lcom/teamabnormals/boatload/core/api/BoatloadBoatType;"))
    private static BoatloadBoatType spicedcider$boatBaseType(ResourceLocation id, Supplier<Item> planks, Supplier<Item> boat, Supplier<Item> chestBoat,
                                                            Supplier<Item> furnaceBoat, Supplier<Item> largeBoat, Operation<BoatloadBoatType> original) {
        Boat.Type base = spicedcider$baseType(id);
        if (base == null) return original.call(id, planks, boat, chestBoat, furnaceBoat, largeBoat);
        return new BoatloadBoatType(id, base, planks, boat, chestBoat, furnaceBoat, largeBoat, false, false);
    }

    @WrapOperation(method = "<clinit>", at = @At(value = "INVOKE", target = "Lcom/teamabnormals/boatload/core/api/BoatloadBoatType;create(Lnet/minecraft/resources/ResourceLocation;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Supplier;ZZ)Lcom/teamabnormals/boatload/core/api/BoatloadBoatType;"))
    private static BoatloadBoatType spicedcider$raftBaseType(ResourceLocation id, Supplier<Item> planks, Supplier<Item> boat, Supplier<Item> chestBoat,
                                                            Supplier<Item> furnaceBoat, Supplier<Item> largeBoat, boolean fireproof, boolean raft,
                                                            Operation<BoatloadBoatType> original) {
        Boat.Type base = spicedcider$baseType(id);
        if (base == null) return original.call(id, planks, boat, chestBoat, furnaceBoat, largeBoat, fireproof, raft);
        return new BoatloadBoatType(id, base, planks, boat, chestBoat, furnaceBoat, largeBoat, fireproof, raft);
    }

    @Unique
    private static @Nullable Boat.Type spicedcider$baseType(ResourceLocation id) {
        String name = (id.getNamespace() + "_" + id.getPath()).toUpperCase(Locale.ROOT);
        for (Boat.Type type : Boat.Type.values()) {
            if (type.name().equals(name)) return type;
        }
        return null;
    }
}
