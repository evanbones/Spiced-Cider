package com.evandev.spicedcider.compat.vanillabackport;

import com.blackgear.vanillabackport.client.api.modules.waypoints.ClientWaypointManager;
import com.blackgear.vanillabackport.client.api.modules.waypoints.provider.WaypointProvider;
import com.blackgear.vanillabackport.common.api.modules.waypoints.TrackedWaypoint;
import com.blackgear.vanillabackport.common.api.modules.waypoints.TrackedWaypointManager;
import com.blackgear.vanillabackport.common.api.modules.waypoints.Waypoint;
import com.blackgear.vanillabackport.common.api.modules.waypoints.WaypointStyleAsset;
import com.blackgear.vanillabackport.common.api.modules.waypoints.WaypointStyleAssets;
import com.evandev.spicedcider.SpicedCider;
import com.mojang.datafixers.util.Either;
import io.netty.buffer.Unpooled;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CommonColors;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;

public class PositionWaypointProvider implements WaypointProvider {
    private final ResourceKey<WaypointStyleAsset> style;
    private final String idPrefix;
    private final BooleanSupplier enabled;
    private final Function<LocalPlayer, Map<String, GlobalPos>> positions;
    private final Map<Either<UUID, String>, TrackedWaypoint> tracked = new HashMap<>();
    private final Map<Either<UUID, String>, BlockPos> trackedPos = new HashMap<>();

    public PositionWaypointProvider(String style, BooleanSupplier enabled, Supplier<Collection<GlobalPos>> positions) {
        this(style, enabled, (Function<LocalPlayer, Map<String, GlobalPos>>) player -> {
            Map<String, GlobalPos> keyed = new HashMap<>();
            for (GlobalPos pos : positions.get()) keyed.put(Long.toString(pos.pos().asLong()), pos);
            return keyed;
        });
    }

    public PositionWaypointProvider(String style, BooleanSupplier enabled, Function<LocalPlayer, Map<String, GlobalPos>> positions) {
        this.style = ResourceKey.create(WaypointStyleAssets.ROOT_ID, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, style));
        this.idPrefix = "spicedcider_" + style + "_";
        this.enabled = enabled;
        this.positions = positions;
    }

    public static void register(PositionWaypointProvider provider) {
        ClientWaypointManager.INSTANCE.registerProvider(provider);
    }

    @Override
    public void tick(LocalPlayer player, TrackedWaypointManager manager) {
        Map<Either<UUID, String>, GlobalPos> current = new HashMap<>();
        if (this.enabled.getAsBoolean()) {
            this.positions.apply(player).forEach((key, pos) -> {
                if (pos.dimension() == player.level().dimension()) current.put(Either.right(this.idPrefix + key), pos);
            });
        }

        this.tracked.keySet().removeIf(id -> {
            GlobalPos pos = current.get(id);
            if (pos != null && pos.pos().equals(this.trackedPos.get(id))) return false;
            manager.untrackWaypoint(this.tracked.get(id));
            this.trackedPos.remove(id);
            return true;
        });

        Map<Either<UUID, String>, TrackedWaypoint> live = ClientWaypointManager.INSTANCE.waypoints();
        current.forEach((id, pos) -> {
            if (this.tracked.containsKey(id) && live.containsKey(id)) return;
            TrackedWaypoint waypoint = waypoint(id, pos);
            this.tracked.put(id, waypoint);
            this.trackedPos.put(id, pos.pos());
            manager.trackWaypoint(waypoint);
        });
    }

    private TrackedWaypoint waypoint(Either<UUID, String> id, GlobalPos pos) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeVarInt(pos.pos().getX());
        buf.writeVarInt(pos.pos().getY());
        buf.writeVarInt(pos.pos().getZ());
        return new TrackedWaypoint.Vec3iWaypoint(id, new Waypoint.Icon(this.style, Optional.of(CommonColors.WHITE)), buf);
    }
}
