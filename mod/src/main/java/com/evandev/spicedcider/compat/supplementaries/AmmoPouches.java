package com.evandev.spicedcider.compat.supplementaries;

import com.evandev.spicedcider.compat.curios.CurioLocation;
import com.evandev.spicedcider.compat.curios.CuriosCompat;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;

import java.util.function.Predicate;

public class AmmoPouches {

    public static SlotReference find(Player player, boolean needsAmmo) {
        Predicate<ItemStack> predicate = stack -> stack.getItem() instanceof AmmoPouchItem && (!needsAmmo || !selected(stack).isEmpty());
        CurioLocation worn = CuriosCompat.locate(player, predicate);
        if (worn != null) return new CurioSlotReference(worn.identifier(), worn.index());
        if (predicate.test(player.getOffhandItem())) return SlotReference.hand(InteractionHand.OFF_HAND);
        if (predicate.test(player.getMainHandItem())) return SlotReference.hand(InteractionHand.MAIN_HAND);
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            if (predicate.test(player.getInventory().items.get(i))) return SlotReference.inv(i);
        }
        return SlotReference.EMPTY;
    }

    public static ItemStack selectedAmmo(Player player) {
        SlotReference ref = find(player, true);
        return ref.isEmpty() ? ItemStack.EMPTY : selected(ref.get(player));
    }

    public static Item takeAmmo(Player player) {
        SlotReference ref = find(player, true);
        if (ref.isEmpty()) return null;
        ItemStack pouch = ref.get(player);
        ItemStack ammo = selected(pouch);
        if (ammo.isEmpty() || !(pouch.getItem() instanceof AmmoPouchItem item)) return null;
        item.modify(pouch, content -> {
            content.consumeSelected(1);
            return true;
        });
        return ammo.getItem();
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(AmmoPouches::onPickup);
    }

    private static void onPickup(ItemEntityPickupEvent.Pre event) {
        ItemEntity entity = event.getItemEntity();
        Player player = event.getPlayer();
        ItemStack stack = entity.getItem();
        if (entity.hasPickUpDelay() || player.level().isClientSide() || !stack.is(ModTags.Items.MUSKET_AMMO)) return;
        SlotReference ref = find(player, false);
        if (ref.isEmpty() || !(ref.get(player).getItem() instanceof AmmoPouchItem item)) return;
        int before = stack.getCount();
        ItemStack[] rest = {stack.copy()};
        item.modify(ref.get(player), content -> {
            rest[0] = content.tryAdding(rest[0]);
            return rest[0].getCount() != before;
        });
        int taken = before - rest[0].getCount();
        if (taken <= 0) return;
        player.take(entity, taken);
        player.awardStat(Stats.ITEM_PICKED_UP.get(stack.getItem()), taken);
        entity.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, (player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 1.4F + 2.0F);
        if (rest[0].isEmpty()) {
            entity.discard();
            event.setCanPickup(TriState.FALSE);
        } else {
            entity.setItem(rest[0]);
        }
    }

    private static ItemStack selected(ItemStack pouch) {
        AmmoPouchContent content = pouch.get(AmmoPouchRegistration.CONTENT.get());
        return content == null ? ItemStack.EMPTY : content.getSelected();
    }
}
