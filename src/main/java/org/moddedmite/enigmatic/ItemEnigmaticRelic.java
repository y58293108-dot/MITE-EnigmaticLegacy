package org.moddedmite.enigmatic;

import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumRarity;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.NBTTagCompound;
import net.minecraft.Slot;
import net.minecraft.World;
import net.xiaoyu233.fml.api.item.ModItem;

import java.util.List;

public class ItemEnigmaticRelic extends ModItem {
    public static final int CAT_MATERIAL = 0;
    public static final int CAT_RING = 1;
    public static final int CAT_AMULET = 2;
    public static final int CAT_BACK = 3;
    public static final int CAT_SCROLL = 4;
    public static final int CAT_BELT = 5;
    public static final int CAT_HAND = 6;
    public static final int CAT_SPELLSTONE = 7;
    public static final int CAT_UTILITY = 8;

    public final String relicKey;
    public final int category;
    public final String descLine1;
    public final String descLine2;
    public boolean requiresCursed = false;
    public boolean requiresWorthy = false;
    public boolean glowing = false;
    public EnumRarity rarity = EnumRarity.uncommon;

    public ItemEnigmaticRelic(int id, Material mat, String tex, int category, int stackSize, String line1, String line2) {
        super(id, mat, tex);
        this.relicKey = tex;
        this.category = category;
        this.descLine1 = line1;
        this.descLine2 = line2;
        this.setMaxStackSize(stackSize);
        this.setCraftingDifficultyAsComponent(100.0F);
    }

    public ItemEnigmaticRelic(int id, String tex, int numSubtypes, int category, int stackSize, String line1, String line2) {
        super(id, tex, numSubtypes);
        this.addMaterial(Material.diamond);
        this.relicKey = tex;
        this.category = category;
        this.descLine1 = line1;
        this.descLine2 = line2;
        this.setMaxStackSize(stackSize);
        this.setCraftingDifficultyAsComponent(100.0F);
    }

    @Override public boolean containsMetal() { return false; }
    @Override public Material getHardestMetalMaterial() { return null; }

    public ItemEnigmaticRelic setCursedOnly() {
        this.requiresCursed = true;
        this.rarity = EnumRarity.rare;
        return this;
    }

    public ItemEnigmaticRelic setWorthyOnly() {
        this.requiresCursed = true;
        this.requiresWorthy = true;
        this.rarity = EnumRarity.epic;
        return this;
    }

    public ItemEnigmaticRelic setRarityLevel(EnumRarity r, boolean glow) {
        this.rarity = r;
        this.glowing = glow;
        return this;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return this.rarity;
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return this.glowing || super.hasEffect(stack);
    }

    public boolean canPlayerEquipRelic(ItemStack stack, EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) return true;
        EntityPlayer player = (EntityPlayer) entity;
        if (this.category >= CAT_RING && this.category <= CAT_SPELLSTONE) {
            // Original Enigmatic Legacy ItemBaseCurio rule: cannot equip two copies of the same curio simultaneously
            if (BaublesBridge.hasEquippedForEquipCheck(player, this)) {
                return false;
            }
            // Ring of the Seven Curses & Ring of Redemption mutual exclusion
            if ((this == EnigmaticItems.cursedRing && BaublesBridge.hasEquippedForEquipCheck(player, EnigmaticItems.blessRing))
                    || (this == EnigmaticItems.blessRing && BaublesBridge.hasEquippedForEquipCheck(player, EnigmaticItems.cursedRing))) {
                return false;
            }
            // Forger's Gem & Flawless Forger's Gem mutual exclusion
            if (this == EnigmaticItems.forgerGem || this == EnigmaticItems.forgerCrystal) {
                if (BaublesBridge.hasEquippedForEquipCheck(player, EnigmaticItems.forgerGem)
                        || BaublesBridge.hasEquippedForEquipCheck(player, EnigmaticItems.forgerCrystal)) {
                    return false;
                }
            }
        }
        if (player.capabilities.isCreativeMode) return true;
        if (this.requiresWorthy) {
            return EnigmaticPlayerData.get(player).isWorthy(player);
        }
        if (this.requiresCursed) {
            return EnigmaticCore.isCursedOrRedeemed(player);
        }
        return true;
    }

    public boolean isLockedBauble(ItemStack stack, EntityLivingBase entity) {
        if (this == EnigmaticItems.cursedRing) {
            if (entity instanceof EntityPlayer && ((EntityPlayer) entity).capabilities.isCreativeMode) {
                return false;
            }
            return true;
        }
        return false;
    }

    public boolean keepBaubleOnDeath(ItemStack stack) {
        return this == EnigmaticItems.cursedRing
                || this == EnigmaticItems.blessRing
                || this == EnigmaticItems.eldritchAmulet
                || this == EnigmaticItems.enigmaticAmulet
                || this == EnigmaticItems.ascensionAmulet
                || this == EnigmaticItems.xpScroll
                || this == EnigmaticItems.cursedXpScroll;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isHeld) {
        super.onUpdate(stack, world, entity, slot, isHeld);
        if (world.isRemote || !(entity instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) entity;
        if (this == EnigmaticItems.unwitnessedAmulet) {
            int color = Math.abs(player.getCommandSenderName() != null ? player.getCommandSenderName().hashCode() : player.entityId) % 7;
            ItemStack attuned = new ItemStack(EnigmaticItems.enigmaticAmulet, 1, color);
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("OwnerName", player.getCommandSenderName() != null ? player.getCommandSenderName() : "Player");
            attuned.setTagCompound(tag);
            player.inventory.setInventorySlotContents(slot, attuned);
            world.playSoundAtEntity(player, "enigmaticlegacy:learn", 0.8F, 1.1F);
        }
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlIsDown) {
        ItemStack stack = player.getHeldItemStack();
        if (stack == null) return false;
        if (this.category >= CAT_RING && this.category <= CAT_SPELLSTONE) {
            if ((this == EnigmaticItems.xpScroll || this == EnigmaticItems.cursedXpScroll) && player.isSneaking()) {
                if (!player.worldObj.isRemote) {
                    EnigmaticCore.cycleXpScrollMode(player, stack);
                }
                return true;
            }
            if (BaublesBridge.tryEquipFromHand(player, stack, this)) {
                return true;
            }
        }
        return EnigmaticCore.onUtilityItemRightClick(player, stack, this);
    }

    public static String categoryLabel(int cat) {
        switch (cat) {
            case CAT_RING: return "§6[饰品栏: 戒指槽]";
            case CAT_AMULET: return "§b[饰品栏: 护符槽]";
            case CAT_BACK: return "§d[饰品栏: 背饰槽]";
            case CAT_SCROLL: return "§e[饰品栏: 手镯/卷轴槽]";
            case CAT_BELT: return "§6[饰品栏: 腰带/护符槽]";
            case CAT_HAND: return "§6[饰品栏: 手部/宝珠槽]";
            case CAT_SPELLSTONE: return "§d[饰品栏: 饰物/术石槽 · 按 N 释放主动技]";
            case CAT_UTILITY: return "§a[遗物道具 · 右键使用]";
            default: return "§7[神秘遗物材料]";
        }
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean advanced, Slot slot) {
        super.addInformation(stack, player, info, advanced, slot);
        EnigmaticTooltipHelper.appendRelicTooltip(this, stack, player, info, advanced);
    }
}
