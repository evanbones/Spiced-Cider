package com.evandev.spicedcider.mixin.quark;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.violetmoon.quark.content.client.module.ChestSearchingModule;

@IfModLoaded("quark")
@Mixin(value = ChestSearchingModule.Client.class, remap = false)
public interface ChestSearchingClientAccessor {
    @Accessor("searchBar")
    EditBox spicedcider$searchBar();

    @Accessor("text")
    String spicedcider$text();

    @Accessor("text")
    void spicedcider$setText(String text);

    @Invoker("updateSearchStatus")
    void spicedcider$updateSearchStatus();
}
