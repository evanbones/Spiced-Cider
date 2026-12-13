package com.evandev.spicedcider.compat.supplementaries;

import com.evandev.spicedcider.compat.curios.CharmSlot;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.minecraft.world.inventory.Slot;

public class CharmSlotReferences {

    public static SlotReference of(Slot slot) {
        return slot instanceof CharmSlot charm ? new CurioSlotReference(charm.identifier(), charm.getSlotIndex()) : SlotReference.EMPTY;
    }
}
