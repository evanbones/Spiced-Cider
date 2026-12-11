package com.evandev.spicedcider.client.events;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class PlainChatFormat {
    @SubscribeEvent
    public static void onPlayerChat(ClientChatReceivedEvent.Player event) {
        if (!SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.plainChatFormat, false)) return;
        ChatType.Bound bound = event.getBoundChatType();
        if (bound == null || !bound.chatType().is(ChatType.CHAT)) return;
        event.setMessage(Component.empty()
                .append(bound.name().copy().withStyle(ChatFormatting.WHITE))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(event.getPlayerChatMessage().decoratedContent().copy().withStyle(ChatFormatting.GRAY)));
    }
}
