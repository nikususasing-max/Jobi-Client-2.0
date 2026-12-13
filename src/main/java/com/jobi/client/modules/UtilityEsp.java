package com.jobi.client.modules;

import net.minecraft.world.level.block.Blocks;

/** Workstations and utility blocks, handy for spotting bases. */
public class UtilityEsp extends BlockGroupEsp {
    public UtilityEsp() {
        super("Utility ESP", "Furnaces, crafting, enchanting, anvils, brewing, beacons and more.");
        add("Furnaces", true, 0xFFB0B0B0, Blocks.FURNACE, Blocks.BLAST_FURNACE, Blocks.SMOKER);
        add("Crafting / smithing", false, 0xFFC08040, Blocks.CRAFTING_TABLE, Blocks.SMITHING_TABLE,
                Blocks.LOOM, Blocks.CARTOGRAPHY_TABLE, Blocks.FLETCHING_TABLE, Blocks.STONECUTTER);
        add("Enchanting table", true, 0xFF5060FF, Blocks.ENCHANTING_TABLE);
        add("Anvils / grindstone", false, 0xFF707080, Blocks.ANVIL, Blocks.CHIPPED_ANVIL,
                Blocks.DAMAGED_ANVIL, Blocks.GRINDSTONE);
        add("Brewing stand", true, 0xFFFFD060, Blocks.BREWING_STAND);
        add("Beacon", true, 0xFF60FFFF, Blocks.BEACON);
        add("Jukebox / lectern / bell", false, 0xFFE070A0, Blocks.JUKEBOX, Blocks.LECTERN, Blocks.BELL);
    }
}
