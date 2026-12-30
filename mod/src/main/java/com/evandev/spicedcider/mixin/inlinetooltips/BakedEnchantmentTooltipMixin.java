package com.evandev.spicedcider.mixin.inlinetooltips;

import cc.cassian.inline_tooltips.InlineTooltips;
import cc.cassian.inline_tooltips.helpers.ModHelpers;
import com.evandev.spicedcider.compat.quark.BakedEnchantmentEffects;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@IfModLoaded("inline_tooltips")
@Mixin(InlineTooltips.class)
public class BakedEnchantmentTooltipMixin {

    @Shadow
    private static void addIcon(ResourceLocation attribute, String amount, List<Component> list, MutableComponent component, @Nullable MutableComponent usedText, int attributeColor) {
    }

    @Inject(method = "addAttributeTooltips", at = @At("TAIL"))
    private static void spicedcider$addBakedEnchantments(ItemStack stack, List<Component> list, MutableComponent component, CallbackInfo ci) {
        if (Minecraft.getInstance().level == null || !InlineTooltips.CONFIG.iconTooltips.attributeTooltips) return;
        int color = ModHelpers.getColour(InlineTooltips.CONFIG.iconTooltips.attributeTooltipColour, ChatFormatting.DARK_GREEN);
        for (BakedEnchantmentEffects.Effect effect : BakedEnchantmentEffects.of(stack, Minecraft.getInstance().level.registryAccess())) {
            addIcon(effect.icon(), effect.amount(), list, component, null, color);
        }
    }
}
