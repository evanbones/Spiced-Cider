package com.evandev.spicedcider.mixin.fieldguide;

import com.evandev.spicedcider.compat.curios.CuriosCompat;
import com.evandev.spicedcider.util.CarriedItems;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

@IfModLoaded("fieldguide")
@Mixin(targets = "com.evandev.fieldguide.client.FieldGuideClient", remap = false)
public class FieldGuideBackpackOpenMixin {

    @Unique
    private static final ResourceLocation spicedcider$FIELD_GUIDE = ResourceLocation.fromNamespaceAndPath("fieldguide", "field_guide");

    @ModifyReturnValue(method = "canOpenGuide", at = @At("RETURN"))
    private static boolean spicedcider$openFromBackpack(boolean canOpen) {
        if (canOpen) return true;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return false;
        Predicate<ItemStack> guide = stack -> spicedcider$FIELD_GUIDE.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        return CarriedItems.has(player, guide) || !CuriosCompat.findEquipped(player, guide).isEmpty();
    }
}
