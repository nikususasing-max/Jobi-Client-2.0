package com.jobi.client.modules;

import net.minecraft.world.level.block.Blocks;

/** Natural finds: amethyst, beehives, dripstone, kelp, vines, berries, glow lichen and more. */
public class NatureEsp extends BlockGroupEsp {
    public NatureEsp() {
        super("Nature ESP", "Amethyst, beehives, dripstone, kelp, vines, sweet berries, mushrooms and ice.");

        add("Amethyst", true, 0xFFB080F0, Blocks.AMETHYST_BLOCK, Blocks.AMETHYST_CLUSTER,
                Blocks.LARGE_AMETHYST_BUD, Blocks.MEDIUM_AMETHYST_BUD, Blocks.SMALL_AMETHYST_BUD,
                Blocks.BUDDING_AMETHYST);
        add("Beehives / bee nests", true, 0xFFF0C030, Blocks.BEEHIVE, Blocks.BEE_NEST);
        add("Dripstone", false, 0xFFA08060, Blocks.DRIPSTONE_BLOCK, Blocks.POINTED_DRIPSTONE);
        add("Kelp / sea grass", false, 0xFF30A060, Blocks.KELP, Blocks.KELP_PLANT, Blocks.SEAGRASS,
                Blocks.TALL_SEAGRASS);
        add("Vines / glow lichen", false, 0xFF50B050, Blocks.VINE, Blocks.GLOW_LICHEN, Blocks.CAVE_VINES,
                Blocks.CAVE_VINES_PLANT);
        add("Sweet berry bushes", false, 0xFFE04060, Blocks.SWEET_BERRY_BUSH);
        add("Mushrooms", false, 0xFFD06040, Blocks.RED_MUSHROOM, Blocks.BROWN_MUSHROOM,
                Blocks.RED_MUSHROOM_BLOCK, Blocks.BROWN_MUSHROOM_BLOCK, Blocks.MUSHROOM_STEM);
        add("Ice / packed ice / blue ice", false, 0xFF90D0FF, Blocks.ICE, Blocks.PACKED_ICE, Blocks.BLUE_ICE);
        add("Moss / azalea", false, 0xFF70B040, Blocks.MOSS_BLOCK, Blocks.AZALEA, Blocks.FLOWERING_AZALEA);
        add("Lava / water sources", false, 0xFFFF7020, Blocks.LAVA, Blocks.WATER);
    }
}
