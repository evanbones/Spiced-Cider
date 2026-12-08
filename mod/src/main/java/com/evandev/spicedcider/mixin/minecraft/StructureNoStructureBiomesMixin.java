package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.registry.ModTags;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;
import java.util.function.Predicate;

@Mixin(Structure.class)
public class StructureNoStructureBiomesMixin {
    @Unique
    private static final ThreadLocal<Structure> spicedcider$current = new ThreadLocal<>();

    @Inject(method = "findValidGenerationPoint", at = @At("HEAD"))
    private void spicedcider$rememberStructure(Structure.GenerationContext context, CallbackInfoReturnable<Optional<Structure.GenerationStub>> cir) {
        spicedcider$current.set((Structure) (Object) this);
    }

    @Inject(method = "findValidGenerationPoint", at = @At("RETURN"))
    private void spicedcider$forgetStructure(Structure.GenerationContext context, CallbackInfoReturnable<Optional<Structure.GenerationStub>> cir) {
        spicedcider$current.remove();
    }

    @WrapOperation(method = "isValidBiome", at = @At(value = "INVOKE", target = "Ljava/util/function/Predicate;test(Ljava/lang/Object;)Z"))
    private static boolean spicedcider$noStructureBiomes(Predicate<Holder<Biome>> predicate, Object biome, Operation<Boolean> original, Structure.GenerationStub stub, Structure.GenerationContext context) {
        if (biome instanceof Holder<?> holder && holder.unwrapKey().isPresent() && ((Holder<Biome>) holder).is(ModTags.Biomes.NO_STRUCTURES) && !spicedcider$exempt(context)) return false;
        return original.call(predicate, biome);
    }

    @Unique
    private static boolean spicedcider$exempt(Structure.GenerationContext context) {
        Structure structure = spicedcider$current.get();
        if (structure == null) return false;
        return context.registryAccess().registryOrThrow(Registries.STRUCTURE).wrapAsHolder(structure).is(ModTags.Structures.IGNORES_NO_STRUCTURE_BIOMES);
    }
}
