package com.evandev.spicedcider.mixin.bountifulfares;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.hecco.bountifulfares.definition.block.custom.HangingAppleBlock;
import net.hecco.bountifulfares.definition.block.custom.HangingGoldenAppleBlock;
import net.hecco.bountifulfares.definition.block.custom.HangingHoaryAppleBlock;
import net.hecco.bountifulfares.definition.block.custom.HangingLemonBlock;
import net.hecco.bountifulfares.definition.block.custom.HangingOrangeBlock;
import net.hecco.bountifulfares.definition.block.custom.HangingPlumBlock;
import net.hecco.bountifulfares.definition.block.custom.HangingWitheredGoldenAppleBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("bountifulfares")
@Mixin({HangingAppleBlock.class, HangingGoldenAppleBlock.class, HangingHoaryAppleBlock.class, HangingLemonBlock.class,
        HangingOrangeBlock.class, HangingPlumBlock.class, HangingWitheredGoldenAppleBlock.class})
public class HangingFruitNoCollisionMixin {
    @Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true)
    private void spicedcider$noCollision(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        cir.setReturnValue(Shapes.empty());
    }
}
