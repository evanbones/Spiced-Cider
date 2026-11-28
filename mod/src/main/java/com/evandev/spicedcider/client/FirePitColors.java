package com.evandev.spicedcider.client;

import com.evandev.spicedcider.compat.firevariants.FirePitBlocks;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import tallestred.piglinproliferation.common.blocks.FireRingBlockColor;

public class FirePitColors {
    public static void register(RegisterColorHandlersEvent.Block event) {
        if (FirePitBlocks.FIRE_PITS.isEmpty()) return;
        event.register(new FireRingBlockColor(), FirePitBlocks.FIRE_PITS.stream().map(DeferredBlock::get).toArray(Block[]::new));
    }
}
