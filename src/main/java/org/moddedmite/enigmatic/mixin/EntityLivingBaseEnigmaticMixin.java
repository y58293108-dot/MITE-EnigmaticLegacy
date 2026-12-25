package org.moddedmite.enigmatic.mixin;

import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.Entity;
import net.minecraft.EntityDamageResult;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumEntityFX;
import net.minecraft.NBTTagCompound;
import net.minecraft.World;
import org.moddedmite.enigmatic.EnigmaticCore;
import org.moddedmite.enigmatic.EnigmaticPlayerData;
import org.moddedmite.enigmatic.compat.EnigmaticITFCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseEnigmaticMixin extends Entity {
    public EntityLivingBaseEnigmaticMixin(World par1World) {
        super(par1World);
    }

    /** 禁忌之果 (Forbidden Fruit): reduces all healing speed / amount by 50%! */
    @ModifyVariable(method = "heal(FLnet/minecraft/EnumEntityFX;)V", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private float enigmatic$scaleForbiddenFruitHeal(float amount) {
        if (amount > 0.0F && (Object) this instanceof EntityPlayer) {
            EntityPlayer ep = (EntityPlayer) (Object) this;
            float mult = 1.0F;
            if (EnigmaticPlayerData.get(ep).forbiddenFruitEaten) {
                mult *= 0.5F;
            }
            if (org.moddedmite.enigmatic.BaublesBridge.hasEquipped(ep, org.moddedmite.enigmatic.EnigmaticItems.voidPearl)) {
                mult *= 0.25F; // Void Pearl drawback: very slow health regeneration (-75%)
            }
            return amount * mult;
        }
        return amount;
    }

    @Inject(method = "onLivingUpdate()V", at = @At("TAIL"))
    private void enigmatic$onLivingUpdateTail(CallbackInfo ci) {
        EnigmaticITFCompat.onLivingTick((EntityLivingBase) (Object) this);
    }

    @Inject(method = "writeEntityToNBT(Lnet/minecraft/NBTTagCompound;)V", at = @At("TAIL"))
    private void enigmatic$writeLichNBT(NBTTagCompound tag, CallbackInfo ci) {
        EnigmaticITFCompat.onWriteNBT((EntityLivingBase) (Object) this, tag);
    }

    @Inject(method = "readEntityFromNBT(Lnet/minecraft/NBTTagCompound;)V", at = @At("TAIL"))
    private void enigmatic$readLichNBT(NBTTagCompound tag, CallbackInfo ci) {
        EnigmaticITFCompat.onReadNBT((EntityLivingBase) (Object) this, tag);
    }

    @Inject(method = "attackEntityFrom(Lnet/minecraft/Damage;)Lnet/minecraft/EntityDamageResult;", at = @At("HEAD"), cancellable = true)
    private void enigmatic$onLivingAttacked(Damage damage, CallbackInfoReturnable<EntityDamageResult> cir) {
        if (damage == null || damage.getSource() == null) return;
        Entity resp = damage.getSource().getResponsibleEntity();
        if (resp instanceof EntityPlayer && (Object) this != resp) {
            if (EnigmaticCore.onEntityAttackedByPlayer((EntityLivingBase) (Object) this, damage, (EntityPlayer) resp)) {
                cir.setReturnValue(new EntityDamageResult(this));
                return;
            }
        }
        if (EnigmaticITFCompat.isLich(resp) && (Object) this != resp) {
            EnigmaticITFCompat.onLichDealDamage(resp, (EntityLivingBase) (Object) this, 1.0F);
        }
    }

    @Inject(method = "getProtectionFromArmor(Lnet/minecraft/DamageSource;Z)F", at = @At("RETURN"), cancellable = true)
    private void enigmatic$onGetProtectionFromArmor(DamageSource source, boolean includeEnchants, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof EntityPlayer) {
            cir.setReturnValue(EnigmaticCore.modifyArmorProtection((EntityPlayer) (Object) this, cir.getReturnValueF()));
        }
    }

    @Inject(method = "onDeath(Lnet/minecraft/DamageSource;)V", at = @At("HEAD"))
    private void enigmatic$onLivingDeath(DamageSource source, CallbackInfo ci) {
        EnigmaticCore.onEntityKilled((EntityLivingBase) (Object) this, source);
    }
}
