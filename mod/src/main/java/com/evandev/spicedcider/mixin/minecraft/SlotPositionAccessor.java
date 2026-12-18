package com.evandev.spicedcider.mixin.minecraft;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Slot.class)
public interface SlotPositionAccessor {
    @Mutable
    @Accessor("x")
    void spicedcider$setSlotX(int x);

    @Mutable
    @Accessor("y")
    void spicedcider$setSlotY(int y);
}
