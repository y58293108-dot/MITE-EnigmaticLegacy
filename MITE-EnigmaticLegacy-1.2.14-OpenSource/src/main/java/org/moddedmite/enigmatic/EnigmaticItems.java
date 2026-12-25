package org.moddedmite.enigmatic;

import net.minecraft.Block;
import net.minecraft.CreativeTabs;
import net.minecraft.EnumRarity;
import net.minecraft.Item;
import net.minecraft.MapColor;
import net.minecraft.Material;
import net.xiaoyu233.fml.api.item.CustomMaterial;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

public final class EnigmaticItems {
    public static class EnigmaticMaterial extends CustomMaterial {
        private final float damageVsEntity;
        public EnigmaticMaterial(String name, MapColor color, float efficiency, float dmgVsEntity) {
            super(name, color, efficiency);
            this.damageVsEntity = dmgVsEntity;
        }
        @Override
        public float getDamageVsEntity() {
            return this.damageVsEntity;
        }
    }

    public static final Material ETHERIUM = new EnigmaticMaterial("etherium", MapColor.diamondColor, 18.0F, 8.0F)
            .setDurability(52.0F)
            .setEnchantability(28)
            .setMinHarvestLevel(4)
            .setMetal(false)
            .setHarmedByLava(false)
            .setHarmedByAcid(false);

    public static final Material NEFARIOUS = new EnigmaticMaterial("nefarious", MapColor.obsidianColor, 16.0F, 7.5F)
            .setDurability(44.0F)
            .setEnchantability(32)
            .setMinHarvestLevel(4)
            .setMetal(false)
            .setHarmedByLava(false)
            .setHarmedByAcid(false);

    public static CreativeTabs TAB = EnigmaticCreativeTabBridge.createTab();
    public static final java.util.List<Item> REGISTERED_ITEMS = new java.util.ArrayList<Item>();
    public static final java.util.List<Block> REGISTERED_BLOCKS = new java.util.ArrayList<Block>();

    public static void initTab() {
        if (TAB == null) {
            TAB = EnigmaticCreativeTabBridge.createTab();
        }
    }

    // Blocks (7)
    public static Block etheriumOre, etheriumBlock, astralBlock;

    // Materials (20)
    public static Item ironRing, goldenRing, thiccScroll, darkestScroll, enderRod, astralDust;
    public static Item etheriumScraps, etheriumIngot, etheriumNugget;
    public static Item earthHeartFragment, earthHeart, twistedHeart, pureHeart;
    public static Item evilEssence, evilIngot, cosmicHeart, abyssalHeart;
    public static Item ichorDroplet, sacredCrystal, soulDust;

    // Rings (9)
    public static ItemEnigmaticRelic cursedRing, blessRing, magnetRing, superMagnetRing, enderRing;
    public static ItemEnigmaticRelic desolationRing, quartzRing, avariceRing, earthPromise;

    // Amulets (7) & Elytras (2 -> ItemEnigmaticElytra)
    public static ItemEnigmaticRelic unwitnessedAmulet, enigmaticAmulet, ascensionAmulet, eldritchAmulet;
    public static ItemEnigmaticRelic deceptionAmulet, insignia, despairInsignia;
    public static Item enigmaticElytra, chaosElytra;

    // Spellstones (14)
    public static ItemEnigmaticRelic golemHeart, blazingCore, oceanStone, angelBlessing, eyeOfNebula, voidPearl;
    public static ItemEnigmaticRelic theCube, enigmaticItem, lostEngine, forgottenIce, revivalLeaf;
    public static ItemEnigmaticRelic etheriumCore, illusionLantern, primevalCube;

    // Scrolls (14)
    public static ItemEnigmaticRelic xpScroll, cursedXpScroll, escapeScroll, heavenScroll, fabulousScroll;
    public static ItemEnigmaticRelic cursedScroll, avariceScroll, cosmicScroll, nightScroll, survivorScroll;
    public static ItemEnigmaticRelic explorerScroll, hunterScroll, thunderScroll, violenceScroll;

    // Emblems / Charms (8)
    public static ItemEnigmaticRelic monsterCharm, miningCharm, berserkCharm, hellBladeCharm;
    public static ItemEnigmaticRelic scorchedCharm, adventureCharm, forgerGem, forgerCrystal;

    // Armor & Etherium Tools (10)
    public static Item etheriumHelmet, etheriumChestplate, etheriumLeggings, etheriumBoots;
    public static Item etheriumPickaxe, etheriumAxe, etheriumShovel, etheriumSword, etheriumScythe, astralBreaker;

    // Legendary Weapons, Tomes, Bow & Scepter (16 — removed quartz_scepter & annihilating_sword)
    public static Item theAcknowledgment, theTwist, theInfinitum, theBless;
    public static Item falseJustice, forbiddenAxe, enderSlayer, eldritchPan, theJudgement, infernalShield;
    public static Item disasterSword, dragonBow, astralSpear, ichorSpear, evilDagger, extradimensionalScepter;

    // Foods & Potions (11)
    public static Item forbiddenFruit, redemptionPotion, unholyGrail, astralFruit, ichorBottle;
    public static Item twistedPotion, blessPotion, astralPotion, ichorCurseBottle, ichoroot, astralPotato;

    // Utility Relics, Transposers & Guides (25 — removed curse_transposer)
    public static ItemEnigmaticRelic voidTome, soulCrystal, soulCompass, cursedStone, blessStone;
    public static ItemEnigmaticRelic recallPotion, twistedMirror, mendingMixture;
    public static ItemEnigmaticRelic enchantmentTransposer, blessAmplifier;
    public static ItemEnigmaticRelic infinimeal, megaSponge, voidStone, extradimensionalEye, enchanterPearl;
    public static ItemEnigmaticRelic guardianHeart, totemOfMalice;
    public static Item enigmaticEyeDormant, enigmaticEyeActive;
    public static ItemEnigmaticRelic animalGuidebook, odeToLiving, hunterGuidebook, sanguinaryHandbook;
    public static ItemEnigmaticRelic antiqueBag, tatteredTome, witheredTome, corruptedTome;

    private EnigmaticItems() {}

    private static ItemEnigmaticRelic makeBauble(int id, Material mat, String tex, int cat, String l1, String l2) {
        if (BaublesBridge.HAS_BAUBLES) {
            return new ItemEnigmaticBauble(id, mat, tex, cat, l1, l2);
        }
        return new ItemEnigmaticRelic(id, mat, tex, cat, 1, l1, l2);
    }

    private static <T extends Item> T reg(ItemRegistryEvent ev, String name, T item, CreativeTabs fallbackTab) {
        CreativeTabs targetTab = (TAB != null && EnigmaticCreativeTabBridge.HAS_GLACIER_TABS) ? TAB : fallbackTab;
        ev.register(EnigmaticModInit.MOD_ID, EnigmaticModInit.MOD_ID + ":" + name, "enigmatic." + name, item, targetTab);
        if (!REGISTERED_ITEMS.contains(item)) {
            REGISTERED_ITEMS.add(item);
        }
        return item;
    }

    private static Block regBlock(ItemRegistryEvent ev, String name, Block blk) {
        CreativeTabs targetTab = (TAB != null && EnigmaticCreativeTabBridge.HAS_GLACIER_TABS) ? TAB : CreativeTabs.tabBlock;
        blk.setUnlocalizedName("enigmatic." + name);
        blk.setCreativeTab(targetTab);
        ev.registerItemBlock(EnigmaticModInit.MOD_ID, EnigmaticModInit.MOD_ID + ":" + name, "enigmatic." + name, blk);
        if (blk.blockID >= 0 && blk.blockID < Item.itemsList.length && Item.itemsList[blk.blockID] != null) {
            Item.itemsList[blk.blockID].setCreativeTab(targetTab);
        }
        if (!REGISTERED_BLOCKS.contains(blk)) {
            REGISTERED_BLOCKS.add(blk);
        }
        return blk;
    }

    public static void registerAll(ItemRegistryEvent ev) {
        // Blocks
        etheriumOre = regBlock(ev, "etherium_ore", new BlockEnigmatic(IdUtil.getNextBlockID(), Material.stone, "etherium_ore", 4.5F, 50.0F, 0.4F).setMinHarvestLevel(4));
        etheriumBlock = regBlock(ev, "etherium_block", new BlockEnigmatic(IdUtil.getNextBlockID(), Material.stone, "etherium_block", 6.0F, 2000.0F, 0.5F).setMinHarvestLevel(4));
        astralBlock = regBlock(ev, "astral_block", new BlockEnigmatic(IdUtil.getNextBlockID(), Material.quartz, "astral_block", 2.5F, 25.0F, 0.85F));

        // Materials
        ironRing = reg(ev, "iron_ring", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.quartz, "iron_ring", 0, 8, "基础金属戒托，用于锻造各类魔力指环", ""), CreativeTabs.tabMaterials);
        goldenRing = reg(ev, "golden_ring", makeBauble(IdUtil.getNextItemID(), Material.diamond, "golden_ring", ItemEnigmaticRelic.CAT_RING, "", ""), CreativeTabs.tabCombat);
        thiccScroll = reg(ev, "thicc_scroll", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.paper, "thicc_scroll", 0, 16, "柔韧秘法羊皮卷，所有魔法卷轴的基底", ""), CreativeTabs.tabMaterials);
        darkestScroll = reg(ev, "darkest_scroll", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.paper, "darkest_scroll", 0, 16, "浸染暗影墨汁的禁忌卷轴基底", "").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabMaterials);
        enderRod = reg(ev, "ender_rod", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.obsidian, "ender_rod", 0, 8, "凝缩末影能量的武器与权杖握柄", ""), CreativeTabs.tabMaterials);
        astralDust = reg(ev, "astral_dust", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.glowstone, "astral_dust", 0, 16, "闪烁星界微光的秘尘", "").setRarityLevel(EnumRarity.rare, true), CreativeTabs.tabMaterials);
        etheriumScraps = reg(ev, "etherium_scraps", new ItemEnigmaticRelic(IdUtil.getNextItemID(), ETHERIUM, "etherium_scraps", 0, 8, "远古以太矿晶残片，可熔炼或锻合为以太锭", "").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabMaterials);
        etheriumIngot = reg(ev, "etherium_ingot", new ItemEnigmaticRelic(IdUtil.getNextItemID(), ETHERIUM, "etherium_ingot", 0, 8, "超越凡铁与艾德曼的星界神金", "").setRarityLevel(EnumRarity.epic, false), CreativeTabs.tabMaterials);
        etheriumNugget = reg(ev, "etherium_nugget", new ItemEnigmaticRelic(IdUtil.getNextItemID(), ETHERIUM, "etherium_nugget", 0, 32, "精炼以太金粒", "").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabMaterials);
        earthHeartFragment = reg(ev, "earth_heart_fragment", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.emerald, "earth_heart_fragment", 0, 16, "深层岩脉与地底遗迹孕育的大地灵片", ""), CreativeTabs.tabMaterials);
        earthHeart = reg(ev, "earth_heart", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.emerald, "earth_heart", 0, 4, "律动着大地脉搏的核心宝玉", "").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabMaterials);
        twistedHeart = reg(ev, "twisted_heart", new ItemEnigmaticRelic(IdUtil.getNextItemID(), NEFARIOUS, "twisted_heart", 0, 4, "被七重诅咒扭曲蜕变的邪异核心", "").setRarityLevel(EnumRarity.rare, true), CreativeTabs.tabMaterials);
        pureHeart = reg(ev, "pure_heart", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.diamond, "pure_heart", 0, 4, "涤尽一切污秽的纯粹圣心", "").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabMaterials);
        evilEssence = reg(ev, "evil_essence", new ItemEnigmaticRelic(IdUtil.getNextItemID(), NEFARIOUS, "evil_essence", 0, 16, "唯有讨伐凋灵（Wither）方可夺取的极恶本源精髓", "").setRarityLevel(EnumRarity.rare, true), CreativeTabs.tabMaterials);
        evilIngot = reg(ev, "evil_ingot", new ItemEnigmaticRelic(IdUtil.getNextItemID(), NEFARIOUS, "evil_ingot", 0, 8, "极恶精髓浇铸而成的诅咒神铁", "").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabMaterials);
        cosmicHeart = reg(ev, "cosmic_heart", new ItemEnigmaticRelic(IdUtil.getNextItemID(), ETHERIUM, "cosmic_heart", 0, 4, "倒映群星生灭的寰宇核心", "").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabMaterials);
        abyssalHeart = reg(ev, "abyssal_heart", new ItemEnigmaticRelic(IdUtil.getNextItemID(), NEFARIOUS, "abyssal_heart", 0, 4, "来自虚空深渊尽头的搏动之核", "").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabMaterials);
        ichorDroplet = reg(ev, "ichor_droplet", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.diamond, "ichor_droplet", 0, 16, "蕴含不朽神性的金色灵液滴", "").setRarityLevel(EnumRarity.rare, true), CreativeTabs.tabMaterials);
        sacredCrystal = reg(ev, "sacred_crystal", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.diamond, "sacred_crystal", 0, 16, "救赎圣光凝华而成的神圣灵晶", "").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabMaterials);
        soulDust = reg(ev, "soul_dust", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.glowstone, "soul_dust", 0, 16, "由灵魂沙与烈焰能量提炼的灵魂粉", ""), CreativeTabs.tabMaterials);

        // Rings (9)
        cursedRing = reg(ev, "cursed_ring", makeBauble(IdUtil.getNextItemID(), Material.diamond, "cursed_ring", ItemEnigmaticRelic.CAT_RING,
                "佩戴后灵魂绑定且无法取下：承受七重苦难诅咒，亦获七重禁忌恩赐",
                "抢夺/时运+1、双倍经验、按 O 开启末影箱、解锁全部诅咒与至高遗物").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabCombat);
        blessRing = reg(ev, "bless_ring", makeBauble(IdUtil.getNextItemID(), Material.diamond, "bless_ring", ItemEnigmaticRelic.CAT_RING,
                "由七咒之戒经【神圣之石】涤罪升华而成：免除七咒负面，保留全部恩赐",
                "额外获得 20% 伤害减免与生命复苏，可自由驾驭神圣与至高遗物").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabCombat);
        magnetRing = reg(ev, "magnet_ring", makeBauble(IdUtil.getNextItemID(), Material.quartz, "magnet_ring", ItemEnigmaticRelic.CAT_RING,
                "自动牵引周围 8 格内的掉落物与经验球", "按住潜行键时暂停吸附"), CreativeTabs.tabTools);
        superMagnetRing = reg(ev, "super_magnet_ring", makeBauble(IdUtil.getNextItemID(), Material.diamond, "super_magnet_ring", ItemEnigmaticRelic.CAT_RING,
                "瞬间将周围 16 格内的掉落物与经验球折跃至身边", "按住潜行键时暂停折跃").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabTools);
        enderRing = reg(ev, "ender_ring", makeBauble(IdUtil.getNextItemID(), Material.obsidian, "ender_ring", ItemEnigmaticRelic.CAT_RING,
                "随时随地按下 [O] 键即可开启随身末影箱", ""), CreativeTabs.tabTools);
        desolationRing = reg(ev, "desolation_ring", makeBauble(IdUtil.getNextItemID(), NEFARIOUS, "desolation_ring", ItemEnigmaticRelic.CAT_RING,
                "荒芜领域：令周围敌对生物持续凋零并承受 +20% 额外伤害", "").setCursedOnly(), CreativeTabs.tabCombat);
        quartzRing = reg(ev, "quartz_ring", makeBauble(IdUtil.getNextItemID(), Material.quartz, "quartz_ring", ItemEnigmaticRelic.CAT_RING,
                "魔法抗性 +25%，并强化超维权杖与法术伤害 +2.5", ""), CreativeTabs.tabCombat);
        avariceRing = reg(ev, "avarice_ring", makeBauble(IdUtil.getNextItemID(), Material.diamond, "avarice_ring", ItemEnigmaticRelic.CAT_RING,
                "击败怪物与开采矿石时额外掉落绿宝石碎片、金粒与珍稀战利品", "").setCursedOnly(), CreativeTabs.tabTools);
        earthPromise = reg(ev, "earth_promise", makeBauble(IdUtil.getNextItemID(), Material.emerald, "earth_promise", ItemEnigmaticRelic.CAT_RING,
                "削减七咒之戒的双倍受伤惩罚，并每 60 秒完全抵挡一次致命重击", "").setRarityLevel(EnumRarity.rare, true), CreativeTabs.tabCombat);

        // Amulets (7) & Real Elytras (2)
        unwitnessedAmulet = reg(ev, "unwitnessed_amulet", makeBauble(IdUtil.getNextItemID(), Material.diamond, "unwitnessed_amulet", ItemEnigmaticRelic.CAT_AMULET,
                "尚未见证灵魂色彩的古护符：置于背包中自动觉醒为专属神秘护身符", ""), CreativeTabs.tabCombat);
        enigmaticAmulet = reg(ev, "enigmatic_amulet", BaublesBridge.HAS_BAUBLES
                ? new ItemEnigmaticAmulet(IdUtil.getNextItemID())
                : new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.diamond, "enigmatic_amulet", ItemEnigmaticRelic.CAT_AMULET, 1,
                  "灵魂绑定神秘护身符：赋予元素属性加成并在死亡时守护背包", ""), CreativeTabs.tabCombat);
        ascensionAmulet = reg(ev, "ascension_amulet", makeBauble(IdUtil.getNextItemID(), ETHERIUM, "ascension_amulet", ItemEnigmaticRelic.CAT_AMULET,
                "融汇七色神秘护身符的全部祝福：攻伐、迅捷、抗性、坚韧、生机、汲血、潮汐",
                "死亡时完整保留背包与饰品栏").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabCombat);
        eldritchAmulet = reg(ev, "eldritch_amulet", makeBauble(IdUtil.getNextItemID(), NEFARIOUS, "eldritch_amulet", ItemEnigmaticRelic.CAT_AMULET,
                "轻蔑之约：免疫凋零与虚弱，对怪物伤害 +25%，死亡时完整保留所有物品", "").setWorthyOnly(), CreativeTabs.tabCombat);
        deceptionAmulet = reg(ev, "deception_amulet", makeBauble(IdUtil.getNextItemID(), Material.diamond, "deception_amulet", ItemEnigmaticRelic.CAT_AMULET,
                "平息七咒引发的中立生物敌意，并降低远距离亡灵怪物的仇恨感知", ""), CreativeTabs.tabCombat);
        insignia = reg(ev, "insignia", makeBauble(IdUtil.getNextItemID(), Material.diamond, "insignia", ItemEnigmaticRelic.CAT_AMULET,
                "迷人徽章：缩短负面药水持续时间，生命低于 40% 时获得持续再生", "").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabCombat);
        despairInsignia = reg(ev, "despair_insignia", makeBauble(IdUtil.getNextItemID(), NEFARIOUS, "despair_insignia", ItemEnigmaticRelic.CAT_AMULET,
                "绝望者证章：生命值越低，攻击力与挖掘速度加成越高（最高 +60%）", "").setCursedOnly(), CreativeTabs.tabCombat);

        enigmaticElytra = reg(ev, "enigmatic_elytra", new ItemEnigmaticElytra(IdUtil.getNextItemID(), "enigmatic_elytra", false), CreativeTabs.tabTransport);
        chaosElytra = reg(ev, "chaos_elytra", new ItemEnigmaticElytra(IdUtil.getNextItemID(), "chaos_elytra", true), CreativeTabs.tabTransport);

        // Spellstones (14)
        golemHeart = reg(ev, "golem_heart", makeBauble(IdUtil.getNextItemID(), Material.quartz, "golem_heart", ItemEnigmaticRelic.CAT_SPELLSTONE,
                "被动：免疫击退、近战物理减伤 +20%", "主动 [N]：岩铁之躯（8 秒抗性提升 III，冷却 25 秒）").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabCombat);
        blazingCore = reg(ev, "blazing_core", makeBauble(IdUtil.getNextItemID(), Material.blaze, "blazing_core", ItemEnigmaticRelic.CAT_SPELLSTONE,
                "被动：完全免疫火焰与岩浆伤害并自动熄灭灼烧", "主动 [N]：烈焰新星（引燃并轰击周围敌人，冷却 25 秒）").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabCombat);
        oceanStone = reg(ev, "ocean_stone", makeBauble(IdUtil.getNextItemID(), Material.diamond, "ocean_stone", ItemEnigmaticRelic.CAT_SPELLSTONE,
                "被动：无限水下呼吸、水中极速疾游与水下夜视", "主动 [N]：深海漩涡（牵引并重创周围敌群，冷却 25 秒）").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabCombat);
        angelBlessing = reg(ev, "angel_blessing", makeBauble(IdUtil.getNextItemID(), Material.feather, "angel_blessing", ItemEnigmaticRelic.CAT_SPELLSTONE,
                "被动：免疫摔落伤害并有概率偏转远程箭矢", "主动 [N]：天使冲刺（向准星方向高速突进，冷却 4 秒）").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabCombat);
        eyeOfNebula = reg(ev, "eye_of_nebula", makeBauble(IdUtil.getNextItemID(), Material.ender_pearl, "eye_of_nebula", ItemEnigmaticRelic.CAT_SPELLSTONE,
                "被动：魔法减伤 +30%，受击有概率短距相位闪避", "主动 [N]：星云折跃（瞬移至目标身后并令下一次攻击 +75%，冷却 12 秒）").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabCombat);
        voidPearl = reg(ev, "void_pearl", makeBauble(IdUtil.getNextItemID(), Material.obsidian, "void_pearl", ItemEnigmaticRelic.CAT_SPELLSTONE,
                "被动：免疫窒息与虚空坠落（虚空自动拉回安全高度），暗处再生", "主动 [N]：虚空奇点（湮灭周围 8 格敌人并施加凋零，冷却 30 秒）").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabCombat);
        theCube = reg(ev, "the_cube", makeBauble(IdUtil.getNextItemID(), ETHERIUM, "the_cube", ItemEnigmaticRelic.CAT_SPELLSTONE,
                "被动：单次受击伤害上限锁定为 25 点，超额伤害反弹给攻击者", "主动 [N]：非欧相位（净化负面状态并空间瞬移，冷却 18 秒）").setWorthyOnly().setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabCombat);
        enigmaticItem = reg(ev, "enigmatic_item", makeBauble(IdUtil.getNextItemID(), ETHERIUM, "enigmatic_item", ItemEnigmaticRelic.CAT_SPELLSTONE,
                "创造之心：赋予自由创造飞行、饱食恒满、全负面状态免疫与巨额减伤", "主动 [N]：创世星爆（对周围敌人降下 40 点真实神罚，冷却 5 秒）").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabCombat);
        lostEngine = reg(ev, "lost_engine", makeBauble(IdUtil.getNextItemID(), ETHERIUM, "lost_engine", ItemEnigmaticRelic.CAT_SPELLSTONE,
                "被动：免疫缓慢与挖掘疲劳，暴击伤害 +25%", "主动 [N]：超载驱动（10 秒速度 III + 急迫 III + 力量 II，冷却 30 秒）").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabCombat);
        forgottenIce = reg(ev, "forgotten_ice", makeBauble(IdUtil.getNextItemID(), Material.ice, "forgotten_ice", ItemEnigmaticRelic.CAT_SPELLSTONE,
                "被动：寒霜荆棘冻结攻击者，对减速目标伤害 +25%", "主动 [N]：绝对零度（冰封周围 7 格全部敌怪并造成霜冻重伤，冷却 25 秒）").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabCombat);
        revivalLeaf = reg(ev, "revival_leaf", makeBauble(IdUtil.getNextItemID(), Material.plants, "revival_leaf", ItemEnigmaticRelic.CAT_SPELLSTONE,
                "被动：免疫中毒/饥饿/凋零，自然催熟脚下农作物并缓慢回血", "主动 [N]：万物复苏（立即恢复 10 点生命并催熟周围植物，冷却 25 秒）").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabCombat);
        etheriumCore = reg(ev, "etherium_core", makeBauble(IdUtil.getNextItemID(), ETHERIUM, "etherium_core", ItemEnigmaticRelic.CAT_SPELLSTONE,
                "被动：挖掘速度 +20%，强化以太力场减伤", "主动 [N]：以太谐振盾（10 秒 60% 减伤并反弹弹射物，潜行+N 切换护甲显隐）").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabCombat);
        illusionLantern = reg(ev, "illusion_lantern", makeBauble(IdUtil.getNextItemID(), Material.glowstone, "illusion_lantern", ItemEnigmaticRelic.CAT_SPELLSTONE,
                "被动：常驻夜视并扰乱怪物索敌", "主动 [N]：幻影迷雾（致盲震慑周围敌怪并获得 8 秒隐身，冷却 25 秒）").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabCombat);
        primevalCube = reg(ev, "primeval_cube", makeBauble(IdUtil.getNextItemID(), ETHERIUM, "primeval_cube", ItemEnigmaticRelic.CAT_SPELLSTONE,
                "被动：单次受击上限锁定为 18 点，全伤害 +25% 并反弹负面状态", "主动 [N]：原初坍缩（22 点真实空间伤害 + 抗性提升 IV，冷却 20 秒）").setWorthyOnly().setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabCombat);

        // Scrolls (14)
        xpScroll = reg(ev, "xp_scroll", makeBauble(IdUtil.getNextItemID(), Material.paper, "xp_scroll", ItemEnigmaticRelic.CAT_SCROLL,
                "无限量安全存取经验值，死亡不掉落", "潜行+右键或潜行+按 [O] 切换：吸收 / 提取 / 关闭"), CreativeTabs.tabTools);
        cursedXpScroll = reg(ev, "cursed_xp_scroll", makeBauble(IdUtil.getNextItemID(), Material.paper, "cursed_xp_scroll", ItemEnigmaticRelic.CAT_SCROLL,
                "无限存取经验，每储存 1000 经验额外提供 +2% 攻击与挖掘加成（最高 +40%）", "").setCursedOnly(), CreativeTabs.tabCombat);
        escapeScroll = reg(ev, "escape_scroll", makeBauble(IdUtil.getNextItemID(), Material.paper, "escape_scroll", ItemEnigmaticRelic.CAT_SCROLL,
                "遭遇致命攻击时消耗此卷轴免死回血，并瞬间折跃回出生点/床铺", ""), CreativeTabs.tabCombat);
        heavenScroll = reg(ev, "heaven_scroll", makeBauble(IdUtil.getNextItemID(), Material.paper, "heaven_scroll", ItemEnigmaticRelic.CAT_SCROLL,
                "沐浴天空或信标光芒时赋予轻盈缓降，并压制七咒失眠", "").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabTransport);
        fabulousScroll = reg(ev, "fabulous_scroll", makeBauble(IdUtil.getNextItemID(), Material.paper, "fabulous_scroll", ItemEnigmaticRelic.CAT_SCROLL,
                "造物主的恩赐：允许自由悬浮飞行，完全解除七咒之戒的失眠诅咒", "").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabTransport);
        cursedScroll = reg(ev, "cursed_scroll", makeBauble(IdUtil.getNextItemID(), Material.paper, "cursed_scroll", ItemEnigmaticRelic.CAT_SCROLL,
                "千咒卷轴：身上每有一件诅咒遗物，攻击力/挖掘速度/生命恢复提升 +6%", "").setCursedOnly(), CreativeTabs.tabCombat);
        avariceScroll = reg(ev, "avarice_scroll", makeBauble(IdUtil.getNextItemID(), Material.paper, "avarice_scroll", ItemEnigmaticRelic.CAT_SCROLL,
                "无尽贪婪契约：采矿与杀敌时有概率额外爆出绿宝石与贵金属粒", "").setCursedOnly(), CreativeTabs.tabTools);
        cosmicScroll = reg(ev, "cosmic_scroll", makeBauble(IdUtil.getNextItemID(), Material.paper, "cosmic_scroll", ItemEnigmaticRelic.CAT_SCROLL,
                "建筑师的青睐：夜晚星光下全属性强化（攻击 +25%、抗性提升与再生）", "").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabCombat);
        nightScroll = reg(ev, "night_scroll", makeBauble(IdUtil.getNextItemID(), Material.paper, "night_scroll", ItemEnigmaticRelic.CAT_SCROLL,
                "暗夜契约卷轴：黑夜或幽暗洞穴中获得夜视与 +30% 暗影伤害", "").setCursedOnly(), CreativeTabs.tabCombat);
        survivorScroll = reg(ev, "survivor_scroll", makeBauble(IdUtil.getNextItemID(), Material.paper, "survivor_scroll", ItemEnigmaticRelic.CAT_SCROLL,
                "生存者卷轴：饥饿消耗减半，进食时额外恢复生命", ""), CreativeTabs.tabTools);
        explorerScroll = reg(ev, "explorer_scroll", makeBauble(IdUtil.getNextItemID(), Material.paper, "explorer_scroll", ItemEnigmaticRelic.CAT_SCROLL,
                "探索者卷轴：陆地奔跑与游泳速度 +20%，跳跃高度提升", ""), CreativeTabs.tabTransport);
        hunterScroll = reg(ev, "hunter_scroll", makeBauble(IdUtil.getNextItemID(), Material.paper, "hunter_scroll", ItemEnigmaticRelic.CAT_SCROLL,
                "寻猎者卷轴：弓箭与投射物伤害 +30%", ""), CreativeTabs.tabCombat);
        thunderScroll = reg(ev, "thunder_scroll", makeBauble(IdUtil.getNextItemID(), Material.paper, "thunder_scroll", ItemEnigmaticRelic.CAT_SCROLL,
                "万钧之护卷轴：免疫雷击，攻击时有 25% 概率召唤九天落雷劈击目标", "").setRarityLevel(EnumRarity.rare, true), CreativeTabs.tabCombat);
        violenceScroll = reg(ev, "violence_scroll", makeBauble(IdUtil.getNextItemID(), Material.paper, "violence_scroll", ItemEnigmaticRelic.CAT_SCROLL,
                "暴戾之咒：对已受伤敌人造成 +35% 残酷处决伤害", "").setCursedOnly(), CreativeTabs.tabCombat);

        // Emblems / Charms (8)
        monsterCharm = reg(ev, "monster_charm", makeBauble(IdUtil.getNextItemID(), Material.diamond, "monster_charm", ItemEnigmaticRelic.CAT_BELT,
                "怪物猎人勋章：对亡灵与敌对怪物伤害 +25%，击杀经验 +50%", ""), CreativeTabs.tabCombat);
        miningCharm = reg(ev, "mining_charm", makeBauble(IdUtil.getNextItemID(), Material.diamond, "mining_charm", ItemEnigmaticRelic.CAT_BELT,
                "猎宝者护符：挖掘速度 +30%、时运等级 +1、方块与实体触及距离 +1", ""), CreativeTabs.tabTools);
        berserkCharm = reg(ev, "berserk_charm", makeBauble(IdUtil.getNextItemID(), NEFARIOUS, "berserk_charm", ItemEnigmaticRelic.CAT_BELT,
                "血战沙场之证：每损失 10% 生命值，近战伤害提升 +8%", "").setCursedOnly(), CreativeTabs.tabCombat);
        hellBladeCharm = reg(ev, "hell_blade_charm", makeBauble(IdUtil.getNextItemID(), Material.blaze, "hell_blade_charm", ItemEnigmaticRelic.CAT_HAND,
                "地狱刃片护符：近战攻击附加炽热真伤 +3.5 并无视目标火焰抗性", "").setCursedOnly(), CreativeTabs.tabCombat);
        scorchedCharm = reg(ev, "scorched_charm", makeBauble(IdUtil.getNextItemID(), Material.blaze, "scorched_charm", ItemEnigmaticRelic.CAT_BELT,
                "阳灼护符：免疫燃烧伤害，身处火焰或下界时持续恢复生命", ""), CreativeTabs.tabCombat);
        adventureCharm = reg(ev, "adventure_charm", makeBauble(IdUtil.getNextItemID(), ETHERIUM, "adventure_charm", ItemEnigmaticRelic.CAT_HAND,
                "冒险者之证：全方位提升 +15% 移动速度、攻击力与挖掘效率", ""), CreativeTabs.tabCombat);
        forgerGem = reg(ev, "forger_gem", makeBauble(IdUtil.getNextItemID(), Material.diamond, "forger_gem", ItemEnigmaticRelic.CAT_HAND,
                "锻造者的宝石：佩戴期间额外增加 +1 护符栏位，每 6 秒自动修补手持装备与护甲耐久",
                "§e★ 与【无暇锻造之石】互斥，二者只能同时佩戴一个"), CreativeTabs.tabTools);
        forgerCrystal = reg(ev, "forger_crystal", makeBauble(IdUtil.getNextItemID(), ETHERIUM, "forger_crystal", ItemEnigmaticRelic.CAT_HAND,
                "无暇锻造之石：佩戴期间额外增加 +1 护符栏位，每 2 秒高速自动修补全身装备与工具耐久",
                "§e★ 与【锻造者的宝石】互斥，二者只能同时佩戴一个").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabTools);

        // Etherium Armor & Tools (10)
        etheriumHelmet = reg(ev, "etherium_helmet", new ItemEtheriumArmor.Helmet(IdUtil.getNextItemID(), ETHERIUM), CreativeTabs.tabCombat);
        etheriumChestplate = reg(ev, "etherium_chestplate", new ItemEtheriumArmor.Chestplate(IdUtil.getNextItemID(), ETHERIUM), CreativeTabs.tabCombat);
        etheriumLeggings = reg(ev, "etherium_leggings", new ItemEtheriumArmor.Leggings(IdUtil.getNextItemID(), ETHERIUM), CreativeTabs.tabCombat);
        etheriumBoots = reg(ev, "etherium_boots", new ItemEtheriumArmor.Boots(IdUtil.getNextItemID(), ETHERIUM), CreativeTabs.tabCombat);

        etheriumPickaxe = reg(ev, "etherium_pickaxe", new ItemEtheriumTools.EtheriumPickaxe(IdUtil.getNextItemID(), ETHERIUM), CreativeTabs.tabTools);
        etheriumAxe = reg(ev, "etherium_axe", new ItemEtheriumTools.EtheriumAxe(IdUtil.getNextItemID(), ETHERIUM), CreativeTabs.tabTools);
        etheriumShovel = reg(ev, "etherium_shovel", new ItemEtheriumTools.EtheriumShovel(IdUtil.getNextItemID(), ETHERIUM), CreativeTabs.tabTools);
        etheriumSword = reg(ev, "etherium_sword", new ItemEtheriumTools.EtheriumSword(IdUtil.getNextItemID(), ETHERIUM), CreativeTabs.tabCombat);
        etheriumScythe = reg(ev, "etherium_scythe", new ItemEtheriumTools.EtheriumScythe(IdUtil.getNextItemID(), ETHERIUM), CreativeTabs.tabTools);
        astralBreaker = reg(ev, "astral_breaker", new ItemEtheriumTools.AstralBreaker(IdUtil.getNextItemID(), ETHERIUM), CreativeTabs.tabTools);

        // Legendary Weapons, Tomes, Bow & Scepter (16)
        theAcknowledgment = reg(ev, "the_acknowledgment", new ItemEnigmaticWeapon(IdUtil.getNextItemID(), Material.wood, "the_acknowledgment",
                0.0F, false, false, EnumRarity.uncommon, "启示之证：右键翻阅七咒、术石与圣遗物完整法则指南", "秘火法典（+4 伤害 / 1600 耐久，残卷不碎），攻击引燃目标 2 秒"), CreativeTabs.tabCombat);
        theTwist = reg(ev, "the_twist", new ItemEnigmaticWeapon(IdUtil.getNextItemID(), NEFARIOUS, "the_twist",
                7.0F, true, false, EnumRarity.rare, "倒转之启：对首领与高生命凶暴生物造成 180% 重创并击退目标", ""), CreativeTabs.tabCombat);
        theInfinitum = reg(ev, "the_infinitum", new ItemEnigmaticWeapon(IdUtil.getNextItemID(), ETHERIUM, "the_infinitum",
                12.0F, true, true, EnumRarity.epic, "无止之言：攻击施加凋零/迟缓并汲取生命，手持时 85% 概率逆转致死攻击", ""), CreativeTabs.tabCombat);
        theBless = reg(ev, "the_bless", new ItemEnigmaticWeapon(IdUtil.getNextItemID(), ETHERIUM, "the_bless",
                10.0F, false, false, EnumRarity.epic, "恩惠之典：救赎圣光涤荡敌群，每次近战命中引燃目标并恢复自身生命", ""), CreativeTabs.tabCombat);
        falseJustice = reg(ev, "false_justice", new ItemEnigmaticRelic(IdUtil.getNextItemID(), NEFARIOUS, "false_justice", ItemEnigmaticRelic.CAT_UTILITY, 1, "", "").setCursedOnly().setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabCombat);
        forbiddenAxe = reg(ev, "forbidden_axe", new ItemEnigmaticWeapon(IdUtil.getNextItemID(), NEFARIOUS, "forbidden_axe",
                9.0F, false, false, EnumRarity.rare, "行刑者之斧：对生命低于 40% 的目标造成斩杀暴击，击杀必掉头颅", ""), CreativeTabs.tabCombat);
        enderSlayer = reg(ev, "ender_slayer", new ItemEnigmaticWeapon(IdUtil.getNextItemID(), Material.obsidian, "ender_slayer",
                7.0F, false, false, EnumRarity.rare, "末影之屠：对末影人、末影龙与异界生物造成 250% 毁灭伤害", ""), CreativeTabs.tabCombat);
        eldritchPan = reg(ev, "eldritch_pan", new ItemEnigmaticWeapon(IdUtil.getNextItemID(), NEFARIOUS, "eldritch_pan",
                6.0F, true, false, EnumRarity.epic, "饕餮之锅：拿在手上时获得【饥饿 II】，痛击敌怪掠夺饱食并击杀永久成长伤害", ""), CreativeTabs.tabCombat);
        theJudgement = reg(ev, "the_judgement", new ItemEnigmaticWeapon(IdUtil.getNextItemID(), ETHERIUM, "the_judgement",
                11.0F, false, false, EnumRarity.epic, "审判：破甲圣裁重剑，满血目标额外承受 50% 圣裁暴击", ""), CreativeTabs.tabCombat);
        infernalShield = reg(ev, "infernal_shield", new ItemEnigmaticWeapon(IdUtil.getNextItemID(), NEFARIOUS, "infernal_shield",
                5.0F, true, false, EnumRarity.rare, "烈焰之傲壁垒：手持或右键格挡时大幅减伤并以地狱烈焰反震周围敌人", ""), CreativeTabs.tabCombat);
        disasterSword = reg(ev, "disaster_sword", new ItemEnigmaticWeapon(IdUtil.getNextItemID(), NEFARIOUS, "disaster_sword",
                10.5F, true, false, EnumRarity.epic, "灾厄难剑：每次挥砍掀起震地灾厄裂波，对周围敌群附加真实溅射伤害", ""), CreativeTabs.tabCombat);
        dragonBow = reg(ev, "dragon_bow", new ItemDragonBow(IdUtil.getNextItemID(), ETHERIUM), CreativeTabs.tabCombat);
        astralSpear = reg(ev, "astral_spear", new ItemEnigmaticWeapon(IdUtil.getNextItemID(), ETHERIUM, "astral_spear",
                9.0F, false, false, EnumRarity.epic, "星光穿刺者：破空贯星之枪，右键投射星光穿刺束轰击远距目标", ""), CreativeTabs.tabCombat);
        ichorSpear = reg(ev, "ichor_spear", new ItemEnigmaticWeapon(IdUtil.getNextItemID(), Material.diamond, "ichor_spear",
                8.5F, false, false, EnumRarity.rare, "灵液标枪：神血浸染的圣枪，右键贯通神血圣矛并净化自身", ""), CreativeTabs.tabCombat);
        evilDagger = reg(ev, "evil_dagger", new ItemEnigmaticWeapon(IdUtil.getNextItemID(), NEFARIOUS, "evil_dagger",
                5.0F, true, false, EnumRarity.rare, "刻咒者：镌刻诅咒印记附加凋零与破甲真实伤害", ""), CreativeTabs.tabCombat);
        extradimensionalScepter = reg(ev, "extradimensional_scepter", new ItemEnigmaticWeapon(IdUtil.getNextItemID(), ETHERIUM, "extradimensional_scepter",
                5.0F, false, false, EnumRarity.epic, "超维权杖：右键发射超维奥术能量束，潜行+右键进行短距次元瞬移", ""), CreativeTabs.tabCombat);

        // Foods & Potions (11)
        forbiddenFruit = reg(ev, "forbidden_fruit", new ItemEnigmaticFood(IdUtil.getNextItemID(), Material.fruit, 2, 2, "forbidden_fruit",
                EnumRarity.epic, true, "禁忌之果：吞食后饥饿值永不下降，但生命恢复速度减少 50%", "饮用救赎药水可解除此禁忌体质；吞食后方可激发【不洁圣杯】正面祝福"), CreativeTabs.tabFood);
        redemptionPotion = reg(ev, "redemption_potion", new ItemEnigmaticFood(IdUtil.getNextItemID(), Material.glass, 1, 1, "redemption_potion",
                EnumRarity.epic, true, "救赎药水：解除禁忌之果诅咒，并可安全卸下七咒之戒", ""), CreativeTabs.tabBrewing);
        unholyGrail = reg(ev, "unholy_grail", new ItemEnigmaticFood(IdUtil.getNextItemID(), Material.diamond, 1, 1, "unholy_grail",
                EnumRarity.epic, true, "不洁圣杯：永不耗尽！唯有吃下【禁忌之果】后饮用方可获得力量/再生/速度/抗性", "未吞食禁忌之果者饮用将遭受剧毒与凋零反噬"), CreativeTabs.tabBrewing);
        astralFruit = reg(ev, "astral_fruit", new ItemEnigmaticFood(IdUtil.getNextItemID(), Material.fruit, 6, 6, "astral_fruit",
                EnumRarity.epic, true, "天体果实：吞食后永久解锁 +1 额外【戒指栏位】（打开饰品栏可见）", "同时赋予短暂星界强效再生与抗性提升"), CreativeTabs.tabFood);
        ichorBottle = reg(ev, "ichor_bottle", new ItemEnigmaticFood(IdUtil.getNextItemID(), Material.glass, 4, 4, "ichor_bottle",
                EnumRarity.epic, true, "灵液瓶：瞬间恢复生命并赋予力量 II、抗性提升 II 与抗火", ""), CreativeTabs.tabBrewing);
        twistedPotion = reg(ev, "twisted_potion", new ItemEnigmaticFood(IdUtil.getNextItemID(), Material.glass, 1, 1, "twisted_potion",
                EnumRarity.rare, true, "扭曲恩惠药水：诅咒共鸣药剂，赋予狂暴战力与抗性", ""), CreativeTabs.tabBrewing);
        blessPotion = reg(ev, "bless_potion", new ItemEnigmaticFood(IdUtil.getNextItemID(), Material.glass, 2, 2, "bless_potion",
                EnumRarity.epic, true, "纯化药水：涤清一切负面效果并赋予长效再生 III 与抗火", ""), CreativeTabs.tabBrewing);
        astralPotion = reg(ev, "astral_potion", new ItemEnigmaticFood(IdUtil.getNextItemID(), Material.glass, 2, 2, "astral_potion",
                EnumRarity.epic, true, "星辰之瓶：赋予夜视、急迫 III、速度 II 与跳跃提升", ""), CreativeTabs.tabBrewing);
        ichorCurseBottle = reg(ev, "ichor_curse_bottle", new ItemEnigmaticFood(IdUtil.getNextItemID(), Material.glass, 2, 2, "ichor_curse_bottle",
                EnumRarity.rare, true, "悔孽之瓶：激发七咒潜能，获得极高攻击力加成", ""), CreativeTabs.tabBrewing);
        ichoroot = reg(ev, "ichoroot", new ItemEnigmaticFood(IdUtil.getNextItemID(), Material.vegetable, 5, 5, "ichoroot",
                EnumRarity.rare, false, "灵液根质：滋养体魄并恢复生命值", ""), CreativeTabs.tabFood);
        astralPotato = reg(ev, "astral_potato", new ItemEnigmaticFood(IdUtil.getNextItemID(), Material.vegetable, 8, 8, "astral_potato",
                EnumRarity.rare, true, "传送薯：蕴含星尘能量的丰饶佳肴，大幅补充饱食与营养", ""), CreativeTabs.tabFood);

        // Utility Relics, Transposers & Guides (25)
        voidTome = reg(ev, "void_tome", new ItemEnigmaticRelic(IdUtil.getNextItemID(), NEFARIOUS, "void_tome", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "虚无之书：右键释放虚空湮灭波重创前方一切敌怪", "").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabCombat);
        soulCrystal = reg(ev, "soul_crystal", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.diamond, "soul_crystal", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "灵魂水晶：七咒佩戴者陨落时剥落的灵魂碎片，右键使用找回遗失的生命上限", "").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabMisc);
        soulCompass = reg(ev, "soul_compass", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.diamond, "soul_compass", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "被诅咒者的寻路指针：右键感应并指引上次陨落及灵魂水晶所在精确坐标", ""), CreativeTabs.tabTools);
        cursedStone = reg(ev, "cursed_stone", new ItemEnigmaticRelic(IdUtil.getNextItemID(), NEFARIOUS, "cursed_stone", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "邪恶之石：佩戴七咒之戒立于岩浆旁右键，可焚毁并移除身上的七咒之戒", "").setRarityLevel(EnumRarity.rare, true), CreativeTabs.tabMisc);
        blessStone = reg(ev, "bless_stone", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.diamond, "bless_stone", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "神圣之石：置于背包中遭遇生死劫难（或右键共鸣）可将【七咒之戒】净化升华为【救赎之戒】", "").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabMisc);
        recallPotion = reg(ev, "recall_potion", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.glass, "recall_potion", ItemEnigmaticRelic.CAT_UTILITY, 4,
                "召回药水：右键饮用立即安全传送回重生床铺或世界出生点", ""), CreativeTabs.tabBrewing);
        twistedMirror = reg(ev, "twisted_mirror", new ItemEnigmaticRelic(IdUtil.getNextItemID(), NEFARIOUS, "twisted_mirror", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "扭曲魔镜：无限次使用的折跃魔镜，右键瞬移返回床铺/出生点", "").setCursedOnly(), CreativeTabs.tabTools);
        mendingMixture = reg(ev, "mending_mixture", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.glass, "mending_mixture", ItemEnigmaticRelic.CAT_UTILITY, 4,
                "修补混合物：在工作台与受损装备无序合成（或右键修复快捷栏装备），瞬间满耐久修复", "").setRarityLevel(EnumRarity.rare, true), CreativeTabs.tabTools);
        enchantmentTransposer = reg(ev, "enchantment_transposer", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.paper, "enchantment_transposer", ItemEnigmaticRelic.CAT_UTILITY, 4,
                "求知之书：与附魔装备在工作台无序合成（或右键剥离快捷栏首件附魔装备），剥离附魔为附魔书且原装备完好保留", "").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabTools);
        blessAmplifier = reg(ev, "bless_amplifier", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.paper, "bless_amplifier", ItemEnigmaticRelic.CAT_UTILITY, 4,
                "神化之书：在工作台与附魔书或附魔装备合成（或右键），令其最高附魔等级突破提升 +1 级", "").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabTools);
        infinimeal = reg(ev, "infinimeal", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.bone, "infinimeal", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "狂野生长精华：永不耗尽的生命秘粉，右键瞬间催熟周围 5×5 农作物", "").setRarityLevel(EnumRarity.rare, true), CreativeTabs.tabTools);
        megaSponge = reg(ev, "mega_sponge", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.sponge, "mega_sponge", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "无内海绵：右键瞬间吸干周围 7×7×7 范围内的水体", "").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabTools);
        voidStone = reg(ev, "void_stone", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.obsidian, "void_stone", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "湮灭心石：潜行+右键自动湮灭背包内的圆石/泥土/沙砾杂物", ""), CreativeTabs.tabTools);
        extradimensionalEye = reg(ev, "extradimensional_eye", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.ender_pearl, "extradimensional_eye", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "超维之眼：潜行+右键铭刻当前坐标，直接右键跨越空间折跃回铭刻地点", "").setRarityLevel(EnumRarity.rare, true), CreativeTabs.tabTools);
        enchanterPearl = reg(ev, "enchanter_pearl", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.ender_pearl, "enchanter_pearl", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "附魔师的珍珠：右键使用为快捷栏首件未附魔装备注入高阶随机附魔", "").setCursedOnly().setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabTools);
        guardianHeart = reg(ev, "guardian_heart", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.diamond, "guardian_heart", ItemEnigmaticRelic.CAT_UTILITY, 4,
                "守卫者之心：右键激发深海威压震退周围水陆敌怪，亦为高阶合成核心", "").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabMisc);
        totemOfMalice = reg(ev, "totem_of_malice", new ItemEnigmaticRelic(IdUtil.getNextItemID(), NEFARIOUS, "totem_of_malice", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "恶意图腾：置于背包中遭遇致命伤害时自动抵死复苏，并以怨念冲击波反噬周围敌群", "").setCursedOnly().setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabCombat);
        animalGuidebook = reg(ev, "animal_guidebook", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.paper, "animal_guidebook", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "兽友指南：置于背包即可免疫对驯服宠物造成误伤，并平息中立动物敌意", ""), CreativeTabs.tabMisc);
        odeToLiving = reg(ev, "ode_to_living", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.paper, "ode_to_living", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "生灵颂词：兽友指南的升华圣典，守护友善生物并右键治愈周围友方生灵", "").setRarityLevel(EnumRarity.rare, true), CreativeTabs.tabMisc);
        hunterGuidebook = reg(ev, "hunter_guidebook", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.paper, "hunter_guidebook", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "野猎指南：置于背包中使驯服狼群与自身狩猎伤害提升 +15%", ""), CreativeTabs.tabCombat);
        sanguinaryHandbook = reg(ev, "sanguinary_handbook", new ItemEnigmaticRelic(IdUtil.getNextItemID(), NEFARIOUS, "sanguinary_handbook", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "血腥狩猎手册：置于背包中令近战攻击附带 +20% 凶暴伤害与吸血", "").setCursedOnly(), CreativeTabs.tabCombat);
        antiqueBag = reg(ev, "antique_bag", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.leather, "antique_bag", ItemEnigmaticRelic.CAT_UTILITY, 1,
                "", "").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabMisc);
        tatteredTome = reg(ev, "tattered_tome", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.paper, "tattered_tome", ItemEnigmaticRelic.CAT_UTILITY, 4,
                "破烂书籍：右键解读可化为求知之书、空卷轴或随机附魔书", ""), CreativeTabs.tabMisc);
        witheredTome = reg(ev, "withered_tome", new ItemEnigmaticRelic(IdUtil.getNextItemID(), Material.paper, "withered_tome", ItemEnigmaticRelic.CAT_UTILITY, 4,
                "凋零书籍：右键解读可获得高阶附魔书、至暗卷轴或灵魂粉", "").setRarityLevel(EnumRarity.rare, false), CreativeTabs.tabMisc);
        enigmaticEyeDormant = reg(ev, "enigmatic_eye_dormant", new ItemEnigmaticEye(IdUtil.getNextItemID(), "enigmatic_eye_dormant", false), CreativeTabs.tabMisc);
        enigmaticEyeActive = reg(ev, "enigmatic_eye_active", new ItemEnigmaticEye(IdUtil.getNextItemID(), "enigmatic_eye_active", true), CreativeTabs.tabMisc);
        corruptedTome = reg(ev, "corrupted_tome", new ItemEnigmaticRelic(IdUtil.getNextItemID(), NEFARIOUS, "corrupted_tome", ItemEnigmaticRelic.CAT_UTILITY, 4,
                "腐烂书籍：右键解读可获得神化之书、满级珍稀附魔书或深渊遗物", "").setRarityLevel(EnumRarity.epic, true), CreativeTabs.tabMisc);
    }
}
