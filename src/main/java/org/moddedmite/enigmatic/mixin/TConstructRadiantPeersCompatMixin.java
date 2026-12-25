package org.moddedmite.enigmatic.mixin;

import net.minecraft.Item;
import org.moddedmite.enigmatic.EnigmaticRecipes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Method;

@Pseudo
@Mixin(targets = "port.tconstruct.tool.RadiantEnchantPeers", remap = false)
public abstract class TConstructRadiantPeersCompatMixin {
    @Inject(method = "lookup(Lnet/minecraft/Item;Z)Lnet/minecraft/Item;", at = @At("HEAD"), cancellable = true, require = 0)
    private static void enigmatic$guardMissingVibraniumClub(Item item, boolean forType, CallbackInfoReturnable<Item> cir) {
        if (item == null || EnigmaticRecipes.isProtectedModItem(item)) {
            cir.setReturnValue(null);
            return;
        }
        try {
            Class<?> radEq = Class.forName("port.tconstruct.game.RadiantEquipment");
            Method entryM = radEq.getMethod("entry", Item.class);
            Object entry = entryM.invoke(null, item);
            if (entry != null) {
                Method keyM = entry.getClass().getMethod("key");
                if ("club".equals(keyM.invoke(entry))) {
                    for (int i = 0; i < Item.itemsList.length; i++) {
                        Item it = Item.itemsList[i];
                        if (it != null && "item.vibranium_club".equals(it.getUnlocalizedName())) {
                            return; // Original item exists, proceed normally
                        }
                    }
                    // Prevent RadiantEnchantPeers$ClubHolder.<clinit> IllegalStateException crashing EMI VanillaPlugin!
                    cir.setReturnValue(Item.clubWood != null ? Item.clubWood : Item.swordMithril);
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
