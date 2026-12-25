package org.moddedmite.enigmatic.mixin;

import net.minecraft.ComponentScatteredFeatureJunglePyramid;
import net.minecraft.StructureBoundingBox;
import net.minecraft.World;
import org.moddedmite.enigmatic.EnigmaticLootHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(ComponentScatteredFeatureJunglePyramid.class)
public abstract class ComponentScatteredFeatureJunglePyramidEnigmaticMixin {
    @Inject(method = "addComponentParts(Lnet/minecraft/World;Ljava/util/Random;Lnet/minecraft/StructureBoundingBox;)Z", at = @At("HEAD"))
    private void enigmatic$push(World w, Random r, StructureBoundingBox bb, CallbackInfoReturnable<Boolean> cir) {
        EnigmaticLootHandler.pushSource("jungle_temple");
    }

    @Inject(method = "addComponentParts(Lnet/minecraft/World;Ljava/util/Random;Lnet/minecraft/StructureBoundingBox;)Z", at = @At("RETURN"))
    private void enigmatic$pop(World w, Random r, StructureBoundingBox bb, CallbackInfoReturnable<Boolean> cir) {
        EnigmaticLootHandler.clearSource();
    }
}
