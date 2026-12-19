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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class WallpaperRollItem extends Item {
    private final String design;

    public WallpaperRollItem(Properties properties, String design) {
        super(properties);
        this.design = design;
    }

    public String design() {
        return design;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction side = context.getClickedFace();
        if (!side.getAxis().isHorizontal()) return InteractionResult.PASS;
        BlockState state = level.getBlockState(pos);
        boolean papered = state.is(Wallpapers.WALLPAPER.get());
        if (papered) {
            if (!(level.getBlockEntity(pos) instanceof WallpaperBlockEntity wallpaper) || wallpaper.face(side) != null) return InteractionResult.PASS;
        } else if (!Wallpapers.canPaper(state, level, pos)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            if (!papered) level.setBlock(pos, Wallpapers.WALLPAPER.get().defaultBlockState(), Block.UPDATE_ALL);
            if (level.getBlockEntity(pos) instanceof WallpaperBlockEntity wallpaper) {
                if (!papered) wallpaper.setBase(state);
                wallpaper.setFace(side, new WallpaperBlockEntity.Face(design, SkirtingBoard.NONE, SkirtingBoard.NONE));
            }
            if (context.getPlayer() instanceof ServerPlayer player) CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(player, pos, context.getItemInHand());
            level.playSound(null, pos, ModSounds.WALLPAPER_ROLL_APPLY.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(context.getPlayer(), GameEvent.BLOCK_CHANGE, pos);
            context.getItemInHand().consume(1, context.getPlayer());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
