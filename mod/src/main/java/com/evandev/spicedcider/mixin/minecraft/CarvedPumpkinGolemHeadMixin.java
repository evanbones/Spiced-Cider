package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.entity.HeadedSnowGolem;
import com.evandev.spicedcider.registry.ModTags;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

@Mixin(CarvedPumpkinBlock.class)
public abstract class CarvedPumpkinGolemHeadMixin {
    @Shadow
    @Final
    @Mutable
    private static Predicate<BlockState> PUMPKINS_PREDICATE;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void spicedcider$tagHeads(CallbackInfo ci) {
        Predicate<BlockState> original = PUMPKINS_PREDICATE;
        PUMPKINS_PREDICATE = state -> original.test(state) || state != null && state.is(ModTags.Blocks.GOLEM_HEADS);
    }

    @WrapOperation(method = "trySpawnGolem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/CarvedPumpkinBlock;spawnGolemInWorld(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/pattern/BlockPattern$BlockPatternMatch;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;)V"))
    private void spicedcider$keepHead(Level level, BlockPattern.BlockPatternMatch match, Entity golem, BlockPos pos, Operation<Void> original) {
        if (golem instanceof SnowGolem snowGolem) {
            ((HeadedSnowGolem) snowGolem).spicedcider$setHead(match.getBlock(0, 0, 0).getState().getBlock());
        }
        original.call(level, match, golem, pos);
    }
}
