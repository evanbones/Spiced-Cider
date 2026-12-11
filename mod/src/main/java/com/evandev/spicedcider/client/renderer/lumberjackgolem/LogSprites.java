package com.evandev.spicedcider.client.renderer.lumberjackgolem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record LogSprites(TextureAtlasSprite side, TextureAtlasSprite end, @Nullable TextureAtlasSprite leaves,
                         @Nullable BlockState leavesState) {
    private static final Map<BlockState, LogSprites> CACHE = new HashMap<>();
    private static final List<String> LOG_WORDS = List.of("_log", "_stem", "_wood", "_hyphae", "_block");

    public static LogSprites of(BlockState log) {
        return CACHE.computeIfAbsent(log, LogSprites::resolve);
    }

    public static void clear() {
        CACHE.clear();
    }

    private static LogSprites resolve(BlockState log) {
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(log);
        BlockState leaves = leavesFor(log);
        return new LogSprites(sprite(model, log, Direction.NORTH), sprite(model, log, Direction.UP),
                leaves == null ? null : sprite(Minecraft.getInstance().getBlockRenderer().getBlockModel(leaves), leaves, Direction.NORTH), leaves);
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
        int color = Minecraft.getInstance().getBlockColors().getColor(leavesState, level, pos, 0);
        return color == -1 ? -1 : 0xFF000000 | color;
    }
}
