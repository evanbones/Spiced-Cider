package com.evandev.spicedcider.compat.treeliable;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.entities.lumberjackgolem.LumberjackGolem;
import com.evandev.spicedcider.entities.lumberjackgolem.TreeFelling;
import com.evandev.treeliable.api.TreeData;
import com.evandev.treeliable.common.chop.ChopUtil;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

public class TreeliableFelling {
    private static final GameProfile PROFILE = new GameProfile(UUID.fromString("5f1c1b7e-8a3d-4a64-9b0e-6c2f7a1d9e42"), "[Lumberjack Golem]");

    @Nullable
    public static TreeFelling.Tree find(ServerLevel level, BlockPos base) {
        BlockState state = level.getBlockState(base);
        if (!ChopUtil.isBlockChoppable(level, base, state)) {
            return null;
        }
        TreeData tree = ChopUtil.getTree(level, base);
        if (!tree.isAProperTree(true)) {
            return null;
        }
        Set<BlockPos> logs = tree.getLogBlocks();
        return new TreeFelling.Tree(base, logs.size(), (int) logs.stream().filter(pos -> pos.getY() == base.getY() && !pos.equals(base)).count());
    }

    public static void fell(ServerLevel level, LumberjackGolem golem, BlockPos base, ItemStack axe) {
        ServerPlayer chopper = FakePlayerFactory.get(level, PROFILE);
        chopper.setPos(golem.getX(), golem.getY(), golem.getZ());
        chopper.setItemInHand(InteractionHand.MAIN_HAND, axe);
        BlockState state = level.getBlockState(base);
        try {
            ChopUtil.chop(chopper, level, base, state, axe, null, 1, true);
            if (level.getBlockState(base).is(state.getBlock())) {
                Block.dropResources(state, level, base, null, chopper, axe);
                level.destroyBlock(base, false, golem);
            }
        } catch (Exception e) {
            SpicedCider.LOGGER.warn("Lumberjack Golem could not fell the tree at {}", base, e);
        } finally {
            chopper.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
    }
}
