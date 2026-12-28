package com.evandev.spicedcider.compat.obe;

import fr.madu59.obe.client.api.registry.RegistryApi;
import fr.madu59.obe.client.compat.lootr.LootrCompat;
import org.violetmoon.quark.integration.lootr.client.ClientLootrIntegration;

public class QuarkChestKeys {
    public static void registerLootrChests() {
        RegistryApi.registerModelKey(LootrCompat::getChestCacheKey,
                ClientLootrIntegration.LOOTR_INTEGRATION.chestTE(), ClientLootrIntegration.LOOTR_INTEGRATION.trappedChestTE());
    }
}
