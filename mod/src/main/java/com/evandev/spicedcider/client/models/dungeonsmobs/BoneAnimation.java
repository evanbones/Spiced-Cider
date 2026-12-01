package com.evandev.spicedcider.client.models.dungeonsmobs;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class BoneAnimation {
    @FunctionalInterface
    public interface Value {
        float get(float animTime, float lifeTime);
    }

    public enum Target { ROTATION, POSITION, SCALE }

    public record Key(float time, boolean eased, Value x, Value y, Value z) {
    }

    private record Channel(String bone, Target target, Key[] keys) {
    }

    private final float length;
    private final List<Channel> channels = new ArrayList<>();

    public BoneAnimation(float length) {
        this.length = length;
    }

    public float length() {
        return this.length;
    }

    public BoneAnimation channel(String bone, Target target, Key... keys) {
        this.channels.add(new Channel(bone, target, keys));
        return this;
    }

    public BoneAnimation constant(String bone, Target target, Value x, Value y, Value z) {
        return this.channel(bone, target, new Key(0.0F, false, x, y, z));
    }

    public static Value c(float value) {
        return (a, l) -> value;
    }

    public static float cos(float degrees) {
        return Mth.cos(degrees * Mth.DEG_TO_RAD);
    }

    public static Key key(float time, Value x, Value y, Value z) {
        return new Key(time, true, x, y, z);
    }

    public static Key key(float time, float x, float y, float z) {
        return new Key(time, true, c(x), c(y), c(z));
    }

    public static Key linear(float time, Value x, Value y, Value z) {
        return new Key(time, false, x, y, z);
    }

    public static Key linear(float time, float x, float y, float z) {
        return new Key(time, false, c(x), c(y), c(z));
    }

    public void apply(Map<String, ModelPart> parts, float animTime, float lifeTime, float weight) {
        float time = Math.min(animTime, this.length > 0.0F ? this.length : animTime);
        for (Channel channel : this.channels) {
            ModelPart part = parts.get(channel.bone());
            if (part == null) {
                continue;
            }
            float x;
            float y;
            float z;
            Key[] keys = channel.keys();
            if (keys.length == 1 || time <= keys[0].time()) {
                Key k = keys[0];
                x = k.x().get(time, lifeTime);
                y = k.y().get(time, lifeTime);
                z = k.z().get(time, lifeTime);
            } else if (time >= keys[keys.length - 1].time()) {
                Key k = keys[keys.length - 1];
                x = k.x().get(time, lifeTime);
                y = k.y().get(time, lifeTime);
                z = k.z().get(time, lifeTime);
            } else {
                int i = 1;
                while (keys[i].time() < time) {
                    i++;
                }
                Key from = keys[i - 1];
                Key to = keys[i];
                float alpha = (time - from.time()) / Math.max(to.time() - from.time(), 1.0E-5F);
                if (to.eased()) {
                    alpha = -(Mth.cos(Mth.PI * alpha) - 1.0F) / 2.0F;
                }
                x = Mth.lerp(alpha, from.x().get(time, lifeTime), to.x().get(time, lifeTime));
                y = Mth.lerp(alpha, from.y().get(time, lifeTime), to.y().get(time, lifeTime));
                z = Mth.lerp(alpha, from.z().get(time, lifeTime), to.z().get(time, lifeTime));
            }

            switch (channel.target()) {
                case ROTATION -> {
                    part.xRot += x * Mth.DEG_TO_RAD * weight;
                    part.yRot += y * Mth.DEG_TO_RAD * weight;
                    part.zRot += z * Mth.DEG_TO_RAD * weight;
                }
                case POSITION -> {
                    part.x += x * weight;
                    part.y -= y * weight;
                    part.z += z * weight;
                }
                case SCALE -> {
                    part.xScale *= Mth.lerp(weight, 1.0F, x);
                    part.yScale *= Mth.lerp(weight, 1.0F, y);
                    part.zScale *= Mth.lerp(weight, 1.0F, z);
                }
            }
        }
    }
}
