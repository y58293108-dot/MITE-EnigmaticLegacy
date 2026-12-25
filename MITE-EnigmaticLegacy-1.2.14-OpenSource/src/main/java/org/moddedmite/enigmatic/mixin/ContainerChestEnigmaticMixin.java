package org.moddedmite.enigmatic.mixin;

import net.minecraft.Container;
import net.minecraft.ContainerChest;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.Slot;
import org.moddedmite.enigmatic.AntiqueBagHelper;
import org.moddedmite.enigmatic.EnigmaticLootHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ContainerChest.class)
public abstract class ContainerChestEnigmaticMixin extends Container {
    @Shadow private IInventory lowerChestInventory;

    public ContainerChestEnigmaticMixin(EntityPlayer player) {
        super(player);
    }

    @Inject(method = "<init>(Lnet/minecraft/EntityPlayer;Lnet/minecraft/IInventory;)V", at = @At("RETURN"))
    @SuppressWarnings("unchecked")
    private void enigmatic$setupAntiqueBagSlots(EntityPlayer player, IInventory chestInv, CallbackInfo ci) {
        EnigmaticLootHandler.onLootChestOpened(player, this.lowerChestInventory);
        if (AntiqueBagHelper.isAntiqueBagChest(this.lowerChestInventory)) {
            int limit = Math.min(AntiqueBagHelper.BAG_SIZE, this.inventorySlots.size());
            for (int i = 0; i < limit; i++) {
                Slot old = (Slot) this.inventorySlots.get(i);
                AntiqueBagHelper.SlotAntiqueBook bookSlot =
                        new AntiqueBagHelper.SlotAntiqueBook(this.lowerChestInventory, i, old.xDisplayPosition, old.yDisplayPosition);
                bookSlot.slotNumber = old.slotNumber;
                this.inventorySlots.set(i, bookSlot);
            }
        }
    }

    @Inject(method = "transferStackInSlot(Lnet/minecraft/EntityPlayer;I)Lnet/minecraft/ItemStack;", at = @At("HEAD"), cancellable = true)
    private void enigmatic$filterAntiqueBagShiftClick(EntityPlayer player, int slotIdx, CallbackInfoReturnable<ItemStack> cir) {
        if (!AntiqueBagHelper.isAntiqueBagChest(this.lowerChestInventory)) return;
        if (slotIdx >= AntiqueBagHelper.BAG_SIZE && slotIdx < this.inventorySlots.size()) {
            Slot src = (Slot) this.inventorySlots.get(slotIdx);
            if (src == null || !src.getHasStack()) {
                cir.setReturnValue(null);
                return;
            }
            ItemStack st = src.getStack();
            if (!AntiqueBagHelper.isAllowedBook(st) || AntiqueBagHelper.bagContainsBookId(this.lowerChestInventory, st.itemID, -1)) {
                cir.setReturnValue(null);
                return;
            }
            for (int i = 0; i < AntiqueBagHelper.BAG_SIZE; i++) {
                Slot dst = (Slot) this.inventorySlots.get(i);
                if (dst != null && !dst.getHasStack()) {
                    ItemStack one = st.copy();
                    one.stackSize = 1;
                    dst.putStack(one);
                    dst.onSlotChanged();
                    st.stackSize--;
                    if (st.stackSize <= 0) src.putStack(null);
                    else src.onSlotChanged();
                    cir.setReturnValue(one.copy());
                    return;
                }
            }
            cir.setReturnValue(null);
        }
    }
}
