package org.moddedmite.enigmatic.mixin;

import net.minecraft.GuiIngame;
import org.moddedmite.enigmatic.EnigmaticClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiIngame.class)
public abstract class GuiIngameEnigmaticHudMixin {
    @Inject(method = "renderGameOverlay(FZII)V", at = @At("TAIL"))
    private void enigmatic$onRenderOverlay(float partialTicks, boolean hasScreen, int mouseX, int mouseY, CallbackInfo ci) {
        EnigmaticClient.renderHud((GuiIngame) (Object) this, partialTicks);
    }
}
