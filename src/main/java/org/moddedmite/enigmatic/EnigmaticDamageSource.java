package org.moddedmite.enigmatic;

import net.minecraft.Entity;
import net.minecraft.EntityDamageSource;

public class EnigmaticDamageSource extends EntityDamageSource {
    public EnigmaticDamageSource(String type, Entity attacker, boolean absoluteTrueDamage, boolean magic) {
        super(type, attacker);
        this.setDamageBypassesMundaneArmor();
        this.setUnblockable();
        if (absoluteTrueDamage) {
            this.setAbsolute();
        }
        if (magic) {
            this.setMagicAspect();
        }
    }

    public static EnigmaticDamageSource trueJudgment(Entity attacker) {
        return new EnigmaticDamageSource("player", attacker, true, true);
    }

    public static EnigmaticDamageSource spellArcane(Entity attacker) {
        return new EnigmaticDamageSource("magic", attacker, false, true);
    }
}
