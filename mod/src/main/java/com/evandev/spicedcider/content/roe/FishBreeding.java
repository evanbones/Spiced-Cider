package com.evandev.spicedcider.content.roe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public final class FishBreeding {
    public static final Codec<FishBreeding> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.optionalFieldOf("love_until", 0L).forGetter(data -> data.loveUntil),
            UUIDUtil.CODEC.optionalFieldOf("love_cause").forGetter(data -> Optional.ofNullable(data.loveCause)),
            Codec.BOOL.optionalFieldOf("pregnant", false).forGetter(data -> data.pregnant),
            Codec.LONG.optionalFieldOf("cooldown_until", 0L).forGetter(data -> data.cooldownUntil)
    ).apply(instance, (loveUntil, cause, pregnant, cooldownUntil) -> new FishBreeding(loveUntil, cause.orElse(null), pregnant, cooldownUntil)));

    public long loveUntil;
    @Nullable
    public UUID loveCause;
    public boolean pregnant;
    public long cooldownUntil;

    public FishBreeding() {
        this(0L, null, false, 0L);
    }

    private FishBreeding(long loveUntil, @Nullable UUID loveCause, boolean pregnant, long cooldownUntil) {
        this.loveUntil = loveUntil;
        this.loveCause = loveCause;
        this.pregnant = pregnant;
        this.cooldownUntil = cooldownUntil;
    }

    public boolean isDefault() {
        return this.loveUntil == 0L && this.loveCause == null && !this.pregnant && this.cooldownUntil == 0L;
    }

    public boolean inLove(long now) {
        return this.loveUntil > now;
    }

    public boolean canFallInLove(long now) {
        return !this.inLove(now) && !this.pregnant && this.cooldownUntil <= now;
    }
}
