package org.moddedmite.enigmatic;

import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumRarity;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.NBTTagCompound;
import net.minecraft.Slot;
import net.xiaoyu233.fml.api.item.SwordItem;

import java.util.List;

public class ItemEnigmaticWeapon extends SwordItem {
    public final String weaponKey;
    public final float bonusDamage;
    public final String desc1;
    public final String desc2;
    public final boolean cursedOnly;
    public final boolean worthyOnly;
    public final EnumRarity rarity;

    public ItemEnigmaticWeapon(int id, Material mat, String tex, float bonusDmg,
                               boolean cursedOnly, boolean worthyOnly, EnumRarity rarity,
                               String desc1, String desc2) {
        super(id, mat);
        this.setTextureName("enigmaticlegacy:" + tex);
        this.weaponKey = tex;
        this.bonusDamage = bonusDmg;
        this.cursedOnly = cursedOnly;
        this.worthyOnly = worthyOnly;
        this.rarity = rarity;
        this.desc1 = desc1;
        this.desc2 = desc2;
    }

    @Override public boolean containsMetal() { return false; }
    @Override public Material getHardestMetalMaterial() { return null; }
    @Override public int getMaterialHarvestLevel() { return 5; }

    @Override
    public float getBaseDamageVsEntity() {
        return super.getBaseDamageVsEntity() + this.bonusDamage;
    }

    @Override
    public Item getRepairItem() {
        return this.getMaterialForDurability() == EnigmaticItems.ETHERIUM
                ? EnigmaticItems.etheriumNugget
                : EnigmaticItems.evilEssence;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return this.rarity;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        EnigmaticCore.onEnigmaticWeaponHit(stack, target, attacker, this);
        return super.hitEntity(stack, target, attacker);
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlIsDown) {
        if (EnigmaticCore.onEnigmaticWeaponRightClick(player, player.getHeldItemStack(), this)) {
            return true;
        }
        // Tomes without active skills should not trigger sword block animation
        if ("the_twist".equals(this.weaponKey) || "the_infinitum".equals(this.weaponKey) || "the_bless".equals(this.weaponKey)) {
            return false;
        }
        return super.onItemRightClick(player, partialTick, ctrlIsDown);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean advanced, Slot slot) {
        super.addInformation(stack, player, info, advanced, slot);
        EnigmaticTooltipHelper.appendWeaponTooltip(this, stack, player, info, advanced);
    }
}
