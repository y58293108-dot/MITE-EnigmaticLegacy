package org.moddedmite.enigmatic.mixin;

import net.minecraft.Entity;
import net.minecraft.EntityEnderman;
import net.minecraft.EntityMob;
import net.minecraft.NBTTagCompound;
import net.minecraft.World;
import org.moddedmite.enigmatic.EnigmaticCore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityEnderman.class)
public abstract class EntityEndermanEnigmaticMixin extends EntityMob {
    public EntityEndermanEnigmaticMixin(World par1World) {
        super(par1World);
    }

    @Inject(method = "onLivingUpdate()V", at = @At("HEAD"))
    private void enigmatic$tickTeleportBlock(CallbackInfo ci) {
        if (!this.worldObj.isRemote) {
            EnigmaticCore.tickEndermanTeleportBlock((EntityEnderman) (Object) this);
        }
    }

    @Inject(method = "teleportTo(DDD)Z", at = @At("HEAD"), cancellable = true)
    private void enigmatic$cancelTeleportTo(double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (EnigmaticCore.isEndermanTeleportBlocked((EntityEnderman) (Object) this)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Inject(method = "teleportRandomly()Z", at = @At("HEAD"), cancellable = true)
    private void enigmatic$cancelTeleportRandomly(CallbackInfoReturnable<Boolean> cir) {
        if (EnigmaticCore.isEndermanTeleportBlocked((EntityEnderman) (Object) this)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Inject(method = "teleportToEntity(Lnet/minecraft/Entity;)Z", at = @At("HEAD"), cancellable = true)
    private void enigmatic$cancelTeleportToEntity(Entity target, CallbackInfoReturnable<Boolean> cir) {
        if (EnigmaticCore.isEndermanTeleportBlocked((EntityEnderman) (Object) this)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Inject(method = "writeEntityToNBT(Lnet/minecraft/NBTTagCompound;)V", at = @At("TAIL"))
    private void enigmatic$writeEndermanBlockNBT(NBTTagCompound nbt, CallbackInfo ci) {
        int left = EnigmaticCore.getEndermanTeleportBlockTicks((EntityEnderman) (Object) this);
        if (left > 0) {
            nbt.setInteger("ELTeleportBlock", left);
        }
    }

    @Inject(method = "readEntityFromNBT(Lnet/minecraft/NBTTagCompound;)V", at = @At("TAIL"))
    private void enigmatic$readEndermanBlockNBT(NBTTagCompound nbt, CallbackInfo ci) {
        if (nbt.hasKey("ELTeleportBlock")) {
            int left = nbt.getInteger("ELTeleportBlock");
            if (left > 0) {
                EnigmaticCore.blockEndermanTeleport((EntityEnderman) (Object) this, left);
            }
        }
    }
}
