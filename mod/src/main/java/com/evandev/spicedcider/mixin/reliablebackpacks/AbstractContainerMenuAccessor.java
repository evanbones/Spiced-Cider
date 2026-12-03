package com.evandev.spicedcider.mixin.reliablebackpacks;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@IfModLoaded("reliable_backpacks")
@Mixin(AbstractContainerMenu.class)
public interface AbstractContainerMenuAccessor {
    @Nullable
    @Accessor("menuType")
    MenuType<?> spicedcider$getMenuType();

    @Invoker("addSlot")
    Slot spicedcider$addSlot(Slot slot);

    @Invoker("moveItemStackTo")
    boolean spicedcider$moveItemStackTo(ItemStack stack, int startIndex, int endIndex, boolean reverseDirection);
}
