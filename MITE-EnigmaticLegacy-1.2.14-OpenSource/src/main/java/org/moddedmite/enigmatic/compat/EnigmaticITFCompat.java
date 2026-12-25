package org.moddedmite.enigmatic.compat;

import net.minecraft.ChatMessageComponent;
import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.Entity;
import net.minecraft.EntityLiving;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EntityThrowable;
import net.minecraft.EnumEntityFX;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.MathHelper;
import net.minecraft.NBTTagCompound;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;
import net.minecraft.SharedMonsterAttributes;
import net.minecraft.World;
import net.xiaoyu233.fml.FishModLoader;
import org.moddedmite.enigmatic.EnigmaticCore;
import org.moddedmite.enigmatic.EnigmaticEyeHelper;
import org.moddedmite.enigmatic.EnigmaticItems;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

/**
 * 100% soft-compatible integration with MITE-ITF-Reborn (黄昏重生, modid: "mite-itf-reborn").
 * When ITF-Reborn is NOT installed, all methods no-op cleanly with zero classloading errors.
 * When ITF-Reborn IS installed:
 *  1) Resolves ITF Uru Ingot (乌鲁金属锭), Tungsten Ingot (钨锭), and ITF Ender Rod (末影棒) for seamless crafting compatibility.
 *  2) Awakens & enhances ITF's Underworld Castle boss Lich (巫妖, EntityLich):
 *     - Stat scaling (HP x1.8, +30% extra challenge HP when Cursed One nearby; ATK x1.35; Speed 0.30; Evasions 6 -> 9)
 *     - Elemental Arcane Orb Volley (cycles IceBall / FireBall / ShockWave wand projectiles; 3-orb spread fan in Phase 2)
 *     - Abyssal Siphon Pulse AoE (dark gravitational pull + magic damage + Blindness & Weakness + HP siphon)
 *     - Phantom Aegis (-35% incoming damage while any EntityLichShadow lives within 16 blocks)
 *     - Melee Wither II + Slowness II + Soul Drain
 *     - Phase 2 Throne Awakening (<50% HP: boss broadcast, thunder, +4 evasions, Regen II/FireRes/Resistance I, 2-3 elite Lich Shadows)
 *     - Bonus Enigmatic boss loot & Inscrutable Eye boss kill voice line
 */
public final class EnigmaticITFCompat {
    private static final Random RAND = new Random();
    private static boolean checked = false;
    private static boolean hasITF = false;

    private static Class<?> clsItems;
    private static Class<?> clsLich;
    private static Class<?> clsLichShadow;
    private static Class<?> clsIceBall;
    private static Class<?> clsFireBall;
    private static Class<?> clsShockWave;

    private static Constructor<?> ctorLichShadow;
    private static Constructor<?> ctorIceBall;
    private static Constructor<?> ctorFireBall;
    private static Constructor<?> ctorShockWave;

    private static Field fldMaxEvasions;
    private static Field fldNumEvasions;

    public static final class LichState {
        public boolean initialized = false;
        public boolean phase2 = false;
        public int volleyIndex = 0;
    }

    private static final Map<EntityLivingBase, LichState> LICH_STATES = new WeakHashMap<EntityLivingBase, LichState>();

    private EnigmaticITFCompat() {}

    public static void init() {
        if (checked) return;
        checked = true;
        try {
            if (!FishModLoader.hasMod("mite-itf-reborn")) {
                // Fallback class probe in case mod id variant is used
                Class.forName("net.oilcake.mitelros.ITFStart");
            }
            clsItems = Class.forName("net.oilcake.mitelros.registry.item.Items");
            clsLich = Class.forName("net.oilcake.mitelros.entity.boss.EntityLich");
            clsLichShadow = Class.forName("net.oilcake.mitelros.entity.mob.EntityLichShadow");
            clsIceBall = Class.forName("net.oilcake.mitelros.entity.misc.EntityWandIceBall");
            clsFireBall = Class.forName("net.oilcake.mitelros.entity.misc.EntityWandFireBall");
            clsShockWave = Class.forName("net.oilcake.mitelros.entity.misc.EntityWandShockWave");

            ctorLichShadow = clsLichShadow.getConstructor(World.class);
            ctorIceBall = clsIceBall.getConstructor(World.class, EntityLivingBase.class);
            ctorFireBall = clsFireBall.getConstructor(World.class, EntityLivingBase.class);
            ctorShockWave = clsShockWave.getConstructor(World.class, EntityLivingBase.class);

            try {
                fldMaxEvasions = clsLich.getDeclaredField("max_num_evasions");
                fldMaxEvasions.setAccessible(true);
                fldNumEvasions = clsLich.getDeclaredField("num_evasions");
                fldNumEvasions.setAccessible(true);
            } catch (Throwable ignored) {
            }

            hasITF = true;
            System.out.println("[EnigmaticLegacy] Soft-compat active: MITE-ITF-Reborn detected (Lich Boss Enhancement + Uru/EnderRod recipes enabled).");
        } catch (Throwable ignored) {
            hasITF = false;
        }
    }

    public static boolean isLoaded() {
        if (!checked) init();
        return hasITF;
    }

    private static Item getITFItemField(String fieldName) {
        if (!isLoaded() || clsItems == null) return null;
        try {
            Field f = clsItems.getField(fieldName);
            Object v = f.get(null);
            if (v instanceof Item) return (Item) v;
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static Item getUruIngot() {
        return getITFItemField("uruIngot");
    }

    public static Item getTungstenIngot() {
        return getITFItemField("tungstenIngot");
    }

    public static Item getITFEnderRod() {
        return getITFItemField("enderRod");
    }

    public static boolean isLich(Entity entity) {
        return hasITF && entity != null && clsLich != null && clsLich.isInstance(entity);
    }

    public static boolean isLichShadow(Entity entity) {
        return hasITF && entity != null && clsLichShadow != null && clsLichShadow.isInstance(entity);
    }

    private static synchronized LichState getState(EntityLivingBase lich) {
        LichState st = LICH_STATES.get(lich);
        if (st == null) {
            st = new LichState();
            LICH_STATES.put(lich, st);
        }
        return st;
    }

    public static void onWriteNBT(EntityLivingBase entity, NBTTagCompound tag) {
        if (!isLich(entity) || tag == null) return;
        LichState st = getState(entity);
        tag.setBoolean("EnigmaticLichInit", st.initialized);
        tag.setBoolean("EnigmaticLichPhase2", st.phase2);
    }

    public static void onReadNBT(EntityLivingBase entity, NBTTagCompound tag) {
        if (!isLich(entity) || tag == null) return;
        LichState st = getState(entity);
        if (tag.hasKey("EnigmaticLichInit")) {
            st.initialized = tag.getBoolean("EnigmaticLichInit");
        }
        if (tag.hasKey("EnigmaticLichPhase2")) {
            st.phase2 = tag.getBoolean("EnigmaticLichPhase2");
        }
    }

    private static void addEvasions(EntityLivingBase lich, int add, int minCap) {
        if (fldMaxEvasions == null || fldNumEvasions == null) return;
        try {
            int curMax = fldMaxEvasions.getInt(lich);
            if (curMax < minCap) {
                curMax = minCap;
                fldMaxEvasions.setInt(lich, curMax);
            }
            int cur = fldNumEvasions.getInt(lich);
            int next = Math.min(curMax, cur + add);
            fldNumEvasions.setInt(lich, next);
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("rawtypes")
    private static boolean hasCursedPlayerNearby(EntityLivingBase lich, double radius) {
        List players = lich.worldObj.getEntitiesWithinAABB(EntityPlayer.class, lich.boundingBox.expand(radius, radius * 0.5D, radius));
        if (players == null) return false;
        for (Object o : players) {
            if (o instanceof EntityPlayer && EnigmaticCore.isCursed((EntityPlayer) o)) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("rawtypes")
    public static boolean hasLivingShadowNearby(EntityLivingBase lich, double radius) {
        if (!hasITF || clsLichShadow == null || lich == null || lich.worldObj == null) return false;
        List list = lich.worldObj.getEntitiesWithinAABB(clsLichShadow, lich.boundingBox.expand(radius, 8.0D, radius));
        if (list == null || list.isEmpty()) return false;
        for (Object o : list) {
            if (o instanceof EntityLivingBase) {
                EntityLivingBase sh = (EntityLivingBase) o;
                if (!sh.isDead && sh.getHealth() > 0.0F) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Phantom Aegis: -35% incoming damage while at least one Lich Shadow lives within 16 blocks! */
    public static float scaleIncomingLichDamage(EntityLivingBase target, float amount) {
        if (amount <= 0.0F || !isLich(target)) return amount;
        if (hasLivingShadowNearby(target, 16.0D)) {
            return amount * 0.65F;
        }
        return amount;
    }

    /** Lich melee & magic strikes inflict Wither II + Slowness II and drain 4.0 HP back to the Lich! */
    public static void onLichDealDamage(Entity attacker, EntityLivingBase victim, float amount) {
        if (!isLich(attacker) || victim == null || victim.worldObj == null || victim.worldObj.isRemote) return;
        if (amount <= 0.0F) return;
        EntityLivingBase lich = (EntityLivingBase) attacker;
        victim.addPotionEffect(new PotionEffect(Potion.wither.id, 80, 1));
        victim.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
        if (lich.getHealth() > 0.0F && lich.getHealth() < lich.getMaxHealth()) {
            lich.heal(4.0F, EnumEntityFX.heal);
        }
    }

    @SuppressWarnings("rawtypes")
    public static void onLivingTick(EntityLivingBase entity) {
        if (!isLich(entity) || entity.worldObj == null || entity.worldObj.isRemote) return;
        if (entity.isDead || entity.getHealth() <= 0.0F) return;

        LichState st = getState(entity);

        // 1. One-time Boss Stat Awakening
        if (!st.initialized && entity.ticksExisted >= 2) {
            st.initialized = true;
            boolean cursedChallenge = hasCursedPlayerNearby(entity, 48.0D);

            double baseMaxHp = entity.getEntityAttribute(SharedMonsterAttributes.maxHealth).getBaseValue();
            if (baseMaxHp < 120.0D) {
                double mult = cursedChallenge ? 2.25D : 1.80D; // 75 -> 135 HP (or ~169 HP under Seven Curses)
                double newMaxHp = Math.round(baseMaxHp * mult);
                entity.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute(newMaxHp);
                entity.setHealth((float) newMaxHp);
            }

            double baseAtk = entity.getEntityAttribute(SharedMonsterAttributes.attackDamage).getBaseValue();
            if (baseAtk < 11.5D) {
                entity.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(baseAtk * (cursedChallenge ? 1.50D : 1.35D));
            }

            double baseSpd = entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getBaseValue();
            if (baseSpd < 0.295D) {
                entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setAttribute(0.30D);
            }

            addEvasions(entity, 9, 9);
            if (cursedChallenge) {
                entity.addPotionEffect(new PotionEffect(Potion.resistance.id, 12000, 0));
            }
        }

        EntityLiving lichLiving = (entity instanceof EntityLiving) ? (EntityLiving) entity : null;
        EntityLivingBase target = lichLiving != null ? lichLiving.getAttackTarget() : null;
        if (target == null || target.isDead) {
            target = lichLiving != null ? entity.worldObj.getClosestVulnerablePlayer(lichLiving, 32.0D, false) : entity.worldObj.getClosestPlayerToEntity(entity, 32.0D, false);
        }

        // 2. Phase 2 Throne Awakening (< 50% Max HP, triggers once)
        if (!st.phase2 && entity.getHealth() <= entity.getMaxHealth() * 0.5F) {
            st.phase2 = true;
            addEvasions(entity, 4, 9);
            entity.addPotionEffect(new PotionEffect(Potion.regeneration.id, 160, 1));
            entity.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 1200, 0));
            entity.addPotionEffect(new PotionEffect(Potion.resistance.id, 400, 0));
            entity.worldObj.playSoundAtEntity(entity, "ambient.weather.thunder", 2.0F, 0.85F);
            entity.worldObj.playSoundAtEntity(entity, "mob.wither.spawn", 1.2F, 1.15F);

            List nearbyPlayers = entity.worldObj.getEntitiesWithinAABB(EntityPlayer.class, entity.boundingBox.expand(40.0D, 20.0D, 40.0D));
            if (nearbyPlayers != null) {
                for (Object o : nearbyPlayers) {
                    if (o instanceof EntityPlayer) {
                        ((EntityPlayer) o).sendChatToPlayer(ChatMessageComponent.createFromText(
                                "§5[黄昏巫妖] §d“凡躯竟敢觊觎黄昏王座……在寒霜与深渊中化作枯骨吧！”"));
                    }
                }
            }

            // Summon 2-3 elite Lich Shadows around target or Lich
            EntityLivingBase anchor = (target != null) ? target : entity;
            int count = hasCursedPlayerNearby(entity, 40.0D) ? 3 : 2;
            spawnEliteShadows(entity, anchor, count);
        }

        // Faster evasion regeneration in Phase 2 (every 200 ticks)
        if (st.phase2 && entity.ticksExisted % 200 == 0) {
            addEvasions(entity, 1, 9);
        }

        if (target == null || target.isDead) return;
        double distSq = entity.getDistanceSqToEntity(target);

        // 3. Elemental Arcane Orb Volley (cycles Ice -> Fire -> ShockWave; 3-orb fan in Phase 2)
        int volleyPeriod = st.phase2 ? 50 : 75;
        if (entity.ticksExisted % volleyPeriod == 0 && distSq >= 12.0D && distSq <= 1024.0D && (lichLiving == null || lichLiving.getEntitySenses().canSee(target))) {
            int elem = st.volleyIndex % 3;
            st.volleyIndex++;
            fireElementalOrb(entity, target, elem, 0.0F);
            if (st.phase2) {
                fireElementalOrb(entity, target, (elem + 1) % 3, -14.0F);
                fireElementalOrb(entity, target, (elem + 2) % 3, 14.0F);
            }
            entity.worldObj.playSoundAtEntity(entity, "mob.ghast.fireball", 1.2F, 1.1F + RAND.nextFloat() * 0.2F);
        }

        // 4. Abyssal Siphon Pulse (every 140 ticks when players within 10 blocks)
        if (entity.ticksExisted % 140 == 70 && distSq <= 100.0D) {
            List victims = entity.worldObj.getEntitiesWithinAABB(EntityPlayer.class, entity.boundingBox.expand(10.0D, 5.0D, 10.0D));
            if (victims != null && !victims.isEmpty()) {
                float pulseDmg = st.phase2 ? 6.0F : 4.0F;
                float totalHeal = 0.0F;
                for (Object o : victims) {
                    if (!(o instanceof EntityPlayer)) continue;
                    EntityPlayer pl = (EntityPlayer) o;
                    if (pl.capabilities.isCreativeMode || pl.isDead) continue;
                    pl.attackEntityFrom(new Damage(DamageSource.causeMobDamage(entity).setMagicAspect(), pulseDmg));
                    pl.addPotionEffect(new PotionEffect(Potion.blindness.id, 50, 0));
                    pl.addPotionEffect(new PotionEffect(Potion.weakness.id, 100, 0));
                    // Gravitational inward pull toward Lich
                    double dx = entity.posX - pl.posX;
                    double dz = entity.posZ - pl.posZ;
                    double len = MathHelper.sqrt_double(dx * dx + dz * dz);
                    if (len > 0.5D) {
                        pl.motionX += (dx / len) * 0.38D;
                        pl.motionY += 0.15D;
                        pl.motionZ += (dz / len) * 0.38D;
                        pl.velocityChanged = true;
                    }
                    totalHeal += 3.0F;
                }
                if (totalHeal > 0.0F) {
                    entity.worldObj.playSoundAtEntity(entity, "mob.endermen.portal", 1.4F, 0.7F);
                    entity.heal(Math.min(12.0F, totalHeal), EnumEntityFX.heal);
                }
            }
        }
    }

    private static void fireElementalOrb(EntityLivingBase lich, EntityLivingBase target, int elem, float yawOffsetDeg) {
        try {
            Constructor<?> ctor = (elem == 0) ? ctorIceBall : (elem == 1 ? ctorFireBall : ctorShockWave);
            if (ctor == null) return;
            Object obj = ctor.newInstance(lich.worldObj, lich);
            if (!(obj instanceof EntityThrowable)) return;
            EntityThrowable orb = (EntityThrowable) obj;

            double dx = target.posX - lich.posX;
            double dy = (target.posY + target.height * 0.5D) - (lich.posY + lich.getEyeHeight() - 0.1D);
            double dz = target.posZ - lich.posZ;

            if (yawOffsetDeg != 0.0F) {
                double rad = Math.toRadians(yawOffsetDeg);
                double cos = Math.cos(rad);
                double sin = Math.sin(rad);
                double rdx = dx * cos - dz * sin;
                double rdz = dx * sin + dz * cos;
                dx = rdx;
                dz = rdz;
            }

            orb.setPosition(lich.posX, lich.posY + lich.getEyeHeight() - 0.1D, lich.posZ);
            orb.setThrowableHeading(dx, dy, dz, 2.1F, 1.2F);
            lich.worldObj.spawnEntityInWorld(orb);
        } catch (Throwable ignored) {
        }
    }

    private static void spawnEliteShadows(EntityLivingBase lich, EntityLivingBase anchor, int count) {
        if (ctorLichShadow == null) return;
        World world = lich.worldObj;
        for (int i = 0; i < count; i++) {
            try {
                Object obj = ctorLichShadow.newInstance(world);
                if (!(obj instanceof EntityLiving)) continue;
                EntityLiving shadow = (EntityLiving) obj;
                double angle = (Math.PI * 2.0D * i) / Math.max(1, count) + RAND.nextDouble() * 0.5D;
                double sx = anchor.posX + Math.cos(angle) * 3.5D;
                double sz = anchor.posZ + Math.sin(angle) * 3.5D;
                double sy = anchor.posY;
                shadow.setLocationAndAngles(sx, sy, sz, RAND.nextFloat() * 360.0F, 0.0F);
                shadow.onSpawnWithEgg(null);
                shadow.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute(32.0D);
                shadow.setHealth(32.0F);
                if (anchor instanceof EntityPlayer) {
                    shadow.setAttackTarget(anchor);
                }
                world.spawnEntityInWorld(shadow);
                shadow.spawnExplosionParticle();
            } catch (Throwable ignored) {
            }
        }
    }

    /** Bonus Enigmatic boss spoils & Inscrutable Eye voice trigger on Lich kill! */
    public static boolean onLichKilled(EntityLivingBase victim, EntityPlayer killer, boolean cursed, boolean redeemed) {
        if (!isLich(victim)) return false;
        if (killer != null) {
            EnigmaticEyeHelper.onBossKilled(killer, false);
        }
        EnigmaticCore.spawnLoot(victim, new ItemStack(EnigmaticItems.astralDust, 2 + RAND.nextInt(3)), 0.35F);
        EnigmaticCore.spawnLoot(victim, new ItemStack(EnigmaticItems.soulDust, 2 + RAND.nextInt(3)), 0.35F);
        EnigmaticCore.spawnLoot(victim, new ItemStack(EnigmaticItems.earthHeartFragment, 1 + RAND.nextInt(2)), 0.35F);
        EnigmaticCore.spawnLoot(victim, new ItemStack(EnigmaticItems.evilEssence, 1 + ((cursed || redeemed) ? 1 : RAND.nextInt(2))), 0.35F);
        if (cursed || redeemed) {
            EnigmaticCore.spawnLoot(victim, new ItemStack(EnigmaticItems.corruptedTome, 1), 0.35F);
            EnigmaticCore.spawnLoot(victim, new ItemStack(EnigmaticItems.ichorDroplet, 2), 0.35F);
            if (RAND.nextFloat() < 0.45F) {
                EnigmaticCore.spawnLoot(victim, new ItemStack(EnigmaticItems.abyssalHeart, 1), 0.35F);
            }
        }
        return true;
    }
}
