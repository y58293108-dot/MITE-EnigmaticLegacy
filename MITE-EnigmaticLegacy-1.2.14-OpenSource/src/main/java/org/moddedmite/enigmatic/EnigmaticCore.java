package org.moddedmite.enigmatic;

import net.minecraft.AxisAlignedBB;
import net.minecraft.Block;
import net.minecraft.ChunkCoordinates;
import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.Enchantment;
import net.minecraft.EnchantmentData;
import net.minecraft.EnchantmentHelper;
import net.minecraft.Entity;
import net.minecraft.EntityEnderman;
import net.minecraft.EntityItem;
import net.minecraft.EntityLightningBolt;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityMob;
import net.minecraft.EntityPlayer;
import net.minecraft.EntityTameable;
import net.minecraft.EntityWither;
import net.minecraft.EntityWolf;
import net.minecraft.EntityXPOrb;
import net.minecraft.IInventory;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;
import net.minecraft.ServerPlayer;
import net.minecraft.Vec3;
import net.minecraft.World;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class EnigmaticCore {
    public static final ThreadLocal<Boolean> IN_AOE_HARVEST = new ThreadLocal<Boolean>() {
        @Override
        protected Boolean initialValue() {
            return Boolean.FALSE;
        }
    };

    private static final Random RAND = new Random();
    private static final java.util.Map<EntityEnderman, Integer> ENDERMAN_TP_BLOCK =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<EntityEnderman, Integer>());

    private EnigmaticCore() {}

    public static void blockEndermanTeleport(EntityEnderman enderman, int ticks) {
        if (enderman == null) return;
        synchronized (ENDERMAN_TP_BLOCK) {
            Integer cur = ENDERMAN_TP_BLOCK.get(enderman);
            int next = Math.max(ticks, cur != null ? cur.intValue() : 0);
            ENDERMAN_TP_BLOCK.put(enderman, Integer.valueOf(next));
        }
    }

    public static int getEndermanTeleportBlockTicks(EntityEnderman enderman) {
        if (enderman == null) return 0;
        synchronized (ENDERMAN_TP_BLOCK) {
            Integer cur = ENDERMAN_TP_BLOCK.get(enderman);
            return cur != null ? cur.intValue() : 0;
        }
    }

    public static void tickEndermanTeleportBlock(EntityEnderman enderman) {
        if (enderman == null) return;
        synchronized (ENDERMAN_TP_BLOCK) {
            Integer cur = ENDERMAN_TP_BLOCK.get(enderman);
            if (cur != null) {
                int next = cur.intValue() - 1;
                if (next <= 0) ENDERMAN_TP_BLOCK.remove(enderman);
                else ENDERMAN_TP_BLOCK.put(enderman, Integer.valueOf(next));
            }
        }
    }

    public static boolean isEndermanTeleportBlocked(EntityEnderman enderman) {
        return getEndermanTeleportBlockTicks(enderman) > 0;
    }

    public static boolean isCursed(EntityPlayer player) {
        return BaublesBridge.hasEquipped(player, EnigmaticItems.cursedRing);
    }

    public static boolean isRedeemed(EntityPlayer player) {
        return BaublesBridge.hasEquipped(player, EnigmaticItems.blessRing);
    }

    public static boolean isCursedOrRedeemed(EntityPlayer player) {
        return isCursed(player) || isRedeemed(player);
    }

    public static boolean hasInventoryItem(EntityPlayer player, Item item) {
        if (player == null || item == null) return false;
        ItemStack[] main = player.inventory.mainInventory;
        for (int i = 0; i < main.length; i++) {
            if (main[i] != null && main[i].itemID == item.itemID) return true;
        }
        if (BaublesBridge.hasEquipped(player, item)) return true;
        return AntiqueBagHelper.hasBookInActiveBag(player, item);
    }

    public static boolean hasActiveFalseJustice(EntityPlayer player) {
        if (player == null || !isCursedOrRedeemed(player)) return false;
        return hasInventoryItem(player, EnigmaticItems.falseJustice);
    }

    public static boolean consumeInventoryItem(EntityPlayer player, Item item) {
        if (player == null || item == null) return false;
        ItemStack[] main = player.inventory.mainInventory;
        for (int i = 0; i < main.length; i++) {
            if (main[i] != null && main[i].itemID == item.itemID) {
                main[i].stackSize--;
                if (main[i].stackSize <= 0) main[i] = null;
                return true;
            }
        }
        return false;
    }

    public static boolean hasFullEtheriumArmor(EntityPlayer player) {
        if (player == null) return false;
        for (int i = 0; i < 4; i++) {
            ItemStack arm = player.inventory.armorInventory[i];
            if (arm == null || !(arm.getItem() instanceof IEtheriumArmor)) return false;
        }
        return true;
    }

    public static int countCursedRelics(EntityPlayer player) {
        int c = 0;
        List<ItemStack> eq = BaublesBridge.getAllEquippedRelics(player);
        for (ItemStack st : eq) {
            if (st != null && st.getItem() instanceof ItemEnigmaticRelic) {
                ItemEnigmaticRelic rel = (ItemEnigmaticRelic) st.getItem();
                if (rel.requiresCursed || rel == EnigmaticItems.cursedRing) c++;
            }
        }
        return c;
    }

    public static boolean hasAmuletColor(EntityPlayer player, int color) {
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.ascensionAmulet)) return true;
        IInventory inv = BaublesBridge.getBaublesInventory(player);
        if (inv != null) {
            for (int i = 0; i < inv.getSizeInventory(); i++) {
                ItemStack st = inv.getStackInSlot(i);
                if (st != null && st.itemID == EnigmaticItems.enigmaticAmulet.itemID
                        && (Math.abs(st.getItemSubtype()) % 7) == color) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void grantStarterKitIfNeeded(EntityPlayer player) {
        if (player == null || player.worldObj.isRemote) return;
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        if (!data.receivedStarterKit) {
            data.receivedStarterKit = true;
            player.inventory.addItemStackToInventoryOrDropIt(new ItemStack(EnigmaticItems.cursedRing, 1));
            player.inventory.addItemStackToInventoryOrDropIt(new ItemStack(EnigmaticItems.theAcknowledgment, 1));
            EnigmaticNet.sendToast(player, "§5【神秘遗物】七咒之戒与启示之证已降临于你的行囊！");
            EnigmaticNet.syncToClient(player);
        }
    }

    /** Ensures extra Amulet slot (13) & Forger mutual exclusion stay strictly consistent. */
    public static void validateDynamicExtraBaubleSlots(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) return;
        IInventory inv = BaublesBridge.getBaublesInventory(player);
        if (inv == null) return;

        // 1. Enforce mutual exclusion: at most ONE of [forger_gem, forger_crystal]
        boolean seenForger = false;
        int sz = inv.getSizeInventory();
        for (int i = 0; i < sz; i++) {
            ItemStack st = inv.getStackInSlot(i);
            if (st != null && (st.itemID == EnigmaticItems.forgerGem.itemID
                               || st.itemID == EnigmaticItems.forgerCrystal.itemID)) {
                if (!seenForger) {
                    seenForger = true;
                } else {
                    ItemStack extra = st.copy();
                    inv.setInventorySlotContents(i, null);
                    player.inventory.addItemStackToInventoryOrDropIt(extra);
                    EnigmaticNet.sendToast(player, "§e锻造者的宝石与无暇锻造之石互斥，已自动卸下多余的一枚！");
                }
            }
        }

        // 2. If Extra Amulet Slot (13) is no longer unlocked, safely return its amulet to inventory
        if (BaublesBridge.SLOT_EXTRA_AMULET < sz && !BaublesBridge.hasExtraAmuletSlot(player)) {
            ItemStack extraAm = inv.getStackInSlot(BaublesBridge.SLOT_EXTRA_AMULET);
            if (extraAm != null) {
                ItemStack toReturn = extraAm.copy();
                inv.setInventorySlotContents(BaublesBridge.SLOT_EXTRA_AMULET, null);
                player.inventory.addItemStackToInventoryOrDropIt(toReturn);
                EnigmaticNet.sendToast(player, "§b额外护符栏已收起，护符已安全返还至背包");
            }
        }

        // 3. Migrate any Spellstones from base CHARM slot (11) -> dedicated SLOT_SPELLSTONE (14),
        //    and any Scrolls from base BRACELET slots (4, 5) -> dedicated SLOT_SCROLL_1..3 (15..17)
        if (sz >= BaublesBridge.TOTAL_BAUBLE_SLOTS) {
            ItemStack legacyStone = inv.getStackInSlot(BaublesBridge.SLOT_CHARM);
            if (legacyStone != null && legacyStone.getItem() instanceof ItemEnigmaticRelic
                    && ((ItemEnigmaticRelic) legacyStone.getItem()).category == ItemEnigmaticRelic.CAT_SPELLSTONE) {
                inv.setInventorySlotContents(BaublesBridge.SLOT_CHARM, null);
                if (inv.getStackInSlot(BaublesBridge.SLOT_SPELLSTONE) == null) {
                    inv.setInventorySlotContents(BaublesBridge.SLOT_SPELLSTONE, legacyStone);
                } else {
                    player.inventory.addItemStackToInventoryOrDropIt(legacyStone);
                }
            }
            for (int bs = BaublesBridge.SLOT_BRACELET_1; bs <= BaublesBridge.SLOT_BRACELET_2; bs++) {
                ItemStack legacySc = inv.getStackInSlot(bs);
                if (legacySc != null && legacySc.getItem() instanceof ItemEnigmaticRelic
                        && ((ItemEnigmaticRelic) legacySc.getItem()).category == ItemEnigmaticRelic.CAT_SCROLL) {
                    inv.setInventorySlotContents(bs, null);
                    boolean placed = false;
                    int activeSc = BaublesBridge.getActiveScrollSlotCount(player);
                    for (int t = 0; t < activeSc; t++) {
                        int dst = BaublesBridge.SLOT_SCROLL_1 + t;
                        if (inv.getStackInSlot(dst) == null) {
                            inv.setInventorySlotContents(dst, legacySc);
                            placed = true;
                            break;
                        }
                    }
                    if (!placed) player.inventory.addItemStackToInventoryOrDropIt(legacySc);
                }
            }

            // 4. Compact & enforce active Scroll slot count (1..3) when Cosmic Scroll is unequipped
            int activeScrolls = BaublesBridge.getActiveScrollSlotCount(player);
            for (int idx = activeScrolls; idx < 3; idx++) {
                int lockedSlot = BaublesBridge.SLOT_SCROLL_1 + idx;
                ItemStack over = inv.getStackInSlot(lockedSlot);
                if (over != null) {
                    inv.setInventorySlotContents(lockedSlot, null);
                    boolean shifted = false;
                    for (int openIdx = 0; openIdx < activeScrolls; openIdx++) {
                        int openSlot = BaublesBridge.SLOT_SCROLL_1 + openIdx;
                        if (inv.getStackInSlot(openSlot) == null) {
                            inv.setInventorySlotContents(openSlot, over);
                            shifted = true;
                            break;
                        }
                    }
                    if (!shifted) {
                        player.inventory.addItemStackToInventoryOrDropIt(over);
                        EnigmaticNet.sendToast(player, "§e额外卷轴栏已收起，卷轴已安全返还至背包");
                    }
                }
            }
        }
    }

    /** Runs on BOTH Client and Server so Will of the Ocean underwater fast swimming feels responsive and zero-lag! */
    public static void applyOceanSwimBoost(EntityPlayer player) {
        if (player == null || !player.isInWater() || player.capabilities.isFlying || player.isRiding()) return;
        if (!BaublesBridge.hasEquipped(player, EnigmaticItems.oceanStone)) return;

        double hSpd = Math.sqrt(player.motionX * player.motionX + player.motionZ * player.motionZ);
        if (Math.abs(player.moveForward) > 0.01F || Math.abs(player.moveStrafing) > 0.01F) {
            // Active directional propulsion in water (counteracts MITE's 0.80 water drag!)
            float yawRad = player.rotationYaw * ((float) Math.PI / 180.0F);
            double fwd = player.moveForward;
            double str = player.moveStrafing;
            double len = Math.sqrt(fwd * fwd + str * str);
            if (len > 1.0D) { fwd /= len; str /= len; }
            double ax = (str * Math.cos(yawRad) - fwd * Math.sin(yawRad)) * 0.068D;
            double az = (fwd * Math.cos(yawRad) + str * Math.sin(yawRad)) * 0.068D;
            player.motionX += ax;
            player.motionZ += az;

            // Pitch-guided 3D diving/ascending when swimming forward
            if (fwd > 0.05D) {
                Vec3 look = player.getLookVec();
                if (look != null && Math.abs(look.yCoord) > 0.18D) {
                    player.motionY += look.yCoord * 0.038D;
                }
            }
        } else if (hSpd > 0.005D && hSpd < 0.36D) {
            player.motionX *= 1.16D;
            player.motionZ *= 1.16D;
        }

        // Clamp horizontal swim speed to smooth Dolphin's Grace speed (0.44 blocks/tick = ~8.8 m/s)
        double newSpd = Math.sqrt(player.motionX * player.motionX + player.motionZ * player.motionZ);
        if (newSpd > 0.44D) {
            double scale = 0.44D / newSpd;
            player.motionX *= scale;
            player.motionZ *= scale;
        }
        if (player.motionY > 0.36D) player.motionY = 0.36D;
        if (player.motionY < -0.38D) player.motionY = -0.38D;
    }

    // ==================== PLAYER TICK ====================
    @SuppressWarnings("unchecked")
    public static void onPlayerTick(EntityPlayer player) {
        EnigmaticEyeHelper.onPlayerTick(player);
        if (player == null || player.worldObj == null) return;

        // Ocean Stone fast swimming runs on BOTH client and server!
        applyOceanSwimBoost(player);

        // Majestic & Chaos Elytra glide propulsion (runs when gliding via ElytraPhysics)
        ItemStack activeElytra = EnigmaticElytraBridge.findActiveElytra(player);
        if (activeElytra != null) {
            boolean jumpHeld = player.worldObj.isRemote
                    ? org.lwjgl.input.Keyboard.isKeyDown(org.lwjgl.input.Keyboard.KEY_SPACE)
                    : EnigmaticPlayerData.get(player).jumpKeyHeldServer;
            EnigmaticElytraBridge.applyGlidePropulsion(player, activeElytra, jumpHeld);
        }

        if (player.worldObj.isRemote) return;

        grantStarterKitIfNeeded(player);
        validateDynamicExtraBaubleSlots(player);

        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        data.totalPlayTicks++;
        boolean cursed = isCursed(player);
        boolean redeemed = isRedeemed(player);
        if (cursed) {
            data.cursedPlayTicks++;
            data.everEquippedCursedRing = true;
        }
        if (data.spellstoneCooldown > 0) data.spellstoneCooldown--;
        if (data.earthPromiseCooldown > 0) data.earthPromiseCooldown--;
        if (data.activeShieldTicks > 0) data.activeShieldTicks--;
        if (data.overdriveTicks > 0) data.overdriveTicks--;
        if (data.nebulaAmbushTicks > 0) data.nebulaAmbushTicks--;

        // 饕餮之锅 (Gluttonous Pan): holding in hand applies Hunger II!
        ItemStack heldNow = player.getHeldItemStack();
        if (heldNow != null && heldNow.itemID == EnigmaticItems.eldritchPan.itemID) {
            player.addPotionEffect(new PotionEffect(Potion.hunger.id, 50, 1)); // amplifier 1 = Hunger II
        }

        // Forbidden Fruit: hunger never drops (healing is scaled by 50% in EntityLivingBaseEnigmaticMixin.heal!)
        if (data.forbiddenFruitEaten || BaublesBridge.hasEquipped(player, EnigmaticItems.enigmaticItem) || BaublesBridge.hasEquipped(player, EnigmaticItems.voidPearl)) {
            if (player.getFoodStats().getSatiation() < 18) {
                player.getFoodStats().setSatiation(20, false);
            }
            if (player.getFoodStats().getNutrition() < 18) {
                player.getFoodStats().setNutrition(20, false);
            }
        }

        // Creative Heart & Fabulous Scroll flight
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.enigmaticItem)) {
            if (!player.capabilities.allowFlying) {
                player.capabilities.allowFlying = true;
                player.sendPlayerAbilities();
            }
            player.fallDistance = 0.0F;
            player.extinguish();
            cleanseDebuffs(player);
        } else if (BaublesBridge.hasEquipped(player, EnigmaticItems.fabulousScroll)) {
            if (!player.capabilities.allowFlying) {
                player.capabilities.allowFlying = true;
                player.sendPlayerAbilities();
            }
            player.fallDistance = 0.0F;
        }

        if (BaublesBridge.hasEquipped(player, EnigmaticItems.angelBlessing)
                || BaublesBridge.hasEquipped(player, EnigmaticItems.heavenScroll)) {
            player.fallDistance = 0.0F;
        }

        if (BaublesBridge.hasEquipped(player, EnigmaticItems.blazingCore)
                || BaublesBridge.hasEquipped(player, EnigmaticItems.scorchedCharm)) {
            if (player.isBurning()) {
                player.extinguish();
                if (BaublesBridge.hasEquipped(player, EnigmaticItems.scorchedCharm) && player.ticksExisted % 30 == 0) {
                    player.heal(1.0F);
                }
            }
        }

        if (BaublesBridge.hasEquipped(player, EnigmaticItems.oceanStone) || hasAmuletColor(player, 6)) {
            player.setAir(300);
            if (player.isInWater() && BaublesBridge.hasEquipped(player, EnigmaticItems.oceanStone)) {
                player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 240, 0));
            }
        }

        if (BaublesBridge.hasEquipped(player, EnigmaticItems.voidPearl) && player.posY < -12.0D) {
            ChunkCoordinates sp = player.worldObj.getSpawnPoint();
            int tx = sp != null ? sp.posX : 0;
            int tz = sp != null ? sp.posZ : 0;
            player.fallDistance = 0.0F;
            player.setPositionAndUpdate(tx + 0.5D, 96.0D, tz + 0.5D);
            player.worldObj.playSoundAtEntity(player, "mob.endermen.portal", 1.0F, 1.0F);
            EnigmaticNet.sendToast(player, "§5虚空珍珠已将你从深渊拉回现世！");
        }

        // Magnetic Ring (8 blocks) & Super Magnet Ring (16 blocks)
        boolean superMag = BaublesBridge.hasEquipped(player, EnigmaticItems.superMagnetRing);
        boolean normMag = BaublesBridge.hasEquipped(player, EnigmaticItems.magnetRing);
        if ((superMag || normMag) && !player.isSneaking() && player.ticksExisted % 3 == 0) {
            double r = superMag ? 16.0D : 8.0D;
            AxisAlignedBB box = player.boundingBox.expand(r, r, r);
            List<EntityItem> items = player.worldObj.getEntitiesWithinAABB(EntityItem.class, box);
            for (EntityItem ei : items) {
                if (ei.delayBeforeCanPickup <= 5) {
                    if (superMag) {
                        ei.setPosition(player.posX, player.posY + 0.4D, player.posZ);
                    } else {
                        double dx = player.posX - ei.posX;
                        double dy = (player.posY + 0.5D) - ei.posY;
                        double dz = player.posZ - ei.posZ;
                        double dist = Math.max(0.5D, Math.sqrt(dx * dx + dy * dy + dz * dz));
                        ei.motionX += (dx / dist) * 0.18D;
                        ei.motionY += (dy / dist) * 0.18D;
                        ei.motionZ += (dz / dist) * 0.18D;
                    }
                }
            }
            List<EntityXPOrb> orbs = player.worldObj.getEntitiesWithinAABB(EntityXPOrb.class, box);
            for (EntityXPOrb orb : orbs) {
                orb.setPosition(player.posX, player.posY + 0.4D, player.posZ);
            }
        }

        // XP Scroll / Cursed XP Scroll
        ItemStack xpSc = BaublesBridge.getEquipped(player, EnigmaticItems.cursedXpScroll);
        if (xpSc == null) xpSc = BaublesBridge.getEquipped(player, EnigmaticItems.xpScroll);
        if (xpSc != null && player.ticksExisted % 5 == 0) {
            NBTTagCompound tag = xpSc.getTagCompound();
            if (tag != null) {
                int mode = tag.getInteger("XPMode");
                int stored = tag.getInteger("StoredXP");
                if (mode == 1 && player.experience > 15) {
                    int take = Math.min(25, player.experience - 10);
                    if (take > 0) {
                        player.addExperience(-take, false, false);
                        tag.setInteger("StoredXP", stored + take);
                    }
                } else if (mode == 2 && stored > 0) {
                    int give = Math.min(25, stored);
                    player.addExperience(give, false, false);
                    tag.setInteger("StoredXP", stored - give);
                }
            }
        }

        if (player.ticksExisted % 20 == 0) {
            if (hasAmuletColor(player, 1) || BaublesBridge.hasEquipped(player, EnigmaticItems.explorerScroll)
                    || BaublesBridge.hasEquipped(player, EnigmaticItems.adventureCharm)) {
                player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 60, 0));
            }
            if (hasAmuletColor(player, 2)) {
                player.addPotionEffect(new PotionEffect(Potion.resistance.id, 60, 0));
                player.addPotionEffect(new PotionEffect(Potion.jump.id, 60, 0));
            }
            // Note: Forbidden Fruit now scales all healing by 50% instead of blocking it!
            if (hasAmuletColor(player, 4) && player.ticksExisted % 60 == 0) {
                player.heal(1.0F);
            }
            if (redeemed && player.ticksExisted % 60 == 0) {
                player.heal(1.0F);
            }
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.insignia)
                    && player.getHealth() < player.getMaxHealth() * 0.45F) {
                player.heal(1.0F);
            }
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.illusionLantern)
                    || (BaublesBridge.hasEquipped(player, EnigmaticItems.nightScroll) && !player.worldObj.isDaytime())) {
                player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 260, 0));
            }
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.cosmicScroll) && !player.worldObj.isDaytime()) {
                player.addPotionEffect(new PotionEffect(Potion.resistance.id, 60, 0));
                if (player.ticksExisted % 40 == 0) player.heal(1.0F);
            }
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.revivalLeaf)) {
                player.removePotionEffect(Potion.poison.id);
                player.removePotionEffect(Potion.wither.id);
                if (heldNow == null || heldNow.itemID != EnigmaticItems.eldritchPan.itemID) {
                    player.removePotionEffect(Potion.hunger.id);
                }
                if (player.ticksExisted % 60 == 0) player.heal(1.0F);
            }
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.lostEngine)) {
                player.removePotionEffect(Potion.moveSlowdown.id);
                player.removePotionEffect(Potion.digSlowdown.id);
                player.removePotionEffect(Potion.weakness.id);
            }
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.eldritchAmulet)) {
                player.removePotionEffect(Potion.wither.id);
                player.removePotionEffect(Potion.weakness.id);
            }
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.desolationRing) && isCursedOrRedeemed(player)) {
                List<EntityMob> mobs = player.worldObj.getEntitiesWithinAABB(EntityMob.class, player.boundingBox.expand(6.0D, 3.0D, 6.0D));
                for (EntityMob m : mobs) {
                    m.addPotionEffect(new PotionEffect(Potion.wither.id, 60, 0));
                    m.addPotionEffect(new PotionEffect(Potion.weakness.id, 60, 0));
                }
            }
            // Eternal fire curse (#5), suppressed by Blazing Core / Scorched Charm / Infernal Shield / The Bless
            if ((heldNow != null && (heldNow.itemID == EnigmaticItems.infernalShield.itemID
                    || heldNow.itemID == EnigmaticItems.theBless.itemID))
                    || (isCursedOrRedeemed(player) && hasInventoryItem(player, EnigmaticItems.theBless))) {
                if (player.isBurning()) player.extinguish();
            } else if (cursed && player.isBurning() && !player.isWet()
                    && !BaublesBridge.hasEquipped(player, EnigmaticItems.blazingCore)
                    && !BaublesBridge.hasEquipped(player, EnigmaticItems.scorchedCharm)) {
                player.setFire(5);
            }

            if (cursed && !BaublesBridge.hasEquipped(player, EnigmaticItems.deceptionAmulet)
                    && !player.capabilities.isCreativeMode) {
                if (!hasInventoryItem(player, EnigmaticItems.animalGuidebook)
                        && !hasInventoryItem(player, EnigmaticItems.odeToLiving)) {
                    List<EntityWolf> wolves = player.worldObj.getEntitiesWithinAABB(EntityWolf.class, player.boundingBox.expand(6.0D, 3.0D, 6.0D));
                    for (EntityWolf w : wolves) {
                        if (!w.isTamed() && w.getAttackTarget() == null) {
                            w.setAttackTarget(player);
                        }
                    }
                }
                if (!hasInventoryItem(player, EnigmaticItems.goldenRing)
                        && !BaublesBridge.hasEquipped(player, EnigmaticItems.avariceScroll)
                        && !BaublesBridge.hasEquipped(player, EnigmaticItems.avariceRing)) {
                    List<net.minecraft.EntityPigZombie> pigs = player.worldObj.getEntitiesWithinAABB(
                            net.minecraft.EntityPigZombie.class, player.boundingBox.expand(8.0D, 3.0D, 8.0D));
                    for (net.minecraft.EntityPigZombie pz : pigs) {
                        if (pz.getAttackTarget() == null) {
                            pz.setAttackTarget(player);
                        }
                    }
                }
            }

            boolean flawless = BaublesBridge.hasEquipped(player, EnigmaticItems.forgerCrystal);
            boolean gem = BaublesBridge.hasEquipped(player, EnigmaticItems.forgerGem);
            if (flawless || (gem && player.ticksExisted % 120 == 0)) {
                if (!flawless || player.ticksExisted % 40 == 0) {
                    repairOneTick(player, flawless ? 3 : 1);
                }
            }

            EnigmaticNet.syncToClient(player);
        }
    }

    private static void repairOneTick(EntityPlayer player, int amount) {
        ItemStack held = player.getHeldItemStack();
        if (held != null && held.isItemDamaged()) {
            held.setItemDamage(Math.max(0, held.getItemDamage() - amount));
        }
        for (int i = 0; i < 4; i++) {
            ItemStack arm = player.inventory.armorInventory[i];
            if (arm != null && arm.isItemDamaged()) {
                arm.setItemDamage(Math.max(0, arm.getItemDamage() - amount));
            }
        }
    }

    public static void cleanseDebuffs(EntityPlayer player) {
        int[] bad = {
                Potion.moveSlowdown.id, Potion.digSlowdown.id, Potion.confusion.id,
                Potion.blindness.id, Potion.hunger.id, Potion.weakness.id,
                Potion.poison.id, Potion.wither.id
        };
        for (int id : bad) {
            if (player.isPotionActive(id)) player.removePotionEffect(id);
        }
    }

    // ==================== SPELLSTONE ACTIVE ABILITIES (KEY N) ====================
    @SuppressWarnings("unchecked")
    public static void triggerSpellstoneAbility(EntityPlayer player) {
        if (player == null || player.worldObj.isRemote) return;
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        ItemStack st = BaublesBridge.getEquippedSpellstone(player);
        if (st == null || !(st.getItem() instanceof ItemEnigmaticRelic)) {
            EnigmaticNet.sendToast(player, "§7饰物槽尚未装备【术石】！");
            return;
        }
        ItemEnigmaticRelic stone = (ItemEnigmaticRelic) st.getItem();
        if (!stone.canPlayerEquipRelic(st, player)) {
            EnigmaticNet.sendToast(player, "§c你尚未满足驾驭此术石的七咒契约！");
            return;
        }
        if (stone == EnigmaticItems.etheriumCore && player.isSneaking()) {
            ItemEtheriumArmor.toggleVisibilityOnSneakRightClick(player);
            return;
        }
        if (data.spellstoneCooldown > 0 && !player.capabilities.isCreativeMode) {
            int sec = (data.spellstoneCooldown + 19) / 20;
            EnigmaticNet.sendToast(player, "§e术石充能冷却中 (" + sec + "s)");
            return;
        }

        World w = player.worldObj;
        int cd = 400;

        if (stone == EnigmaticItems.golemHeart) {
            player.addPotionEffect(new PotionEffect(Potion.resistance.id, 160, 2));
            w.playSoundAtEntity(player, "enigmaticlegacy:shield_trigger", 1.0F, 0.9F);
            EnigmaticNet.sendToast(player, "§6【魔像之心】岩铁之躯已激活！");
            cd = 500;
        } else if (stone == EnigmaticItems.blazingCore) {
            List<EntityLivingBase> list = w.getEntitiesWithinAABB(EntityLivingBase.class, player.boundingBox.expand(7.0D, 4.0D, 7.0D));
            int hits = 0;
            for (EntityLivingBase e : list) {
                if (e != player && !(e instanceof EntityTameable && ((EntityTameable) e).isTamed())) {
                    e.setFire(8);
                    e.attackEntityFrom(new Damage(EnigmaticDamageSource.spellArcane(player), 15.0F));
                    hits++;
                }
            }
            w.playSoundAtEntity(player, "mob.ghast.fireball", 1.0F, 1.0F);
            EnigmaticNet.sendToast(player, "§6【烈焰之核】烈焰新星灼烧了 " + hits + " 个目标！");
            cd = 500;
        } else if (stone == EnigmaticItems.oceanStone) {
            List<EntityLivingBase> list = w.getEntitiesWithinAABB(EntityLivingBase.class, player.boundingBox.expand(8.0D, 4.0D, 8.0D));
            for (EntityLivingBase e : list) {
                if (e != player && !(e instanceof EntityTameable && ((EntityTameable) e).isTamed())) {
                    double dx = player.posX - e.posX;
                    double dz = player.posZ - e.posZ;
                    e.motionX += dx * 0.2D;
                    e.motionZ += dz * 0.2D;
                    e.attackEntityFrom(new Damage(EnigmaticDamageSource.spellArcane(player), 14.0F));
                    e.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, 1));
                }
            }
            player.extinguish();
            w.playSoundAtEntity(player, "random.splash", 1.0F, 0.8F);
            EnigmaticNet.sendToast(player, "§b【海洋意志】深海漩涡已释放！");
            cd = 500;
        } else if (stone == EnigmaticItems.angelBlessing) {
            float yaw = player.rotationYaw * ((float) Math.PI / 180.0F);
            float pitch = player.rotationPitch * ((float) Math.PI / 180.0F);
            player.motionX = -Math.sin(yaw) * Math.cos(pitch) * 1.65D;
            player.motionY = Math.max(0.32D, -Math.sin(pitch) * 1.1D + 0.25D);
            player.motionZ = Math.cos(yaw) * Math.cos(pitch) * 1.65D;
            player.velocityChanged = true;
            player.fallDistance = 0.0F;
            w.playSoundAtEntity(player, "enigmaticlegacy:deflect", 0.9F, 1.3F);
            EnigmaticNet.sendToast(player, "§f【天使之祝】天羽突进！");
            cd = 80;
        } else if (stone == EnigmaticItems.eyeOfNebula) {
            EntityLivingBase target = findLookTarget(player, 24.0D);
            if (target != null) {
                double yawRad = target.rotationYaw * Math.PI / 180.0D;
                player.setPositionAndUpdate(target.posX + Math.sin(yawRad) * 1.6D, target.posY + 0.1D, target.posZ - Math.cos(yawRad) * 1.6D);
                data.nebulaAmbushTicks = 100;
                w.playSoundAtEntity(player, "mob.endermen.portal", 1.0F, 1.2F);
                EnigmaticNet.sendToast(player, "§d【星云之眼】相位折跃！下次攻击伤害 +75%");
                cd = 240;
            } else {
                float yaw = player.rotationYaw * ((float) Math.PI / 180.0F);
                player.setPositionAndUpdate(player.posX - Math.sin(yaw) * 8.0D, player.posY + 0.2D, player.posZ + Math.cos(yaw) * 8.0D);
                data.nebulaAmbushTicks = 100;
                w.playSoundAtEntity(player, "mob.endermen.portal", 1.0F, 1.2F);
                EnigmaticNet.sendToast(player, "§d【星云之眼】短距相位闪烁！");
                cd = 200;
            }
        } else if (stone == EnigmaticItems.voidPearl) {
            List<EntityLivingBase> list = w.getEntitiesWithinAABB(EntityLivingBase.class, player.boundingBox.expand(8.0D, 4.0D, 8.0D));
            for (EntityLivingBase e : list) {
                if (e != player && !(e instanceof EntityTameable && ((EntityTameable) e).isTamed())) {
                    e.attackEntityFrom(new Damage(EnigmaticDamageSource.trueJudgment(player), 16.0F));
                    e.addPotionEffect(new PotionEffect(Potion.wither.id, 140, 2));
                    e.addPotionEffect(new PotionEffect(Potion.blindness.id, 100, 0));
                }
            }
            w.playSoundAtEntity(player, "enigmaticlegacy:hhon", 1.0F, 0.7F);
            EnigmaticNet.sendToast(player, "§5【虚空珍珠】虚空奇点吞噬敌群！");
            cd = 600;
        } else if (stone == EnigmaticItems.theCube || stone == EnigmaticItems.primevalCube) {
            boolean prime = (stone == EnigmaticItems.primevalCube);
            cleanseDebuffs(player);
            player.addPotionEffect(new PotionEffect(Potion.resistance.id, 140, prime ? 3 : 2));
            List<EntityLivingBase> list = w.getEntitiesWithinAABB(EntityLivingBase.class, player.boundingBox.expand(7.0D, 4.0D, 7.0D));
            for (EntityLivingBase e : list) {
                if (e != player && !(e instanceof EntityTameable && ((EntityTameable) e).isTamed())) {
                    e.attackEntityFrom(new Damage(EnigmaticDamageSource.trueJudgment(player), prime ? 22.0F : 14.0F));
                }
            }
            w.playSoundAtEntity(player, "enigmaticlegacy:shield_trigger", 1.0F, 1.1F);
            EnigmaticNet.sendToast(player, prime ? "§5【原初立方】原初空间坍缩！" : "§b【非欧立方】非欧相位折射！");
            cd = prime ? 400 : 360;
        } else if (stone == EnigmaticItems.enigmaticItem) {
            cleanseDebuffs(player);
            player.heal(20.0F);
            List<EntityLivingBase> list = w.getEntitiesWithinAABB(EntityLivingBase.class, player.boundingBox.expand(10.0D, 5.0D, 10.0D));
            for (EntityLivingBase e : list) {
                if (e != player && !(e instanceof EntityTameable && ((EntityTameable) e).isTamed())) {
                    e.attackEntityFrom(new Damage(EnigmaticDamageSource.trueJudgment(player), 40.0F));
                }
            }
            w.playSoundAtEntity(player, "enigmaticlegacy:hhon", 1.0F, 1.4F);
            EnigmaticNet.sendToast(player, "§e【创造之心】创世星爆！");
            cd = 100;
        } else if (stone == EnigmaticItems.lostEngine) {
            data.overdriveTicks = 200;
            player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 200, 2));
            player.addPotionEffect(new PotionEffect(Potion.digSpeed.id, 200, 2));
            player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 200, 1));
            w.playSoundAtEntity(player, "enigmaticlegacy:shield_trigger", 1.0F, 1.4F);
            EnigmaticNet.sendToast(player, "§e【失落引擎】超载驱动 10 秒！");
            cd = 600;
        } else if (stone == EnigmaticItems.forgottenIce) {
            List<EntityLivingBase> list = w.getEntitiesWithinAABB(EntityLivingBase.class, player.boundingBox.expand(7.0D, 4.0D, 7.0D));
            for (EntityLivingBase e : list) {
                if (e != player && !(e instanceof EntityTameable && ((EntityTameable) e).isTamed())) {
                    e.attackEntityFrom(new Damage(EnigmaticDamageSource.spellArcane(player), 15.0F));
                    e.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 160, 4));
                    e.addPotionEffect(new PotionEffect(Potion.weakness.id, 160, 1));
                }
            }
            w.playSoundAtEntity(player, "random.glass", 1.0F, 0.8F);
            EnigmaticNet.sendToast(player, "§b【忘却冰晶】绝对零度冻结！");
            cd = 500;
        } else if (stone == EnigmaticItems.revivalLeaf) {
            cleanseDebuffs(player);
            player.heal(10.0F);
            fertilizeArea(w, (int) Math.floor(player.posX), (int) Math.floor(player.posY), (int) Math.floor(player.posZ), 3);
            w.playSoundAtEntity(player, "enigmaticlegacy:learn", 1.0F, 1.2F);
            EnigmaticNet.sendToast(player, "§a【复苏之叶】万物生机涌动！");
            cd = 500;
        } else if (stone == EnigmaticItems.etheriumCore) {
            data.activeShieldTicks = 200;
            w.playSoundAtEntity(player, "enigmaticlegacy:shield_trigger", 1.0F, 1.0F);
            EnigmaticNet.sendToast(player, "§b【以太核心】以太谐振护盾已展开 (10s)！");
            cd = 600;
        } else if (stone == EnigmaticItems.illusionLantern) {
            player.addPotionEffect(new PotionEffect(Potion.invisibility.id, 160, 0));
            player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 160, 1));
            List<EntityMob> mobs = w.getEntitiesWithinAABB(EntityMob.class, player.boundingBox.expand(8.0D, 4.0D, 8.0D));
            for (EntityMob m : mobs) {
                m.setAttackTarget(null);
                m.addPotionEffect(new PotionEffect(Potion.blindness.id, 120, 0));
                m.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 120, 2));
            }
            w.playSoundAtEntity(player, "enigmaticlegacy:hhoff", 0.9F, 1.3F);
            EnigmaticNet.sendToast(player, "§d【虚幻冥灯】幻影迷雾已生效！");
            cd = 500;
        }

        data.spellstoneMaxCooldown = cd;
        data.spellstoneCooldown = cd;
        EnigmaticNet.syncToClient(player);
    }

    // ==================== QUICK INTERACTION KEY (KEY O) ====================
    public static void triggerQuickActionKey(EntityPlayer player, boolean sneaking) {
        if (player == null || player.worldObj.isRemote) return;
        if (sneaking) {
            ItemStack xpSc = BaublesBridge.getEquipped(player, EnigmaticItems.cursedXpScroll);
            if (xpSc == null) xpSc = BaublesBridge.getEquipped(player, EnigmaticItems.xpScroll);
            if (xpSc != null) {
                cycleXpScrollMode(player, xpSc);
                return;
            }
        }
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.enderRing)
                || BaublesBridge.hasEquipped(player, EnigmaticItems.cursedRing)
                || BaublesBridge.hasEquipped(player, EnigmaticItems.blessRing)) {
            player.displayGUIChestForMinecart(player.getInventoryEnderChest());
            player.worldObj.playSoundAtEntity(player, "random.chestopen", 0.6F, 1.0F);
        } else {
            EnigmaticNet.sendToast(player, "§7需佩戴【末影之戒】、【七咒之戒】或【救赎之戒】方可开启随身末影箱");
        }
    }

    public static void cycleXpScrollMode(EntityPlayer player, ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        int next = (tag.getInteger("XPMode") + 1) % 3;
        tag.setInteger("XPMode", next);
        int stored = tag.getInteger("StoredXP");
        String label = next == 1 ? "§a吸收经验" : (next == 2 ? "§b提取经验" : "§7已关闭");
        player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:learn", 0.7F, 1.2F);
        EnigmaticNet.sendToast(player, "§e智慧卷轴模式: " + label + " §f(已存: " + stored + ")");
    }

    // ==================== INCOMING & OUTGOING DAMAGE HOOKS ====================
    public static boolean onPlayerAttackedPre(EntityPlayer player, Damage damage) {
        if (player == null || damage == null || player.worldObj.isRemote) return false;
        DamageSource src = damage.getSource();
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);

        if (BaublesBridge.hasEquipped(player, EnigmaticItems.enigmaticItem)) {
            damage.setNil();
            return true;
        }
        if (damage.isFallDamage() && (BaublesBridge.hasEquipped(player, EnigmaticItems.angelBlessing)
                || BaublesBridge.hasEquipped(player, EnigmaticItems.heavenScroll))) {
            damage.setNil();
            return true;
        }
        if ((damage.isFireDamage() || damage.isLavaDamage())
                && (BaublesBridge.hasEquipped(player, EnigmaticItems.blazingCore)
                    || BaublesBridge.hasEquipped(player, EnigmaticItems.scorchedCharm))) {
            damage.setNil();
            player.extinguish();
            return true;
        }
        if (src == DamageSource.divine_lightning && BaublesBridge.hasEquipped(player, EnigmaticItems.thunderScroll)) {
            damage.setNil();
            return true;
        }
        if ((src == DamageSource.inWall || src == DamageSource.outOfWorld)
                && BaublesBridge.hasEquipped(player, EnigmaticItems.voidPearl) && player.posY > -20.0D) {
            damage.setNil();
            return true;
        }

        boolean ethShield = (hasFullEtheriumArmor(player) && player.getHealth() <= player.getMaxHealth() * 0.55F)
                || data.activeShieldTicks > 0;
        if (src != null && src.isProjectile()) {
            if (ethShield || (BaublesBridge.hasEquipped(player, EnigmaticItems.angelBlessing) && RAND.nextFloat() < 0.35F)) {
                player.worldObj.playSoundAtEntity(player, ethShield ? "enigmaticlegacy:shield_hit" : "enigmaticlegacy:deflect", 0.9F, 1.1F);
                damage.setNil();
                return true;
            }
        }

        if (isCursed(player)) {
            boolean hasPromise = BaublesBridge.hasEquipped(player, EnigmaticItems.earthPromise);
            damage.scaleAmount(hasPromise ? 1.35F : 2.0F);
        } else if (isRedeemed(player)) {
            damage.scaleAmount(0.80F);
        }

        if (ethShield) {
            damage.scaleAmount(data.activeShieldTicks > 0 ? 0.40F : 0.50F);
        }
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.golemHeart) && src != null && src.isMelee()) {
            damage.scaleAmount(0.80F);
        }
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.forgottenIce) && src != null && (src.isProjectile() || damage.isArrowDamage())) {
            damage.scaleAmount(0.70F);
        }
        if (damage.hasMagicAspect()) {
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.eyeOfNebula)) damage.scaleAmount(0.70F);
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.quartzRing)) damage.scaleAmount(0.75F);
        }

        // ---- Restored Canonical Spellstone Negative Effects / Vulnerabilities ----
        // 1. Golem Heart (魔像之心): 2.0x Magic damage taken
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.golemHeart)
                && (damage.hasMagicAspect() || src == DamageSource.wither)) {
            damage.scaleAmount(2.0F);
        }
        // 2. Blazing Core (烈焰之核): 2.0x damage from aquatic creatures, drowning, or attacks while in water
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.blazingCore)) {
            Entity atk = src != null ? src.getResponsibleEntity() : null;
            String atkCls = atk != null ? atk.getClass().getSimpleName() : "";
            if (damage.isDrowning() || player.isInWater()
                    || atkCls.contains("WaterElemental") || atkCls.contains("Squid")) {
                damage.scaleAmount(2.0F);
            }
        }
        // 3. Ocean Stone (海洋意志): 2.0x Fire & Lava damage taken
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.oceanStone)
                && (damage.isFireDamage() || damage.isLavaDamage())) {
            damage.scaleAmount(2.0F);
        }
        // 4. Angel's Blessing (天使之祝): 2.0x Wither & Void damage taken
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.angelBlessing)
                && (src == DamageSource.wither || src == DamageSource.outOfWorld)) {
            damage.scaleAmount(2.0F);
        }
        // 5. Eye of the Nebula (星云之眼): 2.0x all damage taken while in water
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.eyeOfNebula) && player.isInWater()) {
            damage.scaleAmount(2.0F);
        }
        // 6. Lost Engine (失落引擎): 2.5x Magic damage taken, and Lightning damage is lethal (+24 & 3.0x)
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.lostEngine)) {
            if (damage.hasMagicAspect() || src == DamageSource.wither) {
                damage.scaleAmount(2.5F);
            }
            if (src == DamageSource.divine_lightning) {
                damage.addAmount(24.0F);
                damage.scaleAmount(3.0F);
            }
        }
        // 7. Forgotten Ice Crystal (忘却冰晶): 2.5x Fire & Lava damage taken, 1.6x Fall damage taken
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.forgottenIce)) {
            if (damage.isFireDamage() || damage.isLavaDamage()) {
                damage.scaleAmount(2.5F);
            } else if (damage.isFallDamage()) {
                damage.scaleAmount(1.6F);
            }
        }
        // 8. Revival Leaf (复苏之叶): 2.0x Fire & Lava damage taken, 1.5x Projectile/Arrow damage taken
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.revivalLeaf)) {
            if (damage.isFireDamage() || damage.isLavaDamage()) {
                damage.scaleAmount(2.0F);
            } else if (src != null && (src.isProjectile() || damage.isArrowDamage())) {
                damage.scaleAmount(1.5F);
            }
        }
        if (damage.isExplosion() && hasAmuletColor(player, 3)) {
            damage.scaleAmount(0.65F);
        }
        ItemStack held = player.getHeldItemStack();
        if (held != null && held.itemID == EnigmaticItems.infernalShield.itemID && isCursedOrRedeemed(player)) {
            damage.scaleAmount(player.isUsingItem() ? 0.25F : 0.65F);
            Entity attacker = src != null ? src.getResponsibleEntity() : null;
            if (attacker instanceof EntityLivingBase && attacker != player) {
                attacker.setFire(6);
                ((EntityLivingBase) attacker).attackEntityFrom(new Damage(EnigmaticDamageSource.spellArcane(player), 6.0F));
            }
        }
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.forgottenIce) && src != null) {
            Entity attacker = src.getResponsibleEntity();
            if (attacker instanceof EntityLivingBase && attacker != player) {
                ((EntityLivingBase) attacker).addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, 2));
            }
        }

        boolean primeCube = BaublesBridge.hasEquipped(player, EnigmaticItems.primevalCube) && data.isWorthy(player);
        boolean normCube = BaublesBridge.hasEquipped(player, EnigmaticItems.theCube) && data.isWorthy(player);
        if (primeCube || normCube) {
            float cap = primeCube ? 18.0F : 25.0F;
            if (damage.getAmount() > cap) {
                float excess = damage.getAmount() - cap;
                damage.setAmount(cap);
                Entity attacker = src != null ? src.getResponsibleEntity() : null;
                if (attacker instanceof EntityLivingBase && attacker != player) {
                    ((EntityLivingBase) attacker).attackEntityFrom(new Damage(EnigmaticDamageSource.trueJudgment(player), Math.min(40.0F, excess * 0.6F)));
                }
            }
        }

        if (BaublesBridge.hasEquipped(player, EnigmaticItems.earthPromise)
                && data.earthPromiseCooldown <= 0
                && damage.getAmount() >= player.getMaxHealth() * 0.40F) {
            data.earthPromiseCooldown = 1200;
            damage.setNil();
            player.addPotionEffect(new PotionEffect(Potion.resistance.id, 80, 2));
            player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:shield_trigger", 1.0F, 1.1F);
            EnigmaticNet.sendToast(player, "§a【地灵之诺】大地护盾为你抵挡了致命重击！");
            return true;
        }

        if (damage.getAmount() >= player.getHealth()) {
            if (isCursed(player) && consumeInventoryItem(player, EnigmaticItems.blessStone)) {
                BaublesBridge.replaceEquippedItem(player, EnigmaticItems.cursedRing, new ItemStack(EnigmaticItems.blessRing, 1));
                damage.setNil();
                player.setHealth(player.getMaxHealth());
                cleanseDebuffs(player);
                player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 200, 2));
                player.addPotionEffect(new PotionEffect(Potion.resistance.id, 200, 2));
                player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:hhon", 1.0F, 1.4F);
                EnigmaticNet.sendToast(player, "§e★ 神圣之石破碎涤罪：【七咒之戒】已升华为【救赎之戒】！");
                EnigmaticNet.syncToClient(player);
                return true;
            }
            if (isCursedOrRedeemed(player) && consumeInventoryItem(player, EnigmaticItems.totemOfMalice)) {
                damage.setNil();
                player.setHealth(Math.max(8.0F, player.getMaxHealth() * 0.5F));
                cleanseDebuffs(player);
                player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 160, 2));
                player.addPotionEffect(new PotionEffect(Potion.resistance.id, 120, 2));
                @SuppressWarnings("unchecked")
                List<EntityLivingBase> foes = player.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, player.boundingBox.expand(6.0D, 3.0D, 6.0D));
                for (EntityLivingBase f : foes) {
                    if (f != player && !(f instanceof EntityTameable)) {
                        f.attackEntityFrom(new Damage(EnigmaticDamageSource.trueJudgment(player), 18.0F));
                    }
                }
                player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:shield_trigger", 1.0F, 0.85F);
                EnigmaticNet.sendToast(player, "§5【恶意图腾】抵死复苏并反噬周围敌群！");
                return true;
            }
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.escapeScroll)) {
                BaublesBridge.replaceEquippedItem(player, EnigmaticItems.escapeScroll, null);
                damage.setNil();
                player.setHealth(Math.max(6.0F, player.getMaxHealth() * 0.5F));
                teleportToHomeOrAnchor(player);
                EnigmaticNet.sendToast(player, "§b【死后召回卷轴】已将你从鬼门关折跃归乡！");
                return true;
            }
            if (held != null && held.itemID == EnigmaticItems.theInfinitum.itemID && data.isWorthy(player) && RAND.nextFloat() < 0.85F) {
                damage.setNil();
                player.setHealth(Math.max(4.0F, player.getMaxHealth() * 0.35F));
                player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:deflect", 1.0F, 0.8F);
                EnigmaticNet.sendToast(player, "§5【无止之言】逆转了你的宿命陨落！");
                return true;
            }
        }
        return false;
    }

    public static boolean onEntityAttackedByPlayer(EntityLivingBase target, Damage damage, EntityPlayer attacker) {
        if (target == null || damage == null || attacker == null || target.worldObj.isRemote) return false;
        if ((target instanceof EntityTameable && ((EntityTameable) target).isTamed())
                && (hasInventoryItem(attacker, EnigmaticItems.animalGuidebook)
                    || hasInventoryItem(attacker, EnigmaticItems.odeToLiving))) {
            damage.setNil();
            return true;
        }

        EnigmaticPlayerData data = EnigmaticPlayerData.get(attacker);
        boolean cursed = isCursed(attacker);
        boolean redeemed = isRedeemed(attacker);
        boolean worthy = data.isWorthy(attacker);
        float mult = 1.0F;
        float flatBonus = 0.0F;

        ItemStack heldCheck = attacker.getHeldItemStack();
        boolean bypassCurse4 = heldCheck != null && (heldCheck.itemID == EnigmaticItems.theTwist.itemID
                || heldCheck.itemID == EnigmaticItems.theInfinitum.itemID
                || heldCheck.itemID == EnigmaticItems.theBless.itemID
                || heldCheck.itemID == EnigmaticItems.eldritchPan.itemID);
        if (cursed && !bypassCurse4 && !(target instanceof EntityEnderman)) {
            mult *= BaublesBridge.hasEquipped(attacker, EnigmaticItems.violenceScroll) ? 0.925F : 0.85F;
        }
        if (hasAmuletColor(attacker, 0)) flatBonus += 3.0F;
        if (BaublesBridge.hasEquipped(attacker, EnigmaticItems.adventureCharm)) mult *= 1.15F;
        if (BaublesBridge.hasEquipped(attacker, EnigmaticItems.primevalCube) && worthy) mult *= 1.25F;
        if (BaublesBridge.hasEquipped(attacker, EnigmaticItems.eldritchAmulet) && worthy && target instanceof EntityMob) mult *= 1.25F;
        if (BaublesBridge.hasEquipped(attacker, EnigmaticItems.monsterCharm) && target instanceof EntityMob) mult *= 1.25F;
        if (hasInventoryItem(attacker, EnigmaticItems.hunterGuidebook)) mult *= 1.15F;
        if (hasInventoryItem(attacker, EnigmaticItems.sanguinaryHandbook) && (cursed || redeemed)) mult *= 1.20F;

        ItemStack heldForBook = attacker.getHeldItemStack();
        if (AntiqueBagHelper.hasBookInActiveBag(attacker, EnigmaticItems.theAcknowledgment)) {
            target.setFire(2);
        }
        if ((cursed || redeemed) && AntiqueBagHelper.hasBookInActiveBag(attacker, EnigmaticItems.theTwist)
                && (heldForBook == null || heldForBook.itemID != EnigmaticItems.theTwist.itemID)
                && target.getMaxHealth() >= 40.0F) {
            mult *= 1.20F;
        }
        if (worthy && AntiqueBagHelper.hasBookInActiveBag(attacker, EnigmaticItems.theInfinitum)
                && (heldForBook == null || heldForBook.itemID != EnigmaticItems.theInfinitum.itemID)) {
            mult *= 1.15F;
        }
        if ((cursed || redeemed) && AntiqueBagHelper.hasBookInActiveBag(attacker, EnigmaticItems.theBless)
                && (heldForBook == null || heldForBook.itemID != EnigmaticItems.theBless.itemID)) {
            if (target.isBurning()) mult *= 1.15F;
            attacker.heal(1.0F);
        }

        if (data.nebulaAmbushTicks > 0) {
            mult *= 1.75F;
            data.nebulaAmbushTicks = 0;
        }
        if (cursed || redeemed) {
            float missingFrac = Math.max(0.0F, 1.0F - (attacker.getHealth() / Math.max(1.0F, attacker.getMaxHealth())));
            if (BaublesBridge.hasEquipped(attacker, EnigmaticItems.berserkCharm)) {
                mult *= (1.0F + missingFrac * 0.80F);
            }
            if (BaublesBridge.hasEquipped(attacker, EnigmaticItems.despairInsignia)) {
                mult *= (1.0F + missingFrac * 0.60F);
            }
            if (BaublesBridge.hasEquipped(attacker, EnigmaticItems.cursedScroll)) {
                mult *= (1.0F + countCursedRelics(attacker) * 0.06F);
            }
            ItemStack cxp = BaublesBridge.getEquipped(attacker, EnigmaticItems.cursedXpScroll);
            if (cxp != null && cxp.getTagCompound() != null) {
                int sxp = cxp.getTagCompound().getInteger("StoredXP");
                mult *= (1.0F + Math.min(0.40F, (sxp / 1000) * 0.02F));
            }
            if (BaublesBridge.hasEquipped(attacker, EnigmaticItems.hellBladeCharm)) {
                flatBonus += 3.5F;
                target.setFire(5);
            }
            if (BaublesBridge.hasEquipped(attacker, EnigmaticItems.violenceScroll)
                    && target.getHealth() < target.getMaxHealth() * 0.85F) {
                mult *= 1.35F;
            }
            if (BaublesBridge.hasEquipped(attacker, EnigmaticItems.nightScroll) && !attacker.worldObj.isDaytime()) {
                mult *= 1.30F;
            }
        }
        if (BaublesBridge.hasEquipped(attacker, EnigmaticItems.cosmicScroll) && !attacker.worldObj.isDaytime()) {
            mult *= 1.25F;
        }
        if (BaublesBridge.hasEquipped(attacker, EnigmaticItems.forgottenIce) && target.isPotionActive(Potion.moveSlowdown)) {
            mult *= 1.25F;
        }
        if (damage.isArrowDamage() && BaublesBridge.hasEquipped(attacker, EnigmaticItems.hunterScroll)) {
            mult *= 1.30F;
        }
        if (BaublesBridge.hasEquipped(attacker, EnigmaticItems.desolationRing) && (cursed || redeemed)) {
            mult *= 1.20F;
        }

        ItemStack held = attacker.getHeldItemStack();
        if (held != null && held.getItem() instanceof ItemEnigmaticWeapon) {
            ItemEnigmaticWeapon wp = (ItemEnigmaticWeapon) held.getItem();
            if ((wp.worthyOnly && !worthy) || (wp.cursedOnly && !(cursed || redeemed))) {
                attacker.worldObj.playSoundAtEntity(attacker, "enigmaticlegacy:sword_hit_reject", 0.8F, 1.0F);
                damage.scaleAmount(0.25F);
                return false;
            }
            if ("ender_slayer".equals(wp.weaponKey)) {
                if (target instanceof EntityEnderman) {
                    blockEndermanTeleport((EntityEnderman) target, 400); // 20s Enderman teleport suppression!
                } else if (target instanceof EntityPlayer) {
                    EnigmaticPlayerData td = EnigmaticPlayerData.get((EntityPlayer) target);
                    td.spellstoneCooldown = Math.max(td.spellstoneCooldown, 400);
                }
            }
            if ("ender_slayer".equals(wp.weaponKey)
                    && (target instanceof EntityEnderman || target.getClass().getSimpleName().contains("Dragon"))) {
                mult *= 2.5F;
            } else if ("forbidden_axe".equals(wp.weaponKey) && target.getHealth() <= target.getMaxHealth() * 0.40F) {
                mult *= 1.75F;
            } else if ("the_judgement".equals(wp.weaponKey) && target.getHealth() >= target.getMaxHealth() * 0.95F) {
                mult *= 1.50F;
            } else if ("the_twist".equals(wp.weaponKey) && target.getMaxHealth() >= 40.0F) {
                mult *= 1.80F;
            } else if ("eldritch_pan".equals(wp.weaponKey) && held.getTagCompound() != null) {
                flatBonus += Math.min(10.0F, held.getTagCompound().getInteger("PanKills") * 0.5F);
            }
        }

        if (flatBonus > 0.0F) damage.addAmount(flatBonus);
        if (mult != 1.0F) damage.scaleAmount(mult);

        if (BaublesBridge.hasEquipped(attacker, EnigmaticItems.thunderScroll) && RAND.nextFloat() < 0.25F) {
            attacker.worldObj.addWeatherEffect(new EntityLightningBolt(attacker.worldObj, target.posX, target.posY, target.posZ));
        }
        if (hasAmuletColor(attacker, 5)
                || (hasInventoryItem(attacker, EnigmaticItems.sanguinaryHandbook) && (cursed || redeemed))
                || (worthy && AntiqueBagHelper.hasBookInActiveBag(attacker, EnigmaticItems.theInfinitum))) {
            attacker.heal(Math.min(4.0F, damage.getAmount() * 0.15F));
        }
        return false;
    }

    public static void onEnigmaticWeaponHit(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker, ItemEnigmaticWeapon wp) {
        if (target == null || attacker == null || target.worldObj.isRemote) return;
        EntityPlayer ep = attacker instanceof EntityPlayer ? (EntityPlayer) attacker : null;
        if (ep != null) {
            if ((wp.worthyOnly && !EnigmaticPlayerData.get(ep).isWorthy(ep))
                    || (wp.cursedOnly && !isCursedOrRedeemed(ep))) {
                return;
            }
        }

        if ("the_acknowledgment".equals(wp.weaponKey)) {
            if (!ItemEnigmaticWeapon.isStarterGuideWornOut(stack)) {
                target.setFire(2);
            }

        } else if ("eldritch_pan".equals(wp.weaponKey)) {
            target.worldObj.playSoundAtEntity(target, "enigmaticlegacy:pan_clang", 1.0F, 0.95F + RAND.nextFloat() * 0.15F);
            if (ep != null) {
                ep.getFoodStats().addSatiation(2);
                ep.getFoodStats().addNutrition(1);
            }
            if (target.getHealth() <= 0.0F || target.isDead) {
                incrPanKill(stack);
            }
        } else if ("the_infinitum".equals(wp.weaponKey)) {
            target.addPotionEffect(new PotionEffect(Potion.wither.id, 120, 2));
            target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 120, 1));
            attacker.heal(2.5F);
        } else if ("the_bless".equals(wp.weaponKey)) {
            target.setFire(5);
            attacker.heal(2.0F);
        } else if ("evil_dagger".equals(wp.weaponKey)) {
            target.addPotionEffect(new PotionEffect(Potion.wither.id, 100, 1));
            target.attackEntityFrom(new Damage(EnigmaticDamageSource.trueJudgment(attacker), 5.0F));
        } else if ("disaster_sword".equals(wp.weaponKey)) {
            @SuppressWarnings("unchecked")
            List<EntityLivingBase> near = target.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, target.boundingBox.expand(3.5D, 2.0D, 3.5D));
            for (EntityLivingBase n : near) {
                if (n != attacker && n != target && !(n instanceof EntityTameable)) {
                    n.attackEntityFrom(new Damage(EnigmaticDamageSource.trueJudgment(attacker), 7.5F));
                }
            }
        }
    }

    private static void incrPanKill(ItemStack pan) {
        NBTTagCompound tag = pan.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            pan.setTagCompound(tag);
        }
        tag.setInteger("PanKills", tag.getInteger("PanKills") + 1);
    }

    public static void spawnLoot(EntityLivingBase victim, ItemStack stack, float yOff) {
        if (victim == null || stack == null || victim.worldObj == null) return;
        EntityItem ei = new EntityItem(victim.worldObj, victim.posX, victim.posY + yOff, victim.posZ, stack);
        victim.worldObj.spawnEntityInWorld(ei);
    }

    // ==================== ENTITY DEATH LOOT (EVIL ESSENCE STRICTLY FROM WITHER!) ====================
    public static void onEntityKilled(EntityLivingBase victim, DamageSource source) {
        if (victim == null || victim.worldObj == null || victim.worldObj.isRemote) return;

        Entity resp = source != null ? source.getResponsibleEntity() : null;
        EntityPlayer killer = (resp instanceof EntityPlayer) ? (EntityPlayer) resp : null;
        boolean cursed = killer != null && isCursed(killer);
        boolean redeemed = killer != null && isRedeemed(killer);

        // Evil Essence drops EXCLUSIVELY from killing the Wither (EntityWither)!
        if (org.moddedmite.enigmatic.compat.EnigmaticITFCompat.onLichKilled(victim, killer, cursed, redeemed)) {
            return;
        }
        if (victim instanceof net.minecraft.EntityDragon && killer != null) {
            EnigmaticEyeHelper.onBossKilled(killer, true);
        }
        if (victim instanceof EntityWither) {
            if (killer != null) {
                EnigmaticEyeHelper.onBossKilled(killer, false);
            }
            int count = 3 + RAND.nextInt(2) + ((cursed || redeemed) ? 2 : 0);
            spawnLoot(victim, new ItemStack(EnigmaticItems.evilEssence, count), 0.35F);
            if (cursed || redeemed) {
                spawnLoot(victim, new ItemStack(EnigmaticItems.witheredTome, 1), 0.35F);
                spawnLoot(victim, new ItemStack(EnigmaticItems.ichorDroplet, 2), 0.35F);
            }
            return;
        }

        if (killer == null) return;
        World w = victim.worldObj;

        ItemStack held = killer.getHeldItemStack();
        if (held != null) {
            if (held.itemID == EnigmaticItems.eldritchPan.itemID) {
                incrPanKill(held);
            } else if (held.itemID == EnigmaticItems.forbiddenAxe.itemID) {
                int skullMeta = -1;
                String cls = victim.getClass().getSimpleName();
                if (cls.contains("WitherSkeleton")) skullMeta = 1;
                else if (cls.contains("Skeleton")) skullMeta = 0;
                else if (cls.contains("Zombie")) skullMeta = 2;
                else if (cls.contains("Creeper")) skullMeta = 4;
                if (skullMeta >= 0) {
                    spawnLoot(victim, new ItemStack(Item.skull, 1, skullMeta), 0.2F);
                }
            }
        }

        if (cursed || redeemed) {
            w.spawnEntityInWorld(new EntityXPOrb(w, victim.posX, victim.posY + 0.5D, victim.posZ, 6));
            String cls = victim.getClass().getSimpleName();
            if (cls.contains("Dragon")) {
                spawnLoot(victim, new ItemStack(EnigmaticItems.abyssalHeart, 1), 0.3F);
                spawnLoot(victim, new ItemStack(EnigmaticItems.astralDust, 4), 0.3F);
                spawnLoot(victim, new ItemStack(EnigmaticItems.cosmicHeart, 1), 0.3F);
            } else if (victim instanceof EntityMob) {
                float luckMult = BaublesBridge.hasEquipped(killer, EnigmaticItems.goldenRing) ? 1.5F : 1.0F;
                if (RAND.nextFloat() < 0.08F * luckMult) {
                    spawnLoot(victim, new ItemStack(EnigmaticItems.soulDust, 1), 0.2F);
                }
                if (RAND.nextFloat() < 0.03F * luckMult) {
                    spawnLoot(victim, new ItemStack(EnigmaticItems.antiqueBag, 1), 0.2F);
                }
                if (w.provider.dimensionId == -1 && RAND.nextFloat() < 0.05F * luckMult) {
                    spawnLoot(victim, new ItemStack(EnigmaticItems.ichorDroplet, 1), 0.2F);
                }
                if (w.provider.dimensionId == -1 && EnigmaticItems.corruptedTome != null && RAND.nextFloat() < 0.04F * luckMult) {
                    spawnLoot(victim, new ItemStack(EnigmaticItems.corruptedTome, 1), 0.2F);
                }
            }
        }
        if ((BaublesBridge.hasEquipped(killer, EnigmaticItems.avariceRing)
                || BaublesBridge.hasEquipped(killer, EnigmaticItems.avariceScroll))
                && victim instanceof EntityMob && RAND.nextFloat() < 0.22F) {
            spawnLoot(victim, new ItemStack(RAND.nextBoolean() ? Item.goldNugget : Item.shardEmerald, 1 + RAND.nextInt(2)), 0.2F);
        }
    }

    public static void onPlayerDeathPre(EntityPlayer player) {
        if (player == null || player.worldObj.isRemote) return;
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        if (data.lastDeathHandledTick == player.ticksExisted) return;
        data.lastDeathHandledTick = player.ticksExisted;
        data.lastDeathX = (int) Math.floor(player.posX);
        data.lastDeathY = (int) Math.floor(player.posY);
        data.lastDeathZ = (int) Math.floor(player.posZ);
        data.lastDeathDim = player.worldObj.provider.dimensionId;

        if (isCursed(player) && data.lostSoulCrystals < 7) {
            data.lostSoulCrystals++;
            EntityItem crystal = new EntityItem(player.worldObj, player.posX, Math.max(2.0D, player.posY + 0.5D), player.posZ,
                    new ItemStack(EnigmaticItems.soulCrystal, 1));
            player.worldObj.spawnEntityInWorld(crystal);
        }

        boolean keepAll = BaublesBridge.hasEquipped(player, EnigmaticItems.enigmaticAmulet)
                || BaublesBridge.hasEquipped(player, EnigmaticItems.ascensionAmulet)
                || (BaublesBridge.hasEquipped(player, EnigmaticItems.eldritchAmulet) && data.isWorthy(player));

        if (keepAll) {
            data.savedMainInv = new ItemStack[player.inventory.mainInventory.length];
            for (int i = 0; i < player.inventory.mainInventory.length; i++) {
                if (player.inventory.mainInventory[i] != null) {
                    data.savedMainInv[i] = player.inventory.mainInventory[i].copy();
                    player.inventory.mainInventory[i] = null;
                }
            }
            data.savedArmorInv = new ItemStack[player.inventory.armorInventory.length];
            for (int i = 0; i < player.inventory.armorInventory.length; i++) {
                if (player.inventory.armorInventory[i] != null) {
                    data.savedArmorInv[i] = player.inventory.armorInventory[i].copy();
                    player.inventory.armorInventory[i] = null;
                }
            }
            IInventory bInv = BaublesBridge.getBaublesInventory(player);
            if (bInv != null) {
                data.savedBaublesInv = new ItemStack[bInv.getSizeInventory()];
                for (int i = 0; i < bInv.getSizeInventory(); i++) {
                    ItemStack st = bInv.getStackInSlot(i);
                    if (st != null) {
                        data.savedBaublesInv[i] = st.copy();
                        bInv.setInventorySlotContents(i, null);
                    }
                }
            }
        } else {
            // Soulbound: always preserve Inscrutable Eye (莫测之眼) across death so it never vanishes!
            IInventory bInv = BaublesBridge.getBaublesInventory(player);
            if (bInv != null && EnigmaticItems.enigmaticEyeActive != null) {
                for (int i = 0; i < bInv.getSizeInventory(); i++) {
                    ItemStack st = bInv.getStackInSlot(i);
                    if (st != null && st.itemID == EnigmaticItems.enigmaticEyeActive.itemID) {
                        if (data.savedBaublesInv == null) {
                            data.savedBaublesInv = new ItemStack[bInv.getSizeInventory()];
                        }
                        data.savedBaublesInv[i] = st.copy();
                        bInv.setInventorySlotContents(i, null);
                        data.eyeAwakened = true;
                    }
                }
            }
        }
        if (EnigmaticItems.enigmaticEyeActive != null && BaublesBridge.hasEquipped(player, EnigmaticItems.enigmaticEyeActive)) {
            data.eyeAwakened = true;
        }
    }

    // ==================== MINING SPEED (+30% FOR MINING CHARM), FORTUNE & REACH ====================
    public static float getMiningSpeedMultiplier(EntityPlayer player) {
        if (player == null) return 1.0F;
        float mult = 1.0F;
        // 猎宝者护符 (mining_charm): +30% mining speed!
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.miningCharm)) mult *= 1.30F;
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.etheriumCore)) mult *= 1.20F;
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.adventureCharm)) mult *= 1.15F;
        if (isCursedOrRedeemed(player)) {
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.cursedScroll)) {
                mult *= (1.0F + countCursedRelics(player) * 0.06F);
            }
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.despairInsignia)) {
                float miss = Math.max(0.0F, 1.0F - (player.getHealth() / Math.max(1.0F, player.getMaxHealth())));
                mult *= (1.0F + miss * 0.60F);
            }
            ItemStack cxp = BaublesBridge.getEquipped(player, EnigmaticItems.cursedXpScroll);
            if (cxp != null && cxp.getTagCompound() != null) {
                int sxp = cxp.getTagCompound().getInteger("StoredXP");
                mult *= (1.0F + Math.min(0.40F, (sxp / 1000) * 0.02F));
            }
        }
        return mult;
    }

    public static float getExtraReachBonus(EntityPlayer player) {
        if (player == null) return 0.0F;
        float bonus = BaublesBridge.hasEquipped(player, EnigmaticItems.miningCharm) ? 1.0F : 0.0F;
        if (EnigmaticItems.enigmaticEyeActive != null && BaublesBridge.hasEquipped(player, EnigmaticItems.enigmaticEyeActive)) {
            bonus += 0.25F;
        }
        return bonus;
    }

    public static int getExtraFortuneBonus(EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) return 0;
        EntityPlayer player = (EntityPlayer) entity;
        int bonus = 0;
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.miningCharm)) bonus += 1;
        if (isCursedOrRedeemed(player)) {
            bonus += 1;
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.avariceScroll)) bonus += 1;
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.avariceRing)) bonus += 1;
            if (BaublesBridge.hasEquipped(player, EnigmaticItems.earthPromise)) bonus += 1;
        }
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.theCube)
                && EnigmaticPlayerData.get(player).isWorthy(player)) {
            bonus += 1;
        }
        return bonus;
    }

    public static int getExtraLootingBonus(EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) return 0;
        EntityPlayer player = (EntityPlayer) entity;
        int bonus = 0;
        if (isCursedOrRedeemed(player)) bonus += 1;
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.monsterCharm)) bonus += 1;
        return bonus;
    }

    public static int getExtraFishingLuckBonus(EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) return 0;
        EntityPlayer player = (EntityPlayer) entity;
        int bonus = 0;
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.goldenRing)) bonus += 1;
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.cosmicScroll)) bonus += 1;
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.quartzRing)) bonus += 1;
        return bonus;
    }

    public static float modifyArmorProtection(EntityPlayer player, float baseProt) {
        if (player == null) return baseProt;
        float prot = baseProt;
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.golemHeart)) {
            boolean unarmored = true;
            for (int i = 0; i < 4; i++) {
                if (player.inventory.armorInventory[i] != null) { unarmored = false; break; }
            }
            prot += unarmored ? 8.0F : 4.0F;
        }
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.etheriumCore)) prot += 4.0F;
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.earthPromise) && isCursedOrRedeemed(player)) prot += 2.0F;
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.quartzRing)) prot += 1.0F;
        ItemStack el = EnigmaticElytraBridge.findActiveElytra(player);
        if (el != null && el.itemID == EnigmaticItems.chaosElytra.itemID && EnigmaticPlayerData.get(player).isWorthy(player)) {
            prot += 3.0F;
        }
        if (isCursed(player)) {
            prot *= 0.70F; // Third Curse: -30% armor effectiveness
        }
        if (BaublesBridge.hasEquipped(player, EnigmaticItems.hellBladeCharm) && isCursedOrRedeemed(player)) {
            prot *= 0.50F;
        }
        return Math.max(0.0F, prot);
    }

    public static float adjustHealthLimit(EntityPlayer player, float baseLimit) {
        if (player == null) return baseLimit;
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        float limit = baseLimit;
        if (data.lostSoulCrystals > 0) {
            limit *= Math.max(0.30F, 1.0F - data.lostSoulCrystals * 0.10F);
        }
        return Math.max(6.0F, limit);
    }

    // ==================== WEAPON / FOOD / UTILITY RIGHT-CLICK ACTIONS ====================
    public static boolean performEtheriumBackstepSlash(EntityPlayer player) {
        if (player == null) return false;
        if (!player.worldObj.isRemote) {
            @SuppressWarnings("unchecked")
            List<EntityLivingBase> foes = player.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, player.boundingBox.expand(4.0D, 2.0D, 4.0D));
            for (EntityLivingBase f : foes) {
                if (f != player && !(f instanceof EntityTameable)) {
                    f.attackEntityFrom(new Damage(DamageSource.causePlayerDamage(player), 12.0F));
                }
            }
            player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:deflect", 0.9F, 1.2F);
        }
        float yaw = player.rotationYaw * ((float) Math.PI / 180.0F);
        player.motionX = Math.sin(yaw) * 0.95D;
        player.motionY = 0.34D;
        player.motionZ = -Math.cos(yaw) * 0.95D;
        player.velocityChanged = true;
        return true;
    }

    public static void fireDragonBreathVolley(EntityPlayer player) {
        EntityLivingBase target = findLookTarget(player, 28.0D);
        if (target != null) {
            target.attackEntityFrom(new Damage(EnigmaticDamageSource.spellArcane(player), 14.0F));
            target.addPotionEffect(new PotionEffect(Potion.wither.id, 80, 1));
            @SuppressWarnings("unchecked")
            List<EntityLivingBase> splash = player.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, target.boundingBox.expand(3.0D, 2.0D, 3.0D));
            for (EntityLivingBase s : splash) {
                if (s != player && s != target && !(s instanceof EntityTameable)) {
                    s.attackEntityFrom(new Damage(EnigmaticDamageSource.spellArcane(player), 8.0F));
                }
            }
        }
    }

    private static final String[] GUIDE_CHAPTERS = {
            "§6【启示之证 · 卷一：七咒与救赎】§f 佩戴七咒之戒解锁诅咒遗物与双倍经验/时运；携带【神圣之石】承受劫难可升华为无负面【救赎之戒】；邪恶精髓由讨伐凋灵获得！",
            "§d【启示之证 · 卷二：额外饰品栏与术石】§f 吃下【天体果实】永久 +1 戒指栏位；佩戴【锻造者的宝石】或【无暇锻造之石】（二者互斥）额外 +1 护符栏位；术石按 [N] 释放主动技！",
            "§b【启示之证 · 卷三：鞘翅滑翔与以太】§f 壮丽鞘翅与混沌之傲可装备于背饰槽或胸甲槽，下落按跳跃键展开 3D 双翼滑翔；以太工具潜行+右键切换 3×3 范围挖掘！",
            "§e【启示之证 · 卷四：禁忌与秘典】§f 禁忌之果永不饥饿（回血 -50%）并解锁不洁圣杯正面祝福；求知之书无损剥离附魔；神化之书令最高附魔突破 +1 级！"
    };

    public static boolean onEnigmaticWeaponRightClick(EntityPlayer player, ItemStack stack, ItemEnigmaticWeapon wp) {
        if (player == null || stack == null) return false;
        if ("the_acknowledgment".equals(wp.weaponKey)) {
            if (!player.worldObj.isRemote) {
                NBTTagCompound tag = stack.getTagCompound();
                if (tag == null) { tag = new NBTTagCompound(); stack.setTagCompound(tag); }
                int page = tag.getInteger("GuidePage") % GUIDE_CHAPTERS.length;
                tag.setInteger("GuidePage", (page + 1) % GUIDE_CHAPTERS.length);
                if (player instanceof ServerPlayer && ((ServerPlayer) player).playerNetServerHandler != null) {
                    ((ServerPlayer) player).playerNetServerHandler.sendChatToPlayer(GUIDE_CHAPTERS[page]);
                }
                player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:learn", 0.8F, 1.1F);
            }
            return true;
        }
        // Active right-click ONLY on extradimensional_scepter, astral_spear, ichor_spear!
        // (Removed active skills from the_bless, the_infinitum, the_twist, disaster_sword per user specs!)
        if ("extradimensional_scepter".equals(wp.weaponKey)
                || "astral_spear".equals(wp.weaponKey)
                || "ichor_spear".equals(wp.weaponKey)) {
            if (!player.worldObj.isRemote) {
                if ("extradimensional_scepter".equals(wp.weaponKey) && player.isSneaking()) {
                    float yaw = player.rotationYaw * ((float) Math.PI / 180.0F);
                    player.setPositionAndUpdate(player.posX - Math.sin(yaw) * 9.0D, player.posY + 0.3D, player.posZ + Math.cos(yaw) * 9.0D);
                    player.worldObj.playSoundAtEntity(player, "mob.endermen.portal", 0.9F, 1.3F);
                    stack.tryDamageItem(player.worldObj, 2, false);
                    return true;
                }
                EntityLivingBase target = findLookTarget(player, 24.0D);
                float dmg = 14.0F;
                if (BaublesBridge.hasEquipped(player, EnigmaticItems.quartzRing)) dmg += 2.5F;
                if ("ichor_spear".equals(wp.weaponKey)) cleanseDebuffs(player);

                if (target != null) {
                    target.attackEntityFrom(new Damage(EnigmaticDamageSource.spellArcane(player), dmg));
                    player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:shield_hit", 0.9F, 1.3F);
                    stack.tryDamageItem(player.worldObj, 1, false);
                } else {
                    player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:deflect", 0.6F, 1.4F);
                }
            }
            return true;
        }
        return false;
    }

    public static void onEnigmaticFoodEaten(ItemStack stack, World world, EntityPlayer player, String key) {
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        if ("forbidden_fruit".equals(key)) {
            data.forbiddenFruitEaten = true;
            world.playSoundAtEntity(player, "enigmaticlegacy:hhon", 1.0F, 0.8F);
            EnigmaticNet.sendToast(player, "§5吞下禁忌之果：从此永不饥饿，生命恢复减少 50%，现可共鸣【不洁圣杯】！");
        } else if ("redemption_potion".equals(key)) {
            data.forbiddenFruitEaten = false;
            if (isCursed(player)) {
                BaublesBridge.replaceEquippedItem(player, EnigmaticItems.cursedRing, null);
                EnigmaticNet.sendToast(player, "§e救赎药水洗净了灵魂：七咒之戒与禁忌之果效果已解除！");
            } else {
                EnigmaticNet.sendToast(player, "§e救赎药水净化了体内的禁忌之果体质！");
            }
            cleanseDebuffs(player);
            world.playSoundAtEntity(player, "enigmaticlegacy:hhoff", 1.0F, 1.1F);
        } else if ("unholy_grail".equals(key)) {
            // Unholy Grail: positive buffs ONLY if wearing Cursed/Redemption Ring AND having eaten Forbidden Fruit!
            if (isCursedOrRedeemed(player) && data.forbiddenFruitEaten) {
                player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 600, 1));
                player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 400, 1));
                player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 600, 1));
                player.addPotionEffect(new PotionEffect(Potion.resistance.id, 600, 0));
                EnigmaticNet.sendToast(player, "§5七咒契约与禁忌体质共鸣，不洁圣杯涌出狂暴力量！");
            } else {
                player.addPotionEffect(new PotionEffect(Potion.poison.id, 200, 1));
                player.addPotionEffect(new PotionEffect(Potion.wither.id, 160, 1));
                player.addPotionEffect(new PotionEffect(Potion.hunger.id, 200, 1));
                player.addPotionEffect(new PotionEffect(Potion.confusion.id, 160, 0));
                EnigmaticNet.sendToast(player, !isCursedOrRedeemed(player)
                        ? "§c未佩戴【七咒之戒】，不洁圣杯的污秽之血反噬了你！"
                        : "§c未吞食【禁忌之果】，不洁圣杯的污秽之血反噬了你！");
            }
        } else if ("astral_fruit".equals(key)) {
            // 天体果实 (Astral Fruit): permanently unlocks +1 Extra Ring Slot!
            if (!data.unlockedExtraRingSlot) {
                data.unlockedExtraRingSlot = true;
                world.playSoundAtEntity(player, "enigmaticlegacy:hhon", 1.0F, 1.35F);
                EnigmaticNet.sendToast(player, "§d★ 天体果实觉醒：已永久增加 +1 额外【戒指栏位】！");
            } else {
                EnigmaticNet.sendToast(player, "§d天体果实滋养了你（额外戒指栏位已处于解锁状态）");
            }
            player.heal(8.0F);
            player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 400, 2));
            player.addPotionEffect(new PotionEffect(Potion.resistance.id, 600, 1));
        } else if ("ichor_bottle".equals(key) || "bless_potion".equals(key)) {
            cleanseDebuffs(player);
            player.heal(20.0F);
            player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 600, 2));
            player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 600, 1));
            player.addPotionEffect(new PotionEffect(Potion.resistance.id, 600, 1));
            player.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 1200, 0));
        } else if ("astral_potion".equals(key)) {
            player.addPotionEffect(new PotionEffect(Potion.digSpeed.id, 1200, 2));
            player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 1200, 1));
            player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 1200, 0));
            player.addPotionEffect(new PotionEffect(Potion.jump.id, 1200, 1));
        } else if ("twisted_potion".equals(key) || "ichor_curse_bottle".equals(key)) {
            player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 800, 2));
            player.addPotionEffect(new PotionEffect(Potion.resistance.id, 800, 1));
        } else if ("ichoroot".equals(key)) {
            player.heal(6.0F);
        }
        EnigmaticNet.syncToClient(player);
    }

    private static void consumeHeldUtilityItem(EntityPlayer player, ItemStack fallbackStack) {
        if (player == null) return;
        if (!player.capabilities.isCreativeMode) {
            if (player.worldObj != null && !player.worldObj.isRemote && player.getHeldItemStack() == fallbackStack) {
                player.convertOneOfHeldItem(null);
            } else if (fallbackStack != null) {
                fallbackStack.stackSize--;
            }
        }
    }

    public static boolean onUtilityItemRightClick(EntityPlayer player, ItemStack stack, ItemEnigmaticRelic item) {
        if (player == null || stack == null) return false;
        World w = player.worldObj;
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);

        if (item == EnigmaticItems.soulCrystal) {
            if (!w.isRemote) {
                if (data.lostSoulCrystals > 0) data.lostSoulCrystals--;
                consumeHeldUtilityItem(player, stack);
                player.heal(10.0F);
                w.playSoundAtEntity(player, "enigmaticlegacy:hhon", 1.0F, 1.3F);
                EnigmaticNet.sendToast(player, "§b灵魂水晶已归位！遗失的生命上限已恢复！");
                EnigmaticNet.syncToClient(player);
            }
            return true;
        }
        if (item == EnigmaticItems.soulCompass) {
            if (!w.isRemote) {
                if (data.lastDeathY >= 0) {
                    EnigmaticNet.sendToast(player, "§b寻路指针指向陨落坐标: (" + data.lastDeathX + ", " + data.lastDeathY + ", " + data.lastDeathZ + ") 维度:" + data.lastDeathDim);
                } else {
                    EnigmaticNet.sendToast(player, "§7寻路指针平静无波（尚无陨落记录）");
                }
            }
            return true;
        }
        if (item == EnigmaticItems.recallPotion || item == EnigmaticItems.twistedMirror) {
            if (item == EnigmaticItems.twistedMirror && !isCursedOrRedeemed(player)) {
                if (!w.isRemote) EnigmaticNet.sendToast(player, "§c唯有七咒或救赎者可使用扭曲魔镜！");
                return true;
            }
            if (!w.isRemote) {
                if (item == EnigmaticItems.recallPotion) consumeHeldUtilityItem(player, stack);
                teleportToHomeOrAnchor(player);
                EnigmaticNet.sendToast(player, "§b时空回溯：已折跃归乡！");
            }
            return true;
        }
        if (item == EnigmaticItems.cursedStone) {
            if (!w.isRemote) {
                // Evil Essence removed from Cursed Stone per user instruction — only destroys Cursed Ring near lava!
                if (isCursed(player) && isNearLava(w, (int) Math.floor(player.posX), (int) Math.floor(player.posY), (int) Math.floor(player.posZ))) {
                    BaublesBridge.replaceEquippedItem(player, EnigmaticItems.cursedRing, null);
                    consumeHeldUtilityItem(player, stack);
                    w.playSoundAtEntity(player, "enigmaticlegacy:hhoff", 1.0F, 0.8F);
                    EnigmaticNet.sendToast(player, "§5邪恶之石引动岩浆焚毁并卸下了七咒之戒！");
                    EnigmaticNet.syncToClient(player);
                } else {
                    EnigmaticNet.sendToast(player, "§7需佩戴七咒之戒并靠近岩浆源方可用邪恶之石焚毁七咒之戒");
                }
            }
            return true;
        }
        if (item == EnigmaticItems.blessStone) {
            if (!w.isRemote) {
                if (isCursed(player)) {
                    BaublesBridge.replaceEquippedItem(player, EnigmaticItems.cursedRing, new ItemStack(EnigmaticItems.blessRing, 1));
                    consumeHeldUtilityItem(player, stack);
                    cleanseDebuffs(player);
                    player.setHealth(player.getMaxHealth());
                    w.playSoundAtEntity(player, "enigmaticlegacy:hhon", 1.0F, 1.4F);
                    EnigmaticNet.sendToast(player, "§e★ 神圣之石共鸣完成：【七咒之戒】已升华为【救赎之戒】！");
                    EnigmaticNet.syncToClient(player);
                } else {
                    EnigmaticNet.sendToast(player, "§e需佩戴【七咒之戒】时使用（或置于背包遭遇致命劫难自动触发）");
                }
            }
            return true;
        }
        if (item == EnigmaticItems.mendingMixture) {
            if (!w.isRemote) {
                ItemStack target = findFirstHotbarMatch(player, stack, 1);
                if (target != null) {
                    target.setItemDamage(0);
                    consumeHeldUtilityItem(player, stack);
                    w.playSoundAtEntity(player, "random.anvil_use", 0.8F, 1.2F);
                    EnigmaticNet.sendToast(player, "§a【修补混合物】已将 " + target.getDisplayName() + " 完全修复！");
                } else {
                    EnigmaticNet.sendToast(player, "§7快捷栏无受损装备（亦可直接在工作台与受损装备无序合成）");
                }
            }
            return true;
        }
        if (item == EnigmaticItems.enchantmentTransposer) {
            if (!w.isRemote) {
                ItemStack target = findFirstHotbarMatch(player, stack, 2);
                if (target != null) {
                    ItemStack book = extractOneEnchantmentInPlace(target);
                    if (book != null) {
                        consumeHeldUtilityItem(player, stack);
                        player.inventory.addItemStackToInventoryOrDropIt(book);
                        w.playSoundAtEntity(player, "enigmaticlegacy:write", 0.9F, 1.1F);
                        EnigmaticNet.sendToast(player, "§b已无损剥离附魔至附魔书，原装备完好保留！");
                    }
                } else {
                    EnigmaticNet.sendToast(player, "§7快捷栏无已附魔装备（亦可在工作台与附魔装备无序合成）");
                }
            }
            return true;
        }
        if (item == EnigmaticItems.blessAmplifier) {
            if (!w.isRemote) {
                ItemStack target = findFirstHotbarMatch(player, stack, 3);
                if (target != null && amplifyHighestEnchantmentInPlace(target)) {
                    consumeHeldUtilityItem(player, stack);
                    w.playSoundAtEntity(player, "enigmaticlegacy:learn", 1.0F, 1.2F);
                    EnigmaticNet.sendToast(player, "§e【神化之书】已令 " + target.getDisplayName() + " 的最高附魔突破 +1 级！");
                } else {
                    EnigmaticNet.sendToast(player, "§7快捷栏无附魔书/附魔装备（亦可在工作台与其无序合成）");
                }
            }
            return true;
        }
        if (item == EnigmaticItems.infinimeal) {
            if (!w.isRemote) {
                fertilizeArea(w, (int) Math.floor(player.posX), (int) Math.floor(player.posY), (int) Math.floor(player.posZ), 2);
                w.playSoundAtEntity(player, "enigmaticlegacy:learn", 0.6F, 1.4F);
            }
            return true;
        }
        if (item == EnigmaticItems.megaSponge) {
            if (!w.isRemote) {
                int px = (int) Math.floor(player.posX);
                int py = (int) Math.floor(player.posY);
                int pz = (int) Math.floor(player.posZ);
                int cleared = 0;
                for (int dx = -3; dx <= 3; dx++) {
                    for (int dy = -3; dy <= 3; dy++) {
                        for (int dz = -3; dz <= 3; dz++) {
                            int bid = w.getBlockId(px + dx, py + dy, pz + dz);
                            if (bid == Block.waterMoving.blockID || bid == Block.waterStill.blockID) {
                                w.setBlockToAir(px + dx, py + dy, pz + dz);
                                cleared++;
                            }
                        }
                    }
                }
                EnigmaticNet.sendToast(player, "§b无内海绵吸干了 " + cleared + " 处水体！");
            }
            return true;
        }
        if (item == EnigmaticItems.voidStone) {
            if (!w.isRemote && player.isSneaking()) {
                int purged = 0;
                for (int i = 0; i < player.inventory.mainInventory.length; i++) {
                    ItemStack s = player.inventory.mainInventory[i];
                    if (s != null && (s.itemID == Block.cobblestone.blockID || s.itemID == Block.dirt.blockID || s.itemID == Block.gravel.blockID)) {
                        purged += s.stackSize;
                        player.inventory.mainInventory[i] = null;
                    }
                }
                w.playSoundAtEntity(player, "enigmaticlegacy:hhoff", 0.7F, 1.2F);
                EnigmaticNet.sendToast(player, "§5湮灭心石已湮灭背包内 " + purged + " 个碎石泥土杂物");
            }
            return true;
        }
        if (item == EnigmaticItems.extradimensionalEye) {
            if (!w.isRemote) {
                NBTTagCompound tag = stack.getTagCompound();
                if (tag == null) { tag = new NBTTagCompound(); stack.setTagCompound(tag); }
                if (player.isSneaking() || !tag.hasKey("BoundY")) {
                    tag.setInteger("BoundX", (int) Math.floor(player.posX));
                    tag.setInteger("BoundY", (int) Math.floor(player.posY));
                    tag.setInteger("BoundZ", (int) Math.floor(player.posZ));
                    tag.setInteger("BoundDim", w.provider.dimensionId);
                    w.playSoundAtEntity(player, "enigmaticlegacy:learn", 0.8F, 1.3F);
                    EnigmaticNet.sendToast(player, "§d超维之眼已铭刻当前空间坐标！");
                } else if (tag.getInteger("BoundDim") == w.provider.dimensionId) {
                    player.setPositionAndUpdate(tag.getInteger("BoundX") + 0.5D, tag.getInteger("BoundY") + 0.2D, tag.getInteger("BoundZ") + 0.5D);
                    w.playSoundAtEntity(player, "mob.endermen.portal", 1.0F, 1.1F);
                    EnigmaticNet.sendToast(player, "§d超维折跃完成！");
                }
            }
            return true;
        }
        if (item == EnigmaticItems.enchanterPearl) {
            if (!w.isRemote) {
                ItemStack target = findFirstHotbarMatch(player, stack, 4);
                if (target != null) {
                    EnchantmentHelper.addRandomEnchantment(RAND, target, 28);
                    consumeHeldUtilityItem(player, stack);
                    w.playSoundAtEntity(player, "enigmaticlegacy:hhon", 0.9F, 1.3F);
                    EnigmaticNet.sendToast(player, "§d附魔师的珍珠已为 " + target.getDisplayName() + " 注入高阶秘法！");
                } else {
                    EnigmaticNet.sendToast(player, "§7请在快捷栏放置一件可附魔且尚未附魔的武器或工具");
                }
            }
            return true;
        }
        if (item == EnigmaticItems.voidTome) {
            if (!w.isRemote) {
                if (!data.unlockedVoidTomeScrollSlot) {
                    data.unlockedVoidTomeScrollSlot = true;
                    consumeHeldUtilityItem(player, stack);
                    w.playSoundAtEntity(player, "enigmaticlegacy:hhon", 1.0F, 1.25F);
                    EnigmaticNet.sendToast(player, "§d★ 虚无之书化作奥秘印记：已永久增加 +1 【卷轴栏位】！");
                    EnigmaticNet.syncToClient(player);
                } else {
                    EnigmaticNet.sendToast(player, "§7你已使用过【虚无之书】解锁额外卷轴栏位！");
                }
            }
            return true;
        }
        if (item == EnigmaticItems.antiqueBag) {
            if (!w.isRemote) {
                player.displayGUIChestForMinecart(new AntiqueBagHelper.InventoryAntiqueBag(player));
            }
            return true;
        }
        if (item == EnigmaticItems.guardianHeart) {
            if (!w.isRemote) {
                @SuppressWarnings("unchecked")
                List<EntityLivingBase> foes = w.getEntitiesWithinAABB(EntityLivingBase.class, player.boundingBox.expand(7.0D, 3.0D, 7.0D));
                for (EntityLivingBase f : foes) {
                    if (f != player && !(f instanceof EntityTameable)) {
                        f.attackEntityFrom(new Damage(EnigmaticDamageSource.spellArcane(player), 10.0F));
                        f.addPotionEffect(new PotionEffect(Potion.digSlowdown.id, 200, 2));
                    }
                }
                w.playSoundAtEntity(player, "enigmaticlegacy:shield_trigger", 0.9F, 0.8F);
            }
            return true;
        }
        if (item == EnigmaticItems.odeToLiving) {
            if (!w.isRemote) {
                player.heal(4.0F);
                @SuppressWarnings("unchecked")
                List<EntityTameable> pets = w.getEntitiesWithinAABB(EntityTameable.class, player.boundingBox.expand(10.0D, 4.0D, 10.0D));
                for (EntityTameable pet : pets) {
                    pet.heal(12.0F);
                }
                w.playSoundAtEntity(player, "enigmaticlegacy:learn", 0.8F, 1.3F);
            }
            return true;
        }
        if (item == EnigmaticItems.tatteredTome
                || item == EnigmaticItems.witheredTome || item == EnigmaticItems.corruptedTome) {
            if (!w.isRemote) {
                consumeHeldUtilityItem(player, stack);
                ItemStack reward = rollRelicTreasure(item);
                player.inventory.addItemStackToInventoryOrDropIt(reward);
                w.playSoundAtEntity(player, "enigmaticlegacy:learn", 0.9F, 1.15F);
                EnigmaticNet.sendToast(player, "§6开启获得了: §f" + reward.getDisplayName() + " ×" + reward.stackSize);
            }
            return true;
        }
        return false;
    }

    private static ItemStack rollRelicTreasure(ItemEnigmaticRelic src) {
        if (src == EnigmaticItems.tatteredTome) {
            int r = RAND.nextInt(4);
            if (r == 0) return new ItemStack(EnigmaticItems.enchantmentTransposer, 1);
            if (r == 1) return new ItemStack(EnigmaticItems.thiccScroll, 2);
            if (r == 2) return Item.enchantedBook.getEnchantedItemStack(new EnchantmentData(Enchantment.unbreaking, 3));
            return Item.enchantedBook.getEnchantedItemStack(new EnchantmentData(Enchantment.efficiency, 3));
        }
        if (src == EnigmaticItems.witheredTome) {
            // No curse_transposer and no evil_essence here (Evil Essence is strictly Wither-only!)
            int r = RAND.nextInt(4);
            if (r == 0) return new ItemStack(EnigmaticItems.darkestScroll, 1);
            if (r == 1) return new ItemStack(EnigmaticItems.soulDust, 3);
            if (r == 2) return Item.enchantedBook.getEnchantedItemStack(new EnchantmentData(Enchantment.sharpness, 4));
            return Item.enchantedBook.getEnchantedItemStack(new EnchantmentData(Enchantment.looting, 3));
        }
        if (src == EnigmaticItems.corruptedTome) {
            int r = RAND.nextInt(4);
            if (r == 0) return new ItemStack(EnigmaticItems.blessAmplifier, 1);
            if (r == 1) return new ItemStack(EnigmaticItems.abyssalHeart, 1);
            if (r == 2) return Item.enchantedBook.getEnchantedItemStack(new EnchantmentData(Enchantment.fortune, 3));
            return Item.enchantedBook.getEnchantedItemStack(new EnchantmentData(Enchantment.vampiric, 1));
        }
        Item[] pool = {
                EnigmaticItems.golemHeart, EnigmaticItems.blazingCore, EnigmaticItems.oceanStone,
                EnigmaticItems.angelBlessing, EnigmaticItems.eyeOfNebula, EnigmaticItems.lostEngine,
                EnigmaticItems.forgottenIce, EnigmaticItems.revivalLeaf, EnigmaticItems.illusionLantern,
                EnigmaticItems.earthHeart, EnigmaticItems.astralDust, EnigmaticItems.mendingMixture,
                EnigmaticItems.enchantmentTransposer, EnigmaticItems.guardianHeart, EnigmaticItems.unwitnessedAmulet
        };
        return new ItemStack(pool[RAND.nextInt(pool.length)], 1);
    }

    private static ItemStack findFirstHotbarMatch(EntityPlayer player, ItemStack skip, int mode) {
        for (int i = 0; i < 9; i++) {
            ItemStack s = player.inventory.mainInventory[i];
            if (s == null || s == skip) continue;
            if (mode == 1 && s.isItemDamaged()) return s;
            if (mode == 2 && s.itemID != Item.enchantedBook.itemID && !EnchantmentHelper.getEnchantmentsMap(s).isEmpty()) return s;
            if (mode == 3) {
                Map<?, ?> m = s.itemID == Item.enchantedBook.itemID
                        ? EnchantmentHelper.getStoredEnchantmentsMap(s)
                        : EnchantmentHelper.getEnchantmentsMap(s);
                if (!m.isEmpty()) return s;
            }
            if (mode == 4 && (s.getItem().getItemEnchantability() > 0) && !s.isItemEnchanted()) return s;
        }
        return null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ItemStack extractOneEnchantmentInPlace(ItemStack gear) {
        Map map = EnchantmentHelper.getEnchantmentsMap(gear);
        if (map == null || map.isEmpty()) return null;
        Iterator<Map.Entry> it = map.entrySet().iterator();
        Map.Entry first = it.next();
        int enchId = ((Number) first.getKey()).intValue();
        int lvl = ((Number) first.getValue()).intValue();
        it.remove();
        EnchantmentHelper.setEnchantments(map, gear);
        if (map.isEmpty() && gear.getTagCompound() != null && gear.getTagCompound().hasKey("ench")) {
            gear.getTagCompound().removeTag("ench");
        }
        Enchantment ench = Enchantment.get(enchId);
        if (ench == null) return null;
        return Item.enchantedBook.getEnchantedItemStack(new EnchantmentData(ench, lvl));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean amplifyHighestEnchantmentInPlace(ItemStack target) {
        boolean isBook = target.itemID == Item.enchantedBook.itemID;
        Map map = isBook ? EnchantmentHelper.getStoredEnchantmentsMap(target) : EnchantmentHelper.getEnchantmentsMap(target);
        if (map == null || map.isEmpty()) return false;
        Object bestKey = null;
        int bestLvl = -1;
        for (Object eObj : map.entrySet()) {
            Map.Entry entry = (Map.Entry) eObj;
            int lvl = ((Number) entry.getValue()).intValue();
            if (lvl > bestLvl) {
                bestLvl = lvl;
                bestKey = entry.getKey();
            }
        }
        if (bestKey == null || bestLvl >= 10) return false;
        int enchId = ((Number) bestKey).intValue();
        if (isBook) {
            ItemStack fresh = new ItemStack(Item.enchantedBook, 1);
            for (Object eObj : map.entrySet()) {
                Map.Entry entry = (Map.Entry) eObj;
                int id = ((Number) entry.getKey()).intValue();
                int lv = ((Number) entry.getValue()).intValue();
                if (id == enchId) lv += 1;
                Enchantment ench = Enchantment.get(id);
                if (ench != null) Item.enchantedBook.addEnchantment(fresh, new EnchantmentData(ench, lv));
            }
            target.setTagCompound(fresh.getTagCompound());
        } else {
            map.put(bestKey, Integer.valueOf(bestLvl + 1));
            EnchantmentHelper.setEnchantments(map, target);
        }
        return true;
    }

    public static void teleportToHomeOrAnchor(EntityPlayer player) {
        ChunkCoordinates bed = player.getBedLocation();
        if (bed == null) bed = player.worldObj.getSpawnPoint();
        if (bed != null) {
            player.fallDistance = 0.0F;
            player.setPositionAndUpdate(bed.posX + 0.5D, Math.max(64, bed.posY + 1) + 0.1D, bed.posZ + 0.5D);
            player.worldObj.playSoundAtEntity(player, "mob.endermen.portal", 1.0F, 1.0F);
        }
    }

    private static boolean isNearLava(World w, int x, int y, int z) {
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    int b = w.getBlockId(x + dx, y + dy, z + dz);
                    if (b == Block.lavaStill.blockID || b == Block.lavaMoving.blockID) return true;
                }
            }
        }
        return false;
    }

    private static void fertilizeArea(World w, int x, int y, int z, int r) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    int bid = w.getBlockId(x + dx, y + dy, z + dz);
                    if (bid == Block.crops.blockID || bid == Block.carrot.blockID || bid == Block.potato.blockID
                            || bid == Block.melonStem.blockID || bid == Block.pumpkinStem.blockID) {
                        int meta = w.getBlockMetadata(x + dx, y + dy, z + dz);
                        if (meta < 7) w.setBlockMetadataWithNotify(x + dx, y + dy, z + dz, Math.min(7, meta + 2), 3);
                    }
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static EntityLivingBase findLookTarget(EntityPlayer player, double maxDist) {
        float yaw = player.rotationYaw * ((float) Math.PI / 180.0F);
        float pitch = player.rotationPitch * ((float) Math.PI / 180.0F);
        double lx = -Math.sin(yaw) * Math.cos(pitch);
        double ly = -Math.sin(pitch);
        double lz = Math.cos(yaw) * Math.cos(pitch);

        List<EntityLivingBase> list = player.worldObj.getEntitiesWithinAABB(
                EntityLivingBase.class, player.boundingBox.expand(maxDist, maxDist, maxDist));
        EntityLivingBase best = null;
        double bestScore = -1.0D;
        for (EntityLivingBase e : list) {
            if (e == player || e.isDead) continue;
            if (e instanceof EntityTameable && ((EntityTameable) e).isTamed()) continue;
            double dx = e.posX - player.posX;
            double dy = (e.posY + e.height * 0.5D) - (player.posY + player.getEyeHeight());
            double dz = e.posZ - player.posZ;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist > maxDist || dist < 0.2D) continue;
            double dot = (dx * lx + dy * ly + dz * lz) / dist;
            if (dot > 0.85D && dot > bestScore) {
                bestScore = dot;
                best = e;
            }
        }
        return best;
    }
}
