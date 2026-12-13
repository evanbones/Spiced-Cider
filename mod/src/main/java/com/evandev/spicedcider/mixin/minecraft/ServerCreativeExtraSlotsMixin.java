package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.inventory.ExtraInventorySlot;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerCreativeExtraSlotsMixin {
    @Shadow
    public ServerPlayer player;

    @Inject(
            method = "handleSetCreativeModeSlot",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundSetCreativeModeSlotPacket;slotNum()S", ordinal = 0),
            cancellable = true
    )
    private void spicedcider$acceptExtraSlots(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
        int index = packet.slotNum();
        if (index <= 45 || index >= this.player.inventoryMenu.slots.size()) return;
        Slot slot = this.player.inventoryMenu.getSlot(index);
        if (!(slot instanceof ExtraInventorySlot) || !slot.isActive()) return;
        ItemStack stack = packet.itemStack();
        ci.cancel();
        if (!stack.isItemEnabled(this.player.level().enabledFeatures()) || stack.getCount() > stack.getMaxStackSize() || !stack.isEmpty() && !slot.mayPlace(stack)) {
            this.player.inventoryMenu.sendAllDataToRemote();
            return;
        }
        slot.setByPlayer(stack);
        this.player.inventoryMenu.broadcastChanges();
    }
}
