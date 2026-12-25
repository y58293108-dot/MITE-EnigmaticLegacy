package org.moddedmite.enigmatic.mixin;

import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemInWorldManager;
import net.minecraft.ItemStack;
import net.minecraft.ServerPlayer;
import net.minecraft.World;
import org.moddedmite.enigmatic.EnigmaticCore;
import org.moddedmite.enigmatic.EnigmaticItems;
import org.moddedmite.enigmatic.ItemEtheriumTools;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemInWorldManager.class)
public abstract class ItemInWorldManagerEnigmaticMixin {
    @Shadow public World theWorld;
    @Shadow public ServerPlayer thisPlayerMP;
    @Shadow public abstract boolean tryHarvestBlock(int x, int y, int z);

    @Inject(method = "tryHarvestBlock(III)Z", at = @At("RETURN"))
    private void enigmatic$afterHarvestBlock(int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() || EnigmaticCore.IN_AOE_HARVEST.get()) return;
        if (thisPlayerMP == null || theWorld == null || thisPlayerMP.isSneaking()) return;
        ItemStack held = thisPlayerMP.getHeldItemStack();
        if (held == null) return;
        Item it = held.getItem();
        boolean isAoeTool = it == EnigmaticItems.astralBreaker
                || it == EnigmaticItems.etheriumPickaxe
                || it == EnigmaticItems.etheriumAxe
                || it == EnigmaticItems.etheriumShovel
                || it == EnigmaticItems.etheriumScythe;
        if (!isAoeTool || !ItemEtheriumTools.isAoeEnabled(held)) return;

        EnigmaticCore.IN_AOE_HARVEST.set(Boolean.TRUE);
        try {
            float pitch = thisPlayerMP.rotationPitch;
            boolean flatHorizontal = Math.abs(pitch) > 52.0F;
            float yaw = thisPlayerMP.rotationYaw;
            boolean nsPlane = Math.abs(Math.cos(yaw * Math.PI / 180.0D)) >= Math.abs(Math.sin(yaw * Math.PI / 180.0D));

            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    if (a == 0 && b == 0) continue;
                    int tx = x, ty = y, tz = z;
                    if (flatHorizontal) {
                        tx = x + a; tz = z + b;
                    } else if (nsPlane) {
                        tx = x + a; ty = y + b;
                    } else {
                        tz = z + a; ty = y + b;
                    }
                    int bid = theWorld.getBlockId(tx, ty, tz);
                    if (bid <= 0) continue;
                    Block blk = Block.blocksList[bid];
                    if (blk == null || blk == Block.bedrock || blk.getBlockHardness(theWorld.getBlockMetadata(tx, ty, tz)) < 0.0F) continue;
                    if (it.isEffectiveAgainstBlock(blk, theWorld.getBlockMetadata(tx, ty, tz))) {
                        this.tryHarvestBlock(tx, ty, tz);
                    }
                }
            }
        } finally {
            EnigmaticCore.IN_AOE_HARVEST.set(Boolean.FALSE);
        }
    }
}
