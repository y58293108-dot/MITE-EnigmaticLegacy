package org.moddedmite.enigmatic.mixin;

import net.minecraft.ComponentMineshaftCorridor;
import net.minecraft.StructureBoundingBox;
import net.minecraft.WeightedRandomChestContent;
import net.minecraft.World;
import org.moddedmite.enigmatic.EnigmaticLootHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(ComponentMineshaftCorridor.class)
public abstract class ComponentMineshaftCorridorEnigmaticMixin {
    @Inject(
        method = "generateStructureChestContents(Lnet/minecraft/World;Lnet/minecraft/StructureBoundingBox;Ljava/util/Random;IIII[Lnet/minecraft/WeightedRandomChestContent;I)Z",
        at = @At("HEAD")
    )
    private void enigmatic$pushMineshaft(World w, StructureBoundingBox bb, Random r, int x, int y, int z, int side,
                                         WeightedRandomChestContent[] c, int count, CallbackInfoReturnable<Boolean> cir) {
        EnigmaticLootHandler.pushSource("mineshaft");
    }

    @Inject(
        method = "generateStructureChestContents(Lnet/minecraft/World;Lnet/minecraft/StructureBoundingBox;Ljava/util/Random;IIII[Lnet/minecraft/WeightedRandomChestContent;I)Z",
        at = @At("RETURN")
    )
    private void enigmatic$popMineshaft(World w, StructureBoundingBox bb, Random r, int x, int y, int z, int side,
                                        WeightedRandomChestContent[] c, int count, CallbackInfoReturnable<Boolean> cir) {
        EnigmaticLootHandler.clearSource();
    }
}
