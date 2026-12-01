package com.evandev.spicedcider.mixin.polytone;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.tazer.offgrid.world.Cell;
import dev.tazer.offgrid.world.OffgridIndex;
import dev.tazer.offgrid.world.Overlay;
import dev.tazer.offgrid.world.OverlayContext;
import net.mehvahdjukaar.polytone.Polytone;
import net.mehvahdjukaar.polytone.content.block.TickSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("polytone")
@IfModLoaded("offgrid")
@Mixin(ClientLevel.class)
public class ClientLevelOverlayTickersMixin {

    @WrapOperation(method = "doAnimateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;animateTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"))
    private void spicedcider$overlayTickers(Block block, BlockState state, Level level, BlockPos pos, RandomSource random, Operation<Void> original) {
        original.call(block, state, level, pos, random);
        OffgridIndex index = OffgridIndex.of(level);
        Cell cell = index == null ? null : index.getCell(pos);
        if (cell == null || !cell.hasOverlays()) return;
        BlockPos host = pos.immutable();
        for (Overlay overlay : cell.overlays()) {
            OverlayContext.run(level, host, overlay, () -> Polytone.BLOCK_MODIFIERS.runTickers(overlay.getState(), level, host, TickSource.ANIMATE_TICK));
        }
    }
}
