package org.moddedmite.enigmatic.compat;

import java.lang.reflect.Method;

/**
 * Soft-compat runtime bridge to EmiPluginEnigmatic without directly linking EMI classes when EMI is absent.
 */
public final class EnigmaticEmiRuntimeHook {
    private static boolean checked = false;
    private static boolean emiAvailable = false;
    private static Method ensureMethod = null;
    private static Method protectedRecipeMethod = null;
    private static int tickCounter = 0;

    private EnigmaticEmiRuntimeHook() {}

    private static void initReflection() {
        if (checked) return;
        checked = true;
        try {
            Class.forName("dev.emi.emi.registry.EmiRecipes");
            Class<?> pluginCls = Class.forName("org.moddedmite.enigmatic.compat.EmiPluginEnigmatic");
            ensureMethod = pluginCls.getMethod("ensureManagerProxyInstalled");
            protectedRecipeMethod = pluginCls.getMethod("isProtectedEmiRecipe", Object.class);
            emiAvailable = true;
        } catch (Throwable ignored) {
            emiAvailable = false;
        }
    }

    public static void onClientTick() {
        if ((++tickCounter % 15) != 1) return;
        initReflection();
        if (emiAvailable && ensureMethod != null) {
            try {
                ensureMethod.invoke(null);
            } catch (Throwable ignored) {
            }
        }
    }

    public static boolean isProtectedEmiRecipeObj(Object recipeObj) {
        if (recipeObj == null) return false;
        if (recipeObj.getClass().getName().startsWith("org.moddedmite.enigmatic.")) {
            return true;
        }
        initReflection();
        if (emiAvailable && protectedRecipeMethod != null) {
            try {
                Object res = protectedRecipeMethod.invoke(null, recipeObj);
                return Boolean.TRUE.equals(res);
            } catch (Throwable ignored) {
            }
        }
        return false;
    }
}
