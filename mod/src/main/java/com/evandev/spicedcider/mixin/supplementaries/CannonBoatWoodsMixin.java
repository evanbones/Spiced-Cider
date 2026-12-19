package com.evandev.spicedcider.mixin.supplementaries;

import com.evandev.spicedcider.compat.supplementaries.CannonBoatWoods;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("supplementaries")
@Mixin(targets = {
        "net.mehvahdjukaar.supplementaries.reg.RegUtils",
        "net.mehvahdjukaar.supplementaries.dynamicpack.ModServerDynamicResources"
}, remap = false)
public class CannonBoatWoodsMixin {

    @WrapOperation(method = {"registerCannonBoatItems", "lambda$addCannonBoatRecipes$1"},
            at = @At(value = "INVOKE", target = "Lnet/mehvahdjukaar/moonlight/api/set/wood/WoodType;getChild(Ljava/lang/String;)Ljava/lang/Object;"), require = 0)
    private static Object spicedcider$foreignBoat(WoodType wood, String key, Operation<Object> original) {
        Object child = original.call(wood, key);
        if (child == null && "boat".equals(key)) {
            Item boat = CannonBoatWoods.boat(wood);
            if (boat != null) return boat;
        }
        return child;
    }
}
