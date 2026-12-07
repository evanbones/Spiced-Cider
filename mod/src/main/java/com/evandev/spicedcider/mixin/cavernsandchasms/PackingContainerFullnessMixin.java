package com.evandev.spicedcider.mixin.cavernsandchasms;

import com.evandev.spicedcider.compat.cavernsandchasms.PackingContainers;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.caverns_and_chasms.common.item.PackingContainerItem;
import com.teamabnormals.caverns_and_chasms.common.item.component.PackingContainerContents;
import com.teamabnormals.caverns_and_chasms.core.registry.CCDataComponents;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.math.Fraction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@IfModLoaded("caverns_and_chasms")
@Mixin(PackingContainerItem.class)
public abstract class PackingContainerFullnessMixin {
    @WrapOperation(method = "appendHoverText", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;mulAndTruncate(Lorg/apache/commons/lang3/math/Fraction;I)I"))
    private int spicedcider$itemCount(Fraction weight, int scale, Operation<Integer> original, @Local(argsOnly = true) ItemStack stack) {
        PackingContainerContents contents = stack.get(CCDataComponents.PACKING_CONTAINER_CONTENTS.get());
        return contents == null ? original.call(weight, scale) : contents.count();
    }

    @ModifyArg(method = "appendHoverText", at = @At(value = "INVOKE", target = "Ljava/lang/Integer;valueOf(I)Ljava/lang/Integer;", ordinal = 1))
    private int spicedcider$capacity(int scale, @Local(argsOnly = true) ItemStack stack) {
        PackingContainerContents contents = stack.get(CCDataComponents.PACKING_CONTAINER_CONTENTS.get());
        if (contents == null || contents.count() <= 0 || contents.weight().compareTo(Fraction.ZERO) <= 0) {
            return 64 * PackingContainers.STACKS;
        }
        return Fraction.getFraction(contents.count(), 1).divideBy(contents.weight()).intValue();
    }
}
