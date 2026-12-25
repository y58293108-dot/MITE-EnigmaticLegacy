package org.moddedmite.enigmatic;

import net.minecraft.EntityPlayer;
import net.minecraft.EnumItemInUseAction;
import net.minecraft.EnumRarity;
import net.minecraft.Item;
import net.minecraft.ItemFood;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Slot;
import net.minecraft.World;

import java.util.List;

public class ItemEnigmaticFood extends ItemFood {
    public final String foodKey;
    public final EnumRarity rarity;
    public final boolean glowing;
    public final String desc1;
    public final String desc2;

    public ItemEnigmaticFood(int id, Material mat, int satiation, int nutrition, String tex,
                             EnumRarity rarity, boolean glowing, String desc1, String desc2) {
        super(id, mat, satiation, nutrition, false, false, false, "enigmaticlegacy:" + tex);
        this.setTextureName("enigmaticlegacy:" + tex);
        this.foodKey = tex;
        this.rarity = rarity;
        this.glowing = glowing;
        this.desc1 = desc1;
        this.desc2 = desc2;
        this.setAlwaysEdible();
        this.setCraftingDifficultyAsComponent(100.0F);
        this.setMaxStackSize(resolveMiteFoodStackSize(tex));
    }

    private static int resolveMiteFoodStackSize(String tex) {
        if ("unholy_grail".equals(tex) || "redemption_potion".equals(tex)) {
            return 1;
        }
        if ("ichoroot".equals(tex) || "astral_potato".equals(tex)) {
            return 8;
        }
        return 4;
    }

    @Override
    public boolean containsMetal() {
        return false;
    }

    @Override
    public Material getHardestMetalMaterial() {
        return null;
    }

    public boolean isDrinkItem() {
        return this.foodKey.contains("potion") || this.foodKey.contains("bottle") || "unholy_grail".equals(this.foodKey);
    }

    @Override
    public EnumItemInUseAction getItemInUseAction(ItemStack stack, EntityPlayer player) {
        return isDrinkItem() ? EnumItemInUseAction.DRINK : EnumItemInUseAction.EAT;
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlIsDown) {
        return player.setHeldItemInUse();
    }

    @Override
    public Item getItemProducedOnItemUseFinish() {
        if ((this.foodKey.contains("potion") || this.foodKey.contains("bottle")) && !"unholy_grail".equals(this.foodKey)) {
            return Item.glassBottle;
        }
        return null;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return this.rarity;
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return this.glowing || super.hasEffect(stack);
    }

    @Override
    protected void onEaten(ItemStack stack, World world, EntityPlayer player) {
        super.onEaten(stack, world, player);
        if (!world.isRemote) {
            EnigmaticCore.onEnigmaticFoodEaten(stack, world, player, this.foodKey);
        }
    }

    @Override
    public void onItemUseFinish(ItemStack stack, World world, EntityPlayer player) {
        if ("unholy_grail".equals(this.foodKey)) {
            if (!world.isRemote) {
                EnigmaticCore.onEnigmaticFoodEaten(stack, world, player, this.foodKey);
            }
            return;
        }
        super.onItemUseFinish(stack, world, player);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean advanced, Slot slot) {
        super.addInformation(stack, player, info, advanced, slot);
        EnigmaticTooltipHelper.appendFoodTooltip(this, stack, player, info, advanced);
    }
}
