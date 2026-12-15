package com.evandev.spicedcider.mixin.bountifulfares;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.hecco.bountifulfares.definition.item.integration.MapleMeadBottleItem;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@IfModLoaded("bountifulfares")
@Mixin(MapleMeadBottleItem.class)
public class MapleMeadTooltipMixin {
    @Unique
    private static final String spicedcider$REMOVES = "tooltip.bountifulfares.removes";

    @Inject(method = "appendHoverText", at = @At("HEAD"))
    private void spicedcider$markStart(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag, CallbackInfo ci, @Share("start") LocalIntRef start) {
        start.set(tooltip.size());
    }

    @Inject(method = "appendHoverText", at = @At("RETURN"))
    private void spicedcider$dropDuplicateCleanses(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag, CallbackInfo ci, @Share("start") LocalIntRef start) {
        List<Integer> headers = new ArrayList<>();
        for (int i = start.get(); i < tooltip.size(); i++) {
            if (tooltip.get(i).getContents() instanceof TranslatableContents contents && spicedcider$REMOVES.equals(contents.getKey())) {
                headers.add(i);
            }
        }
        if (headers.size() < 2) return;
        int first = headers.get(0);
        int second = headers.get(1);
        int listed = tooltip.size() - second - 1;
        int end = first + 1 + listed;
        if (end > second) return;
        int from = first > start.get() && tooltip.get(first - 1).getString().isEmpty() ? first - 1 : first;
        tooltip.subList(from, end).clear();
    }
}
