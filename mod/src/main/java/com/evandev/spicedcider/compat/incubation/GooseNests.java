package com.evandev.spicedcider.compat.incubation;

import com.evandev.spicedcider.registry.ModItems;
import com.teamabnormals.incubation.common.block.BirdNestBlock;
import com.teamabnormals.incubation.common.block.EmptyNestBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredRegister;

public class GooseNests {
    public static void register(DeferredRegister.Blocks blocks) {
        blocks.register("twig_goose_nest", () -> nest("twig_nest"));
        blocks.register("hay_goose_nest", () -> nest("hay_nest"));
    }

    private static Block nest(String emptyNest) {
        Block empty = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("incubation", emptyNest));
        return new BirdNestBlock(ModItems.GOOSE_EGG, (EmptyNestBlock) empty, BlockBehaviour.Properties.ofFullCopy(empty));
    }
}
