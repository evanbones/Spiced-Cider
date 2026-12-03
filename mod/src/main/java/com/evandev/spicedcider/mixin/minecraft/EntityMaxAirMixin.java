package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.handler.TurtleHelmetAirEvents;
import com.evandev.spicedcider.registry.ModAttributes;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class EntityMaxAirMixin {
    @ModifyReturnValue(method = "getMaxAirSupply", at = @At("RETURN"))
    private int spicedcider$maxAirAttribute(int original) {
        if (!((Object) this instanceof LivingEntity living) || living.getAttributes() == null) return original;
        AttributeInstance maxAir = living.getAttribute(ModAttributes.MAX_AIR);
        if (maxAir == null) return original;
        return original + (int) Math.round((maxAir.getValue() - TurtleHelmetAirEvents.DEFAULT_BUBBLES) * TurtleHelmetAirEvents.TICKS_PER_BUBBLE);
    }
}
