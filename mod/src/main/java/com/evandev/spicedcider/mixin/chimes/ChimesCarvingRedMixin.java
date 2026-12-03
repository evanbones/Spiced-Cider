package com.evandev.spicedcider.mixin.chimes;

import com.cicada.chimes.block.CarvedBambooWindChimeBlock;
import com.cicada.chimes.block.ChimesBlocks;
import com.cicada.chimes.event.EventsNeoForged;
import com.evandev.spicedcider.compat.chimes.RedBambooChimes;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("chimes")
@Mixin(value = EventsNeoForged.class, remap = false)
public class ChimesCarvingRedMixin {

    @WrapOperation(method = "rightClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private static boolean spicedcider$carveRed(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || (block == ChimesBlocks.BAMBOO_WIND_CHIME && RedBambooChimes.isRed(state));
    }

    @WrapOperation(method = "rightClick", at = @At(value = "INVOKE", target = "Lcom/cicada/chimes/block/CarvedBambooWindChimeBlock;withPropertiesOf(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private static BlockState spicedcider$carvedRed(CarvedBambooWindChimeBlock carved, BlockState state, Operation<BlockState> original) {
        if (RedBambooChimes.isRed(state)) return RedBambooChimes.CARVED_CHIMES.get().withPropertiesOf(state);
        return original.call(carved, state);
    }
}
