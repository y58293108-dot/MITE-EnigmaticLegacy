package org.moddedmite.enigmatic;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import com.inf1nlty.elytra.ItemElytra;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumRarity;
import net.minecraft.IInventory;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Slot;

import java.util.List;

public class ItemEnigmaticElytra extends ItemElytra implements IBauble {
    public final boolean isChaos;

    public ItemEnigmaticElytra(int id, String tex, boolean isChaos) {
        super(id);
        this.isChaos = isChaos;
        this.setMaxDamage(isChaos ? 2592 : 1728);
        this.setTextureName("enigmaticlegacy:" + tex);
        this.setCraftingDifficultyAsComponent(200.0F);
    }

    @Override public boolean hasQuality() { return false; }
    @Override public boolean containsMetal() { return false; }
    @Override public Material getHardestMetalMaterial() { return null; }

    @Override
    public int getMaterialProtection() {
        return this.isChaos ? 6 : 4;
    }

    @Override
    public Item getRepairItem() {
        return this.isChaos ? EnigmaticItems.evilIngot : EnigmaticItems.etheriumIngot;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.epic;
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return this.isChaos || super.hasEffect(stack);
    }

    @Override
    public BaubleType getBaubleType(ItemStack itemstack) {
        return BaubleType.BACK;
    }

    @Override
    public void onWornTick(ItemStack itemstack, EntityLivingBase player) {
    }

    @Override
    public void onEquipped(ItemStack itemstack, EntityLivingBase player) {
        if (player instanceof EntityPlayer && !player.worldObj.isRemote) {
            player.worldObj.playSoundAtEntity(player, "random.pop", 0.6F, 1.2F);
        }
    }

    @Override
    public void onUnequipped(ItemStack itemstack, EntityLivingBase player) {
    }

    @Override
    public boolean canEquip(ItemStack itemstack, EntityLivingBase player) {
        if (this.isChaos && player instanceof EntityPlayer) {
            EntityPlayer ep = (EntityPlayer) player;
            return EnigmaticPlayerData.get(ep).isWorthy(ep);
        }
        return true;
    }

    @Override
    public boolean canUnequip(ItemStack itemstack, EntityLivingBase player) {
        return true;
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlIsDown) {
        ItemStack held = player.getHeldItemStack();
        if (held == null) return false;
        if (!canEquip(held, player)) {
            if (!player.worldObj.isRemote) {
                EnigmaticNet.sendToast(player, "§5需承受七咒洗礼达 99.5%（或救赎之戒）方可驾驭混沌之傲！");
                player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:sword_hit_reject", 0.8F, 1.0F);
            }
            return false;
        }
        // Prefer equipping into Baubles BACK slot so player can keep wearing Chestplate!
        IInventory bInv = BaublesBridge.getBaublesInventory(player);
        if (bInv != null && BaublesBridge.SLOT_BACK < bInv.getSizeInventory()
                && bInv.getStackInSlot(BaublesBridge.SLOT_BACK) == null) {
            if (!player.worldObj.isRemote) {
                ItemStack copy = held.copy();
                copy.stackSize = 1;
                bInv.setInventorySlotContents(BaublesBridge.SLOT_BACK, copy);
                player.convertOneOfHeldItem(null);
            }
            return true;
        }
        return super.onItemRightClick(player, partialTick, ctrlIsDown);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean advanced, Slot slot) {
        super.addInformation(stack, player, info, advanced, slot);
        EnigmaticTooltipHelper.appendElytraTooltip(stack, player, info, advanced, this.isChaos);
    }
}
