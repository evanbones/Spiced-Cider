package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.registry.ModTags;
import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.entities.lumberjackdwarf.LumberjackDwarf;
import com.evandev.spicedcider.registry.ModEntityTypes;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

public class LumberjackDwarfEvents {

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntityTypes.LUMBERJACK_DWARF.get(), LumberjackDwarf.createAttributes().build());
    }

    public static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS && SpicedCiderConfig.feature("lumberjackDwarves")) {
            event.accept(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "lumberjack_dwarf_spawn_egg"))), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }

    public static boolean isBody(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return SpicedCiderConfig.feature("lumberjackDwarves") && state.is(BlockTags.LOGS)
                && (!state.hasProperty(RotatedPillarBlock.AXIS) || state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y)
                && !level.getBlockState(pos.below()).is(BlockTags.LOGS);
    }

    public static boolean trySpawn(Level level, BlockPos pumpkinPos) {
        BlockPos bodyPos = pumpkinPos.below();
        if (!level.getBlockState(pumpkinPos).is(ModTags.Blocks.GOLEM_HEADS) || !isBody(level, bodyPos)) return false;
        LumberjackDwarf golem = ModEntityTypes.LUMBERJACK_DWARF.get().create(level);
        if (golem == null) return false;

        BlockState log = level.getBlockState(bodyPos);
        golem.setLog(log);
        for (BlockPos pos : new BlockPos[]{pumpkinPos, bodyPos}) {
            BlockState removed = level.getBlockState(pos);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            level.levelEvent(2001, pos, Block.getId(removed));
        }
        golem.moveTo(bodyPos.getX() + 0.5, bodyPos.getY() + 0.05, bodyPos.getZ() + 0.5, 0.0F, 0.0F);
        level.addFreshEntity(golem);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, golem.getBoundingBox().inflate(5.0))) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(player, golem);
        }
        level.blockUpdated(pumpkinPos, Blocks.AIR);
        level.blockUpdated(bodyPos, Blocks.AIR);
        return true;
    }
}
