package com.evandev.spicedcider.mixin.everycomp;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Supplier;

@IfModLoaded("everycomp")
@Mixin(targets = "net.mehvahdjukaar.every_compat.modules.neoforge.abnormal.BoatLoadModule", remap = false)
public class BoatloadRaftTypeMixin {

    @ModifyArg(method = "/^lambda\\$getBoatType\\$\\d+$/", at = @At(value = "INVOKE",
            target = "Lcom/teamabnormals/boatload/core/api/BoatloadBoatType;<init>(Lnet/minecraft/resources/ResourceLocation;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Supplier;ZZ)V"),
            index = 7)
    private boolean spicedcider$raftWoods(ResourceLocation id, Supplier<Item> planks, Supplier<Item> boat, Supplier<Item> chestBoat,
                                          Supplier<Item> furnaceBoat, Supplier<Item> largeBoat, boolean fireproof, boolean raft) {
        if (raft) return true;
        Item item = boat.get();
        return item != null && BuiltInRegistries.ITEM.getKey(item).getPath().endsWith("_raft");
    }
}
