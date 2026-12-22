package org.moddedmite.enigmatic.mixin;

import baubles.gui.GuiPlayerExpanded;
import net.minecraft.Container;
import net.minecraft.InventoryEffectRenderer;
import net.minecraft.Minecraft;
import org.moddedmite.enigmatic.BaublesBridge;
import org.moddedmite.enigmatic.EnigmaticClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiPlayerExpanded.class, remap = false)
public abstract class GuiPlayerExpandedEnigmaticMixin extends InventoryEffectRenderer {
    public GuiPlayerExpandedEnigmaticMixin(Container par1Container) {
        super(par1Container);
    }

    @Inject(method = "drawGuiContainerBackgroundLayer(FII)V", at = @At("HEAD"), require = 0)
    private void enigmatic$refreshLayoutPreDraw(float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.thePlayer != null && this.inventorySlots != null) {
            BaublesBridge.refreshDynamicSlotLayout(this.inventorySlots.inventorySlots, mc.thePlayer);
        }
    }

    @Inject(
            method = "drawGuiContainerBackgroundLayer(FII)V",
            at = @At(value = "INVOKE", target = "Lbaubles/gui/GuiPlayerExpanded;drawPlayerModel(IIIFFLnet/minecraft/EntityLivingBase;)V"),
            require = 0
    )
    private void enigmatic$drawSeamlessExtensionPreModel(float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.thePlayer != null && this.inventorySlots != null) {
            EnigmaticClient.drawSeamlessBaublesExtension(this, this.guiLeft, this.guiTop, mc.thePlayer, this.inventorySlots.inventorySlots);
        }
    }
}
