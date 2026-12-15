package com.evandev.spicedcider.client.models;

import com.evandev.spicedcider.compat.bigwater.BigWaterChannelSprites;
import com.evandev.spicedcider.compat.spelunkery.ChannelWater;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ChannelFluidModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Surface> SURFACE = new ModelProperty<>();
    private static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    private static final float FLOOR = 1.0F;
    private static final float GRATE_INSET = 1.5F / 16.0F;
    private static final boolean BIG_WATER = ModList.get().isLoaded("bigwater");

    private record Surface(ChannelWater.Kind kind, float northWest, float northEast, float southEast, float southWest, boolean[] sides, boolean[] grated, int x, int z) {
    }

    public ChannelFluidModel(BakedModel original) {
        super(original);
    }

    private static float height(int level) {
        return (17.0F + level * 0.4375F) / 16.0F;
    }

    @Override
    public @NotNull ModelData getModelData(@NotNull BlockAndTintGetter level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull ModelData data) {
        ModelData base = super.getModelData(level, pos, state, data);
        ChannelWater.Kind kind = ChannelWater.kind(state);
        if (kind == null) return base;
        boolean[] sides = new boolean[SIDES.length];
        boolean[] grated = new boolean[SIDES.length];
        for (int i = 0; i < SIDES.length; i++) {
            Direction direction = SIDES[i];
            sides[i] = ChannelWater.open(state, direction) && !joined(level, pos, state, direction, kind);
            grated[i] = sides[i] && ChannelWater.grated(state, direction);
        }
        Surface surface = new Surface(kind,
                corner(level, pos, state, kind, Direction.WEST, Direction.NORTH),
                corner(level, pos, state, kind, Direction.EAST, Direction.NORTH),
                corner(level, pos, state, kind, Direction.EAST, Direction.SOUTH),
                corner(level, pos, state, kind, Direction.WEST, Direction.SOUTH),
                sides, grated, pos.getX(), pos.getZ());
        return base.derive().with(SURFACE, surface).build();
    }

    private static boolean joined(BlockAndTintGetter level, BlockPos pos, BlockState state, Direction direction, ChannelWater.Kind kind) {
        BlockState neighbor = level.getBlockState(pos.relative(direction));
        return ChannelWater.connects(state, neighbor, direction) && ChannelWater.kind(neighbor) == kind;
    }

    private static float corner(BlockAndTintGetter level, BlockPos pos, BlockState state, ChannelWater.Kind kind, Direction first, Direction second) {
        BlockState firstState = level.getBlockState(pos.relative(first));
        BlockState secondState = level.getBlockState(pos.relative(second));
        BlockState diagonalState = level.getBlockState(pos.relative(first).relative(second));
        boolean hasFirst = ChannelWater.kind(firstState) == kind;
        boolean hasSecond = ChannelWater.kind(secondState) == kind;
        boolean hasDiagonal = ChannelWater.kind(diagonalState) == kind;
        boolean firstIn = hasFirst && ChannelWater.connects(state, firstState, first);
        boolean secondIn = hasSecond && ChannelWater.connects(state, secondState, second);
        boolean firstToDiagonal = hasDiagonal && hasFirst && ChannelWater.connects(firstState, diagonalState, second);
        boolean secondToDiagonal = hasDiagonal && hasSecond && ChannelWater.connects(secondState, diagonalState, first);
        boolean diagonalIn = firstIn && firstToDiagonal || secondIn && secondToDiagonal;
        if (diagonalIn) {
            firstIn |= firstToDiagonal;
            secondIn |= secondToDiagonal;
        }
        float total = height(ChannelWater.level(state));
        int count = 1;
        if (firstIn) {
            total += height(ChannelWater.level(firstState));
            count++;
        }
        if (secondIn) {
            total += height(ChannelWater.level(secondState));
            count++;
        }
        if (diagonalIn) {
            total += height(ChannelWater.level(diagonalState));
            count++;
        }
        return total / count;
    }

    private static RenderType layer(ChannelWater.Kind kind) {
        return kind == ChannelWater.Kind.LAVA ? RenderType.solid() : RenderType.translucent();
    }

    @Override
    public @NotNull ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand, @NotNull ModelData data) {
        ChunkRenderTypeSet types = super.getRenderTypes(state, rand, data);
        ChannelWater.Kind kind = ChannelWater.kind(state);
        return kind == null ? types : ChunkRenderTypeSet.union(types, ChunkRenderTypeSet.of(layer(kind)));
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand, @NotNull ModelData data, @Nullable RenderType renderType) {
        Surface surface = data.get(SURFACE);
        boolean fluidLayer = surface != null && (renderType == null || renderType == layer(surface.kind));
        boolean ownLayer = renderType == null || state == null || super.getRenderTypes(state, rand, data).contains(renderType);
        List<BakedQuad> quads = ownLayer ? super.getQuads(state, side, rand, data, renderType) : List.of();
        if (side != null || !fluidLayer) return quads;
        List<BakedQuad> combined = new ArrayList<>(quads.size() + 5);
        combined.addAll(quads);
        build(surface, combined);
        return combined;
    }

    private static void build(Surface surface, List<BakedQuad> out) {
        ChannelWater.Kind kind = surface.kind;
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                .apply(IClientFluidTypeExtensions.of(kind.fluid()).getStillTexture());
        int scale = 1;
        if (BIG_WATER) {
            scale = Math.max(1, BigWaterChannelSprites.scale(kind.fluid()));
            sprite = BigWaterChannelSprites.sprite(sprite);
        }
        float step = 1.0F / scale;
        float u0 = Math.floorMod(surface.x, scale) * step;
        float v0 = Math.floorMod(surface.z, scale) * step;
        int tint = kind == ChannelWater.Kind.WATER ? 0 : -1;
        int light = kind == ChannelWater.Kind.LAVA ? 240 : 0;

        float minZ = surface.grated[0] ? GRATE_INSET : 0.0F;
        float maxX = surface.grated[1] ? 1.0F - GRATE_INSET : 1.0F;
        float maxZ = surface.grated[2] ? 1.0F - GRATE_INSET : 1.0F;
        float minX = surface.grated[3] ? GRATE_INSET : 0.0F;
        float uMin = u0 + minX * step;
        float uMax = u0 + maxX * step;
        float vMin = v0 + minZ * step;
        float vMax = v0 + maxZ * step;

        QuadBakingVertexConsumer baker = new QuadBakingVertexConsumer();
        begin(baker, sprite, Direction.UP, tint);
        vertex(baker, sprite, Direction.UP, minX, surface.northWest, minZ, uMin, vMin, light);
        vertex(baker, sprite, Direction.UP, minX, surface.southWest, maxZ, uMin, vMax, light);
        vertex(baker, sprite, Direction.UP, maxX, surface.southEast, maxZ, uMax, vMax, light);
        vertex(baker, sprite, Direction.UP, maxX, surface.northEast, minZ, uMax, vMin, light);
        out.add(baker.bakeQuad());

        if (surface.sides[0]) side(baker, out, sprite, Direction.NORTH, maxX, minZ, surface.northEast, minX, minZ, surface.northWest, uMax, uMin, step, tint, light);
        if (surface.sides[1]) side(baker, out, sprite, Direction.EAST, maxX, maxZ, surface.southEast, maxX, minZ, surface.northEast, vMax, vMin, step, tint, light);
        if (surface.sides[2]) side(baker, out, sprite, Direction.SOUTH, minX, maxZ, surface.southWest, maxX, maxZ, surface.southEast, uMin, uMax, step, tint, light);
        if (surface.sides[3]) side(baker, out, sprite, Direction.WEST, minX, minZ, surface.northWest, minX, maxZ, surface.southWest, vMin, vMax, step, tint, light);
    }

    private static void side(QuadBakingVertexConsumer baker, List<BakedQuad> out, TextureAtlasSprite sprite, Direction direction,
                             float leftX, float leftZ, float leftHeight, float rightX, float rightZ, float rightHeight,
                             float leftU, float rightU, float step, int tint, int light) {
        begin(baker, sprite, direction, tint);
        vertex(baker, sprite, direction, leftX, leftHeight, leftZ, leftU, 0.0F, light);
        vertex(baker, sprite, direction, leftX, FLOOR, leftZ, leftU, (leftHeight - FLOOR) * step, light);
        vertex(baker, sprite, direction, rightX, FLOOR, rightZ, rightU, (rightHeight - FLOOR) * step, light);
        vertex(baker, sprite, direction, rightX, rightHeight, rightZ, rightU, 0.0F, light);
        out.add(baker.bakeQuad());
    }

    private static void begin(QuadBakingVertexConsumer baker, TextureAtlasSprite sprite, Direction direction, int tint) {
        baker.setSprite(sprite);
        baker.setDirection(direction);
        baker.setShade(true);
        baker.setHasAmbientOcclusion(false);
        baker.setTintIndex(tint);
    }

    private static void vertex(QuadBakingVertexConsumer baker, TextureAtlasSprite sprite, Direction direction, float x, float y, float z, float u, float v, int light) {
        baker.addVertex(x, y, z).setColor(-1).setUv(sprite.getU(u), sprite.getV(v)).setUv2(light, light)
                .setNormal(direction.getStepX(), direction.getStepY(), direction.getStepZ());
    }
}
