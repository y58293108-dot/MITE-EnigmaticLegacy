package org.moddedmite.enigmatic.mixin;

import net.minecraft.CraftingResult;
import net.minecraft.IRecipe;
import net.minecraft.InventoryCrafting;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.ShapedRecipes;
import net.minecraft.World;
import org.moddedmite.enigmatic.EnigmaticRecipes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ShapedRecipes.class, priority = 2000)
public abstract class ShapedRecipesEnigmaticMixin {
    @Shadow private int recipeWidth;
    @Shadow private int recipeHeight;
    @Shadow private ItemStack[] recipeItems;
    @Shadow private ItemStack recipeOutput;
    @Shadow private boolean field_92101_f;
    @Shadow protected float difficulty;
    @Shadow private int[] skillsets;

    @Inject(method = "matches(Lnet/minecraft/InventoryCrafting;Lnet/minecraft/World;)Z", at = @At("RETURN"), cancellable = true)
    private void enigmatic$restoreShapedMatchIfBlocked(InventoryCrafting inv, World world, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && EnigmaticRecipes.isProtectedModRecipe((IRecipe) (Object) this)) {
            if (EnigmaticRecipes.matchesShapedClean(this.recipeWidth, this.recipeHeight, this.recipeItems, inv)) {
                cir.setReturnValue(Boolean.TRUE);
            }
        }
    }

    @Inject(method = "getCraftingResult(Lnet/minecraft/InventoryCrafting;)Lnet/minecraft/CraftingResult;", at = @At("RETURN"), cancellable = true)
    private void enigmatic$restoreShapedResultIfBlocked(InventoryCrafting inv, CallbackInfoReturnable<CraftingResult> cir) {
        if (cir.getReturnValue() == null && this.recipeOutput != null
                && EnigmaticRecipes.isProtectedModRecipe((IRecipe) (Object) this)) {
            ItemStack outCopy = this.recipeOutput.copy();
            if (this.field_92101_f && inv != null) {
                for (int i = 0; i < inv.getSizeInventory(); i++) {
                    ItemStack s = inv.getStackInSlot(i);
                    if (s != null && s.hasTagCompound() && s.stackTagCompound != null) {
                        outCopy.setTagCompound((NBTTagCompound) s.stackTagCompound.copy());
                    }
                }
            }
            cir.setReturnValue(new CraftingResult(outCopy, this.difficulty, this.skillsets, (IRecipe) (Object) this));
        }
    }
}
