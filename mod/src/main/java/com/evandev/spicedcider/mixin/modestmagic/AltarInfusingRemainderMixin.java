package com.evandev.spicedcider.mixin.modestmagic;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("modestmagic")
@Mixin(targets = "com.baisylia.modestmagic.block.entity.custom.AltarBlockEntity", remap = false)
public class AltarInfusingRemainderMixin {

    @Unique
    private ItemStack spicedcider$pendingRemainder = ItemStack.EMPTY;
    @Unique
    private Level spicedcider$pendingLevel;
    @Unique
    private double spicedcider$pendingX, spicedcider$pendingY, spicedcider$pendingZ;

    @WrapOperation(method = "tryCraft", at = @At(value = "INVOKE", target = "Lcom/baisylia/modestmagic/block/entity/custom/AltarBlockEntity;spawnItemEntity(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;DDDDDD)V", ordinal = 0))
    private void spicedcider$holdRemainder(Level level, ItemStack stack, double x, double y, double z, double dx, double dy, double dz, Operation<Void> original) {
        this.spicedcider$pendingRemainder = stack;
        this.spicedcider$pendingLevel = level;
        this.spicedcider$pendingX = x;
        this.spicedcider$pendingY = y;
        this.spicedcider$pendingZ = z;
    }

    @WrapOperation(method = "tryCraft", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;copy()Lnet/minecraft/world/item/ItemStack;", ordinal = 0))
    private ItemStack spicedcider$dropRemainderUnlessKept(ItemStack result, Operation<ItemStack> original) {
        ItemStack remainder = this.spicedcider$pendingRemainder;
        Level level = this.spicedcider$pendingLevel;
        this.spicedcider$pendingRemainder = ItemStack.EMPTY;
        this.spicedcider$pendingLevel = null;
        if (!remainder.isEmpty() && level != null && !spicedcider$keepsContainer(result, remainder)) {
            spicedcider$spawn(level, remainder);
        }
        return original.call(result);
    }

    @Unique
    private static boolean spicedcider$keepsContainer(ItemStack result, ItemStack remainder) {
        Item item = result.getItem();
        if (item.hasCraftingRemainingItem() && remainder.is(item.getCraftingRemainingItem())) return true;
        return item instanceof BucketItem && remainder.is(Items.BUCKET);
    }

    @Unique
    private void spicedcider$spawn(Level level, ItemStack stack) {
        ItemEntity entity = new ItemEntity(level, this.spicedcider$pendingX, this.spicedcider$pendingY, this.spicedcider$pendingZ, stack);
        entity.setDeltaMovement(0, 0, 0);
        level.addFreshEntity(entity);
    }
}
