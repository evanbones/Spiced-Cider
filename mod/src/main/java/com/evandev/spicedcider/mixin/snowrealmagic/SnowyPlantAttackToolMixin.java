package com.evandev.spicedcider.mixin.snowrealmagic;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("snowrealmagic")
@Mixin(targets = "snownee.snow.block.SRMSnowLayerBlock", remap = false)
public class SnowyPlantAttackToolMixin {
    @WrapOperation(
            method = "attack",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V"
            )
    )
    private void spicedcider$dropWithHeldTool(BlockState state, Level level, BlockPos pos, BlockEntity blockEntity, Entity entity, ItemStack tool,
                                              Operation<Void> original, @Local(argsOnly = true) Player player) {
        original.call(state, level, pos, blockEntity, entity, player.getMainHandItem());
    }
}
