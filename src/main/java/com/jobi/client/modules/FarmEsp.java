package com.jobi.client.modules;

import net.minecraft.world.level.block.Blocks;

/** Farms and hives, a good sign that someone lives nearby. */
public class FarmEsp extends BlockGroupEsp {
    public FarmEsp() {
        super("Farm ESP", "Crops, melons, pumpkins, cane, nether wart, hives and composters.");
        add("Crops", true, 0xFF70D040, Blocks.WHEAT, Blocks.CARROTS, Blocks.POTATOES, Blocks.BEETROOTS);
        add("Nether wart", true, 0xFFC03050, Blocks.NETHER_WART);
        add("Melon / pumpkin", false, 0xFFE0A030, Blocks.MELON, Blocks.PUMPKIN);
        add("Sugar cane", false, 0xFF90E070, Blocks.SUGAR_CANE);
        add("Bee nests / hives", true, 0xFFFFE040, Blocks.BEE_NEST, Blocks.BEEHIVE);
        add("Composter / hay", false, 0xFFB09050, Blocks.COMPOSTER, Blocks.HAY_BLOCK);
    }
}
