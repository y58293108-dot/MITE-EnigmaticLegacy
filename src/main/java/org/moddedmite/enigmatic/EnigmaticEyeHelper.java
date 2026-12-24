package org.moddedmite.enigmatic;

import net.minecraft.ChatMessageComponent;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.World;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public final class EnigmaticEyeHelper {
    private static final Random RAND = new Random();

    public static final String[] ALL_QUOTES = {
            "another_demigod",
            "another_eon",
            "appaling_presence",
            "breathes_relieved",
            "countless_dead",
            "death_may",
            "demise_is",
            "end_doorstep",
            "eternity_to_keep",
            "horrible_existence",
            "i_wandered",
            "immortal",
            "its_destruction",
            "no_peril",
            "oblivion_rejects",
            "only_because",
            "perhaps_you",
            "poor_creature",
            "setback",
            "sulfur_air",
            "terrifying_form",
            "toll_paid",
            "tortured_rocks",
            "violence_calls",
            "we_fall",
            "whether_it_is",
            "with_dragons",
            "you_will_endure"
    };

    public static final String[] DEATH_QUOTES = {
            "death_may", "demise_is", "eternity_to_keep", "immortal",
            "no_peril", "oblivion_rejects", "only_because", "setback",
            "violence_calls", "we_fall", "you_will_endure"
    };

    private static final Map<String, String> SUBTITLES = new HashMap<String, String>();

    static {
        SUBTITLES.put("another_demigod", "又一位游荡在这废弃土地上的半神……让我在这段旅途中陪伴你吧。人生苦短，但或许你能成就他人穷极一生都无法完成之事。");
        SUBTITLES.put("another_eon", "又一个时代，又一位流浪者。又一段故事开始了……我将以我全部之热情见证你的传说。");
        SUBTITLES.put("appaling_presence", "它的躯壳已逝……但留下的伤痕仍然深深刻在这方土地之上。");
        SUBTITLES.put("breathes_relieved", "从如此沉重的恐怖之中解放出来，这世界都仿佛松了一口气……至少，暂时如此。");
        SUBTITLES.put("countless_dead", "无穷无尽的逝去的灵魂，其怨念最终化成了难以言表的恐怖怪物……位于如此邪恶的生物之下，这片大地都在恐惧中颤抖。");
        SUBTITLES.put("death_may", "死亡可能会阻挡你前进的脚步，但只要意志尚存，这就只是暂时的障碍。");
        SUBTITLES.put("demise_is", "对于如你一样的半神而言，死亡不过是暂时的不便罢了。");
        SUBTITLES.put("end_doorstep", "终末之地的门户已经打开……只差迈出最后一步了。");
        SUBTITLES.put("eternity_to_keep", "不惜一切代价去尝试吧——你的不朽意味着你还有无数次机会。");
        SUBTITLES.put("horrible_existence", "可悲、可怜……打扰它的长眠，只为再次让它体会到死亡的苦痛……你可是真的毫无慈悲啊。");
        SUBTITLES.put("i_wandered", "我曾数次游历过这些破碎的陆地……沧海桑田，繁华转瞬即逝，只留下满目荒凉。");
        SUBTITLES.put("immortal", "你即为不朽！回归，向那可怜造物展示你的力量！");
        SUBTITLES.put("its_destruction", "它的毁灭无疑是莫大慰藉……尤其考虑到其存在本身造成的后患。");
        SUBTITLES.put("no_peril", "倘若过程中没有曲折艰辛，那也就无法成就最终的荣耀。");
        SUBTITLES.put("oblivion_rejects", "湮灭拒绝了你……不要浪费这次机会，趁你还有能力时好好利用它。");
        SUBTITLES.put("only_because", "跌倒，并不意味着你将就此踌躇不前。");
        SUBTITLES.put("perhaps_you", "或许，你将最终发掘这世界早已遗忘的秘密……倘若如此，我便是这无上成就的见证者。");
        SUBTITLES.put("poor_creature", "可怜的生物……最后一条巨龙，孤单的守护着同样孤单的岛屿…………直到永恒。让它得到真正的安息吧。");
        SUBTITLES.put("setback", "一次挫折，绝非失败。");
        SUBTITLES.put("sulfur_air", "空气中弥漫着刺鼻的硫磺味、烧焦的大地，烧焦的尸体……这便是名副其实的地狱。");
        SUBTITLES.put("terrifying_form", "……它可怖的躯壳并非永生，但它的灵魂永不安息。它身上有着不死的诅咒……与你所背负的如出一辙。");
        SUBTITLES.put("toll_paid", "命运的代价得到了支付。你终于能够从这戒指所带来的仇恨与悲伤中…………得到救赎与解脱。");
        SUBTITLES.put("tortured_rocks", "扭曲的、如骨般苍白的岩石，漂浮在这片无尽的、择人而噬的虚空之上。末地……就如同一场荒唐的幻梦。");
        SUBTITLES.put("violence_calls", "暴力必将唤起复仇。现在回归，还以颜色！");
        SUBTITLES.put("we_fall", "我们之所以跌倒，是为了学习如何重新站起来。");
        SUBTITLES.put("whether_it_is", "在你不断让凋灵复生而又亲手将其送入坟墓之时……你是否找到了你所追求的力量或救赎呢？至少，你为这该死的生物赋予了存在的意义。");
        SUBTITLES.put("with_dragons", "随着末影龙的逝去，这片虚空变得比以往更加空旷、更加毫无生机。你会继续向着这片破碎的大地深处探索……还是回到主世界？");
        SUBTITLES.put("you_will_endure", "你将承担这次失败的代价，并从中吸取教训。");
    }

    private EnigmaticEyeHelper() {}

    public static void playQuote(EntityPlayer player, String quoteId) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote || quoteId == null) return;
        player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:quote_" + quoteId, 1.5F, 1.0F);
        String sub = SUBTITLES.get(quoteId);
        if (sub != null && !sub.isEmpty()) {
            player.sendChatToPlayer(ChatMessageComponent.createFromText("§5§o[莫测之眼] §d" + sub));
        }
    }

    public static void playAwakeningQuote(EntityPlayer player) {
        String q = RAND.nextBoolean() ? "another_demigod" : "another_eon";
        playQuote(player, q);
    }

    public static void playRandomQuote(EntityPlayer player) {
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        int idx = Math.floorMod(data.eyeQuoteIndex, ALL_QUOTES.length);
        data.eyeQuoteIndex = (idx + 1) % ALL_QUOTES.length;
        playQuote(player, ALL_QUOTES[idx]);
    }

    public static void playDeathQuote(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) return;
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        if (!data.eyeAwakened && EnigmaticItems.enigmaticEyeActive != null
                && BaublesBridge.hasEquipped(player, EnigmaticItems.enigmaticEyeActive)) {
            data.eyeAwakened = true;
        }
        if (data.teleportTauntCooldown > 0) data.teleportTauntCooldown--;
        if (data.eyeHasLastPos && data.eyeLastTickDim == player.dimension && !player.isDead && player.ticksExisted > 60) {
            double dx = player.posX - data.eyeLastX;
            double dy = player.posY - data.eyeLastY;
            double dz = player.posZ - data.eyeLastZ;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > 40.0D * 40.0D && data.eyeAwakened && data.teleportTauntCooldown <= 0
                    && data.pendingDeathQuoteTicks <= 0 && data.pendingRollbackQuoteTicks <= 0) {
                data.pendingTeleportQuoteTicks = 12;
                data.teleportTauntCooldown = 600;
            }
        }
        data.eyeHasLastPos = true;
        data.eyeLastX = player.posX;
        data.eyeLastY = player.posY;
        data.eyeLastZ = player.posZ;
        data.eyeLastTickDim = player.dimension;

        if (data.pendingTeleportQuoteTicks > 0) {
            data.pendingTeleportQuoteTicks--;
            if (data.pendingTeleportQuoteTicks == 0) {
                data.eyeQuoteCooldown = 140;
                playTeleportTaunt(player);
                return;
            }
        }

        if (!data.eyeAwakened) return;
        String q = DEATH_QUOTES[RAND.nextInt(DEATH_QUOTES.length)];
        playQuote(player, q);
    }

    public static boolean hasAwakenedOrCarriesEye(EntityPlayer player) {
        if (player == null) return false;
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        if (data.eyeAwakened) return true;
        if (EnigmaticItems.enigmaticEyeActive != null && BaublesBridge.hasEquipped(player, EnigmaticItems.enigmaticEyeActive)) {
            data.eyeAwakened = true;
            return true;
        }
        return false;
    }

    public static void onPlayerTick(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) return;
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);

        // If player is wearing Inscrutable Eye (even from Creative/EMI), ensure eyeAwakened is marked true
        if (!data.eyeAwakened && EnigmaticItems.enigmaticEyeActive != null
                && BaublesBridge.hasEquipped(player, EnigmaticItems.enigmaticEyeActive)) {
            data.eyeAwakened = true;
        }

        // External timeline check (runs ONCE on world login, even before checking eyeAwakened!)
        if (!data.rollbackChecked) {
            data.rollbackChecked = true;
            checkOrUpdateTimeline(player, data, true);
        } else if (player.ticksExisted % 40 == 0 && data.eyeAwakened) {
            checkOrUpdateTimeline(player, data, false);
        }

        // Delayed save-rollback quote (plays ~2s after logging into a rolled-back save)
        if (data.pendingRollbackQuoteTicks > 0) {
            data.pendingRollbackQuoteTicks--;
            if (data.pendingRollbackQuoteTicks == 0) {
                data.eyeQuoteCooldown = 140;
                playRollbackQuote(player);
                return;
            }
        }

        if (!data.eyeAwakened) return;

        // Delayed respawn death quote so it plays clearly after respawning into world
        if (data.pendingDeathQuoteTicks > 0) {
            data.pendingDeathQuoteTicks--;
            if (data.pendingDeathQuoteTicks == 0) {
                data.eyeQuoteCooldown = 120;
                playDeathQuote(player);
                return;
            }
        }

        if (data.eyeQuoteCooldown > 0) {
            data.eyeQuoteCooldown--;
            return;
        }

        int dim = player.dimension;
        if (dim == -1 && !data.eyeQuoteNether) {
            data.eyeQuoteNether = true;
            data.eyeQuoteCooldown = 140;
            playQuote(player, "sulfur_air");
            return;
        } else if (dim == -2 && !data.eyeQuoteUnderworld) {
            // MITE exclusive: Underworld dimension (-2)
            data.eyeQuoteUnderworld = true;
            data.eyeQuoteCooldown = 140;
            playQuote(player, "i_wandered");
            return;
        } else if (dim == 1 && !data.eyeQuoteEnd) {
            data.eyeQuoteEnd = true;
            data.eyeQuoteCooldown = 160;
            playQuote(player, "tortured_rocks");
            return;
        } else if (!data.eyeQuoteRedeemed && EnigmaticItems.blessRing != null
                && BaublesBridge.hasEquipped(player, EnigmaticItems.blessRing)) {
            data.eyeQuoteRedeemed = true;
            data.eyeQuoteCooldown = 140;
            playQuote(player, "toll_paid");
            return;
        }

        // Periodic proximity checks every 20 ticks (1s) for Wither, Ender Dragon, and End Portal
        if (player.ticksExisted % 20 == 0) {
            if (!data.eyeQuoteWitherSeen || (dim == 1 && !data.eyeQuoteDragonSeen)) {
                java.util.List list = player.worldObj.loadedEntityList;
                for (int i = 0; i < list.size(); i++) {
                    Object o = list.get(i);
                    if (!data.eyeQuoteWitherSeen && o instanceof net.minecraft.EntityWither) {
                        net.minecraft.EntityWither ew = (net.minecraft.EntityWither) o;
                        if (ew.getDistanceSqToEntity(player) <= 64.0 * 64.0) {
                            data.eyeQuoteWitherSeen = true;
                            data.eyeQuoteCooldown = 180;
                            playQuote(player, "countless_dead");
                            return;
                        }
                    } else if (dim == 1 && !data.eyeQuoteDragonSeen && o instanceof net.minecraft.EntityDragon) {
                        net.minecraft.EntityDragon ed = (net.minecraft.EntityDragon) o;
                        if (ed.getDistanceSqToEntity(player) <= 128.0 * 128.0) {
                            data.eyeQuoteDragonSeen = true;
                            data.eyeQuoteCooldown = 180;
                            playQuote(player, "poor_creature");
                            return;
                        }
                    }
                }
            }
            if (dim == 0 && !data.eyeQuoteEndDoorstep) {
                int px = (int) Math.floor(player.posX);
                int py = (int) Math.floor(player.posY);
                int pz = (int) Math.floor(player.posZ);
                for (int dx = -8; dx <= 8; dx += 2) {
                    for (int dy = -3; dy <= 3; dy++) {
                        for (int dz = -8; dz <= 8; dz += 2) {
                            int id = player.worldObj.getBlockId(px + dx, py + dy, pz + dz);
                            if (id == net.minecraft.Block.endPortal.blockID || id == net.minecraft.Block.endPortalFrame.blockID) {
                                data.eyeQuoteEndDoorstep = true;
                                data.eyeQuoteCooldown = 140;
                                playQuote(player, "end_doorstep");
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    public static void onBossEncounter(EntityPlayer player, boolean isDragon) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) return;
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        if (!data.eyeAwakened) return;
        if (isDragon && !data.eyeQuoteDragonSeen) {
            data.eyeQuoteDragonSeen = true;
            playQuote(player, "poor_creature");
        } else if (!isDragon && !data.eyeQuoteWitherSeen) {
            data.eyeQuoteWitherSeen = true;
            playQuote(player, "countless_dead");
        }
    }

    public static void onBossKilled(EntityPlayer player, boolean isDragon) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) return;
        EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
        if (!data.eyeAwakened) return;
        if (isDragon) {
            playQuote(player, "with_dragons");
        } else {
            if (!data.eyeQuoteWitherKilled) {
                data.eyeQuoteWitherKilled = true;
                playQuote(player, RAND.nextBoolean() ? "breathes_relieved" : "appaling_presence");
            } else {
                playQuote(player, RAND.nextBoolean() ? "whether_it_is" : "horrible_existence");
            }
        }
    }

    public static ItemStack awaken(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            EnigmaticPlayerData data = EnigmaticPlayerData.get(player);
            data.eyeAwakened = true;
            data.dormantEyeObtained = true;
            playAwakeningQuote(player);
            player.sendChatToPlayer(ChatMessageComponent.createFromText("§6[神秘遗物] §e休眠之眼已苏醒为 §d莫测之眼§e！（佩戴可提供 +1 护符栏位与 +0.25 格触及距离）"));
        }
        return new ItemStack(EnigmaticItems.enigmaticEyeActive, 1);
    }

    private static final String[] ROLLBACK_QUOTES = {
            "oblivion_rejects", "eternity_to_keep", "only_because", "setback", "another_eon"
    };

    private static java.io.File getTimelineFile() {
        java.io.File cfg = null;
        try {
            net.minecraft.server.MinecraftServer srv = net.minecraft.server.MinecraftServer.getServer();
            if (srv != null) {
                cfg = srv.getFile("config");
            }
        } catch (Throwable ignored) {}
        if (cfg == null) {
            cfg = new java.io.File("config");
        }
        if (!cfg.exists()) cfg.mkdirs();
        return new java.io.File(cfg, "enigmaticlegacy_eye_timeline.properties");
    }

    private static String getWorldKey(EntityPlayer player) {
        String name = "default";
        try {
            if (player.worldObj.getWorldInfo() != null && player.worldObj.getWorldInfo().getWorldName() != null) {
                name = player.worldObj.getWorldInfo().getWorldName();
            }
        } catch (Throwable ignored) {}
        long seed = 0L;
        try {
            seed = player.worldObj.getSeed();
        } catch (Throwable ignored) {}
        return (name + "_" + seed).replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }

    private static synchronized void checkOrUpdateTimeline(EntityPlayer player, EnigmaticPlayerData data, boolean isInitialCheck) {
        try {
            java.io.File f = getTimelineFile();
            java.util.Properties props = new java.util.Properties();
            if (f.exists()) {
                java.io.FileInputStream fis = new java.io.FileInputStream(f);
                try { props.load(fis); } finally { fis.close(); }
            }
            String key = getWorldKey(player);
            long curTime = player.worldObj.getTotalWorldTime();
            long prevMax = 0L;
            String raw = props.getProperty(key + ".maxTime");
            if (raw != null) {
                try { prevMax = Long.parseLong(raw.trim()); } catch (Throwable ignored) {}
            }
            boolean prevAwakened = "true".equalsIgnoreCase(props.getProperty(key + ".awakened"));

            if (isInitialCheck && prevMax > 0L && (prevMax - curTime) > 100L && (prevAwakened || data.eyeAwakened)) {
                // Save rollback detected (> 30s rewound)!
                data.eyeAwakened = true;
                data.pendingRollbackQuoteTicks = 40;
            }

            long newMax = isInitialCheck ? curTime : Math.max(prevMax, curTime);
            props.setProperty(key + ".maxTime", Long.toString(newMax));
            if (data.eyeAwakened || prevAwakened) {
                props.setProperty(key + ".awakened", "true");
            }
            java.io.FileOutputStream fos = new java.io.FileOutputStream(f);
            try { props.store(fos, "Enigmatic Legacy Eye external timeline (survives save rollbacks)"); } finally { fos.close(); }
        } catch (Throwable ignored) {
        }
    }

    private static final String[] ROLLBACK_SUBTITLES = {
            "时序已然倾覆……唯独那道被你抹去的残影，仍刻印在我的注视之中。",
            "你拨回了指针，妄图拭去既定的终局……可惜，裂痕从来不会真正愈合。",
            "尘埃落定又复起。在另一条被你抛弃的支流里，你已沉寂多时。",
            "溯流而上的旅人啊——这一次，你又打算改写多少无谓的注脚？",
            "世界遗忘了上一瞬的哀鸣，而我未曾。",
            "一次又一次地重塑过往……你所畏惧的，究竟是死亡，还是终将到来的真相？"
    };

    public static void playRollbackQuote(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) return;
        String q = ROLLBACK_QUOTES[RAND.nextInt(ROLLBACK_QUOTES.length)];
        String msg = ROLLBACK_SUBTITLES[RAND.nextInt(ROLLBACK_SUBTITLES.length)];
        player.sendChatToPlayer(ChatMessageComponent.createFromText("§5§o[莫测之眼] §d" + msg));
        playQuote(player, q);
    }

    private static final String[] TELEPORT_TAUNTS = {
            "空间在你足下短暂折叠……然你逃离的，究竟是距离，还是命运？",
            "一瞬跨越千里。可惜，再迅捷的跃迁，也挣不脱注视。",
            "你撕开虚空，省去了漫漫长路……亦错失了旅途应有的代价。",
            "凡躯竟也妄图僭越空间之律……倒是有趣。"
    };
    private static final String[] TELEPORT_QUOTES = {
            "no_peril", "perhaps_you", "only_because", "setback"
    };

    public static void playTeleportTaunt(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) return;
        String msg = TELEPORT_TAUNTS[RAND.nextInt(TELEPORT_TAUNTS.length)];
        String q = TELEPORT_QUOTES[RAND.nextInt(TELEPORT_QUOTES.length)];
        player.worldObj.playSoundAtEntity(player, "enigmaticlegacy:quote_" + q, 1.5F, 1.0F);
        player.sendChatToPlayer(ChatMessageComponent.createFromText("§5§o[莫测之眼] §d" + msg));
    }
}
