package org.moddedmite.enigmatic.mixin;

import com.inf1nlty.elytra.ElytraPhysics;
import net.minecraft.Block;
import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.Entity;
import net.minecraft.EntityDamageResult;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumEntityReachContext;
import net.minecraft.NBTTagCompound;
import net.minecraft.World;
import org.moddedmite.enigmatic.BaublesBridge;
import org.moddedmite.enigmatic.EnigmaticCore;
import org.moddedmite.enigmatic.EnigmaticElytraBridge;
import org.moddedmite.enigmatic.EnigmaticItems;
import org.moddedmite.enigmatic.EnigmaticNet;
import org.moddedmite.enigmatic.EnigmaticPlayerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityPlayer.class, priority = 900)
public abstract class EntityPlayerEnigmaticMixin extends EntityLivingBase {
    public EntityPlayerEnigmaticMixin(World par1World) {
        super(par1World);
    }

    @Inject(method = "onUpdate()V", at = @At("HEAD"))
    private void enigmatic$prePlayerUpdateCaptureElytra(CallbackInfo ci) {
        EntityPlayer self = (EntityPlayer) (Object) this;
        EnigmaticPlayerData d = EnigmaticPlayerData.get(self);
        if (ElytraPhysics.getElytraFlying(self) && EnigmaticElytraBridge.isUsingBaubleSlotElytra(self)) {
            d.savedBackElytraFlying = true;
            d.savedBackElytraTicks = ElytraPhysics.getTicksElytraFlying(self);
        } else {
            d.savedBackElytraFlying = false;
        }
    }

    @Inject(method = "onUpdate()V", at = @At("TAIL"))
    private void enigmatic$onPlayerUpdate(CallbackInfo ci) {
        EnigmaticCore.onPlayerTick((EntityPlayer) (Object) this);
    }

    @Inject(method = "attackEntityFrom(Lnet/minecraft/Damage;)Lnet/minecraft/EntityDamageResult;", at = @At("HEAD"), cancellable = true)
    private void enigmatic$onPlayerAttacked(Damage damage, CallbackInfoReturnable<EntityDamageResult> cir) {
        if (EnigmaticCore.onPlayerAttackedPre((EntityPlayer) (Object) this, damage)) {
            cir.setReturnValue(new EntityDamageResult(this));
        }
    }

    @Inject(method = "onDeath(Lnet/minecraft/DamageSource;)V", at = @At("HEAD"))
    private void enigmatic$onPlayerDeathPre(DamageSource source, CallbackInfo ci) {
        EnigmaticCore.onPlayerDeathPre((EntityPlayer) (Object) this);
    }

    @Inject(method = "clonePlayer(Lnet/minecraft/EntityPlayer;Z)V", at = @At("TAIL"))
    private void enigmatic$onClonePlayer(EntityPlayer oldPlayer, boolean conqueredEnd, CallbackInfo ci) {
        EntityPlayer self = (EntityPlayer) (Object) this;
        EnigmaticPlayerData.get(self).copyPersistentFrom(EnigmaticPlayerData.get(oldPlayer), self, conqueredEnd);
    }

    @Inject(method = "tryToSleepInBedAt(III)V", at = @At("HEAD"), cancellable = true)
    private void enigmatic$onTrySleep(int x, int y, int z, CallbackInfo ci) {
        EntityPlayer self = (EntityPlayer) (Object) this;
        if (EnigmaticCore.isCursed(self)
                && !BaublesBridge.hasEquipped(self, EnigmaticItems.fabulousScroll)
                && !BaublesBridge.hasEquipped(self, EnigmaticItems.heavenScroll)
                && !self.capabilities.isCreativeMode) {
            if (!self.worldObj.isRemote) {
                EnigmaticNet.sendToast(self, "§5七重诅咒缠身，永恒失眠令你无法入睡……");
            }
            ci.cancel();
        }
    }

    @Inject(method = "getCurrentPlayerStrVsBlock(IIIZ)F", at = @At("RETURN"), cancellable = true)
    private void enigmatic$onMiningSpeed(int x, int y, int z, boolean applyHeldItem, CallbackInfoReturnable<Float> cir) {
        float base = cir.getReturnValueF();
        if (base > 0.0F) {
            float mult = EnigmaticCore.getMiningSpeedMultiplier((EntityPlayer) (Object) this);
            if (mult != 1.0F) {
                cir.setReturnValue(base * mult);
            }
        }
    }

    @Inject(method = "getReach(Lnet/minecraft/Block;I)F", at = @At("RETURN"), cancellable = true)
    private void enigmatic$onBlockReach(Block block, int meta, CallbackInfoReturnable<Float> cir) {
        float bonus = EnigmaticCore.getExtraReachBonus((EntityPlayer) (Object) this);
        if (bonus > 0.0F) {
            cir.setReturnValue(cir.getReturnValueF() + bonus);
        }
    }

    @Inject(method = "getReach(Lnet/minecraft/EnumEntityReachContext;Lnet/minecraft/Entity;)F", at = @At("RETURN"), cancellable = true)
    private void enigmatic$onEntityReach(EnumEntityReachContext ctx, Entity target, CallbackInfoReturnable<Float> cir) {
        float bonus = EnigmaticCore.getExtraReachBonus((EntityPlayer) (Object) this);
        if (bonus > 0.0F) {
            cir.setReturnValue(cir.getReturnValueF() + bonus);
        }
    }

    @Inject(method = "addHungerServerSide(F)V", at = @At("HEAD"), cancellable = true)
    private void enigmatic$onAddHunger(float amount, CallbackInfo ci) {
        EntityPlayer self = (EntityPlayer) (Object) this;
        if (EnigmaticPlayerData.get(self).forbiddenFruitEaten
                || BaublesBridge.hasEquipped(self, EnigmaticItems.enigmaticItem)
                || BaublesBridge.hasEquipped(self, EnigmaticItems.voidPearl)) {
            ci.cancel();
        }
    }

    @Inject(method = "getHealthLimit()F", at = @At("RETURN"), cancellable = true)
    private void enigmatic$onGetHealthLimit(CallbackInfoReturnable<Float> cir) {
        float adjusted = EnigmaticCore.adjustHealthLimit((EntityPlayer) (Object) this, cir.getReturnValueF());
        cir.setReturnValue(adjusted);
    }

    @Inject(method = "writeEntityToNBT(Lnet/minecraft/NBTTagCompound;)V", at = @At("TAIL"))
    private void enigmatic$writeNBT(NBTTagCompound nbt, CallbackInfo ci) {
        EnigmaticPlayerData.get((EntityPlayer) (Object) this).writeToNBT(nbt);
    }

    @Inject(method = "readEntityFromNBT(Lnet/minecraft/NBTTagCompound;)V", at = @At("TAIL"))
    private void enigmatic$readNBT(NBTTagCompound nbt, CallbackInfo ci) {
        EnigmaticPlayerData.get((EntityPlayer) (Object) this).readFromNBT(nbt);
    }
}
