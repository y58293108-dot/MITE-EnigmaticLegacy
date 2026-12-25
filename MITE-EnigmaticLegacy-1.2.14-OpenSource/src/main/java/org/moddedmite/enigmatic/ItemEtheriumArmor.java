package org.moddedmite.enigmatic;

import net.minecraft.EntityPlayer;
import net.minecraft.EnumRarity;
import net.minecraft.Item;
import net.minecraft.ItemBoots;
import net.minecraft.ItemCuirass;
import net.minecraft.ItemHelmet;
import net.minecraft.ItemLeggings;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Slot;

import java.util.List;

public final class ItemEtheriumArmor {
    private ItemEtheriumArmor() {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void appendTooltip(ItemStack stack, EntityPlayer player, List info, boolean advanced) {
        EnigmaticTooltipHelper.appendEtheriumArmorTooltip(stack, player, info, advanced);
    }

    public static boolean toggleVisibilityOnSneakRightClick(EntityPlayer player) {
        if (player != null && player.isSneaking()) {
            if (!player.worldObj.isRemote) {
                EnigmaticPlayerData d = EnigmaticPlayerData.get(player);
                d.armorVisible = !d.armorVisible;
                EnigmaticNet.syncToClient(player);
                EnigmaticNet.sendToast(player, d.armorVisible ? "§b以太战甲已切换为：显形形态" : "§7以太战甲已切换为：幻隐形态");
                player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:shield_trigger", 0.7F, 1.3F);
            }
            return true;
        }
        return false;
    }

    public static class Helmet extends ItemHelmet implements IEtheriumArmor {
        public Helmet(int id, Material mat) {
            super(id, mat, false);
            this.setMaxStackSize(1);
            this.setTextureName("enigmaticlegacy:etherium_helmet");
        }
        @Override public boolean hasQuality() { return false; }
        @Override public boolean containsMetal() { return false; }
        @Override public Material getHardestMetalMaterial() { return null; }
        @Override public int getEtheriumSlot() { return 0; }
        @Override public Item getRepairItem() { return EnigmaticItems.etheriumNugget; }
        @Override public int getMaterialProtection() { return 11; }
        @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.epic; }
        @Override public boolean onItemRightClick(EntityPlayer p, float f, boolean c) {
            if (toggleVisibilityOnSneakRightClick(p)) return true;
            return super.onItemRightClick(p, f, c);
        }
        @Override @SuppressWarnings("rawtypes")
        public void addInformation(ItemStack s, EntityPlayer p, List l, boolean a, Slot sl) {
            super.addInformation(s, p, l, a, sl);
            appendTooltip(s, p, l, a);
        }
    }

    public static class Chestplate extends ItemCuirass implements IEtheriumArmor {
        public Chestplate(int id, Material mat) {
            super(id, mat, false);
            this.setMaxStackSize(1);
            this.setTextureName("enigmaticlegacy:etherium_chestplate");
        }
        @Override public boolean hasQuality() { return false; }
        @Override public boolean containsMetal() { return false; }
        @Override public Material getHardestMetalMaterial() { return null; }
        @Override public int getEtheriumSlot() { return 1; }
        @Override public Item getRepairItem() { return EnigmaticItems.etheriumNugget; }
        @Override public int getMaterialProtection() { return 11; }
        @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.epic; }
        @Override public boolean onItemRightClick(EntityPlayer p, float f, boolean c) {
            if (toggleVisibilityOnSneakRightClick(p)) return true;
            return super.onItemRightClick(p, f, c);
        }
        @Override @SuppressWarnings("rawtypes")
        public void addInformation(ItemStack s, EntityPlayer p, List l, boolean a, Slot sl) {
            super.addInformation(s, p, l, a, sl);
            appendTooltip(s, p, l, a);
        }
    }

    public static class Leggings extends ItemLeggings implements IEtheriumArmor {
        public Leggings(int id, Material mat) {
            super(id, mat, false);
            this.setMaxStackSize(1);
            this.setTextureName("enigmaticlegacy:etherium_leggings");
        }
        @Override public boolean hasQuality() { return false; }
        @Override public boolean containsMetal() { return false; }
        @Override public Material getHardestMetalMaterial() { return null; }
        @Override public int getEtheriumSlot() { return 2; }
        @Override public Item getRepairItem() { return EnigmaticItems.etheriumNugget; }
        @Override public int getMaterialProtection() { return 11; }
        @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.epic; }
        @Override public boolean onItemRightClick(EntityPlayer p, float f, boolean c) {
            if (toggleVisibilityOnSneakRightClick(p)) return true;
            return super.onItemRightClick(p, f, c);
        }
        @Override @SuppressWarnings("rawtypes")
        public void addInformation(ItemStack s, EntityPlayer p, List l, boolean a, Slot sl) {
            super.addInformation(s, p, l, a, sl);
            appendTooltip(s, p, l, a);
        }
    }

    public static class Boots extends ItemBoots implements IEtheriumArmor {
        public Boots(int id, Material mat) {
            super(id, mat, false);
            this.setMaxStackSize(1);
            this.setTextureName("enigmaticlegacy:etherium_boots");
        }
        @Override public boolean hasQuality() { return false; }
        @Override public boolean containsMetal() { return false; }
        @Override public Material getHardestMetalMaterial() { return null; }
        @Override public int getEtheriumSlot() { return 3; }
        @Override public Item getRepairItem() { return EnigmaticItems.etheriumNugget; }
        @Override public int getMaterialProtection() { return 11; }
        @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.epic; }
        @Override public boolean onItemRightClick(EntityPlayer p, float f, boolean c) {
            if (toggleVisibilityOnSneakRightClick(p)) return true;
            return super.onItemRightClick(p, f, c);
        }
        @Override @SuppressWarnings("rawtypes")
        public void addInformation(ItemStack s, EntityPlayer p, List l, boolean a, Slot sl) {
            super.addInformation(s, p, l, a, sl);
            appendTooltip(s, p, l, a);
        }
    }
}
