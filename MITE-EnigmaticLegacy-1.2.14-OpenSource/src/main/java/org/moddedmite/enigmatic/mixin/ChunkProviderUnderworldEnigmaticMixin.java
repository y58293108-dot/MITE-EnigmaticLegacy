package org.moddedmite.enigmatic.mixin;

import net.minecraft.Block;
import net.minecraft.ChunkProviderUnderworld;
import net.minecraft.IChunkProvider;
import net.minecraft.World;
import org.moddedmite.enigmatic.EnigmaticItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(ChunkProviderUnderworld.class)
public abstract class ChunkProviderUnderworldEnigmaticMixin {
    @Shadow private Random hellRNG;
    @Shadow private World worldObj;

    @Inject(method = "populate(Lnet/minecraft/IChunkProvider;II)V", at = @At("TAIL"))
    private void enigmatic$populateEtheriumUnderworld(IChunkProvider provider, int chunkX, int chunkZ, CallbackInfo ci) {
        if (worldObj == null || hellRNG == null || EnigmaticItems.etheriumOre == null) return;
        for (int v = 0; v < 2; v++) {
            int bx = chunkX * 16 + hellRNG.nextInt(14) + 1;
            int by = 8 + hellRNG.nextInt(110);
            int bz = chunkZ * 16 + hellRNG.nextInt(14) + 1;
            for (int i = 0; i < 4; i++) {
                int x = bx + hellRNG.nextInt(2);
                int y = by + hellRNG.nextInt(2);
                int z = bz + hellRNG.nextInt(2);
                if (worldObj.getBlockId(x, y, z) == Block.stone.blockID) {
                    worldObj.setBlock(x, y, z, EnigmaticItems.etheriumOre.blockID, 0, 2);
                }
            }
        }
    }
}
