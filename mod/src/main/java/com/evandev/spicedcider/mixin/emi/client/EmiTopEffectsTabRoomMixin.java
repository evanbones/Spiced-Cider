package com.evandev.spicedcider.mixin.emi.client;

import com.evandev.spicedcider.client.inventory.InventoryTabButton;
import com.evandev.spicedcider.client.inventory.InventoryTabs;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@IfModLoaded("emi")
@Mixin(value = EffectRenderingInventoryScreen.class, priority = 1500)
public abstract class EmiTopEffectsTabRoomMixin<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    @Unique
    private static final int SPICEDCIDER$EFFECT_HEIGHT = 34;

    private EmiTopEffectsTabRoomMixin(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @WrapMethod(method = "emi$drawCenteredEffects", remap = false)
    private void spicedcider$clearInventoryTabs(GuiGraphics graphics, int mouseX, int mouseY, Operation<Void> original) {
        int shift = this.spicedcider$tabShift();
        if (shift == 0) {
            original.call(graphics, mouseX, mouseY);
            return;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, shift, 0.0F);
        original.call(graphics, mouseX, mouseY - shift);
        graphics.pose().popPose();
    }

    @Unique
    private int spicedcider$tabShift() {
        if (!((Object) this instanceof InventoryScreen) || !InventoryTabs.enabled() || this.topPos < InventoryTabButton.TOP_ROOM) return 0;
        if (this.topPos >= InventoryTabButton.TOP_ROOM + SPICEDCIDER$EFFECT_HEIGHT) return -InventoryTabButton.TOP_ROOM;
        if (this.height - this.topPos - this.imageHeight >= SPICEDCIDER$EFFECT_HEIGHT) return this.imageHeight + SPICEDCIDER$EFFECT_HEIGHT;
        return 0;
    }
}
