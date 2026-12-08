package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.loot.DisabledStructures;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;

@Mixin(value = ExplorationMapFunction.class, priority = 1500)
public abstract class ExplorationMapDisabledStructureMixin {
    @Shadow
    @Final
    private TagKey<Structure> destination;

    @WrapMethod(method = "run")
    private ItemStack spicedcider$skipDisabledDestinations(ItemStack stack, LootContext context, Operation<ItemStack> original) {
        Optional<HolderSet.Named<Structure>> targets = context.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE).getTag(destination);
        if (targets.isPresent() && targets.get().size() > 0 && targets.get().stream().allMatch(DisabledStructures::isDisabled)) return ItemStack.EMPTY;
        return original.call(stack, context);
    }
}
