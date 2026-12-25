package org.moddedmite.enigmatic;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.Material;

public class ItemEnigmaticBauble extends ItemEnigmaticRelic implements IBauble {
    public ItemEnigmaticBauble(int id, Material mat, String tex, int category, String line1, String line2) {
        super(id, mat, tex, category, 1, line1, line2);
    }

    public ItemEnigmaticBauble(int id, String tex, int numSubtypes, int category, String line1, String line2) {
        super(id, tex, numSubtypes, category, 1, line1, line2);
    }

    @Override
    public BaubleType getBaubleType(ItemStack itemstack) {
        switch (this.category) {
            case CAT_RING: return BaubleType.RING;
            case CAT_AMULET: return BaubleType.AMULET;
            case CAT_BACK: return BaubleType.BACK;
            case CAT_SCROLL: return BaubleType.BRACELET;
            case CAT_BELT: return BaubleType.BELT;
            case CAT_HAND: return BaubleType.HAND;
            case CAT_SPELLSTONE: return BaubleType.CHARM;
            default: return BaubleType.CHARM;
        }
    }

    @Override
    public void onWornTick(ItemStack itemstack, EntityLivingBase player) {
    }

    @Override
    public void onEquipped(ItemStack itemstack, EntityLivingBase player) {
        if (player instanceof EntityPlayer && !player.worldObj.isRemote) {
            EntityPlayer ep = (EntityPlayer) player;
            BaublesBridge.onRelicEquippedFeedback(ep, this);
            EnigmaticNet.syncToClient(ep);
        }
    }

    @Override
    public void onUnequipped(ItemStack itemstack, EntityLivingBase player) {
        if (player instanceof EntityPlayer && !player.worldObj.isRemote) {
            EntityPlayer ep = (EntityPlayer) player;
            if (this == EnigmaticItems.enigmaticItem && !ep.capabilities.isCreativeMode) {
                ep.capabilities.allowFlying = false;
                ep.capabilities.isFlying = false;
                ep.sendPlayerAbilities();
            }
            EnigmaticCore.validateDynamicExtraBaubleSlots(ep);
            ep.worldObj.playSoundAtEntity(ep, "enigmaticlegacy:hhoff", 0.5F, 1.2F);
            EnigmaticNet.syncToClient(ep);
        }
    }

    @Override
    public boolean canEquip(ItemStack itemstack, EntityLivingBase player) {
        return this.canPlayerEquipRelic(itemstack, player);
    }

    @Override
    public boolean canUnequip(ItemStack itemstack, EntityLivingBase player) {
        return !this.isLockedBauble(itemstack, player);
    }

    @Override
    public boolean dropBaubleOnDeath() {
        return !this.keepBaubleOnDeath(null);
    }
}
