package com.jobi.client.modules;

import net.minecraft.world.level.block.Blocks;

/** Landmarks for fortresses, bastions and nether biomes. */
public class NetherEsp extends BlockGroupEsp {
    public NetherEsp() {
        super("Nether ESP", "Fortress and bastion blocks, glowstone, soul sand, fungus and nylium.");

        add("Nether bricks (fortress)", true, 0xFF903030, Blocks.NETHER_BRICKS, Blocks.RED_NETHER_BRICKS,
                Blocks.NETHER_BRICK_FENCE, Blocks.CHISELED_NETHER_BRICKS);
        add("Blackstone (bastion)", true, 0xFF404048, Blocks.BLACKSTONE, Blocks.POLISHED_BLACKSTONE_BRICKS,
                Blocks.CHISELED_POLISHED_BLACKSTONE);
        add("Gilded blackstone", true, 0xFFFFC933, Blocks.GILDED_BLACKSTONE);
        add("Glowstone / shroomlight", false, 0xFFFFE070, Blocks.GLOWSTONE, Blocks.SHROOMLIGHT);
        add("Soul sand / soul soil", false, 0xFF7A6050, Blocks.SOUL_SAND, Blocks.SOUL_SOIL);
        add("Nylium", false, 0xFF30A080, Blocks.CRIMSON_NYLIUM, Blocks.WARPED_NYLIUM);
        add("Wart blocks", false, 0xFFC03050, Blocks.NETHER_WART_BLOCK, Blocks.WARPED_WART_BLOCK);
        add("Basalt", false, 0xFF606060, Blocks.BASALT, Blocks.SMOOTH_BASALT);
        add("Nether quartz ore", false, 0xFFF0F0F0, Blocks.NETHER_QUARTZ_ORE);
        add("Ancient debris", true, 0xFFB05A2A, Blocks.ANCIENT_DEBRIS);
    }
}
