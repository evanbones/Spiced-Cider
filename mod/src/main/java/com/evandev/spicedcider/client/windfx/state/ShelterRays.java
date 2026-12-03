package com.evandev.spicedcider.client.windfx.state;

public final class ShelterRays {
    public static final int MIN_RANGE = 2;
    public static final int MAX_RANGE = 8;
    public static final int BUCKETS = 16;

    public interface Probe {
        float transmission(int x, int y, int z);

        int sky(int x, int y, int z);

        default boolean hasSkyLight() {
            return true;
        }
    }

    private record Ray(float upwind, float across, float fan, boolean flank, float weight) {
    }

    private static final Ray[] RAYS = {
            new Ray(1.0F, 0.0F, 0.0F, false, 0.54F),
            new Ray(1.0F, 0.0F, -0.62F, false, 0.18F),
            new Ray(1.0F, 0.0F, 0.62F, false, 0.18F),
            new Ray(0.0F, 1.0F, 0.0F, true, 0.10F),
            new Ray(0.0F, -1.0F, 0.0F, true, 0.10F)
    };

    private static final int FAN_WIDEN_STEPS = 3;
    private static final float BLOCKED = 0.025F;
    private static final float ROOF_HERE = 0.72F;
    private static final float ROOF_UPWIND = 0.28F;
    private static final float BLEND_OPEN = 0.58F;
    private static final float BLEND_ROOF = 0.42F;
    private static final float SKY_ACCESS_SCALE = 2.5F;

    public static int range(double configured) {
        return Math.max(MIN_RANGE, Math.min(MAX_RANGE, (int) Math.floor(configured + 0.5)));
    }

    public static int bucket(float dx, float dz) {
        float turns = (float) Math.atan2(dz, dx) * BUCKETS / WindFxMath.TWO_PI;
        return Math.floorMod(nearest(turns), BUCKETS);
    }

    public static float shelter(Probe probe, int ox, int oy, int oz, float dx, float dz, int range) {
        float len = (float) Math.sqrt(dx * dx + dz * dz);
        float ux = len <= 0.001F ? 0.0F : -dx / len;
        float uz = len <= 0.001F ? 1.0F : -dz / len;
        float open = 0.0F;
        float flank = 0.0F;
        float flankWeight = 0.0F;
        for (Ray ray : RAYS) {
            float vx = ray.upwind * ux + ray.across * uz;
            float vz = ray.upwind * uz - ray.across * ux;
            if (ray.flank) {
                flank = Math.max(flank, march(probe, ox, oy, oz, vx, vz, 0.0F, Math.max(MIN_RANGE, range / 2)));
                flankWeight = ray.weight;
            } else {
                open += ray.weight * march(probe, ox, oy, oz, vx, vz, ray.fan, range);
            }
        }
        open += flankWeight * flank;
        float skyHere = WindFxMath.unit(probe.sky(ox, oy, oz) / 15.0F);
        float skyUpwind = WindFxMath.unit(probe.sky(ox + nearest(ux * range), oy, oz + nearest(uz * range)) / 15.0F);
        float roof = ROOF_HERE * skyHere + ROOF_UPWIND * skyUpwind * open;
        float skyAccess = probe.hasSkyLight() ? WindFxMath.unit(Math.max(skyHere, skyUpwind) * SKY_ACCESS_SCALE) : 1.0F;
        return WindFxMath.unit(WindFxMath.ease(BLEND_OPEN * open + BLEND_ROOF * roof)) * skyAccess;
    }

    public static int[] footprint(int ox, int oz, float dx, float dz, int range) {
        int[] box = {ox, oz, ox, oz};
        shelter(new Probe() {
            @Override
            public float transmission(int x, int y, int z) {
                widen(x, z);
                return 1.0F;
            }

            @Override
            public int sky(int x, int y, int z) {
                widen(x, z);
                return 15;
            }

            private void widen(int x, int z) {
                box[0] = Math.min(box[0], x);
                box[1] = Math.min(box[1], z);
                box[2] = Math.max(box[2], x);
                box[3] = Math.max(box[3], z);
            }
        }, ox, 0, oz, dx, dz, range);
        return box;
    }

    private static float march(Probe probe, int ox, int oy, int oz, float vx, float vz, float fan, int steps) {
        float sideX = -vz;
        float sideZ = vx;
        float carried = 1.0F;
        float total = 0.0F;
        for (int step = 1; step <= steps && carried >= BLOCKED; step++) {
            float lateral = fan * Math.min(step, FAN_WIDEN_STEPS);
            carried *= probe.transmission(ox + nearest(vx * step + sideX * lateral), oy, oz + nearest(vz * step + sideZ * lateral));
            total += carried;
        }
        return WindFxMath.unit(total / steps);
    }

    static int nearest(float v) {
        return (int) Math.floor(v + 0.5F);
    }
}
