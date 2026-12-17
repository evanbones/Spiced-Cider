package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class SaplingReplant {
    private static final float CHANCE = 0.01F; // TODO: should probably make this configurable
    private static final int MAX_TICKS = 200;
    private static final Map<ItemEntity, int[]> FALLING = Collections.synchronizedMap(new WeakHashMap<>());

    @SubscribeEvent
    public static void onDrops(BlockDropsEvent event) {
        if (!event.getState().is(BlockTags.LEAVES) || !SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.saplingsReplant, false)) return;
        for (ItemEntity drop : event.getDrops()) {
            if (drop.getItem().is(ItemTags.SAPLINGS) && drop.getItem().getItem() instanceof BlockItem && event.getLevel().random.nextFloat() < CHANCE) {
                FALLING.put(drop, new int[1]);
            }
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || FALLING.isEmpty()) return;
        synchronized (FALLING) {
            Iterator<Map.Entry<ItemEntity, int[]>> it = FALLING.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<ItemEntity, int[]> entry = it.next();
                ItemEntity item = entry.getKey();
                if (item.level() != level) continue;
                if (item.isRemoved() || ++entry.getValue()[0] > MAX_TICKS) {
                    it.remove();
                    continue;
                }
                if (!item.onGround()) continue;
                it.remove();
                plant(level, item);
            }
        }
    }

    private static void plant(ServerLevel level, ItemEntity item) {
        ItemStack stack = item.getItem();
        if (!(stack.getItem() instanceof BlockItem blockItem)) return;
        BlockPos pos = item.blockPosition();
        BlockState sapling = blockItem.getBlock().defaultBlockState();
        if (!level.getBlockState(pos).canBeReplaced() || !level.getFluidState(pos).isEmpty() || !sapling.canSurvive(level, pos)) return;
        level.setBlockAndUpdate(pos, sapling);
        stack.shrink(1);
        if (stack.isEmpty()) item.discard();
        else item.setItem(stack);
    }
}
