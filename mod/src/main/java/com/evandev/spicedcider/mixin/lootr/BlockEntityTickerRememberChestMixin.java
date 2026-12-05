package com.evandev.spicedcider.mixin.lootr;

import com.evandev.spicedcider.compat.lootr.LootrOriginalChest;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import noobanidus.mods.lootr.common.api.adapter.ILootrDataAdapter;
import noobanidus.mods.lootr.common.block.entity.BlockEntityTicker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("lootr")
@Mixin(BlockEntityTicker.class)
public abstract class BlockEntityTickerRememberChestMixin {
    @Inject(method = "replaceEntity", at = @At("HEAD"))
    private static void spicedcider$rememberChest(ServerLevel level, BlockPos pos, ILootrDataAdapter<BlockEntity> adapter, BlockEntity original,
                                                  BlockState replacement, ResourceKey<LootTable> table, long seed, CallbackInfo ci) {
        LootrOriginalChest.remember(original);
    }
}
