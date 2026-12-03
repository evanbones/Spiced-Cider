package com.evandev.spicedcider.mixin.reliablebackpacks;

import com.evandev.spicedcider.compat.reliablebackpacks.WornBackpackSlot;
import com.evandev.spicedcider.compat.reliablebackpacks.WornBackpackSlots;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("reliable_backpacks")
@Mixin(AbstractContainerScreen.class)
public abstract class WorkstationScreenBackpackMixin extends Screen {
    @Unique
    private static final int INVENTORY_HEIGHT = 83;

    @Shadow
    @Final
    protected AbstractContainerMenu menu;

    @Shadow
    protected int imageHeight;

    @Shadow
    protected int topPos;

    @Unique
    private int spicedcider$baseHeight = -1;

    @Unique
    private boolean spicedcider$expanded;

    protected WorkstationScreenBackpackMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("HEAD"))
    private void spicedcider$sizeForBackpack(CallbackInfo ci) {
        if (!WornBackpackSlots.hasWorkstationRows(this.menu)) return;
        if (this.spicedcider$baseHeight < 0) this.spicedcider$baseHeight = this.imageHeight;
        this.spicedcider$expanded = WornBackpackSlots.isOpen(this.menu);
        this.imageHeight = this.spicedcider$baseHeight + (this.spicedcider$expanded ? WornBackpackSlot.ROWS_OFFSET : 0);
        WornBackpackSlots.layout(this.menu, this.spicedcider$expanded);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void spicedcider$resizeOnBackpackChange(CallbackInfo ci) {
        if (this.spicedcider$baseHeight >= 0 && WornBackpackSlots.isOpen(this.menu) != this.spicedcider$expanded) {
            this.rebuildWidgets();
        }
    }

    @WrapOperation(method = "renderBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V"))
    private void spicedcider$drawBackpackRows(AbstractContainerScreen<?> screen, GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY, Operation<Void> original) {
        if (this.spicedcider$baseHeight < 0 || !this.spicedcider$expanded) {
            original.call(screen, guiGraphics, partialTick, mouseX, mouseY);
            return;
        }
        this.spicedcider$placeRecipeButtons();
        int split = this.topPos + this.spicedcider$baseHeight - INVENTORY_HEIGHT + WornBackpackSlot.ROWS_OFFSET;
        guiGraphics.enableScissor(0, 0, this.width, split);
        original.call(screen, guiGraphics, partialTick, mouseX, mouseY);
        guiGraphics.disableScissor();
        guiGraphics.enableScissor(0, split, this.width, this.topPos + this.imageHeight);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0F, WornBackpackSlot.ROWS_OFFSET, 0.0F);
        original.call(screen, guiGraphics, partialTick, mouseX, mouseY);
        guiGraphics.pose().popPose();
        guiGraphics.disableScissor();
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderLabels(Lnet/minecraft/client/gui/GuiGraphics;II)V"))
    private void spicedcider$labelsAtBaseHeight(AbstractContainerScreen<?> screen, GuiGraphics guiGraphics, int mouseX, int mouseY, Operation<Void> original) {
        if (this.spicedcider$baseHeight < 0 || !this.spicedcider$expanded) {
            original.call(screen, guiGraphics, mouseX, mouseY);
            return;
        }
        int expandedHeight = this.imageHeight;
        this.imageHeight = this.spicedcider$baseHeight;
        try {
            original.call(screen, guiGraphics, mouseX, mouseY);
        } finally {
            this.imageHeight = expandedHeight;
        }
    }

    @Unique
    private void spicedcider$placeRecipeButtons() {
        int anchor = this.height / 2 - 49;
        int shifted = anchor - WornBackpackSlot.SCREEN_SHIFT;
        for (GuiEventListener child : this.children()) {
            if (child instanceof ImageButton button && (button.getY() == anchor || button.getY() == shifted)) {
                button.setY(shifted);
            }
        }
    }
}
