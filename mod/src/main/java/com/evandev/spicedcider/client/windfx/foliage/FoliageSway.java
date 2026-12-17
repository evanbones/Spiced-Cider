package com.evandev.spicedcider.client.windfx.foliage;

import com.evandev.spicedcider.client.windfx.shader.FoliageUniforms;

public final class FoliageSway {
    private static final int PLANT = 1;
    private static final int LEAF = 2;
    private static final int COLUMN = 5;

    public static boolean lean(int alphaByte, double worldX, double worldY, double worldZ,
                               double camX, double camY, double camZ, float[] out) {
        float b = alphaByte;
        int kind;
        float sway;
        float touch = 0.0F;
        if (b >= 16.5F && b <= 44.5F) {
            kind = PLANT;
            float c = clamp(Math.round(b) - 17.0F, 0.0F, 27.0F);
            float upper = (float) Math.floor(c / 7.0F);
            sway = (c - upper * 7.0F) / 6.0F;
            touch = upper / 3.0F;
        } else if (b >= 104.5F && b <= 132.5F) {
            kind = COLUMN;
            float c = clamp(Math.round(b) - 105.0F, 0.0F, 27.0F);
            float upper = (float) Math.floor(c / 7.0F);
            sway = (c - upper * 7.0F) / 6.0F;
            touch = upper / 3.0F;
        } else if (b > 44.5F && b <= 72.5F) {
            kind = LEAF;
            sway = clamp((b - 45.0F) / 27.0F, 0.0F, 1.0F);
        } else {
            return false;
        }

        float[] time = FoliageUniforms.time;
        float[] wind = FoliageUniforms.wind;
        float[] weather = FoliageUniforms.weather;
        float[] swayUniform = FoliageUniforms.sway;
        boolean plant = kind != LEAF;
        float plantness = plant ? 1.0F : 0.0F;
        double mx = kind == COLUMN ? Math.floor(worldX) + 0.5 : worldX;
        double mz = kind == COLUMN ? Math.floor(worldZ) + 0.5 : worldZ;
        float t = plant ? frameTime(mx, mz, time[0], time[1]) : time[0];

        double row = mx * 0.82110925 + mz * 0.57077106;
        double col = -mx * 0.57077106 + mz * 0.82110925;
        double field = lattice(mx * 0.58, mz * 0.58, 127.1, 311.7);
        double tuft = cellRandom(Math.floor(mx * 2.7), Math.floor(mz * 2.7), 269.5, 183.3);
        double jitter = plantness * (field * 0.35 + tuft * 0.16 - 0.255);
        double scale = mix(1.0, field * 0.30 + tuft * 0.08 + 0.82, plantness);
        double driftX = Math.sin(row * 0.13 - col * 0.09 + t * 0.11);
        double driftY = Math.sin(-row * 0.07 + col * 0.17 - t * 0.09);
        double meander = driftX * 0.48 + driftY * 0.26 + jitter * 0.38;
        double wobble = 0.08 * Math.sin(row * 0.052 + col * 0.041 + t * 0.09 + jitter * 0.2);
        double carrier = 1.35 * Math.sin(col * 0.075 + t * 0.18);
        double swell = Math.sin(0.35 * row + carrier + meander + jitter - 1.28 * (t + 11.1 * wobble));
        double crest = swell > 0.0 ? Math.pow(swell, 1.7) : 0.0;
        double pulse = ease(0.5 + 0.5 * Math.sin(row * 0.10 + col * 0.04 + meander * 0.35 + jitter * 0.5 - 0.42 * (t + 11.1 * wobble)));

        double bend = ease(sway);
        double gain = plant ? swayUniform[0] : swayUniform[1];
        double ambient = wind[2];
        double gusty = wind[3];
        double wet = Math.min(Math.max(weather[0] + weather[1] * 0.45, 0.0), 1.0);
        double storm = Math.min(Math.max(weather[1] + gusty * 0.25, 0.0), 1.5);
        double drive = hush(weather[2], plantness) * (1.0 + 0.55 * Math.min(Math.max(ambient, 0.0), 1.5));
        double stiffness = mix(1.0 + storm * 0.18 - 0.32, 1.0 - wet * 0.12, plantness);
        double slowX = 0.5 + 0.5 * Math.sin(row * 0.21 + col * 0.14 - t * 0.16 + jitter);
        double slowY = 0.5 + 0.5 * Math.sin(row * 1.08 + col * 0.18 - t * 3.6 + jitter * 1.4 - 0.5 * meander);
        double breathe = (0.84 + 0.22 * ease(slowX)) * scale;
        double glitter = Math.sin(mx * 2.17 + mz * 1.63 + t * 2.1 + meander + tuft * 2.8);
        double swing = 0.014 + crest * breathe * mix(0.145, 0.225, plantness)
                + slowY * pulse * mix(0.055, 0.020, plantness)
                + glitter * mix(0.012, 0.003, plantness);
        double shakeX = Math.sin(t * 9.7 + tuft * 11.0 + col * 0.31);
        double shakeY = Math.sin(t * 6.3 + field * 7.0 - row * 0.17);
        double rainLean = plantness * wet * (0.010 + storm * 0.014);
        double leafShake = (1.0 - plantness) * shakeX * shakeY * (wet * 0.006 + gusty * 0.026 + storm * 0.012);
        double raw = (swing * drive * stiffness + rainLean + leafShake) * bend * gain;
        double amount = 0.17 + Math.min(Math.max(raw - 0.17, -0.25), 0.25);

        double veer = Math.sin(col * 0.22 + (t + 11.1 * wobble) * 0.55 + meander * 0.35 + jitter)
                * (0.18 - 0.08 * plantness);
        double aheadLen = Math.sqrt(wind[0] * wind[0] + wind[1] * wind[1]);
        double ax = aheadLen > 1.0e-6 ? wind[0] / aheadLen : 1.0;
        double az = aheadLen > 1.0e-6 ? wind[1] / aheadLen : 0.0;
        double dx = ax - az * veer;
        double dz = az + ax * veer;
        double dLen = Math.sqrt(dx * dx + dz * dz);
        double leanX = dx / dLen * amount;
        double leanZ = dz / dLen * amount;

        double edgeX = worldX - Math.floor(worldX);
        double edgeZ = worldZ - Math.floor(worldZ);
        double keptX = leanX;
        double keptZ = leanZ;
        if (Math.abs(edgeZ - 0.5) > 0.488) keptX = hold(leanX, edgeX);
        if (Math.abs(edgeX - 0.5) > 0.488) keptZ = hold(leanZ, edgeZ);
        leanX = keptX;
        leanZ = keptZ;

        if (plant && touch > 0.0F) {
            double[] shove = shove(worldX - camX, worldY - camY, worldZ - camZ, ease(touch), (int) (weather[3] + 0.5F));
            double keep = mix(1.0, 0.18, shove[2]);
            leanX = shove[0] + leanX * keep;
            leanZ = shove[1] + leanZ * keep;
        }
        out[0] = (float) leanX;
        out[1] = (float) leanZ;
        return true;
    }

    private static double[] shove(double px, double py, double pz, double give, int count) {
        float[] data = FoliageUniforms.interactors;
        double totalX = 0.0;
        double totalZ = 0.0;
        for (int i = 0; i < Math.min(count, 16); i++) {
            int h = i * 8;
            int tl = h + 4;
            if (tl + 3 >= data.length) break;
            double headX = data[h], headY = data[h + 1], headZ = data[h + 2];
            double reach = Math.max(data[h + 3], 0.001);
            double above = Math.max(Math.max(headY - py, py - data[tl]), 0.0);
            double vertical = ease(1.0 - above / (0.30 + 0.55 * reach));
            if (vertical <= 0.0) continue;
            double wakeX = data[tl + 1];
            double wakeZ = data[tl + 2];
            double wakeSq = wakeX * wakeX + wakeZ * wakeZ;
            double nearX = headX;
            double nearZ = headZ;
            if (wakeSq > 1.0e-6) {
                double k = Math.min(Math.max(((px - headX) * wakeX + (pz - headZ) * wakeZ) / wakeSq, 0.0), 1.0);
                nearX += wakeX * k;
                nearZ += wakeZ * k;
            }
            double awayX = px - nearX;
            double awayZ = pz - nearZ;
            double gap = Math.sqrt(awayX * awayX + awayZ * awayZ);
            double side = ease(1.0 - gap / reach);
            if (side <= 0.0) continue;
            double dirX, dirZ;
            if (gap > 0.001) {
                dirX = awayX / gap;
                dirZ = awayZ / gap;
            } else if (wakeSq > 1.0e-6) {
                double len = Math.sqrt(wakeSq);
                dirX = -wakeX / len;
                dirZ = -wakeZ / len;
            } else {
                dirX = 1.0;
                dirZ = 0.0;
            }
            double weight = side * vertical * data[tl + 3];
            totalX += dirX * weight;
            totalZ += dirZ * weight;
        }
        double size = Math.sqrt(totalX * totalX + totalZ * totalZ);
        if (size > 1.0) {
            totalX /= size;
            totalZ /= size;
            size = 1.0;
        }
        return new double[]{totalX * 0.34 * give, totalZ * 0.34 * give, ease(Math.min(Math.max(1.35 * size * give, 0.0), 1.0))};
    }

    private static double hold(double lean, double edge) {
        if (Math.abs(edge - 0.05) < 0.02) return Math.max(lean, 0.01 - edge);
        if (Math.abs(edge - 0.95) < 0.02) return Math.min(lean, 0.99 - edge);
        return lean;
    }

    private static double hush(double lull, double plantness) {
        return 1.0 - ease(lull) * (0.35 + plantness * 0.37);
    }

    private static float frameTime(double mx, double mz, float t0, float rate) {
        if (rate <= 0.0F) return t0;
        float r = Math.max(rate, 1.0F);
        float offset = (float) cellRandom(Math.floor(mx * 2.0), Math.floor(mz * 2.0), 41.7, 289.3) / r;
        return (float) Math.floor((t0 + offset) * r) / r - offset;
    }

    private static double cellRandom(double x, double z, double saltX, double saltZ) {
        float v = (float) Math.sin((float) (x * saltX + z * saltZ)) * 43758.5453F;
        return v - Math.floor(v);
    }

    private static double lattice(double x, double z, double saltX, double saltZ) {
        double bx = Math.floor(x);
        double bz = Math.floor(z);
        double tx = x - bx;
        double tz = z - bz;
        double sx = tx * tx * (3.0 - 2.0 * tx);
        double sz = tz * tz * (3.0 - 2.0 * tz);
        double lower = mix(cellRandom(bx, bz, saltX, saltZ), cellRandom(bx + 1.0, bz, saltX, saltZ), sx);
        double upper = mix(cellRandom(bx, bz + 1.0, saltX, saltZ), cellRandom(bx + 1.0, bz + 1.0, saltX, saltZ), sx);
        return mix(lower, upper, sz);
    }

    private static double ease(double x) {
        double k = Math.min(Math.max(x, 0.0), 1.0);
        return k * k * (3.0 - 2.0 * k);
    }

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.min(Math.max(v, lo), hi);
    }
}
