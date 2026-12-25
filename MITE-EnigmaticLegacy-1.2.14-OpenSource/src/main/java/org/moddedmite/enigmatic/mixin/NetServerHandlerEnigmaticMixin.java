package org.moddedmite.enigmatic.mixin;

import net.minecraft.NetServerHandler;
import net.minecraft.Packet250CustomPayload;
import net.minecraft.ServerPlayer;
import org.moddedmite.enigmatic.EnigmaticNet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetServerHandler.class)
public abstract class NetServerHandlerEnigmaticMixin {
    @Shadow public ServerPlayer playerEntity;

    @Inject(method = "handleCustomPayload(Lnet/minecraft/Packet250CustomPayload;)V", at = @At("HEAD"))
    private void enigmatic$onServerPayload(Packet250CustomPayload packet, CallbackInfo ci) {
        EnigmaticNet.handleServerPayload(this.playerEntity, packet);
    }
}
