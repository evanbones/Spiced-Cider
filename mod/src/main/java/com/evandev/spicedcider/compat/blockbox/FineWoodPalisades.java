package com.evandev.spicedcider.compat.blockbox;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import vectorwing.blockbox.common.block.PalisadeBlock;
import vectorwing.blockbox.common.block.SpikedPalisadeBlock;

import java.util.function.Supplier;

public class FineWoodPalisades {

    public static Block spiked(BlockBehaviour.Properties properties) {
        return new SpikedPalisadeBlock(properties);
    }

    public static Block plain(Supplier<Block> spiked, BlockBehaviour.Properties properties) {
        return new PalisadeBlock(null, spiked, properties);
    }
}
