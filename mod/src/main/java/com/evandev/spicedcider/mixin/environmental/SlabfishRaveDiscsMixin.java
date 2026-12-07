package com.evandev.spicedcider.mixin.environmental;

import com.evandev.spicedcider.registry.ModTags;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.environmental.common.entity.animal.slabfish.Slabfish;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("environmental")
@Mixin(Slabfish.class)
public abstract class SlabfishRaveDiscsMixin {

    @WrapOperation(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean spicedcider$raveDiscs(ItemStack stack, TagKey<Item> tag, Operation<Boolean> original) {
        if (tag == ItemTags.CREEPER_DROP_MUSIC_DISCS) return stack.is(ModTags.Items.SLABFISH_RAVE_DISCS);
        return original.call(stack, tag);
    }
}
