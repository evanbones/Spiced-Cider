package com.evandev.spicedcider.mixin.fieldguide;

import com.evandev.spicedcider.util.CarriedItems;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("fieldguide")
@Mixin(targets = "com.evandev.fieldguide.client.FieldGuideClient", remap = false)
public class FieldGuideBackpackOpenMixin {

    @Unique
    private static final ResourceLocation spicedcider$FIELD_GUIDE = ResourceLocation.fromNamespaceAndPath("fieldguide", "field_guide");

    @ModifyReturnValue(method = "canOpenGuide", at = @At("RETURN"))
    private static boolean spicedcider$openFromBackpack(boolean canOpen) {
        if (canOpen) return true;
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && CarriedItems.has(player, stack -> spicedcider$FIELD_GUIDE.equals(BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }
}
