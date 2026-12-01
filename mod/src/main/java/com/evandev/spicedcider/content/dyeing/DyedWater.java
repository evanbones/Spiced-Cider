package com.evandev.spicedcider.content.dyeing;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

public class DyedWater {
    public static final String STATE = "spicedcider_dye";

    public static boolean isDyed(FluidStack stack) {
        return !stack.isEmpty() && stack.getFluid().isSame(Fluids.WATER) && stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(STATE);
    }

    public static boolean isPlainWater(FluidStack stack) {
        return !stack.isEmpty() && stack.getFluid().isSame(Fluids.WATER) && !stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(STATE);
    }

    public static int color(FluidStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(STATE);
    }

    public static FluidStack of(int color, int amount) {
        FluidStack stack = new FluidStack(Fluids.WATER, amount);
        CompoundTag tag = new CompoundTag();
        tag.putInt(STATE, color);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }
}
