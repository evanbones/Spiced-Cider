package com.evandev.spicedcider.mixin.supplementaries;

import com.evandev.spicedcider.compat.reliableremover.ReliableRemoverCompat;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.common.items.loot.RandomArrowFunction;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@IfModLoaded("supplementaries")
@Mixin(value = RandomArrowFunction.class, remap = false)
public class RandomArrowRemovedPotionMixin {

    @WrapOperation(method = "createRandomQuiver(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;I)Lnet/minecraft/world/item/ItemStack;",
            at = @At(value = "INVOKE", target = "Ljava/util/List;get(I)Ljava/lang/Object;"))
    private static Object spicedcider$skipRemovedPotions(List<ItemStack> arrows, int index, Operation<Object> original, RandomSource random) {
        ItemStack picked = (ItemStack) original.call(arrows, index);
        for (int tries = 0; tries < 8 && spicedcider$unwanted(picked); tries++) {
            picked = (ItemStack) original.call(arrows, random.nextInt(arrows.size()));
        }
        return spicedcider$unwanted(picked) ? new ItemStack(Items.ARROW) : picked;
    }

    @Unique
    private static boolean spicedcider$unwanted(ItemStack stack) {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents != null && contents.potion().isPresent() && contents.potion().get().is(ModTags.QUIVER_POTION_BLACKLIST)) return true;
        return ReliableRemoverCompat.isHiddenFromViewers(stack);
    }
}
