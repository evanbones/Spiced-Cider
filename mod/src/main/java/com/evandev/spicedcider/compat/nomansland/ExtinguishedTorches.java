package com.evandev.spicedcider.compat.nomansland;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModBlocks;
import com.farcr.nomansland.common.block.torches.ExtinguishableBlockPairing;
import com.farcr.nomansland.common.block.torches.ExtinguishedTorchBlock;
import com.farcr.nomansland.common.block.torches.ExtinguishedWallTorchBlock;
import com.farcr.nomansland.common.registry.NMLRegistries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ExtinguishedTorches {
    private static final DeferredRegister<ExtinguishableBlockPairing> PAIRINGS = DeferredRegister.create(NMLRegistries.EXTINGUISHABLE_BLOCKS_KEY, SpicedCider.MOD_ID);

    public static void register(IEventBus modEventBus) {
        ModList mods = ModList.get();
        torch("sulfur", SpicedCider.MOD_ID);
        if (mods.isLoaded("infernalexp")) torch("glowlight", "infernalexp");
        if (mods.isLoaded("caverns_and_chasms")) torch("cupric", "caverns_and_chasms");
        PAIRINGS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(ExtinguishedTorches::dropLitTorch);
    }

    private static void dropLitTorch(BlockDropsEvent event) {
        BlockState state = event.getState();
        if (!event.getDrops().isEmpty() || state.getBlock().getLootTable() != BuiltInLootTables.EMPTY) return;
        for (ExtinguishableBlockPairing pairing : NMLRegistries.EXTINGUISHABLE_BLOCKS) {
            if (!pairing.isExtinguishedVersion(state)) continue;
            ItemStack stack = new ItemStack(pairing.litBlock().asItem());
            if (stack.isEmpty()) return;
            ItemEntity item = new ItemEntity(event.getLevel(), event.getPos().getX() + 0.5, event.getPos().getY() + 0.5, event.getPos().getZ() + 0.5, stack);
            item.setDefaultPickUpDelay();
            event.getDrops().add(item);
            return;
        }
    }

    private static void torch(String type, String namespace) {
        DeferredBlock<Block> standing = ModBlocks.BLOCKS.register("extinguished_" + type + "_torch",
                () -> new ExtinguishedTorchBlock(ParticleTypes.SMOKE, BlockBehaviour.Properties.ofFullCopy(Blocks.TORCH).lightLevel(state -> 0)));
        DeferredBlock<Block> wall = ModBlocks.BLOCKS.register("extinguished_" + type + "_wall_torch",
                () -> new ExtinguishedWallTorchBlock(ParticleTypes.SMOKE, BlockBehaviour.Properties.ofFullCopy(Blocks.WALL_TORCH).lightLevel(state -> 0)));
        pair(type + "_torch", namespace, type + "_torch", standing);
        pair(type + "_wall_torch", namespace, type + "_wall_torch", wall);
    }

    private static void pair(String name, String namespace, String litPath, DeferredBlock<Block> extinguished) {
        PAIRINGS.register(name, () -> new ExtinguishableBlockPairing(
                BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(namespace, litPath)), extinguished.get()));
    }
}
