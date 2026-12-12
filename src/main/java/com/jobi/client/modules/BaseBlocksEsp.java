package com.jobi.client.modules;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

/** Blocks players place when they build: doors, glass, workstations, banners, candles. */
public class BaseBlocksEsp extends BlockGroupEsp {
    public BaseBlocksEsp() {
        super("Base Blocks ESP", "Doors, trapdoors, gates, glass, workstations, banners and other player builds.");

        add("Doors", true, 0xFFC09060, tag(BlockTags.DOORS));
        add("Trapdoors", false, 0xFFB08050, tag(BlockTags.TRAPDOORS));
        add("Fence gates", false, 0xFFA07040, tag(BlockTags.FENCE_GATES));
        add("Crafting / smithing / loom tables", true, 0xFFD0A050, Blocks.CRAFTING_TABLE,
                Blocks.SMITHING_TABLE, Blocks.LOOM, Blocks.CARTOGRAPHY_TABLE, Blocks.FLETCHING_TABLE,
                Blocks.STONECUTTER);
        add("Glass", false, 0xFFA0E0F0, Blocks.GLASS, Blocks.TINTED_GLASS);
        add("Obsidian", false, 0xFF5020A0, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN);
        add("Banners", false, 0xFFFF70A0, tag(BlockTags.BANNERS));
        add("Candles", false, 0xFFFFE0A0, tag(BlockTags.CANDLES));
        add("Beds", false, 0xFFFF6060, tag(BlockTags.BEDS));
        add("Ladders", false, 0xFFB0B0B0, Blocks.LADDER);
        add("Bells / lecterns / brewing stands", false, 0xFFE0D070, Blocks.BELL, Blocks.LECTERN,
                Blocks.BREWING_STAND);
        add("Carved pumpkins / jack o'lanterns", false, 0xFFFF9020, Blocks.CARVED_PUMPKIN,
                Blocks.JACK_O_LANTERN);
        add("Campfires", false, 0xFFFF7030, Blocks.CAMPFIRE, Blocks.SOUL_CAMPFIRE);
    }
}
