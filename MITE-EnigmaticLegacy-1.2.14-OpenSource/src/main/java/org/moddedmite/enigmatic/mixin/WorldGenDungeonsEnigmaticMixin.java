package org.moddedmite.enigmatic.mixin;

import net.minecraft.World;
import net.minecraft.WorldGenDungeons;
import org.moddedmite.enigmatic.EnigmaticLootHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(WorldGenDungeons.class)
public abstract class WorldGenDungeonsEnigmaticMixin {
    @Inject(method = "generate(Lnet/minecraft/World;Ljava/util/Random;III)Z", at = @At("HEAD"))
    private void enigmatic$pushDungeon(World w, Random r, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        EnigmaticLootHandler.pushSource("dungeon");
    }

    @Inject(method = "generate(Lnet/minecraft/World;Ljava/util/Random;III)Z", at = @At("RETURN"))
    private void enigmatic$popDungeon(World w, Random r, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        EnigmaticLootHandler.clearSource();
    }
}
