package com.evandev.spicedcider.client.renderer.lumberjackdwarf;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record LogSprites(TextureAtlasSprite side, TextureAtlasSprite end, @Nullable TextureAtlasSprite leaves,
                         @Nullable BlockState leavesState, TextureAtlasSprite vine, TextureAtlasSprite twigs,
                         TextureAtlasSprite roots, int rootTint) {
    private static final Map<BlockState, LogSprites> CACHE = new HashMap<>();
    private static final List<String> LOG_WORDS = List.of("_log", "_stem", "_wood", "_hyphae", "_block");
    private static final BlockState VINE = Blocks.VINE.defaultBlockState().setValue(VineBlock.NORTH, true);

    public static LogSprites of(BlockState log) {
        return CACHE.computeIfAbsent(log, LogSprites::resolve);
    }

    public static void clear() {
        CACHE.clear();
    }

    private static LogSprites resolve(BlockState log) {
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(log);
        BlockState leaves = leavesFor(log);
        TextureAtlasSprite side = sprite(model, log, Direction.NORTH);
        return new LogSprites(side, sprite(model, log, Direction.UP),
                leaves == null ? null : sprite(leaves, Direction.NORTH), leaves,
                particle(VINE), particle(Blocks.DEAD_BUSH.defaultBlockState()), particle(Blocks.HANGING_ROOTS.defaultBlockState()),
                rootTint(side));
    }

    private static int rootTint(TextureAtlasSprite bark) {
        NativeImage image = bark.contents().getOriginalImage();
        long red = 0;
        long green = 0;
        long blue = 0;
        int count = 0;
        for (int x = 0; x < bark.contents().width(); x++) {
            for (int y = 0; y < bark.contents().height(); y++) {
                int abgr = image.getPixelRGBA(x, y);
                if ((abgr >>> 24) == 0) {
                    continue;
                }
                red += abgr & 0xFF;
                green += abgr >> 8 & 0xFF;
                blue += abgr >> 16 & 0xFF;
                count++;
            }
        }
        if (count == 0) {
            return -1;
        }
        return FastColor.ARGB32.color(255, brighten(red / count), brighten(green / count), brighten(blue / count));
    }

    private static int brighten(long channel) {
        return (int) Math.min(255, channel * 8 / 5);
    }

    private static TextureAtlasSprite particle(BlockState state) {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(state).getParticleIcon();
    }

    private static TextureAtlasSprite sprite(BlockState state, Direction face) {
        return sprite(Minecraft.getInstance().getBlockRenderer().getBlockModel(state), state, face);
    }

    private static TextureAtlasSprite sprite(BakedModel model, BlockState state, Direction face) {
        return model.getQuads(state, face, RandomSource.create(42L)).stream().findFirst()
                .map(BakedQuad::getSprite).orElseGet(model::getParticleIcon);
    }

    @Nullable
    private static BlockState leavesFor(BlockState log) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(log.getBlock());
        String path = id.getPath().replace("stripped_", "");
        for (String word : LOG_WORDS) {
            if (!path.endsWith(word)) {
                continue;
            }
            Block block = BuiltInRegistries.BLOCK.getOptional(id.withPath(path.substring(0, path.length() - word.length()) + "_leaves")).orElse(null);
            if (block instanceof LeavesBlock) {
                return block.defaultBlockState();
            }
        }
        return null;
    }

    public int leafColor(BlockAndTintGetter level, BlockPos pos) {
        if (leavesState == null) {
            return -1;
        }
        return tint(leavesState, level, pos);
    }

    public int vineColor(BlockAndTintGetter level, BlockPos pos) {
        return tint(VINE, level, pos);
    }

    private static int tint(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        int color = Minecraft.getInstance().getBlockColors().getColor(state, level, pos, 0);
        return color == -1 ? -1 : 0xFF000000 | color;
    }
}
