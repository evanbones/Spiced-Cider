package com.evandev.spicedcider.client.flowers;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class FlowerClusterModel extends BakedModelWrapper<BakedModel> {
    private static final float SCALE = 0.85F;
    private static final float[][][] LAYOUTS = {
            {{-0.2F, -0.16F}, {0.21F, 0.17F}},
            {{-0.23F, -0.2F}, {0.24F, -0.12F}, {-0.01F, 0.25F}},
            {{-0.25F, -0.23F}, {0.24F, -0.24F}, {-0.23F, 0.24F}, {0.25F, 0.23F}}
    };
    private static final float[] YAWS = {0.0F, 40.0F, -30.0F, 70.0F};

    private final int count;
    private volatile Cache cache;

    private record Cache(List<BakedQuad> base, List<BakedQuad> cluster) {
    }

    public FlowerClusterModel(BakedModel original, int count) {
        super(original);
        this.count = count;
    }

    public static int countOf(ModelResourceLocation location) {
        for (String part : location.variant().split(",")) {
            if (part.startsWith("flowers=")) {
                try {
                    return Integer.parseInt(part.substring(8));
                } catch (NumberFormatException e) {
                    return 1;
                }
            }
        }
        return 1;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        return cluster(super.getQuads(state, side, rand), side);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType) {
        return cluster(super.getQuads(state, side, rand, data, renderType), side);
    }

    private List<BakedQuad> cluster(List<BakedQuad> base, @Nullable Direction side) {
        if (side != null || base.isEmpty()) return base;
        Cache cached = cache;
        if (cached != null && cached.base == base) return cached.cluster;
        float[][] layout = LAYOUTS[count - 2];
        List<BakedQuad> out = new ArrayList<>(base.size() * count);
        for (int i = 0; i < count; i++) {
            for (BakedQuad quad : base) out.add(transform(quad, layout[i][0], layout[i][1], YAWS[i]));
        }
        cache = new Cache(base, out);
        return out;
    }

    private static BakedQuad transform(BakedQuad quad, float dx, float dz, float yaw) {
        int[] vertices = quad.getVertices().clone();
        int stride = vertices.length / 4;
        float sin = Mth.sin(yaw * Mth.DEG_TO_RAD);
        float cos = Mth.cos(yaw * Mth.DEG_TO_RAD);
        for (int v = 0; v < 4; v++) {
            int i = v * stride;
            float x = Float.intBitsToFloat(vertices[i]) - 0.5F;
            float y = Float.intBitsToFloat(vertices[i + 1]);
            float z = Float.intBitsToFloat(vertices[i + 2]) - 0.5F;
            float rx = (x * cos - z * sin) * SCALE;
            float rz = (x * sin + z * cos) * SCALE;
            vertices[i] = Float.floatToRawIntBits(rx + 0.5F + dx);
            vertices[i + 1] = Float.floatToRawIntBits(y * SCALE);
            vertices[i + 2] = Float.floatToRawIntBits(rz + 0.5F + dz);
        }
        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());
    }
}
