package com.evandev.spicedcider.compat.create.framedpipe;

import com.evandev.spicedcider.registry.ModBlockEntities;
import com.evandev.spicedcider.registry.ModBlocks;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class FramedPipes {
    public static final List<DeferredBlock<? extends FramedPipeBlock>> BLOCKS = new ArrayList<>();
    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<FramedPipeBlockEntity>> ENTITY;
    private static final ResourceLocation FLUID_PIPE = ResourceLocation.fromNamespaceAndPath("create", "fluid_pipe");

    public static void register() {
        addSet("timber", "supplementaries", MapColor.WOOD, SoundType.WOOD);
        if (ModList.get().isLoaded("suppsquared")) {
            addSet("metal", "suppsquared", MapColor.METAL, SoundType.COPPER);
        }
        ENTITY = ModBlockEntities.BLOCK_ENTITIES.register("framed_fluid_pipe", () -> BlockEntityType.Builder.<FramedPipeBlockEntity>of(
                (pos, state) -> new FramedPipeBlockEntity(ENTITY.get(), pos, state),
                BLOCKS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));
    }

    private static void addSet(String material, String namespace, MapColor color, SoundType sound) {
        add(material + "_framed_fluid_pipe", namespace, material + "_frame", color, sound, false);
        add(material + "_braced_fluid_pipe", namespace, material + "_brace", color, sound, true);
        add(material + "_cross_braced_fluid_pipe", namespace, material + "_cross_brace", color, sound, false);
    }

    private static void add(String name, String namespace, String frame, MapColor color, SoundType sound, boolean brace) {
        ResourceLocation frameId = ResourceLocation.fromNamespaceAndPath(namespace, frame);
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(1.5F)
                .sound(sound)
                .noOcclusion();
        Supplier<Block> casing = () -> BuiltInRegistries.BLOCK.get(frameId);
        BLOCKS.add(ModBlocks.BLOCKS.register(name, brace
                ? () -> new BracedPipeBlock(properties, casing)
                : () -> new FramedPipeBlock(properties, casing)));
    }

    public static void commonSetup() {
        if (!(BuiltInRegistries.BLOCK.get(FLUID_PIPE) instanceof FluidPipeBlock pipe)) return;
        BLOCKS.forEach(block -> EncasingRegistry.addVariant(pipe, block.get()));
    }
}
