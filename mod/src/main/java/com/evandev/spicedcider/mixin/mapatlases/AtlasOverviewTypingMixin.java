package com.evandev.spicedcider.mixin.mapatlases;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@IfModLoaded("map_atlases")
@Mixin(targets = "pepjebs.mapatlases.client.screen.AtlasOverviewScreen")
public abstract class AtlasOverviewTypingMixin extends Screen {
    @Shadow(remap = false)
    private EditBox activeTextBox;

    protected AtlasOverviewTypingMixin(Component title) {
        super(title);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (activeTextBox != null && activeTextBox.charTyped(codePoint, modifiers)) return true;
        return super.charTyped(codePoint, modifiers);
    }
}
