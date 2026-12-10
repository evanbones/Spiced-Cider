package com.evandev.spicedcider.mixin.bountifulfares;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Set;

@IfModLoaded("bountifulfares")
@Mixin(value = BlockEntityType.class, priority = 2000)
public class BlockEntityTypeTrellisGuardMixin {
    private static final ResourceLocation TRELLIS = ResourceLocation.fromNamespaceAndPath("bountifulfares", "trellis_block_entity");
    private static volatile boolean spicedcider$trellisRegistered;

    @Shadow
    @Final
    private Set<Block> validBlocks;

    @WrapMethod(method = "isValid")
    private boolean spicedcider$skipUnregisteredTrellis(BlockState state, Operation<Boolean> original) {
        if (!spicedcider$trellisRegistered) {
            if (!BuiltInRegistries.BLOCK_ENTITY_TYPE.containsKey(TRELLIS)) {
                return this.validBlocks.contains(state.getBlock());
            }
            spicedcider$trellisRegistered = true;
        }
        return original.call(state);
    }
}
