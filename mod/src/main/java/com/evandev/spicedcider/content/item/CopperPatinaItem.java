package com.evandev.spicedcider.content.item;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.Optional;

public class CopperPatinaItem extends Item {
    public CopperPatinaItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!SpicedCiderConfig.feature("copperPatina")) return InteractionResult.PASS;
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Optional<Block> next = WeatheringCopper.getNext(state.getBlock());
        if (next.isEmpty()) return InteractionResult.PASS;

        Player player = context.getPlayer();
        BlockState aged = next.get().withPropertiesOf(state);
        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, context.getItemInHand());
        }
        level.setBlock(pos, aged, Block.UPDATE_ALL_IMMEDIATE);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, aged));
        level.levelEvent(player, LevelEvent.PARTICLES_SCRAPE, pos, 0);
        level.playSound(player, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 0.8F);
        context.getItemInHand().consume(1, player);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
