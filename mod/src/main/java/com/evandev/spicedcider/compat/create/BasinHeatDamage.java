package com.evandev.spicedcider.compat.create;

import com.evandev.spicedcider.registry.ModAttachments;
import com.simibubi.create.content.processing.basin.BasinBlock;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public class BasinHeatDamage {
    private static final int HOT = 1000;
    private static final double SURFACE = 0.5;

    public static boolean isStandingInHotBasin(LivingEntity entity) {
        if (!(entity.getInBlockState().getBlock() instanceof BasinBlock)) return false;
        BlockPos pos = entity.blockPosition();
        return entity.getY() < pos.getY() + SURFACE && entity.level().getBlockEntity(pos) instanceof BasinBlockEntity basin && isHot(basin);
    }

    private static boolean isHot(BasinBlockEntity basin) {
        for (SmartFluidTankBehaviour tank : basin.getTanks()) {
            IFluidHandler fluids = tank.getCapability();
            for (int i = 0; i < fluids.getTanks(); i++) {
                if (isHot(fluids.getFluidInTank(i))) return true;
            }
        }
        return isHot(basin.getData(ModAttachments.BASIN_CAST).fluid());
    }

    private static boolean isHot(FluidStack fluid) {
        return !fluid.isEmpty() && fluid.getFluidType().getTemperature(fluid) >= HOT;
    }
}
