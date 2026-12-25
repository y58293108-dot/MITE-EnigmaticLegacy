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
import org.moddedmite.enigmatic.EnigmaticRecipes;
import shims.java.net.minecraft.text.Text;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Native EMI plugin for MITE-EnigmaticLegacy ("emi" entrypoint in fml.mod.json).
 * Resilient against:
 *  - VanillaPlugin crashing mid-registration (e.g. TConstruct-MITE + MITE-ITE ExceptionInInitializerError at VanillaPlugin:278)
 *  - Java 17 package-private EmiRegistryImpl access restrictions (invokes public EmiRegistry.addEmiStack directly)
 *  - External recipe deletion during bootstrap (restores & registers directly from EnigmaticRecipes.SNAPSHOT_RECIPES)
 */
public class EmiPluginEnigmatic implements EmiPlugin {
    public static EmiRecipeCategory TRANSMUTE_CATEGORY;

    @Override
    public void register(EmiRegistry registry) {
        if (registry == null || EnigmaticItems.etheriumIngot == null) return;

        // 0. Restore any Enigmatic recipes if an external mod modified CraftingManager after <init>()
        try {
            EnigmaticRecipes.ensureRecipesRestored(CraftingManager.getInstance().getRecipeList());
        } catch (Throwable t) {
            t.printStackTrace();
        }

        // 1. Ensure all 141 Enigmatic items/blocks (+ 7 Enigmatic Amulet color variants) are in EMI's sidebar index
        int addedStacks = ensureAllStacksInIndex(registry);

        // 2. Per-recipe self-healing registration for all Enigmatic crafting & smelting recipes
        int[] addedRecipes = ensureCraftingAndSmeltingRecipes(registry);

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

        // 4. Register Survival Acquisition Info Recipes for all dungeon/boss/worldgen items
        int infoCount = registerInfoRecipes(registry);

        System.out.println("[EnigmaticLegacy-EMI] Synced EMI index: +" + addedStacks + " stacks, +"
                + addedRecipes[0] + " crafting recipes, +" + addedRecipes[1]
                + " smelting recipes, +" + infoCount + " survival info guides.");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private int ensureAllStacksInIndex(EmiRegistry registry) {
        List<ItemStack> allStacks = new ArrayList<ItemStack>();
        Set<Integer> ourIds = new HashSet<Integer>();
        for (Block blk : EnigmaticItems.REGISTERED_BLOCKS) {
            if (blk != null) {
                ourIds.add(blk.blockID);
                allStacks.add(new ItemStack(blk, 1, 0));
            }
        }
        for (Item item : EnigmaticItems.REGISTERED_ITEMS) {
            if (item == null) continue;
            ourIds.add(item.itemID);
            List sub = new ArrayList();
            try {
                item.getSubItems(item.itemID, EnigmaticItems.TAB, sub);
            } catch (Throwable ignored) {
                sub.add(new ItemStack(item, 1, 0));
            }
            if (sub.isEmpty()) {
                sub.add(new ItemStack(item, 1, 0));
            }
            for (Object o : sub) {
                if (o instanceof ItemStack) {
                    allStacks.add((ItemStack) o);
                }
            }
        }

        // Scrub any accidental entry in EmiRemoveFromIndex.removed
        try {
            Class<?> remCls = Class.forName("dev.emi.emi.data.EmiRemoveFromIndex");
            for (Field f : remCls.getDeclaredFields()) {
                f.setAccessible(true);
                Object v = Modifier.isStatic(f.getModifiers()) ? f.get(null) : null;
                if (v instanceof Collection) {
                    Iterator it = ((Collection) v).iterator();
                    while (it.hasNext()) {
                        Object elem = it.next();
                        if (elem instanceof EmiStack) {
                            ItemStack is = tryGetItemStack((EmiStack) elem);
                            if (is != null && ourIds.contains(is.itemID)) {
                                it.remove();
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        // Inspect existing EMI stack lists (both EmiStackList.stacks and any List<EmiStack> field on EmiRegistryImpl)
        Set<Long> existingKeys = new HashSet<Long>();
        List rawStackList = null;
        try {
            Class<?> stackListCls = Class.forName("dev.emi.emi.registry.EmiStackList");
            Field stacksFld = stackListCls.getDeclaredField("stacks");
            stacksFld.setAccessible(true);
            Object val = stacksFld.get(null);
            if (val instanceof List) {
                rawStackList = (List) val;
                collectExistingKeys(rawStackList, existingKeys);
            }
        } catch (Throwable ignored) {
        }

        try {
            for (Field f : registry.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                String fn = f.getName().toLowerCase();
                if (fn.contains("stack") && !fn.contains("remove")) {
                    Object val = f.get(registry);
                    if (val instanceof Collection) {
                        collectExistingKeys((Collection) val, existingKeys);
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        Method fallbackAddMethod = null;
        try {
            for (Method m : EmiRegistry.class.getMethods()) {
                if ("addEmiStack".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    m.setAccessible(true);
                    fallbackAddMethod = m;
                    break;
                }
            }
        } catch (Throwable ignored) {
        }

        int added = 0;
        for (ItemStack st : allStacks) {
            if (st == null || st.getItem() == null) continue;
            long key = stackKey(st);
            if (existingKeys.contains(key)) continue;
            try {
                EmiStack emiStack = EmiStack.of(st);
                if (emiStack == null) continue;
                boolean ok = false;
                try {
                    registry.addEmiStack(emiStack);
                    ok = true;
                } catch (Throwable directErr) {
                    if (fallbackAddMethod != null) {
                        fallbackAddMethod.invoke(registry, emiStack);
                        ok = true;
                    } else if (rawStackList != null) {
                        rawStackList.add(emiStack);
                        ok = true;
                    }
                }
                if (ok) {
                    existingKeys.add(key);
                    added++;
                }
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }
        return added;
    }

    @SuppressWarnings("rawtypes")
    private static void collectExistingKeys(Collection col, Set<Long> outKeys) {
        for (Object es : col) {
            if (es instanceof EmiStack) {
                ItemStack is = tryGetItemStack((EmiStack) es);
                if (is != null) {
                    outKeys.add(stackKey(is));
                }
            }
        }
    }

    private static long stackKey(ItemStack s) {
        return (((long) s.itemID) << 16) | (s.getItemSubtype() & 0xFFFFL);
    }

    private static ItemStack tryGetItemStack(EmiStack es) {
        if (es == null) return null;
        try {
            return es.getItemStack();
        } catch (Throwable ignored) {
            try {
                Method m = es.getClass().getMethod("getItemStack");
                m.setAccessible(true);
                Object r = m.invoke(es);
                if (r instanceof ItemStack) return (ItemStack) r;
            } catch (Throwable ignored2) {
            }
        }
        return null;
    }

    @SuppressWarnings("rawtypes")
    private int[] ensureCraftingAndSmeltingRecipes(EmiRegistry registry) {
        Set<Long> existingCraftOutputs = new HashSet<Long>();
        Set<Integer> existingSmeltOutputs = new HashSet<Integer>();

        try {
            scanRegisteredRecipes(registry.getClass().getDeclaredFields(), registry, existingCraftOutputs, existingSmeltOutputs);
        } catch (Throwable ignored) {
        }
        try {
            Class<?> emiRecipesCls = Class.forName("dev.emi.emi.registry.EmiRecipes");
            scanRegisteredRecipes(emiRecipesCls.getDeclaredFields(), null, existingCraftOutputs, existingSmeltOutputs);
        } catch (Throwable ignored) {
        }

        int smeltAdded = 0;
        if (VanillaEmiRecipeCategories.SMELTING != null) {
            if (!existingSmeltOutputs.contains(EnigmaticItems.etheriumScraps.itemID)) {
                if (registerSmeltingSafe(registry, "smelt_etherium_ore",
                        new ItemStack(EnigmaticItems.etheriumOre, 1),
                        new ItemStack(EnigmaticItems.etheriumScraps, 1), 20)) {
                    smeltAdded++;
                }
            }
            if (!existingSmeltOutputs.contains(EnigmaticItems.etheriumIngot.itemID)) {
                if (registerSmeltingSafe(registry, "smelt_etherium_scraps",
                        new ItemStack(EnigmaticItems.etheriumScraps, 1),
                        new ItemStack(EnigmaticItems.etheriumIngot, 1), 25)) {
                    smeltAdded++;
                }
            }
        }

        int craftAdded = 0;
        if (VanillaEmiRecipeCategories.CRAFTING != null) {
            try {
                Field fW = ShapedRecipes.class.getDeclaredField("recipeWidth");
                Field fH = ShapedRecipes.class.getDeclaredField("recipeHeight");
                Field fItems = ShapedRecipes.class.getDeclaredField("recipeItems");
                fW.setAccessible(true);
                fH.setAccessible(true);
                fItems.setAccessible(true);

                Field fShapeless = ShapelessRecipes.class.getDeclaredField("recipeItems");
                fShapeless.setAccessible(true);

                List sourceList = !EnigmaticRecipes.SNAPSHOT_RECIPES.isEmpty()
                        ? EnigmaticRecipes.SNAPSHOT_RECIPES
                        : CraftingManager.getInstance().getRecipeList();

                int idx = 0;
                for (Object o : sourceList) {
                    if (!(o instanceof IRecipe) || (o instanceof EnigmaticRecipes.DynamicEnigmaticRecipe)) continue;
                    IRecipe r = (IRecipe) o;
                    ItemStack out = r.getRecipeOutput();
                    if (out == null || out.getItem() == null) continue;
                    if (!EnigmaticRecipes.isEnigmaticItemId(out.itemID)) {
                        Item itfRod = EnigmaticITFCompat.getITFEnderRod();
                        if (itfRod == null || out.itemID != itfRod.itemID) continue;
                    }
                    // Skip only if VanillaPlugin already registered this output subtype into CRAFTING
                    if (existingCraftOutputs.contains(stackKey(out))) continue;

                    if (o instanceof ShapedRecipes) {
                        int w = fW.getInt(o);
                        int h = fH.getInt(o);
                        ItemStack[] grid = (ItemStack[]) fItems.get(o);
                        registry.addRecipe(new FallbackCraftingRecipe(
                                new ResourceLocation("enigmaticlegacy", "shaped_" + (idx++)),
                                w, h, grid, out, false
                        ));
                        craftAdded++;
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
                        craftAdded++;
                    }
                }
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }
        return new int[]{craftAdded, smeltAdded};
    }

    @SuppressWarnings("rawtypes")
    private static void scanRegisteredRecipes(Field[] fields, Object instance,
                                              Set<Long> craftOuts, Set<Integer> smeltOuts) {
        for (Field f : fields) {
            try {
                if (instance == null && !Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object v = f.get(instance);
                if (v instanceof Iterable) {
                    for (Object elem : (Iterable) v) {
                        if (elem instanceof EmiRecipe) {
                            EmiRecipe er = (EmiRecipe) elem;
                            List<EmiStack> outs = er.getOutputs();
                            if (outs == null) continue;
                            for (EmiStack es : outs) {
                                ItemStack is = tryGetItemStack(es);
                                if (is == null) continue;
                                if (er.getCategory() == VanillaEmiRecipeCategories.CRAFTING) {
                                    craftOuts.add(stackKey(is));
                                } else if (er.getCategory() == VanillaEmiRecipeCategories.SMELTING) {
                                    smeltOuts.add(is.itemID);
                                }
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean registerSmeltingSafe(EmiRegistry registry, String idPath,
                                                ItemStack in, ItemStack out, int xp) {
        try {
            registry.addRecipe(new EmiCookingRecipe(
                    new ResourceLocation("enigmaticlegacy", idPath),
                    in, out, VanillaEmiRecipeCategories.SMELTING, 1, xp
            ));
            return true;
        } catch (Throwable ignored) {
            try {
                registry.addRecipe(new FallbackSmeltingRecipe(
                        new ResourceLocation("enigmaticlegacy", idPath), in, out
                ));
                return true;
            } catch (Throwable t2) {
                t2.printStackTrace();
            }
        }
        return false;
    }

    private int registerInfoRecipes(EmiRegistry reg) {
        int c = 0;
        c += addInfo(reg, EnigmaticItems.etheriumOre, "emi.enigmatic.info.etherium_ore");
        c += addInfo(reg, EnigmaticItems.cursedRing, "emi.enigmatic.info.cursed_ring");
        c += addInfo(reg, EnigmaticItems.enigmaticEyeDormant, "emi.enigmatic.info.enigmatic_eye");
        c += addInfo(reg, EnigmaticItems.earthHeartFragment, "emi.enigmatic.info.earth_heart_fragment");
        c += addInfo(reg, EnigmaticItems.evilEssence, "emi.enigmatic.info.evil_essence");
        c += addInfo(reg, EnigmaticItems.abyssalHeart, "emi.enigmatic.info.abyssal_heart");
        c += addInfo(reg, EnigmaticItems.golemHeart, "emi.enigmatic.info.golem_heart");
        c += addInfo(reg, EnigmaticItems.blazingCore, "emi.enigmatic.info.blazing_core");
        c += addInfo(reg, EnigmaticItems.oceanStone, "emi.enigmatic.info.ocean_stone");
        c += addInfo(reg, EnigmaticItems.lostEngine, "emi.enigmatic.info.lost_engine");
        c += addInfo(reg, EnigmaticItems.forgottenIce, "emi.enigmatic.info.forgotten_ice");
        c += addInfo(reg, EnigmaticItems.revivalLeaf, "emi.enigmatic.info.revival_leaf");
        c += addInfo(reg, EnigmaticItems.enigmaticItem, "emi.enigmatic.info.enigmatic_item");
        c += addInfo(reg, EnigmaticItems.tatteredTome, "emi.enigmatic.info.tattered_tome");
        c += addInfo(reg, EnigmaticItems.witheredTome, "emi.enigmatic.info.withered_tome");
        c += addInfo(reg, EnigmaticItems.corruptedTome, "emi.enigmatic.info.corrupted_tome");
        c += addInfo(reg, EnigmaticItems.soulCrystal, "emi.enigmatic.info.soul_crystal");
        return c;
    }

    private int addInfo(EmiRegistry reg, Block block, String key) {
        if (block == null) return 0;
        try {
            reg.addRecipe(new EmiInfoRecipe(
                    List.of(EmiStack.of(block)),
                    List.of(Text.translatable(key)),
                    null
            ));
            return 1;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private int addInfo(EmiRegistry reg, Item item, String key) {
        if (item == null) return 0;
        try {
            reg.addRecipe(new EmiInfoRecipe(
                    List.of(EmiStack.of(item)),
                    List.of(Text.translatable(key)),
                    null
            ));
            return 1;
        } catch (Throwable ignored) {
            return 0;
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

    /** Backup furnace smelting EMI recipe if EmiCookingRecipe signature varies. */
    public static final class FallbackSmeltingRecipe implements EmiRecipe {
        private final ResourceLocation id;
        private final EmiStack input;
        private final EmiStack output;

        public FallbackSmeltingRecipe(ResourceLocation id, ItemStack in, ItemStack out) {
            this.id = id;
            this.input = EmiStack.of(in);
            this.output = EmiStack.of(out);
        }

        @Override public EmiRecipeCategory getCategory() { return VanillaEmiRecipeCategories.SMELTING; }
        @Override public ResourceLocation getId() { return this.id; }
        @Override public List<EmiIngredient> getInputs() { return List.<EmiIngredient>of(this.input); }
        @Override public List<EmiStack> getOutputs() { return List.of(this.output); }
        @Override public int getDisplayWidth() { return 82; }
        @Override public int getDisplayHeight() { return 26; }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(this.input, 4, 4);
            widgets.addTexture(EmiTexture.EMPTY_ARROW, 28, 4);
            widgets.addSlot(this.output, 58, 4).recipeContext(this);
        }
    }

    /** Self-healing 3x3 Crafting grid EMI recipe used whenever VanillaPlugin crashed or skipped Enigmatic recipes. */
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
                        ItemStack single = new ItemStack(st.itemID, 1, st.getItemSubtype());
                        EmiIngredient ing = (st.getItemSubtype() == 32767)
                                ? shims.java.com.unascribed.retroemi.RetroEMI.wildcardIngredient(single)
                                : EmiStack.of(single);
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
            this.output = EmiStack.of(out.copy());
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
