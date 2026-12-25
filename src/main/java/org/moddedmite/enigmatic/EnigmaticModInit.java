package org.moddedmite.enigmatic;

import net.fabricmc.api.ModInitializer;
import net.xiaoyu233.fml.ModResourceManager;
import net.xiaoyu233.fml.reload.event.MITEEvents;
import org.moddedmite.enigmatic.compat.EnigmaticITFCompat;

public class EnigmaticModInit implements ModInitializer {
    public static final String MOD_ID = "enigmaticlegacy";

    @Override
    public void onInitialize() {
        ModResourceManager.addResourcePackDomain(MOD_ID);
        EnigmaticItems.initTab();
        EnigmaticITFCompat.init();
        MITEEvents.MITE_EVENT_BUS.register(new EnigmaticEventBusHandler());
    }
}
