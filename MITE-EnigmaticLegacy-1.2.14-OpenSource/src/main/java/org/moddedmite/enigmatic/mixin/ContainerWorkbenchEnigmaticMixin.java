package org.moddedmite.enigmatic.mixin;

import net.minecraft.ContainerWorkbench;
import net.minecraft.IRecipe;
import org.moddedmite.enigmatic.EnigmaticRecipes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ContainerWorkbench.class, priority = 2000)
public abstract class ContainerWorkbenchEnigmaticMixin {
    @Inject(method = "isRecipeForbidden(Lnet/minecraft/IRecipe;)Z", at = @At("RETURN"), cancellable = true)
    private void enigmatic$allowWorkbenchEnigmaticRecipes(IRecipe recipe, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && EnigmaticRecipes.isProtectedModRecipe(recipe)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
