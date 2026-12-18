package com.evandev.spicedcider.content.soap;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class SoapyWaterWorld {
    private static final Map<Level, Map<BlockPos, Integer>> USED = new WeakHashMap<>();

    private static boolean isWaterSource(BlockState state) {
        return state.is(Blocks.WATER) && state.getFluidState().isSource();
    }

    private static boolean isSoapySource(BlockState state) {
        return state.is(ModBlocks.SOAPY_WATER.get()) && state.getFluidState().isSource();
    }

    private static void makeSoapy(Level level, BlockPos pos) {
        level.setBlock(pos, ModFluids.SOAPY_WATER.get().defaultFluidState().createLegacyBlock(), 3);
        USED.computeIfAbsent(level, l -> new HashMap<>()).remove(pos);
        level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.BLOCKS, 0.8F, 1.0F);
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ItemEntity item) || item.level().isClientSide() || item.tickCount % 5 != 0) return;
        Level level = item.level();
        BlockPos pos = item.blockPosition();
        BlockState state = level.getBlockState(pos);
        ItemStack stack = item.getItem();
        if (Washing.isSoap(stack)) {
            if (!isWaterSource(state)) return;
            makeSoapy(level, pos);
            stack.shrink(1);
            item.setItem(stack);
            return;
        }
        if (!isSoapySource(state)) return;
        ItemStack clean = Washing.soapyWashed(stack);
        if (clean == null) return;
        Map<BlockPos, Integer> used = USED.computeIfAbsent(level, l -> new HashMap<>());
        int spent = used.getOrDefault(pos, 0);
        int count = Math.min(stack.getCount(), Washing.WASHES_PER_SOAP - spent);
        if (count <= 0) return;
        clean.setCount(count);
        if (count == stack.getCount()) {
            item.setItem(clean);
        } else {
            stack.shrink(count);
            item.setItem(stack);
            ItemEntity washed = new ItemEntity(level, item.getX(), item.getY(), item.getZ(), clean, item.getDeltaMovement().x, item.getDeltaMovement().y, item.getDeltaMovement().z);
            level.addFreshEntity(washed);
        }
        level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.4F, 1.4F);
        spent += count;
        if (spent >= Washing.WASHES_PER_SOAP) {
            used.remove(pos);
            level.setBlock(pos, Fluids.WATER.defaultFluidState().createLegacyBlock(), 3);
        } else {
            used.put(pos.immutable(), spent);
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack held = event.getItemStack();
        if (!Washing.isSoap(held)) return;
        Player player = event.getEntity();
        Level level = event.getLevel();
        double reach = player.blockInteractionRange();
        BlockHitResult hit = level.clip(new ClipContext(player.getEyePosition(), player.getEyePosition().add(player.getLookAngle().scale(reach)), ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, player));
        if (hit.getType() != HitResult.Type.BLOCK || !isWaterSource(level.getBlockState(hit.getBlockPos()))) return;
        if (!level.isClientSide()) {
            makeSoapy(level, hit.getBlockPos());
            if (!player.getAbilities().instabuild) held.shrink(1);
        }
        player.swing(event.getHand());
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
    }
}
