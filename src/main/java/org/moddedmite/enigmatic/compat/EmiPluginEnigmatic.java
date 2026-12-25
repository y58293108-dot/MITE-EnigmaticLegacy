package org.moddedmite.enigmatic.compat;

import dev.emi.emi.EmiPort;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.emi.emi.recipe.EmiCookingRecipe;
import net.minecraft.Block;
import net.minecraft.CraftingManager;
import net.minecraft.IRecipe;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.ResourceLocation;
import net.minecraft.ShapedRecipes;
import net.minecraft.ShapelessRecipes;
import org.moddedmite.enigmatic.EnigmaticItems;
import shims.java.net.minecraft.text.Text;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Native EMI plugin for MITE-EnigmaticLegacy ("emi" entrypoint in fml.mod.json).
 * 1) Ensures all 141 Enigmatic items/blocks (+ 7 Enigmatic Amulet color variants) are present in EMI's item index.
 * 2) Self-heals crafting & smelting recipes into VanillaEmiRecipeCategories if MITE's VanillaPlugin skipped any.
 * 3) Registers the "神秘嬗变" (Enigmatic Transmutation) EMI category showing the 3 dynamic 2-item combinations.
 * 4) Registers EmiInfoRecipe survival acquisition guides for all non-crafted relics, spellstones, boss drops & tomes.
 */
public class EmiPluginEnigmatic implements EmiPlugin {
    public static EmiRecipeCategory TRANSMUTE_CATEGORY;

    @Override
    public void register(EmiRegistry registry) {
        if (registry == null || EnigmaticItems.etheriumIngot == null) return;

        // 1. Ensure every Enigmatic block & item stack is visible in EMI's sidebar index (with deduplication check)
        ensureAllStacksInIndex(registry);

        // 2. Self-heal crafting & smelting recipes if MITE's built-in VanillaPlugin missed any Enigmatic recipe
        ensureCraftingAndSmeltingRecipes(registry);

        // 3. Register Enigmatic Dynamic Transmutation Category (Mending Mixture, Enchantment Transposer, Bless Amplifier)
        try {
            TRANSMUTE_CATEGORY = new EmiRecipeCategory(
                    new ResourceLocation("enigmaticlegacy:transmute"),
                    EmiStack.of(EnigmaticItems.mendingMixture)
            );
            registry.addCategory(TRANSMUTE_CATEGORY);
            registry.addWorkstation(TRANSMUTE_CATEGORY, EmiStack.of(new ItemStack(Block.workbench, 1, 4)));

            registry.addRecipe(new TransmuteRecipe(
                    new ResourceLocation("enigmaticlegacy", "transmute_mending"),
                    EmiStack.of(EnigmaticItems.mendingMixture),
                    EmiStack.of(new ItemStack(Item.swordMithril, 1, 40)),
                    EmiStack.of(new ItemStack(Item.swordMithril, 1, 0)),
                    "emi.enigmatic.transmute.mending"
            ));
            registry.addRecipe(new TransmuteRecipe(
                    new ResourceLocation("enigmaticlegacy", "transmute_transposer"),
                    EmiStack.of(EnigmaticItems.enchantmentTransposer),
                    EmiStack.of(new ItemStack(Item.swordMithril, 1, 0)),
                    EmiStack.of(Item.enchantedBook),
                    "emi.enigmatic.transmute.transposer"
            ));
            registry.addRecipe(new TransmuteRecipe(
                    new ResourceLocation("enigmaticlegacy", "transmute_amplifier"),
                    EmiStack.of(EnigmaticItems.blessAmplifier),
                    EmiStack.of(Item.enchantedBook),
                    EmiStack.of(Item.enchantedBook),
                    "emi.enigmatic.transmute.amplifier"
            ));
        } catch (Throwable t) {
            t.printStackTrace();
        }

        // 4. Register Survival Acquisition Info Recipes (pressing R on any dungeon/boss relic shows exact source!)
        registerInfoRecipes(registry);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void ensureAllStacksInIndex(EmiRegistry registry) {
        List<ItemStack> allStacks = new ArrayList<ItemStack>();
        for (Block blk : EnigmaticItems.REGISTERED_BLOCKS) {
            if (blk != null) {
                allStacks.add(new ItemStack(blk, 1, 0));
            }
        }
        for (Item item : EnigmaticItems.REGISTERED_ITEMS) {
            if (item == null) continue;
            List sub = new ArrayList();
            try {
                item.getSubItems(item.itemID, EnigmaticItems.TAB, sub);
            } catch (Throwable ignored) {
                sub.add(new ItemStack(item, 1, 0));
            }
            for (Object o : sub) {
                if (o instanceof ItemStack) {
                    allStacks.add((ItemStack) o);
                }
            }
        }

        // Check existing EMI stack list via reflection so we never create duplicates
        Set<Long> existingKeys = new HashSet<Long>();
        List rawStackList = null;
        try {
            Class<?> stackListCls = Class.forName("dev.emi.emi.registry.EmiStackList");
            Field stacksFld = stackListCls.getDeclaredField("stacks");
            stacksFld.setAccessible(true);
            Object val = stacksFld.get(null);
            if (val instanceof List) {
                rawStackList = (List) val;
                for (Object es : rawStackList) {
                    if (es instanceof EmiStack) {
                        ItemStack is = tryGetItemStack((EmiStack) es);
                        if (is != null) {
                            existingKeys.add(stackKey(is));
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        Method addEmiStackMethod = null;
        try {
            for (Method m : registry.getClass().getMethods()) {
                if ("addEmiStack".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    addEmiStackMethod = m;
                    break;
                }
            }
        } catch (Throwable ignored) {
        }

        for (ItemStack st : allStacks) {
            if (st == null || st.getItem() == null) continue;
            long key = stackKey(st);
            if (existingKeys.contains(key)) continue;
            try {
                EmiStack emiStack = EmiStack.of(st);
                if (emiStack == null) continue;
                if (addEmiStackMethod != null) {
                    addEmiStackMethod.invoke(registry, emiStack);
                    existingKeys.add(key);
                } else if (rawStackList != null) {
                    rawStackList.add(emiStack);
                    existingKeys.add(key);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static long stackKey(ItemStack s) {
        return (((long) s.itemID) << 16) | (s.getItemSubtype() & 0xFFFFL);
    }

    private static ItemStack tryGetItemStack(EmiStack es) {
        try {
            return es.getItemStack();
        } catch (Throwable ignored) {
            try {
                Method m = es.getClass().getMethod("getItemStack");
                Object r = m.invoke(es);
                if (r instanceof ItemStack) return (ItemStack) r;
            } catch (Throwable ignored2) {
            }
        }
        return null;
    }

    @SuppressWarnings("rawtypes")
    private void ensureCraftingAndSmeltingRecipes(EmiRegistry registry) {
        Set<Integer> ourIds = new HashSet<Integer>();
        for (Block b : EnigmaticItems.REGISTERED_BLOCKS) {
            if (b != null) ourIds.add(b.blockID);
        }
        for (Item i : EnigmaticItems.REGISTERED_ITEMS) {
            if (i != null) ourIds.add(i.itemID);
        }

        // Check if VanillaPlugin already registered crafting recipes for etheriumChestplate
        boolean alreadyHasEtheriumCrafting = false;
        boolean alreadyHasEtheriumSmelting = false;
        try {
            for (Field f : registry.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                Object v = f.get(registry);
                if (v instanceof Iterable) {
                    for (Object elem : (Iterable) v) {
                        if (elem instanceof EmiRecipe) {
                            EmiRecipe er = (EmiRecipe) elem;
                            List<EmiStack> outs = er.getOutputs();
                            if (outs != null) {
                                for (EmiStack es : outs) {
                                    ItemStack is = tryGetItemStack(es);
                                    if (is != null) {
                                        if (is.itemID == EnigmaticItems.etheriumChestplate.itemID
                                                && er.getCategory() == VanillaEmiRecipeCategories.CRAFTING) {
                                            alreadyHasEtheriumCrafting = true;
                                        }
                                        if (is.itemID == EnigmaticItems.etheriumScraps.itemID
                                                && er.getCategory() == VanillaEmiRecipeCategories.SMELTING) {
                                            alreadyHasEtheriumSmelting = true;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (!alreadyHasEtheriumCrafting) {
                Class<?> emiRecipesCls = Class.forName("dev.emi.emi.registry.EmiRecipes");
                for (Field f : emiRecipesCls.getDeclaredFields()) {
                    f.setAccessible(true);
                    Object v = java.lang.reflect.Modifier.isStatic(f.getModifiers()) ? f.get(null) : null;
                    if (v instanceof Iterable) {
                        for (Object elem : (Iterable) v) {
                            if (elem instanceof EmiRecipe) {
                                EmiRecipe er = (EmiRecipe) elem;
                                List<EmiStack> outs = er.getOutputs();
                                if (outs != null) {
                                    for (EmiStack es : outs) {
                                        ItemStack is = tryGetItemStack(es);
                                        if (is != null) {
                                            if (is.itemID == EnigmaticItems.etheriumChestplate.itemID
                                                    && er.getCategory() == VanillaEmiRecipeCategories.CRAFTING) {
                                                alreadyHasEtheriumCrafting = true;
                                            }
                                            if (is.itemID == EnigmaticItems.etheriumScraps.itemID
                                                    && er.getCategory() == VanillaEmiRecipeCategories.SMELTING) {
                                                alreadyHasEtheriumSmelting = true;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        if (!alreadyHasEtheriumSmelting && VanillaEmiRecipeCategories.SMELTING != null) {
            try {
                registry.addRecipe(new EmiCookingRecipe(
                        new ResourceLocation("enigmaticlegacy", "smelt_etherium_ore"),
                        new ItemStack(EnigmaticItems.etheriumOre, 1),
                        new ItemStack(EnigmaticItems.etheriumScraps, 1),
                        VanillaEmiRecipeCategories.SMELTING, 1, 20
                ));
                registry.addRecipe(new EmiCookingRecipe(
                        new ResourceLocation("enigmaticlegacy", "smelt_etherium_scraps"),
                        new ItemStack(EnigmaticItems.etheriumScraps, 1),
                        new ItemStack(EnigmaticItems.etheriumIngot, 1),
                        VanillaEmiRecipeCategories.SMELTING, 1, 25
                ));
            } catch (Throwable ignored) {
            }
        }

        if (!alreadyHasEtheriumCrafting && VanillaEmiRecipeCategories.CRAFTING != null) {
            try {
                Field fW = ShapedRecipes.class.getDeclaredField("recipeWidth");
                Field fH = ShapedRecipes.class.getDeclaredField("recipeHeight");
                Field fItems = ShapedRecipes.class.getDeclaredField("recipeItems");
                fW.setAccessible(true);
                fH.setAccessible(true);
                fItems.setAccessible(true);

                Field fShapeless = ShapelessRecipes.class.getDeclaredField("recipeItems");
                fShapeless.setAccessible(true);

                List list = CraftingManager.getInstance().getRecipeList();
                int idx = 0;
                for (Object o : list) {
                    if (!(o instanceof IRecipe)) continue;
                    IRecipe r = (IRecipe) o;
                    ItemStack out = r.getRecipeOutput();
                    if (out == null || !ourIds.contains(out.itemID)) continue;
                    if (o instanceof ShapedRecipes) {
                        int w = fW.getInt(o);
                        int h = fH.getInt(o);
                        ItemStack[] grid = (ItemStack[]) fItems.get(o);
                        registry.addRecipe(new FallbackCraftingRecipe(
                                new ResourceLocation("enigmaticlegacy", "shaped_" + (idx++)),
                                w, h, grid, out, false
                        ));
                    } else if (o instanceof ShapelessRecipes) {
                        List ing = (List) fShapeless.get(o);
                        ItemStack[] grid = new ItemStack[ing.size()];
                        for (int k = 0; k < ing.size(); k++) {
                            grid[k] = (ItemStack) ing.get(k);
                        }
                        registry.addRecipe(new FallbackCraftingRecipe(
                                new ResourceLocation("enigmaticlegacy", "shapeless_" + (idx++)),
                                Math.min(3, Math.max(1, grid.length)),
                                (grid.length + 2) / 3,
                                grid, out, true
                        ));
                    }
                }
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }
    }

    private void registerInfoRecipes(EmiRegistry reg) {
        addInfo(reg, EnigmaticItems.etheriumOre, "emi.enigmatic.info.etherium_ore");
        addInfo(reg, EnigmaticItems.cursedRing, "emi.enigmatic.info.cursed_ring");
        addInfo(reg, EnigmaticItems.enigmaticEyeDormant, "emi.enigmatic.info.enigmatic_eye");
        addInfo(reg, EnigmaticItems.earthHeartFragment, "emi.enigmatic.info.earth_heart_fragment");
        addInfo(reg, EnigmaticItems.evilEssence, "emi.enigmatic.info.evil_essence");
        addInfo(reg, EnigmaticItems.abyssalHeart, "emi.enigmatic.info.abyssal_heart");
        addInfo(reg, EnigmaticItems.golemHeart, "emi.enigmatic.info.golem_heart");
        addInfo(reg, EnigmaticItems.blazingCore, "emi.enigmatic.info.blazing_core");
        addInfo(reg, EnigmaticItems.oceanStone, "emi.enigmatic.info.ocean_stone");
        addInfo(reg, EnigmaticItems.lostEngine, "emi.enigmatic.info.lost_engine");
        addInfo(reg, EnigmaticItems.forgottenIce, "emi.enigmatic.info.forgotten_ice");
        addInfo(reg, EnigmaticItems.revivalLeaf, "emi.enigmatic.info.revival_leaf");
        addInfo(reg, EnigmaticItems.enigmaticItem, "emi.enigmatic.info.enigmatic_item");
        addInfo(reg, EnigmaticItems.tatteredTome, "emi.enigmatic.info.tattered_tome");
        addInfo(reg, EnigmaticItems.witheredTome, "emi.enigmatic.info.withered_tome");
        addInfo(reg, EnigmaticItems.corruptedTome, "emi.enigmatic.info.corrupted_tome");
        addInfo(reg, EnigmaticItems.soulCrystal, "emi.enigmatic.info.soul_crystal");
    }

    private void addInfo(EmiRegistry reg, Block block, String key) {
        if (block == null) return;
        try {
            reg.addRecipe(new EmiInfoRecipe(
                    List.of(EmiStack.of(block)),
                    List.of(Text.translatable(key)),
                    null
            ));
        } catch (Throwable ignored) {
        }
    }

    private void addInfo(EmiRegistry reg, Item item, String key) {
        if (item == null) return;
        try {
            reg.addRecipe(new EmiInfoRecipe(
                    List.of(EmiStack.of(item)),
                    List.of(Text.translatable(key)),
                    null
            ));
        } catch (Throwable ignored) {
        }
    }

    /** Custom EMI recipe displaying 2-item Enigmatic Transmutation combinations. */
    public static final class TransmuteRecipe implements EmiRecipe {
        private final ResourceLocation id;
        private final EmiIngredient catalyst;
        private final EmiIngredient target;
        private final EmiStack output;
        private final String descKey;

        public TransmuteRecipe(ResourceLocation id, EmiIngredient catalyst, EmiIngredient target, EmiStack output, String descKey) {
            this.id = id;
            this.catalyst = catalyst;
            this.target = target;
            this.output = output;
            this.descKey = descKey;
        }

        @Override public EmiRecipeCategory getCategory() { return TRANSMUTE_CATEGORY; }
        @Override public ResourceLocation getId() { return this.id; }
        @Override public List<EmiIngredient> getInputs() { return List.of(this.catalyst, this.target); }
        @Override public List<EmiStack> getOutputs() { return List.of(this.output); }
        @Override public int getDisplayWidth() { return 144; }
        @Override public int getDisplayHeight() { return 32; }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(this.catalyst, 6, 2).recipeContext(this);
            widgets.addText(EmiPort.translatable("emi.enigmatic.plus"), 28, 7, -1, true);
            widgets.addSlot(this.target, 38, 2).recipeContext(this);
            widgets.addTexture(EmiTexture.EMPTY_ARROW, 62, 2);
            widgets.addSlot(this.output, 92, 2).recipeContext(this);
            widgets.addText(EmiPort.translatable(this.descKey), 4, 22, 0xFFD0A0FF, true);
        }
    }

    /** Self-healing 3x3 Crafting grid EMI recipe used only if MITE's VanillaPlugin skipped custom-material recipes. */
    public static final class FallbackCraftingRecipe implements EmiRecipe {
        private final ResourceLocation id;
        private final int width;
        private final int height;
        private final EmiIngredient[] grid;
        private final List<EmiIngredient> nonNullInputs;
        private final EmiStack output;
        private final boolean shapeless;

        public FallbackCraftingRecipe(ResourceLocation id, int width, int height, ItemStack[] rawGrid, ItemStack out, boolean shapeless) {
            this.id = id;
            this.width = width;
            this.height = height;
            this.shapeless = shapeless;
            this.grid = new EmiIngredient[9];
            this.nonNullInputs = new ArrayList<EmiIngredient>();
            if (rawGrid != null) {
                for (int i = 0; i < rawGrid.length && i < 9; i++) {
                    ItemStack st = rawGrid[i];
                    if (st != null && st.getItem() != null) {
                        EmiIngredient ing = (st.getItemSubtype() == 32767)
                                ? shims.java.com.unascribed.retroemi.RetroEMI.wildcardIngredient(st)
                                : EmiStack.of(st);
                        int slotIdx = shapeless ? i : ((i / Math.max(1, width)) * 3 + (i % Math.max(1, width)));
                        if (slotIdx >= 0 && slotIdx < 9) {
                            this.grid[slotIdx] = ing;
                        }
                        if (ing != null) {
                            this.nonNullInputs.add(ing);
                        }
                    }
                }
            }
            this.output = EmiStack.of(out);
        }

        @Override public EmiRecipeCategory getCategory() { return VanillaEmiRecipeCategories.CRAFTING; }
        @Override public ResourceLocation getId() { return this.id; }
        @Override public List<EmiIngredient> getInputs() { return this.nonNullInputs; }
        @Override public List<EmiStack> getOutputs() { return this.output != null ? List.of(this.output) : Collections.<EmiStack>emptyList(); }
        @Override public int getDisplayWidth() { return 118; }
        @Override public int getDisplayHeight() { return 54; }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            EmiIngredient empty = getEmptyStack();
            for (int y = 0; y < 3; y++) {
                for (int x = 0; x < 3; x++) {
                    EmiIngredient ing = this.grid[y * 3 + x];
                    if (ing != null) {
                        widgets.addSlot(ing, x * 18, y * 18);
                    } else if (empty != null) {
                        widgets.addSlot(empty, x * 18, y * 18);
                    }
                }
            }
            widgets.addTexture(EmiTexture.EMPTY_ARROW, 60, 18);
            if (this.output != null) {
                widgets.addSlot(this.output, 92, 18).recipeContext(this);
            }
        }

        private static EmiIngredient getEmptyStack() {
            try {
                Field f = EmiStack.class.getField("EMPTY");
                Object v = f.get(null);
                if (v instanceof EmiIngredient) return (EmiIngredient) v;
            } catch (Throwable ignored) {
            }
            return null;
        }
    }
}
