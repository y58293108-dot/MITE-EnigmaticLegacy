package org.moddedmite.enigmatic.mixin;

import com.inf1nlty.elytra.ItemElytra;
import net.minecraft.ItemArmor;
import net.minecraft.RenderBiped;
import net.minecraft.ResourceLocation;
import org.moddedmite.enigmatic.EnigmaticClient;
import org.moddedmite.enigmatic.IEtheriumArmor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderBiped.class)
public abstract class RenderBipedEnigmaticMixin {
    @Inject(method = "func_110857_a(Lnet/minecraft/ItemArmor;I)Lnet/minecraft/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private static void enigmatic$onGetArmorRes1(ItemArmor armor, int slot, CallbackInfoReturnable<ResourceLocation> cir) {
        if (armor instanceof IEtheriumArmor) {
            cir.setReturnValue(EnigmaticClient.resolveEtheriumArmorTexture(slot));
        } else if (armor instanceof ItemElytra) {
            cir.setReturnValue(EnigmaticClient.UNSEEN_ARMOR_TEX);
        }
    }

    @Inject(method = "func_110858_a(Lnet/minecraft/ItemArmor;ILjava/lang/String;)Lnet/minecraft/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private static void enigmatic$onGetArmorRes2(ItemArmor armor, int slot, String type, CallbackInfoReturnable<ResourceLocation> cir) {
        if (armor instanceof IEtheriumArmor) {
            cir.setReturnValue(EnigmaticClient.resolveEtheriumArmorTexture(slot));
        } else if (armor instanceof ItemElytra) {
            cir.setReturnValue(EnigmaticClient.UNSEEN_ARMOR_TEX);
        }
    }
}
