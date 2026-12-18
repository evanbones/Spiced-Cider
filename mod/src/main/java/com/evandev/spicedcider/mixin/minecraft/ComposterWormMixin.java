package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.worm.ComposterWorms;
import com.evandev.spicedcider.registry.ModItems;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ComposterBlock.class)
public class ComposterWormMixin {

    @WrapMethod(method = "empty")
    private static BlockState spicedcider$popWorms(Entity entity, BlockState state, LevelAccessor accessor, BlockPos pos, Operation<BlockState> original) {
        BlockState current = accessor.getBlockState(pos);
        boolean ready = current.hasProperty(ComposterBlock.LEVEL) && current.getValue(ComposterBlock.LEVEL) == ComposterBlock.READY;
        BlockState result = original.call(entity, state, accessor, pos);
        if (ready && accessor instanceof Level level && !level.isClientSide && SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.composterWorms, true) && level.random.nextFloat() < 0.3F) {
            ItemStack stack = new ItemStack(ModItems.WORM.get(), 1 + level.random.nextInt(2));
            ComposterWorms.deliver(level, pos, stack, entity == null);
        }
        return result;
    }
}
