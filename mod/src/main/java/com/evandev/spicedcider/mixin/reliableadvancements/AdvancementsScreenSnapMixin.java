package com.evandev.spicedcider.mixin.reliableadvancements;

import com.evandev.reliable_advancements.gui.EnhancedAdvancementTab;
import com.evandev.reliable_advancements.gui.EnhancedAdvancementWidget;
import com.evandev.reliable_advancements.gui.screens.EnhancedAdvancementsScreen;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.api.vmousesnapping.ISnapBehaviour;
import dev.isxander.controlify.api.vmousesnapping.SnapPoint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.function.Consumer;

@IfModLoaded("controlify")
@IfModLoaded("reliable_advancements")
@Mixin(value = EnhancedAdvancementsScreen.class, remap = false)
public class AdvancementsScreenSnapMixin implements ISnapBehaviour {

    @Unique
    private static final int spicedcider$PADDING = 9;

    @Override
    public void controlify$collectSnapPoints(Consumer<SnapPoint> consumer) {
        EnhancedAdvancementsScreen screen = (EnhancedAdvancementsScreen) (Object) this;
        EnhancedAdvancementTab tab = screen.selectedTab;
        if (tab == null || screen.isLoading()) return;
        EnhancedAdvancementsScreen.TabBounds bounds = screen.getTabBounds();
        float zoom = screen.getZoom();
        int originX = bounds.left() + spicedcider$PADDING;
        int originY = bounds.top() + 2 * spicedcider$PADDING;
        int half = EnhancedAdvancementWidget.ADVANCEMENT_SIZE / 2;
        for (EnhancedAdvancementWidget widget : tab.getWidgets().values()) {
            if (!widget.shouldRender()) continue;
            int x = originX + Math.round((tab.scrollX + ((EnhancedAdvancementWidgetAccessor) widget).spicedcider$drawX() + 3 + half) * zoom);
            int y = originY + Math.round((tab.scrollY + widget.getY() + half) * zoom);
            if (x < originX || x > bounds.right() - spicedcider$PADDING || y < originY || y > bounds.bottom() - spicedcider$PADDING) continue;
            consumer.accept(new SnapPoint(x, y, Math.max(4, Math.round(half * zoom))));
        }
    }
}
