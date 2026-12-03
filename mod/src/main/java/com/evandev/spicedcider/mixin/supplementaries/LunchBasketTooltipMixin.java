package com.evandev.spicedcider.mixin.supplementaries;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.common.items.components.LunchBaskedContent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@IfModLoaded("supplementaries")
@Mixin(value = LunchBaskedContent.class, remap = false)
public class LunchBasketTooltipMixin {
    @ModifyArg(method = "addToTooltip", at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"))
    private Object spicedcider$grayState(Object line) {
        return line instanceof Component component ? component.copy().withStyle(ChatFormatting.GRAY) : line;
    }
}
