package com.jobi.client.modules;

import net.minecraft.world.level.block.Blocks;

/** Everything used for redstone contraptions, grouped so each kind can be toggled. */
public class RedstoneEsp extends BlockGroupEsp {
    public RedstoneEsp() {
        super("Redstone ESP", "Rails, dispensers, droppers, hoppers, observers, pistons, comparators and more.");

        add("Rails (powered, detector, activator)", true, 0xFFD0A060,
                Blocks.POWERED_RAIL, Blocks.DETECTOR_RAIL, Blocks.ACTIVATOR_RAIL);
        add("Plain rails", false, 0xFF907050, Blocks.RAIL);
        add("Dispensers", true, 0xFFE08030, Blocks.DISPENSER);
        add("Droppers", true, 0xFFC0A050, Blocks.DROPPER);
        add("Hoppers", true, 0xFF9090A0, Blocks.HOPPER);
        add("Observers", true, 0xFFFF8040, Blocks.OBSERVER);
        add("Pistons", true, 0xFF70FF70, Blocks.PISTON, Blocks.STICKY_PISTON, Blocks.PISTON_HEAD);
        add("Repeaters / comparators", true, 0xFFC04040, Blocks.REPEATER, Blocks.COMPARATOR);
        add("Redstone blocks", true, 0xFFE03030, Blocks.REDSTONE_BLOCK);
        add("Redstone torches", false, 0xFFFF5050, Blocks.REDSTONE_TORCH, Blocks.REDSTONE_WALL_TORCH);
        add("Redstone dust", false, 0xFFB02020, Blocks.REDSTONE_WIRE);
        add("Redstone lamps", false, 0xFFFFE070, Blocks.REDSTONE_LAMP);
        add("Levers", false, 0xFFB0B0B0, Blocks.LEVER);
        add("Buttons", false, 0xFFA0A0A0, Blocks.STONE_BUTTON, Blocks.POLISHED_BLACKSTONE_BUTTON,
                Blocks.OAK_BUTTON, Blocks.SPRUCE_BUTTON, Blocks.BIRCH_BUTTON, Blocks.JUNGLE_BUTTON,
                Blocks.ACACIA_BUTTON, Blocks.DARK_OAK_BUTTON, Blocks.CHERRY_BUTTON, Blocks.MANGROVE_BUTTON,
                Blocks.BAMBOO_BUTTON, Blocks.CRIMSON_BUTTON, Blocks.WARPED_BUTTON);
        add("Pressure plates", false, 0xFF909090, Blocks.STONE_PRESSURE_PLATE,
                Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE, Blocks.OAK_PRESSURE_PLATE,
                Blocks.SPRUCE_PRESSURE_PLATE, Blocks.BIRCH_PRESSURE_PLATE, Blocks.JUNGLE_PRESSURE_PLATE,
                Blocks.ACACIA_PRESSURE_PLATE, Blocks.DARK_OAK_PRESSURE_PLATE, Blocks.CHERRY_PRESSURE_PLATE,
                Blocks.MANGROVE_PRESSURE_PLATE, Blocks.BAMBOO_PRESSURE_PLATE, Blocks.CRIMSON_PRESSURE_PLATE,
                Blocks.WARPED_PRESSURE_PLATE, Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE,
                Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
        add("Tripwire hooks / string", false, 0xFFE0E0E0, Blocks.TRIPWIRE_HOOK, Blocks.TRIPWIRE);
        add("Target blocks", false, 0xFFFF6060, Blocks.TARGET);
        add("Note blocks / jukeboxes", false, 0xFFB07040, Blocks.NOTE_BLOCK, Blocks.JUKEBOX);
        add("Daylight detectors / lightning rods", false, 0xFFE0E070,
                Blocks.DAYLIGHT_DETECTOR, Blocks.LIGHTNING_ROD);
        add("Sculk sensors", false, 0xFF2090A0, Blocks.SCULK_SENSOR, Blocks.CALIBRATED_SCULK_SENSOR,
                Blocks.SCULK_SHRIEKER);
        add("Crafters", false, 0xFFC0C0FF, Blocks.CRAFTER);
        add("Command blocks", true, 0xFFFF40FF, Blocks.COMMAND_BLOCK, Blocks.CHAIN_COMMAND_BLOCK,
                Blocks.REPEATING_COMMAND_BLOCK);
        add("Slime / honey blocks", false, 0xFF90E060, Blocks.SLIME_BLOCK, Blocks.HONEY_BLOCK);
        add("TNT", false, 0xFFFF2020, Blocks.TNT);
        add("Iron doors / trapdoors", false, 0xFFD8D8D8, Blocks.IRON_DOOR, Blocks.IRON_TRAPDOOR);
    }
}
