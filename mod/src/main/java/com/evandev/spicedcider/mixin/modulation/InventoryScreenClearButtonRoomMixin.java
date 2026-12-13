package com.evandev.spicedcider.mixin.modulation;

import com.evandev.modulation.modules.vanilla.VanillaGuiModule;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("modulation")
@Mixin(value = InventoryScreen.class, priority = 900)
public abstract class InventoryScreenClearButtonRoomMixin extends EffectRenderingInventoryScreen<InventoryMenu> {
    private static final int SPICEDCIDER$CLEAR_BUTTON_OVERHANG = 25;

    public InventoryScreenClearButtonRoomMixin(InventoryMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void spicedcider$makeRoomForClearButton(CallbackInfo ci) {
        if (this.minecraft == null || this.minecraft.player == null || !this.minecraft.player.hasInfiniteMaterials()) return;
        if (!VanillaGuiModule.DISABLE_CREATIVE_INVENTORY.on() || !VanillaGuiModule.CREATIVE_DELETION_BUTTON.on()) return;
        int needed = this.imageHeight + SPICEDCIDER$CLEAR_BUTTON_OVERHANG;
        if (this.topPos + needed > this.height) this.topPos = Math.max(0, this.height - needed);
    }
}
