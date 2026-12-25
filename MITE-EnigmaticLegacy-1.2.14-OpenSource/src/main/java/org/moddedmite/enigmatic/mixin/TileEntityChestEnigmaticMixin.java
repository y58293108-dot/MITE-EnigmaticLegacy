package org.moddedmite.enigmatic.mixin;

import net.minecraft.NBTTagCompound;
import net.minecraft.TileEntityChest;
import org.moddedmite.enigmatic.ILootChestTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TileEntityChest.class)
public abstract class TileEntityChestEnigmaticMixin implements ILootChestTag {
    @Unique private boolean enigmatic$lootChest = false;

    @Override
    public boolean enigmatic$isLootChest() {
        return this.enigmatic$lootChest;
    }

    @Override
    public void enigmatic$setLootChest(boolean flag) {
        this.enigmatic$lootChest = flag;
    }

    @Inject(method = "readFromNBT(Lnet/minecraft/NBTTagCompound;)V", at = @At("RETURN"))
    private void enigmatic$readLootTag(NBTTagCompound tag, CallbackInfo ci) {
        this.enigmatic$lootChest = tag.getBoolean("EnigmaticLootChest");
    }

    @Inject(method = "writeToNBT(Lnet/minecraft/NBTTagCompound;)V", at = @At("RETURN"))
    private void enigmatic$writeLootTag(NBTTagCompound tag, CallbackInfo ci) {
        if (this.enigmatic$lootChest) {
            tag.setBoolean("EnigmaticLootChest", true);
        }
    }
}
