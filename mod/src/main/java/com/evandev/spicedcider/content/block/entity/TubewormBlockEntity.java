package com.evandev.spicedcider.content.block.entity;

import com.evandev.spicedcider.content.block.TubewormBlock;
import com.evandev.spicedcider.content.block.TubewormPart;
import com.evandev.spicedcider.registry.ModBlockEntities;
import com.evandev.spicedcider.registry.ModSounds;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.Map;
import java.util.WeakHashMap;

public class TubewormBlockEntity extends BlockEntity {
    private static final long SOUND_COOLDOWN = 5L;
    private static final Map<Level, Long2LongOpenHashMap> LAST_SOUND = new WeakHashMap<>();

    public TubewormBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TUBEWORM.get(), pos, state);
    }

    public static <T extends BlockEntity> void tick(Level level, BlockPos pos, BlockState state, T entity) {
        if (state.getValue(TubewormBlock.PART) == TubewormPart.MIDDLE || state.getValue(TubewormBlock.SHEARED)) {
            if (state.getValue(TubewormBlock.HIDING)) {
                level.setBlockAndUpdate(pos, state.setValue(TubewormBlock.HIDING, false));
            }
            return;
        }

        if (Math.floorMod(level.getGameTime() + pos.asLong(), 5L) != 0) return;

        boolean hasPlayerNearby = false;
        for (Player player : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(4.0D))) {
            if (player.isSwimming()) {
                hasPlayerNearby = true;
                break;
            }
        }

        boolean currentlyHiding = state.getValue(TubewormBlock.HIDING);

        if (hasPlayerNearby != currentlyHiding) {
            level.setBlockAndUpdate(pos, state.setValue(TubewormBlock.HIDING, hasPlayerNearby));
            if (claimSound(level, pos)) {
                level.playSound(null, pos, hasPlayerNearby ? ModSounds.TUBEWORM_HIDE.get() : ModSounds.TUBEWORM_EMERGE.get(),
                        SoundSource.BLOCKS, 0.7F + level.random.nextFloat() * 0.3F, 0.85F + level.random.nextFloat() * 0.3F);
            }
        }
    }

    private static boolean claimSound(Level level, BlockPos pos) {
        Long2LongOpenHashMap cells = LAST_SOUND.computeIfAbsent(level, l -> new Long2LongOpenHashMap());
        long now = level.getGameTime();
        if (cells.size() > 4096) cells.long2LongEntrySet().removeIf(e -> now - e.getLongValue() > 100L);
        long cell = BlockPos.asLong(pos.getX() >> 2, pos.getY() >> 2, pos.getZ() >> 2);
        if (cells.containsKey(cell) && now - cells.get(cell) < SOUND_COOLDOWN) return false;
        cells.put(cell, now);
        return true;
    }
}
