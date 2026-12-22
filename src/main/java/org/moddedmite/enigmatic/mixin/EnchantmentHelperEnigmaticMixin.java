package org.moddedmite.enigmatic.mixin;

import net.minecraft.EnchantmentHelper;
import net.minecraft.EntityLivingBase;
import org.moddedmite.enigmatic.EnigmaticCore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperEnigmaticMixin {
    @Inject(method = "getFortuneModifier(Lnet/minecraft/EntityLivingBase;)I", at = @At("RETURN"), cancellable = true)
    private static void enigmatic$onGetFortuneModifier(EntityLivingBase harvester, CallbackInfoReturnable<Integer> cir) {
        int extra = EnigmaticCore.getExtraFortuneBonus(harvester);
        if (extra > 0) {
            cir.setReturnValue(cir.getReturnValueI() + extra);
        }
    }

    @Inject(method = "getLootingModifier(Lnet/minecraft/EntityLivingBase;)I", at = @At("RETURN"), cancellable = true)
    private static void enigmatic$onGetLootingModifier(EntityLivingBase killer, CallbackInfoReturnable<Integer> cir) {
        int extra = EnigmaticCore.getExtraLootingBonus(killer);
        if (extra > 0) {
            cir.setReturnValue(cir.getReturnValueI() + extra);
        }
    }

    @Inject(method = "getFishingFortuneModifier(Lnet/minecraft/EntityLivingBase;)I", at = @At("RETURN"), cancellable = true)
    private static void enigmatic$onGetFishingFortuneModifier(EntityLivingBase fisher, CallbackInfoReturnable<Integer> cir) {
        int extra = EnigmaticCore.getExtraFishingLuckBonus(fisher);
        if (extra > 0) {
            cir.setReturnValue(cir.getReturnValueI() + extra);
        }
    }

    @Inject(method = "getAquaAffinityModifier(Lnet/minecraft/EntityLivingBase;)Z", at = @At("RETURN"), cancellable = true)
    private static void enigmatic$onGetAquaAffinity(EntityLivingBase harvester, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && harvester instanceof net.minecraft.EntityPlayer) {
            if (org.moddedmite.enigmatic.BaublesBridge.hasEquipped((net.minecraft.EntityPlayer) harvester, org.moddedmite.enigmatic.EnigmaticItems.oceanStone)) {
                cir.setReturnValue(true);
            }
        }
    }
}
