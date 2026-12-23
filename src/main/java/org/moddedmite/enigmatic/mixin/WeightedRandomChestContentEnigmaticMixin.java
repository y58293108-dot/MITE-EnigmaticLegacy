package org.moddedmite.enigmatic.mixin;

import net.minecraft.IInventory;
import net.minecraft.WeightedRandomChestContent;
import net.minecraft.World;
import org.moddedmite.enigmatic.EnigmaticLootHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(WeightedRandomChestContent.class)
public abstract class WeightedRandomChestContentEnigmaticMixin {
    @Inject(
        method = "generateChestContents(Lnet/minecraft/World;ILjava/util/Random;[Lnet/minecraft/WeightedRandomChestContent;Lnet/minecraft/IInventory;I[F)V",
        at = @At("RETURN")
    )
    private static void enigmatic$afterGenerateChestContents(
            World world, int meta, Random rand, WeightedRandomChestContent[] contents,
            IInventory inv, int count, float[] weights, CallbackInfo ci) {
        EnigmaticLootHandler.onChestGenerated(rand, inv);
    }
}
