package com.evandev.spicedcider.compat.beams;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class BeamBreakResync {
    private static final List<Pending> PENDING = new ArrayList<>();

    private record Pending(ServerPlayer player, ServerLevel level, BlockPos pos) {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!event.isCanceled() || !BeamsCompat.isLoaded() || !(event.getLevel() instanceof ServerLevel level)) return;
        if (!BeamSources.isAnchor(event.getState()) || !(event.getPlayer() instanceof ServerPlayer player)) return;
        PENDING.add(new Pending(player, level, event.getPos().immutable()));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) return;
        List<Pending> pending = new ArrayList<>(PENDING);
        PENDING.clear();
        for (Pending p : pending) {
            if (p.player().hasDisconnected() || p.player().level() != p.level()) continue;
            BlockState state = p.level().getBlockState(p.pos());
            p.player().connection.send(new ClientboundBlockUpdatePacket(p.pos(), state));
            BlockEntity be = p.level().getBlockEntity(p.pos());
            if (be != null && be.getUpdatePacket() != null) p.player().connection.send(be.getUpdatePacket());
        }
    }
}
