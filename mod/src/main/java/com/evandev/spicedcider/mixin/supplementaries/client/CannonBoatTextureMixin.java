package com.evandev.spicedcider.mixin.supplementaries.client;

import com.evandev.spicedcider.compat.supplementaries.CannonBoatWoods;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("supplementaries")
@Mixin(targets = "net.mehvahdjukaar.supplementaries.dynamicpack.ModClientDynamicResources", remap = false)
public class CannonBoatTextureMixin {

    @WrapOperation(method = "createBoatItemTexture",
            at = @At(value = "INVOKE", target = "Lnet/mehvahdjukaar/moonlight/api/set/wood/WoodType;getItemOfThis(Ljava/lang/String;)Lnet/minecraft/world/item/Item;"), require = 0)
    private Item spicedcider$foreignBoat(WoodType wood, String key, Operation<Item> original) {
        Item item = original.call(wood, key);
        if (item == null && "boat".equals(key)) {
            Item boat = CannonBoatWoods.boat(wood);
            if (boat != null) return boat;
        }
        return item;
    }
}
