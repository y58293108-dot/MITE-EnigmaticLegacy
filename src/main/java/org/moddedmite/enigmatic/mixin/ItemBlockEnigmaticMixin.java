package org.moddedmite.enigmatic.mixin;

import net.minecraft.Block;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemBlock;
import net.minecraft.ItemStack;
import net.minecraft.Slot;
import org.moddedmite.enigmatic.BlockEnigmatic;
import org.moddedmite.enigmatic.EnigmaticTooltipHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ItemBlock.class)
public abstract class ItemBlockEnigmaticMixin {
    @Shadow public abstract Block getBlock();

    @Inject(method = "addInformation(Lnet/minecraft/ItemStack;Lnet/minecraft/EntityPlayer;Ljava/util/List;ZLnet/minecraft/Slot;)V", at = @At("TAIL"))
    @SuppressWarnings("rawtypes")
    private void enigmatic$onBlockItemInfo(ItemStack stack, EntityPlayer player, List info, boolean advanced, Slot slot, CallbackInfo ci) {
        Block b = this.getBlock();
        if (b instanceof BlockEnigmatic) {
            EnigmaticTooltipHelper.appendBlockTooltip(((BlockEnigmatic) b).blockKey, stack, player, info, advanced);
        }
    }
}
