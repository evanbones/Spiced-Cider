package com.evandev.spicedcider.compat.accurateblockplacement;

import com.evandev.spicedcider.mixin.accurateblockplacement.AcpCommonAccessor;
import com.evandev.spicedcider.mixin.accurateblockplacement.KeyMappingClickCountAccessor;
import com.evandev.spicedcider.mixin.accurateblockplacement.MinecraftUseItemInvoker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.violetmoon.quark.base.Quark;
import org.violetmoon.quark.content.tools.item.TrowelItem;
import org.violetmoon.quark.content.tweaks.module.ReacharoundPlacingModule;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class PlacementAssist {
    private static final Field ABP_LAST_PLACED = gameRendererField("lastPlacedBlockPos");
    private static final Field ABP_LAST_PLAYER_POS = gameRendererField("lastPlayerPlacedBlockPos");
    @Nullable
    private static Method reacharoundTarget;
    @Nullable
    private static Method targetPos;
    @Nullable
    private static Method targetDir;
    private static boolean reflectionFailed;

    @Nullable
    private static BlockPos lastSeen;
    @Nullable
    private static BlockPos lastPlaced;
    @Nullable
    private static Vec3 lastPlayerPos;

    public record Target(BlockPos anchor, BlockPos place, Direction face, boolean reacharound) {
    }

    @Nullable
    public static Target target(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || !AcpCommonAccessor.spicedcider$isEnabled()) return null;
        if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            InteractionHand hand = trowelHand(player);
            if (hand == null) return null;
            if (!player.isSecondaryUseActive() && InteractiveBlocks.isInteractive(mc.level.getBlockState(hit.getBlockPos()).getBlock())) return null;
            BlockPos place = new BlockPlaceContext(new UseOnContext(player, hand, hit)).getClickedPos();
            return new Target(hit.getBlockPos(), place, hit.getDirection(), false);
        }
        return reacharound(player);
    }

    public static void afterPick(Minecraft mc) {
        if (mc.player == null || mc.screen != null || !mc.options.keyUse.isDown()) {
            reset();
            return;
        }
        Target target = target(mc);
        if (target == null || mc.player.isUsingItem()) return;
        boolean fresh = fresh(target, mc.player);
        lastSeen = target.anchor();
        if (!fresh || ((KeyMappingClickCountAccessor) mc.options.keyUse).spicedcider$getClickCount() > 0) return;
        use(mc, () -> ((MinecraftUseItemInvoker) mc).spicedcider$startUseItem());
    }

    public static void use(Minecraft mc, Runnable startUseItem) {
        Target target = target(mc);
        if (target == null) {
            startUseItem.run();
            return;
        }
        Boolean disabled = AcpCommonAccessor.spicedcider$getDisableNormalItemUse();
        AcpCommonAccessor.spicedcider$setDisableNormalItemUse(false);
        try {
            startUseItem.run();
        } finally {
            AcpCommonAccessor.spicedcider$setDisableNormalItemUse(disabled);
        }
        if (mc.player != null) placed(mc, target, mc.player.position());
    }

    public static boolean suppressRepeat(Minecraft mc) {
        return target(mc) != null;
    }

    private static boolean fresh(Target target, LocalPlayer player) {
        if (target.reacharound()) return !target.place().equals(lastPlaced);
        BlockPos anchor = target.anchor();
        if (!anchor.equals(lastSeen) && !anchor.equals(lastPlaced)) return true;
        if (!anchor.equals(lastPlaced) || lastPlayerPos == null) return false;
        Direction.Axis axis = target.face().getAxis();
        double now = player.position().get(axis);
        double then = lastPlayerPos.get(axis);
        double placed = lastPlaced.get(axis) + (target.face() == Direction.WEST || target.face() == Direction.NORTH ? 1 : 0);
        return Math.abs(then - now) >= 0.99 && Math.abs(then - placed) < Math.abs(now - placed);
    }

    private static void placed(Minecraft mc, Target target, Vec3 playerPos) {
        lastSeen = target.anchor();
        lastPlaced = target.place();
        lastPlayerPos = playerPos;
        if (!target.reacharound() || ABP_LAST_PLACED == null || ABP_LAST_PLAYER_POS == null) return;
        try {
            ABP_LAST_PLACED.set(mc.gameRenderer, target.place());
            ABP_LAST_PLAYER_POS.set(mc.gameRenderer, playerPos);
        } catch (IllegalAccessException ignored) {
        }
    }

    private static void reset() {
        lastSeen = null;
        lastPlaced = null;
        lastPlayerPos = null;
    }

    @Nullable
    private static InteractionHand trowelHand(LocalPlayer player) {
        if (player.getMainHandItem().getItem() instanceof TrowelItem) return InteractionHand.MAIN_HAND;
        if (player.getOffhandItem().getItem() instanceof TrowelItem) return InteractionHand.OFF_HAND;
        return null;
    }

    @Nullable
    private static Target reacharound(LocalPlayer player) {
        if (reflectionFailed || !Quark.ZETA.modules.isEnabled(ReacharoundPlacingModule.class)) return null;
        try {
            if (reacharoundTarget == null) {
                reacharoundTarget = ReacharoundPlacingModule.class.getDeclaredMethod("getPlayerReacharoundTarget", net.minecraft.world.entity.player.Player.class);
                reacharoundTarget.setAccessible(true);
                Class<?> record = reacharoundTarget.getReturnType();
                targetPos = record.getDeclaredMethod("pos");
                targetPos.setAccessible(true);
                targetDir = record.getDeclaredMethod("dir");
                targetDir.setAccessible(true);
            }
            Object result = reacharoundTarget.invoke(Quark.ZETA.modules.get(ReacharoundPlacingModule.class), player);
            if (result == null) return null;
            BlockPos pos = (BlockPos) targetPos.invoke(result);
            Direction dir = (Direction) targetDir.invoke(result);
            BlockPos anchor = dir == Direction.DOWN ? pos.above() : pos.relative(dir);
            return new Target(anchor, pos, dir == Direction.DOWN ? Direction.UP : dir, true);
        } catch (ReflectiveOperationException | RuntimeException e) {
            reflectionFailed = true;
            return null;
        }
    }

    @Nullable
    private static Field gameRendererField(String name) {
        try {
            Field field = net.minecraft.client.renderer.GameRenderer.class.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            return null;
        }
    }
}
