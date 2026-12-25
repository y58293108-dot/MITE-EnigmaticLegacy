package org.moddedmite.enigmatic;

import com.inf1nlty.elytra.ElytraPhysics;
import com.inf1nlty.elytra.ItemElytra;
import net.minecraft.AxisAlignedBB;
import net.minecraft.Damage;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EntityTameable;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.Vec3;

import java.util.List;

public final class EnigmaticElytraBridge {
    private EnigmaticElytraBridge() {}

    public static boolean isStackUsableElytra(EntityPlayer player, ItemStack stack, boolean requireUnbroken) {
        if (stack == null || !(stack.getItem() instanceof ItemElytra)) return false;
        if (requireUnbroken && ItemElytra.isBroken(stack)) return false;
        if (stack.getItem() instanceof ItemEnigmaticElytra) {
            ItemEnigmaticElytra ee = (ItemEnigmaticElytra) stack.getItem();
            if (ee.isChaos && player != null && !EnigmaticPlayerData.get(player).isWorthy(player)) {
                return false;
            }
        }
        return true;
    }

    /** Finds active unbroken Elytra in Chestplate slot (armor 2) OR Baubles BACK slot (baubles 2). */
    public static ItemStack findActiveElytra(EntityPlayer player) {
        return findElytraInternal(player, true);
    }

    /** Finds equipped Elytra for back rendering (even if low durability). */
    public static ItemStack findRenderElytra(EntityPlayer player) {
        return findElytraInternal(player, false);
    }

    private static ItemStack findElytraInternal(EntityPlayer player, boolean requireUnbroken) {
        if (player == null) return null;
        ItemStack chest = player.inventory != null ? player.inventory.armorItemInSlot(2) : null;
        if (isStackUsableElytra(player, chest, requireUnbroken)) {
            return chest;
        }
        IInventory bInv = BaublesBridge.getBaublesInventory(player);
        if (bInv != null) {
            int sz = bInv.getSizeInventory();
            // Check BACK slot (2) first, then any slot in case freeSlotting=true in Baubles 1.1.4!
            if (BaublesBridge.SLOT_BACK < sz) {
                ItemStack back = bInv.getStackInSlot(BaublesBridge.SLOT_BACK);
                if (isStackUsableElytra(player, back, requireUnbroken)) return back;
            }
            for (int i = 0; i < sz; i++) {
                ItemStack st = bInv.getStackInSlot(i);
                if (isStackUsableElytra(player, st, requireUnbroken)) return st;
            }
        }
        return null;
    }

    public static boolean isUsingBaubleSlotElytra(EntityPlayer player) {
        if (player == null) return false;
        ItemStack chest = player.inventory != null ? player.inventory.armorItemInSlot(2) : null;
        if (chest != null && chest.getItem() instanceof ItemElytra && !ItemElytra.isBroken(chest)) {
            return false; // Handled directly by Elytra mod's chest check
        }
        return findActiveElytra(player) != null;
    }

    /** Applies Enigmatic/Chaos Elytra aerodynamic propulsion while actively gliding via ElytraPhysics. */
    @SuppressWarnings("unchecked")
    public static void applyGlidePropulsion(EntityPlayer player, ItemStack elytraStack, boolean jumpHeld) {
        if (player == null || elytraStack == null || !(elytraStack.getItem() instanceof ItemEnigmaticElytra)) return;
        if (!ElytraPhysics.getElytraFlying(player)) return;
        ItemEnigmaticElytra ee = (ItemEnigmaticElytra) elytraStack.getItem();

        // Chaos Elytra continuously propels during glide; Majestic Elytra propels while holding Jump during glide
        if (ee.isChaos || jumpHeld) {
            Vec3 look = player.getLookVec();
            if (look != null) {
                double accel = ee.isChaos ? 0.055D : 0.042D;
                double maxSpd = ee.isChaos ? 1.55D : 1.28D;
                double nx = player.motionX + look.xCoord * accel;
                double ny = player.motionY + look.yCoord * accel;
                double nz = player.motionZ + look.zCoord * accel;
                double spd = Math.sqrt(nx * nx + ny * ny + nz * nz);
                if (spd > maxSpd && spd > 0.001D) {
                    double scale = maxSpd / spd;
                    nx *= scale;
                    ny *= scale;
                    nz *= scale;
                }
                player.motionX = nx;
                player.motionY = ny;
                player.motionZ = nz;
            }
        }

        // Chaos Elytra dive impact shockwave when touching ground from fast glide
        if (!player.worldObj.isRemote && ee.isChaos && player.onGround) {
            double hSpd = Math.sqrt(player.motionX * player.motionX + player.motionZ * player.motionZ);
            if (hSpd > 0.45D) {
                AxisAlignedBB box = player.boundingBox.expand(4.5D, 2.5D, 4.5D);
                List<EntityLivingBase> foes = player.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, box);
                for (EntityLivingBase f : foes) {
                    if (f != player && !(f instanceof EntityTameable && ((EntityTameable) f).isTamed())) {
                        f.attackEntityFrom(new Damage(EnigmaticDamageSource.spellArcane(player), 12.0F));
                    }
                }
            }
        }
    }
}
