package com.evandev.spicedcider.content.casting;

import com.evandev.spicedcider.content.casting.smeltery.SmelteryBlock;
import com.evandev.spicedcider.content.casting.smeltery.SmelteryBlockEntity;
import com.evandev.spicedcider.content.multiblock.Cuboid;
import com.evandev.spicedcider.content.multiblock.CuboidEntity;
import com.evandev.spicedcider.registry.ModBlockEntities;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class CastingCapabilities {
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.CRUCIBLE.get(), (crucible, side) -> crucible.getItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.CRUCIBLE.get(), (crucible, side) -> crucible.getFluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.MOULD.get(), (mould, side) -> mould.getItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.MOULD.get(), (mould, side) -> mould.getFluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.SMELTERY.get(), (part, side) -> {
            SmelteryBlockEntity smeltery = CuboidEntity.controller(part, SmelteryBlockEntity.class);
            boolean open = part.getLevel() != null && (SmelteryBlock.access(part.getLevel(), part.getBlockPos(), part, side) & Cuboid.INPUT) != 0;
            return smeltery == null || !open ? null : smeltery.getItemHandler();
        });
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.SMELTERY.get(), (part, side) -> {
            SmelteryBlockEntity smeltery = CuboidEntity.controller(part, SmelteryBlockEntity.class);
            int access = part.getLevel() == null ? 0 : SmelteryBlock.access(part.getLevel(), part.getBlockPos(), part, side);
            return smeltery == null || access == 0 ? null : smeltery.portHandler(access);
        });
    }
}
