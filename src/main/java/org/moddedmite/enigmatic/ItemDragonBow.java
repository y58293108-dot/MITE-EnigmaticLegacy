package org.moddedmite.enigmatic;

import net.minecraft.EntityArrow;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumRarity;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.ItemBow;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Slot;
import net.minecraft.World;

import java.util.List;

public class ItemDragonBow extends ItemBow {
    private Icon standIcon;
    private Icon[] pullIcons;

    public ItemDragonBow(int id, Material mat) {
        super(id, mat);
        this.setMaxStackSize(1);
        this.setMaxDamage(1536);
        this.setTextureName("enigmaticlegacy:dragon_bow");
    }

    @Override
    public void registerIcons(IconRegister reg) {
        this.standIcon = reg.registerIcon("enigmaticlegacy:dragon_bow");
        this.itemIcon = this.standIcon;
        this.pullIcons = new Icon[]{
                reg.registerIcon("enigmaticlegacy:dragon_bow_pulling_0"),
                reg.registerIcon("enigmaticlegacy:dragon_bow_pulling_1"),
                reg.registerIcon("enigmaticlegacy:dragon_bow_pulling_2"),
                reg.registerIcon("enigmaticlegacy:dragon_bow_pulled")
        };
    }

    @Override
    public Icon getIconFromSubtype(int sub) {
        return this.standIcon != null ? this.standIcon : super.getIconFromSubtype(sub);
    }

    @Override
    public Icon getItemIconForUseDuration(int ticksInUse, EntityPlayer player) {
        if (this.pullIcons == null) return this.standIcon;
        if (ticksInUse >= 18) return this.pullIcons[3];
        if (ticksInUse >= 12) return this.pullIcons[2];
        if (ticksInUse >= 6) return this.pullIcons[1];
        return this.pullIcons[0];
    }

    @Override public boolean hasQuality() { return false; }
    @Override public boolean containsMetal() { return false; }
    @Override public Material getHardestMetalMaterial() { return null; }

    @Override
    public Item getRepairItem() {
        return EnigmaticItems.etheriumNugget;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.epic;
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlIsDown) {
        player.setHeldItemInUse();
        return true;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int itemInUseCount) {
        int charge = this.getMaxItemUseDuration(stack) - itemInUseCount;
        float f = (float) charge / 16.0F;
        f = (f * f + f * 2.0F) / 3.0F;
        if (f < 0.2F) return;
        if (f > 1.0F) f = 1.0F;

        world.playSoundAtEntity(player, "random.bow", 1.0F, 0.8F + f * 0.4F);
        stack.tryDamageItem(world, 1, false);
        if (!world.isRemote) {
            EntityArrow arrow = new EntityArrow(world, player, f * 3.2F, Item.arrowMithril, false);
            arrow.setDamage(arrow.getDamage() + 6.0D + f * 6.0D);
            if (f >= 0.9F) {
                arrow.setIsCritical(true);
                arrow.setFire(8);
            }
            arrow.canBePickedUp = 0;
            world.spawnEntityInWorld(arrow);
            if (f >= 0.95F) {
                EnigmaticCore.fireDragonBreathVolley(player);
            }
        }
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean advanced, Slot slot) {
        super.addInformation(stack, player, info, advanced, slot);
        EnigmaticTooltipHelper.appendDragonBowTooltip(stack, player, info, advanced);
    }
}
