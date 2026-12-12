package com.jobi.client.modules;

import net.minecraft.world.level.block.Blocks;

/** Rare and valuable blocks: netherite, ancient debris, gilded blackstone, heavy cores, ore blocks, ores. */
public class ValuableEsp extends BlockGroupEsp {
    public ValuableEsp() {
        super("Valuable ESP", "Netherite blocks, ancient debris, gilded blackstone, heavy cores, ores and more.");

        add("Netherite blocks", true, 0xFF4A3B3B, Blocks.NETHERITE_BLOCK);
        add("Ancient debris", true, 0xFFB05A2A, Blocks.ANCIENT_DEBRIS);
        add("Gilded blackstone", true, 0xFFFFC933, Blocks.GILDED_BLACKSTONE);
        add("Heavy core", true, 0xFF30D0E0, Blocks.HEAVY_CORE);
        add("Diamond blocks", true, 0xFF40E0E0, Blocks.DIAMOND_BLOCK);
        add("Emerald blocks", true, 0xFF30E060, Blocks.EMERALD_BLOCK);
        add("Gold blocks", true, 0xFFFFD700, Blocks.GOLD_BLOCK, Blocks.RAW_GOLD_BLOCK);
        add("Iron / copper / lapis / redstone blocks", false, 0xFFD8D8D8, Blocks.IRON_BLOCK,
                Blocks.RAW_IRON_BLOCK, Blocks.COPPER_BLOCK, Blocks.RAW_COPPER_BLOCK, Blocks.LAPIS_BLOCK);
        add("Beacons / conduits", true, 0xFF90F0FF, Blocks.BEACON, Blocks.CONDUIT);
        add("Dragon egg", true, 0xFFC040FF, Blocks.DRAGON_EGG);
        add("Enchanting tables / anvils", false, 0xFFA070E0, Blocks.ENCHANTING_TABLE, Blocks.ANVIL,
                Blocks.CHIPPED_ANVIL, Blocks.DAMAGED_ANVIL, Blocks.GRINDSTONE, Blocks.SMITHING_TABLE);
        add("Respawn anchors / lodestones", false, 0xFF8030C0, Blocks.RESPAWN_ANCHOR, Blocks.LODESTONE);
        add("Reinforced deepslate / vaults", true, 0xFF506070, Blocks.REINFORCED_DEEPSLATE, Blocks.VAULT);
        add("Crying obsidian", false, 0xFF6030A0, Blocks.CRYING_OBSIDIAN);
        add("Budding amethyst", false, 0xFFB080F0, Blocks.BUDDING_AMETHYST);
        add("Sculk catalysts", false, 0xFF30A0A0, Blocks.SCULK_CATALYST);
        add("Diamond ore", false, 0xFF40E0E0, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE);
        add("Emerald ore", false, 0xFF30E060, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE);
        add("Gold ore", false, 0xFFFFD700, Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE,
                Blocks.NETHER_GOLD_ORE);
        add("Iron / copper / coal ore", false, 0xFFC0A080, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,
                Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE, Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE);
        add("Lapis / redstone ore", false, 0xFF4060E0, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE,
                Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE);
        add("Nether quartz ore", false, 0xFFF0F0F0, Blocks.NETHER_QUARTZ_ORE);
    }
}
