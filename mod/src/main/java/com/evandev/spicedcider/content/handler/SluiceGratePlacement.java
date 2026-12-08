package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.block.sluice.SluiceGrateBlock;
import com.evandev.spicedcider.registry.ModBlocks;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class SluiceGratePlacement {

    @SubscribeEvent
    public static void onUseItemOnBlock(UseItemOnBlockEvent event) {
        if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK) return;
        ItemStack stack = event.getItemStack();
        if (!BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(SluiceGrateBlock.GRATE_ITEM)) return;
        if (!SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.placeableSluiceGrates, false)) return;

        BlockPlaceContext context = new BlockPlaceContext(event.getUseOnContext());
        if (!context.canPlace()) return;
        Block block = ModBlocks.SLUICE_GRATE.get();
        BlockState state = block.getStateForPlacement(context);
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (state == null || !state.canSurvive(level, pos)) return;
        if (!level.isUnobstructed(state, pos, player == null ? CollisionContext.empty() : CollisionContext.of(player))) return;
        if (!level.setBlock(pos, state, Block.UPDATE_ALL_IMMEDIATE)) return;

        block.setPlacedBy(level, pos, state, player, stack);
        if (player instanceof ServerPlayer serverPlayer) CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, pos, stack);
        SoundType sound = state.getSoundType(level, pos, player);
        level.playSound(player, pos, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, state));
        if (player == null || !player.hasInfiniteMaterials()) stack.shrink(1);
        event.cancelWithResult(ItemInteractionResult.sidedSuccess(level.isClientSide));
    }
}
