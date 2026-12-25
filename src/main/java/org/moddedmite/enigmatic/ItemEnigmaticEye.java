package org.moddedmite.enigmatic;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumRarity;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Slot;
import net.minecraft.World;

import java.util.List;

public class ItemEnigmaticEye extends Item implements IBauble {
    public final boolean active;

    public ItemEnigmaticEye(int id, String key, boolean active) {
        super(id, Material.ender_pearl, "enigmaticlegacy:" + key);
        this.active = active;
        this.setUnlocalizedName("enigmaticlegacy." + key);
        this.setTextureName("enigmaticlegacy:" + key);
        this.setMaxStackSize(1);
    }

    @Override public boolean containsMetal() { return false; }
    @Override public Material getHardestMetalMaterial() { return null; }

    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        return this.active ? BaubleType.AMULET : null;
    }

    @Override
    public boolean canEquip(ItemStack stack, EntityLivingBase entity) {
        if (!this.active) return false;
        if (entity instanceof EntityPlayer) {
            EntityPlayer p = (EntityPlayer) entity;
            return !BaublesBridge.hasEquipped(p, this);
        }
        return true;
    }

    @Override
    public boolean canUnequip(ItemStack stack, EntityLivingBase entity) {
        return true;
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase entity) {
    }

    @Override
    public void onEquipped(ItemStack stack, EntityLivingBase entity) {
        if (this.active && entity instanceof EntityPlayer) {
            EntityPlayer p = (EntityPlayer) entity;
            EnigmaticPlayerData data = EnigmaticPlayerData.get(p);
            data.eyeAwakened = true;
            if (!p.worldObj.isRemote && data.eyeQuoteCooldown <= 0) {
                data.eyeQuoteCooldown = 200;
                EnigmaticEyeHelper.playQuote(p, "perhaps_you");
            }
        }
    }

    @Override
    public void onUnequipped(ItemStack stack, EntityLivingBase entity) {
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlHeld) {
        ItemStack stack = player.getHeldItemStack();
        if (stack == null) return false;
        if (!this.active) {
            if (!player.worldObj.isRemote) {
                ItemStack awakened = EnigmaticEyeHelper.awaken(stack, player.worldObj, player);
                player.inventory.setInventorySlotContents(player.inventory.currentItem, awakened);
            }
            return true;
        }
        if (player.isSneaking()) {
            if (!player.worldObj.isRemote) {
                EnigmaticEyeHelper.playRandomQuote(player);
            }
            return true;
        }
        if (BaublesBridge.hasEquipped(player, this)) return false;
        if (!player.worldObj.isRemote) {
            net.minecraft.IInventory bInv = BaublesBridge.getBaublesInventory(player);
            if (bInv != null) {
                int[] cand = {BaublesBridge.SLOT_AMULET, BaublesBridge.SLOT_EXTRA_AMULET};
                for (int sl : cand) {
                    if (sl < bInv.getSizeInventory() && BaublesBridge.isEnigmaticSlotUnlocked(player, sl) && bInv.getStackInSlot(sl) == null) {
                        ItemStack one = stack.copy();
                        one.stackSize = 1;
                        bInv.setInventorySlotContents(sl, one);
                        player.convertOneOfHeldItem(null);
                        onEquipped(one, player);
                        player.worldObj.playSoundAtEntity(player, "random.pop", 0.6F, 1.2F);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return this.active;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return this.active ? EnumRarity.epic : EnumRarity.rare;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext, Slot slot) {
        if (!this.active) {
            list.add("§5沉睡着未知存在的神秘眼眸");
            list.add("§e右键唤醒为 §d莫测之眼 §e并聆听低语");
            list.add("§7获取方式：打开首个战利品箱获得");
        } else {
            list.add("§5来自未知维度的注视者");
            list.add("§d饰品栏位：护符");
            list.add("§a佩戴效果：额外 +1 护符栏位（自身占 1 个护符栏位）");
            list.add("§a佩戴效果：触及距离 +0.25 格");
            list.add("§e潜行+右键：循环播放原版神秘语音（共 28 句）");
            list.add("§7会在苏醒、重生、跨维度与挑战 Boss 时自动发声");
        }
    }
}
