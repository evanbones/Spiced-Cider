package com.evandev.spicedcider.mixin.fieldguide;

import com.evandev.spicedcider.compat.fieldguide.FieldGuideCarry;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("fieldguide")
@Mixin(targets = "com.evandev.fieldguide.item.PageItem", remap = false)
public class PageNeedsGuideMixin {

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void spicedcider$needsGuide(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (!FieldGuideCarry.carriesGuide(player)) cir.setReturnValue(InteractionResultHolder.pass(player.getItemInHand(hand)));
    }
}
