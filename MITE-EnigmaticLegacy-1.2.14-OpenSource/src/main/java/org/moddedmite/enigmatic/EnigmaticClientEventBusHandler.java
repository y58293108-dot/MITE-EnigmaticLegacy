package org.moddedmite.enigmatic;

import com.google.common.eventbus.Subscribe;
import net.minecraft.ResourceLocation;
import net.xiaoyu233.fml.reload.event.SoundsRegisterEvent;

public class EnigmaticClientEventBusHandler {
    private static final String[] SOUNDS = {
            "hhon", "hhoff", "deflect", "shield_trigger", "shield_hit",
            "learn", "pan_clang", "sword_hit_reject", "write", "uneat",
            "quote_another_demigod", "quote_another_eon", "quote_appaling_presence", "quote_breathes_relieved", "quote_countless_dead", "quote_death_may", "quote_demise_is", "quote_end_doorstep", "quote_eternity_to_keep", "quote_horrible_existence", "quote_i_wandered", "quote_immortal", "quote_its_destruction", "quote_no_peril", "quote_oblivion_rejects", "quote_only_because", "quote_perhaps_you", "quote_poor_creature", "quote_setback", "quote_sulfur_air", "quote_terrifying_form", "quote_toll_paid", "quote_tortured_rocks", "quote_violence_calls", "quote_we_fall", "quote_whether_it_is", "quote_with_dragons", "quote_you_will_endure"
    };

    @Subscribe
    public void onSoundsRegister(SoundsRegisterEvent event) {
        for (String s : SOUNDS) {
            event.registerSound(new ResourceLocation(EnigmaticModInit.MOD_ID, s));
        }
    }
}
