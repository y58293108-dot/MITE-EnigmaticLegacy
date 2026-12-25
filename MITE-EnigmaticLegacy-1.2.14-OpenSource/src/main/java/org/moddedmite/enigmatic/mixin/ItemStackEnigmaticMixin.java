package org.moddedmite.enigmatic.mixin;

import net.minecraft.Item;
import net.minecraft.ItemStack;
import org.moddedmite.enigmatic.EnigmaticRecipes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemStack.class, priority = 2000)
public abstract class ItemStackEnigmaticMixin {
    @Shadow public int itemID;
    @Shadow public abstract Item getItem();
    @Shadow public abstract int getMaxStackSize();
    @Shadow public abstract boolean isItemStackDamageable();
    @Shadow public abstract boolean isItemEnchanted();

    @Inject(method = "isEnchantable()Z", at = @At("HEAD"), cancellable = true)
    private void enigmatic$preserveEnigmaticEnchantability(CallbackInfoReturnable<Boolean> cir) {
        if (EnigmaticRecipes.isEnigmaticItemId(this.itemID)) {
            Item it = this.getItem();
            boolean ok = it != null
                    && this.getMaxStackSize() == 1
                    && this.isItemStackDamageable()
                    && it.getItemEnchantability() > 0
                    && !this.isItemEnchanted();
            cir.setReturnValue(Boolean.valueOf(ok));
        }
    }
}
