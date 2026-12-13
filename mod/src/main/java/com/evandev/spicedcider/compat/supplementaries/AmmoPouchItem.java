package com.evandev.spicedcider.compat.supplementaries;

import net.mehvahdjukaar.supplementaries.common.items.SelectableContainerItem;
import net.minecraft.core.component.DataComponentType;

public class AmmoPouchItem extends SelectableContainerItem<AmmoPouchContent, AmmoPouchContent.Mutable> {
    public static final int SLOTS = 6;

    public AmmoPouchItem(Properties properties) {
        super(properties);
    }

    @Override
    public DataComponentType<AmmoPouchContent> getComponentType() {
        return AmmoPouchRegistration.CONTENT.get();
    }

    @Override
    public int getMaxSlots() {
        return SLOTS;
    }
}
