package com.evandev.spicedcider.compat.iteminteractions;

import com.evandev.spicedcider.compat.cavernsandchasms.PackingContainers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.teamabnormals.caverns_and_chasms.common.item.component.PackingContainerContents;
import com.teamabnormals.caverns_and_chasms.core.registry.CCDataComponents;
import fuzs.iteminteractions.api.v1.DyeBackedColor;
import fuzs.iteminteractions.api.v1.provider.ItemContentsProvider;
import fuzs.iteminteractions.api.v1.provider.impl.BundleProvider;
import fuzs.iteminteractions.api.v1.tooltip.BundleContentsTooltip;
import fuzs.puzzleslib.api.container.v1.ContainerMenuHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.math.Fraction;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class PackingContainerProvider extends BundleProvider {
    public static final MapCodec<PackingContainerProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            backgroundColorCodec()
    ).apply(instance, color -> new PackingContainerProvider(color.orElse(null))));

    public PackingContainerProvider(@Nullable DyeBackedColor color) {
        super(1, color);
    }

    private static PackingContainerContents contents(ItemStack containerStack) {
        return containerStack.getOrDefault(CCDataComponents.PACKING_CONTAINER_CONTENTS.get(), PackingContainerContents.EMPTY);
    }

    @Override
    public boolean hasContents(ItemStack containerStack) {
        return !contents(containerStack).isEmpty();
    }

    @Override
    public SimpleContainer getItemContainer(ItemStack containerStack, Player player, boolean allowSaving) {
        PackingContainerContents contents = contents(containerStack);
        List<ItemStack> stacks = new ArrayList<>();
        if (!contents.isEmpty()) {
            ItemStack prototype = contents.items();
            int perStack = prototype.getMaxStackSize();
            for (int left = contents.count(); left > 0; left -= perStack) {
                stacks.add(prototype.copyWithCount(Math.min(perStack, left)));
            }
        }
        stacks.add(ItemStack.EMPTY);
        NonNullList<ItemStack> items = NonNullList.of(ItemStack.EMPTY, stacks.toArray(ItemStack[]::new));
        return ContainerMenuHelper.createListBackedContainer(items, allowSaving ? container -> {
            ItemStack prototype = ItemStack.EMPTY;
            int count = 0;
            for (ItemStack stack : items) {
                if (stack.isEmpty()) continue;
                if (prototype.isEmpty()) prototype = stack.copyWithCount(1);
                if (ItemStack.isSameItemSameComponents(prototype, stack)) count += stack.getCount();
            }
            containerStack.set(CCDataComponents.PACKING_CONTAINER_CONTENTS.get(),
                    count == 0 ? PackingContainerContents.EMPTY : new PackingContainerContents(prototype, count));
        } : null);
    }

    @Override
    public boolean isItemAllowedInContainer(ItemStack stackToAdd) {
        return stackToAdd.getItem().canFitInsideContainerItems() && super.isItemAllowedInContainer(stackToAdd);
    }

    @Override
    public int getMaxAmountToAdd(ItemStack containerStack, ItemStack stackToAdd, Player player) {
        if (!this.isItemAllowedInContainer(stackToAdd)) return 0;
        PackingContainerContents contents = contents(containerStack);
        if (!contents.isEmpty() && !ItemStack.isSameItemSameComponents(contents.items(), stackToAdd)) return 0;
        Fraction left = Fraction.ONE.subtract(contents.weight());
        return Math.max(0, left.divideBy(PackingContainerContents.getWeight(stackToAdd)).intValue());
    }

    @Override
    public Fraction computeContentWeight(ItemStack containerStack, Player player) {
        return contents(containerStack).weight();
    }

    @Override
    public TooltipComponent createTooltipImageComponent(ItemStack containerStack, Player player, NonNullList<ItemStack> items) {
        return new BundleContentsTooltip(items, contents(containerStack).weight().compareTo(Fraction.ONE) >= 0, this.getBackgroundColor());
    }

    @Override
    public ItemContentsProvider.Type getType() {
        return ItemInteractionsCompat.PACKING_CONTAINER.value();
    }
}
