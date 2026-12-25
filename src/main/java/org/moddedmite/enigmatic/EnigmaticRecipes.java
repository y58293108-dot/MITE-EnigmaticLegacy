package org.moddedmite.enigmatic;

import com.inf1nlty.elytra.ElytraInit;
import net.minecraft.Block;
import net.minecraft.CraftingManager;
import net.minecraft.CraftingResult;
import net.minecraft.EnchantmentHelper;
import net.minecraft.FurnaceRecipes;
import net.minecraft.IRecipe;
import net.minecraft.InventoryCrafting;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.World;
import net.xiaoyu233.fml.reload.event.RecipeRegistryEvent;

import java.util.Map;

public final class EnigmaticRecipes {
    private EnigmaticRecipes() {}

    public static Item findOptionalModItem(String token) {
        for (int i = 256; i < Item.itemsList.length; i++) {
            Item it = Item.itemsList[i];
            if (it == null) continue;
            String u = it.getUnlocalizedName();
            if (u != null && u.toLowerCase().contains(token)) {
                return it;
            }
        }
        return null;
    }

    public static Item resolveBaseElytraItem() {
        if (ElytraInit.ELYTRA != null) {
            return ElytraInit.ELYTRA;
        }
        Item found = findOptionalModItem("elytra");
        return found != null ? found : Item.feather;
    }

    @SuppressWarnings("unchecked")
    public static void registerAll(RecipeRegistryEvent ev) {
        ALL_SPECS.clear();
        initComponentDifficulties();
        FurnaceRecipes.smelting().addSmelting(EnigmaticItems.etheriumOre.blockID, new ItemStack(EnigmaticItems.etheriumScraps, 1));
        FurnaceRecipes.smelting().addSmelting(EnigmaticItems.etheriumScraps.itemID, new ItemStack(EnigmaticItems.etheriumIngot, 1));

        Item topMetal = Item.ingotAdamantium;
        Item baseElytra = resolveBaseElytraItem();

        // Storage & Deco Blocks
        shaped(ev, new ItemStack(EnigmaticItems.etheriumBlock, 1), 120.0F, "EEE", "EEE", "EEE", 'E', EnigmaticItems.etheriumIngot);
        shapeless(ev, new ItemStack(EnigmaticItems.etheriumIngot, 9), 40.0F, EnigmaticItems.etheriumBlock);
        shaped(ev, new ItemStack(EnigmaticItems.etheriumIngot, 1), 60.0F, "NNN", "NNN", "NNN", 'N', EnigmaticItems.etheriumNugget);
        shapeless(ev, new ItemStack(EnigmaticItems.etheriumNugget, 9), 20.0F, EnigmaticItems.etheriumIngot);
        shaped(ev, new ItemStack(EnigmaticItems.etheriumIngot, 1), 140.0F, "SS", "GG", 'S', EnigmaticItems.etheriumScraps, 'G', Item.ingotMithril);
        shaped(ev, new ItemStack(EnigmaticItems.astralBlock, 1), 80.0F, "AA", "AA", 'A', EnigmaticItems.astralDust);
        shapeless(ev, new ItemStack(EnigmaticItems.astralDust, 4), 20.0F, EnigmaticItems.astralBlock);

        // Base Materials + NEW Soul Dust Recipe!
        shaped(ev, new ItemStack(EnigmaticItems.ironRing, 1), 80.0F, "NIN", "I I", "NIN", 'I', Item.ingotIron, 'N', Item.ironNugget);
        shaped(ev, new ItemStack(EnigmaticItems.goldenRing, 1), 100.0F, "NGN", "IRI", "NGN", 'G', Item.ingotGold, 'N', Item.goldNugget, 'I', Item.ingotSilver, 'R', EnigmaticItems.ironRing);
        shaped(ev, new ItemStack(EnigmaticItems.thiccScroll, 2), 60.0F, "PSP", "PFP", "PSP", 'P', Item.paper, 'S', Item.silk, 'F', Item.feather);
        shaped(ev, new ItemStack(EnigmaticItems.darkestScroll, 1), 120.0F, "IOI", "OSO", "IOI", 'I', new ItemStack(Item.dyePowder, 1, 0), 'O', Block.obsidian, 'S', EnigmaticItems.thiccScroll);
        shaped(ev, new ItemStack(EnigmaticItems.enderRod, 2), 120.0F, "  P", " B ", "O  ", 'P', Item.enderPearl, 'B', Item.blazeRod, 'O', Block.obsidian);
        shaped(ev, new ItemStack(EnigmaticItems.astralDust, 2), 120.0F, "GQG", "EPE", "GQG", 'G', Item.glowstone, 'Q', Item.netherQuartz, 'E', Item.shardEmerald, 'P', Item.blazePowder);
        // 灵魂粉 (soul_dust) added crafting recipe!
        shapeless(ev, new ItemStack(EnigmaticItems.soulDust, 2), 80.0F, Block.slowSand, Block.slowSand, Item.blazePowder, Item.glowstone);
        shaped(ev, new ItemStack(EnigmaticItems.earthHeart, 1), 160.0F, "FFF", "FEF", "FFF", 'F', EnigmaticItems.earthHeartFragment, 'E', Item.emerald);
        shaped(ev, new ItemStack(EnigmaticItems.earthHeart, 1), 180.0F, "OMO", "EDE", "OMO", 'O', Block.obsidian, 'M', Item.ingotAncientMetal, 'E', Item.emerald, 'D', Item.diamond);
        shaped(ev, new ItemStack(EnigmaticItems.twistedHeart, 1), 200.0F, "VSV", "EHE", "VSV", 'V', EnigmaticItems.evilEssence, 'S', EnigmaticItems.soulDust, 'E', Item.eyeOfEnder, 'H', EnigmaticItems.earthHeart);
        shaped(ev, new ItemStack(EnigmaticItems.pureHeart, 1), 240.0F, "GCG", "IHI", "GCG", 'G', Item.ingotGold, 'C', EnigmaticItems.sacredCrystal, 'I', EnigmaticItems.ichorDroplet, 'H', EnigmaticItems.earthHeart);
        shaped(ev, new ItemStack(EnigmaticItems.evilIngot, 1), 220.0F, "VSV", "EAE", "VSV", 'V', EnigmaticItems.evilEssence, 'S', EnigmaticItems.soulDust, 'E', EnigmaticItems.etheriumScraps, 'A', Item.ingotAdamantium);
        shaped(ev, new ItemStack(EnigmaticItems.cosmicHeart, 1), 300.0F, "AEA", "SNS", "AEA", 'A', EnigmaticItems.astralDust, 'E', EnigmaticItems.etheriumIngot, 'S', Item.netherStar, 'N', EnigmaticItems.earthHeart);
        shaped(ev, new ItemStack(EnigmaticItems.abyssalHeart, 1), 320.0F, "VEV", "CHC", "VEV", 'V', EnigmaticItems.evilIngot, 'E', Item.eyeOfEnder, 'C', EnigmaticItems.cosmicHeart, 'H', EnigmaticItems.twistedHeart);
        shaped(ev, new ItemStack(EnigmaticItems.ichorDroplet, 2), 180.0F, "GTG", "GBG", "GTG", 'G', Item.ingotGold, 'T', Item.ghastTear, 'B', Item.blazePowder);
        shaped(ev, new ItemStack(EnigmaticItems.sacredCrystal, 1), 220.0F, "IDI", "ENE", "IDI", 'I', EnigmaticItems.ichorDroplet, 'D', Item.diamond, 'E', Item.emerald, 'N', Item.netherQuartz);

        // Rings (9)
        shaped(ev, new ItemStack(EnigmaticItems.magnetRing, 1), 120.0F, " L ", "IRI", " C ", 'L', new ItemStack(Item.dyePowder, 1, 4), 'I', Item.ingotIron, 'R', EnigmaticItems.ironRing, 'C', Item.redstone);
        shaped(ev, new ItemStack(EnigmaticItems.superMagnetRing, 1), 180.0F, "GEG", "PRP", "GDG", 'G', Item.ingotGold, 'E', Item.eyeOfEnder, 'P', Item.enderPearl, 'R', EnigmaticItems.magnetRing, 'D', Item.diamond);
        shaped(ev, new ItemStack(EnigmaticItems.enderRing, 1), 160.0F, "OEO", "GRG", "OCO", 'O', Block.obsidian, 'E', Item.eyeOfEnder, 'G', Item.ingotGold, 'R', EnigmaticItems.goldenRing, 'C', Block.enderChest);
        shaped(ev, new ItemStack(EnigmaticItems.desolationRing, 1), 240.0F, "VSV", "HRH", "VSV", 'V', EnigmaticItems.evilIngot, 'S', EnigmaticItems.soulDust, 'H', EnigmaticItems.twistedHeart, 'R', EnigmaticItems.goldenRing);
        shaped(ev, new ItemStack(EnigmaticItems.quartzRing, 1), 130.0F, " Q ", "QRQ", " L ", 'Q', Item.netherQuartz, 'R', EnigmaticItems.goldenRing, 'L', new ItemStack(Item.dyePowder, 1, 4));
        shaped(ev, new ItemStack(EnigmaticItems.avariceRing, 1), 200.0F, "EEE", "GRG", "DDD", 'E', Item.emerald, 'G', Block.blockGold, 'R', EnigmaticItems.goldenRing, 'D', Item.diamond);
        shaped(ev, new ItemStack(EnigmaticItems.earthPromise, 1), 220.0F, "MEM", "HRH", "MDM", 'M', Item.ingotMithril, 'E', EnigmaticItems.etheriumIngot, 'H', EnigmaticItems.earthHeart, 'R', EnigmaticItems.goldenRing, 'D', Item.diamond);

        // Amulets (7) & Majestic / Chaos Elytras (incorporating Elytra mod's ELYTRA!)
        shaped(ev, new ItemStack(EnigmaticItems.unwitnessedAmulet, 1), 140.0F, " S ", "GDG", " R ", 'S', Item.silk, 'G', Item.ingotGold, 'D', Item.diamond, 'R', EnigmaticItems.goldenRing);
        shapeless(ev, new ItemStack(EnigmaticItems.enigmaticAmulet, 1, 0), 40.0F, EnigmaticItems.enigmaticAmulet, Item.blazePowder);
        shapeless(ev, new ItemStack(EnigmaticItems.enigmaticAmulet, 1, 1), 40.0F, EnigmaticItems.enigmaticAmulet, Item.feather);
        shapeless(ev, new ItemStack(EnigmaticItems.enigmaticAmulet, 1, 2), 40.0F, EnigmaticItems.enigmaticAmulet, Item.enderPearl);
        shapeless(ev, new ItemStack(EnigmaticItems.enigmaticAmulet, 1, 3), 40.0F, EnigmaticItems.enigmaticAmulet, Item.ghastTear);
        shapeless(ev, new ItemStack(EnigmaticItems.enigmaticAmulet, 1, 4), 40.0F, EnigmaticItems.enigmaticAmulet, Item.emerald);
        shapeless(ev, new ItemStack(EnigmaticItems.enigmaticAmulet, 1, 5), 40.0F, EnigmaticItems.enigmaticAmulet, EnigmaticItems.evilEssence);
        shapeless(ev, new ItemStack(EnigmaticItems.enigmaticAmulet, 1, 6), 40.0F, EnigmaticItems.enigmaticAmulet, Item.netherQuartz);

        shaped(ev, new ItemStack(EnigmaticItems.ascensionAmulet, 1), 320.0F, "ECE", "MAM", "EHE",
                'E', EnigmaticItems.etheriumIngot, 'C', EnigmaticItems.cosmicHeart, 'M', topMetal,
                'A', EnigmaticItems.unwitnessedAmulet, 'H', EnigmaticItems.earthHeart);
        shaped(ev, new ItemStack(EnigmaticItems.eldritchAmulet, 1), 360.0F, "VAV", "EUE", "VHV",
                'V', EnigmaticItems.evilIngot, 'A', EnigmaticItems.abyssalHeart, 'E', EnigmaticItems.etheriumIngot,
                'U', EnigmaticItems.ascensionAmulet, 'H', EnigmaticItems.twistedHeart);
        shaped(ev, new ItemStack(EnigmaticItems.deceptionAmulet, 1), 160.0F, "GFG", "SAS", "GEG",
                'G', Item.ingotGold, 'F', Item.fermentedSpiderEye, 'S', EnigmaticItems.soulDust,
                'A', EnigmaticItems.unwitnessedAmulet, 'E', Item.emerald);
        shaped(ev, new ItemStack(EnigmaticItems.insignia, 1), 200.0F, "GDG", "IHI", "GEG",
                'G', Item.ingotGold, 'D', Item.diamond, 'I', EnigmaticItems.ichorDroplet,
                'H', EnigmaticItems.earthHeart, 'E', Item.emerald);
        shaped(ev, new ItemStack(EnigmaticItems.despairInsignia, 1), 240.0F, "VTV", "SIS", "VTV",
                'V', EnigmaticItems.evilIngot, 'T', EnigmaticItems.twistedHeart, 'S', EnigmaticItems.soulDust,
                'I', EnigmaticItems.insignia);

        // 壮丽鞘翅 (enigmatic_elytra): explicitly includes Elytra mod's ELYTRA ('X')!
        shaped(ev, new ItemStack(EnigmaticItems.enigmaticElytra, 1), 300.0F, "GAG", "EXE", "DND",
                'G', Item.ghastTear, 'A', EnigmaticItems.angelBlessing, 'E', EnigmaticItems.etheriumIngot,
                'X', baseElytra, 'D', EnigmaticItems.astralDust, 'N', EnigmaticItems.eyeOfNebula);
        // 混沌之傲 (chaos_elytra): crafted from Elytra or Majestic Elytra
        shaped(ev, new ItemStack(EnigmaticItems.chaosElytra, 1), 380.0F, "CWC", "VXE", "DPD",
                'C', EnigmaticItems.cosmicHeart, 'W', EnigmaticItems.abyssalHeart, 'V', EnigmaticItems.evilIngot,
                'X', EnigmaticItems.enigmaticElytra, 'E', EnigmaticItems.evilIngot,
                'D', EnigmaticItems.evilEssence, 'P', EnigmaticItems.voidPearl);
        shaped(ev, new ItemStack(EnigmaticItems.chaosElytra, 1), 380.0F, "CWC", "VXV", "DPD",
                'C', EnigmaticItems.cosmicHeart, 'W', EnigmaticItems.abyssalHeart, 'V', EnigmaticItems.evilIngot,
                'X', baseElytra, 'D', EnigmaticItems.evilEssence, 'P', EnigmaticItems.voidPearl);

        // 14 Spellstones
        // [v1.2.5] Moved to structure loot chest
        // [v1.2.5] Moved to structure loot chest
        // [v1.2.5] Moved to structure loot chest
        shaped(ev, new ItemStack(EnigmaticItems.angelBlessing, 1), 180.0F, "FGF", "QHQ", "FEF",
                'F', Item.feather, 'G', Item.ingotGold, 'Q', Item.netherQuartz, 'H', EnigmaticItems.earthHeart, 'E', Item.ghastTear);
        shaped(ev, new ItemStack(EnigmaticItems.eyeOfNebula, 1), 220.0F, "APA", "EHE", "APA",
                'A', EnigmaticItems.astralDust, 'P', Item.enderPearl, 'E', Item.eyeOfEnder, 'H', EnigmaticItems.earthHeart);
        shaped(ev, new ItemStack(EnigmaticItems.voidPearl, 1), 260.0F, "OAO", "ENE", "OVO",
                'O', Block.obsidian, 'A', EnigmaticItems.astralDust, 'E', Item.eyeOfEnder, 'N', EnigmaticItems.eyeOfNebula, 'V', EnigmaticItems.evilEssence);
        shaped(ev, new ItemStack(EnigmaticItems.theCube, 1), 380.0F, "ECE", "GBO", "AVA",
                'E', EnigmaticItems.etheriumIngot, 'C', EnigmaticItems.cosmicHeart, 'G', EnigmaticItems.golemHeart,
                'B', EnigmaticItems.blazingCore, 'O', EnigmaticItems.oceanStone, 'A', EnigmaticItems.angelBlessing, 'V', EnigmaticItems.voidPearl);
        // [v1.2.5] Moved to structure loot chest
        // [v1.2.5] Moved to structure loot chest
        // [v1.2.5] Moved to structure loot chest
        shaped(ev, new ItemStack(EnigmaticItems.etheriumCore, 1), 280.0F, "EAE", "CHC", "EME",
                'E', EnigmaticItems.etheriumIngot, 'A', EnigmaticItems.astralDust, 'C', EnigmaticItems.cosmicHeart,
                'H', EnigmaticItems.earthHeart, 'M', topMetal);
        shaped(ev, new ItemStack(EnigmaticItems.illusionLantern, 1), 200.0F, "GSG", "LHL", "GAG",
                'G', Item.ingotGold, 'S', EnigmaticItems.soulDust, 'L', Block.glowStone, 'H', EnigmaticItems.earthHeart, 'A', EnigmaticItems.astralDust);
        shaped(ev, new ItemStack(EnigmaticItems.primevalCube, 1), 420.0F, "EAE", "LCR", "PIP",
                'E', EnigmaticItems.etheriumBlock, 'A', EnigmaticItems.abyssalHeart, 'L', EnigmaticItems.lostEngine,
                'C', EnigmaticItems.theCube, 'R', EnigmaticItems.revivalLeaf, 'P', topMetal, 'I', EnigmaticItems.etheriumCore);
        shaped(ev, new ItemStack(EnigmaticItems.enigmaticItem, 1), 500.0F, "BCB", "NPN", "EAE",
                'B', EnigmaticItems.etheriumBlock, 'C', EnigmaticItems.cosmicHeart, 'N', Item.netherStar,
                'P', EnigmaticItems.primevalCube, 'E', EnigmaticItems.evilIngot, 'A', EnigmaticItems.abyssalHeart);

        // 14 Scrolls
        shaped(ev, new ItemStack(EnigmaticItems.xpScroll, 1), 120.0F, "EGE", "LSL", "EGE",
                'E', Item.emerald, 'G', Item.ingotGold, 'L', new ItemStack(Item.dyePowder, 1, 4), 'S', EnigmaticItems.thiccScroll);
        shaped(ev, new ItemStack(EnigmaticItems.cursedXpScroll, 1), 200.0F, "VSV", "DXD", "VHV",
                'V', EnigmaticItems.evilEssence, 'S', EnigmaticItems.soulDust, 'D', EnigmaticItems.darkestScroll,
                'X', EnigmaticItems.xpScroll, 'H', EnigmaticItems.twistedHeart);
        shaped(ev, new ItemStack(EnigmaticItems.escapeScroll, 1), 140.0F, "PEP", "GSC", "PEP",
                'P', Item.enderPearl, 'E', Item.feather, 'G', Item.ghastTear, 'S', EnigmaticItems.thiccScroll, 'C', Item.compass);
        shaped(ev, new ItemStack(EnigmaticItems.heavenScroll, 1), 180.0F, "FGF", "ASA", "FQF",
                'F', Item.feather, 'G', Item.ingotGold, 'A', EnigmaticItems.astralDust, 'S', EnigmaticItems.thiccScroll, 'Q', Item.ghastTear);
        shaped(ev, new ItemStack(EnigmaticItems.fabulousScroll, 1), 280.0F, "AEA", "CHC", "AFA",
                'A', EnigmaticItems.astralDust, 'E', EnigmaticItems.etheriumIngot, 'C', EnigmaticItems.cosmicHeart,
                'H', EnigmaticItems.heavenScroll, 'F', Item.netherStar);
        shaped(ev, new ItemStack(EnigmaticItems.cursedScroll, 1), 220.0F, "VTV", "SDS", "VEV",
                'V', EnigmaticItems.evilEssence, 'T', EnigmaticItems.twistedHeart, 'S', EnigmaticItems.soulDust,
                'D', EnigmaticItems.darkestScroll, 'E', EnigmaticItems.evilIngot);
        shaped(ev, new ItemStack(EnigmaticItems.avariceScroll, 1), 180.0F, "GEG", "DSD", "GEG",
                'G', Item.ingotGold, 'E', Item.emerald, 'D', EnigmaticItems.darkestScroll, 'S', Item.diamond);
        shaped(ev, new ItemStack(EnigmaticItems.cosmicScroll, 1), 260.0F, "AEA", "CSC", "AEA",
                'A', EnigmaticItems.astralDust, 'E', EnigmaticItems.etheriumIngot, 'C', EnigmaticItems.cosmicHeart, 'S', EnigmaticItems.thiccScroll);
        shaped(ev, new ItemStack(EnigmaticItems.nightScroll, 1), 160.0F, "OSO", "EDE", "OVO",
                'O', Block.obsidian, 'S', EnigmaticItems.soulDust, 'E', Item.spiderEye, 'D', EnigmaticItems.darkestScroll, 'V', EnigmaticItems.evilEssence);
        shaped(ev, new ItemStack(EnigmaticItems.survivorScroll, 1), 120.0F, "LBL", "ASA", "LML",
                'L', Item.leather, 'B', Item.bread, 'A', Item.appleRed, 'S', EnigmaticItems.thiccScroll, 'M', Item.beefCooked);
        boolean tcLoaded = isTConstructLoaded();
        Item explorerBootIng = tcLoaded ? Item.bootsCopper : Item.bootsLeather;
        Item violenceAxeIng = tcLoaded ? Item.axeCopper : Item.axeIron;
        Item monsterSwordIng = tcLoaded ? Item.swordCopper : Item.swordIron;

        shaped(ev, new ItemStack(EnigmaticItems.explorerScroll, 1), 130.0F, "FCF", "BSB", "FMF",
                'F', Item.feather, 'C', Item.compass, 'B', explorerBootIng, 'S', EnigmaticItems.thiccScroll, 'M', Item.map);
        shaped(ev, new ItemStack(EnigmaticItems.explorerScroll, 1), 130.0F, "FCF", "LSL", "FMF",
                'F', Item.feather, 'C', Item.compass, 'L', Item.leather, 'S', EnigmaticItems.thiccScroll, 'M', Item.map);
        shaped(ev, new ItemStack(EnigmaticItems.hunterScroll, 1), 140.0F, "FAF", "BSB", "FAF",
                'F', Item.feather, 'A', Item.arrowIron, 'B', Item.bow, 'S', EnigmaticItems.thiccScroll);
        shaped(ev, new ItemStack(EnigmaticItems.thunderScroll, 1), 200.0F, "AMA", "QSQ", "AEA",
                'A', EnigmaticItems.astralDust, 'M', Item.ingotMithril, 'Q', Item.netherQuartz, 'S', EnigmaticItems.thiccScroll, 'E', Item.emerald);
        shaped(ev, new ItemStack(EnigmaticItems.violenceScroll, 1), 200.0F, "VAV", "SDS", "VHV",
                'V', EnigmaticItems.evilEssence, 'A', violenceAxeIng, 'S', EnigmaticItems.soulDust,
                'D', EnigmaticItems.darkestScroll, 'H', EnigmaticItems.twistedHeart);
        shaped(ev, new ItemStack(EnigmaticItems.violenceScroll, 1), 200.0F, "VAV", "SDS", "VHV",
                'V', EnigmaticItems.evilEssence, 'A', Item.ingotIron, 'S', EnigmaticItems.soulDust,
                'D', EnigmaticItems.darkestScroll, 'H', EnigmaticItems.twistedHeart);

        // 8 Emblems / Charms
        shaped(ev, new ItemStack(EnigmaticItems.monsterCharm, 1), 160.0F, "GSG", "BHB", "GIG",
                'G', Item.ingotGold, 'S', monsterSwordIng, 'B', Item.bone, 'H', EnigmaticItems.earthHeart, 'I', EnigmaticItems.soulDust);
        shaped(ev, new ItemStack(EnigmaticItems.monsterCharm, 1), 160.0F, "GSG", "BHB", "GIG",
                'G', Item.ingotGold, 'S', Item.ingotIron, 'B', Item.bone, 'H', EnigmaticItems.earthHeart, 'I', EnigmaticItems.soulDust);
        if (tcLoaded) {
            shaped(ev, new ItemStack(EnigmaticItems.miningCharm, 1), 160.0F, "APA", "EHE", "GDG",
                    'A', Item.ingotAncientMetal, 'P', Item.pickaxeCopper, 'E', Item.emerald,
                    'H', EnigmaticItems.earthHeart, 'G', Item.ingotGold, 'D', Item.diamond);
        } else {
            shaped(ev, new ItemStack(EnigmaticItems.miningCharm, 1), 160.0F, "GPG", "EHE", "GDG",
                    'G', Item.ingotGold, 'P', Item.pickaxeAncientMetal, 'E', Item.emerald,
                    'H', EnigmaticItems.earthHeart, 'D', Item.diamond);
        }
        shaped(ev, new ItemStack(EnigmaticItems.miningCharm, 1), 160.0F, "GAG", "EHE", "GDG",
                'G', Item.ingotGold, 'A', Item.ingotAncientMetal, 'E', Item.emerald,
                'H', EnigmaticItems.earthHeart, 'D', Item.diamond);
        shaped(ev, new ItemStack(EnigmaticItems.berserkCharm, 1), 220.0F, "VBV", "MHT", "VBV",
                'V', EnigmaticItems.evilEssence, 'B', Item.blazePowder, 'M', EnigmaticItems.monsterCharm, 'H', EnigmaticItems.twistedHeart, 'T', EnigmaticItems.evilIngot);
        shaped(ev, new ItemStack(EnigmaticItems.hellBladeCharm, 1), 220.0F, "BRB", "VHV", "BIB",
                'B', Item.blazePowder, 'R', Item.blazeRod, 'V', EnigmaticItems.evilEssence, 'H', EnigmaticItems.twistedHeart, 'I', EnigmaticItems.ichorDroplet);
        shaped(ev, new ItemStack(EnigmaticItems.scorchedCharm, 1), 180.0F, "BMB", "QHQ", "BGB",
                'B', Item.blazeRod, 'M', Item.magmaCream, 'Q', Item.netherQuartz, 'H', EnigmaticItems.earthHeart, 'G', Item.ingotGold);
        shaped(ev, new ItemStack(EnigmaticItems.adventureCharm, 1), 220.0F, "MEM", "AHA", "MDM",
                'M', Item.ingotMithril, 'E', EnigmaticItems.explorerScroll, 'A', EnigmaticItems.astralDust, 'H', EnigmaticItems.earthHeart, 'D', Item.diamond);
        shaped(ev, new ItemStack(EnigmaticItems.forgerGem, 1), 180.0F, "MAM", "DHD", "MMM",
                'M', Item.ingotMithril, 'A', EnigmaticItems.mendingMixture, 'D', Item.diamond, 'H', EnigmaticItems.earthHeart);
        shaped(ev, new ItemStack(EnigmaticItems.forgerCrystal, 1), 300.0F, "EAE", "CFC", "EME",
                'E', EnigmaticItems.etheriumIngot, 'A', EnigmaticItems.astralDust, 'C', EnigmaticItems.cosmicHeart,
                'F', EnigmaticItems.forgerGem, 'M', topMetal);

        // Etherium Armor & Tools + Astral Breaker
        shaped(ev, new ItemStack(EnigmaticItems.etheriumHelmet, 1), 260.0F, "EEE", "E E", 'E', EnigmaticItems.etheriumIngot);
        shaped(ev, new ItemStack(EnigmaticItems.etheriumChestplate, 1), 320.0F, "E E", "EEE", "EEE", 'E', EnigmaticItems.etheriumIngot);
        shaped(ev, new ItemStack(EnigmaticItems.etheriumLeggings, 1), 300.0F, "EEE", "E E", "E E", 'E', EnigmaticItems.etheriumIngot);
        shaped(ev, new ItemStack(EnigmaticItems.etheriumBoots, 1), 240.0F, "E E", "E E", 'E', EnigmaticItems.etheriumIngot);
        shaped(ev, new ItemStack(EnigmaticItems.etheriumPickaxe, 1), 260.0F, "EEE", " R ", " R ", 'E', EnigmaticItems.etheriumIngot, 'R', EnigmaticItems.enderRod);
        shaped(ev, new ItemStack(EnigmaticItems.etheriumAxe, 1), 260.0F, "EE", "ER", " R", 'E', EnigmaticItems.etheriumIngot, 'R', EnigmaticItems.enderRod);
        shaped(ev, new ItemStack(EnigmaticItems.etheriumShovel, 1), 220.0F, "E", "R", "R", 'E', EnigmaticItems.etheriumIngot, 'R', EnigmaticItems.enderRod);
        shaped(ev, new ItemStack(EnigmaticItems.etheriumSword, 1), 260.0F, "E", "E", "R", 'E', EnigmaticItems.etheriumIngot, 'R', EnigmaticItems.enderRod);
        shaped(ev, new ItemStack(EnigmaticItems.etheriumScythe, 1), 260.0F, "EEE", "  R", " R ", 'E', EnigmaticItems.etheriumIngot, 'R', EnigmaticItems.enderRod);
        shaped(ev, new ItemStack(EnigmaticItems.astralBreaker, 1), 400.0F, "ACA", "PSA", " R ",
                'A', EnigmaticItems.astralBlock, 'C', EnigmaticItems.cosmicHeart, 'P', EnigmaticItems.etheriumPickaxe,
                'S', EnigmaticItems.etheriumShovel, 'R', EnigmaticItems.etheriumAxe);

        // Legendary Weapons, Tomes, Bow & Extradimensional Scepter (removed quartz_scepter & annihilating_sword)
        shapeless(ev, new ItemStack(EnigmaticItems.theAcknowledgment, 1), 20.0F, Item.book, Item.goldNugget);
        shaped(ev, new ItemStack(EnigmaticItems.theTwist, 1), 240.0F, "VTV", "DBD", "VSV",
                'V', EnigmaticItems.evilEssence, 'T', EnigmaticItems.twistedHeart, 'D', EnigmaticItems.darkestScroll,
                'B', EnigmaticItems.theAcknowledgment, 'S', EnigmaticItems.soulDust);
        shaped(ev, new ItemStack(EnigmaticItems.theInfinitum, 1), 380.0F, "EAE", "CTC", "VIV",
                'E', EnigmaticItems.etheriumIngot, 'A', EnigmaticItems.abyssalHeart, 'C', EnigmaticItems.cosmicHeart,
                'T', EnigmaticItems.theTwist, 'V', EnigmaticItems.evilIngot, 'I', topMetal);
        shaped(ev, new ItemStack(EnigmaticItems.theBless, 1), 340.0F, "SCS", "PBP", "IEI",
                'S', EnigmaticItems.sacredCrystal, 'C', EnigmaticItems.cosmicHeart, 'P', EnigmaticItems.pureHeart,
                'B', EnigmaticItems.theAcknowledgment, 'I', EnigmaticItems.ichorDroplet, 'E', EnigmaticItems.etheriumIngot);
        shaped(ev, new ItemStack(EnigmaticItems.falseJustice, 1), 320.0F, "VSV", "TBT", "VEV",
                'V', EnigmaticItems.evilIngot, 'S', EnigmaticItems.sacredCrystal, 'T', EnigmaticItems.twistedHeart,
                'B', Item.book, 'E', EnigmaticItems.etheriumIngot);
        shaped(ev, new ItemStack(EnigmaticItems.forbiddenAxe, 1), 260.0F, "AA", "AR", " V",
                'A', Item.ingotAdamantium, 'R', EnigmaticItems.enderRod, 'V', EnigmaticItems.evilEssence);
        shaped(ev, new ItemStack(EnigmaticItems.enderSlayer, 1), 220.0F, " O ", "OEO", " R ",
                'O', Block.obsidian, 'E', Item.eyeOfEnder, 'R', EnigmaticItems.enderRod);
        shaped(ev, new ItemStack(EnigmaticItems.eldritchPan, 1), 280.0F, "VVV", "VHV", " R ",
                'V', EnigmaticItems.evilIngot, 'H', EnigmaticItems.abyssalHeart, 'R', EnigmaticItems.enderRod);
        shaped(ev, new ItemStack(EnigmaticItems.theJudgement, 1), 320.0F, " E ", "SES", " R ",
                'E', EnigmaticItems.etheriumIngot, 'S', EnigmaticItems.sacredCrystal, 'R', EnigmaticItems.enderRod);
        shaped(ev, new ItemStack(EnigmaticItems.infernalShield, 1), 260.0F, "OBO", "VHV", "OIO",
                'O', Block.obsidian, 'B', EnigmaticItems.blazingCore, 'V', EnigmaticItems.evilIngot,
                'H', EnigmaticItems.twistedHeart, 'I', Item.ingotMithril);
        shaped(ev, new ItemStack(EnigmaticItems.disasterSword, 1), 320.0F, " V ", "VTV", " R ",
                'V', EnigmaticItems.evilIngot, 'T', EnigmaticItems.twistedHeart, 'R', EnigmaticItems.enderRod);
        shaped(ev, new ItemStack(EnigmaticItems.dragonBow, 1), 340.0F, " ES", "CRS", " ES",
                'E', EnigmaticItems.etheriumIngot, 'S', Item.silk, 'C', EnigmaticItems.cosmicHeart, 'R', EnigmaticItems.enderRod);
        shaped(ev, new ItemStack(EnigmaticItems.astralSpear, 1), 300.0F, " AE", " RA", "R  ",
                'A', EnigmaticItems.astralDust, 'E', EnigmaticItems.etheriumIngot, 'R', EnigmaticItems.enderRod);
        shaped(ev, new ItemStack(EnigmaticItems.ichorSpear, 1), 260.0F, " IG", " RI", "R  ",
                'I', EnigmaticItems.ichorDroplet, 'G', Item.ingotMithril, 'R', EnigmaticItems.enderRod);
        shaped(ev, new ItemStack(EnigmaticItems.evilDagger, 1), 220.0F, " Q ", "QXQ", " R ",
                'Q', EnigmaticItems.evilEssence, 'X', EnigmaticItems.evilIngot, 'R', EnigmaticItems.enderRod);
        shaped(ev, new ItemStack(EnigmaticItems.extradimensionalScepter, 1), 280.0F, " AE", " QK", "R  ",
                'A', EnigmaticItems.astralDust, 'E', EnigmaticItems.etheriumIngot, 'Q', Block.blockNetherQuartz,
                'K', EnigmaticItems.extradimensionalEye, 'R', EnigmaticItems.enderRod);

        // Consumables, Transposers & Utility Relics (removed curse_transposer, updated animal_guidebook & antique_bag!)
        shaped(ev, new ItemStack(EnigmaticItems.forbiddenFruit, 1), 240.0F, "VSV", "NAN", "VTV",
                'V', EnigmaticItems.evilEssence, 'S', EnigmaticItems.soulDust, 'N', Item.netherStalkSeeds,
                'A', Item.appleGold, 'T', EnigmaticItems.twistedHeart);
        shaped(ev, new ItemStack(EnigmaticItems.redemptionPotion, 1), 240.0F, " G ", "IPI", " T ",
                'G', Item.ghastTear, 'I', EnigmaticItems.ichorDroplet, 'P', Item.potion, 'T', Item.emerald);
        shaped(ev, new ItemStack(EnigmaticItems.unholyGrail, 1), 260.0F, "G G", "GVG", " T ",
                'G', Item.ingotGold, 'V', EnigmaticItems.evilEssence, 'T', EnigmaticItems.twistedHeart);
        shaped(ev, new ItemStack(EnigmaticItems.astralFruit, 1), 280.0F, "AAA", "ECE", "AGA",
                'A', EnigmaticItems.astralDust, 'E', EnigmaticItems.etheriumNugget, 'C', Item.appleGold, 'G', Item.diamond);
        shaped(ev, new ItemStack(EnigmaticItems.ichorBottle, 1), 200.0F, " I ", "IBI", " G ",
                'I', EnigmaticItems.ichorDroplet, 'B', Item.glassBottle, 'G', Item.goldNugget);
        shapeless(ev, new ItemStack(EnigmaticItems.twistedPotion, 1), 120.0F, Item.glassBottle, EnigmaticItems.evilEssence, Item.blazePowder);
        shapeless(ev, new ItemStack(EnigmaticItems.blessPotion, 1), 160.0F, EnigmaticItems.ichorBottle, EnigmaticItems.sacredCrystal);
        shapeless(ev, new ItemStack(EnigmaticItems.astralPotion, 1), 160.0F, Item.glassBottle, EnigmaticItems.astralDust, Item.glowstone);
        shapeless(ev, new ItemStack(EnigmaticItems.ichorCurseBottle, 1), 160.0F, EnigmaticItems.ichorBottle, EnigmaticItems.evilEssence);
        shapeless(ev, new ItemStack(EnigmaticItems.ichoroot, 2), 100.0F, Item.goldenCarrot, EnigmaticItems.ichorDroplet);
        shapeless(ev, new ItemStack(EnigmaticItems.astralPotato, 2), 100.0F, Item.bakedPotato, EnigmaticItems.astralDust);

        shaped(ev, new ItemStack(EnigmaticItems.voidTome, 1), 280.0F, "OVO", "ABA", "OVO",
                'O', Block.obsidian, 'V', EnigmaticItems.evilIngot, 'A', EnigmaticItems.astralDust, 'B', Item.book);
        shaped(ev, new ItemStack(EnigmaticItems.soulCompass, 1), 140.0F, " S ", "SCS", " S ",
                'S', EnigmaticItems.soulDust, 'C', Item.compass);
        shaped(ev, new ItemStack(EnigmaticItems.cursedStone, 1), 200.0F, "ONO", "NSN", "ONO",
                'O', Block.obsidian, 'N', Block.netherrack, 'S', EnigmaticItems.soulDust);
        shaped(ev, new ItemStack(EnigmaticItems.blessStone, 1), 320.0F, "SCS", "IPI", "SCS",
                'S', EnigmaticItems.sacredCrystal, 'C', EnigmaticItems.cosmicHeart, 'I', EnigmaticItems.ichorDroplet, 'P', EnigmaticItems.pureHeart);
        shapeless(ev, new ItemStack(EnigmaticItems.recallPotion, 2), 100.0F, Item.glassBottle, Item.enderPearl, EnigmaticItems.astralDust);
        shaped(ev, new ItemStack(EnigmaticItems.twistedMirror, 1), 220.0F, "VGV", "GPG", "VTV",
                'V', EnigmaticItems.evilEssence, 'G', Block.thinGlass, 'P', EnigmaticItems.recallPotion, 'T', EnigmaticItems.twistedHeart);
        shaped(ev, new ItemStack(EnigmaticItems.mendingMixture, 2), 160.0F, " A ", "EGB", " D ",
                'A', EnigmaticItems.astralDust, 'E', Item.emerald, 'G', Item.glassBottle, 'B', Item.blazePowder, 'D', Item.diamond);
        shaped(ev, new ItemStack(EnigmaticItems.enchantmentTransposer, 1), 140.0F, " L ", "GBG", " P ",
                'L', new ItemStack(Item.dyePowder, 1, 4), 'G', Item.goldNugget, 'B', Item.book, 'P', Item.blazePowder);
        shaped(ev, new ItemStack(EnigmaticItems.blessAmplifier, 1), 280.0F, "SCS", "IBI", "AEA",
                'S', EnigmaticItems.sacredCrystal, 'C', EnigmaticItems.astralDust, 'I', EnigmaticItems.ichorDroplet,
                'B', Item.book, 'A', Item.diamond, 'E', EnigmaticItems.etheriumNugget);
        shaped(ev, new ItemStack(EnigmaticItems.infinimeal, 1), 160.0F, "BEB", "EHE", "BEB",
                'B', new ItemStack(Item.dyePowder, 1, 15), 'E', Item.emerald, 'H', EnigmaticItems.earthHeart);
        shaped(ev, new ItemStack(EnigmaticItems.megaSponge, 1), 160.0F, "WGW", "EHE", "WGW",
                'W', Block.cloth, 'G', Item.ingotGold, 'E', Item.enderPearl, 'H', EnigmaticItems.earthHeart);
        shaped(ev, new ItemStack(EnigmaticItems.voidStone, 1), 120.0F, "OOO", "OEO", "OOO",
                'O', Block.obsidian, 'E', Item.enderPearl);
        shaped(ev, new ItemStack(EnigmaticItems.extradimensionalEye, 1), 160.0F, " G ", "APA", " G ",
                'G', Item.ingotGold, 'A', EnigmaticItems.astralDust, 'P', Item.eyeOfEnder);
        shaped(ev, new ItemStack(EnigmaticItems.enchanterPearl, 1), 220.0F, "VAV", "EPE", "VLV",
                'V', EnigmaticItems.evilEssence, 'A', EnigmaticItems.astralDust, 'E', Item.emerald,
                'P', Item.enderPearl, 'L', new ItemStack(Item.dyePowder, 1, 4));
        shaped(ev, new ItemStack(EnigmaticItems.guardianHeart, 1), 220.0F, "DED", "FOF", "DED",
                'D', Item.diamond, 'E', Item.emerald, 'F', Item.fishRaw, 'O', EnigmaticItems.oceanStone);
        shaped(ev, new ItemStack(EnigmaticItems.totemOfMalice, 1), 240.0F, "VEV", "GHT", " V ",
                'V', EnigmaticItems.evilIngot, 'E', Item.emerald, 'G', Item.ingotGold, 'H', EnigmaticItems.twistedHeart, 'T', EnigmaticItems.soulDust);

        // 兽友指南 (animal_guidebook): carrot replaced with potato!
        shapeless(ev, new ItemStack(EnigmaticItems.animalGuidebook, 1), 60.0F, Item.book, Item.wheat, Item.potato, Item.feather);
        shaped(ev, new ItemStack(EnigmaticItems.odeToLiving, 1), 180.0F, "GEG", "IHI", "GAG",
                'G', Item.ingotGold, 'E', Item.emerald, 'I', EnigmaticItems.ichorDroplet, 'H', EnigmaticItems.earthHeart, 'A', EnigmaticItems.animalGuidebook);
        shapeless(ev, new ItemStack(EnigmaticItems.hunterGuidebook, 1), 80.0F, Item.book, Item.bone, Item.beefRaw, Item.arrowIron);
        shaped(ev, new ItemStack(EnigmaticItems.sanguinaryHandbook, 1), 200.0F, "VSV", "BHB", "VTV",
                'V', EnigmaticItems.evilEssence, 'S', EnigmaticItems.soulDust, 'B', Item.blazePowder,
                'H', EnigmaticItems.hunterGuidebook, 'T', EnigmaticItems.twistedHeart);

        // 古旧书袋 (antique_bag): added crafting recipe!
        shaped(ev, new ItemStack(EnigmaticItems.antiqueBag, 1), 120.0F, "SLS", "LBL", "LGL",
                'S', Item.silk, 'L', Item.leather, 'B', Item.book, 'G', Item.goldNugget);

        // Soft-compat recipes with MITE-ITF-Reborn (黄昏重生): Uru Ingot & ITF Ender Rod (末影棒)
        registerITFCompatRecipes(ev);
    }

    private static void registerITFCompatRecipes(RecipeRegistryEvent ev) {
        Item uruIngot = org.moddedmite.enigmatic.compat.EnigmaticITFCompat.getUruIngot();
        if (uruIngot != null) {
            uruIngot.setCraftingDifficultyAsComponent(200.0F);
            shaped(ev, new ItemStack(EnigmaticItems.ascensionAmulet, 1), 300.0F, "EAE", "CMC", "EIE",
                    'E', EnigmaticItems.etheriumIngot, 'A', EnigmaticItems.astralDust, 'C', EnigmaticItems.cosmicHeart,
                    'M', new ItemStack(EnigmaticItems.enigmaticAmulet, 1, 32767), 'I', uruIngot);
            shaped(ev, new ItemStack(EnigmaticItems.etheriumCore, 1), 320.0F, "EAE", "BCB", "EME",
                    'E', EnigmaticItems.etheriumIngot, 'A', EnigmaticItems.astralDust, 'B', EnigmaticItems.etheriumBlock,
                    'C', EnigmaticItems.golemHeart, 'M', uruIngot);
            shaped(ev, new ItemStack(EnigmaticItems.primevalCube, 1), 400.0F, "ECE", "ATA", "EME",
                    'E', EnigmaticItems.etheriumBlock, 'C', EnigmaticItems.cosmicHeart, 'A', EnigmaticItems.abyssalHeart,
                    'T', EnigmaticItems.theCube, 'M', uruIngot);
            shaped(ev, new ItemStack(EnigmaticItems.forgerCrystal, 1), 300.0F, "EAE", "CFC", "EME",
                    'E', EnigmaticItems.etheriumIngot, 'A', EnigmaticItems.astralDust, 'C', EnigmaticItems.cosmicHeart,
                    'F', EnigmaticItems.forgerGem, 'M', uruIngot);
            shaped(ev, new ItemStack(EnigmaticItems.theInfinitum, 1), 380.0F, "EAE", "CTC", "VIV",
                    'E', EnigmaticItems.etheriumIngot, 'A', EnigmaticItems.abyssalHeart, 'C', EnigmaticItems.cosmicHeart,
                    'T', EnigmaticItems.theTwist, 'V', EnigmaticItems.evilIngot, 'I', uruIngot);
            shaped(ev, new ItemStack(EnigmaticItems.forbiddenAxe, 1), 260.0F, "AA", "AR", " V",
                    'A', uruIngot, 'R', EnigmaticItems.enderRod, 'V', EnigmaticItems.evilEssence);
        }

        Item itfRod = org.moddedmite.enigmatic.compat.EnigmaticITFCompat.getITFEnderRod();
        if (itfRod != null) {
            itfRod.setCraftingDifficultyAsComponent(50.0F);
            // 1:1 bidirectional conversion between ITF 末影棒 and Enigmatic 末影杆
            shapeless(ev, new ItemStack(EnigmaticItems.enderRod, 1), 10.0F, itfRod);
            shapeless(ev, new ItemStack(itfRod, 1), 10.0F, EnigmaticItems.enderRod);

            // Direct weapon/tool crafting with ITF 末影棒 so players never get stuck
            shaped(ev, new ItemStack(EnigmaticItems.etheriumPickaxe, 1), 260.0F, "EEE", " R ", " R ", 'E', EnigmaticItems.etheriumIngot, 'R', itfRod);
            shaped(ev, new ItemStack(EnigmaticItems.etheriumAxe, 1), 260.0F, "EE", "ER", " R", 'E', EnigmaticItems.etheriumIngot, 'R', itfRod);
            shaped(ev, new ItemStack(EnigmaticItems.etheriumShovel, 1), 220.0F, "E", "R", "R", 'E', EnigmaticItems.etheriumIngot, 'R', itfRod);
            shaped(ev, new ItemStack(EnigmaticItems.etheriumSword, 1), 260.0F, "E", "E", "R", 'E', EnigmaticItems.etheriumIngot, 'R', itfRod);
            shaped(ev, new ItemStack(EnigmaticItems.etheriumScythe, 1), 260.0F, "EEE", "  R", " R ", 'E', EnigmaticItems.etheriumIngot, 'R', itfRod);
            shaped(ev, new ItemStack(EnigmaticItems.forbiddenAxe, 1), 260.0F, "AA", "AR", " V", 'A', Item.ingotAdamantium, 'R', itfRod, 'V', EnigmaticItems.evilEssence);
            if (uruIngot != null) {
                shaped(ev, new ItemStack(EnigmaticItems.forbiddenAxe, 1), 260.0F, "AA", "AR", " V", 'A', uruIngot, 'R', itfRod, 'V', EnigmaticItems.evilEssence);
            }
            shaped(ev, new ItemStack(EnigmaticItems.enderSlayer, 1), 220.0F, " O ", "OEO", " R ", 'O', Block.obsidian, 'E', Item.eyeOfEnder, 'R', itfRod);
            shaped(ev, new ItemStack(EnigmaticItems.eldritchPan, 1), 280.0F, "VVV", "VHV", " R ", 'V', EnigmaticItems.evilIngot, 'H', EnigmaticItems.abyssalHeart, 'R', itfRod);
            shaped(ev, new ItemStack(EnigmaticItems.theJudgement, 1), 320.0F, " E ", "SES", " R ", 'E', EnigmaticItems.etheriumIngot, 'S', EnigmaticItems.sacredCrystal, 'R', itfRod);
            shaped(ev, new ItemStack(EnigmaticItems.disasterSword, 1), 320.0F, " V ", "VTV", " R ", 'V', EnigmaticItems.evilIngot, 'T', EnigmaticItems.twistedHeart, 'R', itfRod);
            shaped(ev, new ItemStack(EnigmaticItems.dragonBow, 1), 340.0F, " ES", "CRS", " ES", 'E', EnigmaticItems.etheriumIngot, 'S', Item.silk, 'C', EnigmaticItems.cosmicHeart, 'R', itfRod);
            shaped(ev, new ItemStack(EnigmaticItems.astralSpear, 1), 300.0F, " AE", " RA", "R  ", 'A', EnigmaticItems.astralDust, 'E', EnigmaticItems.etheriumIngot, 'R', itfRod);
            shaped(ev, new ItemStack(EnigmaticItems.ichorSpear, 1), 260.0F, " IG", " RI", "R  ", 'I', EnigmaticItems.ichorDroplet, 'G', Item.ingotMithril, 'R', itfRod);
            shaped(ev, new ItemStack(EnigmaticItems.evilDagger, 1), 220.0F, " Q ", "QXQ", " R ", 'Q', EnigmaticItems.evilEssence, 'X', EnigmaticItems.evilIngot, 'R', itfRod);
            shaped(ev, new ItemStack(EnigmaticItems.extradimensionalScepter, 1), 280.0F, " AE", " QK", "R  ",
                    'A', EnigmaticItems.astralDust, 'E', EnigmaticItems.etheriumIngot, 'Q', Block.blockNetherQuartz,
                    'K', EnigmaticItems.extradimensionalEye, 'R', itfRod);
        }
    }

    /**
     * Invoked at the end of CraftingManager.<init>() after RecipeHelper and RecipeSorter finish:
     * 1) Clears workbench hardness requirement on ingot/nugget conversions (matching vanilla ItemIngot)
     * 2) Normalizes ETHERIUM / NEFARIOUS workbench check material to vanilla Material.mithril so MITE,
     *    ITF-Reborn, RustedIronCore, and EMI recognize Mithril/Tungsten/Adamantium workbenches natively!
     * 3) Appends the 3 DynamicEnigmaticRecipe handlers safely without NPE on CraftingManager.getInstance().
     */
    public interface IRecipeAdder {
        net.minecraft.ShapedRecipes addShaped(ItemStack out, boolean includeInLowest, Object[] args);
        net.minecraft.ShapelessRecipes addShapeless(ItemStack out, boolean includeInLowest, Object[] args);
    }

    private static Boolean cachedTConstructLoaded = null;

    public static boolean isTConstructLoaded() {
        if (cachedTConstructLoaded == null) {
            boolean found = false;
            try {
                ClassLoader cl = EnigmaticRecipes.class.getClassLoader();
                found = cl != null && cl.getResource("tconstruct_mite.mixins.json") != null;
            } catch (Throwable ignored) {
            }
            cachedTConstructLoaded = Boolean.valueOf(found);
        }
        return cachedTConstructLoaded.booleanValue();
    }

    public static ItemStack cleanStack(ItemStack s) {
        if (s == null) return null;
        return new ItemStack(s.itemID, Math.max(1, s.stackSize), s.getItemSubtype());
    }

    public static final class RecipeSpec {
        public final boolean shapeless;
        public final ItemStack output;
        public final float difficulty;
        public final Object[] args;

        public RecipeSpec(boolean shapeless, ItemStack output, float difficulty, Object[] args) {
            this.shapeless = shapeless;
            this.output = cleanStack(output);
            this.difficulty = difficulty;
            this.args = args;
        }
    }

    public static final java.util.List<RecipeSpec> ALL_SPECS = new java.util.ArrayList<RecipeSpec>();
    public static final java.util.List<IRecipe> SNAPSHOT_RECIPES = new java.util.ArrayList<IRecipe>();
    private static final java.util.Set<IRecipe> ENIGMATIC_RECIPE_SET =
            java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<IRecipe, Boolean>());
    private static int lastVerifiedRecipeCount = -1;

    private static long outputKey(ItemStack s) {
        return (((long) s.itemID) << 16) | (s.getItemSubtype() & 0xFFFFL);
    }

    public static boolean isEnigmaticItemId(int id) {
        for (Block b : EnigmaticItems.REGISTERED_BLOCKS) {
            if (b != null && b.blockID == id) return true;
        }
        for (Item i : EnigmaticItems.REGISTERED_ITEMS) {
            if (i != null && i.itemID == id) return true;
        }
        return false;
    }

    public static boolean isElytraModItem(Item item) {
        if (item == null) return false;
        try {
            if (ElytraInit.ELYTRA != null && item == ElytraInit.ELYTRA) return true;
        } catch (Throwable ignored) {
        }
        return item.getClass().getName().startsWith("com.inf1nlty.elytra.");
    }

    public static boolean isProtectedModItem(Item item) {
        if (item == null) return false;
        return isEnigmaticItemId(item.itemID) || isElytraModItem(item);
    }

    public static boolean isEnigmaticRecipe(IRecipe recipe) {
        if (recipe == null) return false;
        if (ENIGMATIC_RECIPE_SET.contains(recipe) || (recipe instanceof DynamicEnigmaticRecipe)) {
            return true;
        }
        ItemStack out = recipe.getRecipeOutput();
        return out != null && isEnigmaticItemId(out.itemID);
    }

    public static boolean isProtectedModRecipe(IRecipe recipe) {
        if (recipe == null) return false;
        if (isEnigmaticRecipe(recipe)) return true;
        ItemStack out = recipe.getRecipeOutput();
        return out != null && out.getItem() != null && isProtectedModItem(out.getItem());
    }

    public static boolean isEnigmaticResult(CraftingResult res) {
        if (res == null) return false;
        if (res.recipe != null && isProtectedModRecipe(res.recipe)) return true;
        return res.item_stack != null && res.item_stack.getItem() != null && isProtectedModItem(res.item_stack.getItem());
    }

    /**
     * Pure vanilla 1.6.4-MITE ShapedRecipes grid matcher, completely immune to third-party @Inject cancellations
     * on ShapedRecipes.matches(). Works for both 3x3 workbenches and 2x2 player inventory grids.
     */
    public static boolean matchesShapedClean(int recipeWidth, int recipeHeight, ItemStack[] recipeItems, InventoryCrafting inv) {
        if (inv == null || recipeItems == null) return false;
        int gridDim = inv.getSizeInventory() >= 9 ? 3 : 2;
        if (recipeWidth > gridDim || recipeHeight > gridDim) return false;
        for (int offX = 0; offX <= gridDim - recipeWidth; offX++) {
            for (int offY = 0; offY <= gridDim - recipeHeight; offY++) {
                if (checkShapedOffset(recipeWidth, recipeHeight, recipeItems, inv, gridDim, offX, offY, true)) {
                    return true;
                }
                if (checkShapedOffset(recipeWidth, recipeHeight, recipeItems, inv, gridDim, offX, offY, false)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean checkShapedOffset(int w, int h, ItemStack[] items, InventoryCrafting inv,
                                             int gridDim, int offX, int offY, boolean mirror) {
        for (int x = 0; x < gridDim; x++) {
            for (int y = 0; y < gridDim; y++) {
                int rx = x - offX;
                int ry = y - offY;
                ItemStack expected = null;
                if (rx >= 0 && ry >= 0 && rx < w && ry < h) {
                    int idx = mirror ? (w - rx - 1 + ry * w) : (rx + ry * w);
                    if (idx >= 0 && idx < items.length) {
                        expected = items[idx];
                    }
                }
                ItemStack actual = inv.getStackInRowAndColumn(x, y);
                if (actual == null && expected == null) continue;
                if (actual == null || expected == null) return false;
                if (expected.itemID != actual.itemID) return false;
                if (expected.getItemSubtype() != 32767 && expected.getItemSubtype() != actual.getItemSubtype()) {
                    return false;
                }
            }
        }
        return true;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static boolean matchesShapelessClean(java.util.List recipeItems, InventoryCrafting inv) {
        if (inv == null || recipeItems == null) return false;
        int gridDim = inv.getSizeInventory() >= 9 ? 3 : 2;
        java.util.ArrayList remaining = new java.util.ArrayList(recipeItems);
        for (int y = 0; y < gridDim; y++) {
            for (int x = 0; x < gridDim; x++) {
                ItemStack actual = inv.getStackInRowAndColumn(x, y);
                if (actual != null) {
                    boolean matched = false;
                    java.util.Iterator it = remaining.iterator();
                    while (it.hasNext()) {
                        ItemStack req = (ItemStack) it.next();
                        if (req != null && actual.itemID == req.itemID
                                && (req.getItemSubtype() == 32767 || actual.getItemSubtype() == req.getItemSubtype())) {
                            matched = true;
                            it.remove();
                            break;
                        }
                    }
                    if (!matched) return false;
                }
            }
        }
        return remaining.isEmpty();
    }

    public static CraftingResult findFallbackEnigmaticResult(InventoryCrafting inv, World world) {
        if (inv == null || SNAPSHOT_RECIPES.isEmpty()) return null;
        for (int i = 0; i < SNAPSHOT_RECIPES.size(); i++) {
            IRecipe r = SNAPSHOT_RECIPES.get(i);
            if (r != null && r.matches(inv, world)) {
                CraftingResult res = r.getCraftingResult(inv);
                if (res != null) {
                    return res;
                }
            }
        }
        return null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void postInitRecipes(java.util.List recipeList, IRecipeAdder adder) {
        if (recipeList == null) return;
        SNAPSHOT_RECIPES.clear();
        ENIGMATIC_RECIPE_SET.clear();

        Item itfRod = org.moddedmite.enigmatic.compat.EnigmaticITFCompat.getITFEnderRod();
        int itfRodId = itfRod != null ? itfRod.itemID : -1;

        // 1. Count expected Enigmatic recipes per outputKey vs surviving recipes after MITE-ITE / TConstruct-MITE
        java.util.Map<Long, Integer> expectedCounts = new java.util.HashMap<Long, Integer>();
        for (RecipeSpec spec : ALL_SPECS) {
            if (spec.output != null && isEnigmaticItemId(spec.output.itemID)) {
                long k = outputKey(spec.output);
                Integer prev = expectedCounts.get(k);
                expectedCounts.put(k, prev == null ? 1 : prev + 1);
            }
        }

        java.util.Map<Long, Integer> survivingCounts = new java.util.HashMap<Long, Integer>();
        for (Object obj : recipeList) {
            if (!(obj instanceof IRecipe)) continue;
            ItemStack out = ((IRecipe) obj).getRecipeOutput();
            if (out != null && isEnigmaticItemId(out.itemID)) {
                long k = outputKey(out);
                Integer prev = survivingCounts.get(k);
                survivingCounts.put(k, prev == null ? 1 : prev + 1);
            }
        }

        java.util.Set<Long> wipedKeys = new java.util.HashSet<Long>();
        for (java.util.Map.Entry<Long, Integer> e : expectedCounts.entrySet()) {
            Integer surv = survivingCounts.get(e.getKey());
            int sCnt = surv == null ? 0 : surv.intValue();
            if (sCnt < e.getValue().intValue()) {
                wipedKeys.add(e.getKey());
            }
        }

        // 2. Clean partial survivors for wipedKeys and re-register all wiped RecipeSpecs
        int reregistered = 0;
        if (!wipedKeys.isEmpty() && adder != null) {
            java.util.Iterator it = recipeList.iterator();
            while (it.hasNext()) {
                Object obj = it.next();
                if (obj instanceof IRecipe) {
                    ItemStack out = ((IRecipe) obj).getRecipeOutput();
                    if (out != null && wipedKeys.contains(outputKey(out))) {
                        it.remove();
                        Item outItem = out.getItem();
                        if (outItem != null && isEnigmaticItemId(outItem.itemID)) {
                            outItem.num_recipes = 0;
                        }
                    }
                }
            }

            for (RecipeSpec spec : ALL_SPECS) {
                if (spec.output == null || !wipedKeys.contains(outputKey(spec.output))) continue;
                try {
                    ItemStack cleanOut = cleanStack(spec.output);
                    IRecipe created = spec.shapeless
                            ? adder.addShapeless(cleanOut, true, spec.args)
                            : adder.addShaped(cleanOut, true, spec.args);
                    if (created != null) {
                        created.setDifficulty(spec.difficulty);
                        created.setMaterialToCheckToolBenchHardnessAgainst(null);
                        created.setSkillsets(null);
                        Item outItem = cleanOut.getItem();
                        if (outItem != null) {
                            outItem.setAsCraftingProduct();
                            if (outItem.getLowestCraftingDifficultyToProduce() >= 3.4028235E38F) {
                                outItem.setLowestCraftingDifficultyToProduce(spec.difficulty);
                            }
                        }
                        reregistered++;
                    }
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            }
        }

        // 3. Normalize all Enigmatic & Elytra recipes (unlock on all workbenches, clear skillsets)
        for (Object obj : recipeList) {
            if (!(obj instanceof IRecipe)) continue;
            IRecipe r = (IRecipe) obj;
            ItemStack out = r.getRecipeOutput();
            if (out != null && out.getItem() != null) {
                boolean ours = isProtectedModItem(out.getItem());
                if (!ours && itfRodId > 0 && out.itemID == itfRodId && obj instanceof net.minecraft.ShapelessRecipes) {
                    ours = true;
                }
                if (ours) {
                    r.setMaterialToCheckToolBenchHardnessAgainst(null);
                    r.setSkillsets(null);
                    Item outItem = out.getItem();
                    outItem.setAsCraftingProduct();
                    if (outItem.getLowestCraftingDifficultyToProduce() >= 3.4028235E38F) {
                        outItem.setLowestCraftingDifficultyToProduce(Math.max(20.0F, r.getUnmodifiedDifficulty()));
                    }
                    if (isEnigmaticItemId(out.itemID) || (itfRodId > 0 && out.itemID == itfRodId)) {
                        SNAPSHOT_RECIPES.add(r);
                    }
                    ENIGMATIC_RECIPE_SET.add(r);
                }
            }
        }

        DynamicEnigmaticRecipe d1 = new DynamicEnigmaticRecipe(1);
        DynamicEnigmaticRecipe d2 = new DynamicEnigmaticRecipe(2);
        DynamicEnigmaticRecipe d3 = new DynamicEnigmaticRecipe(3);
        recipeList.add(d1);
        recipeList.add(d2);
        recipeList.add(d3);
        SNAPSHOT_RECIPES.add(d1);
        SNAPSHOT_RECIPES.add(d2);
        SNAPSHOT_RECIPES.add(d3);
        ENIGMATIC_RECIPE_SET.add(d1);
        ENIGMATIC_RECIPE_SET.add(d2);
        ENIGMATIC_RECIPE_SET.add(d3);
        lastVerifiedRecipeCount = recipeList.size();
        System.out.println("[EnigmaticLegacy] Re-registered " + reregistered
                + " equipment/weapon recipes wiped during bootstrap; total active Enigmatic recipes: "
                + SNAPSHOT_RECIPES.size() + " (tconstructCompat=" + isTConstructLoaded() + ").");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void ensureRecipesRestored(java.util.List recipeList) {
        if (recipeList == null || SNAPSHOT_RECIPES.isEmpty()) return;
        if (recipeList.size() == lastVerifiedRecipeCount) return;

        java.util.IdentityHashMap<IRecipe, Boolean> present = new java.util.IdentityHashMap<IRecipe, Boolean>(recipeList.size());
        for (Object o : recipeList) {
            if (o instanceof IRecipe) {
                present.put((IRecipe) o, Boolean.TRUE);
            }
        }

        int restored = 0;
        for (IRecipe r : SNAPSHOT_RECIPES) {
            if (r == null) continue;
            r.setMaterialToCheckToolBenchHardnessAgainst(null);
            r.setSkillsets(null);
            ENIGMATIC_RECIPE_SET.add(r);
            if (!present.containsKey(r)) {
                recipeList.add(r);
                present.put(r, Boolean.TRUE);
                restored++;

                if (!(r instanceof DynamicEnigmaticRecipe)) {
                    ItemStack out = r.getRecipeOutput();
                    if (out != null && out.getItem() != null) {
                        Item outItem = out.getItem();
                        outItem.setAsCraftingProduct();
                        if (outItem.recipes != null) {
                            boolean linked = false;
                            for (int k = 0; k < outItem.num_recipes && k < outItem.recipes.length; k++) {
                                if (outItem.recipes[k] == r) {
                                    linked = true;
                                    break;
                                }
                            }
                            if (!linked && outItem.num_recipes < outItem.recipes.length) {
                                outItem.recipes[outItem.num_recipes++] = r;
                            }
                        }
                    }
                }
            }
        }

        lastVerifiedRecipeCount = recipeList.size();
        if (restored > 0) {
            System.out.println("[EnigmaticLegacy] Restored " + restored + " Enigmatic recipes removed post-init.");
        }
    }

    private static void setCompDiff(Item item, float diff) {
        if (item != null) {
            item.setCraftingDifficultyAsComponent(diff);
        }
    }

    private static void ensureVanillaCompDiff(Item item, float fallback) {
        if (item != null && item.getCraftingDifficultyAsComponent(null) < 0.0F) {
            item.setCraftingDifficultyAsComponent(fallback);
        }
    }

    private static void initComponentDifficulties() {
        ensureVanillaCompDiff(Item.ghastTear, 100.0F);
        ensureVanillaCompDiff(Item.book, 30.0F);
        ensureVanillaCompDiff(Item.glassBottle, 20.0F);
        ensureVanillaCompDiff(Item.compass, 80.0F);
        ensureVanillaCompDiff(Item.bootsCopper, 100.0F);
        ensureVanillaCompDiff(Item.axeCopper, 80.0F);
        ensureVanillaCompDiff(Item.swordCopper, 60.0F);
        ensureVanillaCompDiff(Item.pickaxeCopper, 80.0F);
        setCompDiff(EnigmaticItems.ironRing, 25.0F);
        setCompDiff(EnigmaticItems.goldenRing, 40.0F);
        setCompDiff(EnigmaticItems.thiccScroll, 20.0F);
        setCompDiff(EnigmaticItems.darkestScroll, 45.0F);
        setCompDiff(EnigmaticItems.enderRod, 50.0F);
        setCompDiff(EnigmaticItems.astralDust, 40.0F);
        setCompDiff(EnigmaticItems.soulDust, 35.0F);
        setCompDiff(EnigmaticItems.etheriumScraps, 60.0F);
        setCompDiff(EnigmaticItems.etheriumIngot, 100.0F);
        setCompDiff(EnigmaticItems.etheriumNugget, 12.0F);
        setCompDiff(EnigmaticItems.earthHeartFragment, 30.0F);
        setCompDiff(EnigmaticItems.earthHeart, 100.0F);
        setCompDiff(EnigmaticItems.twistedHeart, 120.0F);
        setCompDiff(EnigmaticItems.pureHeart, 140.0F);
        setCompDiff(EnigmaticItems.evilEssence, 70.0F);
        setCompDiff(EnigmaticItems.evilIngot, 120.0F);
        setCompDiff(EnigmaticItems.cosmicHeart, 180.0F);
        setCompDiff(EnigmaticItems.abyssalHeart, 200.0F);
        setCompDiff(EnigmaticItems.ichorDroplet, 60.0F);
        setCompDiff(EnigmaticItems.sacredCrystal, 100.0F);

        setCompDiff(EnigmaticItems.magnetRing, 60.0F);
        setCompDiff(EnigmaticItems.unwitnessedAmulet, 70.0F);
        setCompDiff(EnigmaticItems.enigmaticAmulet, 70.0F);
        setCompDiff(EnigmaticItems.ascensionAmulet, 160.0F);
        setCompDiff(EnigmaticItems.insignia, 100.0F);
        setCompDiff(EnigmaticItems.enigmaticElytra, 180.0F);
        setCompDiff(EnigmaticItems.golemHeart, 100.0F);
        setCompDiff(EnigmaticItems.blazingCore, 100.0F);
        setCompDiff(EnigmaticItems.oceanStone, 100.0F);
        setCompDiff(EnigmaticItems.angelBlessing, 100.0F);
        setCompDiff(EnigmaticItems.eyeOfNebula, 120.0F);
        setCompDiff(EnigmaticItems.voidPearl, 140.0F);
        setCompDiff(EnigmaticItems.theCube, 220.0F);
        setCompDiff(EnigmaticItems.lostEngine, 100.0F);
        setCompDiff(EnigmaticItems.forgottenIce, 100.0F);
        setCompDiff(EnigmaticItems.revivalLeaf, 100.0F);
        setCompDiff(EnigmaticItems.etheriumCore, 160.0F);
        setCompDiff(EnigmaticItems.primevalCube, 240.0F);
        setCompDiff(EnigmaticItems.xpScroll, 60.0F);
        setCompDiff(EnigmaticItems.heavenScroll, 90.0F);
        setCompDiff(EnigmaticItems.explorerScroll, 60.0F);
        setCompDiff(EnigmaticItems.monsterCharm, 80.0F);
        setCompDiff(EnigmaticItems.forgerGem, 90.0F);
        setCompDiff(EnigmaticItems.mendingMixture, 60.0F);
        setCompDiff(EnigmaticItems.recallPotion, 40.0F);
        setCompDiff(EnigmaticItems.ichorBottle, 80.0F);
        setCompDiff(EnigmaticItems.extradimensionalEye, 80.0F);
        setCompDiff(EnigmaticItems.animalGuidebook, 30.0F);
        setCompDiff(EnigmaticItems.hunterGuidebook, 35.0F);

        setCompDiff(EnigmaticItems.etheriumPickaxe, 260.0F);
        setCompDiff(EnigmaticItems.etheriumAxe, 260.0F);
        setCompDiff(EnigmaticItems.etheriumShovel, 220.0F);
        setCompDiff(EnigmaticItems.theAcknowledgment, 20.0F);
        setCompDiff(EnigmaticItems.theTwist, 240.0F);

        if (EnigmaticItems.etheriumBlock != null && Item.itemsList[EnigmaticItems.etheriumBlock.blockID] != null) {
            Item.itemsList[EnigmaticItems.etheriumBlock.blockID].setCraftingDifficultyAsComponent(900.0F);
        }
        if (EnigmaticItems.astralBlock != null && Item.itemsList[EnigmaticItems.astralBlock.blockID] != null) {
            Item.itemsList[EnigmaticItems.astralBlock.blockID].setCraftingDifficultyAsComponent(160.0F);
        }
    }

    private static void shaped(RecipeRegistryEvent ev, ItemStack out, float diff, Object... args) {
        ItemStack clean = cleanStack(out);
        ALL_SPECS.add(new RecipeSpec(false, clean, diff, args));
        ev.registerShapedRecipe(cleanStack(out), true, args).difficulty(diff);
    }

    private static void shapeless(RecipeRegistryEvent ev, ItemStack out, float diff, Object... args) {
        ItemStack clean = cleanStack(out);
        ALL_SPECS.add(new RecipeSpec(true, clean, diff, args));
        ev.registerShapelessRecipe(cleanStack(out), true, args).difficulty(diff);
    }

    public static class DynamicEnigmaticRecipe implements IRecipe {
        public final int mode; // 1 = Mending Mixture, 2 = Enchantment Transposer, 3 = Bless Amplifier
        private float difficulty = 25.0F;
        private int[] skillsets = null;
        private Material benchMat = null;

        public DynamicEnigmaticRecipe(int mode) {
            this.mode = mode;
        }

        private ItemStack[] extractPair(InventoryCrafting inv) {
            ItemStack catalyst = null;
            ItemStack target = null;
            for (int i = 0; i < inv.getSizeInventory(); i++) {
                ItemStack s = inv.getStackInSlot(i);
                if (s == null) continue;
                boolean isCat = (mode == 1 && s.itemID == EnigmaticItems.mendingMixture.itemID)
                        || (mode == 2 && s.itemID == EnigmaticItems.enchantmentTransposer.itemID)
                        || (mode == 3 && s.itemID == EnigmaticItems.blessAmplifier.itemID);
                if (isCat && catalyst == null) {
                    catalyst = s;
                } else if (target == null) {
                    target = s;
                } else {
                    return null;
                }
            }
            if (catalyst == null || target == null) return null;
            return new ItemStack[]{catalyst, target};
        }

        @Override
        public boolean matches(InventoryCrafting inv, World world) {
            ItemStack[] pair = extractPair(inv);
            if (pair == null) return false;
            ItemStack target = pair[1];
            if (mode == 1) return target.isItemDamaged();
            if (mode == 2) {
                return target.itemID != Item.enchantedBook.itemID
                        && !EnchantmentHelper.getEnchantmentsMap(target).isEmpty();
            }
            if (mode == 3) {
                Map<?, ?> m = target.itemID == Item.enchantedBook.itemID
                        ? EnchantmentHelper.getStoredEnchantmentsMap(target)
                        : EnchantmentHelper.getEnchantmentsMap(target);
                return m != null && !m.isEmpty();
            }
            return false;
        }

        @Override
        public CraftingResult getCraftingResult(InventoryCrafting inv) {
            ItemStack[] pair = extractPair(inv);
            if (pair == null) return null;
            ItemStack targetCopy = pair[1].copy();
            targetCopy.stackSize = 1;
            ItemStack resultStack = null;
            if (mode == 1) {
                targetCopy.setItemDamage(0);
                resultStack = targetCopy;
            } else if (mode == 2) {
                resultStack = EnigmaticCore.extractOneEnchantmentInPlace(targetCopy);
            } else if (mode == 3) {
                if (EnigmaticCore.amplifyHighestEnchantmentInPlace(targetCopy)) {
                    resultStack = targetCopy;
                }
            }
            if (resultStack == null) return null;
            CraftingResult cr = new CraftingResult(resultStack, this.difficulty, this.skillsets, this).setExperienceCostExempt();
            if (mode == 1) {
                cr.setRepair();
            }
            return cr;
        }

        @Override public int getRecipeSize() { return 2; }
        @Override public ItemStack getRecipeOutput() {
            return mode == 2 ? new ItemStack(Item.enchantedBook) : new ItemStack(EnigmaticItems.mendingMixture);
        }
        @Override public ItemStack[] getComponents() { return new ItemStack[0]; }
        @Override public IRecipe setDifficulty(float d) { this.difficulty = d; return this; }
        @Override public IRecipe scaleDifficulty(float s) { this.difficulty *= s; return this; }
        @Override public float getUnmodifiedDifficulty() { return this.difficulty; }
        @Override public void setIncludeInLowestCraftingDifficultyDetermination() {}
        @Override public boolean getIncludeInLowestCraftingDifficultyDetermination() { return false; }
        @Override public void setSkillsets(int[] s) { this.skillsets = s; }
        @Override public void setSkillset(int s) { this.skillsets = new int[]{s}; }
        @Override public int[] getSkillsets() { return this.skillsets; }
        @Override public void setMaterialToCheckToolBenchHardnessAgainst(Material m) { this.benchMat = m; }
        @Override public Material getMaterialToCheckToolBenchHardnessAgainst() { return this.benchMat; }
    }
}
