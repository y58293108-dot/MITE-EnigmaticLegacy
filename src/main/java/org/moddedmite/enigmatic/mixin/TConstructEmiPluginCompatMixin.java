package org.moddedmite.enigmatic.mixin;

import dev.emi.emi.api.recipe.EmiRecipe;
import net.minecraft.Item;
import org.moddedmite.enigmatic.EnigmaticRecipes;
import org.moddedmite.enigmatic.compat.EnigmaticEmiRuntimeHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "port.tconstruct.emi.TConstructEmiPlugin", remap = false)
public abstract class TConstructEmiPluginCompatMixin {
    @Inject(method = "hiddenItem(Lnet/minecraft/Item;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private static void enigmatic$neverHideProtectedItemsInEmi(Item item, CallbackInfoReturnable<Boolean> cir) {
        if (EnigmaticRecipes.isProtectedModItem(item)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Inject(method = "lambda$register$2(Ldev/emi/emi/api/recipe/EmiRecipe;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private static void enigmatic$neverRemoveProtectedEmiRecipes(EmiRecipe recipe, CallbackInfoReturnable<Boolean> cir) {
        if (EnigmaticEmiRuntimeHook.isProtectedEmiRecipeObj(recipe)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
