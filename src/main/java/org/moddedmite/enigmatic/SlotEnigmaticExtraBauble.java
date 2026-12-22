package org.moddedmite.enigmatic;

import baubles.api.BaubleType;
import baubles.common.container.SlotBauble;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;

public class SlotEnigmaticExtraBauble extends SlotBauble {
    public final EntityPlayer owner;
    public final int baubleSlot;

    private static BaubleType mapType(int slot) {
        switch (slot) {
            case BaublesBridge.SLOT_EXTRA_RING: return BaubleType.RING;
            case BaublesBridge.SLOT_EXTRA_AMULET: return BaubleType.AMULET;
            case BaublesBridge.SLOT_SPELLSTONE: return BaubleType.CHARM;
            default: return BaubleType.BRACELET;
        }
    }

    public SlotEnigmaticExtraBauble(EntityPlayer owner, IInventory baublesInv, int slotIndex, int x, int y) {
        super(baublesInv, mapType(slotIndex), slotIndex, x, y);
        this.owner = owner;
        this.baubleSlot = slotIndex;
    }

    public boolean isUnlocked() {
        return BaublesBridge.isEnigmaticSlotUnlocked(this.owner, this.baubleSlot);
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return BaublesBridge.isItemValidForEnigmaticSlot(this.owner, this.baubleSlot, stack);
    }
}
