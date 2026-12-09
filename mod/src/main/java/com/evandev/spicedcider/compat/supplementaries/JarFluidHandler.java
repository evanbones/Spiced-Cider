package com.evandev.spicedcider.compat.supplementaries;

import com.evandev.spicedcider.registry.ModAttachments;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidStack;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidTank;
import net.mehvahdjukaar.moonlight.api.fluids.platform.SoftFluidStackImpl;
import net.mehvahdjukaar.supplementaries.common.block.tiles.JarBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

public class JarFluidHandler implements IFluidHandler {
    private static final int BOTTLE = SoftFluidStackImpl.bottlesToMB(1);

    private final JarBlockTile jar;

    public JarFluidHandler(JarBlockTile jar) {
        this.jar = jar;
    }

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModRegistry.JAR_TILE.get(), (jar, side) -> new JarFluidHandler(jar));
    }

    @Nullable
    private SoftFluidTank tank() {
        if (jar.getLevel() == null || !jar.canInteractWithSoftFluidTank()) return null;
        return jar.getSoftFluidTank();
    }

    private SoftFluidStack soft(FluidStack stack) {
        return SoftFluidStackImpl.fromForgeFluid(stack.copyWithAmount(BOTTLE), jar.getLevel().registryAccess());
    }

    private FluidStack bottled(SoftFluidTank tank) {
        return tank.isEmpty() ? FluidStack.EMPTY : SoftFluidStackImpl.toForgeFluid(tank.getFluid().copyWithCount(1));
    }

    private FluidStack partial(@Nullable SoftFluidTank tank) {
        FluidStack partial = jar.hasData(ModAttachments.JAR_PARTIAL) ? jar.getData(ModAttachments.JAR_PARTIAL) : FluidStack.EMPTY;
        if (partial.isEmpty()) return FluidStack.EMPTY;
        boolean stale = tank == null;
        if (!stale && !tank.isEmpty()) {
            FluidStack held = bottled(tank);
            stale = held.isEmpty() || !FluidStack.isSameFluidSameComponents(held, partial);
        }
        if (stale) {
            setPartial(FluidStack.EMPTY);
            return FluidStack.EMPTY;
        }
        return partial;
    }

    private void setPartial(FluidStack partial) {
        if (partial.isEmpty()) {
            jar.removeData(ModAttachments.JAR_PARTIAL);
        } else {
            jar.setData(ModAttachments.JAR_PARTIAL, partial);
        }
    }

    private void changed(boolean bottles) {
        if (bottles) {
            jar.setChanged();
        } else {
            Level level = jar.getLevel();
            if (level != null) level.blockEntityChanged(jar.getBlockPos());
        }
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int index) {
        SoftFluidTank tank = tank();
        if (tank == null) return FluidStack.EMPTY;
        FluidStack partial = partial(tank);
        if (tank.isEmpty()) return partial.copy();
        FluidStack held = bottled(tank);
        if (held.isEmpty()) return FluidStack.EMPTY;
        return held.copyWithAmount(tank.getFluidCount() * BOTTLE + partial.getAmount());
    }

    @Override
    public int getTankCapacity(int index) {
        SoftFluidTank tank = tank();
        if (tank == null || !tank.isEmpty() && bottled(tank).isEmpty()) return 0;
        return tank.getCapacity() * BOTTLE;
    }

    @Override
    public boolean isFluidValid(int index, FluidStack stack) {
        SoftFluidTank tank = tank();
        if (tank == null || stack.isEmpty()) return false;
        SoftFluidStack soft = soft(stack);
        return !soft.isEmpty() && tank.isFluidCompatible(soft);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        SoftFluidTank tank = tank();
        if (tank == null || resource.isEmpty() || jar.getLevel().isClientSide) return 0;
        SoftFluidStack soft = soft(resource);
        if (soft.isEmpty() || !tank.isFluidCompatible(soft)) return 0;
        FluidStack partial = partial(tank);
        if (!partial.isEmpty() && !FluidStack.isSameFluidSameComponents(partial, resource)) return 0;
        int space = (tank.getCapacity() - tank.getFluidCount()) * BOTTLE - partial.getAmount();
        int accepted = Math.min(resource.getAmount(), space);
        if (accepted <= 0) return 0;
        if (action.execute()) {
            int total = partial.getAmount() + accepted;
            int bottles = total / BOTTLE;
            int rest = total % BOTTLE;
            if (bottles > 0) tank.addFluid(soft.copyWithCount(bottles), false);
            setPartial(rest == 0 ? FluidStack.EMPTY : resource.copyWithAmount(rest));
            changed(bottles > 0);
        }
        return accepted;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !FluidStack.isSameFluidSameComponents(resource, getFluidInTank(0))) return FluidStack.EMPTY;
        return drain(resource.getAmount(), action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        SoftFluidTank tank = tank();
        if (tank == null || maxDrain <= 0 || jar.getLevel().isClientSide) return FluidStack.EMPTY;
        FluidStack partial = partial(tank);
        FluidStack base = tank.isEmpty() ? partial : bottled(tank);
        if (base.isEmpty()) return FluidStack.EMPTY;
        int available = tank.getFluidCount() * BOTTLE + partial.getAmount();
        int given = Math.min(maxDrain, available);
        if (given <= 0) return FluidStack.EMPTY;
        if (action.execute()) {
            if (given <= partial.getAmount()) {
                setPartial(base.copyWithAmount(partial.getAmount() - given));
                changed(false);
            } else {
                int needed = given - partial.getAmount();
                int bottles = (needed + BOTTLE - 1) / BOTTLE;
                tank.removeFluid(bottles, false);
                setPartial(base.copyWithAmount(bottles * BOTTLE - needed));
                changed(true);
            }
        }
        return base.copyWithAmount(given);
    }
}
