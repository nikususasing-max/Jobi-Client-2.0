package com.jobi.client.modules;

import net.minecraft.world.level.block.Blocks;

/** Blocks that give away structures, dungeons and buried loot. */
public class StructureEsp extends BlockGroupEsp {
    public StructureEsp() {
        super("Structure ESP", "Suspicious sand, dungeons, strongholds, end cities, monuments, ancient cities.");

        add("Suspicious sand / gravel (buried loot)", true, 0xFFE0C070,
                Blocks.SUSPICIOUS_SAND, Blocks.SUSPICIOUS_GRAVEL);
        add("Mossy cobblestone / bricks (dungeons, ruins)", true, 0xFF60A060,
                Blocks.MOSSY_COBBLESTONE, Blocks.MOSSY_STONE_BRICKS);
        add("Bookshelves (strongholds, libraries)", false, 0xFFA07040,
                Blocks.BOOKSHELF, Blocks.CHISELED_BOOKSHELF);
        add("Purpur / end rods (end cities)", true, 0xFFD090E0,
                Blocks.PURPUR_BLOCK, Blocks.PURPUR_PILLAR, Blocks.END_ROD);
        add("Prismarine / sea lanterns (monuments)", true, 0xFF40C0B0,
                Blocks.PRISMARINE_BRICKS, Blocks.DARK_PRISMARINE, Blocks.SEA_LANTERN);
        add("Nether bricks (fortresses)", false, 0xFF903030,
                Blocks.NETHER_BRICKS, Blocks.NETHER_BRICK_FENCE, Blocks.CHISELED_NETHER_BRICKS);
        add("Sculk (ancient cities)", true, 0xFF2090A0, Blocks.SCULK, Blocks.SCULK_VEIN,
                Blocks.SCULK_SHRIEKER, Blocks.SCULK_SENSOR, Blocks.SCULK_CATALYST);
        add("Trial chambers (spawners, vaults)", true, 0xFFE0A030, Blocks.TRIAL_SPAWNER, Blocks.VAULT);
        add("Creaking heart", true, 0xFFB06030, Blocks.CREAKING_HEART);
        add("End portal / gateway", true, 0xFF40FFA0, Blocks.END_PORTAL, Blocks.END_GATEWAY,
                Blocks.END_PORTAL_FRAME);
        add("Cobwebs (mineshafts)", false, 0xFFE0E0E0, Blocks.COBWEB);
        add("Magma / fire / powder snow", false, 0xFFFF8020, Blocks.MAGMA_BLOCK, Blocks.FIRE,
                Blocks.SOUL_FIRE, Blocks.POWDER_SNOW);
        add("Amethyst clusters (geodes)", false, 0xFFB080F0, Blocks.AMETHYST_CLUSTER, Blocks.BUDDING_AMETHYST);
    }
}
