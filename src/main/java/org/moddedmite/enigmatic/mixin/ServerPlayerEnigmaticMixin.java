package org.moddedmite.enigmatic.mixin;

import net.minecraft.DamageSource;
import net.minecraft.EntityPlayer;
import net.minecraft.ServerPlayer;
import org.moddedmite.enigmatic.EnigmaticCore;
import org.moddedmite.enigmatic.EnigmaticPlayerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerPlayer.class, priority = 500)
public abstract class ServerPlayerEnigmaticMixin {
    @Inject(method = "onDeath(Lnet/minecraft/DamageSource;)V", at = @At("HEAD"))
    private void enigmatic$onServerPlayerDeath(DamageSource source, CallbackInfo ci) {
        EnigmaticCore.onPlayerDeathPre((EntityPlayer) (Object) this);
    }

    @Inject(method = "clonePlayer(Lnet/minecraft/EntityPlayer;Z)V", at = @At("TAIL"))
    private void enigmatic$onServerPlayerClone(EntityPlayer oldPlayer, boolean conqueredEnd, CallbackInfo ci) {
        EntityPlayer self = (EntityPlayer) (Object) this;
        EnigmaticPlayerData.get(self).copyPersistentFrom(EnigmaticPlayerData.get(oldPlayer), self, conqueredEnd);
    }
}
