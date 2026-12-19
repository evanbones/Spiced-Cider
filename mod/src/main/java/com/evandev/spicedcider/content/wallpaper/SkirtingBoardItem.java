package com.evandev.spicedcider.content.wallpaper;

import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

public class SkirtingBoardItem extends Item {
    private final SkirtingBoard board;

    public SkirtingBoardItem(Properties properties, SkirtingBoard board) {
        super(properties);
        this.board = board;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction side = context.getClickedFace();
        if (!(level.getBlockEntity(pos) instanceof WallpaperBlockEntity wallpaper)) return InteractionResult.PASS;
        WallpaperBlockEntity.Face face = wallpaper.face(side);
        if (face == null) return InteractionResult.PASS;
        boolean top = context.getClickLocation().y - pos.getY() >= 0.5;
        if (face.board(top) != SkirtingBoard.NONE) return InteractionResult.PASS;
        if (!level.isClientSide) {
            wallpaper.setFace(side, face.withBoard(top, board));
            if (context.getPlayer() instanceof ServerPlayer player) CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(player, pos, context.getItemInHand());
            level.playSound(null, pos, ModSounds.SKIRTING_BOARD_PLACE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(context.getPlayer(), GameEvent.BLOCK_CHANGE, pos);
            context.getItemInHand().consume(1, context.getPlayer());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
