package org.moddedmite.enigmatic.mixin;

import net.minecraft.CraftingManager;
import net.minecraft.CraftingResult;
import net.minecraft.EntityPlayer;
import net.minecraft.InventoryCrafting;
import net.minecraft.ItemStack;
import net.minecraft.ShapedRecipes;
import net.minecraft.ShapelessRecipes;
import net.minecraft.World;
import org.moddedmite.enigmatic.EnigmaticRecipes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = CraftingManager.class, priority = 2000)
public abstract class CraftingManagerEnigmaticMixin {
    @Shadow private List recipes;

    @Shadow abstract ShapedRecipes addRecipe(ItemStack par1ItemStack, boolean includeInLowest, Object... par2ArrayOfObj);

    @Shadow abstract ShapelessRecipes addShapelessRecipe(ItemStack par1ItemStack, boolean includeInLowest, Object... par2ArrayOfObj);

    @Inject(method = "<init>()V", at = @At("RETURN"))
    private void enigmatic$postInitCraftingRecipes(CallbackInfo ci) {
        EnigmaticRecipes.postInitRecipes(this.recipes, new EnigmaticRecipes.IRecipeAdder() {
            @Override
            public ShapedRecipes addShaped(ItemStack out, boolean includeInLowest, Object[] args) {
                return addRecipe(out, includeInLowest, args);
            }

            @Override
            public ShapelessRecipes addShapeless(ItemStack out, boolean includeInLowest, Object[] args) {
                return addShapelessRecipe(out, includeInLowest, args);
            }
        });
    }

    @Inject(method = "findMatchingRecipe(Lnet/minecraft/InventoryCrafting;Lnet/minecraft/World;Lnet/minecraft/EntityPlayer;)Lnet/minecraft/CraftingResult;", at = @At("HEAD"))
    private void enigmatic$ensureRecipesIntact(InventoryCrafting inv, World world, EntityPlayer player, CallbackInfoReturnable<CraftingResult> cir) {
        EnigmaticRecipes.ensureRecipesRestored(this.recipes);
    }

    @Inject(method = "findMatchingRecipe(Lnet/minecraft/InventoryCrafting;Lnet/minecraft/World;Lnet/minecraft/EntityPlayer;)Lnet/minecraft/CraftingResult;", at = @At("RETURN"), cancellable = true)
    private void enigmatic$fallbackIfBlockedByOtherMod(InventoryCrafting inv, World world, EntityPlayer player, CallbackInfoReturnable<CraftingResult> cir) {
        if (cir.getReturnValue() == null && inv != null && inv.getSizeInventory() >= 4) {
            CraftingResult fallback = EnigmaticRecipes.findFallbackEnigmaticResult(inv, world);
            if (fallback != null) {
                // In 2x2 player inventory grid, only allow recipes that fit in 2x2 (matches already checks dimensions!)
                cir.setReturnValue(fallback);
            }
        }
    }
}
