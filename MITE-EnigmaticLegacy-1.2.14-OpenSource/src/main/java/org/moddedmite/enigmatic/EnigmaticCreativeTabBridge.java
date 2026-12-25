package org.moddedmite.enigmatic;

import net.minecraft.CreativeTabs;

public final class EnigmaticCreativeTabBridge {
    public static final boolean HAS_GLACIER_TABS;

    static {
        boolean found = false;
        try {
            Class.forName("huix.glacier.api.extension.creativetab.GlacierCreativeTabs");
            found = true;
        } catch (Throwable ignored) {
        }
        HAS_GLACIER_TABS = found;
    }

    private EnigmaticCreativeTabBridge() {}

    private static final class DirectCreator {
        static CreativeTabs create() {
            return new EnigmaticCreativeTab();
        }
    }

    public static CreativeTabs createTab() {
        if (HAS_GLACIER_TABS) {
            try {
                return DirectCreator.create();
            } catch (Throwable ignored) {
            }
        }
        return CreativeTabs.tabCombat;
    }
}
