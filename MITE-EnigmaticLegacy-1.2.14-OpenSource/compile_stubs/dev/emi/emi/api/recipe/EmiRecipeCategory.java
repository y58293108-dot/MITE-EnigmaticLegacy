package dev.emi.emi.api.recipe;

import dev.emi.emi.api.render.EmiRenderable;
import net.minecraft.ResourceLocation;
import shims.java.net.minecraft.text.Text;
import java.util.Comparator;

public class EmiRecipeCategory {
    public EmiRecipeCategory(ResourceLocation id, EmiRenderable icon) {}
    public EmiRecipeCategory(ResourceLocation id, EmiRenderable icon, EmiRenderable simplified, Comparator<EmiRecipe> sort) {}
    public ResourceLocation getId() { return null; }
    public Text getName() { return null; }
}
