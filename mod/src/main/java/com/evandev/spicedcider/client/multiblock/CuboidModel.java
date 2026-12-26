package com.evandev.spicedcider.client.multiblock;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.multiblock.Cuboid;
import com.evandev.spicedcider.content.multiblock.CuboidBlock;
import com.evandev.spicedcider.content.multiblock.CuboidEntity;
import com.evandev.spicedcider.content.multiblock.PortConnections;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.NeoForgeRenderTypes;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class CuboidModel implements IDynamicBakedModel {
    private static final ModelProperty<Set<Direction>> ATTACHED = new ModelProperty<>();
    private static final float LIFT = 0.1F;
    private static final ChunkRenderTypeSet LAYERS = ChunkRenderTypeSet.of(RenderType.cutoutMipped());

    private final TextureAtlasSprite particle;
    private final TextureAtlasSprite[] walls;
    private final TextureAtlasSprite[] lids;
    private final TextureAtlasSprite[] fronts;
    private final TextureAtlasSprite[] vents;
    private final TextureAtlasSprite[] ports;
    private final ItemTransforms transforms;
    private final ItemOverrides overrides;
    private final Map<Key, List<BakedQuad>> cache = new ConcurrentHashMap<>();

    private record Key(Cuboid.Shape shape, Direction facing, Direction side, int port) {
    }

    private CuboidModel(IGeometryBakingContext context, Function<Material, TextureAtlasSprite> sprites, ItemOverrides overrides) {
        this.particle = sprites.apply(context.getMaterial("particle"));
        this.walls = series(context, sprites, "wall_");
        if (context.hasMaterial("wall")) Arrays.fill(this.walls, sprites.apply(context.getMaterial("wall")));
        this.lids = series(context, sprites, "lid_");
        this.fronts = series(context, sprites, "front_");
        this.vents = series(context, sprites, "vent_");
        this.ports = series(context, sprites, "port_", Cuboid.CLOSED);
        this.transforms = context.getTransforms();
        this.overrides = overrides;
    }

    private static TextureAtlasSprite[] series(IGeometryBakingContext context, Function<Material, TextureAtlasSprite> sprites, String prefix) {
        return series(context, sprites, prefix, Cuboid.MAX_WIDTH);
    }

    private static TextureAtlasSprite[] series(IGeometryBakingContext context, Function<Material, TextureAtlasSprite> sprites, String prefix, int count) {
        TextureAtlasSprite[] series = new TextureAtlasSprite[count];
        for (int i = 0; i < series.length; i++) {
            if (context.hasMaterial(prefix + (i + 1))) series[i] = sprites.apply(context.getMaterial(prefix + (i + 1)));
        }
        return series;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        if (!data.has(CuboidEntity.SHAPE)) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be == null) return data;
            data = be.getModelData();
        }
        Cuboid.Shape shape = data.get(CuboidEntity.SHAPE);
        if (shape == null || ports[0] == null || !state.hasProperty(HorizontalDirectionalBlock.FACING)) return data;
        EnumSet<Direction> attached = EnumSet.noneOf(Direction.class);
        for (Direction side : Direction.values()) {
            if (shape.port(side) == Cuboid.AUTO && !CuboidBlock.blocked(state, side) && PortConnections.attached(level, pos, side)) attached.add(side);
        }
        return attached.isEmpty() ? data : data.derive().with(ATTACHED, attached).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType renderType) {
        if (side == null) return List.of();
        Cuboid.Shape shape = data.get(CuboidEntity.SHAPE);
        if (shape == null) shape = Cuboid.Shape.SINGLE;
        Set<Direction> attached = data.get(ATTACHED);
        Direction facing = state != null && state.hasProperty(HorizontalDirectionalBlock.FACING) ? state.getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
        int port = side == facing || side == Direction.UP ? 0 : shape.port(side);
        if (port == Cuboid.AUTO && attached != null && attached.contains(side)) port = Cuboid.BOTH;
        return cache.computeIfAbsent(new Key(shape, facing, side, port), this::bake);
    }

    private List<BakedQuad> bake(Key key) {
        Cuboid.Shape shape = key.shape();
        Direction side = key.side();
        int width = shape.width();
        int column;
        int row;
        int rows = side.getAxis().isVertical() ? width : shape.height();
        if (side.getAxis().isVertical()) {
            column = shape.dx();
            row = side == Direction.UP ? shape.dz() : width - 1 - shape.dz();
        } else {
            Direction right = side.getCounterClockWise();
            int along = right.getAxis() == Direction.Axis.X ? shape.dx() : shape.dz();
            column = right.getAxisDirection() == Direction.AxisDirection.POSITIVE ? along : width - 1 - along;
            row = shape.height() - 1 - shape.dy();
        }
        List<BakedQuad> quads = new ArrayList<>();
        TextureAtlasSprite lid = side.getAxis().isVertical() ? lids[width - 1] : null;
        if (lid != null) {
            quads.add(quad(side, lid, 0, 0, 16, 16, column / (float) width, row / (float) width, (column + 1) / (float) width, (row + 1) / (float) width, 0.0F));
        } else {
            float u = cell(column, width) / 4.0F;
            float v = cell(row, rows) / 4.0F;
            quads.add(quad(side, walls[width - 1], 0, 0, 16, 16, u, v, u + 0.25F, v + 0.25F, 0.0F));
        }
        TextureAtlasSprite[] series = side == key.facing() ? fronts : side == Direction.UP ? vents : null;
        int size = Math.min(width, rows);
        if (series != null && series[size - 1] != null) {
            int left = (width - size) * 8;
            int top = side.getAxis().isVertical() ? (rows - size) * 8 : (rows - size) * 16;
            overlay(quads, side, series[size - 1], column * 16 - left, row * 16 - top, size * 16, LIFT);
        }
        int port = key.port();
        if (port > 0 && ports[port - 1] != null) overlay(quads, side, ports[port - 1], 0, 0, 16, LIFT * 2);
        return List.copyOf(quads);
    }

    private static int cell(int index, int count) {
        return count == 1 ? 3 : index == 0 ? 0 : index == count - 1 ? 2 : 1;
    }

    private static void overlay(List<BakedQuad> quads, Direction side, TextureAtlasSprite sprite, int x, int y, int size, float lift) {
        int x0 = Math.max(0, x);
        int y0 = Math.max(0, y);
        int x1 = Math.min(size, x + 16);
        int y1 = Math.min(size, y + 16);
        if (x0 >= x1 || y0 >= y1) return;
        float scale = size;
        quads.add(quad(side, sprite, x0 - x, y0 - y, x1 - x, y1 - y, x0 / scale, y0 / scale, x1 / scale, y1 / scale, lift));
    }

    private static BakedQuad quad(Direction side, TextureAtlasSprite sprite, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, float lift) {
        QuadBakingVertexConsumer consumer = new QuadBakingVertexConsumer();
        consumer.setSprite(sprite);
        consumer.setDirection(side);
        consumer.setShade(true);
        consumer.setHasAmbientOcclusion(true);
        vertex(consumer, side, x0, y0, sprite.getU(u0), sprite.getV(v0), lift);
        vertex(consumer, side, x0, y1, sprite.getU(u0), sprite.getV(v1), lift);
        vertex(consumer, side, x1, y1, sprite.getU(u1), sprite.getV(v1), lift);
        vertex(consumer, side, x1, y0, sprite.getU(u1), sprite.getV(v0), lift);
        return consumer.bakeQuad();
    }

    private static void vertex(QuadBakingVertexConsumer consumer, Direction side, float x, float y, float u, float v, float lift) {
        Direction right = side.getAxis().isVertical() ? Direction.EAST : side.getCounterClockWise();
        Direction up = side == Direction.UP ? Direction.NORTH : side == Direction.DOWN ? Direction.SOUTH : Direction.UP;
        float across = (x - 8.0F) / 16.0F;
        float along = (8.0F - y) / 16.0F;
        float out = 0.5F + lift / 16.0F;
        consumer.addVertex(0.5F + right.getStepX() * across + up.getStepX() * along + side.getStepX() * out,
                        0.5F + right.getStepY() * across + up.getStepY() * along + side.getStepY() * out,
                        0.5F + right.getStepZ() * across + up.getStepZ() * along + side.getStepZ() * out)
                .setColor(-1).setUv(u, v).setUv2(0, 0).setNormal(side.getStepX(), side.getStepY(), side.getStepZ());
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        return LAYERS;
    }

    @Override
    public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) {
        return List.of(NeoForgeRenderTypes.ITEM_LAYERED_CUTOUT_MIPPED.get());
    }

    @Override
    public boolean useAmbientOcclusion() {
        return true;
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean usesBlockLight() {
        return true;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return particle;
    }

    @Override
    public ItemTransforms getTransforms() {
        return transforms;
    }

    @Override
    public ItemOverrides getOverrides() {
        return overrides;
    }

    private static class Geometry implements IUnbakedGeometry<Geometry> {
        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> sprites, ModelState state, ItemOverrides overrides) {
            return new CuboidModel(context, sprites, overrides);
        }
    }

    private static class Loader implements IGeometryLoader<Geometry> {
        @Override
        public Geometry read(JsonObject json, JsonDeserializationContext context) throws JsonParseException {
            return new Geometry();
        }
    }

    @EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
    static class Registration {
        @SubscribeEvent
        static void register(ModelEvent.RegisterGeometryLoaders event) {
            event.register(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "multiblock"), new Loader());
        }
    }
}
