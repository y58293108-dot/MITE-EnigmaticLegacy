package dev.emi.emi.recipe;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ItemStack;
import net.minecraft.ResourceLocation;
import java.util.Collections;
import java.util.List;

public class EmiCookingRecipe implements EmiRecipe {
    public EmiCookingRecipe(ResourceLocation id, ItemStack input, ItemStack output, EmiRecipeCategory category, int fuelMultiplier, int xp) {}
    @Override public EmiRecipeCategory getCategory() { return null; }
    @Override public ResourceLocation getId() { return null; }
    @Override public List<EmiIngredient> getInputs() { return Collections.emptyList(); }
    @Override public List<EmiStack> getOutputs() { return Collections.emptyList(); }
    @Override public int getDisplayWidth() { return 144; }
    @Override public int getDisplayHeight() { return 18; }
    @Override public void addWidgets(WidgetHolder widgets) {}
}
