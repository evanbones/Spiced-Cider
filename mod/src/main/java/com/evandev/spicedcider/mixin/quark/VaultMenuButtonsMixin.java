package com.evandev.spicedcider.mixin.quark;

import com.evandev.spicedcider.content.vault.VaultMenu;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.violetmoon.quark.api.IQuarkButtonAllowed;

@IfModLoaded("quark")
@Mixin(value = VaultMenu.class, remap = false)
public class VaultMenuButtonsMixin implements IQuarkButtonAllowed {
}
