package org.moddedmite.enigmatic;

import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;

import java.util.List;

/**
 * Restores authentic Enigmatic Legacy 2.30.1 + Enigmatic Addons 1.2.7 item & block descriptions,
 * Lore lines, Shift-for-details formatting (§5/§d/§6/§4), Cursed-One & Worthy-One dynamic indicators,
 * and exact live MITE 1.6.4 gameplay figures.
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public final class EnigmaticTooltipHelper {
    public static final String HOLD_SHIFT = "§5按住 §6Shift§5 查看详情。";

    private EnigmaticTooltipHelper() {}

    public static boolean isShiftHeld(boolean advanced, EntityPlayer player) {
        if (advanced) return true;
        if (player != null && player.worldObj != null && player.worldObj.isRemote) {
            try {
                String tn = Thread.currentThread().getName();
                if (tn != null && (tn.contains("Thread-") || tn.contains("EMI") || tn.contains("Worker"))) {
                    return false;
                }
                return org.lwjgl.input.Keyboard.isKeyDown(42)
                        || org.lwjgl.input.Keyboard.isKeyDown(54);
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    public static void addBaubleSlotHeader(List info, int cat) {
        switch (cat) {
            case ItemEnigmaticRelic.CAT_RING: info.add("§9饰品栏位：§6戒指"); break;
            case ItemEnigmaticRelic.CAT_AMULET: info.add("§9饰品栏位：§6护符"); break;
            case ItemEnigmaticRelic.CAT_BACK: info.add("§9饰品栏位：§6背饰"); break;
            case ItemEnigmaticRelic.CAT_SCROLL: info.add("§9饰品栏位：§6卷轴"); break;
            case ItemEnigmaticRelic.CAT_BELT: info.add("§9饰品栏位：§6护符（腰带栏）"); break;
            case ItemEnigmaticRelic.CAT_HAND: info.add("§9饰品栏位：§6宝珠（手部栏）"); break;
            case ItemEnigmaticRelic.CAT_SPELLSTONE: info.add("§9饰品栏位：§6术石"); break;
            default: break;
        }
    }

    public static void indicateCursedOnesOnly(List info, EntityPlayer player) {
        info.add("");
        if (player != null && EnigmaticCore.isRedeemed(player)) {
            info.add("§6救赎勉强允许你使用该物品");
            info.add("§6但切莫贪心");
            return;
        }
        boolean ok = player != null && (EnigmaticCore.isCursed(player) || player.capabilities.isCreativeMode);
        String c = ok ? "§6" : "§4";
        info.add(c + "承受七咒之人，");
        info.add(c + "才能使用该物品。");
    }

    public static void indicateWorthyOnesOnly(List info, EntityPlayer player) {
        info.add("");
        if (player != null && EnigmaticCore.isRedeemed(player)) {
            info.add("§6该物品依旧认可往日的经历");
            info.add("§6你可以安心使用");
            return;
        }
        boolean ok = player != null && EnigmaticPlayerData.get(player).isWorthy(player);
        String c = ok ? "§6" : "§4";
        int pm = player != null ? EnigmaticPlayerData.get(player).getWorthyPermille() : 0;
        String pct = (pm / 10) + "." + (pm % 10) + "%";
        info.add("§5获得使用这种物品的资格需要付出极大的牺牲：");
        info.add("§5你必须在自来到世界以来 §699.5%§5 的时间");
        info.add("§5都在七咒的折磨下度过。");
        info.add(c + "目前这段时间的占比为：§6" + pct);
    }

    public static void indicateBlessedOnesOnly(List info, EntityPlayer player) {
        info.add("");
        boolean ok = player != null && (EnigmaticCore.isRedeemed(player) || !EnigmaticCore.isCursed(player));
        String c = ok ? "§6" : "§4";
        info.add(c + "只有被建筑师选召的那些人");
        info.add(c + "才能够获取、使用此物品。");
    }

    public static void addEternallyBound(List info, EntityPlayer player) {
        info.add("§5一旦佩戴，它便成为你的一部分。");
        if (player != null && player.capabilities.isCreativeMode) {
            info.add("§6需要神的能力才能取下它。");
        } else {
            info.add("§4这枚戒指将永远陪伴着你。");
        }
    }

    private static void addSpellstoneTooltip(List info, boolean shift, String activeLine, int cdSec, String... passives) {
        if (!shift) {
            info.add("");
            info.add(HOLD_SHIFT);
            return;
        }
        info.add("");
        info.add("§d主动技能：");
        if (activeLine == null || activeLine.isEmpty()) {
            info.add("§4- 无");
        } else {
            info.add("§6- " + activeLine);
            info.add("§d冷却：§6" + cdSec + "秒");
            info.add("§6绑定按键：§d[N]");
        }
        info.add("");
        info.add("§d被动效果：");
        for (String p : passives) {
            info.add(p);
        }
    }

    // ==================== 1. BLOCKS ====================
    public static void appendBlockTooltip(String key, ItemStack stack, EntityPlayer player, List info, boolean advanced) {
        if ("etherium_ore".equals(key)) {
            info.add("§5沉睡于深渊地层的远古星界神金矿脉。");
            info.add("§7获取：主世界深层及 MITE 地下世界自然生成");
        } else if ("etherium_block".equals(key)) {
            info.add("§5凝聚纯粹以太神力的金属方块。");
        } else if ("astral_block".equals(key)) {
            info.add("§5封存着璀璨星尘微光的储藏袋。");
        }
    }

    // ==================== 2. MYSTERIOUS AMULET (7 COLORS) ====================
    public static void appendEnigmaticAmuletTooltip(ItemStack stack, EntityPlayer player, List info, boolean advanced) {
        boolean shift = isShiftHeld(advanced, player);
        addBaubleSlotHeader(info, ItemEnigmaticRelic.CAT_AMULET);
        info.add("");
        if (!shift) {
            info.add("§5自从你第一次踏入这个世界以来，");
            info.add("§5它就出现在你身上了；");
            info.add("");
            info.add("§5或者说，它是否曾经有过所谓的起源或者目的——");
            info.add("§5时光如水，那些朦胧的记忆碎片被缓缓冲刷，消逝殆尽。");
            info.add("§5那是一些重要事物的回忆……");
            info.add("");
            info.add(HOLD_SHIFT);
        } else {
            info.add("§5当你在装备了它或者在");
            info.add("§5将其放在物品栏中的情况下死亡，");
            info.add("§5它会守护并保存你的§6全部物品、护甲与饰品§5，");
            info.add("§5重生后自动归还至你的身旁。");
        }
        NBTTagCompound tag = stack != null ? stack.getTagCompound() : null;
        if (tag != null && tag.hasKey("OwnerName")) {
            info.add("");
            info.add("§5其上刻蚀着一个名字：§4" + tag.getString("OwnerName"));
        }
        int meta = stack != null ? Math.abs(stack.getItemSubtype()) % 7 : 0;
        info.add("");
        switch (meta) {
            case 0: info.add("§6+3.0 §d攻击伤害"); break;
            case 1: info.add("§6+20% §d冲刺速度"); break;
            case 2: info.add("§6+20% §d伤害抗性与跳跃强化"); break;
            case 3: info.add("§6+35% §d爆炸与击退抗性"); break;
            case 4: info.add("§6+1 §d自然生命恢复"); break;
            case 5: info.add("§6+15% §d生命窃取"); break;
            case 6: info.add("§6+25% §d游泳速度与水下呼吸"); break;
        }
    }

    // ==================== 3. ELYTRAS ====================
    public static void appendElytraTooltip(ItemStack stack, EntityPlayer player, List info, boolean advanced, boolean isChaos) {
        boolean shift = isShiftHeld(advanced, player);
        info.add("§9饰品栏位：§6背饰 / 胸甲");
        info.add("");
        if (!shift) {
            info.add(HOLD_SHIFT);
        } else if (!isChaos) {
            info.add("§5采用§6鞘翅§5滑翔飞行方式（下落时按跳跃键展开双翼）。");
            info.add("§5滑翔时按住跳跃键以持续向前加速。");
            info.add("§5加速时耐久消耗更快。");
        } else {
            info.add("§5采用§6鞘翅§5滑翔飞行方式，滑翔时持续向前加速。");
            info.add("§5减少 §630%§5 来自背后的伤害");
            info.add("§5加速垂直冲向地面时会产生范围伤害");
            info.add("");
            info.add("§d§n深渊强化：");
            info.add("§5- §6+3 §d护甲值");
            info.add("§5- 增加冲向地面时的范围和伤害");
        }
        if (isChaos) {
            indicateWorthyOnesOnly(info, player);
        }
    }

    // ==================== 4. ETHERIUM ARMOR & TOOLS ====================
    public static void appendEtheriumArmorTooltip(ItemStack stack, EntityPlayer player, List info, boolean advanced) {
        boolean shift = isShiftHeld(advanced, player);
        boolean vis = player != null && EnigmaticPlayerData.get(player).armorVisible;
        info.add("");
        info.add("§7锻造要求：§e秘银及以上等级工作台");
        if (!shift) {
            info.add(HOLD_SHIFT);
        } else {
            info.add(vis ? "§5当前形态：§6显形 §5（潜行+右击切换隐藏）" : "§5装备时不可见（潜行+右击可切换显形）。");
            info.add("");
            info.add("§d套装效果：");
            info.add("§5- 当你的生命值低于 §655%§5 时");
            info.add("§5  生成一个强力护盾并会反弹大部分弹射物");
            info.add("§5  提供 §650% 伤害抗性§5");
            info.add("§5  击退攻击你的生物");
        }
    }

    public static void appendEtheriumToolTooltip(String key, ItemStack stack, EntityPlayer player, List info, boolean advanced) {
        boolean shift = isShiftHeld(advanced, player);
        boolean aoeOn = ItemEtheriumTools.isAoeEnabled(stack);
        info.add("");
        info.add("§7锻造要求：§e秘银及以上等级工作台");
        if (!shift) {
            info.add(HOLD_SHIFT);
            if (!"etherium_sword".equals(key) && !aoeOn) {
                info.add("");
                info.add("§c区域效果已关闭");
            }
            return;
        }
        if ("etherium_pickaxe".equals(key)) {
            info.add("§5挖掘 §63x3x1§5 的区域");
            info.add("§6潜行§5时不生效");
            info.add("§6潜行状态下右击§5切换开关");
        } else if ("etherium_axe".equals(key)) {
            info.add("§5挖掘 §63x3x3§5 的区域的木头与树叶");
            info.add("§6潜行§5时不生效");
            info.add("§6潜行状态下右击§5可以切换开关");
        } else if ("etherium_shovel".equals(key)) {
            info.add("§5挖掘 §63x3x1§5 的区域");
            info.add("§6潜行§5时不生效");
            info.add("§6潜行状态下右击§5可以切换开关");
        } else if ("etherium_scythe".equals(key)) {
            info.add("§5收割 §63x3x3§5 的区域");
            info.add("§5耕种 §63x3x1§5 的区域");
            info.add("§6潜行§5时不生效");
            info.add("§6潜行状态下右击§5可以切换开关");
        } else if ("astral_breaker".equals(key)) {
            info.add("§5破坏 §63x3x1§5 的区域");
            info.add("§6潜行§5时不生效");
            info.add("§6潜行状态下右击§5可以切换开关");
            info.add("§5对大多数方块有效");
        } else if ("etherium_sword".equals(key)) {
            info.add("§6手持这把剑时，");
            info.add("§5右击即可将你抛掷向");
            info.add("§5你视线的相反方向并斩击周围敌人。");
            return;
        }
        if (!aoeOn) {
            info.add("");
            info.add("§c区域效果已关闭");
        }
    }

    // ==================== 5. WEAPONS, TOMES, BOW & SCEPTER ====================
    public static void appendDragonBowTooltip(ItemStack stack, EntityPlayer player, List info, boolean advanced) {
        boolean shift = isShiftHeld(advanced, player);
        info.add("");
        if (!shift) {
            info.add(HOLD_SHIFT);
        } else {
            info.add("§5无需消耗普通箭矢即可凝聚§6秘银龙息箭§5。");
            info.add("§5满蓄力射击时向注视目标贯通§6龙息紫炎冲击§5。");
        }
    }

    public static void appendWeaponTooltip(ItemEnigmaticWeapon wp, ItemStack stack, EntityPlayer player, List info, boolean advanced) {
        boolean shift = isShiftHeld(advanced, player);
        String k = wp.weaponKey;
        info.add("");

        if ("the_acknowledgment".equals(k)) {
            if (!shift) {
                info.add("§5那来自于启示的眩目光晕，");
                info.add("§5将会焚化那些拒绝承启之人。");
                info.add("");
                info.add(HOLD_SHIFT);
            } else {
                info.add("§6右击§5翻阅神秘遗物完整法则指南（翻阅不消耗耐久）。");
                info.add("§5作为秘火书册造成 §6+4 §5攻击伤害（§61600 §5耐久，约 64 次挥击），");
                info.add("§5攻击时引燃目标 §62 秒§5；残卷耗尽前自动锁耐久不碎裂（可用皮革修复）。");
                if (ItemEnigmaticWeapon.isStarterGuideWornOut(stack)) {
                    info.add("§c[书页已残破：秘火失效，请用皮革修复后再用于战斗]");
                }
            }
            return;
        }
        if ("the_twist".equals(k)) {
            if (!shift) {
                info.add("§5在这条弃绝凡尘的道路上，");
                info.add("§5没有比这更好的知晓方式了……");
                info.add("");
                info.add(HOLD_SHIFT);
            } else {
                info.add("§d修正§6第四诅咒§d的方法：");
                info.add("§d- 总能造成全额的伤害");
                info.add("§6+80% §5对 Boss 和高血量强敌的§d伤害");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("the_infinitum".equals(k)) {
            if (!shift) {
                info.add("§5当你凝视深渊的时候，深渊也在……凝视你。");
                info.add("");
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5修正§6第四诅咒§5的方法：");
                info.add("§5- 始终造成全额伤害");
                info.add("§6+2.5 §d生命汲取");
                info.add("§5可以附上大部分剑的附魔");
                info.add("§5每次攻击都会施加§6凋零§5与§6缓慢§5负面效果");
                info.add("§5持有时有 §685% §d几率§5 免疫致命伤害");
            }
            indicateWorthyOnesOnly(info, player);
            return;
        }
        if ("the_bless".equals(k)) {
            if (!shift) {
                info.add("§5在无边的苦痛旅途之中");
                info.add("§5借此无垢的篇章来点亮前路");
                info.add("");
                info.add(HOLD_SHIFT);
            } else {
                info.add("§d修正§6第四诅咒§d的方法：");
                info.add("§d- 总能造成全额的伤害");
                info.add("§5攻击引燃目标并恢复自身 §62.0§5 点生命");
                info.add("§5持有者不会着火");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("eldritch_pan".equals(k)) {
            NBTTagCompound tag = stack != null ? stack.getTagCompound() : null;
            int kills = tag != null ? tag.getInteger("PanKills") : 0;
            float bonus = Math.min(10.0F, kills * 0.5F);
            if (!shift) {
                info.add("§5原始饥饿的化身。");
                info.add("");
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5修正§6第四诅咒§d的方法:");
                info.add("§6- 始终造成全额伤害");
                info.add("§6+2 §d饱腹汲取");
                info.add("§5拿在手上时持续产生§6饥饿 II§5 效果。");
                info.add("§5每当用该物品击杀生物时获得永久的 §6+0.5§d 伤害§5加成（上限 §6+10.0§5）。");
            }
            info.add("");
            info.add("§d独特击杀: §6" + kills + " §5(当前加成 §6+" + bonus + "§5)");
            if (kills >= 20) {
                info.add("§6饕餮之锅感到了腻厌，但你不会…");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("false_justice".equals(k)) {
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5挥砍命中目标时：");
                info.add("§5- 额外贯通 §612.0§5 点无视护甲的§6真实伤害§5。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("forbidden_axe".equals(k)) {
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5击杀骷髅、凋灵骷髅、僵尸或苦力怕时斩下其§6头颅§5。");
                info.add("§5对生命值低于 §640%§5 的目标额外造成 §6+75%§5 处决伤害。");
            }
            return;
        }
        if ("ender_slayer".equals(k)) {
            if (!shift) {
                info.add("§5将他们屠戮至尽……");
                info.add("§5这是唯一的选择吗？");
                info.add("");
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5对§6末影人§5与§6末影龙§5等末地生物增加 §6+150% §d伤害");
                info.add("§5攻击命中后暂时使§6末影人§5的瞬移能力失效（持续 §620 秒§5）。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("the_judgement".equals(k)) {
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5攻击满生命值（≥95%）的目标时，");
                info.add("§5额外爆发 §6+50%§5 审判重创伤害。");
            }
            return;
        }
        if ("infernal_shield".equals(k)) {
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§6手持时：");
                info.add("§5- 在你着火时立即熄灭身上的火焰");
                info.add("§5- 受到的伤害减少 §635%§5");
                info.add("§6格挡时：");
                info.add("§5- 受到的伤害减少 §675%§5");
                info.add("§5- 点燃攻击者并反震 §66.0§5 点火焰奥术伤害");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("disaster_sword".equals(k)) {
            if (!shift) {
                info.add("§5去让他们感受到灾难...");
                info.add("");
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5每次近战攻击掀起灾厄冲击，");
                info.add("§5对目标周围 §63.5 格§5内的敌群造成 §67.5§5 点真实溅射伤害。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("astral_spear".equals(k)) {
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5蕴含星界之力的穿刺长枪");
                info.add("§6右击§5向准星注视的远距目标投射 §614.0§5 点星光穿刺伤害。");
            }
            return;
        }
        if ("ichor_spear".equals(k)) {
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5浸染神圣灵液的投矛");
                info.add("§6右击§5净化自身负面效果，并对远距目标造成 §614.0§5 点神圣穿刺伤害。");
            }
            return;
        }
        if ("evil_dagger".equals(k)) {
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5向攻击目标施加致命的§6凋零 II§5 诅咒，");
                info.add("§5并额外刺穿 §65.0§5 点真实伤害。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("extradimensional_scepter".equals(k)) {
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§6右击§5发射超维奥术射线轰击注视的生物");
                info.add("§6潜行+右击§5向视线方向进行短距超维瞬移。");
            }
        }
    }

    // ==================== 6. FOODS & POTIONS ====================
    public static void appendFoodTooltip(ItemEnigmaticFood food, ItemStack stack, EntityPlayer player, List info, boolean advanced) {
        boolean shift = isShiftHeld(advanced, player);
        String k = food.foodKey;
        info.add("");

        if ("forbidden_fruit".equals(k)) {
            if (!shift) {
                info.add("§5知识乃最高的馈赠。");
                info.add("");
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5食用后，你再也不会");
                info.add("§5感到饥饿，但任何形式的");
                info.add("§5生命恢复速度都会削弱 §650%§5。");
                info.add("§5食用后饮用§6不洁圣杯§5方可获得正面增益。");
            }
        } else if ("redemption_potion".equals(k)) {
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5让你弥补品尝§6禁忌之果");
                info.add("§5所犯下的罪过，并可卸下§6七咒之戒§5。");
            }
        } else if ("unholy_grail".equals(k)) {
            if (!shift) {
                info.add("§5你最好不要喝这里面的水……");
                info.add("");
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5永不耗尽的不洁圣爵。");
                info.add("§5佩戴§6七咒之戒§5且吃下§6禁忌之果§5后饮用，可获得§6力量、再生、速度与抗性§5正面增益；");
                info.add("§5未同时满足两项条件者饮用将遭受剧毒与凋零反噬。");
            }
        } else if ("astral_fruit".equals(k)) {
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5使用它可永久 §6+1§d 戒指栏位§5。");
            }
            indicateCursedOnesOnly(info, player);
        } else if ("ichor_bottle".equals(k)) {
            if (!shift) {
                info.add("§5藐视神明的前提是了解神明……");
                info.add("");
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5饮用以净化负面状态、恢复大量生命，");
                info.add("§5并获得§6再生 III、力量 II、抗性提升 II 与抗火§5。");
            }
        } else if ("twisted_potion".equals(k)) {
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5激发诅咒潜能的扭曲灵药，");
                info.add("§5饮用后获得§6力量 III 与抗性提升 II§5。");
            }
            indicateCursedOnesOnly(info, player);
        } else if ("bless_potion".equals(k)) {
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5消除所有负面效果");
                info.add("§5并给予强效§6生命恢复、抗性提升与抗火§5效果。");
            }
            indicateCursedOnesOnly(info, player);
        } else if ("astral_potion".equals(k)) {
            if (!shift) {
                info.add("§5看，星辰无比醇厚！");
                info.add("§4你觉得你不能贪杯…");
                info.add("");
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5饮用后获得§6急迫 III、速度 II、跳跃提升 II 与夜视§5。");
            }
        } else if ("ichor_curse_bottle".equals(k)) {
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5以悔孽神血激发潜能，赋予§6力量 III 与抗性提升 II§5。");
            }
            indicateCursedOnesOnly(info, player);
        } else if ("ichoroot".equals(k)) {
            info.add("§5蕴含些微的净化之力");
        } else if ("astral_potato".equals(k)) {
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5看，星尘蕴藏的无尽美味！");
            }
        }
    }

    // ==================== 7. RELICS, BAUBLES, SPELLSTONES, SCROLLS, CHARMS & MATERIALS ====================
    public static void appendRelicTooltip(ItemEnigmaticRelic item, ItemStack stack, EntityPlayer player, List info, boolean advanced) {
        boolean shift = isShiftHeld(advanced, player);
        String k = item.relicKey;

        if (item.category >= ItemEnigmaticRelic.CAT_RING && item.category <= ItemEnigmaticRelic.CAT_SPELLSTONE) {
            addBaubleSlotHeader(info, item.category);
        }

        // ---- RING OF SEVEN CURSES (七咒之戒) ----
        if ("cursed_ring".equals(k)) {
            info.add("§7获取：首次进入世界时初始发放");
            info.add("");
            if (shift) {
                boolean hasPromise = player != null && BaublesBridge.hasEquipped(player, EnigmaticItems.earthPromise);
                info.add("§d七个诅咒将会降临到佩戴者身上：");
                if (hasPromise) {
                    info.add("§5- 使受到的§6任何§5来源的伤害变化为原先的 §6135%");
                } else {
                    info.add("§5- 使受到的§6任何§5来源的伤害加倍");
                }
                info.add("§5- 中立生物会主动攻击你");
                info.add("§5- 盔甲效力降低 §630%");
                info.add("§5- 你对怪物的伤害降低 §615%");
                info.add("§5- 一旦着火，火焰将会永远灼烧着你");
                info.add("§5- 每次死亡都会使你的灵魂破裂");
                info.add("§5- 无药可医的失眠症困扰着你");
                info.add("");
                info.add("§d而那些坚韧顽强之人，将会被给予七个祝福：");
                info.add("§5- §6+1§d 抢夺等级");
                info.add("§5- §6+1§d 时运等级");
                info.add("§5- §6+100%§5 掉落的§d经验");
                info.add("§5- §6+10§5 在附魔台中的§d附魔能力");
                info.add("§5- 一些生物开始产出独特掉落物。");
                info.add("§5- 获得§6末影之戒§5的效果");
                info.add("§5- 你可以制作和使用独特遗物");
            } else {
                info.add("§5由远古时代的神明铸造，无论是凡人");
                info.add("§5还是那些更高等的存在都会受到其");
                info.add("§5承诺的无数财富与无穷力量的诱惑……");
                info.add("§5而前人们无一例外都产生了自己能");
                info.add("§5驾驭戒指力量的自负想法，而最终");
                info.add("§5他们也同样为自己的傲慢或无知");
                info.add("§5付出了不可思议的痛苦代价。");
                info.add("");
                addEternallyBound(info, player);
                info.add("");
                info.add(HOLD_SHIFT);
            }
            if (player != null) {
                int pm = EnigmaticPlayerData.get(player).getWorthyPermille();
                info.add("");
                info.add("§5当前承受七咒时间占比：§6" + (pm / 10) + "." + (pm % 10) + "%");
            }
            return;
        }

        // ---- RING OF REDEMPTION (救赎之戒) ----
        if ("bless_ring".equals(k)) {
            info.add("§7获取：佩戴七咒之戒时使用神圣之石右键或抵死升华");
            info.add("");
            if (shift) {
                info.add("§d对经历过痛苦折磨之人，");
                info.add("§d遗留下部分祝福依旧起效：");
                info.add("§5- 受到的§6任何§5来源的伤害减少为 §680%");
                info.add("§5- 获得持续的§d生命恢复");
                info.add("§5- §6+1§d 抢夺等级");
                info.add("§5- §6+1§d 时运等级");
                info.add("§5- 一些生物会产出独特掉落物");
                info.add("§5- 获得§6末影之戒§5的效果");
                info.add("§5- 你可以制作和使用独特遗物");
            } else {
                info.add("§5这枚戒指闪烁着别样的");
                info.add("§5光泽，铭记着那些饱受");
                info.add("§5折磨的岁月，同时这也");
                info.add("§5是实力的证明……");
                info.add("");
                addEternallyBound(info, player);
                info.add("");
                info.add(HOLD_SHIFT);
            }
            return;
        }

        // ---- OTHER RINGS ----
        if ("magnet_ring".equals(k)) {
            info.add("");
            if (shift) {
                info.add("§5吸引 §68 个方块§5内的物品。");
                info.add("§5按住 §6Shift§5 时停用。");
            } else info.add(HOLD_SHIFT);
            return;
        }
        if ("super_magnet_ring".equals(k)) {
            info.add("");
            if (shift) {
                info.add("§5立即收集掉落物，");
                info.add("§5范围：§616 方块");
                info.add("§5按住 §6Shift§5 时停用。");
            } else info.add(HOLD_SHIFT);
            return;
        }
        if ("ender_ring".equals(k)) {
            info.add("");
            if (shift) {
                info.add("§5允许你用绑定按键 §d[O]§5");
                info.add("§5随时随地开启§6末影箱§5。");
            } else info.add(HOLD_SHIFT);
            return;
        }
        if ("desolation_ring".equals(k)) {
            info.add("");
            if (shift) {
                info.add("§5令周围敌对生物持续受到§6凋零§5与§6虚弱§5侵蚀，");
                info.add("§5并使其受到来自你的伤害增加 §6+20%§5。");
            } else {
                addEternallyBound(info, player);
                info.add("");
                info.add(HOLD_SHIFT);
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("quartz_ring".equals(k)) {
            info.add("");
            info.add("§6+1§d 护甲值");
            info.add("§6+25%§d 魔法抗性");
            info.add("§5强化超维权杖伤害 §6+2.5§5。");
            return;
        }
        if ("avarice_ring".equals(k)) {
            info.add("");
            if (shift) {
                info.add("§6+1§d 时运等级");
                info.add("§5僵尸猪人等单位不会主动以你为目标");
                info.add("§5击杀生物时额外概率掉落§6绿宝石碎片§5与§6金粒§5。");
            } else info.add(HOLD_SHIFT);
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("earth_promise".equals(k)) {
            info.add("");
            if (shift) {
                info.add("§6+2§d 护甲值");
                info.add("§6+1§d 时运等级");
                info.add("§5当受到当前生命值 §640%§5 以上的伤害时");
                info.add("§5挡下此次攻击，随即进入 §660§5 秒冷却");
                info.add("§d修正§6第一诅咒§d的方法：");
                info.add("§5- 使§6第一诅咒§5的影响减少 §665%");
            } else info.add(HOLD_SHIFT);
            indicateCursedOnesOnly(info, player);
            return;
        }

        // ---- AMULETS ----
        if ("unwitnessed_amulet".equals(k)) {
            info.add("");
            if (shift) {
                info.add("§5它将会和第一个拿起它的人");
                info.add("§5永远的绑定在一起");
                info.add("§5它所绑定的人");
                info.add("§5命运将被注定");
            } else info.add("§5按住 §6Shift §5查看详情。");
            return;
        }
        if ("ascension_amulet".equals(k)) {
            info.add("");
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5当你在装备了它或者在");
                info.add("§5将其放在物品栏中的情况下死亡，");
                info.add("§5它会完整守护你的§6全部物品、护甲与饰品§5。");
            }
            info.add("");
            info.add("§6+3.0 §d攻击伤害");
            info.add("§6+20% §d冲刺速度");
            info.add("§6+20% §d伤害抗性与跳跃强化");
            info.add("§6+35% §d爆炸与击退抗性");
            info.add("§6+1 §d自然生命恢复");
            info.add("§6+15% §d生命窃取");
            info.add("§6+25% §d游泳速度与水下呼吸");
            return;
        }
        if ("eldritch_amulet".equals(k)) {
            info.add("");
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5当你死亡时，你将保留你的全部物品栏与饰品");
                info.add("§5但 §6经验§5 与 §6灵魂碎片");
                info.add("§5将会正常失去");
                info.add("§5免疫§6凋零§5与§6虚弱§5效果的折磨");
            }
            info.add("");
            info.add("§6+25% §d对怪物攻击伤害");
            indicateWorthyOnesOnly(info, player);
            return;
        }
        if ("deception_amulet".equals(k)) {
            info.add("");
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5平息§6第二诅咒§5引发的中立生物敌意，");
                info.add("§5使周围的野狼与僵尸猪人不再主动以你为目标。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("insignia".equals(k)) {
            info.add("");
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5在§6铁砧§5重命名以铭刻你的徽记");
                info.add("§5当生命值低于 §645%§5 时持续获得§6生命恢复§5。");
            }
            return;
        }
        if ("despair_insignia".equals(k)) {
            info.add("");
            info.add("§d可能与平时有点不同");
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5随着你损失的生命值比例提高，");
                info.add("§5攻击伤害与挖掘速度最高增加 §6+60%§5。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }

        // ---- 14 SPELLSTONES ----
        if ("golem_heart".equals(k)) {
            addSpellstoneTooltip(info, shift, "岩铁之躯：获得 8 秒抗性提升 III", 25,
                    "§5- §6+4§d 护甲点数",
                    "§5- 如果你不穿任何护甲，则 §6+8§d 护甲点数",
                    "§5- §6+20%§d 近战伤害抗性",
                    "§5- 免疫挤压和击退",
                    "§5- 受到的 §6魔法伤害§5 增加");
            info.add("§7获取：地牢战利品箱（5%）");
            return;
        }
        if ("blazing_core".equals(k)) {
            addSpellstoneTooltip(info, shift, "烈焰新星：引燃并轰击周围敌人", 25,
                    "§5- 免疫火焰伤害",
                    "§5- 免疫熔岩伤害并自动熄灭灼烧",
                    "§5- 点燃近战攻击你的敌人",
                    "§5- 增加你受到的水生生物与水中攻击伤害");
            info.add("§7获取：下界要塞战利品箱（15%）");
            return;
        }
        if ("ocean_stone".equals(k)) {
            addSpellstoneTooltip(info, shift, "深海漩涡：牵引并重创周围敌人", 25,
                    "§5- 水下呼吸",
                    "§5- 在水中获得§6夜视§5",
                    "§5- 获得§6水下速掘§5附魔效果",
                    "§5- 在水下时抵消水中阻力",
                    "§5- 大幅提高游泳速度",
                    "§5- 增加受到的§6火焰伤害");
            info.add("§7获取：沙漠神殿（15%）/ 沼泽小屋（25%）战利品箱");
            return;
        }
        if ("angel_blessing".equals(k)) {
            addSpellstoneTooltip(info, shift, "向你视野的方向高速推进冲刺", 4,
                    "§5- 免疫掉落伤害",
                    "§5- §635%§d 概率§5 偏转弹射物",
                    "§5- 你受到 §6凋零 §5和 §6虚空 §5的伤害增加");
            return;
        }
        if ("eye_of_nebula".equals(k)) {
            addSpellstoneTooltip(info, shift, "传送到你注视的生物身后", 12,
                    "§5- 增加 §630%§d 魔法抗性",
                    "§5- 使用主动技能后你的下一次攻击",
                    "§5  附带 §6+75%§d 的伤害",
                    "§5- 当你在水中时，你将受到额外伤害");
            return;
        }
        if ("void_pearl".equals(k)) {
            addSpellstoneTooltip(info, shift, "虚空奇点：重创周围生物并施加凋零 III 与失明", 30,
                    "§5- 你不会感到饥饿",
                    "§5  但生命恢复很慢",
                    "§5- 不再需要呼吸空气",
                    "§5- 免疫窒息与虚空坠落伤害（坠入虚空自动拉回安全高度）");
            return;
        }
        if ("the_cube".equals(k)) {
            addSpellstoneTooltip(info, shift, "非欧相位：净化负面状态、震退周围生物并获得抗性提升 III", 18,
                    "§5- §d+1§6 时运等级",
                    "§5- 任何威力大于 §625 点§5的伤害都会被锁定上限并反弹超额伤害",
                    "§5- §d35% §6概率§5偏转来袭的弹射物");
            indicateWorthyOnesOnly(info, player);
            return;
        }
        if ("enigmatic_item".equals(k)) {
            addSpellstoneTooltip(info, shift, "创世星爆：毁灭性的真实神罚降临周围敌人并恢复生命", 5,
                    "§5- 免疫窒息，摔落，碰撞，",
                    "§5  挤压，饥饿，虚空，荆棘，",
                    "§5  火焰和熔岩等一切伤害",
                    "§5- 免疫所有负面状态效果",
                    "§5- 给予你自由飞行能力");
            return;
        }
        if ("lost_engine".equals(k)) {
            addSpellstoneTooltip(info, shift, "超载驱动：10 秒速度 III、急迫 III 与力量 II", 30,
                    "§5- 提升机动能力，免疫缓慢、挖掘疲劳与虚弱",
                    "§5- 增加受到的§d魔法伤害",
                    "§5- 受到的§d闪电伤害§5将变得十分致命");
            info.add("§7获取：废弃矿井运输矿车箱（10%）");
            return;
        }
        if ("forgotten_ice".equals(k)) {
            addSpellstoneTooltip(info, shift, "将周围的生物冻结并造成大量伤害", 25,
                    "§5- 冻结攻击你的生物",
                    "§5- 对§d减速/冻结§5的目标造成 §6+25%§5 更多伤害",
                    "§5- 增加 §630%§d 弹射物抗性",
                    "§5- 增加受到的§d火焰伤害§5和§d摔落伤害");
            info.add("§7获取：要塞战利品箱（15%）");
            return;
        }
        if ("revival_leaf".equals(k)) {
            addSpellstoneTooltip(info, shift, "净化负面状态、恢复生命并催熟周围作物", 25,
                    "§5- 缓慢自然生命恢复",
                    "§5- 免疫§d凋零§5、§d中毒§5和§d饥饿§5效果",
                    "§5- 周围的作物生长加快",
                    "§5- 增加受到的§d火焰伤害§5和§d弹射物伤害");
            info.add("§7获取：丛林神庙战利品箱（20%）");
            return;
        }
        if ("etherium_core".equals(k)) {
            addSpellstoneTooltip(info, shift, "启动以太护盾 10 秒（按住 Shift + [N] 切换护甲可见性）", 30,
                    "§5- §6+4§5 护甲值",
                    "§5- §6+20%§5 挖掘速度",
                    "§5- 护盾开启期间提供 §660%§5 伤害减免并反弹弹射物");
            return;
        }
        if ("illusion_lantern".equals(k)) {
            addSpellstoneTooltip(info, shift, "幻影迷雾：致盲迟缓周围敌怪并获得隐身与加速", 25,
                    "§5- 常驻§d夜视§5视野",
                    "§5- 扰乱周围敌怪索敌");
            return;
        }
        if ("primeval_cube".equals(k)) {
            info.add("§5无用的石头…");
            addSpellstoneTooltip(info, shift, "原初坍缩：对周围释放 22 点真实空间伤害并获得抗性提升 IV", 20,
                    "§5- §6+25%§d 全部攻击伤害",
                    "§5- 任何威力大于 §618 点§5的伤害都会被锁定上限并反弹超额伤害");
            indicateWorthyOnesOnly(info, player);
            return;
        }

        // ---- 14 SCROLLS ----
        if ("xp_scroll".equals(k) || "cursed_xp_scroll".equals(k)) {
            NBTTagCompound tag = stack != null ? stack.getTagCompound() : null;
            int xp = tag != null ? tag.getInteger("StoredXP") : 0;
            int mode = tag != null ? tag.getInteger("XPMode") : 0;
            String mStr = mode == 1 ? "§6吸收" : (mode == 2 ? "§6释放" : "§6已停用");
            info.add("");
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5可以存储无限量的经验。");
                info.add("§5拿着的时候按住 §6Shift§5 并§6右击§5");
                info.add("§5（或佩戴时按住 §6Shift + [O]§5）切换激活模式。");
                info.add("§5在§6吸收§5模式下，卷轴会持续吸收你的经验；");
                info.add("§5而§6释放§5模式则会将储存的经验返还给你。");
                if ("cursed_xp_scroll".equals(k)) {
                    int pct = Math.min(40, (xp / 1000) * 2);
                    info.add("");
                    info.add("§5每储存 §61000§5 点经验提升 §6+2%§5 攻击与挖掘速度（上限 §6+40%§5）。");
                    info.add("§d当前加成：§6+" + pct + "%");
                }
            }
            info.add("");
            info.add("§d模式：" + mStr);
            info.add("§d储存的经验：");
            info.add("§6" + xp + " 点");
            if ("cursed_xp_scroll".equals(k)) indicateCursedOnesOnly(info, player);
            return;
        }
        if ("escape_scroll".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5当你遭受致命伤害时，消耗自身避免死亡，");
                info.add("§5并将你瞬间传送回床上或§6世界出生点§5。");
            }
            return;
        }
        if ("heaven_scroll".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5免疫摔落伤害，");
                info.add("§5并为你压制§6七咒之戒§5的失眠症，使你可以正常入睡。");
            }
            return;
        }
        if ("fabulous_scroll".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5给予你自由飞行的能力，");
                info.add("§5免疫摔落伤害，并完全解除§6七咒之戒§5的失眠症。");
            }
            return;
        }
        if ("cursed_scroll".equals(k)) {
            int cnt = player != null ? EnigmaticCore.countCursedRelics(player) : 0;
            int bonus = cnt * 6;
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6+6% §d攻击伤害");
                info.add("§6+6% §d挖掘速度");
                info.add("§5这些效果将乘以你当前");
                info.add("§5所佩戴的诅咒遗物数量。");
                info.add("");
                info.add("§d当前效果：");
                info.add("§6+" + bonus + "% §d攻击伤害");
                info.add("§6+" + bonus + "% §d挖掘速度");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("avarice_scroll".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6+1§d 时运等级");
                info.add("§5使§6僵尸猪人§5对你保持中立，即使有§6第二诅咒§5。");
                info.add("§5击杀怪物时有概率额外掉落§6绿宝石碎片§5或§6金粒§5。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("cosmic_scroll".equals(k)) {
            info.add("");
            if (!shift) {
                info.add("§5看到失去信仰令我无比心痛，但愿它");
                info.add("§5不会在那些信仰仍存的人心中埋下猜忌的种子。");
                info.add("");
                info.add(HOLD_SHIFT);
            } else {
                info.add("§6+1 §d幸运");
                info.add("§6+1 §d奥秘卷轴栏位");
                info.add("§5夜晚星光下全属性强化：");
                info.add("§6+25% §d攻击伤害");
                info.add("§5持续获得§6抗性提升§5与§6生命恢复§5。");
            }
            return;
        }
        if ("night_scroll".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5在黑夜中装备后：");
                info.add("§5- 获得持续§6夜视§5效果");
                info.add("§5- §6+30% §d攻击伤害");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("survivor_scroll".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5在生存旅途中稳固生机，减缓体能消耗。");
            }
            return;
        }
        if ("explorer_scroll".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5常驻§6速度 I§5 机动提升，助你跋涉四方。");
            }
            return;
        }
        if ("hunter_scroll".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6+30% §d弓箭与弹射物伤害");
            }
            return;
        }
        if ("thunder_scroll".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5免疫§d闪电伤害§5");
                info.add("§5攻击目标时有 §625%§5 概率召唤§6落雷§5打击目标。");
            }
            return;
        }
        if ("violence_scroll".equals(k)) {
            info.add("");
            if (!shift) {
                info.add("§5这是一个不可直面的诅咒存在");
                info.add("§5无论那些诅咒带来的是幸运、痛苦还是贫困");
                info.add("§5他们已经失去太多原本属于他们的事物");
                info.add("§5以至对于战斗——将变得义无反顾");
                info.add("");
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5对已受伤的目标（生命低于 §685%§5）额外造成 §6+35%§5 伤害");
                info.add("§5修正§6第四诅咒§5，使其负面影响§d减半§5。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }

        // ---- 8 CHARMS / EMBLEMS ----
        if ("monster_charm".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6+25% §5对亡灵与敌对生物的§d伤害");
                info.add("§6+1 §d抢夺等级");
            }
            return;
        }
        if ("mining_charm".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6+30%§d 挖掘速度");
                info.add("§6+1§d 时运等级");
                info.add("§6+1§d 触及距离");
            }
            return;
        }
        if ("berserk_charm".equals(k)) {
            float miss = 0.0F;
            if (player != null && player.getMaxHealth() > 0.0F) {
                miss = Math.max(0.0F, 1.0F - (player.getHealth() / player.getMaxHealth()));
            }
            int curDmg = Math.round(miss * 80.0F);
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6+0.8% §d攻击伤害 §5（每损失 1% 生命值）");
                info.add("§5效果将乘以你当前所损失的生命值百分比。");
                info.add("");
                info.add("§d当前效果：");
                info.add("§6+" + curDmg + "% §d攻击伤害");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("hell_blade_charm".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5- 盔甲效力降低 §650%§5。");
                info.add("§5- 近战攻击附加 §6+3.5§5 点伤害并引燃目标。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("scorched_charm".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5使佩戴者免疫火焰与熔岩伤害");
                info.add("§5接触火焰或熔岩时自动熄灭并获得生命恢复效果。");
            }
            return;
        }
        if ("adventure_charm".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6+15% §d攻击伤害");
                info.add("§6+15% §d挖掘速度");
                info.add("§5佩戴期间常驻§6速度 I§5 增益。");
            }
            return;
        }
        if ("forger_gem".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6+1§d 护符栏位");
                info.add("§5佩戴期间每 §66 秒§5自动修补手持装备与全身护甲耐久");
                info.add("§4与【无暇锻造之石】互斥，二者只能同时佩戴一个。");
            }
            return;
        }
        if ("forger_crystal".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6+1§d 护符栏位");
                info.add("§5佩戴期间每 §62 秒§5高速自动修补手持装备与全身护甲耐久");
                info.add("§4与【锻造者的宝石】互斥，二者只能同时佩戴一个。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }

        // ---- 25 UTILITY RELICS, TRANSPOSERS & GUIDES ----
        if ("cursed_stone".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5带上此石头靠近§6熔岩§5并右击，");
                info.add("§5你所佩戴的§6七咒之戒§5");
                info.add("§5将会被一同永久焚毁移除。");
                info.add("§4此操作无法撤销。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("bless_stone".equals(k)) {
            info.add("");
            if (!shift) {
                info.add("§4独属于坚韧者的救赎仪式...");
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5放在物品栏中承受致命一击（或佩戴七咒之戒时直接§6右击§5），");
                info.add("§5你所佩戴的§6七咒之戒§5将");
                info.add("§5会转变为§6救赎之戒§5。");
                info.add("§4此操作无法撤销。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("soul_crystal".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6右击§5吸收水晶，");
                info.add("§5并恢复一颗破裂的§6灵魂水晶§5（找回生命上限）。");
            }
            info.add("§7获取：佩戴七咒之戒死亡时原地掉落（上限 7 颗）");
            return;
        }
        if ("soul_compass".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6右击§5感应并指向你上一次陨落与§6灵魂水晶§5所在的坐标。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("recall_potion".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5将你送回床上或§6世界出生点§5。");
            }
            return;
        }
        if ("twisted_mirror".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5凝视镜子回到床上，");
                info.add("§5若无，则会传送到§6世界出生点§5（无限次使用）。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("mending_mixture".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5与任意工具、武器或盔甲在");
                info.add("§5工作台中合成（或直接§6右击§5），可完全修复其耐久。");
            }
            return;
        }
        if ("enchantment_transposer".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5在合成栏中与附魔物品合成（或直接§6右击§5）时");
                info.add("§5会将目标物品的一项附魔转移到自身，且原物品完好保留。");
                info.add("§5自身则会变成对应的§6附魔书§5。");
            }
            return;
        }
        if ("bless_amplifier".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5在合成栏中与附魔物品或附魔书合成（或直接§6右击§5）时");
                info.add("§5会将目标物品的最高附魔等级提升 §6+1§5。");
                info.add("§5能够突破常规附魔等级上限（最高 §6X 级§5）。");
            }
            return;
        }
        if ("infinimeal".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5作用类似于无限§6骨粉§5。");
                info.add("§6右击§5瞬间催熟周围 §65x5§5 范围内的农作物。");
            }
            return;
        }
        if ("mega_sponge".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6右击§5瞬间吸收周围 §67x7x7§5 范围内的水体。");
            }
            return;
        }
        if ("void_stone".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6潜行状态下右击§5，");
                info.add("§5立即销毁物品栏内所有圆石、泥土与沙砾杂物。");
            }
            return;
        }
        if ("extradimensional_eye".equals(k)) {
            NBTTagCompound tag = stack != null ? stack.getTagCompound() : null;
            info.add("");
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5按住 §6Shift 并右击§5绑定到你所站立的位置。");
                info.add("§5随后直接 §6右击§5 即可折跃传送回该位置（位于同一维度）。");
            }
            if (tag != null && tag.hasKey("BoundY")) {
                int dim = tag.getInteger("BoundDim");
                String dimStr = dim == 0 ? "§2主世界" : (dim == -1 ? "§4地狱/下界" : ("§5维度 " + dim));
                info.add("");
                info.add("§d绑定位置：");
                info.add("§d- X: §6" + tag.getInteger("BoundX"));
                info.add("§d- Y: §6" + tag.getInteger("BoundY"));
                info.add("§d- Z: §6" + tag.getInteger("BoundZ"));
                info.add("§6维度：" + dimStr);
            }
            return;
        }
        if ("enchanter_pearl".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6右击§5使用，无需经验与青金石，");
                info.add("§5直接为快捷栏首件未附魔装备注入高阶随机附魔。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("guardian_heart".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6右击§5激发深海守卫威压，");
                info.add("§5震击周围 §67 格§5内的敌对生物并施加挖掘疲劳。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("totem_of_malice".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5当在物品栏内时：");
                info.add("§5可以避免一次死亡并恢复 §650%§5 生命值，");
                info.add("§5触发时对周围生物造成 §618.0§5 点真实怨念伤害。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("animal_guidebook".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5放在物品栏中时，你的攻击");
                info.add("§5不会误伤已驯服的宠物。");
                info.add("§d修正§6第二诅咒§d的方法：");
                info.add("§5- 可驯服的生物对你保持中立");
            }
            return;
        }
        if ("ode_to_living".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5放在物品栏中时，你的攻击不会误伤宠物。");
                info.add("§d修正§6第二诅咒§d的方法：");
                info.add("§5- 中立动物不会主动攻击你。");
                info.add("§6右击§5治愈自身与周围所有驯服宠物的生命。");
            }
            return;
        }
        if ("hunter_guidebook".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5放在物品栏中时，");
                info.add("§5使你的狩猎攻击伤害提升 §6+15%§5。");
            }
            return;
        }
        if ("sanguinary_handbook".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5放在物品栏中时：");
                info.add("§6+20%§d 攻击伤害");
                info.add("§6+15%§d 生命窃取");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("false_justice".equals(k)) {
            info.add("");
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5放在物品栏（或古旧书袋）中时：");
                info.add("§5- 你受到的伤害全部转为真实伤害。");
                info.add("§5- 你造成的伤害全部转为真实伤害。");
            }
            indicateCursedOnesOnly(info, player);
            return;
        }
        if ("antique_bag".equals(k)) {
            info.add("");
            if (!shift) {
                info.add(HOLD_SHIFT);
            } else {
                info.add("§5类似于末影箱的书籍容器（§6右击§5打开）");
                info.add("§5放入其中的书会视作在物品栏中并获得其被动效果");
                info.add("§5该物品放入末影箱后依旧起效");
            }
            if (player != null) {
                EnigmaticPlayerData pd = EnigmaticPlayerData.get(player);
                StringBuilder sb = new StringBuilder();
                int count = 0;
                for (int i = 0; i < pd.antiqueBagBooks.length; i++) {
                    if (pd.antiqueBagBooks[i] != null) {
                        if (count > 0) sb.append("§5, ");
                        sb.append("§6").append(pd.antiqueBagBooks[i].getDisplayName());
                        count++;
                    }
                }
                if (count > 0) {
                    info.add("");
                    info.add("§d已存放书籍 (" + count + "/9)：" + sb.toString());
                }
            }
            return;
        }
        if ("void_tome".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5使用以永久获得 §6+1 §d奥秘卷轴栏位§5");
            }
            return;
        }
        if ("tattered_tome".equals(k) || "withered_tome".equals(k) || "corrupted_tome".equals(k)) {
            info.add("");
            if (!shift) {
                info.add("§5无情时光匆匆流逝，");
                info.add("§5书内的许多页面已被破坏，又或者已经难以阅读。");
                info.add("§5但它仍可能包含一些");
                info.add("§5很有用的古代学术资料和研究。");
                info.add("");
                info.add("§6右击§5研读解析书中遗物");
            } else {
                info.add("§6右击§5解读此古籍，可获得附魔书、秘法卷轴或珍稀遗物。");
            }
            if ("tattered_tome".equals(k)) {
                info.add("§7获取：地牢/废弃矿井/要塞战利品箱");
            } else if ("withered_tome".equals(k)) {
                info.add("§7获取：佩戴七咒或救赎之戒击杀凋灵掉落");
            } else if ("corrupted_tome".equals(k)) {
                info.add("§7获取：下界要塞/要塞战利品箱，或下界敌对生物掉落");
            }
            return;
        }

        // ---- 20 CRAFTING & BOSS MATERIALS ----
        if ("earth_heart".equals(k)) {
            info.add("§5被受诅咒之存在轻微污染了。");
        } else if ("twisted_heart".equals(k)) {
            info.add("§5被受诅咒之存在污染了。");
            indicateCursedOnesOnly(info, player);
        } else if ("earth_heart_fragment".equals(k)) {
            info.add("§7获取：地牢/废弃矿井/要塞战利品箱（25%）");
        } else if ("evil_essence".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5§6凋灵§5之魂中那原始未精炼的能量");
                info.add("§5缓缓渗溢而出，凝结为此物。");
                info.add("§5（击杀§6凋灵§5专属掉落）");
            }
            indicateCursedOnesOnly(info, player);
        } else if ("evil_ingot".equals(k) || "pure_heart".equals(k) || "sacred_crystal".equals(k) || "soul_dust".equals(k)) {
            if (shift && item.descLine1 != null && !item.descLine1.isEmpty()) {
                info.add("§5" + item.descLine1);
            }
            indicateCursedOnesOnly(info, player);
        } else if ("abyssal_heart".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§5此物超脱三界，亵渎至极，不可理解，令万物陷入癫狂。");
                info.add("§5未曾有如此存在凝视此世。");
                info.add("§5世界因其视线而战栗。");
                info.add("§5它是活物。它在注视着你。");
            }
            indicateWorthyOnesOnly(info, player);
        } else if ("cosmic_heart".equals(k)) {
            info.add("§5被建筑师亲自选召的人亲临，");
            info.add("§5可以放大它的力量。");
        } else if ("golden_ring".equals(k)) {
            info.add("");
            if (!shift) info.add(HOLD_SHIFT);
            else {
                info.add("§6+1 §d幸运");
                boolean cursed = player != null && EnigmaticCore.isCursed(player)
                        && !BaublesBridge.hasEquipped(player, EnigmaticItems.avariceScroll);
                if (cursed) {
                    info.add("§5§m装备时，§6§m僵尸猪人§5§m对你中立。");
                } else {
                    info.add("§5装备时，§6僵尸猪人§5对你中立。");
                }
            }
        } else if (item.descLine1 != null && !item.descLine1.isEmpty()) {
            info.add("§5" + item.descLine1);
        }
    }
}
