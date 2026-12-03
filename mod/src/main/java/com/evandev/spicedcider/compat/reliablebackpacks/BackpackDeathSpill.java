package com.evandev.spicedcider.compat.reliablebackpacks;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.reliablerequiem.KeptItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class BackpackDeathSpill {
    private static final int CHEST_INVENTORY_SLOT = 36 + EquipmentSlot.CHEST.getIndex();

    private static Method markDeathDrop;
    private static boolean markResolved;

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !ModList.get().isLoaded("reliable_backpacks")) return;
        if (player.serverLevel().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;
        Map<Integer, ItemStack> kept = KeptItems.of(player);
        ItemStack keptBackpack = kept.get(CHEST_INVENTORY_SLOT);
        if (keptBackpack == null || !WornBackpackContainer.hasContents(keptBackpack)) return;
        List<ItemStack> contents = new ArrayList<>();
        keptBackpack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItemsCopy().forEach(contents::add);
        keptBackpack.set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        ItemStack worn = player.getInventory().getItem(CHEST_INVENTORY_SLOT);
        if (WornBackpackContainer.hasContents(worn)) worn.set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        for (ItemStack stack : contents) {
            event.getDrops().add(spill(player, stack));
        }
    }

    private static ItemEntity spill(ServerPlayer player, ItemStack stack) {
        ItemEntity item = new ItemEntity(player.level(), player.getX(), player.getEyeY() - 0.3, player.getZ(), stack);
        item.setPickUpDelay(40);
        float speed = player.getRandom().nextFloat() * 0.5F;
        float angle = player.getRandom().nextFloat() * Mth.TWO_PI;
        item.setDeltaMovement(-Mth.sin(angle) * speed, 0.2F, Mth.cos(angle) * speed);
        markDeathDrop(item);
        return item;
    }

    private static void markDeathDrop(ItemEntity item) {
        if (!markResolved) {
            markResolved = true;
            try {
                markDeathDrop = ItemEntity.class.getMethod("reliableRequiem$setDroppedOnDeath", boolean.class);
            } catch (ReflectiveOperationException ignored) {
            }
        }
        if (markDeathDrop == null) return;
        try {
            markDeathDrop.invoke(item, true);
        } catch (ReflectiveOperationException ignored) {
        }
    }
}
