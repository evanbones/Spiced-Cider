package com.evandev.spicedcider.compat.create;

import com.evandev.spicedcider.content.dyeing.DyedWater;
import com.evandev.spicedcider.content.soap.Washing;
import com.evandev.spicedcider.registry.ModFluids;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.item.SmartInventory;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

public class BasinWashing {
    private static final int WATER_PER_WASH = 250;

    public static boolean tryUse(Level level, BasinBlockEntity basin, @Nullable Player player, InteractionHand hand, ItemStack held) {
        return trySoap(level, basin, player, held) || trySoapyWash(level, basin, player, hand, held) || tryWash(level, basin, player, hand, held);
    }

    public static void tick(BasinBlockEntity basin) {
        Level level = basin.getLevel();
        if (level == null || level.isClientSide() || level.getGameTime() % 5 != 0) return;
        SmartInventory inventory = basin.getInputInventory();
        boolean changed = false;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            if (Washing.isSoap(stack)) {
                if (soapify(basin)) {
                    ItemStack rest = stack.copy();
                    rest.shrink(1);
                    inventory.setStackInSlot(slot, rest);
                    changed = true;
                }
                continue;
            }
            ItemStack clean = Washing.soapyWashed(stack);
            if (clean == null) continue;
            int count = Washing.affordable(stack.getCount(), soapyWater(basin));
            if (count <= 0) continue;
            clean.setCount(count);
            if (count == stack.getCount()) {
                inventory.setStackInSlot(slot, clean);
            } else {
                if (!insertOutput(basin, clean, true)) continue;
                insertOutput(basin, clean, false);
                ItemStack rest = stack.copy();
                rest.shrink(count);
                inventory.setStackInSlot(slot, rest);
            }
            spendSoapy(basin, Washing.soapyCost(count));
            changed = true;
        }
        if (changed) {
            level.playSound(null, basin.getBlockPos(), SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.4F, 1.4F);
            basin.notifyChangeOfContents();
            basin.notifyUpdate();
        }
    }

    private static boolean insertOutput(BasinBlockEntity basin, ItemStack stack, boolean simulate) {
        SmartInventory output = basin.getOutputInventory();
        for (int out = 0; out < output.getSlots(); out++) {
            ItemStack there = output.getStackInSlot(out);
            if (there.isEmpty()) {
                if (!simulate) output.setStackInSlot(out, stack.copy());
                return true;
            }
            if (ItemStack.isSameItemSameComponents(there, stack) && there.getCount() + stack.getCount() <= output.getStackLimit(out, there)) {
                if (!simulate) output.setStackInSlot(out, there.copyWithCount(there.getCount() + stack.getCount()));
                return true;
            }
        }
        return false;
    }

    private static boolean soapify(BasinBlockEntity basin) {
        int amount = Math.min(Washing.SOAPY_WATER_PER_SOAP, water(basin));
        if (amount <= 0) return false;
        IFluidHandler tank = basin.inputTank.getCapability();
        int drained = tank.drain(new FluidStack(Fluids.WATER, amount), IFluidHandler.FluidAction.EXECUTE).getAmount();
        int filled = tank.fill(new FluidStack(ModFluids.SOAPY_WATER.get(), drained), IFluidHandler.FluidAction.EXECUTE);
        if (filled < drained) tank.fill(new FluidStack(Fluids.WATER, drained - filled), IFluidHandler.FluidAction.EXECUTE);
        return filled > 0;
    }

    private static void spendSoapy(BasinBlockEntity basin, int amount) {
        IFluidHandler tank = basin.inputTank.getCapability();
        int drained = tank.drain(new FluidStack(ModFluids.SOAPY_WATER.get(), amount), IFluidHandler.FluidAction.EXECUTE).getAmount();
        if (drained > 0) tank.fill(new FluidStack(Fluids.WATER, drained), IFluidHandler.FluidAction.EXECUTE);
    }

    private static boolean trySoap(Level level, BasinBlockEntity basin, @Nullable Player player, ItemStack held) {
        if (!Washing.isSoap(held) || water(basin) <= 0) return false;
        if (level.isClientSide()) return true;
        if (!soapify(basin)) return false;
        if (player == null || !player.getAbilities().instabuild) held.shrink(1);
        level.playSound(null, basin.getBlockPos(), SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.BLOCKS, 0.8F, 1.0F);
        basin.notifyChangeOfContents();
        basin.notifyUpdate();
        return true;
    }

    private static boolean trySoapyWash(Level level, BasinBlockEntity basin, @Nullable Player player, InteractionHand hand, ItemStack held) {
        if (held.isEmpty()) return false;
        int soapy = soapyWater(basin);
        if (soapy <= 0) return false;
        ItemStack clean = Washing.soapyWashed(held);
        if (clean == null) return false;
        int count = Washing.affordable(held.getCount(), soapy);
        if (count <= 0) return false;
        if (level.isClientSide()) return true;
        spendSoapy(basin, Washing.soapyCost(count));
        clean.setCount(count);
        if (player != null) {
            if (count == held.getCount()) {
                player.setItemInHand(hand, clean);
            } else {
                held.shrink(count);
                player.getInventory().placeItemBackInInventory(clean);
            }
        }
        level.playSound(null, basin.getBlockPos(), SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.4F, 1.4F);
        basin.notifyChangeOfContents();
        basin.notifyUpdate();
        return true;
    }

    private static int soapyWater(BasinBlockEntity basin) {
        IFluidHandler tank = basin.inputTank.getCapability();
        int total = 0;
        for (int i = 0; i < tank.getTanks(); i++) {
            FluidStack stack = tank.getFluidInTank(i);
            if (stack.is(ModFluids.SOAPY_WATER.get())) total += stack.getAmount();
        }
        return total;
    }

    public static boolean tryWash(Level level, BasinBlockEntity basin, @Nullable Player player, InteractionHand hand, ItemStack held) {
        ItemStack clean = Washing.washed(held);
        if (clean == null || water(basin) < WATER_PER_WASH) return false;
        if (level.isClientSide()) return true;
        basin.inputTank.getCapability().drain(new FluidStack(Fluids.WATER, WATER_PER_WASH), IFluidHandler.FluidAction.EXECUTE);
        if (player != null) {
            player.setItemInHand(hand, clean);
        }
        level.playSound(null, basin.getBlockPos(), SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.4F, 1.2F);
        basin.notifyChangeOfContents();
        basin.notifyUpdate();
        return true;
    }

    private static int water(BasinBlockEntity basin) {
        IFluidHandler tank = basin.inputTank.getCapability();
        int total = 0;
        for (int i = 0; i < tank.getTanks(); i++) {
            FluidStack stack = tank.getFluidInTank(i);
            if (DyedWater.isPlainWater(stack)) total += stack.getAmount();
        }
        return total;
    }
}
