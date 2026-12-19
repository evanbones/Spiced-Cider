package com.evandev.spicedcider.client.wallpaper;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.wallpaper.SkirtingBoard;
import com.evandev.spicedcider.content.wallpaper.WallpaperBlockEntity;
import com.evandev.spicedcider.content.wallpaper.Wallpapers;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class WallpaperModel implements IDynamicBakedModel {
    private static final ChunkRenderTypeSet OWN_TYPES = ChunkRenderTypeSet.of(RenderType.solid(), RenderType.cutout());
    private static final float SKIRTING_OUT = 0.05F;

    private final TextureAtlasSprite particle;
    private final Map<String, BakedQuad[]> papers;
    private final Map<SkirtingBoard, BakedQuad[][]> boards;

    private WallpaperModel(TextureAtlasSprite particle, Map<String, BakedQuad[]> papers, Map<SkirtingBoard, BakedQuad[][]> boards) {
        this.particle = particle;
        this.papers = papers;
        this.boards = boards;
    }

    @SubscribeEvent
    public static void onRegisterLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "wallpaper"), Loader.INSTANCE);
    }

    private static BakedModel base(BlockState base) {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(base);
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand, @NotNull ModelData data, @Nullable RenderType renderType) {
        BlockState base = data.get(WallpaperBlockEntity.BASE);
        WallpaperBlockEntity.Face[] faces = data.get(WallpaperBlockEntity.FACES);
        if (base == null || faces == null) return List.of();
        List<BakedQuad> quads = new ArrayList<>();
        WallpaperBlockEntity.Face covering = side != null && side.getAxis().isHorizontal() ? faces[side.get2DDataValue()] : null;
        BakedModel model = base(base);
        if (covering == null && (renderType == null || model.getRenderTypes(base, rand, ModelData.EMPTY).contains(renderType))) {
            quads.addAll(model.getQuads(base, side, rand, ModelData.EMPTY, renderType));
        }
        if (covering != null && (renderType == null || renderType == RenderType.solid())) {
            BakedQuad[] paper = papers.get(covering.design());
            if (paper != null) quads.add(paper[side.get2DDataValue()]);
        }
        if (side == null && (renderType == null || renderType == RenderType.cutout())) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                WallpaperBlockEntity.Face face = faces[direction.get2DDataValue()];
                if (face == null) continue;
                addBoard(quads, face.bottom(), 0, direction);
                addBoard(quads, face.top(), 1, direction);
            }
        }
        return quads;
    }

    private void addBoard(List<BakedQuad> quads, SkirtingBoard board, int row, Direction direction) {
        if (board == SkirtingBoard.NONE) return;
        BakedQuad[][] quadsFor = boards.get(board);
        if (quadsFor != null) quads.add(quadsFor[row][direction.get2DDataValue()]);
    }

    @Override
    public @NotNull ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand, @NotNull ModelData data) {
        BlockState base = data.get(WallpaperBlockEntity.BASE);
        if (base == null) return OWN_TYPES;
        return ChunkRenderTypeSet.union(base(base).getRenderTypes(base, rand, ModelData.EMPTY), OWN_TYPES);
    }

    @Override
    public @NotNull TextureAtlasSprite getParticleIcon(@NotNull ModelData data) {
        BlockState base = data.get(WallpaperBlockEntity.BASE);
        return base == null ? particle : base(base).getParticleIcon(ModelData.EMPTY);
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
    public @NotNull TextureAtlasSprite getParticleIcon() {
        return particle;
    }

    @Override
    public @NotNull ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }

    private static TextureAtlasSprite sprite(Function<Material, TextureAtlasSprite> sprites, String path) {
        return sprites.apply(new Material(InventoryMenu.BLOCK_ATLAS, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "block/wallpaper/" + path)));
    }

    private static BakedQuad quad(FaceBakery bakery, TextureAtlasSprite sprite, Direction direction, Vector3f from, Vector3f to, float[] uv, @Nullable Direction cull) {
        BlockElementFace face = new BlockElementFace(cull, -1, "", new BlockFaceUV(uv, 0));
        return bakery.bakeQuad(from, to, face, sprite, direction, BlockModelRotation.X0_Y0, null, true);
    }

    public static class Geometry implements IUnbakedGeometry<Geometry> {
        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> sprites, ModelState state, ItemOverrides overrides) {
            FaceBakery bakery = new FaceBakery();
            Map<String, BakedQuad[]> papers = new HashMap<>();
            for (String design : Wallpapers.DESIGNS.keySet()) {
                TextureAtlasSprite sprite = sprite(sprites, design + "_wallpaper");
                BakedQuad[] quads = new BakedQuad[4];
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    quads[direction.get2DDataValue()] = quad(bakery, sprite, direction, new Vector3f(0, 0, 0), new Vector3f(16, 16, 16), new float[]{0, 0, 16, 16}, direction);
                }
                papers.put(design, quads);
            }
            Map<SkirtingBoard, BakedQuad[][]> boards = new EnumMap<>(SkirtingBoard.class);
            for (SkirtingBoard board : SkirtingBoard.values()) {
                if (board == SkirtingBoard.NONE) continue;
                TextureAtlasSprite sprite = sprite(sprites, board.getSerializedName() + "_skirting_board");
                BakedQuad[][] quads = new BakedQuad[2][4];
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    quads[0][direction.get2DDataValue()] = quad(bakery, sprite, direction,
                            new Vector3f(-SKIRTING_OUT, 0, -SKIRTING_OUT), new Vector3f(16 + SKIRTING_OUT, 4, 16 + SKIRTING_OUT), new float[]{0, 12, 16, 16}, null);
                    quads[1][direction.get2DDataValue()] = quad(bakery, sprite, direction,
                            new Vector3f(-SKIRTING_OUT, 12, -SKIRTING_OUT), new Vector3f(16 + SKIRTING_OUT, 16, 16 + SKIRTING_OUT), new float[]{0, 12, 16, 16}, null);
                }
                boards.put(board, quads);
            }
            return new WallpaperModel(sprite(sprites, "white_wallpaper"), papers, boards);
        }
    }

    public static class Loader implements IGeometryLoader<Geometry> {
        public static final Loader INSTANCE = new Loader();

        @Override
        public Geometry read(JsonObject json, JsonDeserializationContext context) {
            return new Geometry();
        }
    }
}
