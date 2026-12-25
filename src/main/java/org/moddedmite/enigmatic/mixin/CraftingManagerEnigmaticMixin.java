package org.moddedmite.enigmatic.mixin;

import net.minecraft.CraftingManager;
import org.moddedmite.enigmatic.EnigmaticRecipes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(CraftingManager.class)
public abstract class CraftingManagerEnigmaticMixin {
    @Shadow private List recipes;

    @Inject(method = "<init>()V", at = @At("RETURN"))
    private void enigmatic$postInitCraftingRecipes(CallbackInfo ci) {
        EnigmaticRecipes.postInitRecipes(this.recipes);
    }
}
