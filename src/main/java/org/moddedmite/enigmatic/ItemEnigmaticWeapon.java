package org.moddedmite.enigmatic;

import net.minecraft.Block;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumRarity;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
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
    public final boolean starterGuide;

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
        this.starterGuide = "the_acknowledgment".equals(tex);
        if (this.starterGuide) {
            // Balanced MITE early-game tome: +4 damage (between Flint +2 and Rusted Iron/Copper +6/+7),
            // 1600 durability (25 decay/hit = ~64 hits, non-shattering at <=25 remaining), +0.25 light reach.
            this.damageVsEntity = 4.0F;
            this.setMaxDamage(1600);
            this.setReachBonus(0.25F);
            if (this.materials_effective_against != null) {
                this.materials_effective_against.clear();
            }
            if (this.blocks_effective_against != null) {
                this.blocks_effective_against.clear();
            }
        }
    }

    public static boolean isStarterGuideWornOut(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemEnigmaticWeapon)) {
            return false;
        }
        ItemEnigmaticWeapon wp = (ItemEnigmaticWeapon) stack.getItem();
        if (!wp.starterGuide) {
            return false;
        }
        return stack.getItemDamage() >= stack.getMaxDamage() - 25;
    }

    @Override public boolean hasQuality() { return false; }
    @Override public boolean containsMetal() { return false; }
    @Override public Material getHardestMetalMaterial() { return null; }
    @Override public int getMaterialHarvestLevel() { return this.starterGuide ? 0 : 5; }
    @Override public int getBurnTime(ItemStack stack) { return 0; }

    @Override
    public float getBaseDecayRateForAttackingEntity(ItemStack stack) {
        return this.starterGuide ? 0.25F : super.getBaseDecayRateForAttackingEntity(stack);
    }

    @Override
    public float getBaseDamageVsEntity() {
        if (this.starterGuide) {
            return 4.0F;
        }
        return super.getBaseDamageVsEntity() + this.bonusDamage;
    }

    @Override
    public float getCombinedDamageVsEntity() {
        if (this.starterGuide) {
            return 4.0F;
        }
        return super.getCombinedDamageVsEntity();
    }

    @Override
    public boolean canBlock() {
        if (this.starterGuide || "the_twist".equals(this.weaponKey)
                || "the_infinitum".equals(this.weaponKey) || "the_bless".equals(this.weaponKey)) {
            return false;
        }
        return super.canBlock();
    }

    @Override
    public boolean isEffectiveAgainstBlock(Block block, int metadata) {
        if (this.starterGuide) {
            return false;
        }
        return super.isEffectiveAgainstBlock(block, metadata);
    }

    @Override
    public int getItemEnchantability() {
        return this.starterGuide ? 0 : super.getItemEnchantability();
    }

    @Override
    public Item getRepairItem() {
        if (this.starterGuide) {
            return Item.leather;
        }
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
        if (this.starterGuide && isStarterGuideWornOut(stack)) {
            // Preserve the last sliver of durability so the guidebook never shatters and disappears
            return false;
        }
        EnigmaticCore.onEnigmaticWeaponHit(stack, target, attacker, this);
        return super.hitEntity(stack, target, attacker);
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlIsDown) {
        if (EnigmaticCore.onEnigmaticWeaponRightClick(player, player.getHeldItemStack(), this)) {
            return true;
        }
        if (!this.canBlock()) {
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
