package com.evandev.spicedcider.compat.create;

import com.evandev.spicedcider.content.casting.BasinCastState;
import com.evandev.spicedcider.registry.ModAttachments;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public record BasinCastFluidHandler(BasinBlockEntity basin, IFluidHandler inner) implements IFluidHandler {
    private BasinCastState state() {
        return basin.getData(ModAttachments.BASIN_CAST);
    }

    private boolean isCastTank(int tank) {
        return tank == inner.getTanks();
    }

    @Override
    public int getTanks() {
        return inner.getTanks() + 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return isCastTank(tank) ? state().fluid() : inner.getFluidInTank(tank);
    }

    @Override
    public int getTankCapacity(int tank) {
        return isCastTank(tank) ? state().fluid().getAmount() : inner.getTankCapacity(tank);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return !isCastTank(tank) && inner.isFluidValid(tank, stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return inner.fill(resource, action);
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        FluidStack drained = inner.drain(resource, action);
        if (!drained.isEmpty()) return drained;
        FluidStack held = state().fluid();
        if (held.isEmpty() || !FluidStack.isSameFluidSameComponents(held, resource)) return FluidStack.EMPTY;
        return drainHeld(resource.getAmount(), action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        FluidStack drained = inner.drain(maxDrain, action);
        if (!drained.isEmpty()) return drained;
        return drainHeld(maxDrain, action);
    }

    private FluidStack drainHeld(int maxDrain, FluidAction action) {
        FluidStack held = state().fluid();
        int amount = Math.min(maxDrain, held.getAmount());
        if (amount <= 0) return FluidStack.EMPTY;
        FluidStack drained = held.copyWithAmount(amount);
        if (action.execute()) {
            int left = held.getAmount() - amount;
            basin.setData(ModAttachments.BASIN_CAST, left > 0 ? new BasinCastState(held.copyWithAmount(left), 0) : BasinCastState.EMPTY);
            basin.notifyChangeOfContents();
            if (basin.getLevel() != null && !basin.getLevel().isClientSide) basin.sendData();
        }
        return drained;
    }
}
