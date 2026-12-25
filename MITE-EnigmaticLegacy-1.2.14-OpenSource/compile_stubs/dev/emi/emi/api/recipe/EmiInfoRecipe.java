package dev.emi.emi.api.recipe;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ResourceLocation;
import shims.java.net.minecraft.text.Text;
import java.util.Collections;
import java.util.List;

public class EmiInfoRecipe implements EmiRecipe {
    public EmiInfoRecipe(List<EmiIngredient> stacks, List<Text> text, ResourceLocation id) {}
    @Override public EmiRecipeCategory getCategory() { return null; }
    @Override public ResourceLocation getId() { return null; }
    @Override public List<EmiIngredient> getInputs() { return Collections.emptyList(); }
    @Override public List<EmiStack> getOutputs() { return Collections.emptyList(); }
    @Override public int getDisplayWidth() { return 144; }
    @Override public int getDisplayHeight() { return 18; }
    @Override public void addWidgets(WidgetHolder widgets) {}
}
