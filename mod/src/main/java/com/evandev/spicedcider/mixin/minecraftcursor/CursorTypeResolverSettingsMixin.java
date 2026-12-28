package com.evandev.spicedcider.mixin.minecraftcursor;

import com.evandev.spicedcider.client.options.SettingsScreen;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import io.github.fishstiz.minecraftcursor.cursor.resolver.CursorTypeResolver;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.CommonComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@IfModLoaded("minecraft_cursor")
@Mixin(value = CursorTypeResolver.class, remap = false)
public class CursorTypeResolverSettingsMixin {

    @Unique
    private static final Button spicedcider$CLICKABLE_ROW = new Button(Button.builder(CommonComponents.EMPTY, button -> {})) {
        @Override
        public boolean isHovered() {
            return true;
        }
    };

    @ModifyVariable(method = "resolve", at = @At("HEAD"), argsOnly = true)
    private GuiEventListener spicedcider$hoveredSettingsRow(GuiEventListener element, GuiEventListener original, double mouseX, double mouseY) {
        if (!(element instanceof SettingsScreen screen)) return element;
        AbstractWidget widget = screen.widgetAt(mouseX, mouseY);
        if (widget != null) return widget;
        return screen.clickableAt(mouseX, mouseY) ? spicedcider$CLICKABLE_ROW : element;
    }
}
