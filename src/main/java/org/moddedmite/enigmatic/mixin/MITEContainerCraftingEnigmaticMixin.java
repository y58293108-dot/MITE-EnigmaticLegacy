package org.moddedmite.enigmatic.mixin;

import net.minecraft.CraftingResult;
import net.minecraft.IRecipe;
import net.minecraft.MITEContainerCrafting;
import org.moddedmite.enigmatic.EnigmaticRecipes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MITEContainerCrafting.class, priority = 2000)
public abstract class MITEContainerCraftingEnigmaticMixin {
    @Inject(method = "isRecipeForbidden(Lnet/minecraft/IRecipe;)Z", at = @At("RETURN"), cancellable = true)
    private void enigmatic$allowEnigmaticRecipes(IRecipe recipe, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && EnigmaticRecipes.isProtectedModRecipe(recipe)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Inject(method = "isCraftingResultForbidden(Lnet/minecraft/CraftingResult;)Z", at = @At("RETURN"), cancellable = true)
    private void enigmatic$allowEnigmaticResults(CraftingResult result, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && EnigmaticRecipes.isEnigmaticResult(result)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
