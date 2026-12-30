package com.evandev.spicedcider.compat.spelunkery;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.fluids.FluidType;

public final class SpringWaterAsWater {
    public static final TagKey<Fluid> SPRING_WATER = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("spelunkery", "spring_water"));
    public static final float OXIDATION_CHANCE = 0.2276F;

    public static boolean enabled() {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.springWaterActsLikeWater, false);
    }

    public static boolean oxidizesCopper(Level level, BlockPos pos) {
        if (!SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.springWaterOxidizesCopper, false)) return false;
        if (isSpringWater(level.getFluidState(pos).getType())) return true;
        for (Direction direction : Direction.values()) {
            if (isSpringWater(level.getFluidState(pos.relative(direction)).getType())) return true;
        }
        return false;
    }

    public static boolean isSpringWater(Fluid fluid) {
        return fluid != Fluids.EMPTY && fluid.is(SPRING_WATER);
    }

    public static Fluid asWater(Fluid fluid) {
        return enabled() && isSpringWater(fluid) ? Fluids.WATER : fluid;
    }

    public static FluidState asWater(FluidState state) {
        return enabled() && isSpringWater(state.getType()) ? Fluids.WATER.getSource(false) : state;
    }

    public static void registerInteractions() {
        if (!ModList.get().isLoaded("spelunkery")) return;
        Fluid spring = BuiltInRegistries.FLUID.get(ResourceLocation.fromNamespaceAndPath("spelunkery", "spring_water"));
        if (spring == Fluids.EMPTY) return;
        FluidType springType = spring.getFluidType();

        FluidInteractionRegistry.addInteraction(NeoForgeMod.LAVA_TYPE.value(), new FluidInteractionRegistry.InteractionInformation(
                (level, currentPos, relativePos, currentState) -> enabled() && level.getFluidState(relativePos).getFluidType() == springType,
                (level, currentPos, relativePos, currentState) -> {
                    BlockState result = currentState.isSource() ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState();
                    level.setBlockAndUpdate(currentPos, EventHooks.fireFluidPlaceBlockEvent(level, currentPos, currentPos, result));
                    level.levelEvent(1501, currentPos, 0);
                }));

        FluidInteractionRegistry.addInteraction(springType, new FluidInteractionRegistry.InteractionInformation(
                (level, currentPos, relativePos, currentState) -> enabled() && touchesWater(level, currentPos),
                (level, currentPos, relativePos, currentState) -> level.setBlockAndUpdate(currentPos, toWater(currentState).createLegacyBlock())));
    }

    private static boolean touchesWater(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (level.getFluidState(pos.relative(direction)).getFluidType() == NeoForgeMod.WATER_TYPE.value()) return true;
        }
        return false;
    }

    private static FluidState toWater(FluidState spring) {
        if (spring.isSource()) return Fluids.WATER.getSource(false);
        return Fluids.FLOWING_WATER.getFlowing(Math.min(8, Math.max(1, spring.getAmount())), spring.getValue(FlowingFluid.FALLING));
    }
}
