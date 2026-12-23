package org.moddedmite.enigmatic.mixin;

import net.minecraft.ComponentNetherBridgeCorridor2;
import net.minecraft.StructureBoundingBox;
import net.minecraft.World;
import org.moddedmite.enigmatic.EnigmaticLootHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(ComponentNetherBridgeCorridor2.class)
public abstract class ComponentNetherBridgeCorridor2EnigmaticMixin {
    @Inject(method = "addComponentParts(Lnet/minecraft/World;Ljava/util/Random;Lnet/minecraft/StructureBoundingBox;)Z", at = @At("HEAD"))
    private void enigmatic$push(World w, Random r, StructureBoundingBox bb, CallbackInfoReturnable<Boolean> cir) {
        EnigmaticLootHandler.pushSource("nether_fortress");
    }

    @Inject(method = "addComponentParts(Lnet/minecraft/World;Ljava/util/Random;Lnet/minecraft/StructureBoundingBox;)Z", at = @At("RETURN"))
    private void enigmatic$pop(World w, Random r, StructureBoundingBox bb, CallbackInfoReturnable<Boolean> cir) {
        EnigmaticLootHandler.clearSource();
    }
}
