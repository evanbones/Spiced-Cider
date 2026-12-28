package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.registry.ModTags;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockItem.class)
public class BlockItemPlacedUnlitMixin {

    @ModifyReturnValue(method = "getPlacementState", at = @At("RETURN"))
    private BlockState spicedcider$placeUnlit(BlockState state) {
        if (state == null || !state.is(ModTags.Blocks.PLACED_UNLIT) || !state.getOptionalValue(BlockStateProperties.LIT).orElse(false)) return state;
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.unlitBraziers, false) ? state.setValue(BlockStateProperties.LIT, false) : state;
    }
}
