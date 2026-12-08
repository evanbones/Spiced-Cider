package com.evandev.spicedcider.content.item;

import com.evandev.spicedcider.content.entity.MeteorEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

public class MeteorWandItem extends Item {
    public static final double RANGE = 64.0;

    public MeteorWandItem(Properties properties) {
        super(properties);
    }

    @Nullable
    public static BlockHitResult target(Player player, float partialTick) {
        HitResult hit = player.pick(RANGE, partialTick, false);
        return hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK ? block : null;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = target(player, 1.0F);
        if (hit == null) return InteractionResultHolder.fail(stack);
        if (level instanceof ServerLevel server) {
            MeteorEntity.launch(server, player, hit.getBlockPos().relative(hit.getDirection()));
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        stack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
