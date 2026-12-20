package com.evandev.spicedcider.compat.controlify;

import com.evandev.reliable_advancements.gui.EnhancedAdvancementTab;
import com.evandev.reliable_advancements.gui.screens.EnhancedAdvancementsScreen;
import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.screenop.ScreenProcessorProvider;
import dev.isxander.controlify.virtualmouse.VirtualMouseBehaviour;

import java.util.ArrayList;
import java.util.List;

public class AdvancementsScreenProcessor extends ScreenProcessor<EnhancedAdvancementsScreen> {
    private static final int SIDE = 30, TOP = 40, BOTTOM = 30, PADDING = 9;
    private static final float PAN_SPEED = 12.0F;
    private static final float ZOOM_SPEED = 0.35F;
    private static final float DEADZONE = 0.1F;

    public AdvancementsScreenProcessor(EnhancedAdvancementsScreen screen) {
        super(screen);
    }

    public static void register() {
        ScreenProcessorProvider.registerProvider(EnhancedAdvancementsScreen.class, AdvancementsScreenProcessor::new);
    }

    @Override
    public VirtualMouseBehaviour virtualMouseBehaviour() {
        return VirtualMouseBehaviour.CURSOR_ONLY;
    }

    @Override
    public void onControllerUpdate(ControllerEntity controller) {
        super.onControllerUpdate(controller);
        if (screen.isLoading()) return;
        Controlify.instance().virtualMouseHandler().handleCompatibilityBinds(controller);
        if (ControlifyBindings.GUI_NEXT_TAB.on(controller).justPressed()) cycleTab(1);
        else if (ControlifyBindings.GUI_PREV_TAB.on(controller).justPressed()) cycleTab(-1);
        pan(controller);
        zoom(controller);
    }

    private void pan(ControllerEntity controller) {
        EnhancedAdvancementTab tab = screen.selectedTab;
        if (tab == null) return;
        float x = ControlifyBindings.GUI_SECONDARY_NAVI_RIGHT.on(controller).analogueNow() - ControlifyBindings.GUI_SECONDARY_NAVI_LEFT.on(controller).analogueNow();
        float y = ControlifyBindings.GUI_SECONDARY_NAVI_DOWN.on(controller).analogueNow() - ControlifyBindings.GUI_SECONDARY_NAVI_UP.on(controller).analogueNow();
        if (Math.abs(x) < DEADZONE && Math.abs(y) < DEADZONE) return;
        float speed = PAN_SPEED / screen.getZoom();
        tab.scroll(-x * speed, -y * speed, screen.getTabInternalWidth() - 2 * SIDE - 3 * PADDING, screen.getTabInternalHeight() - TOP - BOTTOM - 3 * PADDING);
    }

    private void zoom(ControllerEntity controller) {
        float amount = ControlifyBindings.VMOUSE_PAGE_DOWN.on(controller).analogueNow() - ControlifyBindings.VMOUSE_PAGE_UP.on(controller).analogueNow();
        if (Math.abs(amount) < DEADZONE) return;
        EnhancedAdvancementsScreen.TabBounds bounds = screen.getTabBounds();
        screen.mouseScrolled((bounds.left() + bounds.right()) / 2.0, (bounds.top() + bounds.bottom()) / 2.0, 0, amount * ZOOM_SPEED);
    }

    private void cycleTab(int step) {
        List<EnhancedAdvancementTab> tabs = new ArrayList<>(screen.getTabs().values());
        if (tabs.size() < 2) return;
        int index = Math.max(0, tabs.indexOf(screen.selectedTab));
        screen.selectTab(tabs.get(Math.floorMod(index + step, tabs.size())));
        playFocusChangeSound();
    }
}
