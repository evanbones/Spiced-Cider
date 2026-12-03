package com.evandev.spicedcider.client.windfx.banner;

import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.WindFxConfig;
import com.evandev.spicedcider.client.windfx.state.WindSampleFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public final class BannerWind {
    private static final int CAPACITY = 256;
    private static final float EVICT_AFTER = 10.0F;
    private static final float TICK_WITHIN = 2.0F;
    private static final LinkedHashMap<Long, BannerMath.Cloth> STANDING = new LinkedHashMap<>(CAPACITY, 0.75F, true);
    private static final LinkedHashMap<Long, BannerMath.Cloth> WALL = new LinkedHashMap<>(CAPACITY, 0.75F, true);

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, BannerWind::onClientTick);
        WindFx.onReset(BannerWind::clear);
    }

    public static void clear() {
        STANDING.clear();
        WALL.clear();
    }

    public static void apply(BannerBlockEntity banner, float partialTick, ModelPart flag) {
        Level level = banner.getLevel();
        if (level == null) return;
        BlockState state = banner.getBlockState();
        Block block = state.getBlock();
        boolean standing = block instanceof BannerBlock;
        if (!standing && !(block instanceof WallBannerBlock)) return;
        BlockPos pos = banner.getBlockPos();
        WindFxConfig config = WindFx.config();
        float maxDistance = config.bannerFlapRange();
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double dx = pos.getX() + 0.5 - camera.x;
        double dy = pos.getY() + 0.5 - camera.y;
        double dz = pos.getZ() + 0.5 - camera.z;
        float distance = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance >= maxDistance) return;

        float yaw = standing
                ? -RotationSegment.convertToDegrees(state.getValue(BannerBlock.ROTATION))
                : -state.getValue(WallBannerBlock.FACING).toYRot();
        float time = WindFx.time();
        LinkedHashMap<Long, BannerMath.Cloth> store = standing ? STANDING : WALL;
        long key = pos.asLong();
        BannerMath.Cloth entry = store.get(key);
        if (entry == null) {
            if (store.size() >= CAPACITY) {
                Iterator<Long> eldest = store.keySet().iterator();
                eldest.next();
                eldest.remove();
            }
            entry = new BannerMath.Cloth(BannerMath.phaseOf(key, WindFx.dimensionSeed()));
            store.put(key, entry);
        }
        entry.facing = yaw;
        entry.lastSeen = time;

        float fade = Math.min(1.0F, (maxDistance - distance) / 8.0F);
        boolean still = level.getFluidState(pos).is(FluidTags.WATER);
        BannerMath.Pose pose = BannerMath.flag(entry.view(partialTick), time, entry.phase, pos.getX(), pos.getY(), pos.getZ(),
                !standing, fade, still, tuning(config));
        flag.xRot = pose.pitch();
        flag.yRot = pose.yaw();
        flag.zRot = pose.roll();
    }

    private static BannerMath.Tuning tuning(WindFxConfig config) {
        return new BannerMath.Tuning(config.bannerFlapScale(), config.bannerGustScale(), config.bannerChurnScale(),
                config.bannerRippleScale(), config.bannerDroopScale());
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null || minecraft.isPaused()) return;
        if (!WindFx.bannersEnabled()) {
            clear();
            return;
        }
        float time = WindFx.tickTime();
        WindFxConfig config = WindFx.config();
        tick(level, STANDING, false, time, config);
        tick(level, WALL, true, time, config);
    }

    private static void tick(Level level, LinkedHashMap<Long, BannerMath.Cloth> store, boolean wall, float time, WindFxConfig config) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        Iterator<Map.Entry<Long, BannerMath.Cloth>> iterator = store.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Long, BannerMath.Cloth> mapEntry = iterator.next();
            BannerMath.Cloth entry = mapEntry.getValue();
            float unseen = time - entry.lastSeen;
            if (unseen > EVICT_AFTER) {
                iterator.remove();
                continue;
            }
            if (unseen > TICK_WITHIN) continue;
            float dt = entry.advance(time);
            if (entry.wantsSample(time)) {
                pos.set(mapEntry.getKey());
                WindSampleFx sample = WindFx.sample(level, pos);
                boolean still = level.getFluidState(pos).is(FluidTags.WATER);
                entry.aim(time, wall, sample.directionX(), sample.directionZ(),
                        still ? 0.0F : sample.ambientStrength(), still ? 0.0F : sample.gustStrength(),
                        still ? 0.0F : sample.turbulence(), sample.exposure(), tuning(config));
            }
            entry.settle(dt);
        }
    }
}
