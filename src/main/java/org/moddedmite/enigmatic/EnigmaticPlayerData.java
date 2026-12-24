package org.moddedmite.enigmatic;

import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

public class EnigmaticPlayerData {
    private static final Map<EntityPlayer, EnigmaticPlayerData> MAP =
            Collections.synchronizedMap(new WeakHashMap<EntityPlayer, EnigmaticPlayerData>());

    public boolean receivedStarterKit = false;
    public boolean everEquippedCursedRing = false;
    public long totalPlayTicks = 0L;
    public long cursedPlayTicks = 0L;
    public boolean forbiddenFruitEaten = false;
    public boolean unlockedExtraRingSlot = false; // Unlocked permanently by eating 天体果实 (astral_fruit)
    public boolean unlockedVoidTomeScrollSlot = false; // Unlocked permanently by using 虚无之书 (void_tome)
    public boolean dormantEyeObtained = false;
    public boolean eyeAwakened = false;
    public boolean eyeQuoteNether = false;
    public boolean eyeQuoteEnd = false;
    public boolean eyeQuoteUnderworld = false;
    public boolean eyeQuoteEndDoorstep = false;
    public transient int pendingDeathQuoteTicks = 0;
    public transient boolean rollbackChecked = false;
    public transient int pendingRollbackQuoteTicks = 0;
    public transient int lastDeathHandledTick = -999;
    public transient boolean eyeHasLastPos = false;
    public transient double eyeLastX = 0.0D, eyeLastY = 0.0D, eyeLastZ = 0.0D;
    public transient int eyeLastTickDim = 0;
    public transient int pendingTeleportQuoteTicks = 0;
    public transient int teleportTauntCooldown = 0;
    public boolean eyeQuoteDragonSeen = false;
    public boolean eyeQuoteWitherSeen = false;
    public boolean eyeQuoteWitherKilled = false;
    public boolean eyeQuoteRedeemed = false;
    public int eyeQuoteIndex = 0;
    public int eyeQuoteCooldown = 0;
    public int lostSoulCrystals = 0;
    public int lastDeathX = 0;
    public int lastDeathY = -1;
    public int lastDeathZ = 0;
    public int lastDeathDim = 0;

    public int spellstoneCooldown = 0;
    public int spellstoneMaxCooldown = 100;
    public int earthPromiseCooldown = 0;
    public int activeShieldTicks = 0;
    public int overdriveTicks = 0;
    public int nebulaAmbushTicks = 0;
    public boolean armorVisible = false;
    public boolean jumpKeyHeldServer = false;

    // Transient state for Baubles BACK-slot Elytra flight across Elytra mod's onUpdate Mixin
    public transient boolean savedBackElytraFlying = false;
    public transient int savedBackElytraTicks = 0;

    public ItemStack[] savedMainInv = null;
    public ItemStack[] savedArmorInv = null;
    public ItemStack[] savedBaublesInv = null;
    public final ItemStack[] fallbackBaubles = new ItemStack[18];
    public final ItemStack[] antiqueBagBooks = new ItemStack[9];

    public static EnigmaticPlayerData get(EntityPlayer player) {
        synchronized (MAP) {
            EnigmaticPlayerData d = MAP.get(player);
            if (d == null) {
                d = new EnigmaticPlayerData();
                MAP.put(player, d);
            }
            return d;
        }
    }

    public float getWorthyFraction() {
        if (totalPlayTicks <= 40L) {
            return everEquippedCursedRing ? 1.0F : 0.0F;
        }
        long effectiveTotal = Math.max(1L, totalPlayTicks - 400L);
        float ratio = (float) cursedPlayTicks / (float) effectiveTotal;
        return Math.min(1.0F, Math.max(0.0F, ratio));
    }

    public int getWorthyPermille() {
        return Math.round(getWorthyFraction() * 1000.0F);
    }

    public boolean isWorthy(EntityPlayer player) {
        if (player != null && player.capabilities.isCreativeMode) return true;
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.blessRing)) return true;
        return BaublesBridge.hasEquipped(player, EnigmaticItems.cursedRing) && getWorthyPermille() >= 995;
    }

    public void writeToNBT(NBTTagCompound root) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setBoolean("StarterKit", receivedStarterKit);
        tag.setBoolean("EverCursed", everEquippedCursedRing);
        tag.setLong("TotalTicks", totalPlayTicks);
        tag.setLong("CursedTicks", cursedPlayTicks);
        tag.setBoolean("ForbiddenFruit", forbiddenFruitEaten);
        tag.setBoolean("ExtraRingSlot", unlockedExtraRingSlot);
        tag.setBoolean("VoidTomeScrollSlot", unlockedVoidTomeScrollSlot);
        tag.setBoolean("DormantEyeObtained", dormantEyeObtained);
        tag.setBoolean("EyeAwakened", eyeAwakened);
        tag.setBoolean("EyeQuoteNether", eyeQuoteNether);
        tag.setBoolean("EyeQuoteEnd", eyeQuoteEnd);
        tag.setBoolean("EyeQuoteUnderworld", eyeQuoteUnderworld);
        tag.setBoolean("EyeQuoteEndDoorstep", eyeQuoteEndDoorstep);
        tag.setBoolean("EyeQuoteDragonSeen", eyeQuoteDragonSeen);
        tag.setBoolean("EyeQuoteWitherSeen", eyeQuoteWitherSeen);
        tag.setBoolean("EyeQuoteWitherKilled", eyeQuoteWitherKilled);
        tag.setBoolean("EyeQuoteRedeemed", eyeQuoteRedeemed);
        tag.setInteger("EyeQuoteIndex", eyeQuoteIndex);
        tag.setInteger("LostSouls", lostSoulCrystals);
        tag.setInteger("DeathX", lastDeathX);
        tag.setInteger("DeathY", lastDeathY);
        tag.setInteger("DeathZ", lastDeathZ);
        tag.setInteger("DeathDim", lastDeathDim);
        tag.setInteger("SpellCD", spellstoneCooldown);
        tag.setInteger("PromiseCD", earthPromiseCooldown);
        tag.setBoolean("ArmorVis", armorVisible);

        NBTTagList fb = new NBTTagList();
        for (int i = 0; i < fallbackBaubles.length; i++) {
            if (fallbackBaubles[i] != null) {
                NBTTagCompound st = new NBTTagCompound();
                st.setByte("Slot", (byte) i);
                fallbackBaubles[i].writeToNBT(st);
                fb.appendTag(st);
            }
        }
        tag.setTag("FallbackBaubles", fb);
        NBTTagList bagList = new NBTTagList();
        for (int i = 0; i < antiqueBagBooks.length; i++) {
            if (antiqueBagBooks[i] != null) {
                NBTTagCompound st = new NBTTagCompound();
                st.setByte("Slot", (byte) i);
                antiqueBagBooks[i].writeToNBT(st);
                bagList.appendTag(st);
            }
        }
        tag.setTag("AntiqueBagBooks", bagList);
        root.setCompoundTag("EnigmaticLegacyData", tag);
    }

    public void readFromNBT(NBTTagCompound root) {
        if (!root.hasKey("EnigmaticLegacyData")) return;
        NBTTagCompound tag = root.getCompoundTag("EnigmaticLegacyData");
        receivedStarterKit = tag.getBoolean("StarterKit");
        everEquippedCursedRing = tag.getBoolean("EverCursed");
        totalPlayTicks = tag.getLong("TotalTicks");
        cursedPlayTicks = tag.getLong("CursedTicks");
        forbiddenFruitEaten = tag.getBoolean("ForbiddenFruit");
        unlockedExtraRingSlot = tag.getBoolean("ExtraRingSlot");
        unlockedVoidTomeScrollSlot = tag.getBoolean("VoidTomeScrollSlot");
        dormantEyeObtained = tag.getBoolean("DormantEyeObtained");
        eyeAwakened = tag.getBoolean("EyeAwakened");
        eyeQuoteNether = tag.getBoolean("EyeQuoteNether");
        eyeQuoteEnd = tag.getBoolean("EyeQuoteEnd");
        eyeQuoteUnderworld = tag.getBoolean("EyeQuoteUnderworld");
        eyeQuoteEndDoorstep = tag.getBoolean("EyeQuoteEndDoorstep");
        eyeQuoteDragonSeen = tag.getBoolean("EyeQuoteDragonSeen");
        eyeQuoteWitherSeen = tag.getBoolean("EyeQuoteWitherSeen");
        eyeQuoteWitherKilled = tag.getBoolean("EyeQuoteWitherKilled");
        eyeQuoteRedeemed = tag.getBoolean("EyeQuoteRedeemed");
        eyeQuoteIndex = tag.getInteger("EyeQuoteIndex");
        lostSoulCrystals = tag.getInteger("LostSouls");
        lastDeathX = tag.getInteger("DeathX");
        lastDeathY = tag.hasKey("DeathY") ? tag.getInteger("DeathY") : -1;
        lastDeathZ = tag.getInteger("DeathZ");
        lastDeathDim = tag.getInteger("DeathDim");
        spellstoneCooldown = tag.getInteger("SpellCD");
        earthPromiseCooldown = tag.getInteger("PromiseCD");
        armorVisible = tag.getBoolean("ArmorVis");

        for (int i = 0; i < fallbackBaubles.length; i++) fallbackBaubles[i] = null;
        if (tag.hasKey("FallbackBaubles")) {
            NBTTagList fb = tag.getTagList("FallbackBaubles");
            for (int i = 0; i < fb.tagCount(); i++) {
                NBTTagCompound st = (NBTTagCompound) fb.tagAt(i);
                int slot = st.getByte("Slot") & 255;
                if (slot < fallbackBaubles.length) {
                    fallbackBaubles[slot] = ItemStack.loadItemStackFromNBT(st);
                }
            }
        }
        for (int i = 0; i < antiqueBagBooks.length; i++) antiqueBagBooks[i] = null;
        if (tag.hasKey("AntiqueBagBooks")) {
            NBTTagList bagList = tag.getTagList("AntiqueBagBooks");
            for (int i = 0; i < bagList.tagCount(); i++) {
                NBTTagCompound st = (NBTTagCompound) bagList.tagAt(i);
                int slot = st.getByte("Slot") & 255;
                if (slot < antiqueBagBooks.length) {
                    antiqueBagBooks[slot] = ItemStack.loadItemStackFromNBT(st);
                }
            }
        }
    }

    public void copyPersistentFrom(EnigmaticPlayerData oldData, EntityPlayer newPlayer, boolean conqueredEnd) {
        this.receivedStarterKit = oldData.receivedStarterKit;
        this.everEquippedCursedRing = oldData.everEquippedCursedRing;
        this.totalPlayTicks = oldData.totalPlayTicks;
        this.cursedPlayTicks = oldData.cursedPlayTicks;
        this.forbiddenFruitEaten = oldData.forbiddenFruitEaten;
        this.unlockedExtraRingSlot = oldData.unlockedExtraRingSlot;
        this.unlockedVoidTomeScrollSlot = oldData.unlockedVoidTomeScrollSlot;
        this.dormantEyeObtained = oldData.dormantEyeObtained;
        this.eyeAwakened = oldData.eyeAwakened;
        this.eyeQuoteNether = oldData.eyeQuoteNether;
        this.eyeQuoteEnd = oldData.eyeQuoteEnd;
        this.eyeQuoteUnderworld = oldData.eyeQuoteUnderworld;
        this.eyeQuoteEndDoorstep = oldData.eyeQuoteEndDoorstep;
        if (!conqueredEnd && (oldData.eyeAwakened || oldData.savedBaublesInv != null)) {
            this.pendingDeathQuoteTicks = 40;
        }
        this.eyeQuoteDragonSeen = oldData.eyeQuoteDragonSeen;
        this.eyeQuoteWitherSeen = oldData.eyeQuoteWitherSeen;
        this.eyeQuoteWitherKilled = oldData.eyeQuoteWitherKilled;
        this.eyeQuoteRedeemed = oldData.eyeQuoteRedeemed;
        this.eyeQuoteIndex = oldData.eyeQuoteIndex;
        for (int i = 0; i < antiqueBagBooks.length; i++) {
            this.antiqueBagBooks[i] = oldData.antiqueBagBooks[i] != null ? oldData.antiqueBagBooks[i].copy() : null;
        }
        this.lostSoulCrystals = oldData.lostSoulCrystals;
        this.lastDeathX = oldData.lastDeathX;
        this.lastDeathY = oldData.lastDeathY;
        this.lastDeathZ = oldData.lastDeathZ;
        this.lastDeathDim = oldData.lastDeathDim;
        this.armorVisible = oldData.armorVisible;
        for (int i = 0; i < fallbackBaubles.length; i++) {
            this.fallbackBaubles[i] = oldData.fallbackBaubles[i] != null ? oldData.fallbackBaubles[i].copy() : null;
        }
        if (oldData.savedMainInv != null) {
            for (int i = 0; i < Math.min(oldData.savedMainInv.length, newPlayer.inventory.mainInventory.length); i++) {
                if (oldData.savedMainInv[i] != null && newPlayer.inventory.mainInventory[i] == null) {
                    newPlayer.inventory.mainInventory[i] = oldData.savedMainInv[i].copy();
                }
            }
            oldData.savedMainInv = null;
        }
        if (oldData.savedArmorInv != null) {
            for (int i = 0; i < Math.min(oldData.savedArmorInv.length, newPlayer.inventory.armorInventory.length); i++) {
                if (oldData.savedArmorInv[i] != null && newPlayer.inventory.armorInventory[i] == null) {
                    newPlayer.inventory.armorInventory[i] = oldData.savedArmorInv[i].copy();
                }
            }
            oldData.savedArmorInv = null;
        }
        if (oldData.savedBaublesInv != null) {
            IInventory bInv = BaublesBridge.getBaublesInventory(newPlayer);
            if (bInv != null) {
                for (int i = 0; i < Math.min(oldData.savedBaublesInv.length, bInv.getSizeInventory()); i++) {
                    if (oldData.savedBaublesInv[i] != null && bInv.getStackInSlot(i) == null) {
                        bInv.setInventorySlotContents(i, oldData.savedBaublesInv[i].copy());
                    }
                }
            }
            oldData.savedBaublesInv = null;
        }
    }
}
