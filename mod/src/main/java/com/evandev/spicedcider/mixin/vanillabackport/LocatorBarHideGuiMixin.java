package com.evandev.spicedcider.mixin.vanillabackport;

import com.blackgear.vanillabackport.client.api.modules.waypoints.ClientWaypointManager;
import com.blackgear.vanillabackport.client.api.modules.waypoints.LocatorBarRenderer;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("vanillabackport")
@Mixin(LocatorBarRenderer.class)
public class LocatorBarHideGuiMixin {

    @Unique
    private int spicedcider$activeConnection;

    @ModifyReturnValue(method = "shouldSkipRendering", at = @At("RETURN"))
    private boolean spicedcider$hideWithGui(boolean skip) {
        return skip || Minecraft.getInstance().options.hideGui;
    }

    @WrapOperation(method = "shouldSkipRendering", at = @At(value = "INVOKE", target = "Lcom/blackgear/vanillabackport/client/api/modules/waypoints/ClientWaypointManager;hasWaypoints()Z"))
    private boolean spicedcider$keepWhileOthersOnline(ClientWaypointManager manager, Operation<Boolean> original) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (original.call(manager)) {
            this.spicedcider$activeConnection = System.identityHashCode(connection);
            return true;
        }
        return connection != null && System.identityHashCode(connection) == this.spicedcider$activeConnection && connection.getListedOnlinePlayers().size() > 1;
    }
}
