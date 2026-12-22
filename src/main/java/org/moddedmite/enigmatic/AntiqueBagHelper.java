package org.moddedmite.enigmatic;

import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.InventoryEnderChest;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Slot;

public final class AntiqueBagHelper {
    public static final String BAG_GUI_TITLE = "§5魔法书袋";
    public static final int BAG_SIZE = 9;

    private AntiqueBagHelper() {}

    public static boolean isAllowedBook(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return false;
        int id = stack.itemID;
        return id == EnigmaticItems.theAcknowledgment.itemID
                || id == EnigmaticItems.falseJustice.itemID
                || id == EnigmaticItems.theInfinitum.itemID
                || id == EnigmaticItems.theTwist.itemID
                || id == EnigmaticItems.theBless.itemID
                || id == EnigmaticItems.sanguinaryHandbook.itemID
                || id == EnigmaticItems.hunterGuidebook.itemID
                || id == EnigmaticItems.animalGuidebook.itemID
                || id == EnigmaticItems.odeToLiving.itemID;
    }

    public static boolean isAntiqueBagChest(IInventory inv) {
        if (inv == null) return false;
        if (inv instanceof InventoryAntiqueBag) return true;
        return inv.getSizeInventory() == BAG_SIZE && BAG_GUI_TITLE.equals(inv.getCustomNameOrUnlocalized());
    }

    public static boolean bagContainsBookId(IInventory inv, int itemId, int ignoreSlot) {
        if (inv == null) return false;
        int sz = Math.min(BAG_SIZE, inv.getSizeInventory());
        for (int i = 0; i < sz; i++) {
            if (i == ignoreSlot) continue;
            ItemStack st = inv.getStackInSlot(i);
            if (st != null && st.itemID == itemId) return true;
        }
        return false;
    }

    public static boolean canInsertIntoSlot(IInventory inv, int slot, ItemStack stack) {
        if (!isAllowedBook(stack)) return false;
        return !bagContainsBookId(inv, stack.itemID, slot);
    }

    public static boolean hasActiveBagCarrier(EntityPlayer player) {
        if (player == null || EnigmaticItems.antiqueBag == null) return false;
        int bagId = EnigmaticItems.antiqueBag.itemID;
        ItemStack[] main = player.inventory.mainInventory;
        for (int i = 0; i < main.length; i++) {
            if (main[i] != null && main[i].itemID == bagId) return true;
        }
        InventoryEnderChest ec = player.getInventoryEnderChest();
        if (ec != null) {
            for (int i = 0; i < ec.getSizeInventory(); i++) {
                ItemStack st = ec.getStackInSlot(i);
                if (st != null && st.itemID == bagId) return true;
            }
        }
        return false;
    }

    public static boolean hasBookInActiveBag(EntityPlayer player, Item book) {
        if (player == null || book == null || !hasActiveBagCarrier(player)) return false;
        EnigmaticPlayerData d = EnigmaticPlayerData.get(player);
        for (int i = 0; i < d.antiqueBagBooks.length; i++) {
            ItemStack st = d.antiqueBagBooks[i];
            if (st != null && st.itemID == book.itemID) return true;
        }
        return false;
    }

    public static class SlotAntiqueBook extends Slot {
        private final int bagSlotIndex;

        public SlotAntiqueBook(IInventory inv, int index, int x, int y) {
            super(inv, index, x, y);
            this.bagSlotIndex = index;
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return canInsertIntoSlot(this.inventory, this.bagSlotIndex, stack);
        }

        @Override
        public int getSlotStackLimit() {
            return 1;
        }
    }

    public static class InventoryAntiqueBag implements IInventory {
        private final EntityPlayer owner;
        private final EnigmaticPlayerData data;

        public InventoryAntiqueBag(EntityPlayer owner) {
            this.owner = owner;
            this.data = EnigmaticPlayerData.get(owner);
        }

        @Override
        public int getSizeInventory() {
            return BAG_SIZE;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return (slot >= 0 && slot < BAG_SIZE) ? this.data.antiqueBagBooks[slot] : null;
        }

        @Override
        public ItemStack decrStackSize(int slot, int count) {
            if (slot < 0 || slot >= BAG_SIZE || this.data.antiqueBagBooks[slot] == null) return null;
            ItemStack cur = this.data.antiqueBagBooks[slot];
            if (cur.stackSize <= count) {
                this.data.antiqueBagBooks[slot] = null;
                onInventoryChanged();
                return cur;
            }
            ItemStack split = cur.splitStack(count);
            if (cur.stackSize <= 0) this.data.antiqueBagBooks[slot] = null;
            onInventoryChanged();
            return split;
        }

        @Override
        public ItemStack getStackInSlotOnClosing(int slot) {
            if (slot < 0 || slot >= BAG_SIZE) return null;
            ItemStack st = this.data.antiqueBagBooks[slot];
            this.data.antiqueBagBooks[slot] = null;
            return st;
        }

        @Override
        public void setInventorySlotContents(int slot, ItemStack stack) {
            if (slot < 0 || slot >= BAG_SIZE) return;
            if (stack != null && stack.stackSize > 1) {
                stack.stackSize = 1;
            }
            this.data.antiqueBagBooks[slot] = stack;
            onInventoryChanged();
        }

        @Override
        public String getCustomNameOrUnlocalized() {
            return BAG_GUI_TITLE;
        }

        @Override
        public boolean hasCustomName() {
            return true;
        }

        @Override
        public int getInventoryStackLimit() {
            return 1;
        }

        @Override
        public void onInventoryChanged() {
            if (this.owner != null && this.owner.worldObj != null && !this.owner.worldObj.isRemote) {
                EnigmaticNet.syncToClient(this.owner);
            }
        }

        @Override
        public boolean isUseableByPlayer(EntityPlayer player) {
            return player != null && !player.isDead;
        }

        @Override
        public void openChest() {
            if (this.owner != null && this.owner.worldObj != null && !this.owner.worldObj.isRemote) {
                this.owner.worldObj.playSoundAtEntity(this.owner, "enigmaticlegacy:learn", 0.7F, 1.15F);
            }
        }

        @Override
        public void closeChest() {
            if (this.owner != null && this.owner.worldObj != null && !this.owner.worldObj.isRemote) {
                this.owner.worldObj.playSoundAtEntity(this.owner, "enigmaticlegacy:write", 0.7F, 1.1F);
                EnigmaticNet.syncToClient(this.owner);
            }
        }

        @Override
        public boolean isItemValidForSlot(int slot, ItemStack stack) {
            return canInsertIntoSlot(this, slot, stack);
        }

        @Override
        public void destroyInventory() {
            for (int i = 0; i < BAG_SIZE; i++) {
                this.data.antiqueBagBooks[i] = null;
            }
        }
    }
}
