package com.evandev.spicedcider.compat.vanity;

import tech.thatgravyboat.vanity.common.Vanity;

public final class VanityLeaks {
    public static void release() {
        Vanity.server = null;
    }
}
