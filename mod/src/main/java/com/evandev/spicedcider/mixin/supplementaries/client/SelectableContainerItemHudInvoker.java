package com.evandev.spicedcider.mixin.supplementaries.client;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.client.hud.SelectableContainerItemHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@IfModLoaded("supplementaries")
@Mixin(value = SelectableContainerItemHud.class, remap = false)
public interface SelectableContainerItemHudInvoker {
    @Invoker("sendSetSlot")
    void spicedcider$sendSetSlot(int slot);
}
