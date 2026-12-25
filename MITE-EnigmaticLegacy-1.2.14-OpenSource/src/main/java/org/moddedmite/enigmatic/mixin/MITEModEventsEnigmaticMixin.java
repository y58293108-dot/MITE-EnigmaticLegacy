package org.moddedmite.enigmatic.mixin;

import baubles.common.container.InventoryBaubles;
import baubles.common.event.MITEModEvents;
import baubles.common.lib.PlayerHandler;
import net.minecraft.EntityPlayer;
import org.moddedmite.enigmatic.BaublesBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MITEModEvents.class, remap = false)
public abstract class MITEModEventsEnigmaticMixin {
    /** Baubles 1.1.3 syncBaubles only loops 0..11; also sync expanded Enigmatic slots 12..17 on world load/login! */
    @Inject(method = "syncBaubles(Lnet/minecraft/EntityPlayer;)V", at = @At("TAIL"), require = 0)
    private static void enigmatic$syncExpandedBaubleSlots(EntityPlayer player, CallbackInfo ci) {
        if (player == null) return;
        InventoryBaubles inv = PlayerHandler.getPlayerBaubles(player);
        if (inv != null) {
            int sz = Math.min(BaublesBridge.TOTAL_BAUBLE_SLOTS, inv.getSizeInventory());
            for (int i = 12; i < sz; i++) {
                inv.syncSlotToClients(i);
            }
        }
    }
}
