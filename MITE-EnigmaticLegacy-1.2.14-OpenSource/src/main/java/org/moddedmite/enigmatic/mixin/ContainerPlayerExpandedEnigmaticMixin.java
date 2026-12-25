package org.moddedmite.enigmatic.mixin;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.common.container.ContainerPlayerExpanded;
import baubles.common.container.InventoryBaubles;
import net.minecraft.ContainerPlayer;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.Slot;
import org.moddedmite.enigmatic.BaublesBridge;
import org.moddedmite.enigmatic.ItemEnigmaticRelic;
import org.moddedmite.enigmatic.SlotEnigmaticExtraBauble;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ContainerPlayerExpanded.class, remap = false)
public abstract class ContainerPlayerExpandedEnigmaticMixin extends ContainerPlayer {
    @Shadow public InventoryBaubles baubles;

    public ContainerPlayerExpandedEnigmaticMixin(EntityPlayer player) {
        super(player);
    }

    @Inject(method = "createSlots()V", at = @At("TAIL"), require = 0)
    private void enigmatic$appendDedicatedAndExtraBaubleSlots(CallbackInfo ci) {
        if (this.baubles != null && this.baubles.getSizeInventory() >= BaublesBridge.TOTAL_BAUBLE_SLOTS) {
            // Container 57 -> Bauble 12: Extra Ring (221, 104)
            this.addSlotToContainer(new SlotEnigmaticExtraBauble(this.player, this.baubles, BaublesBridge.SLOT_EXTRA_RING, 221, 104));
            // Container 58 -> Bauble 13: Extra Amulet (185, 104)
            this.addSlotToContainer(new SlotEnigmaticExtraBauble(this.player, this.baubles, BaublesBridge.SLOT_EXTRA_AMULET, 185, 104));
            // Container 59 -> Bauble 14: Dedicated Spellstone (185, 86) - default 1
            this.addSlotToContainer(new SlotEnigmaticExtraBauble(this.player, this.baubles, BaublesBridge.SLOT_SPELLSTONE, 185, 86));
            // Container 60 -> Bauble 15: Dedicated Scroll #1 (203, 86) - default 1
            this.addSlotToContainer(new SlotEnigmaticExtraBauble(this.player, this.baubles, BaublesBridge.SLOT_SCROLL_1, 203, 86));
            // Container 61 -> Bauble 16: Dedicated Scroll #2 (221, 86) - Void Tome or Cosmic Scroll
            this.addSlotToContainer(new SlotEnigmaticExtraBauble(this.player, this.baubles, BaublesBridge.SLOT_SCROLL_2, 221, 86));
            // Container 62 -> Bauble 17: Dedicated Scroll #3 - Void Tome + Cosmic Scroll (max 3!)
            this.addSlotToContainer(new SlotEnigmaticExtraBauble(this.player, this.baubles, BaublesBridge.SLOT_SCROLL_3, 203, 98));
            BaublesBridge.refreshDynamicSlotLayout(this.inventorySlots, this.player);
        }
    }

    @Inject(method = "transferStackInSlot(Lnet/minecraft/EntityPlayer;I)Lnet/minecraft/ItemStack;", at = @At("HEAD"), cancellable = true, require = 0)
    private void enigmatic$transferDedicatedAndExtraSlots(EntityPlayer p, int slotIdx, CallbackInfoReturnable<ItemStack> cir) {
        if (this.inventorySlots.size() <= 57) return;
        // 1. Shift-clicking OUT OF any Enigmatic slot (57..62) back into player inventory (21..57)
        if (slotIdx >= 57 && slotIdx < this.inventorySlots.size()) {
            Slot sl = (Slot) this.inventorySlots.get(slotIdx);
            if (sl != null && sl.getHasStack() && sl.canTakeStack(p)) {
                ItemStack st = sl.getStack();
                ItemStack copy = st.copy();
                if (!this.mergeItemStack(st, 21, 57, false)) {
                    cir.setReturnValue(null);
                    return;
                }
                if (st.stackSize == 0) sl.putStack(null);
                else sl.onSlotChanged();
                cir.setReturnValue(copy);
                return;
            }
            cir.setReturnValue(null);
            return;
        }

        // 2. Shift-clicking FROM player inventory (21..57) -> route Spellstones, Scrolls, and overflow Rings/Amulets
        if (slotIdx >= 21 && slotIdx < 57) {
            Slot srcSlot = (Slot) this.inventorySlots.get(slotIdx);
            if (srcSlot == null || !srcSlot.getHasStack()) return;
            ItemStack st = srcSlot.getStack();

            if (st.getItem() instanceof ItemEnigmaticRelic) {
                ItemEnigmaticRelic rel = (ItemEnigmaticRelic) st.getItem();
                if (rel.category == ItemEnigmaticRelic.CAT_SPELLSTONE && this.inventorySlots.size() > 59) {
                    if (BaublesBridge.isItemValidForEnigmaticSlot(p, BaublesBridge.SLOT_SPELLSTONE, st)
                            && this.baubles.getStackInSlot(BaublesBridge.SLOT_SPELLSTONE) == null) {
                        ItemStack copy = st.copy();
                        if (this.mergeItemStack(st, 59, 60, false)) {
                            if (st.stackSize == 0) srcSlot.putStack(null);
                            else srcSlot.onSlotChanged();
                            cir.setReturnValue(copy);
                            return;
                        }
                    }
                    cir.setReturnValue(null); // Never fall through into generic CHARM slot 11!
                    return;
                }
                if (rel.category == ItemEnigmaticRelic.CAT_SCROLL && this.inventorySlots.size() > 62) {
                    int activeSc = BaublesBridge.getActiveScrollSlotCount(p);
                    for (int idx = 0; idx < activeSc; idx++) {
                        int bSlot = BaublesBridge.SLOT_SCROLL_1 + idx;
                        int cSlot = 60 + idx;
                        if (this.baubles.getStackInSlot(bSlot) == null
                                && BaublesBridge.isItemValidForEnigmaticSlot(p, bSlot, st)) {
                            ItemStack copy = st.copy();
                            if (this.mergeItemStack(st, cSlot, cSlot + 1, false)) {
                                if (st.stackSize == 0) srcSlot.putStack(null);
                                else srcSlot.onSlotChanged();
                                cir.setReturnValue(copy);
                                return;
                            }
                        }
                    }
                    cir.setReturnValue(null); // Never fall through into generic BRACELET slots 4/5!
                    return;
                }
            }

            if (st.getItem() instanceof IBauble) {
                IBauble b = (IBauble) st.getItem();
                BaubleType bt = b.getBaubleType(st);
                if (bt == BaubleType.RING && BaublesBridge.hasExtraRingSlot(p)
                        && this.baubles.getStackInSlot(8) != null
                        && this.baubles.getStackInSlot(9) != null
                        && this.baubles.getStackInSlot(12) == null
                        && b.canEquip(st, p)) {
                    ItemStack copy = st.copy();
                    if (this.mergeItemStack(st, 57, 58, false)) {
                        if (st.stackSize == 0) srcSlot.putStack(null);
                        else srcSlot.onSlotChanged();
                        cir.setReturnValue(copy);
                    }
                } else if (bt == BaubleType.AMULET && BaublesBridge.hasExtraAmuletSlot(p)
                        && this.baubles.getStackInSlot(1) != null
                        && this.baubles.getStackInSlot(13) == null
                        && this.inventorySlots.size() > 58
                        && b.canEquip(st, p)) {
                    ItemStack copy = st.copy();
                    if (this.mergeItemStack(st, 58, 59, false)) {
                        if (st.stackSize == 0) srcSlot.putStack(null);
                        else srcSlot.onSlotChanged();
                        cir.setReturnValue(copy);
                    }
                }
            }
        }
    }
}
