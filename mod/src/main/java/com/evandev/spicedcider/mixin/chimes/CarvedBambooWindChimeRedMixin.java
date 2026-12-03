package com.evandev.spicedcider.mixin.chimes;

import com.cicada.chimes.block.CarvedBambooWindChimeBlock;
import com.cicada.chimes.block.ChimesBlocks;
import com.evandev.spicedcider.compat.chimes.RedBambooChimes;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("chimes")
@Mixin(value = CarvedBambooWindChimeBlock.class, remap = false)
public class CarvedBambooWindChimeRedMixin {

    @WrapOperation(method = {"getShape", "animateTick", "playChimeSound", "playTieSound"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean spicedcider$redCountsAsBamboo(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || (block == ChimesBlocks.BAMBOO_WIND_CHIME && RedBambooChimes.isRed(state));
    }

    @ModifyExpressionValue(method = "updateShape", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getBlock()Lnet/minecraft/world/level/block/Block;"))
    private Block spicedcider$redHalvesLink(Block block) {
        return RedBambooChimes.asBambooEquivalent(block);
    }
}
