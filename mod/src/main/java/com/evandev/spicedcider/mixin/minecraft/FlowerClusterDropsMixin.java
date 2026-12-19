package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.flowers.FlowerClusters;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(BlockBehaviour.class)
public abstract class FlowerClusterDropsMixin {
    @ModifyReturnValue(method = "getDrops", at = @At("RETURN"))
    private List<ItemStack> spicedcider$dropEachFlower(List<ItemStack> drops, BlockState state, LootParams.Builder params) {
        int count = FlowerClusters.count(state);
        if (count <= 1) return drops;
        Item flower = state.getBlock().asItem();
        for (ItemStack stack : drops) {
            if (stack.is(flower)) stack.setCount(stack.getCount() * count);
        }
        return drops;
    }
}
