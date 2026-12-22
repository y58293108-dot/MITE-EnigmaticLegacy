package org.moddedmite.enigmatic.mixin;

import com.inf1nlty.elytra.ElytraPhysics;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import org.moddedmite.enigmatic.EnigmaticElytraBridge;
import org.moddedmite.enigmatic.EnigmaticPlayerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityPlayer.class, priority = 1100)
public abstract class EntityPlayerElytraPostMixin {
    @Inject(method = "onUpdate()V", at = @At("RETURN"))
    private void enigmatic$postElytraBackSlotPhysics(CallbackInfo ci) {
        EntityPlayer self = (EntityPlayer) (Object) this;
        EnigmaticPlayerData d = EnigmaticPlayerData.get(self);
        if (d.savedBackElytraFlying) {
            d.savedBackElytraFlying = false;
            ItemStack backElytra = EnigmaticElytraBridge.findActiveElytra(self);
            if (backElytra != null && !self.onGround && !self.isInWater()) {
                ElytraPhysics.setElytraFlying(self, true);
                ElytraPhysics.setTicksElytraFlying(self, d.savedBackElytraTicks);
                ElytraPhysics.handleFlightPhysics(self, backElytra);
            } else {
                ElytraPhysics.setElytraFlying(self, false);
                ElytraPhysics.setTicksElytraFlying(self, 0);
            }
        }
    }
}
