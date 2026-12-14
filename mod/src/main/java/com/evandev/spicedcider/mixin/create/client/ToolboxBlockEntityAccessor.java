package com.evandev.spicedcider.mixin.create.client;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.equipment.toolbox.ToolboxBlockEntity;
import com.simibubi.create.content.equipment.toolbox.ToolboxInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@IfModLoaded("create")
@Mixin(value = ToolboxBlockEntity.class, remap = false)
public interface ToolboxBlockEntityAccessor {
    @Accessor("inventory")
    ToolboxInventory spicedcider$getInventory();
}
