package com.evandev.spicedcider.mixin.bountifulfares;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.hecco.bountifulfares.definition.block.custom.FallenWalnutsBlock;
import net.hecco.bountifulfares.definition.block.custom.HangingWalnutsBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("bountifulfares")
@Mixin({HangingWalnutsBlock.class, FallenWalnutsBlock.class})
public class WalnutsCloneItemMixin {
    @Unique
    private static final ResourceLocation spicedcider$NML_WALNUTS = ResourceLocation.fromNamespaceAndPath("nomansland", "walnuts");

    @Inject(method = "getCloneItemStack", at = @At("HEAD"), cancellable = true)
    private void spicedcider$nmlWalnuts(LevelReader level, BlockPos pos, BlockState state, CallbackInfoReturnable<ItemStack> cir) {
        BuiltInRegistries.ITEM.getOptional(spicedcider$NML_WALNUTS).ifPresent(item -> cir.setReturnValue(new ItemStack(item)));
    }
}
