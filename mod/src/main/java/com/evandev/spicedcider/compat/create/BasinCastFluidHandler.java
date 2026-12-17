package com.evandev.spicedcider.compat.create;

import com.evandev.spicedcider.content.casting.BasinCastState;
import com.evandev.spicedcider.content.casting.BasinCastingRecipe;
import com.evandev.spicedcider.registry.ModAttachments;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public record BasinCastFluidHandler(BasinBlockEntity basin, IFluidHandler inner) implements IFluidHandler {
    private BasinCastState state() {
        return basin.getData(ModAttachments.BASIN_CAST);
    }

    @Override
    public int getTanks() {
        return inner.getTanks();
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return inner.getFluidInTank(tank);
    }

    @Override
    public int getTankCapacity(int tank) {
        return inner.getTankCapacity(tank);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return inner.isFluidValid(tank, stack);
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

    private boolean committed(FluidStack held) {
        Level level = basin.getLevel();
        if (level == null) return true;
        RecipeHolder<BasinCastingRecipe> recipe = BasinCasting.find(level, held);
        return recipe == null || held.getAmount() >= recipe.value().amount();
    }

    private FluidStack drainHeld(int maxDrain, FluidAction action) {
        FluidStack held = state().fluid();
        int amount = Math.min(maxDrain, held.getAmount());
        if (amount <= 0 || committed(held)) return FluidStack.EMPTY;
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
