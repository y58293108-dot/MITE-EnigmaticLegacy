package org.moddedmite.enigmatic.mixin;

import net.minecraft.CraftingManager;
import net.minecraft.CraftingResult;
import net.minecraft.EntityPlayer;
import net.minecraft.InventoryCrafting;
import net.minecraft.World;
import org.moddedmite.enigmatic.EnigmaticRecipes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(CraftingManager.class)
public abstract class CraftingManagerEnigmaticMixin {
    @Shadow private List recipes;

    @Inject(method = "<init>()V", at = @At("RETURN"))
    private void enigmatic$postInitCraftingRecipes(CallbackInfo ci) {
        EnigmaticRecipes.postInitRecipes(this.recipes);
    }

    @Inject(method = "findMatchingRecipe(Lnet/minecraft/InventoryCrafting;Lnet/minecraft/World;Lnet/minecraft/EntityPlayer;)Lnet/minecraft/CraftingResult;", at = @At("HEAD"))
    private void enigmatic$ensureRecipesIntact(InventoryCrafting inv, World world, EntityPlayer player, CallbackInfoReturnable<CraftingResult> cir) {
        EnigmaticRecipes.ensureRecipesRestored(this.recipes);
    }
}
