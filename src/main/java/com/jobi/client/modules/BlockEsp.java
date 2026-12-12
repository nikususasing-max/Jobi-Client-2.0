package com.jobi.client.modules;

import net.minecraft.world.level.block.Blocks;

/** Farm and builder blocks. Redstone parts live in Redstone ESP, rare blocks in Valuable ESP. */
public class BlockEsp extends BlockGroupEsp {
    public BlockEsp() {
        super("Block ESP", "Farm blocks: crops, farmland, cane, melons, composters, portals, TNT and more.");

        add("TNT", true, 0xFFFF2020, Blocks.TNT);
        add("Nether portals", true, 0xFFA040FF, Blocks.NETHER_PORTAL);
        add("End portal frames", true, 0xFF40FFA0, Blocks.END_PORTAL_FRAME);
        add("Slime / honey blocks", true, 0xFF90E060, Blocks.SLIME_BLOCK, Blocks.HONEY_BLOCK);
        add("Composters / cauldrons", false, 0xFF8060A0, Blocks.COMPOSTER, Blocks.CAULDRON,
                Blocks.WATER_CAULDRON, Blocks.LAVA_CAULDRON, Blocks.POWDER_SNOW_CAULDRON);
        add("Scaffolding", false, 0xFFE0C070, Blocks.SCAFFOLDING);
        add("Farmland", false, 0xFF9A6B3A, Blocks.FARMLAND);
        add("Crops (wheat, carrots, potatoes, beets, nether wart)", false, 0xFF60C060,
                Blocks.WHEAT, Blocks.CARROTS, Blocks.POTATOES, Blocks.BEETROOTS, Blocks.NETHER_WART);
        add("Sugar cane / bamboo / cactus / kelp", false, 0xFF40D080,
                Blocks.SUGAR_CANE, Blocks.BAMBOO, Blocks.CACTUS, Blocks.KELP, Blocks.KELP_PLANT);
        add("Melons / pumpkins", false, 0xFFE08040, Blocks.MELON, Blocks.PUMPKIN);
        add("Torches / lanterns", false, 0xFFFFE090, Blocks.TORCH, Blocks.WALL_TORCH, Blocks.SOUL_TORCH,
                Blocks.SOUL_WALL_TORCH, Blocks.LANTERN, Blocks.SOUL_LANTERN);
        add("Beehives / bee nests", false, 0xFFF0C030, Blocks.BEEHIVE, Blocks.BEE_NEST);
        add("Water / lava sources", false, 0xFF4080FF, Blocks.WATER, Blocks.LAVA);
    }
}
