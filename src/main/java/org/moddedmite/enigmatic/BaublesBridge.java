package org.moddedmite.enigmatic;

import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.Item;
import net.minecraft.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class BaublesBridge {
    public static final boolean HAS_BAUBLES;

    static {
        boolean found = false;
        try {
            Class.forName("baubles.api.IBauble");
            Class.forName("baubles.api.BaublesApi");
            found = true;
        } catch (Throwable ignored) {
        }
        HAS_BAUBLES = found;
    }

    private BaublesBridge() {}

    // Base 12 Baubles slots (0..11)
    public static final int SLOT_HEAD = 0;
    public static final int SLOT_AMULET = 1;
    public static final int SLOT_BACK = 2;
    public static final int SLOT_FEET = 3;
    public static final int SLOT_BRACELET_1 = 4;
    public static final int SLOT_BRACELET_2 = 5;
    public static final int SLOT_HAND_1 = 6;
    public static final int SLOT_HAND_2 = 7;
    public static final int SLOT_RING_1 = 8;
    public static final int SLOT_RING_2 = 9;
    public static final int SLOT_BELT = 10;
    public static final int SLOT_CHARM = 11;

    // Expanded Enigmatic slots (12..17 -> total 18 slots!)
    public static final int SLOT_EXTRA_RING = 12;   // Container 57, (221, 104), unlocked by Astral Fruit
    public static final int SLOT_EXTRA_AMULET = 13; // Container 58, (185, 104), unlocked by Forger Gem/Crystal
    public static final int SLOT_SPELLSTONE = 14;   // Container 59, (185,  86), ALWAYS unlocked dedicated Spellstone slot
    public static final int SLOT_SCROLL_1 = 15;     // Container 60, (203,  86), ALWAYS unlocked default Scroll slot #1
    public static final int SLOT_SCROLL_2 = 16;     // Container 61, (221,  86), unlocked when activeScrollSlots >= 2
    public static final int SLOT_SCROLL_3 = 17;     // Container 62, (203, 104), unlocked when activeScrollSlots >= 3
    public static final int TOTAL_BAUBLE_SLOTS = 18;

    private static final class BaublesDirectAccess {
        static IInventory fetch(EntityPlayer player) {
            return baubles.api.BaublesApi.getBaubles(player);
        }
    }

    public static IInventory getBaublesInventory(EntityPlayer player) {
        if (!HAS_BAUBLES || player == null) return null;
        try {
            return BaublesDirectAccess.fetch(player);
        } catch (Throwable t) {
            return null;
        }
    }

    public static boolean hasExtraRingSlot(EntityPlayer player) {
        return player != null && EnigmaticPlayerData.get(player).unlockedExtraRingSlot;
    }

    /** Checks base slots 0..11 to prevent circular dependency when checking Extra Amulet slot 13. */
    public static boolean hasForgerEquippedBase(EntityPlayer player) {
        if (player == null) return false;
        IInventory inv = getBaublesInventory(player);
        if (inv != null) {
            int max = Math.min(12, inv.getSizeInventory());
            for (int i = 0; i < max; i++) {
                ItemStack st = inv.getStackInSlot(i);
                if (st != null && (st.itemID == EnigmaticItems.forgerGem.itemID
                                   || st.itemID == EnigmaticItems.forgerCrystal.itemID
                                   || (EnigmaticItems.enigmaticEyeActive != null && st.itemID == EnigmaticItems.enigmaticEyeActive.itemID))) {
                    return true;
                }
            }
        }
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        for (int i = 0; i < 12; i++) {
            ItemStack st = data.fallbackBaubles[i];
            if (st != null && (st.itemID == EnigmaticItems.forgerGem.itemID
                               || st.itemID == EnigmaticItems.forgerCrystal.itemID
                               || (EnigmaticItems.enigmaticEyeActive != null && st.itemID == EnigmaticItems.enigmaticEyeActive.itemID))) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasExtraAmuletSlot(EntityPlayer player) {
        return hasForgerEquippedBase(player);
    }

    /** Checks whether Cosmic Scroll (建筑师的青睐) is currently worn in any Scroll slot (15..17). */
    public static boolean hasCosmicScrollEquipped(EntityPlayer player) {
        if (player == null || EnigmaticItems.cosmicScroll == null) return false;
        IInventory inv = getBaublesInventory(player);
        if (inv != null) {
            int sz = inv.getSizeInventory();
            for (int i = SLOT_SCROLL_1; i <= SLOT_SCROLL_3 && i < sz; i++) {
                ItemStack st = inv.getStackInSlot(i);
                if (st != null && st.itemID == EnigmaticItems.cosmicScroll.itemID) return true;
            }
        }
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        for (int i = SLOT_SCROLL_1; i <= SLOT_SCROLL_3 && i < data.fallbackBaubles.length; i++) {
            ItemStack st = data.fallbackBaubles[i];
            if (st != null && st.itemID == EnigmaticItems.cosmicScroll.itemID) return true;
        }
        return false;
    }

    /** Default 1 Scroll slot + 1 from Void Tome (虚无之书) + 1 while wearing Cosmic Scroll (建筑师的青睐) = max 3! */
    public static int getActiveScrollSlotCount(EntityPlayer player) {
        if (player == null) return 1;
        int count = 1;
        if (EnigmaticPlayerData.get(player).unlockedVoidTomeScrollSlot) count++;
        if (hasCosmicScrollEquipped(player)) count++;
        return Math.min(3, count);
    }

    public static final int[] ENIGMATIC_DISPLAY_ORDER = {
            SLOT_SPELLSTONE,
            SLOT_SCROLL_1,
            SLOT_SCROLL_2,
            SLOT_SCROLL_3,
            SLOT_EXTRA_RING,
            SLOT_EXTRA_AMULET
    };

    @SuppressWarnings("rawtypes")
    public static int refreshDynamicSlotLayout(List containerSlots, EntityPlayer player) {
        if (containerSlots == null) return 2;
        int visIdx = 0;
        for (int targetSlot : ENIGMATIC_DISPLAY_ORDER) {
            for (Object obj : containerSlots) {
                if (obj instanceof SlotEnigmaticExtraBauble) {
                    SlotEnigmaticExtraBauble seb = (SlotEnigmaticExtraBauble) obj;
                    if (seb.baubleSlot == targetSlot) {
                        if (isEnigmaticSlotUnlocked(player, targetSlot)) {
                            int col = visIdx % 3;
                            int row = visIdx / 3;
                            seb.xDisplayPosition = 185 + col * 18;
                            seb.yDisplayPosition = 80 + row * 18;
                            visIdx++;
                        } else {
                            seb.xDisplayPosition = -2000;
                            seb.yDisplayPosition = -2000;
                        }
                        break;
                    }
                }
            }
        }
        return visIdx;
    }

    public static boolean isEnigmaticSlotUnlocked(EntityPlayer player, int baubleSlot) {
        switch (baubleSlot) {
            case SLOT_EXTRA_RING: return hasExtraRingSlot(player);
            case SLOT_EXTRA_AMULET: return hasExtraAmuletSlot(player);
            case SLOT_SPELLSTONE: return true;
            case SLOT_SCROLL_1: return true;
            case SLOT_SCROLL_2: return getActiveScrollSlotCount(player) >= 2;
            case SLOT_SCROLL_3: return getActiveScrollSlotCount(player) >= 3;
            default: return true;
        }
    }

    public static boolean isItemValidForEnigmaticSlot(EntityPlayer player, int baubleSlot, ItemStack stack) {
        if (stack == null || stack.getItem() == null) return false;
        if (!isEnigmaticSlotUnlocked(player, baubleSlot)) return false;
        if (!(stack.getItem() instanceof baubles.api.IBauble)) return false;
        baubles.api.IBauble b = (baubles.api.IBauble) stack.getItem();
        if (!b.canEquip(stack, player)) return false;

        if (baubleSlot == SLOT_SPELLSTONE) {
            return (stack.getItem() instanceof ItemEnigmaticRelic)
                    && ((ItemEnigmaticRelic) stack.getItem()).category == ItemEnigmaticRelic.CAT_SPELLSTONE;
        }
        if (baubleSlot == SLOT_SCROLL_1 || baubleSlot == SLOT_SCROLL_2 || baubleSlot == SLOT_SCROLL_3) {
            return (stack.getItem() instanceof ItemEnigmaticRelic)
                    && ((ItemEnigmaticRelic) stack.getItem()).category == ItemEnigmaticRelic.CAT_SCROLL;
        }
        if (baubleSlot == SLOT_EXTRA_RING) {
            return b.getBaubleType(stack) == baubles.api.BaubleType.RING;
        }
        if (baubleSlot == SLOT_EXTRA_AMULET) {
            return b.getBaubleType(stack) == baubles.api.BaubleType.AMULET;
        }
        return false;
    }

    public static int[] slotsForCategory(EntityPlayer player, int cat) {
        switch (cat) {
            case ItemEnigmaticRelic.CAT_RING:
                return hasExtraRingSlot(player)
                        ? new int[]{SLOT_RING_1, SLOT_RING_2, SLOT_EXTRA_RING}
                        : new int[]{SLOT_RING_1, SLOT_RING_2};
            case ItemEnigmaticRelic.CAT_AMULET:
                return hasExtraAmuletSlot(player)
                        ? new int[]{SLOT_AMULET, SLOT_EXTRA_AMULET}
                        : new int[]{SLOT_AMULET};
            case ItemEnigmaticRelic.CAT_BACK: return new int[]{SLOT_BACK};
            case ItemEnigmaticRelic.CAT_SCROLL: {
                int n = getActiveScrollSlotCount(player);
                if (n >= 3) return new int[]{SLOT_SCROLL_1, SLOT_SCROLL_2, SLOT_SCROLL_3};
                if (n == 2) return new int[]{SLOT_SCROLL_1, SLOT_SCROLL_2};
                return new int[]{SLOT_SCROLL_1};
            }
            case ItemEnigmaticRelic.CAT_BELT: return new int[]{SLOT_BELT, SLOT_HAND_1, SLOT_HAND_2};
            case ItemEnigmaticRelic.CAT_HAND: return new int[]{SLOT_HAND_1, SLOT_HAND_2, SLOT_BELT};
            case ItemEnigmaticRelic.CAT_SPELLSTONE: return new int[]{SLOT_SPELLSTONE};
            default: return new int[0];
        }
    }

    public static List<ItemStack> getAllEquippedRelics(EntityPlayer player) {
        List<ItemStack> list = new ArrayList<ItemStack>(TOTAL_BAUBLE_SLOTS);
        if (player == null) return list;
        IInventory inv = getBaublesInventory(player);
        if (inv != null) {
            int sz = inv.getSizeInventory();
            for (int i = 0; i < sz; i++) {
                ItemStack st = inv.getStackInSlot(i);
                if (st != null) list.add(st);
            }
        }
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        for (int i = 0; i < data.fallbackBaubles.length; i++) {
            ItemStack st = data.fallbackBaubles[i];
            if (st != null) list.add(st);
        }
        return list;
    }

    public static boolean hasEquipped(EntityPlayer player, Item item) {
        return getEquipped(player, item) != null;
    }

    public static int countEquipped(EntityPlayer player, Item item) {
        if (player == null || item == null) return 0;
        int count = 0;
        IInventory inv = getBaublesInventory(player);
        if (inv != null) {
            int sz = inv.getSizeInventory();
            for (int i = 0; i < sz; i++) {
                ItemStack st = inv.getStackInSlot(i);
                if (st != null && st.itemID == item.itemID) count++;
            }
        }
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        for (ItemStack st : data.fallbackBaubles) {
            if (st != null && st.itemID == item.itemID) count++;
        }
        return count;
    }

    public static ItemStack getEquipped(EntityPlayer player, Item item) {
        if (player == null || item == null) return null;
        IInventory inv = getBaublesInventory(player);
        if (inv != null) {
            int sz = inv.getSizeInventory();
            for (int i = 0; i < sz; i++) {
                ItemStack st = inv.getStackInSlot(i);
                if (st != null && st.itemID == item.itemID) return st;
            }
        }
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        for (ItemStack st : data.fallbackBaubles) {
            if (st != null && st.itemID == item.itemID) return st;
        }
        return null;
    }

    public static ItemStack getEquippedSpellstone(EntityPlayer player) {
        if (player == null) return null;
        IInventory inv = getBaublesInventory(player);
        if (inv != null) {
            if (SLOT_SPELLSTONE < inv.getSizeInventory()) {
                ItemStack st = inv.getStackInSlot(SLOT_SPELLSTONE);
                if (st != null && st.getItem() instanceof ItemEnigmaticRelic
                        && ((ItemEnigmaticRelic) st.getItem()).category == ItemEnigmaticRelic.CAT_SPELLSTONE) {
                    return st;
                }
            }
            int sz = inv.getSizeInventory();
            for (int i = 0; i < sz; i++) {
                ItemStack st = inv.getStackInSlot(i);
                if (st != null && st.getItem() instanceof ItemEnigmaticRelic) {
                    ItemEnigmaticRelic rel = (ItemEnigmaticRelic) st.getItem();
                    if (rel.category == ItemEnigmaticRelic.CAT_SPELLSTONE) return st;
                }
            }
        }
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        for (ItemStack st : data.fallbackBaubles) {
            if (st != null && st.getItem() instanceof ItemEnigmaticRelic) {
                ItemEnigmaticRelic rel = (ItemEnigmaticRelic) st.getItem();
                if (rel.category == ItemEnigmaticRelic.CAT_SPELLSTONE) return st;
            }
        }
        return null;
    }

    public static boolean replaceEquippedItem(EntityPlayer player, Item oldItem, ItemStack newStack) {
        if (player == null || oldItem == null) return false;
        IInventory inv = getBaublesInventory(player);
        if (inv != null) {
            int sz = inv.getSizeInventory();
            for (int i = 0; i < sz; i++) {
                ItemStack st = inv.getStackInSlot(i);
                if (st != null && st.itemID == oldItem.itemID) {
                    inv.setInventorySlotContents(i, newStack != null ? newStack.copy() : null);
                    return true;
                }
            }
        }
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        for (int i = 0; i < data.fallbackBaubles.length; i++) {
            ItemStack st = data.fallbackBaubles[i];
            if (st != null && st.itemID == oldItem.itemID) {
                data.fallbackBaubles[i] = newStack != null ? newStack.copy() : null;
                return true;
            }
        }
        return false;
    }

    /** Checks live open ContainerPlayerExpanded on client GUI if open, otherwise PlayerHandler Baubles inventory. */
    public static boolean hasEquippedForEquipCheck(EntityPlayer player, Item item) {
        if (player == null || item == null) return false;
        if (HAS_BAUBLES && player.worldObj != null && player.worldObj.isRemote
                && player.openContainer instanceof baubles.common.container.ContainerPlayerExpanded) {
            IInventory guiInv = ((baubles.common.container.ContainerPlayerExpanded) player.openContainer).baubles;
            if (guiInv != null) {
                int sz = guiInv.getSizeInventory();
                for (int i = 0; i < sz; i++) {
                    ItemStack st = guiInv.getStackInSlot(i);
                    if (st != null && st.itemID == item.itemID) return true;
                }
                return false;
            }
        }
        return hasEquipped(player, item);
    }

    public static boolean tryEquipFromHand(EntityPlayer player, ItemStack handStack, ItemEnigmaticRelic relic) {
        if (player == null || handStack == null || relic == null) return false;
        if (!relic.canPlayerEquipRelic(handStack, player)) {
            if (player.worldObj != null && !player.worldObj.isRemote) {
                if (hasEquippedForEquipCheck(player, relic)) {
                    EnigmaticNet.sendToast(player, "§e你已佩戴了【" + handStack.getDisplayName() + "】，同种遗物饰品不可重复佩戴！");
                } else if ((relic == EnigmaticItems.cursedRing && hasEquippedForEquipCheck(player, EnigmaticItems.blessRing))
                        || (relic == EnigmaticItems.blessRing && hasEquippedForEquipCheck(player, EnigmaticItems.cursedRing))) {
                    EnigmaticNet.sendToast(player, "§c七咒之戒与救赎之戒无法同时佩戴！");
                } else if (relic == EnigmaticItems.forgerGem || relic == EnigmaticItems.forgerCrystal) {
                    EnigmaticNet.sendToast(player, "§e锻造者的宝石与无暇锻造之石只能同时佩戴其中一个！");
                } else {
                    EnigmaticNet.sendToast(player, relic.requiresWorthy
                            ? "§5需承受七咒洗礼达 99.5% 方可驾驭此圣遗物！"
                            : "§c唯有佩戴七咒之戒或救赎之戒者方可共鸣！");
                }
                player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:sword_hit_reject", 0.8F, 1.0F);
            }
            return false;
        }
        int[] slots = slotsForCategory(player, relic.category);
        if (slots.length == 0) return false;

        IInventory inv = getBaublesInventory(player);
        if (inv != null) {
            for (int slot : slots) {
                if (slot < inv.getSizeInventory() && inv.getStackInSlot(slot) == null && inv.isItemValidForSlot(slot, handStack)) {
                    // CRITICAL: In Singleplayer, Client and IntegratedServer share Baubles' static PlayerHandler.playerBaubles map!
                    // Only mutate InventoryBaubles and held item on the Server thread so one right-click NEVER equips twice!
                    if (player.worldObj != null && !player.worldObj.isRemote) {
                        ItemStack toPut = handStack.copy();
                        toPut.stackSize = 1;
                        inv.setInventorySlotContents(slot, toPut);
                        player.convertOneOfHeldItem(null);
                    }
                    return true;
                }
            }
            return false;
        } else {
            EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
            for (int slot : slots) {
                if (slot < data.fallbackBaubles.length && data.fallbackBaubles[slot] == null) {
                    if (player.worldObj != null && !player.worldObj.isRemote) {
                        ItemStack toPut = handStack.copy();
                        toPut.stackSize = 1;
                        data.fallbackBaubles[slot] = toPut;
                        player.convertOneOfHeldItem(null);
                        onRelicEquippedFeedback(player, relic);
                        EnigmaticNet.syncToClient(player);
                    }
                    return true;
                }
            }
            return false;
        }
    }

    public static void onRelicEquippedFeedback(EntityPlayer player, ItemEnigmaticRelic relic) {
        if (relic == EnigmaticItems.cursedRing) {
            player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:hhon", 1.0F, 1.0F);
            EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
            data.everEquippedCursedRing = true;
            EnigmaticNet.sendToast(player, "§5七重诅咒已铭刻于灵魂之中……");
        } else if (relic == EnigmaticItems.blessRing) {
            player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:shield_trigger", 0.9F, 1.2F);
            EnigmaticNet.sendToast(player, "§e救赎圣光庇佑着你的旅途！");
        } else {
            player.worldObj.playSoundAtEntity(player, "random.pop", 0.6F, 1.2F);
        }
    }
}
