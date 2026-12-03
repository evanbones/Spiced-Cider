package com.evandev.spicedcider.mixin.fieldguide;

import com.farcr.nomansland.common.entity.living_pot.LivingPot;
import com.farcr.nomansland.common.registry.NMLRegistries;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("fieldguide")
@IfModLoaded("nomansland")
@Mixin(targets = "com.evandev.fieldguide.util.DummyEntities", remap = false)
public class DummyLivingPotVariantMixin {

    @Unique
    private static final ResourceLocation spicedcider$DISPLAY_POT = ResourceLocation.fromNamespaceAndPath("nomansland", "ancient_pot_small_1");

    @ModifyReturnValue(method = "create", at = @At("RETURN"))
    private static Entity spicedcider$livingPotShowsItsBody(Entity entity, EntityType<?> type, Level level) {
        if (entity instanceof LivingPot pot && pot.getVariant() == null) {
            level.registryAccess().registry(NMLRegistries.POT_VARIANT_KEY)
                    .flatMap(registry -> registry.getOptional(spicedcider$DISPLAY_POT))
                    .ifPresent(variant -> pot.setVariant(variant, pot.getBlockState()));
        }
        return entity;
    }
}
