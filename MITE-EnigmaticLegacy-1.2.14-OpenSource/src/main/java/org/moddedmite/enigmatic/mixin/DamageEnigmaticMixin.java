package org.moddedmite.enigmatic.mixin;

import net.minecraft.Damage;
import net.minecraft.Entity;
import net.minecraft.EntityDamageResult;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import org.moddedmite.enigmatic.EnigmaticCore;
import org.moddedmite.enigmatic.compat.EnigmaticITFCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Damage.class)
public abstract class DamageEnigmaticMixin {
    @Shadow private float amount;
    @Shadow abstract Entity getResponsibleEntity();

    /** False Justice (虚伪审判) True Damage + ITF Lich Phantom Aegis (-35% damage while Lich Shadows guard Lich)! */
    @Inject(method = "applyTargetDefenseModifiers(Lnet/minecraft/EntityLivingBase;Lnet/minecraft/EntityDamageResult;)F", at = @At("HEAD"), cancellable = true)
    private void enigmatic$applyFalseJusticeTrueDamage(EntityLivingBase target, EntityDamageResult result, CallbackInfoReturnable<Float> cir) {
        if (this.amount <= 0.0F) return;
        if (EnigmaticITFCompat.isLich(target)) {
            this.amount = EnigmaticITFCompat.scaleIncomingLichDamage(target, this.amount);
        }
        if (target instanceof EntityPlayer && EnigmaticCore.hasActiveFalseJustice((EntityPlayer) target)) {
            cir.setReturnValue(this.amount);
            return;
        }
        Entity resp = this.getResponsibleEntity();
        if (resp instanceof EntityPlayer && EnigmaticCore.hasActiveFalseJustice((EntityPlayer) resp)) {
            cir.setReturnValue(this.amount);
        }
    }
}
