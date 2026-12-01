package com.evandev.spicedcider.mixin.valhelsia;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.stal111.valhelsia_structures.common.block.entity.ExplorersTentBlockEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("valhelsia_structures")
@Mixin(ExplorersTentBlockEntity.class)
public abstract class ExplorersTentBlockEntitySyncMixin {
    @WrapMethod(method = "getUpdateTag")
    private CompoundTag spicedcider$syncContents(HolderLookup.Provider registries, Operation<CompoundTag> original) {
        ExplorersTentBlockEntity tent = (ExplorersTentBlockEntity) (Object) this;
        CompoundTag tag = original.call(registries);
        tag.merge(tent.saveCustomOnly(registries));
        tag.putInt("Color", tent.getColor());
        if (!tag.contains("SleepingBag")) tag.put("SleepingBag", new CompoundTag());
        return tag;
    }
}
