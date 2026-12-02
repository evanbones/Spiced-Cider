package com.evandev.spicedcider.mixin.snowyspirit;

import com.bawnorton.mixinsquared.TargetHandler;
import com.evandev.spicedcider.lodgen.LodThreads;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.structures.IglooPieces;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("snowyspirit")
@Mixin(value = IglooPieces.IglooPiece.class, priority = 1500)
public class IglooSledLodMixin {

    @TargetHandler(mixin = "net.mehvahdjukaar.snowyspirit.mixins.IglooPiecesMixin", name = "snowySpirit$addSleds")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true)
    private void spicedcider$noSledFromLod(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                                           BoundingBox box, ChunkPos chunkPos, BlockPos pos, CallbackInfo outer, CallbackInfo ci) {
        if (LodThreads.isLodThread()) ci.cancel();
    }
}
