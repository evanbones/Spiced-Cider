package com.evandev.spicedcider.mixin.manuallabour;

import com.evandev.manual_labour.recipe.MortarProcess;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.infrastructure.config.AllConfigs;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.world.level.Level;
import com.evandev.manual_labour.foundation.recipe.HeatCondition;

import java.util.Optional;
import java.util.function.Predicate;

@IfModLoaded(value = "manual_labour", minVersion = "2.9.0")
@Mixin(targets = "com.evandev.manual_labour.compat.create.impl.CreateIntegrationImpl")
public class MortarCreateBrewingMixin {

    @WrapMethod(method = "findMortarBrewing")
    private static Optional<MortarProcess> spicedcider$followMixerBrewing(Level level, HeatCondition heat, Predicate<MortarProcess> canRun, Operation<Optional<MortarProcess>> original) {
        return AllConfigs.server().recipes.allowBrewingInMixer.get() ? original.call(level, heat, canRun) : Optional.empty();
    }
}
