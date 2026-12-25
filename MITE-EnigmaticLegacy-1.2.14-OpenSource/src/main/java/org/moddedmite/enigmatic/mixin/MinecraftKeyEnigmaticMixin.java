package org.moddedmite.enigmatic.mixin;

import net.minecraft.Minecraft;
import org.moddedmite.enigmatic.EnigmaticClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftKeyEnigmaticMixin {
    @Inject(method = "runTick()V", at = @At("TAIL"))
    private void enigmatic$onRunTick(CallbackInfo ci) {
        EnigmaticClient.onClientTick();
    }
}
