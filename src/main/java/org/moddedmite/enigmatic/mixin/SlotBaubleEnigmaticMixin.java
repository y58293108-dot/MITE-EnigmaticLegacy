package org.moddedmite.enigmatic.mixin;

import baubles.common.container.SlotBauble;
import net.minecraft.ItemStack;
import org.moddedmite.enigmatic.ItemEnigmaticRelic;
import org.moddedmite.enigmatic.SlotEnigmaticExtraBauble;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SlotBauble.class, remap = false)
public abstract class SlotBaubleEnigmaticMixin {
    /** Prevent Spellstones & Scrolls from entering generic base CHARM (11) or BRACELET (4, 5) slots in GUI! */
    @Inject(method = "isItemValid(Lnet/minecraft/ItemStack;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void enigmatic$restrictBaseSlotsForSpellstoneAndScroll(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof SlotEnigmaticExtraBauble) return;
        if (stack != null && stack.getItem() instanceof ItemEnigmaticRelic) {
            int cat = ((ItemEnigmaticRelic) stack.getItem()).category;
            if (cat == ItemEnigmaticRelic.CAT_SPELLSTONE || cat == ItemEnigmaticRelic.CAT_SCROLL) {
                cir.setReturnValue(Boolean.FALSE);
            }
        }
    }
}
