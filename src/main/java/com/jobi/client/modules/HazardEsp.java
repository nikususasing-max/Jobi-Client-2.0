package com.jobi.client.modules;

import net.minecraft.world.level.block.Blocks;

/** Things that hurt you: lava, fire, magma, cacti, berry bushes, cobwebs and more. */
public class HazardEsp extends BlockGroupEsp {
    public HazardEsp() {
        super("Hazard ESP", "Lava, fire, magma, cacti, berry bushes, cobwebs, powder snow and other dangers.");

        add("Lava", true, 0xFFFF6A00, Blocks.LAVA);
        add("Fire / soul fire", true, 0xFFFF4020, Blocks.FIRE, Blocks.SOUL_FIRE);
        add("Magma blocks", true, 0xFFE05010, Blocks.MAGMA_BLOCK);
        add("Cacti / berry bushes / wither roses", true, 0xFF50C050, Blocks.CACTUS,
                Blocks.SWEET_BERRY_BUSH, Blocks.WITHER_ROSE);
        add("Cobwebs", false, 0xFFE0E0E0, Blocks.COBWEB);
        add("Powder snow", false, 0xFFD0F0FF, Blocks.POWDER_SNOW);
        add("Campfires", false, 0xFFFF9030, Blocks.CAMPFIRE, Blocks.SOUL_CAMPFIRE);
        add("Pointed dripstone", false, 0xFFA08060, Blocks.POINTED_DRIPSTONE);
        add("Tripwire", false, 0xFFD0D0D0, Blocks.TRIPWIRE, Blocks.TRIPWIRE_HOOK);
        add("TNT", true, 0xFFFF2020, Blocks.TNT);
    }
}
