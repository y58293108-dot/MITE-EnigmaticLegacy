package org.moddedmite.enigmatic;

import net.minecraft.Block;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumRarity;
import net.minecraft.Item;
import net.minecraft.ItemScythe;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.NBTTagCompound;
import net.minecraft.Slot;
import net.xiaoyu233.fml.api.item.AxeItem;
import net.xiaoyu233.fml.api.item.PickaxeItem;
import net.xiaoyu233.fml.api.item.ShovelItem;
import net.xiaoyu233.fml.api.item.SwordItem;

import java.util.List;

public final class ItemEtheriumTools {
    private ItemEtheriumTools() {}

    public static boolean isAoeEnabled(ItemStack stack) {
        if (stack == null) return false;
        NBTTagCompound tag = stack.getTagCompound();
        return tag == null || !tag.hasKey("AOEOff") || !tag.getBoolean("AOEOff");
    }

    public static boolean toggleAoe(EntityPlayer player, ItemStack stack) {
        if (player == null || stack == null || !player.isSneaking()) return false;
        if (!player.worldObj.isRemote) {
            NBTTagCompound tag = stack.getTagCompound();
            if (tag == null) {
                tag = new NBTTagCompound();
                stack.setTagCompound(tag);
            }
            boolean off = !tag.getBoolean("AOEOff");
            tag.setBoolean("AOEOff", off);
            player.worldObj.playSoundAtEntity(player, off ? "enigmaticlegacy:hhoff" : "enigmaticlegacy:hhon", 0.7F, 1.3F);
            EnigmaticNet.sendToast(player, off ? "§7范围挖掘已关闭 (1×1)" : "§b范围挖掘已开启 (3×3)");
        }
        return true;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void addAoeInfo(String toolKey, ItemStack stack, EntityPlayer player, List info, boolean advanced) {
        EnigmaticTooltipHelper.appendEtheriumToolTooltip(toolKey, stack, player, info, advanced);
    }

    public static class EtheriumPickaxe extends PickaxeItem {
        public EtheriumPickaxe(int id, Material mat) {
            super(id, mat);
            this.setMaxStackSize(1);
            this.setTextureName("enigmaticlegacy:etherium_pickaxe");
        }
        @Override public boolean hasQuality() { return false; }
        @Override public boolean containsMetal() { return false; }
        @Override public Material getHardestMetalMaterial() { return null; }
        @Override public int getMaterialHarvestLevel() { return 5; }
        @Override public Item getRepairItem() { return EnigmaticItems.etheriumNugget; }
        @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.epic; }
        @Override public boolean onItemRightClick(EntityPlayer p, float f, boolean c) {
            if (toggleAoe(p, p.getHeldItemStack())) return true;
            return super.onItemRightClick(p, f, c);
        }
        @Override @SuppressWarnings("rawtypes")
        public void addInformation(ItemStack s, EntityPlayer p, List l, boolean a, Slot sl) {
            super.addInformation(s, p, l, a, sl);
            addAoeInfo("etherium_pickaxe", s, p, l, a);
        }
    }

    public static class EtheriumAxe extends AxeItem {
        public EtheriumAxe(int id, Material mat) {
            super(id, mat);
            this.setMaxStackSize(1);
            this.setTextureName("enigmaticlegacy:etherium_axe");
        }
        @Override public boolean hasQuality() { return false; }
        @Override public boolean containsMetal() { return false; }
        @Override public Material getHardestMetalMaterial() { return null; }
        @Override public int getMaterialHarvestLevel() { return 5; }
        @Override public Item getRepairItem() { return EnigmaticItems.etheriumNugget; }
        @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.epic; }
        @Override public boolean onItemRightClick(EntityPlayer p, float f, boolean c) {
            if (toggleAoe(p, p.getHeldItemStack())) return true;
            return super.onItemRightClick(p, f, c);
        }
        @Override @SuppressWarnings("rawtypes")
        public void addInformation(ItemStack s, EntityPlayer p, List l, boolean a, Slot sl) {
            super.addInformation(s, p, l, a, sl);
            addAoeInfo("etherium_axe", s, p, l, a);
        }
    }

    public static class EtheriumShovel extends ShovelItem {
        public EtheriumShovel(int id, Material mat) {
            super(id, mat);
            this.setMaxStackSize(1);
            this.setTextureName("enigmaticlegacy:etherium_shovel");
        }
        @Override public boolean hasQuality() { return false; }
        @Override public boolean containsMetal() { return false; }
        @Override public Material getHardestMetalMaterial() { return null; }
        @Override public int getMaterialHarvestLevel() { return 5; }
        @Override public Item getRepairItem() { return EnigmaticItems.etheriumNugget; }
        @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.epic; }
        @Override public boolean onItemRightClick(EntityPlayer p, float f, boolean c) {
            if (toggleAoe(p, p.getHeldItemStack())) return true;
            return super.onItemRightClick(p, f, c);
        }
        @Override @SuppressWarnings("rawtypes")
        public void addInformation(ItemStack s, EntityPlayer p, List l, boolean a, Slot sl) {
            super.addInformation(s, p, l, a, sl);
            addAoeInfo("etherium_shovel", s, p, l, a);
        }
    }

    public static class EtheriumScythe extends ItemScythe {
        public EtheriumScythe(int id, Material mat) {
            super(id, mat);
            this.setMaxStackSize(1);
            this.setTextureName("enigmaticlegacy:etherium_scythe");
        }
        @Override public boolean hasQuality() { return false; }
        @Override public boolean containsMetal() { return false; }
        @Override public Material getHardestMetalMaterial() { return null; }
        @Override public int getMaterialHarvestLevel() { return 5; }
        @Override public Item getRepairItem() { return EnigmaticItems.etheriumNugget; }
        @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.epic; }
        @Override public boolean onItemRightClick(EntityPlayer p, float f, boolean c) {
            if (toggleAoe(p, p.getHeldItemStack())) return true;
            return super.onItemRightClick(p, f, c);
        }
        @Override @SuppressWarnings("rawtypes")
        public void addInformation(ItemStack s, EntityPlayer p, List l, boolean a, Slot sl) {
            super.addInformation(s, p, l, a, sl);
            addAoeInfo("etherium_scythe", s, p, l, a);
        }
    }

    public static class EtheriumSword extends SwordItem {
        public EtheriumSword(int id, Material mat) {
            super(id, mat);
            this.setMaxStackSize(1);
            this.setTextureName("enigmaticlegacy:etherium_sword");
        }
        @Override public boolean hasQuality() { return false; }
        @Override public boolean containsMetal() { return false; }
        @Override public Material getHardestMetalMaterial() { return null; }
        @Override public int getMaterialHarvestLevel() { return 5; }
        @Override public Item getRepairItem() { return EnigmaticItems.etheriumNugget; }
        @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.epic; }
        @Override public boolean onItemRightClick(EntityPlayer p, float f, boolean c) {
            if (EnigmaticCore.performEtheriumBackstepSlash(p)) return true;
            return super.onItemRightClick(p, f, c);
        }
        @Override @SuppressWarnings({"unchecked", "rawtypes"})
        public void addInformation(ItemStack s, EntityPlayer p, List l, boolean a, Slot sl) {
            super.addInformation(s, p, l, a, sl);
            EnigmaticTooltipHelper.appendEtheriumToolTooltip("etherium_sword", s, p, l, a);
        }
    }

    public static class AstralBreaker extends PickaxeItem {
        public AstralBreaker(int id, Material mat) {
            super(id, mat);
            this.setMaxStackSize(1);
            this.setTextureName("enigmaticlegacy:astral_breaker");
            this.addMaterialsEffectiveAgainst(new Material[]{
                    Material.wood, Material.grass, Material.dirt, Material.sand,
                    Material.clay, Material.hardened_clay, Material.snow, Material.craftedSnow,
                    Material.ice, Material.tree_leaves, Material.plants, Material.pumpkin
            });
        }
        @Override public boolean hasQuality() { return false; }
        @Override public boolean containsMetal() { return false; }
        @Override public Material getHardestMetalMaterial() { return null; }
        @Override public int getMaterialHarvestLevel() { return 5; }
        @Override public Item getRepairItem() { return EnigmaticItems.etheriumNugget; }
        @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.epic; }
        @Override public boolean hasEffect(ItemStack s) { return true; }
        @Override public boolean isEffectiveAgainstBlock(Block block, int meta) {
            return block != null && block != Block.bedrock;
        }
        @Override public float getBaseHarvestEfficiency(Block block) {
            return 24.0F;
        }
        @Override public boolean onItemRightClick(EntityPlayer p, float f, boolean c) {
            if (toggleAoe(p, p.getHeldItemStack())) return true;
            return super.onItemRightClick(p, f, c);
        }
        @Override @SuppressWarnings("rawtypes")
        public void addInformation(ItemStack s, EntityPlayer p, List l, boolean a, Slot sl) {
            super.addInformation(s, p, l, a, sl);
            addAoeInfo("astral_breaker", s, p, l, a);
        }
    }
}
