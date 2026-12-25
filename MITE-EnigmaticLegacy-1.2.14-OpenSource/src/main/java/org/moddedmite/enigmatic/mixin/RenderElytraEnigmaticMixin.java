package org.moddedmite.enigmatic.mixin;

import com.inf1nlty.elytra.client.RenderElytra;
import net.minecraft.EntityPlayer;
import org.moddedmite.enigmatic.EnigmaticClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderElytra.class, remap = false)
public abstract class RenderElytraEnigmaticMixin {
    @Inject(method = "renderElytra(Lnet/minecraft/EntityPlayer;)V", at = @At("HEAD"), cancellable = true)
    private static void enigmatic$renderCustomAndBackSlotElytra(EntityPlayer player, CallbackInfo ci) {
        EnigmaticClient.renderUnifiedBackElytra(player);
        ci.cancel();
    }
}
