package com.evandev.spicedcider.mixin.spelunkery;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.effect.AmbientComfort;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.ordana.spelunkery.neoforge.SpringWaterBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("spelunkery")
@Mixin(SpringWaterBlock.class)
public class SpringWaterComfortMixin {

    @WrapMethod(method = "entityInside")
    private void spicedcider$comfortInsteadOfRegeneration(BlockState state, Level level, BlockPos pos, Entity entity, Operation<Void> original) {
        if (!SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.springWaterComfort, false)) {
            original.call(state, level, pos, entity);
            return;
        }
        if (!level.isClientSide && entity instanceof LivingEntity living && living.isAlive()) AmbientComfort.refresh(living);
    }
}
