package org.moddedmite.enigmatic.mixin;

import net.minecraft.Container;
import net.minecraft.CraftingResult;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Slot;
import net.minecraft.SlotCrafting;
import org.moddedmite.enigmatic.EnigmaticCore;
import org.moddedmite.enigmatic.EnigmaticRecipes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SlotCrafting.class, priority = 2000)
public abstract class SlotCraftingEnigmaticMixin extends Slot {
    @Shadow @Final private IInventory craftMatrix;
    @Shadow public CraftingResult crafting_result;

    protected SlotCraftingEnigmaticMixin(IInventory inv, int idx, int x, int y) {
        super(inv, idx, x, y);
    }

    @Inject(method = "canPlayerCraftItem(Lnet/minecraft/EntityPlayer;)Z", at = @At("HEAD"))
    private void enigmatic$unblockWorkbenchTierPrevention(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (this.crafting_result != null && EnigmaticRecipes.isEnigmaticResult(this.crafting_result)) {
            Container c = this.getContainer();
            if (c != null && c.crafting_result_shown_but_prevented) {
                c.crafting_result_shown_but_prevented = false;
            }
        }
    }

    @Inject(method = "canPlayerCraftItem(Lnet/minecraft/EntityPlayer;)Z", at = @At("RETURN"), cancellable = true)
    private void enigmatic$allowDamagedInputsForEnigmaticCrafts(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && player != null && !player.isUpperBodyInWeb()
                && this.getStack() != null && this.crafting_result != null
                && EnigmaticRecipes.isEnigmaticResult(this.crafting_result)) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method = "onPickupFromSlot(Lnet/minecraft/EntityPlayer;Lnet/minecraft/ItemStack;)V", at = @At("HEAD"))
    private void enigmatic$returnStrippedGearOnTranspose(EntityPlayer player, ItemStack pickedStack, CallbackInfo ci) {
        if (player == null || craftMatrix == null || crafting_result == null) return;
        if (crafting_result.recipe instanceof EnigmaticRecipes.DynamicEnigmaticRecipe) {
            EnigmaticRecipes.DynamicEnigmaticRecipe dyn = (EnigmaticRecipes.DynamicEnigmaticRecipe) crafting_result.recipe;
            if (dyn.mode == 2) {
                for (int i = 0; i < craftMatrix.getSizeInventory(); i++) {
                    ItemStack s = craftMatrix.getStackInSlot(i);
                    if (s != null && s.itemID != Item.enchantedBook.itemID && s.isItemEnchanted()) {
                        ItemStack stripped = s.copy();
                        stripped.stackSize = 1;
                        EnigmaticCore.extractOneEnchantmentInPlace(stripped);
                        player.inventory.addItemStackToInventoryOrDropIt(stripped);
                        break;
                    }
                }
            }
        }
    }
}
