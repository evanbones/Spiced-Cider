package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.entities.pathfinder.PathfinderQuillSync;
import com.evandev.spicedcider.entities.pathfinder.PathfinderQuills;
import com.evandev.spicedcider.networking.PathfinderQuillsPayload.Quill;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@IfModLoaded("supplementaries")
@IfModLoaded("quark")
@Mixin(value = CreativeModeTab.class, priority = 1100)
public abstract class CreativeModeTabExplorerQuillsMixin {
    @Shadow
    private Collection<ItemStack> displayItems;
    @Shadow
    private Set<ItemStack> displayItemsSearchTab;

    @Inject(method = "buildContents", at = @At("TAIL"))
    private void spicedcider$addExplorerQuills(CreativeModeTab.ItemDisplayParameters parameters, CallbackInfo ci) {
        if ((Object) this != BuiltInRegistries.CREATIVE_MODE_TAB.get(CreativeModeTabs.TOOLS_AND_UTILITIES)) return;
        List<Quill> quills = PathfinderQuillSync.received();
        if (quills.isEmpty()) return;
        Item cartographers = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("supplementaries", "cartographers_quill"));

        Set<ResourceLocation> listed = new HashSet<>();
        for (ItemStack stack : displayItems) {
            if (stack.is(cartographers)) {
                ResourceLocation target = PathfinderQuills.structureTarget(stack);
                if (target != null) listed.add(target);
            }
        }
        List<ItemStack> added = new ArrayList<>();
        for (Quill quill : quills) {
            if (!quill.stack().is(cartographers) || quill.structures().stream().anyMatch(listed::contains)) continue;
            added.add(quill.stack().copy());
        }
        if (added.isEmpty()) return;

        Collection<ItemStack> newDisplay = ItemStackLinkedSet.createTypeAndComponentsSet();
        newDisplay.addAll(spicedcider$insertAfterLast(displayItems, cartographers, added));
        displayItems = newDisplay;
        Set<ItemStack> newSearch = ItemStackLinkedSet.createTypeAndComponentsSet();
        newSearch.addAll(spicedcider$insertAfterLast(displayItemsSearchTab, cartographers, added));
        displayItemsSearchTab = newSearch;
    }

    private static List<ItemStack> spicedcider$insertAfterLast(Collection<ItemStack> items, Item anchor, List<ItemStack> added) {
        List<ItemStack> list = new ArrayList<>(items);
        int index = list.size();
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).is(anchor)) {
                index = i + 1;
                break;
            }
        }
        list.addAll(index, added);
        return list;
    }
}
