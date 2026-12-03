package com.evandev.spicedcider.mixin.supplementaries;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.moonlight.api.set.BlockType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.mehvahdjukaar.supplementaries.common.utils.BlockUtil;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("supplementaries")
@Mixin(value = BlockUtil.class, remap = false)
public class WrenchItemlessBlockMixin {

    @WrapOperation(method = "getRotatedState", at = @At(value = "INVOKE", target = "Lnet/mehvahdjukaar/moonlight/api/set/wood/WoodTypeRegistry;getBlockTypeOf(Lnet/minecraft/world/level/ItemLike;)Lnet/mehvahdjukaar/moonlight/api/set/BlockType;"))
    private static BlockType spicedcider$skipItemlessBlocks(WoodTypeRegistry registry, ItemLike block, Operation<BlockType> original) {
        if (block.asItem() == Items.AIR) return null;
        return original.call(registry, block);
    }
}
