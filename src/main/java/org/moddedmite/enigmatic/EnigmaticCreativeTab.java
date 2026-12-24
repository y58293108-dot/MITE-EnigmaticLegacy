package org.moddedmite.enigmatic;

import huix.glacier.api.extension.creativetab.GlacierCreativeTabs;
import net.minecraft.Item;

public class EnigmaticCreativeTab extends GlacierCreativeTabs {
    public EnigmaticCreativeTab() {
        super("enigmaticCreativeTab");
    }

    @Override
    public int getTabIconItemIndex() {
        if (EnigmaticItems.enigmaticItem != null) {
            return EnigmaticItems.enigmaticItem.itemID;
        }
        if (EnigmaticItems.cursedRing != null) {
            return EnigmaticItems.cursedRing.itemID;
        }
        return Item.eyeOfEnder.itemID;
    }
}
