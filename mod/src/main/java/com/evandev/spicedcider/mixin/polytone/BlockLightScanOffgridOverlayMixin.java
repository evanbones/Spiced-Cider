package com.evandev.spicedcider.mixin.polytone;

import com.evandev.spicedcider.compat.polytone.OverlayLightPos;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.tazer.offgrid.world.Cells;
import dev.tazer.offgrid.world.OffgridIndex;
import dev.tazer.offgrid.world.Overlay;
import net.mehvahdjukaar.polytone.Polytone;
import net.mehvahdjukaar.polytone.content.shaders.light.ColoredLightsManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;

@IfModLoaded("polytone")
@IfModLoaded("offgrid")
@Mixin(targets = "net.mehvahdjukaar.polytone.content.shaders.light.BlockLightSource$Scan", remap = false)
public class BlockLightScanOffgridOverlayMixin {
    @Unique
    private static MethodHandle spicedcider$record;

    @Shadow
    @Final
    private List<Object> found;

    @Shadow
    @Final
    private RandomSource random;

    @Inject(method = "offer", at = @At("HEAD"))
    private void spicedcider$offerOverlays(int x, int y, int z, BlockState state, CallbackInfo ci) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !OffgridIndex.hasCell(level, x, y, z)) return;
        try {
            BlockPos host = new BlockPos(x, y, z);
            for (Overlay overlay : Cells.overlays(level, host)) {
                BlockState overlayState = overlay.getState();
                BlockState lightState = Polytone.COLORED_LIGHTS.lightStateOf(overlayState);
                List<ColoredLightsManager.BlockRule> rules = Polytone.COLORED_LIGHTS.getBlockLights(lightState.getBlock());
                if (rules == null) continue;
                for (ColoredLightsManager.BlockRule rule : rules) {
                    if (rule.matches(lightState, random)) {
                        found.add(spicedcider$record().invoke(new OverlayLightPos(host, overlay.getOffset()), overlayState, lightState, rule));
                        break;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @Unique
    private static MethodHandle spicedcider$record() throws ReflectiveOperationException {
        if (spicedcider$record == null) {
            Class<?> type = Class.forName("net.mehvahdjukaar.polytone.content.shaders.light.BlockLightSource$LitBlockRecord");
            spicedcider$record = MethodHandles.privateLookupIn(type, MethodHandles.lookup())
                    .findConstructor(type, MethodType.methodType(void.class, BlockPos.class, BlockState.class, BlockState.class, ColoredLightsManager.BlockRule.class))
                    .asType(MethodType.methodType(Object.class, BlockPos.class, BlockState.class, BlockState.class, ColoredLightsManager.BlockRule.class));
        }
        return spicedcider$record;
    }
}
