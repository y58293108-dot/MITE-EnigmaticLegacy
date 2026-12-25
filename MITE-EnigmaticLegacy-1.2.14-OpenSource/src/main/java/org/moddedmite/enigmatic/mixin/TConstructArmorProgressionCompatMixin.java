package org.moddedmite.enigmatic.mixin;

import net.minecraft.IRecipe;
import net.minecraft.Item;
import org.moddedmite.enigmatic.EnigmaticRecipes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "port.tconstruct.game.ArmorProgression", remap = false)
public abstract class TConstructArmorProgressionCompatMixin {
    @Inject(method = "allowedArmor(Lnet/minecraft/Item;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private static void enigmatic$allowProtectedArmor(Item item, CallbackInfoReturnable<Boolean> cir) {
        if (EnigmaticRecipes.isProtectedModItem(item)) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method = "allowedRecipe(Lnet/minecraft/IRecipe;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private static void enigmatic$allowProtectedRecipes(IRecipe recipe, CallbackInfoReturnable<Boolean> cir) {
        if (EnigmaticRecipes.isProtectedModRecipe(recipe)) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}
