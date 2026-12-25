package org.moddedmite.enigmatic;

import net.minecraft.Block;
import net.minecraft.BlockConstants;
import net.minecraft.Material;

public class BlockEnigmatic extends Block {
    public final String blockKey;

    public BlockEnigmatic(int id, Material mat, String key, float hardness, float resistance, float light) {
        super(id, mat, new BlockConstants());
        this.blockKey = key;
        this.setMaxStackSize(4);
        this.setHardness(hardness);
        this.setResistance(resistance);
        if (light > 0.0F) {
            this.setLightValue(light);
        }
        this.setTextureName("enigmaticlegacy:" + key);
        this.setCreativeTab(EnigmaticItems.TAB);
    }
}
