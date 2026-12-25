package org.moddedmite.enigmatic;

import net.minecraft.AnimalChest;
import net.minecraft.EntityMinecartChest;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.InventoryEnderChest;
import net.minecraft.InventoryLargeChest;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.TileEntityChest;

import java.util.Random;

public final class EnigmaticLootHandler {
    private static final ThreadLocal<String> LOOT_SOURCE = new ThreadLocal<String>();

    private EnigmaticLootHandler() {}

    public static void pushSource(String source) {
        LOOT_SOURCE.set(source);
    }

    public static void clearSource() {
        LOOT_SOURCE.remove();
    }

    public static void onChestGenerated(Random rand, IInventory inv) {
        if (inv == null || rand == null) return;
        if (inv instanceof ILootChestTag) {
            ((ILootChestTag) inv).enigmatic$setLootChest(true);
        }
        String src = LOOT_SOURCE.get();
        if (src == null) return;

        Item drop = null;
        float chance = 0.0F;
        if ("dungeon".equals(src)) {
            drop = EnigmaticItems.golemHeart;
            chance = 0.05F;
        } else if ("nether_fortress".equals(src)) {
            drop = EnigmaticItems.blazingCore;
            chance = 0.15F;
        } else if ("mineshaft".equals(src)) {
            drop = EnigmaticItems.lostEngine;
            chance = 0.10F;
        } else if ("jungle_temple".equals(src)) {
            drop = EnigmaticItems.revivalLeaf;
            chance = 0.20F;
        } else if ("stronghold".equals(src)) {
            drop = EnigmaticItems.forgottenIce;
            chance = 0.15F;
        } else if ("desert_pyramid".equals(src)) {
            drop = EnigmaticItems.oceanStone;
            chance = 0.15F;
        } else if ("swamp_hut".equals(src)) {
            drop = EnigmaticItems.oceanStone;
            chance = 0.25F;
        }

        if (drop != null && rand.nextFloat() < chance) {
            putInRandomSlot(rand, inv, new ItemStack(drop, 1));
        }

        // Survival loot routes for structure relics
        if ("dungeon".equals(src) || "mineshaft".equals(src) || "stronghold".equals(src)) {
            if (EnigmaticItems.earthHeartFragment != null && rand.nextFloat() < 0.25F) {
                putInRandomSlot(rand, inv, new ItemStack(EnigmaticItems.earthHeartFragment, 1 + rand.nextInt(2)));
            }
        }
        if ("dungeon".equals(src) && EnigmaticItems.tatteredTome != null && rand.nextFloat() < 0.20F) {
            putInRandomSlot(rand, inv, new ItemStack(EnigmaticItems.tatteredTome, 1));
        } else if ("mineshaft".equals(src) && EnigmaticItems.tatteredTome != null && rand.nextFloat() < 0.15F) {
            putInRandomSlot(rand, inv, new ItemStack(EnigmaticItems.tatteredTome, 1));
        } else if ("stronghold".equals(src)) {
            if (EnigmaticItems.tatteredTome != null && rand.nextFloat() < 0.25F) {
                putInRandomSlot(rand, inv, new ItemStack(EnigmaticItems.tatteredTome, 1));
            }
            if (EnigmaticItems.corruptedTome != null && rand.nextFloat() < 0.12F) {
                putInRandomSlot(rand, inv, new ItemStack(EnigmaticItems.corruptedTome, 1));
            }
        } else if ("nether_fortress".equals(src) && EnigmaticItems.corruptedTome != null && rand.nextFloat() < 0.18F) {
            putInRandomSlot(rand, inv, new ItemStack(EnigmaticItems.corruptedTome, 1));
        }
    }

    private static void putInRandomSlot(Random rand, IInventory inv, ItemStack stack) {
        int size = inv.getSizeInventory();
        if (size <= 0) return;
        for (int tries = 0; tries < 8; tries++) {
            int idx = rand.nextInt(size);
            if (inv.getStackInSlot(idx) == null) {
                inv.setInventorySlotContents(idx, stack);
                return;
            }
        }
        inv.setInventorySlotContents(rand.nextInt(size), stack);
    }

    public static boolean isEligibleChestInventory(IInventory inv) {
        if (inv == null) return false;
        if (AntiqueBagHelper.isAntiqueBagChest(inv)) return false;
        if (inv instanceof InventoryEnderChest || inv instanceof AnimalChest) return false;
        return (inv instanceof TileEntityChest)
                || (inv instanceof InventoryLargeChest)
                || (inv instanceof EntityMinecartChest)
                || (inv instanceof ILootChestTag && ((ILootChestTag) inv).enigmatic$isLootChest());
    }

    /**
     * Authentic Enigmatic Legacy first-chest Dormant Eye mechanic:
     * The very first chest opened by a player (single chest, double chest, strongbox, bonus chest,
     * structure loot chest, or mineshaft chestcart) spawns 1x Dormant Eye directly inside the chest
     * (preferring the center slot, falling back to player inventory if every slot in the chest is full).
     */
    public static void onLootChestOpened(EntityPlayer player, IInventory inv) {
        if (player == null || inv == null || player.worldObj == null || player.worldObj.isRemote) return;
        if (!isEligibleChestInventory(inv)) return;

        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        if (data.dormantEyeObtained || data.eyeAwakened) return;
        if (EnigmaticItems.enigmaticEyeDormant == null) return;

        data.dormantEyeObtained = true;
        ItemStack eye = new ItemStack(EnigmaticItems.enigmaticEyeDormant, 1);

        boolean placedInChest = false;
        int size = inv.getSizeInventory();
        if (size > 0) {
            int center = size / 2;
            if (center >= 0 && center < size && inv.getStackInSlot(center) == null) {
                inv.setInventorySlotContents(center, eye);
                inv.onInventoryChanged();
                placedInChest = true;
            } else {
                for (int i = 0; i < size; i++) {
                    if (inv.getStackInSlot(i) == null) {
                        inv.setInventorySlotContents(i, eye);
                        inv.onInventoryChanged();
                        placedInChest = true;
                        break;
                    }
                }
            }
        }

        if (!placedInChest) {
            player.inventory.addItemStackToInventoryOrDropIt(eye);
        }

        player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:learn", 0.9F, 0.9F);
        if (placedInChest) {
            EnigmaticNet.sendToast(player, "§5【神秘遗物】§d箱中浮现出了一枚 §e休眠之眼§d！取出后手持右键即可将其唤醒为【莫测之眼】。");
        } else {
            EnigmaticNet.sendToast(player, "§5【神秘遗物】§d你在箱中发现了一枚 §e休眠之眼§d（已放入背包）！手持右键即可将其唤醒。");
        }
        EnigmaticNet.syncToClient(player);
    }
}
