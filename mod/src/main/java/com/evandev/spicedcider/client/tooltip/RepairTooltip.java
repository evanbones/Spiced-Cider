package com.evandev.spicedcider.client.tooltip;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record RepairTooltip(List<List<ItemStack>> materials, boolean sharpenable) implements TooltipComponent {
}
