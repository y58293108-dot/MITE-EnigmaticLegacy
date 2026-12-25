package dev.emi.emi.api.stack;

import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import java.util.Collections;
import java.util.List;

public abstract class EmiStack implements EmiIngredient {
    public static EmiStack of(Item item) { return null; }
    public static EmiStack of(Block block) { return null; }
    public static EmiStack of(ItemStack stack) { return null; }
    public ItemStack getItemStack() { return null; }
    @Override
    public List<EmiStack> getEmiStacks() { return Collections.singletonList(this); }
}
