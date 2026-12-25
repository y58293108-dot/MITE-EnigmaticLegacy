package org.moddedmite.enigmatic.mixin;

import net.minecraft.Block;
import net.minecraft.ChunkProviderGenerate;
import net.minecraft.IChunkProvider;
import net.minecraft.World;
import org.moddedmite.enigmatic.EnigmaticItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(ChunkProviderGenerate.class)
public abstract class ChunkProviderGenerateEnigmaticMixin {
    @Shadow private Random rand;
    @Shadow private World worldObj;

    @Inject(method = "populate(Lnet/minecraft/IChunkProvider;II)V", at = @At("TAIL"))
    private void enigmatic$populateEtheriumOverworld(IChunkProvider provider, int chunkX, int chunkZ, CallbackInfo ci) {
        if (worldObj == null || rand == null || EnigmaticItems.etheriumOre == null) return;
        if (rand.nextInt(3) == 0) {
            int bx = chunkX * 16 + rand.nextInt(14) + 1;
            int by = 4 + rand.nextInt(12);
            int bz = chunkZ * 16 + rand.nextInt(14) + 1;
            for (int i = 0; i < 3; i++) {
                int x = bx + rand.nextInt(2);
                int y = by + rand.nextInt(2);
                int z = bz + rand.nextInt(2);
                if (worldObj.getBlockId(x, y, z) == Block.stone.blockID) {
                    worldObj.setBlock(x, y, z, EnigmaticItems.etheriumOre.blockID, 0, 2);
                }
            }
        }
    }
}
