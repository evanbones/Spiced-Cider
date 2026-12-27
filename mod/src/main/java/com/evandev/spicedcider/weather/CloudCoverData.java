package com.evandev.spicedcider.weather;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.networking.CloudCoverPayload;
import com.evandev.spicedcider.networking.FogWeatherPayload;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.ServerLevelData;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

public class CloudCoverData extends SavedData {
    public static final String DATA_NAME = "spicedcider_cloud_cover";
    private static final int RAIN_LEAD_TICKS = 2400;
    private static final int MIST_DAWN = 22500;
    private static final int MIST_CLEAR_TICKS = 5000;
    private static final float FOG_CHANCE = 0.06F;
    private static final float FOG_CHANCE_AFTER_RAIN = 0.35F;
    private static final UniformInt FOG_DURATION = UniformInt.of(6000, 18000);

    private CloudCover cover = CloudCover.PARTLY_CLOUDY;
    private int ticksLeft = -1;
    private boolean commanded;
    private boolean stormy;
    private int fogTicks;
    private boolean mist;
    private boolean rainedTonight;
    private long mistDay = Long.MIN_VALUE;

    public static CloudCoverData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(CloudCoverData::new, CloudCoverData::load, null), DATA_NAME);
    }

    public CloudCover cover() {
        return cover;
    }

    public boolean foggy() {
        return fogTicks > 0 && SpicedCiderConfig.feature("fogWeather");
    }

    public boolean misty() {
        return mist && SpicedCiderConfig.feature("fogWeather");
    }

    public void tick(ServerLevel level) {
        ServerLevelData data = (ServerLevelData) level.getLevelData();
        boolean cycle = level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE);
        boolean fog = SpicedCiderConfig.feature("fogWeather");
        if (fog) tickMist(level, data.isRaining());
        if (ticksLeft < 0) {
            ticksLeft = cover.sampleDuration(level.random);
        }

        if (data.isRaining() || cycle && !commanded && ticksUntilRain(data) <= RAIN_LEAD_TICKS) {
            stormy = true;
            setFog(null, 0, false);
            change(level, CloudCover.CLOUDY, ticksLeft, false);
            return;
        }
        if (stormy) {
            stormy = false;
            commanded = false;
            change(level, CloudCover.PARTLY_CLOUDY, CloudCover.PARTLY_CLOUDY.sampleDuration(level.random), false);
            if (fog && cycle) rollFog(level, FOG_CHANCE_AFTER_RAIN);
            return;
        }
        if (fogTicks > 0 && --fogTicks == 0) sendFog(false);
        if (fogTicks > 0) setDirty();
        if (!cycle || fogTicks > 0) return;

        if (--ticksLeft <= 0) {
            commanded = false;
            CloudCover next = cover.next(level.random);
            change(level, next, next.sampleDuration(level.random), false);
            if (fog) rollFog(level, FOG_CHANCE);
        }
        setDirty();
    }

    public void fog(ServerLevel level, int duration) {
        commanded = true;
        stormy = false;
        setFog(level, duration, true);
    }

    private void rollFog(ServerLevel level, float chance) {
        if (fogTicks <= 0 && level.random.nextFloat() < chance) setFog(level, FOG_DURATION.sample(level.random), false);
    }

    private void setFog(ServerLevel level, int ticks, boolean fast) {
        boolean was = fogTicks > 0;
        fogTicks = Math.max(ticks, 0);
        setDirty();
        if (level != null && fogTicks > 0) change(level, CloudCover.CLEAR, fogTicks, fast);
        if (was != fogTicks > 0 || fast) sendFog(fast);
    }

    private void tickMist(ServerLevel level, boolean raining) {
        long time = level.getDayTime();
        long timeOfDay = Math.floorMod(time, 24000L);
        if (raining && (timeOfDay >= 12000 || timeOfDay < MIST_DAWN)) rainedTonight = true;
        long day = Math.floorDiv(time + 24000L - MIST_DAWN, 24000L);
        if (day == mistDay) return;
        boolean first = mistDay == Long.MIN_VALUE;
        mistDay = day;
        boolean next = !first && (rainedTonight || level.random.nextInt(3) == 0);
        rainedTonight = false;
        setDirty();
        if (next && !raining) change(level, CloudCover.CLEAR, MIST_CLEAR_TICKS, false);
        if (next != mist) {
            mist = next;
            sendFog(false);
        }
    }

    private void sendFog(boolean fast) {
        PacketDistributor.sendToAllPlayers(new FogWeatherPayload(fogTicks > 0, mist, fast));
    }

    public void hold(ServerLevel level) {
        commanded = false;
        stormy = false;
        if (fogTicks > 0 || mist) {
            fogTicks = 0;
            mist = false;
            sendFog(false);
        }
        if (cover != CloudCover.PARTLY_CLOUDY) change(level, CloudCover.PARTLY_CLOUDY, -1, false);
    }

    public void command(ServerLevel level, CloudCover cover, int duration) {
        commanded = true;
        stormy = false;
        setFog(null, 0, true);
        change(level, cover, duration, true);
    }

    public void fastFade() {
        setFog(null, 0, true);
        PacketDistributor.sendToAllPlayers(new CloudCoverPayload(cover, true));
    }

    private void change(ServerLevel level, CloudCover next, int duration, boolean fast) {
        ticksLeft = duration;
        setDirty();
        if (next == cover && !fast) return;
        cover = next;
        PacketDistributor.sendToAllPlayers(new CloudCoverPayload(cover, fast));
    }

    private static int ticksUntilRain(ServerLevelData data) {
        if (data.getClearWeatherTime() > 0) return data.getClearWeatherTime() + 1;
        return data.getRainTime() > 0 ? data.getRainTime() : Integer.MAX_VALUE;
    }

    private static CloudCoverData load(CompoundTag tag, HolderLookup.Provider registries) {
        CloudCoverData data = new CloudCoverData();
        data.cover = CloudCover.byId(tag.getInt("cover"));
        data.ticksLeft = tag.getInt("ticksLeft");
        data.commanded = tag.getBoolean("commanded");
        data.stormy = tag.getBoolean("stormy");
        data.fogTicks = tag.getInt("fogTicks");
        data.mist = tag.getBoolean("mist");
        data.rainedTonight = tag.getBoolean("rainedTonight");
        if (tag.contains("mistDay")) data.mistDay = tag.getLong("mistDay");
        return data;
    }

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        tag.putInt("cover", cover.ordinal());
        tag.putInt("ticksLeft", ticksLeft);
        tag.putBoolean("commanded", commanded);
        tag.putBoolean("stormy", stormy);
        tag.putInt("fogTicks", fogTicks);
        tag.putBoolean("mist", mist);
        tag.putBoolean("rainedTonight", rainedTonight);
        tag.putLong("mistDay", mistDay);
        return tag;
    }
}
