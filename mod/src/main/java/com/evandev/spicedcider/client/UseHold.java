package com.evandev.spicedcider.client;

import com.evandev.spicedcider.compat.accurateblockplacement.InteractiveBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.fml.ModList;

import java.util.function.Supplier;

public class UseHold {
    private static final boolean ACCURATE_PLACEMENT = ModList.get().isLoaded("accurateblockplacement");

    private static boolean pressed;
    private static boolean pressUse;
    private static boolean emptyHandedPress;
    private static int pressSlot;
    private static boolean tookItem;
    private static boolean activatedBlock;

    public static void pressed() {
        pressed = true;
    }

    public static boolean blocksUse(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) return false;
        pressUse = pressed;
        pressed = false;
        if (pressUse) {
            emptyHandedPress = player.getMainHandItem().isEmpty();
            pressSlot = player.getInventory().selected;
            tookItem = false;
            activatedBlock = false;
            return false;
        }
        if (!mc.options.keyUse.isDown()) return false;
        if (emptyHandedPress) {
            emptyHandedPress = false;
            tookItem = player.getInventory().selected == pressSlot && !player.getMainHandItem().isEmpty();
        }
        if (tookItem) return true;
        return activatedBlock
                && mc.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && !InteractiveBlocks.isInteractive(mc.level.getBlockState(hit.getBlockPos()).getBlock());
    }

    public static InteractionResult useOn(LocalPlayer player, InteractionHand hand, BlockHitResult hit, Supplier<InteractionResult> use) {
        if (!pressUse || !ACCURATE_PLACEMENT || !(player.getItemInHand(hand).getItem() instanceof BlockItem)) {
            return use.get();
        }
        BlockPos place = new BlockPlaceContext(new UseOnContext(player, hand, hit)).getClickedPos();
        BlockState before = player.level().getBlockState(place);
        InteractionResult result = use.get();
        if (result.consumesAction()) activatedBlock = player.level().getBlockState(place) == before;
        return result;
    }
}
