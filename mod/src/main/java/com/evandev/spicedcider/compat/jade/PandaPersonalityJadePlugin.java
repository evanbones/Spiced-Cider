package com.evandev.spicedcider.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.Panda;
import snownee.jade.api.Accessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.ui.IBoxElement;

@WailaPlugin
public class PandaPersonalityJadePlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.addTooltipCollectedCallback(1000, PandaPersonalityJadePlugin::addPersonality);
    }

    private static void addPersonality(IBoxElement box, Accessor<?> accessor) {
        if (!(accessor instanceof EntityAccessor entityAccessor) || !(entityAccessor.getEntity() instanceof Panda panda)) return;
        ITooltip tooltip = box.getTooltip();
        if (tooltip.isEmpty()) return;
        String name = displayName(panda.getVariant().getSerializedName());
        String message = tooltip.getMessage();
        if (message != null && message.contains(name)) return;
        tooltip.add(Math.min(1, tooltip.size()), Component.literal(name).withStyle(ChatFormatting.GRAY));
    }

    private static String displayName(String id) {
        StringBuilder out = new StringBuilder();
        for (String part : id.split("_")) {
            if (part.isEmpty()) continue;
            if (!out.isEmpty()) out.append(' ');
            out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1).toLowerCase());
        }
        return out.toString();
    }
}
