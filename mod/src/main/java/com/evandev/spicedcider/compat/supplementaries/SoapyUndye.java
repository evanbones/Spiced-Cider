package com.evandev.spicedcider.compat.supplementaries;

import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.mehvahdjukaar.supplementaries.common.utils.SoapWashableHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class SoapyUndye {
    @Nullable
    public static ItemStack undyed(ItemStack stack) {
        Item item = stack.getItem();
        if (BlocksColorAPI.getColor(item) == null || !SoapWashableHelper.canCleanColor(item)) return null;
        Item plain = BlocksColorAPI.changeColor(item, null);
        if (plain == null || plain == item) return null;
        return stack.transmuteCopy(plain, stack.getCount());
    }
}
