package org.moddedmite.enigmatic.mixin;

import baubles.common.container.InventoryBaubles;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import org.moddedmite.enigmatic.BaublesBridge;
import org.moddedmite.enigmatic.ItemEnigmaticRelic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.ref.WeakReference;
import java.util.Arrays;

@Mixin(value = InventoryBaubles.class, remap = false)
public abstract class InventoryBaublesEnigmaticMixin {
    @Shadow public ItemStack[] stackList;
    @Shadow public WeakReference<EntityPlayer> player;

    @Inject(method = "<init>(Lnet/minecraft/EntityPlayer;)V", at = @At("RETURN"), require = 0)
    private void enigmatic$expandBaublesArray(EntityPlayer p, CallbackInfo ci) {
        if (this.stackList != null && this.stackList.length < BaublesBridge.TOTAL_BAUBLE_SLOTS) {
            this.stackList = Arrays.copyOf(this.stackList, BaublesBridge.TOTAL_BAUBLE_SLOTS);
        }
    }

    @Inject(method = "readNBT(Lnet/minecraft/NBTTagCompound;)V", at = @At("HEAD"), require = 0)
    private void enigmatic$ensureExpandedBeforeReadNBT(net.minecraft.NBTTagCompound nbt, CallbackInfo ci) {
        if (this.stackList != null && this.stackList.length < BaublesBridge.TOTAL_BAUBLE_SLOTS) {
            this.stackList = Arrays.copyOf(this.stackList, BaublesBridge.TOTAL_BAUBLE_SLOTS);
        }
    }

    @Inject(method = "isItemValidForSlot(ILnet/minecraft/ItemStack;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void enigmatic$validateEnigmaticSlots(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        EntityPlayer ep = this.player != null ? this.player.get() : null;
        if (slot >= 12 && slot < BaublesBridge.TOTAL_BAUBLE_SLOTS) {
            cir.setReturnValue(BaublesBridge.isItemValidForEnigmaticSlot(ep, slot, stack));
            return;
        }
        // Prevent Spellstones & Scrolls from entering generic base CHARM (11) or BRACELET (4, 5) slots
        if (slot >= 0 && slot < 12 && stack != null && stack.getItem() instanceof ItemEnigmaticRelic) {
            int cat = ((ItemEnigmaticRelic) stack.getItem()).category;
            if (cat == ItemEnigmaticRelic.CAT_SPELLSTONE || cat == ItemEnigmaticRelic.CAT_SCROLL) {
                cir.setReturnValue(Boolean.FALSE);
            }
        }
    }
}
