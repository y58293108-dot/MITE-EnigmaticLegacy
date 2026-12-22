package org.moddedmite.enigmatic.mixin;

import com.inf1nlty.elytra.client.ElytraClientHandler;
import org.moddedmite.enigmatic.EnigmaticClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ElytraClientHandler.class, remap = false)
public abstract class ElytraClientHandlerEnigmaticMixin {
    @Inject(method = "onClientTick()V", at = @At("HEAD"), cancellable = true)
    private static void enigmatic$onUnifiedElytraClientTick(CallbackInfo ci) {
        EnigmaticClient.handleUnifiedElytraClientTick();
        ci.cancel();
    }
}
