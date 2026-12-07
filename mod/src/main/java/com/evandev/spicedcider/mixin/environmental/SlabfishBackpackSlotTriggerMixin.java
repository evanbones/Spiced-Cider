package com.evandev.spicedcider.mixin.environmental;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.environmental.common.entity.animal.slabfish.Slabfish;
import com.teamabnormals.environmental.core.other.EnvironmentalCriteriaTriggers;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("environmental")
@Mixin(Slabfish.class)
public abstract class SlabfishBackpackSlotTriggerMixin {

    @WrapMethod(method = "containerChanged")
    private void spicedcider$triggerBackpackFromSlot(Container container, Operation<Void> original) {
        Slabfish slabfish = (Slabfish) (Object) this;
        boolean hadBackpack = slabfish.hasBackpack();
        original.call(container);
        if (!hadBackpack && slabfish.hasBackpack() && slabfish.getOwner() instanceof ServerPlayer owner) {
            ((PlayerTrigger) EnvironmentalCriteriaTriggers.BACKPACK_SLABFISH.get()).trigger(owner);
        }
    }
}
