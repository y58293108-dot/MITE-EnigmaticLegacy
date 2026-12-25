package org.moddedmite.enigmatic.mixin;

import net.minecraft.Item;
import org.moddedmite.enigmatic.EnigmaticRecipes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "port.tconstruct.game.EquipmentRecipes", remap = false)
public abstract class TConstructEquipmentRecipesCompatMixin {
    @Inject(method = "disabled(Lnet/minecraft/Item;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private static void enigmatic$allowProtectedItems(Item item, CallbackInfoReturnable<Boolean> cir) {
        if (EnigmaticRecipes.isProtectedModItem(item)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
