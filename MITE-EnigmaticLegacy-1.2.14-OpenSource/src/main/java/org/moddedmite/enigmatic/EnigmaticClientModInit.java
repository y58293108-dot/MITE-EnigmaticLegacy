package org.moddedmite.enigmatic;

import net.fabricmc.api.ClientModInitializer;
import net.xiaoyu233.fml.ModResourceManager;
import net.xiaoyu233.fml.reload.event.MITEEvents;

public class EnigmaticClientModInit implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModResourceManager.addResourcePackDomain(EnigmaticModInit.MOD_ID);
        MITEEvents.MITE_EVENT_BUS.register(new EnigmaticClientEventBusHandler());
    }
}
