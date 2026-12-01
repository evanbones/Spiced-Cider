package com.evandev.spicedcider.mixin.immersiveoverlays;

import com.evandev.spicedcider.compat.mapatlases.MinimapRoom;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("immersiveoverlays")
@IfModLoaded("map_atlases")
@Mixin(targets = "cc.cassian.immersiveoverlays.overlay.ClockOverlay", remap = false)
public class ClockOverlayMinimapRoomMixin {

    @ModifyExpressionValue(method = "renderGameOverlayEvent", at = @At(value = "FIELD", target = "Lcc/cassian/immersiveoverlays/config/ModConfig;clock_vertical_position:I"))
    private static int spicedcider$makeRoomForMinimap(int position) {
        return MinimapRoom.offset(position, "clock");
    }
}
