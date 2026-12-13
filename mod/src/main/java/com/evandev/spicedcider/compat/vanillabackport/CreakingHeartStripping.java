package com.evandev.spicedcider.compat.vanillabackport;

import com.blackgear.vanillabackport.common.level.block_entities.CreakingHeartBlockEntity;
import com.blackgear.vanillabackport.common.level.blocks.CreakingHeartBlock;
import com.evandev.spicedcider.registry.ModBlocks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.level.BlockEvent;

public class CreakingHeartStripping {

    public static void onToolModification(BlockEvent.BlockToolModificationEvent event) {
        if (event.getItemAbility() != ItemAbilities.AXE_STRIP || ModBlocks.STRIPPED_CREAKING_HEART == null) return;
        BlockState state = event.getState();
        if (!(state.getBlock() instanceof CreakingHeartBlock)) return;
        event.setFinalState(StrippedCreakingHeartBlock.stripped(state, ModBlocks.STRIPPED_CREAKING_HEART.get()));
        if (event.isSimulated()) return;
        LevelAccessor level = event.getLevel();
        if (level.getBlockEntity(event.getPos()) instanceof CreakingHeartBlockEntity heart) {
            Player player = event.getPlayer();
            heart.removeProtector(player != null ? player.damageSources().playerAttack(player) : heart.getLevel().damageSources().generic());
        }
    }
}
