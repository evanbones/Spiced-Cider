package com.evandev.spicedcider.compat.create.silo;

import com.evandev.spicedcider.compat.create.CreateMultiblocks;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.logistics.vault.ItemVaultItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class TinSiloItem extends ItemVaultItem {
    public TinSiloItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        List<BlockPos> layer = layer(context);
        InteractionResult result = super.place(context);
        if (!result.consumesAction()) return result;
        for (BlockPos pos : layer) {
            if (!pos.equals(context.getClickedPos())) super.place(BlockPlaceContext.at(context, pos, context.getClickedFace()));
        }
        return result;
    }

    private List<BlockPos> layer(BlockPlaceContext context) {
        Player player = context.getPlayer();
        Direction face = context.getClickedFace();
        if (player == null || player.isShiftKeyDown() || face.getAxis() != Direction.Axis.Y) return List.of();
        Level level = context.getLevel();
        TinSiloBlock.Entity part = ConnectivityHandler.partAt(CreateMultiblocks.SILO_ENTITY.get(), level, context.getClickedPos().relative(face.getOpposite()));
        TinSiloBlock.Entity silo = part == null ? null : part.getControllerBE();
        if (silo == null || silo.getWidth() == 1) return List.of();
        BlockPos start = face == Direction.UP ? silo.getBlockPos().above(silo.getHeight()) : silo.getBlockPos().below();
        if (start.getY() != context.getClickedPos().getY()) return List.of();
        List<BlockPos> layer = new ArrayList<>();
        for (int x = 0; x < silo.getWidth(); x++) {
            for (int z = 0; z < silo.getWidth(); z++) {
                BlockPos pos = start.offset(x, 0, z);
                BlockState state = level.getBlockState(pos);
                if (state.is(getBlock())) continue;
                if (!state.canBeReplaced()) return List.of();
                layer.add(pos);
            }
        }
        return player.isCreative() || context.getItemInHand().getCount() >= layer.size() ? layer : List.of();
    }
}
