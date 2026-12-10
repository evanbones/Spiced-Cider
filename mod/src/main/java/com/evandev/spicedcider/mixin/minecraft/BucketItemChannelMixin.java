package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.compat.spelunkery.ChannelWater;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.common.SoundActions;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("spelunkery")
@Mixin(BucketItem.class)
public abstract class BucketItemChannelMixin extends Item {
    @Shadow @Final public Fluid content;

    public BucketItemChannelMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void spicedcider$channelFluid(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (!ChannelWater.enabled()) return;
        ChannelWater.Kind carried = ChannelWater.kindOf(content);
        if (carried == null && content != Fluids.EMPTY) return;
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!state.hasProperty(ChannelWater.FLUID)) return;
        if (carried != null && !ChannelWater.accepts(state, carried)) {
            cir.setReturnValue(InteractionResultHolder.fail(player.getItemInHand(hand)));
            return;
        }
        ItemStack stack = player.getItemInHand(hand);
        ChannelWater.Kind held = ChannelWater.kind(state);
        boolean source = ChannelWater.level(state) == ChannelWater.SOURCE;
        boolean fill = carried != null;
        if (!fill && held == null) return;
        if ((fill ? source : !source) || !level.mayInteract(player, pos) || !player.mayUseItemAt(pos, hit.getDirection(), stack)) {
            cir.setReturnValue(InteractionResultHolder.fail(stack));
            return;
        }
        Fluid fluid = fill ? content : held.fluid();
        if (!level.isClientSide) {
            level.setBlock(pos, ChannelWater.with(state, fill ? carried : null, fill ? ChannelWater.SOURCE : 0), Block.UPDATE_ALL);
            level.gameEvent(player, fill ? GameEvent.FLUID_PLACE : GameEvent.FLUID_PICKUP, pos);
        }
        SoundEvent sound = fill ? fluid.getFluidType().getSound(SoundActions.BUCKET_EMPTY) : fluid.getFluidType().getSound(SoundActions.BUCKET_FILL);
        if (sound != null) level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        player.awardStat(Stats.ITEM_USED.get(this));
        ItemStack result;
        if (fill) {
            result = player.hasInfiniteMaterials() ? stack : ItemUtils.createFilledResult(stack, player, BucketItem.getEmptySuccessItem(stack.copyWithCount(1), player));
        } else {
            result = ItemUtils.createFilledResult(stack, player, new ItemStack(fluid.getBucket()));
        }
        cir.setReturnValue(InteractionResultHolder.sidedSuccess(result, level.isClientSide));
    }
}
