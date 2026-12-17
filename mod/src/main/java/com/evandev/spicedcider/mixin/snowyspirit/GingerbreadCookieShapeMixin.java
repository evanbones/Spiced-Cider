package com.evandev.spicedcider.mixin.snowyspirit;

import com.evandev.spicedcider.client.gui.TooltipRendering;
import com.evandev.spicedcider.registry.ModDataComponents;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.snowyspirit.reg.ClientRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("snowyspirit")
@Mixin(ClientRegistry.class)
public abstract class GingerbreadCookieShapeMixin {

    @WrapMethod(method = "lambda$setup$0")
    private static float stableShapeForFakeItems(ItemStack stack, ClientLevel level, LivingEntity entity, int seed, Operation<Float> original) {
        Integer shape = stack.get(ModDataComponents.COOKIE_SHAPE.get());
        if (shape != null) return shape / 3.0F;
        if (entity == null && seed == 0) return 0.0F;
        if (TooltipRendering.active()) return Math.floorMod(seed, 4) / 3.0F;
        return original.call(stack, level, entity, seed);
    }
}
