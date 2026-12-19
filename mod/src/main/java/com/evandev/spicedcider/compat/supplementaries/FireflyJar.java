package com.evandev.spicedcider.compat.supplementaries;

import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;

public class FireflyJar {
    public static DeferredBlock<Block> BLOCK;

    public static void register() {
        BLOCK = ModBlocks.BLOCKS.register("firefly_jar", () -> new JarBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.NONE).strength(0.5F).sound(SoundType.GLASS).noOcclusion().lightLevel(state -> 12)));
        ModItems.ITEMS.registerSimpleBlockItem(BLOCK);
    }

    public static void addToTabs(BuildCreativeModeTabContentsEvent event, CreativeModeTab.TabVisibility vis) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(BLOCK.get(), vis);
    }

    public static class JarBlock extends Block {
        public static final MapCodec<JarBlock> CODEC = simpleCodec(JarBlock::new);
        private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);

        public JarBlock(Properties properties) {
            super(properties);
        }

        @Override
        protected MapCodec<? extends Block> codec() {
            return CODEC;
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }
    }
}
