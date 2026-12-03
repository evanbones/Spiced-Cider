package com.evandev.spicedcider.client.events;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.EnumMap;
import java.util.Map;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class LowDurabilityWarning {
    private static final float THRESHOLD = 0.1F;
    private static final Map<EquipmentSlot, Item> LAST_ITEM = new EnumMap<>(EquipmentSlot.class);
    private static final Map<EquipmentSlot, Integer> LAST_DAMAGE = new EnumMap<>(EquipmentSlot.class);

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            LAST_ITEM.clear();
            LAST_DAMAGE.clear();
            return;
        }
        boolean enabled = SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.lowDurabilityWarning, true);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            Item item = stack.isDamageableItem() ? stack.getItem() : null;
            Item lastItem = LAST_ITEM.put(slot, item);
            Integer lastDamage = LAST_DAMAGE.put(slot, item == null ? 0 : stack.getDamageValue());
            if (!enabled || item == null || item != lastItem || lastDamage == null) continue;
            int max = stack.getMaxDamage();
            int damage = stack.getDamageValue();
            if (damage <= lastDamage || damage >= max) continue;
            int limit = Math.max(1, (int) Math.floor(max * THRESHOLD));
            if (max - lastDamage > limit && max - damage <= limit) warn(player, stack);
        }
    }

    private static void warn(LocalPlayer player, ItemStack stack) {
        player.displayClientMessage(Component.translatable("message.spicedcider.low_durability", stack.getHoverName()).withStyle(ChatFormatting.GOLD), true);
        player.playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 0.6F, 0.7F);
    }
}
