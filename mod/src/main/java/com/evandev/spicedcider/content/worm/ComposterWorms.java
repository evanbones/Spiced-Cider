package com.evandev.spicedcider.content.worm;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class ComposterWorms {
    private static final int RETRY_TICKS = 100;
    private static final List<Pending> PENDING = new ArrayList<>();

    private static final class Pending {
        final Level level;
        final BlockPos pos;
        ItemStack stack;
        int age;

        Pending(Level level, BlockPos pos, ItemStack stack) {
            this.level = level;
            this.pos = pos;
            this.stack = stack;
        }
    }

    public static void deliver(Level level, BlockPos pos, ItemStack stack, boolean intoBelow) {
        if (intoBelow) {
            PENDING.add(new Pending(level, pos.immutable(), stack));
        } else {
            drop(level, pos, stack);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) return;
        Iterator<Pending> it = PENDING.iterator();
        while (it.hasNext()) {
            Pending pending = it.next();
            if (!pending.level.isLoaded(pending.pos)) {
                it.remove();
                continue;
            }
            IItemHandler below = pending.level.getCapability(Capabilities.ItemHandler.BLOCK, pending.pos.below(), Direction.UP);
            if (below != null) pending.stack = ItemHandlerHelper.insertItem(below, pending.stack, false);
            if (pending.stack.isEmpty()) {
                it.remove();
            } else if (below == null || ++pending.age >= RETRY_TICKS) {
                it.remove();
                drop(pending.level, pending.pos, pending.stack);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING.clear();
    }

    private static void drop(Level level, BlockPos pos, ItemStack stack) {
        Vec3 spot = Vec3.atLowerCornerWithOffset(pos, 0.5, 1.01, 0.5).offsetRandom(level.random, 0.7F);
        ItemEntity worms = new ItemEntity(level, spot.x(), spot.y(), spot.z(), stack);
        worms.setDefaultPickUpDelay();
        level.addFreshEntity(worms);
    }
}
