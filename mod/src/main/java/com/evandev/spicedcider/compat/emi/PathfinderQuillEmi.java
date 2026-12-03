package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.entities.pathfinder.PathfinderQuillSync;
import com.evandev.spicedcider.entities.pathfinder.PathfinderQuills;
import com.evandev.spicedcider.networking.PathfinderQuillsPayload.Quill;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.registry.EmiStackList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PathfinderQuillEmi {
    private static final ResourceLocation CARTOGRAPHERS_QUILL = ResourceLocation.fromNamespaceAndPath("supplementaries", "cartographers_quill");
    private static final ResourceLocation PATHFINDERS_QUILL = ResourceLocation.fromNamespaceAndPath("quark", "pathfinders_quill");

    static void register(EmiRegistry registry) {
        Item cartographers = BuiltInRegistries.ITEM.get(CARTOGRAPHERS_QUILL);
        Item pathfinders = BuiltInRegistries.ITEM.get(PATHFINDERS_QUILL);
        registry.setDefaultComparison(pathfinders, Comparison.compareComponents());
        List<Quill> quills = PathfinderQuillSync.received();
        if (quills.isEmpty()) return;

        Set<ResourceLocation> listedStructures = new HashSet<>();
        EmiStack anchor = null;
        for (EmiStack stack : EmiStackList.stacks) {
            ItemStack item = stack.getItemStack();
            if (item.is(cartographers)) {
                anchor = stack;
                ResourceLocation target = PathfinderQuills.structureTarget(item);
                if (target != null) listedStructures.add(target);
            } else if (anchor == null && item.is(pathfinders)) {
                anchor = stack;
            }
        }

        List<ItemStack> biomeQuills = quills.stream().map(Quill::stack).filter(stack -> stack.is(pathfinders)).toList();
        registry.removeEmiStacks(stack -> stack.getItemStack().is(pathfinders)
                && biomeQuills.stream().noneMatch(quill -> ItemStack.isSameItemSameComponents(quill, stack.getItemStack())));

        for (Quill quill : quills) {
            if (quill.structures().stream().anyMatch(listedStructures::contains)) continue;
            EmiStack stack = EmiStack.of(quill.stack());
            if (anchor == null) {
                registry.addEmiStack(stack);
            } else {
                EmiStack previous = anchor;
                registry.addEmiStackAfter(stack, other -> other == previous);
            }
            anchor = stack;
        }
    }
}
