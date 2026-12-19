package com.evandev.spicedcider.content.block;

import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class FireflyItem extends ItemNameBlockItem {
    public FireflyItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public @Nullable BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
        if (context.replacingClickedOnBlock() && !context.getLevel().getBlockState(context.getClickedPos()).isAir()) {
            return BlockPlaceContext.at(context, context.getClickedPos().relative(context.getClickedFace()), context.getClickedFace());
        }
        return context;
    }
}
