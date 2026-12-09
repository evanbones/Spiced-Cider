package com.evandev.spicedcider.mixin.create;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("create")
@Mixin(value = AirCurrent.class, remap = false)
public class AirCurrentHeatBoostMixin {
    @Unique
    private static final TagKey<Block> spicedcider$TICKABLE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("supplementaries", "bellows_tickable"));
    @Unique
    private static final float spicedcider$MAX_EXTRA = 4.0F;

    @Shadow
    @Final
    public IAirCurrentSource source;
    @Shadow
    public Direction direction;
    @Shadow
    public boolean pushing;
    @Shadow
    public float maxDistance;

    @Unique
    private float spicedcider$boost;

    @Inject(method = "tick", at = @At("RETURN"))
    private void spicedcider$boostHeated(CallbackInfo ci) {
        if (direction == null || !pushing || source == null || source.isSourceRemoved()) return;
        Level level = source.getAirCurrentWorld();
        if (level == null || level.isClientSide) return;
        float extra = Math.min(Math.abs(source.getSpeed()) / 64.0F, spicedcider$MAX_EXTRA);
        if (extra <= 0) return;
        spicedcider$boost += extra;
        int ticks = Mth.floor(spicedcider$boost);
        if (ticks <= 0) return;
        spicedcider$boost -= ticks;
        BlockPos origin = source.getAirCurrentPos();
        int reach = Mth.floor(maxDistance) + 1;
        for (int distance = 1; distance <= reach; distance++) {
            BlockPos pos = origin.relative(direction, distance);
            if (!level.isLoaded(pos)) return;
            BlockState state = level.getBlockState(pos);
            if (!state.is(spicedcider$TICKABLE)) continue;
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity != null) spicedcider$tick(level, pos, state, blockEntity, ticks);
        }
    }

    @Unique
    private static <T extends BlockEntity> void spicedcider$tick(Level level, BlockPos pos, BlockState state, T blockEntity, int ticks) {
        for (int i = 0; i < ticks; i++) {
            if (i > 0) {
                state = level.getBlockState(pos);
                if (!state.is(spicedcider$TICKABLE) || level.getBlockEntity(pos) != blockEntity) return;
            }
            @SuppressWarnings("unchecked")
            BlockEntityTicker<T> ticker = (BlockEntityTicker<T>) state.getTicker(level, blockEntity.getType());
            if (ticker == null) return;
            ticker.tick(level, pos, state, blockEntity);
        }
    }
}
