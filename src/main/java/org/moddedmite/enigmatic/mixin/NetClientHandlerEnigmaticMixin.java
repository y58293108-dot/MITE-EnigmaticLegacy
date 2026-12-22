package org.moddedmite.enigmatic.mixin;

import net.minecraft.NetClientHandler;
import net.minecraft.Packet250CustomPayload;
import org.moddedmite.enigmatic.EnigmaticNet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetClientHandler.class)
public abstract class NetClientHandlerEnigmaticMixin {
    @Inject(method = "handleCustomPayload(Lnet/minecraft/Packet250CustomPayload;)V", at = @At("HEAD"))
    private void enigmatic$onClientPayload(Packet250CustomPayload packet, CallbackInfo ci) {
        EnigmaticNet.handleClientPayload(packet);
    }
}
