package org.moddedmite.enigmatic.mixin;

import net.minecraft.GameSettings;
import org.moddedmite.enigmatic.EnigmaticClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameSettings.class)
public abstract class GameSettingsEnigmaticMixin {
    @Inject(method = "initKeybindings()V", at = @At("TAIL"))
    private void enigmatic$onInitKeys(CallbackInfo ci) {
        EnigmaticClient.appendKeyBindings((GameSettings) (Object) this);
    }
}
