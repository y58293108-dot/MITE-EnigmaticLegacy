package org.moddedmite.enigmatic;

import net.fabricmc.api.ModInitializer;
import net.xiaoyu233.fml.reload.event.MITEEvents;

public class EnigmaticModInit implements ModInitializer {
    public static final String MOD_ID = "enigmaticlegacy";

    @Override
    public void onInitialize() {
        MITEEvents.MITE_EVENT_BUS.register(new EnigmaticEventBusHandler());
    }
}
