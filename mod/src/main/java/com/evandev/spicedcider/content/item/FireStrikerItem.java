package com.evandev.spicedcider.content.item;

import com.evandev.spicedcider.compat.cavernsandchasms.StrikerLighting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.NotNull;

public class FireStrikerItem extends Item {
    public FireStrikerItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResult onItemUseFirst(@NotNull ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (level.getCapability(Capabilities.ItemHandler.BLOCK, context.getClickedPos(), context.getClickedFace()) != null) {
            return InteractionResult.PASS;
        }
        ItemStack flint = new ItemStack(Items.FLINT_AND_STEEL);
        BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());

        boolean success = ModList.get().isLoaded("caverns_and_chasms") && StrikerLighting.light(level, context.getClickedPos(), player);
        if (!success && player != null) {
            BlockState state = level.getBlockState(context.getClickedPos());
            ItemInteractionResult blockResult = state.useItemOn(flint, level, player, context.getHand(), hit);
            success = blockResult.consumesAction();
        }
        if (!success) {
            UseOnContext flintContext = new UseOnContext(level, player, context.getHand(), flint, hit) {};
            success = Items.FLINT_AND_STEEL.useOn(flintContext).consumesAction();
        }

        if (success) {
            awardUse(player, context.getClickedPos(), stack);
            if (player != null && !player.isCreative()) {
                stack.shrink(1);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return InteractionResult.PASS;
    }

    public static void awardUse(Player player, BlockPos pos, ItemStack stack) {
        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
        }
    }

    @Override
    public boolean canPerformAction(@NotNull ItemStack stack, @NotNull ItemAbility itemAbility) {
        return ItemAbilities.DEFAULT_FLINT_ACTIONS.contains(itemAbility);
    }
}
