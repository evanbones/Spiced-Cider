package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Ghast.class)
public class GhastValleySpawnMixin {
    @Unique
    private static final TagKey<Biome> spicedcider$FREQUENT = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("spicedcider", "frequent_ghast_spawns"));

    @WrapOperation(method = "checkGhastSpawnRules", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
    private static int spicedcider$frequentInValleys(RandomSource random, int bound, Operation<Integer> original,
                                                      EntityType<Ghast> ghast, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource source) {
        if (SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.frequentValleyGhasts, false) && level.getBiome(pos).is(spicedcider$FREQUENT)) {
            return original.call(random, 4);
        }
        return original.call(random, bound);
    }
}
