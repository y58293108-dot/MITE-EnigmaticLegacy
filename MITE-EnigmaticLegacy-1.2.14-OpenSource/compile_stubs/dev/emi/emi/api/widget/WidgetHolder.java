package dev.emi.emi.api.widget;

import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import shims.java.net.minecraft.text.Text;

public interface WidgetHolder {
    SlotWidget addSlot(EmiIngredient stack, int x, int y);
    TextureWidget addTexture(EmiTexture texture, int x, int y);
    TextWidget addText(Text text, int x, int y, int color, boolean shadow);
}
