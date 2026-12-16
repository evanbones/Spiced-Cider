package com.evandev.spicedcider.mixin.chatheads;

import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@IfModLoaded("chat_heads")
@Mixin(targets = "dzwdz.chat_heads.ChatHeads", remap = false)
public class ChatHeadsHatMixin {
    @ModifyVariable(method = "renderChatHead(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/client/multiplayer/PlayerInfo;FZ)V", at = @At("STORE"), name = "showHat")
    private static boolean spicedcider$hatForUnloadedPlayers(boolean drawHat, @Local Player player) {
        return drawHat || player == null;
    }
}
