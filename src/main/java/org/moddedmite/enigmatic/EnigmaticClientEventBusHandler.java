package org.moddedmite.enigmatic;

import com.google.common.eventbus.Subscribe;
import net.minecraft.ResourceLocation;
import net.xiaoyu233.fml.reload.event.SoundsRegisterEvent;

public class EnigmaticClientEventBusHandler {
    private static final String[] SOUNDS = {
            "hhon", "hhoff", "deflect", "shield_trigger", "shield_hit",
            "learn", "pan_clang", "sword_hit_reject", "write", "uneat"
    };

    @Subscribe
    public void onSoundsRegister(SoundsRegisterEvent event) {
        for (String s : SOUNDS) {
            event.registerSound(new ResourceLocation(EnigmaticModInit.MOD_ID, s));
        }
    }
}
