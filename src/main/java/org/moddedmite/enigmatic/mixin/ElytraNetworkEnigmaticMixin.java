package org.moddedmite.enigmatic.mixin;

import com.inf1nlty.elytra.ElytraNetwork;
import com.inf1nlty.elytra.ElytraPhysics;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import org.moddedmite.enigmatic.EnigmaticElytraBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ElytraNetwork.class, remap = false)
public abstract class ElytraNetworkEnigmaticMixin {
    @Inject(method = "handleStartPacket(Lnet/minecraft/EntityPlayer;)V", at = @At("HEAD"), cancellable = true)
    private static void enigmatic$handleStartFromChestOrBauble(EntityPlayer player, CallbackInfo ci) {
        ci.cancel();
        if (player == null) return;
        ItemStack active = EnigmaticElytraBridge.findActiveElytra(player);
        if (active != null && !player.onGround && !player.isInWater() && player.motionY < 0.0D) {
            ElytraPhysics.setElytraFlying(player, true);
            ElytraPhysics.setTicksElytraFlying(player, 0);
        }
    }
}
