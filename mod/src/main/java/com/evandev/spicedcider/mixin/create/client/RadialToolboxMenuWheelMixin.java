package com.evandev.spicedcider.mixin.create.client;

import com.evandev.spicedcider.client.gui.ItemWheel;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.mojang.blaze3d.systems.RenderSystem;
import com.simibubi.create.content.equipment.toolbox.RadialToolboxMenu;
import com.simibubi.create.content.equipment.toolbox.ToolboxBlockEntity;
import com.simibubi.create.content.equipment.toolbox.ToolboxInventory;
import com.simibubi.create.foundation.gui.AllIcons;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@IfModLoaded("create")
@Mixin(value = RadialToolboxMenu.class, remap = false)
public abstract class RadialToolboxMenuWheelMixin {
    @Unique
    private static final int SPICEDCIDER$UNEQUIP = -5;
    @Unique
    private static final int SPICEDCIDER$DEPOSIT = -7;

    @Shadow
    private RadialToolboxMenu.State state;
    @Shadow
    private int hoveredSlot;
    @Shadow
    private boolean scrollMode;
    @Shadow
    private int scrollSlot;
    @Shadow
    private List<ToolboxBlockEntity> toolboxes;
    @Shadow
    private ToolboxBlockEntity selectedBox;

    @Unique
    private final ItemWheel spicedcider$wheel = new ItemWheel();
    @Unique
    private int spicedcider$lastMouseX = Integer.MIN_VALUE;
    @Unique
    private int spicedcider$lastMouseY = Integer.MIN_VALUE;

    @Inject(method = "renderWindow", at = @At("HEAD"), cancellable = true)
    private void spicedcider$renderWheel(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!ItemWheel.enabled()) return;
        ci.cancel();
        List<ItemWheel.Entry> entries = new ArrayList<>();
        List<Integer> ids = new ArrayList<>();
        this.spicedcider$collect(entries, ids);

        boolean moved = mouseX != this.spicedcider$lastMouseX || mouseY != this.spicedcider$lastMouseY;
        if (this.spicedcider$lastMouseX != Integer.MIN_VALUE && moved) this.scrollMode = false;
        this.spicedcider$lastMouseX = mouseX;
        this.spicedcider$lastMouseY = mouseY;
        if (this.scrollMode) {
            this.hoveredSlot = this.scrollSlot;
        } else {
            int pointed = ItemWheel.pointed(mouseX - graphics.guiWidth() / 2.0F, mouseY - graphics.guiHeight() / 2.0F, ids.size());
            this.hoveredSlot = pointed < 0 ? -1 : ids.get(pointed);
        }

        this.spicedcider$wheel.open(this.state, entries.size());
        Component idle = this.state == RadialToolboxMenu.State.DETACH ? Component.translatable("create.toolbox.outOfRange") : null;
        this.spicedcider$wheel.render(graphics, entries, ids.indexOf(this.hoveredSlot), idle, false);
    }

    @Unique
    private void spicedcider$collect(List<ItemWheel.Entry> entries, List<Integer> ids) {
        switch (this.state) {
            case DETACH -> spicedcider$add(entries, ids, SPICEDCIDER$UNEQUIP, icon -> AllIcons.I_DISABLE.render(icon, 0, 0),
                    Component.translatable("create.toolbox.detach").withStyle(ChatFormatting.GOLD));
            case SELECT_BOX -> {
                for (int index = 0; index < Math.min(8, this.toolboxes.size()); index++) {
                    ToolboxBlockEntity box = this.toolboxes.get(index);
                    ItemStack stack = spicedcider$toolbox(box.getColor());
                    spicedcider$add(entries, ids, index, icon -> icon.renderFakeItem(stack, 0, 0), box.getDisplayName());
                }
                spicedcider$add(entries, ids, SPICEDCIDER$DEPOSIT, icon -> AllIcons.I_TOOLBOX.render(icon, 0, 0),
                        Component.translatable("create.toolbox.depositAll").withStyle(ChatFormatting.GOLD));
            }
            case SELECT_ITEM, SELECT_ITEM_UNEQUIP -> {
                ToolboxInventory inventory = ((ToolboxBlockEntityAccessor) this.selectedBox).spicedcider$getInventory();
                List<ItemStack> filters = ((ToolboxInventoryAccessor) inventory).spicedcider$getFilters();
                for (int slot = 0; slot < filters.size(); slot++) {
                    ItemStack filter = filters.get(slot);
                    if (filter.isEmpty()) continue;
                    boolean stocked = !inventory.getStackInSlot(slot * ToolboxInventory.STACKS_PER_COMPARTMENT).isEmpty();
                    spicedcider$add(entries, ids, slot, icon -> spicedcider$renderTool(icon, filter, stocked),
                            stocked ? filter.getHoverName() : filter.getHoverName().copy().withStyle(ChatFormatting.DARK_GRAY));
                }
                if (this.state == RadialToolboxMenu.State.SELECT_ITEM_UNEQUIP) {
                    ItemStack held = Minecraft.getInstance().player == null ? ItemStack.EMPTY : Minecraft.getInstance().player.getMainHandItem();
                    spicedcider$add(entries, ids, SPICEDCIDER$UNEQUIP, icon -> AllIcons.I_FLIP.render(icon, 0, 0),
                            Component.translatable("create.toolbox.unequip", held.getHoverName()).withStyle(ChatFormatting.GOLD));
                }
                ItemStack box = spicedcider$toolbox(this.selectedBox == null ? DyeColor.BROWN : this.selectedBox.getColor());
                spicedcider$add(entries, ids, SPICEDCIDER$DEPOSIT, icon -> icon.renderFakeItem(box, 0, 0),
                        Component.translatable("create.toolbox.depositBox").withStyle(ChatFormatting.GOLD));
            }
        }
    }

    @Unique
    private static void spicedcider$add(List<ItemWheel.Entry> entries, List<Integer> ids, int id, Consumer<GuiGraphics> icon, Component name) {
        entries.add(new ItemWheel.Entry(icon, name));
        ids.add(id);
    }

    @Unique
    private static ItemStack spicedcider$toolbox(DyeColor color) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("create", color.getSerializedName() + "_toolbox")));
    }

    @Unique
    private static void spicedcider$renderTool(GuiGraphics graphics, ItemStack stack, boolean stocked) {
        if (!stocked) RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.35F);
        graphics.renderFakeItem(stack, 0, 0);
        graphics.flush();
        if (!stocked) RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
