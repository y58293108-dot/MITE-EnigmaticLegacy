package org.moddedmite.enigmatic.compat;

import dev.emi.emi.EmiPort;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.render.EmiRenderable;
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
import net.minecraft.Minecraft;
import net.minecraft.ResourceLocation;
import net.minecraft.ShapedRecipes;
import net.minecraft.ShapelessRecipes;
import org.moddedmite.enigmatic.EnigmaticItems;
import org.moddedmite.enigmatic.EnigmaticRecipes;
import shims.java.net.minecraft.text.Text;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Native EMI plugin for MITE-EnigmaticLegacy v1.2.12:
 * 1) Together with TConstructEmiPluginCompatMixin & TConstructEquipmentRecipesCompatMixin, guarantees all 141
 *    Enigmatic items/blocks (+ 7 Enigmatic Amulet subtypes + [鞘翅]Elytra) remain in EMI sidebar and Vanilla CRAFTING.
 * 2) Exposes full, non-empty getInputs() on all Vanilla CRAFTING, FORGING_CATEGORY, and TRANSMUTE_CATEGORY recipes
 *    so EMI R (Recipes), U (Uses), Recipe Tree (BoM), and + Workbench Auto-Fill all function 100% natively.
 * 3) Overrides EmiRecipeCategory.getName() with bilingual Text.literal() (matching TConstructEmiPlugin$Catalog$1)
 *    so category headers always render localized Chinese/English names cleanly.
 */
public class EmiPluginEnigmatic implements EmiPlugin {
    public static EmiRecipeCategory FORGING_CATEGORY;
    public static EmiRecipeCategory TRANSMUTE_CATEGORY;

    private static final Map<Long, List<EmiRecipe>> OUR_VANILLA_CRAFT_BY_OUT = new HashMap<Long, List<EmiRecipe>>();
    private static final Map<Long, List<EmiRecipe>> OUR_BY_OUTPUT = new HashMap<Long, List<EmiRecipe>>();
    private static final Map<Long, List<EmiRecipe>> OUR_BY_INPUT = new HashMap<Long, List<EmiRecipe>>();
    private static final Map<EmiRecipeCategory, List<EmiRecipe>> OUR_BY_CATEGORY = new HashMap<EmiRecipeCategory, List<EmiRecipe>>();
    private static final List<EmiRecipe> OUR_ALL_RECIPES = new ArrayList<EmiRecipe>();

    private static volatile Object lastProxiedManager = null;

    private static ResourceLocation rl(String path) {
        return new ResourceLocation("enigmaticlegacy", path, false);
    }

    static boolean isChineseLanguage() {
        try {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null && mc.gameSettings != null && mc.gameSettings.language != null) {
                return mc.gameSettings.language.toLowerCase().startsWith("zh");
            }
        } catch (Throwable ignored) {
        }
        return true;
    }

    public static final class NamedEmiCategory extends EmiRecipeCategory {
        private final String zhName;
        private final String enName;

        public NamedEmiCategory(ResourceLocation id, EmiRenderable icon, String zhName, String enName) {
            super(id, icon);
            this.zhName = zhName;
            this.enName = enName;
        }

        @Override
        public Text getName() {
            return Text.literal(isChineseLanguage() ? this.zhName : this.enName);
        }
    }

    public static boolean isProtectedEmiRecipe(Object obj) {
        if (!(obj instanceof EmiRecipe)) return false;
        EmiRecipe recipe = (EmiRecipe) obj;
        if (recipe.getClass().getName().startsWith("org.moddedmite.enigmatic.")) {
            return true;
        }
        EmiRecipeCategory cat = recipe.getCategory();
        if (cat != null && (cat == FORGING_CATEGORY || cat == TRANSMUTE_CATEGORY)) {
            return true;
        }
        List<EmiStack> outs = recipe.getOutputs();
        if (outs != null) {
            for (EmiStack es : outs) {
                ItemStack is = tryGetItemStack(es);
                if (is != null && is.getItem() != null && EnigmaticRecipes.isProtectedModItem(is.getItem())) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void register(EmiRegistry registry) {
        if (registry == null || EnigmaticItems.etheriumIngot == null) return;

        synchronized (OUR_ALL_RECIPES) {
            OUR_VANILLA_CRAFT_BY_OUT.clear();
            OUR_BY_OUTPUT.clear();
            OUR_BY_INPUT.clear();
            OUR_BY_CATEGORY.clear();
            OUR_ALL_RECIPES.clear();
            lastProxiedManager = null;
        }

        try {
            EnigmaticRecipes.ensureRecipesRestored(CraftingManager.getInstance().getRecipeList());
        } catch (Throwable t) {
            t.printStackTrace();
        }

        // 1. Ensure all 141 Enigmatic items/blocks (+ subtypes + Elytra) are in EMI sidebar
        int addedStacks = ensureAllStacksInIndex(registry);

        // 2. Register Enigmatic Arcane Forging category with localized getName()
        try {
            FORGING_CATEGORY = new NamedEmiCategory(
                    rl("forging"),
                    EmiStack.of(EnigmaticRecipes.cleanStack(new ItemStack(EnigmaticItems.etheriumPickaxe, 1, 0))),
                    "神秘遗物：秘法锻造",
                    "Enigmatic Arcane Forging"
            );
            registry.addCategory(FORGING_CATEGORY);
            registry.addWorkstation(FORGING_CATEGORY, EmiStack.of(new ItemStack(Block.workbench, 1, 0)));
            registry.addWorkstation(FORGING_CATEGORY, EmiStack.of(new ItemStack(EnigmaticItems.cursedRing, 1, 0)));
            registry.addWorkstation(FORGING_CATEGORY, EmiStack.of(new ItemStack(Block.furnaceIdle, 1, 0)));
        } catch (Throwable t) {
            t.printStackTrace();
        }

        // 3. Sync Vanilla CRAFTING/SMELTING + populate FORGING_CATEGORY with full real getInputs()
        int[] counts = ensureCraftingAndSmeltingRecipes(registry);

        // 4. Register Enigmatic Transmutation & Ritual Category (using Etherium Sword as non-disabled gear example!)
        try {
            TRANSMUTE_CATEGORY = new NamedEmiCategory(
                    rl("transmute"),
                    EmiStack.of(new ItemStack(EnigmaticItems.mendingMixture, 1, 0)),
                    "神秘遗物：嬗变与转移",
                    "Enigmatic Transmutation"
            );
            registry.addCategory(TRANSMUTE_CATEGORY);
            registry.addWorkstation(TRANSMUTE_CATEGORY, EmiStack.of(new ItemStack(Block.workbench, 1, 0)));
            registry.addWorkstation(TRANSMUTE_CATEGORY, EmiStack.of(new ItemStack(EnigmaticItems.cursedRing, 1, 0)));

            addTransmute(registry, "transmute_mending",
                    new ItemStack(EnigmaticItems.mendingMixture, 1, 0),
                    new ItemStack(EnigmaticItems.etheriumSword, 1, 0),
                    new ItemStack(EnigmaticItems.etheriumSword, 1, 0),
                    "emi.enigmatic.transmute.mending");

            addTransmute(registry, "transmute_transposer",
                    new ItemStack(EnigmaticItems.enchantmentTransposer, 1, 0),
                    new ItemStack(EnigmaticItems.etheriumSword, 1, 0),
                    new ItemStack(Item.enchantedBook, 1, 0),
                    "emi.enigmatic.transmute.transposer");

            addTransmute(registry, "transmute_amplifier",
                    new ItemStack(EnigmaticItems.blessAmplifier, 1, 0),
                    new ItemStack(Item.enchantedBook, 1, 0),
                    new ItemStack(Item.enchantedBook, 1, 0),
                    "emi.enigmatic.transmute.amplifier");

            addTransmute(registry, "ritual_bless_ring",
                    new ItemStack(EnigmaticItems.cursedRing, 1, 0),
                    new ItemStack(EnigmaticItems.blessStone, 1, 0),
                    new ItemStack(EnigmaticItems.blessRing, 1, 0),
                    "emi.enigmatic.transmute.bless_ring");

            addTransmute(registry, "awaken_enigmatic_eye",
                    new ItemStack(EnigmaticItems.enigmaticEyeDormant, 1, 0),
                    new ItemStack(EnigmaticItems.cursedRing, 1, 0),
                    new ItemStack(EnigmaticItems.enigmaticEyeActive, 1, 0),
                    "emi.enigmatic.transmute.awaken_eye");
        } catch (Throwable t) {
            t.printStackTrace();
        }

        // 5. Register Survival Acquisition Info Recipes (20 items -> 100% 141/141 EMI coverage)
        int infoCount = registerInfoRecipes(registry);

        System.out.println("[EnigmaticLegacy-EMI] Synced EMI index v1.2.12: +" + addedStacks
                + " stacks, existingVanillaCrafting=" + counts[0]
                + ", +fallbackVanillaCrafting=" + counts[1]
                + ", +arcaneForgingCatalog=" + counts[2]
                + ", +smelting=" + counts[3]
                + ", +info=" + infoCount + ".");

        // 6. Keep lightweight post-bake proxy guard as defense-in-depth
        startPostBakeWatcher();
    }

    private void addTransmute(EmiRegistry registry, String idPath, ItemStack catStack, ItemStack targetStack,
                              ItemStack outStack, String descKey) {
        TransmuteRecipe tr = new TransmuteRecipe(
                rl(idPath),
                EmiStack.of(EnigmaticRecipes.cleanStack(catStack)),
                EmiStack.of(EnigmaticRecipes.cleanStack(targetStack)),
                EmiStack.of(EnigmaticRecipes.cleanStack(outStack)),
                descKey
        );
        registry.addRecipe(tr);
        indexOurRecipe(tr, new ItemStack[]{catStack, targetStack}, outStack, false);
    }

    private static void indexOurRecipe(EmiRecipe recipe, ItemStack[] rawInputs, ItemStack rawOut, boolean isVanillaCraftFallback) {
        if (recipe == null) return;
        synchronized (OUR_ALL_RECIPES) {
            if (!isVanillaCraftFallback) {
                OUR_ALL_RECIPES.add(recipe);
                EmiRecipeCategory cat = recipe.getCategory();
                if (cat != null) {
                    List<EmiRecipe> catList = OUR_BY_CATEGORY.get(cat);
                    if (catList == null) {
                        catList = new ArrayList<EmiRecipe>();
                        OUR_BY_CATEGORY.put(cat, catList);
                    }
                    catList.add(recipe);
                }
            }
            if (rawOut != null && rawOut.getItem() != null) {
                long outKey = stackKey(rawOut);
                Map<Long, List<EmiRecipe>> targetMap = isVanillaCraftFallback ? OUR_VANILLA_CRAFT_BY_OUT : OUR_BY_OUTPUT;
                List<EmiRecipe> outList = targetMap.get(outKey);
                if (outList == null) {
                    outList = new ArrayList<EmiRecipe>();
                    targetMap.put(outKey, outList);
                }
                outList.add(recipe);
            }
            if (!isVanillaCraftFallback && rawInputs != null) {
                Set<Long> seenIn = new HashSet<Long>();
                for (ItemStack in : rawInputs) {
                    if (in == null || in.getItem() == null) continue;
                    int sub = in.getItemSubtype();
                    long inKey = (sub == 32767) ? stackKey(in.itemID, 0) : stackKey(in);
                    if (seenIn.add(inKey)) {
                        List<EmiRecipe> inList = OUR_BY_INPUT.get(inKey);
                        if (inList == null) {
                            inList = new ArrayList<EmiRecipe>();
                            OUR_BY_INPUT.put(inKey, inList);
                        }
                        inList.add(recipe);
                    }
                    if (sub == 32767 && in.getItem() == EnigmaticItems.enigmaticAmulet) {
                        for (int c = 1; c <= 6; c++) {
                            long ck = stackKey(in.itemID, c);
                            if (seenIn.add(ck)) {
                                List<EmiRecipe> cl = OUR_BY_INPUT.get(ck);
                                if (cl == null) {
                                    cl = new ArrayList<EmiRecipe>();
                                    OUR_BY_INPUT.put(ck, cl);
                                }
                                cl.add(recipe);
                            }
                        }
                    }
                }
            }
        }
    }

    private static void startPostBakeWatcher() {
        Thread watcher = new Thread(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 80; i++) {
                    try {
                        Thread.sleep(150L);
                        ensureManagerProxyInstalled();
                    } catch (InterruptedException ie) {
                        return;
                    } catch (Throwable ignored) {
                    }
                }
            }
        }, "EnigmaticLegacy-EMI-ManagerGuard");
        watcher.setDaemon(true);
        watcher.start();
    }

    public static void ensureManagerProxyInstalled() {
        try {
            Class<?> emiRecipesCls = Class.forName("dev.emi.emi.registry.EmiRecipes");
            Field mgrField = emiRecipesCls.getDeclaredField("manager");
            mgrField.setAccessible(true);
            Object currentMgr = mgrField.get(null);
            if (currentMgr == null || currentMgr == lastProxiedManager) {
                return;
            }
            if (Proxy.isProxyClass(currentMgr.getClass())
                    && (Proxy.getInvocationHandler(currentMgr) instanceof EnigmaticManagerHandler)) {
                lastProxiedManager = currentMgr;
                return;
            }
            Class<?> fieldType = mgrField.getType();
            if (!fieldType.isInterface()) {
                return;
            }
            Object proxy = Proxy.newProxyInstance(
                    EmiPluginEnigmatic.class.getClassLoader(),
                    new Class<?>[]{fieldType},
                    new EnigmaticManagerHandler(currentMgr)
            );
            mgrField.set(null, proxy);
            lastProxiedManager = proxy;
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static final class EnigmaticManagerHandler implements InvocationHandler {
        private final Object delegate;

        EnigmaticManagerHandler(Object delegate) {
            this.delegate = delegate;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            int argc = args == null ? 0 : args.length;

            if ("equals".equals(name) && argc == 1) {
                return Boolean.valueOf(proxy == args[0] || delegate.equals(args[0]));
            }
            if ("hashCode".equals(name) && argc == 0) {
                return Integer.valueOf(delegate.hashCode());
            }
            if ("toString".equals(name) && argc == 0) {
                return "EnigmaticEmiManagerProxy(" + delegate.toString() + ")";
            }

            Object baseResult;
            try {
                baseResult = method.invoke(delegate, args);
            } catch (InvocationTargetException ite) {
                throw ite.getTargetException();
            }

            try {
                if ("getRecipesByOutput".equals(name) && argc == 1 && (args[0] instanceof EmiStack)) {
                    ItemStack is = tryGetItemStack((EmiStack) args[0]);
                    if (is != null) {
                        long key = stackKey(is);
                        synchronized (OUR_ALL_RECIPES) {
                            List<EmiRecipe> ourOut = OUR_BY_OUTPUT.get(key);
                            List<EmiRecipe> ourVan = OUR_VANILLA_CRAFT_BY_OUT.get(key);
                            if (ourOut != null || ourVan != null) {
                                return mergeOutputRecipes((List<EmiRecipe>) baseResult, ourVan, ourOut);
                            }
                        }
                    }
                } else if ("getRecipesByInput".equals(name) && argc == 1 && (args[0] instanceof EmiStack)) {
                    ItemStack is = tryGetItemStack((EmiStack) args[0]);
                    if (is != null) {
                        long key = stackKey(is);
                        synchronized (OUR_ALL_RECIPES) {
                            List<EmiRecipe> ourIn = OUR_BY_INPUT.get(key);
                            if (ourIn != null && !ourIn.isEmpty()) {
                                return mergeUnique((List<EmiRecipe>) baseResult, ourIn);
                            }
                        }
                    }
                } else if ("getRecipes".equals(name) && argc == 1 && (args[0] instanceof EmiRecipeCategory)) {
                    EmiRecipeCategory cat = (EmiRecipeCategory) args[0];
                    synchronized (OUR_ALL_RECIPES) {
                        List<EmiRecipe> ourCat = OUR_BY_CATEGORY.get(cat);
                        if (ourCat != null && !ourCat.isEmpty()) {
                            return mergeUnique((List<EmiRecipe>) baseResult, ourCat);
                        }
                    }
                } else if ("getCategories".equals(name) && argc == 0 && (baseResult instanceof List)) {
                    List<EmiRecipeCategory> cats = (List<EmiRecipeCategory>) baseResult;
                    boolean needForge = FORGING_CATEGORY != null && !cats.contains(FORGING_CATEGORY);
                    boolean needTrans = TRANSMUTE_CATEGORY != null && !cats.contains(TRANSMUTE_CATEGORY);
                    if (needForge || needTrans) {
                        List<EmiRecipeCategory> merged = new ArrayList<EmiRecipeCategory>(cats);
                        if (needForge) merged.add(FORGING_CATEGORY);
                        if (needTrans) merged.add(TRANSMUTE_CATEGORY);
                        return merged;
                    }
                }
            } catch (Throwable ignored) {
            }

            return baseResult;
        }

        private static List<EmiRecipe> mergeOutputRecipes(List<EmiRecipe> base,
                                                          List<EmiRecipe> vanillaFallbacks,
                                                          List<EmiRecipe> ourCustom) {
            List<EmiRecipe> merged = new ArrayList<EmiRecipe>();
            Set<EmiRecipe> seenRef = Collections.newSetFromMap(new IdentityHashMap<EmiRecipe, Boolean>());
            Set<ResourceLocation> seenIds = new HashSet<ResourceLocation>();
            boolean hasVanillaCrafting = false;

            if (base != null) {
                for (EmiRecipe r : base) {
                    if (r == null) continue;
                    merged.add(r);
                    seenRef.add(r);
                    if (r.getId() != null) seenIds.add(r.getId());
                    if (r.getCategory() == VanillaEmiRecipeCategories.CRAFTING) {
                        hasVanillaCrafting = true;
                    }
                }
            }
            if (!hasVanillaCrafting && vanillaFallbacks != null) {
                for (EmiRecipe r : vanillaFallbacks) {
                    if (r != null && seenRef.add(r) && (r.getId() == null || seenIds.add(r.getId()))) {
                        merged.add(r);
                    }
                }
            }
            if (ourCustom != null) {
                for (EmiRecipe r : ourCustom) {
                    if (r != null && seenRef.add(r) && (r.getId() == null || seenIds.add(r.getId()))) {
                        merged.add(r);
                    }
                }
            }
            return merged;
        }

        private static List<EmiRecipe> mergeUnique(List<EmiRecipe> base, List<EmiRecipe> additions) {
            List<EmiRecipe> merged = new ArrayList<EmiRecipe>();
            Set<EmiRecipe> seenRef = Collections.newSetFromMap(new IdentityHashMap<EmiRecipe, Boolean>());
            Set<ResourceLocation> seenIds = new HashSet<ResourceLocation>();
            if (base != null) {
                for (EmiRecipe r : base) {
                    if (r == null) continue;
                    merged.add(r);
                    seenRef.add(r);
                    if (r.getId() != null) seenIds.add(r.getId());
                }
            }
            if (additions != null) {
                for (EmiRecipe r : additions) {
                    if (r != null && seenRef.add(r) && (r.getId() == null || seenIds.add(r.getId()))) {
                        merged.add(r);
                    }
                }
            }
            return merged;
        }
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
                    allStacks.add(EnigmaticRecipes.cleanStack((ItemStack) o));
                }
            }
        }
        Item baseElytra = EnigmaticRecipes.resolveBaseElytraItem();
        if (baseElytra != null && EnigmaticRecipes.isElytraModItem(baseElytra)) {
            ourIds.add(baseElytra.itemID);
            allStacks.add(new ItemStack(baseElytra, 1, 0));
        }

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

    private static long stackKey(int itemId, int subtype) {
        return (((long) itemId) << 16) | (subtype & 0xFFFFL);
    }

    private static long stackKey(ItemStack s) {
        return stackKey(s.itemID, s.getItemSubtype());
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

        int existingEnigmaticCraft = 0;
        for (Long k : existingCraftOutputs) {
            int id = (int) (k.longValue() >>> 16);
            if (EnigmaticRecipes.isEnigmaticItemId(id)) {
                existingEnigmaticCraft++;
            }
        }

        int smeltAdded = 0;
        ItemStack oreIn = new ItemStack(EnigmaticItems.etheriumOre, 1, 0);
        ItemStack scrapsOut = new ItemStack(EnigmaticItems.etheriumScraps, 1, 0);
        ItemStack ingotOut = new ItemStack(EnigmaticItems.etheriumIngot, 1, 0);

        if (VanillaEmiRecipeCategories.SMELTING != null) {
            if (!existingSmeltOutputs.contains(EnigmaticItems.etheriumScraps.itemID)) {
                if (registerSmeltingSafe(registry, "smelt_etherium_ore", oreIn, scrapsOut, 20)) {
                    smeltAdded++;
                }
            }
            if (!existingSmeltOutputs.contains(EnigmaticItems.etheriumIngot.itemID)) {
                if (registerSmeltingSafe(registry, "smelt_etherium_scraps", scrapsOut, ingotOut, 25)) {
                    smeltAdded++;
                }
            }
        }

        int craftFallbackAdded = 0;
        int forgingCatalogAdded = 0;

        if (FORGING_CATEGORY != null) {
            ForgingSmeltingRecipe fs1 = new ForgingSmeltingRecipe(rl("forging_smelt_ore"), oreIn, scrapsOut);
            ForgingSmeltingRecipe fs2 = new ForgingSmeltingRecipe(rl("forging_smelt_scraps"), scrapsOut, ingotOut);
            registry.addRecipe(fs1);
            registry.addRecipe(fs2);
            indexOurRecipe(fs1, new ItemStack[]{oreIn}, scrapsOut, false);
            indexOurRecipe(fs2, new ItemStack[]{scrapsOut}, ingotOut, false);
            forgingCatalogAdded += 2;
        }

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
            int fIdx = 0;
            for (Object o : sourceList) {
                if (!(o instanceof IRecipe) || (o instanceof EnigmaticRecipes.DynamicEnigmaticRecipe)) continue;
                IRecipe r = (IRecipe) o;
                ItemStack rawOut = r.getRecipeOutput();
                if (rawOut == null || rawOut.getItem() == null) continue;
                if (!EnigmaticRecipes.isProtectedModItem(rawOut.getItem())) {
                    Item itfRod = EnigmaticITFCompat.getITFEnderRod();
                    if (itfRod == null || rawOut.itemID != itfRod.itemID) continue;
                }
                ItemStack out = EnigmaticRecipes.cleanStack(rawOut);

                int w;
                int h;
                ItemStack[] grid;
                boolean isShapeless;
                if (o instanceof ShapedRecipes) {
                    w = fW.getInt(o);
                    h = fH.getInt(o);
                    grid = (ItemStack[]) fItems.get(o);
                    isShapeless = false;
                } else if (o instanceof ShapelessRecipes) {
                    List ing = (List) fShapeless.get(o);
                    grid = new ItemStack[ing.size()];
                    for (int k = 0; k < ing.size(); k++) {
                        grid[k] = (ItemStack) ing.get(k);
                    }
                    w = Math.min(3, Math.max(1, grid.length));
                    h = (grid.length + 2) / 3;
                    isShapeless = true;
                } else {
                    continue;
                }

                if (VanillaEmiRecipeCategories.CRAFTING != null) {
                    GridCraftingRecipe vanillaRecipe = new GridCraftingRecipe(
                            VanillaEmiRecipeCategories.CRAFTING,
                            rl("vanilla_craft_" + (idx++)),
                            w, h, grid, out, isShapeless
                    );
                    indexOurRecipe(vanillaRecipe, grid, out, true);
                    if (!existingCraftOutputs.contains(stackKey(out))) {
                        registry.addRecipe(vanillaRecipe);
                        craftFallbackAdded++;
                    }
                }

                if (FORGING_CATEGORY != null) {
                    GridCraftingRecipe forgingRecipe = new GridCraftingRecipe(
                            FORGING_CATEGORY,
                            rl("forging_" + (fIdx++)),
                            w, h, grid, out, isShapeless
                    );
                    registry.addRecipe(forgingRecipe);
                    indexOurRecipe(forgingRecipe, grid, out, false);
                    forgingCatalogAdded++;
                }
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }

        return new int[]{existingEnigmaticCraft, craftFallbackAdded, forgingCatalogAdded, smeltAdded};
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
            EmiCookingRecipe cr = new EmiCookingRecipe(
                    rl(idPath),
                    EnigmaticRecipes.cleanStack(in),
                    EnigmaticRecipes.cleanStack(out),
                    VanillaEmiRecipeCategories.SMELTING, 1, xp
            );
            registry.addRecipe(cr);
            return true;
        } catch (Throwable ignored) {
            try {
                FallbackSmeltingRecipe fb = new FallbackSmeltingRecipe(
                        VanillaEmiRecipeCategories.SMELTING, rl(idPath), in, out
                );
                registry.addRecipe(fb);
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
        c += addInfo(reg, EnigmaticItems.etheriumScraps, "emi.enigmatic.info.etherium_scraps");
        c += addInfo(reg, EnigmaticItems.cursedRing, "emi.enigmatic.info.cursed_ring");
        c += addInfo(reg, EnigmaticItems.blessRing, "emi.enigmatic.info.bless_ring");
        c += addInfo(reg, EnigmaticItems.enigmaticEyeDormant, "emi.enigmatic.info.enigmatic_eye");
        c += addInfo(reg, EnigmaticItems.enigmaticEyeActive, "emi.enigmatic.info.enigmatic_eye_active");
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
            ItemStack st = new ItemStack(block, 1, 0);
            EmiInfoRecipe ir = new EmiInfoRecipe(
                    List.of(EmiStack.of(st)),
                    List.of(Text.translatable(key)),
                    rl("info_block_" + block.blockID)
            );
            reg.addRecipe(ir);
            indexOurRecipe(ir, null, st, false);
            return 1;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private int addInfo(EmiRegistry reg, Item item, String key) {
        if (item == null) return 0;
        try {
            ItemStack st = new ItemStack(item, 1, 0);
            EmiInfoRecipe ir = new EmiInfoRecipe(
                    List.of(EmiStack.of(st)),
                    List.of(Text.translatable(key)),
                    rl("info_item_" + item.itemID)
            );
            reg.addRecipe(ir);
            indexOurRecipe(ir, null, st, false);
            return 1;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static final class TransmuteRecipe implements EmiRecipe {
        private final ResourceLocation id;
        private final EmiIngredient catalyst;
        private final EmiIngredient target;
        private final EmiStack output;
        private final String descKey;

        public TransmuteRecipe(ResourceLocation id, EmiIngredient catalyst, EmiIngredient target,
                               EmiStack output, String descKey) {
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
        @Override public int getDisplayWidth() { return 154; }
        @Override public int getDisplayHeight() { return 34; }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(this.catalyst, 6, 2);
            widgets.addText(EmiPort.translatable("emi.enigmatic.plus"), 28, 7, -1, true);
            widgets.addSlot(this.target, 38, 2);
            widgets.addTexture(EmiTexture.EMPTY_ARROW, 62, 2);
            widgets.addSlot(this.output, 92, 2).recipeContext(this);
            widgets.addText(EmiPort.translatable(this.descKey), 4, 22, 0xFFD0A0FF, true);
        }
    }

    public static final class ForgingSmeltingRecipe implements EmiRecipe {
        private final ResourceLocation id;
        private final EmiStack input;
        private final EmiStack output;

        public ForgingSmeltingRecipe(ResourceLocation id, ItemStack in, ItemStack out) {
            this.id = id;
            this.input = EmiStack.of(EnigmaticRecipes.cleanStack(in));
            this.output = EmiStack.of(EnigmaticRecipes.cleanStack(out));
        }

        @Override public EmiRecipeCategory getCategory() { return FORGING_CATEGORY; }
        @Override public ResourceLocation getId() { return this.id; }
        @Override public List<EmiIngredient> getInputs() { return List.<EmiIngredient>of(this.input); }
        @Override public List<EmiStack> getOutputs() { return List.of(this.output); }
        @Override public int getDisplayWidth() { return 118; }
        @Override public int getDisplayHeight() { return 36; }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(this.input, 14, 4);
            widgets.addTexture(EmiTexture.EMPTY_ARROW, 44, 4);
            widgets.addSlot(this.output, 80, 4).recipeContext(this);
            widgets.addText(EmiPort.translatable("emi.enigmatic.smelting_hint"), 4, 25, 0xFFFFCC77, true);
        }
    }

    public static final class FallbackSmeltingRecipe implements EmiRecipe {
        private final EmiRecipeCategory category;
        private final ResourceLocation id;
        private final EmiStack input;
        private final EmiStack output;

        public FallbackSmeltingRecipe(EmiRecipeCategory category, ResourceLocation id,
                                      ItemStack in, ItemStack out) {
            this.category = category;
            this.id = id;
            this.input = EmiStack.of(EnigmaticRecipes.cleanStack(in));
            this.output = EmiStack.of(EnigmaticRecipes.cleanStack(out));
        }

        @Override public EmiRecipeCategory getCategory() { return this.category; }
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

    public static final class GridCraftingRecipe implements EmiRecipe {
        private final EmiRecipeCategory category;
        private final ResourceLocation id;
        private final EmiIngredient[] grid;
        private final List<EmiIngredient> exposedInputs;
        private final EmiStack output;
        private final boolean shapeless;

        public GridCraftingRecipe(EmiRecipeCategory category, ResourceLocation id,
                                  int width, int height, ItemStack[] rawGrid, ItemStack out,
                                  boolean shapeless) {
            this.category = category;
            this.id = id;
            this.shapeless = shapeless;
            this.grid = new EmiIngredient[9];
            EmiIngredient empty = getEmptyStack();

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
                    }
                }
            }

            List<EmiIngredient> list = new ArrayList<EmiIngredient>(9);
            if (shapeless) {
                for (int i = 0; i < 9; i++) {
                    if (this.grid[i] != null) list.add(this.grid[i]);
                }
            } else {
                for (int i = 0; i < 9; i++) {
                    if (this.grid[i] != null) {
                        list.add(this.grid[i]);
                    } else if (empty != null) {
                        list.add(empty);
                    }
                }
            }
            this.exposedInputs = list;
            this.output = EmiStack.of(EnigmaticRecipes.cleanStack(out));
        }

        @Override public EmiRecipeCategory getCategory() { return this.category; }
        @Override public ResourceLocation getId() { return this.id; }
        @Override public List<EmiIngredient> getInputs() { return this.exposedInputs; }
        @Override public List<EmiStack> getOutputs() {
            return this.output != null ? List.of(this.output) : Collections.<EmiStack>emptyList();
        }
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
            if (this.shapeless) {
                widgets.addText(EmiPort.translatable("emi.enigmatic.shapeless"), 60, 38, 0xFFAAAAAA, false);
            }
        }

        private static EmiIngredient getEmptyStack() {
            try {
                Field f = EmiStack.class.getField("EMPTY");
                Object v = f.get(null);
                if (v instanceof EmiIngredient) return (EmiIngredient) v;
            } catch (Throwable ignored) {
            }
            try {
                return EmiStack.of((ItemStack) null);
            } catch (Throwable ignored2) {
            }
            return null;
        }
    }
}
