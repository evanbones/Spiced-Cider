package com.evandev.spicedcider.compat.quark.client;

import com.evandev.spicedcider.client.screen.VaultScreen;
import com.evandev.spicedcider.compat.emi.EmiSlotSearch;
import com.evandev.spicedcider.mixin.quark.ChestSearchingClientAccessor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.violetmoon.quark.base.Quark;
import org.violetmoon.quark.content.client.module.ChestSearchingModule;
import org.violetmoon.zeta.module.ZetaModule;

import java.util.function.Predicate;

public class QuarkEmiSearchSync {
    private static boolean synced;
    private static boolean lastQuarkEnabled;
    private static String lastQuarkText = "";
    private static boolean lastEmiHighlight;
    private static String lastEmiText = "";

    public static void register() {
        NeoForge.EVENT_BUS.addListener(QuarkEmiSearchSync::onRender);
        VaultScreen.setSearch(QuarkEmiSearchSync::vaultFilter);
    }

    private static ChestSearchingModule.Client cached;

    private static ChestSearchingModule.Client module() {
        if (cached == null) {
            for (ZetaModule candidate : Quark.ZETA.modules.getModules()) {
                if (candidate instanceof ChestSearchingModule.Client client) cached = client;
            }
        }
        return cached;
    }

    private static Predicate<ItemStack> vaultFilter() {
        ChestSearchingModule.Client module = module();
        if (module == null || !module.searchEnabled) return null;
        if (((ChestSearchingClientAccessor) module).spicedcider$text().isEmpty()) return null;
        return module::namesMatch;
    }

    private static void onRender(ScreenEvent.Render.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?>)) return;
        ChestSearchingModule.Client module = module();
        if (module == null) return;
        ChestSearchingClientAccessor access = (ChestSearchingClientAccessor) module;
        EditBox bar = access.spicedcider$searchBar();
        if (bar == null) return;
        boolean quarkEnabled = module.searchEnabled;
        String quarkText = access.spicedcider$text();
        boolean emiHighlight = EmiSlotSearch.highlight();
        String emiText = EmiSlotSearch.text();
        boolean quarkChanged = synced && (quarkEnabled != lastQuarkEnabled || !quarkText.equals(lastQuarkText));
        boolean emiChanged = !synced || emiHighlight != lastEmiHighlight || !emiText.equals(lastEmiText);
        if (!synced && quarkEnabled && !emiHighlight) {
            quarkChanged = true;
            emiChanged = false;
        }
        if (quarkChanged) {
            EmiSlotSearch.set(quarkEnabled, quarkText);
        } else if (emiChanged && (emiHighlight != quarkEnabled || (emiHighlight && !emiText.equals(quarkText)))) {
            module.searchEnabled = emiHighlight;
            if (emiHighlight) {
                access.spicedcider$setText(emiText);
                bar.setValue(emiText);
            }
            access.spicedcider$updateSearchStatus();
        }
        synced = true;
        lastQuarkEnabled = module.searchEnabled;
        lastQuarkText = access.spicedcider$text();
        lastEmiHighlight = EmiSlotSearch.highlight();
        lastEmiText = EmiSlotSearch.text();
    }
}
