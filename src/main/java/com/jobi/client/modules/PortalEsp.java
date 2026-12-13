package com.jobi.client.modules;

import net.minecraft.world.level.block.Blocks;

/** Portals, end portal frames and respawn anchors. */
public class PortalEsp extends BlockGroupEsp {
    public PortalEsp() {
        super("Portal ESP", "Nether portals, end portal frames, gateways and respawn anchors.");
        add("Nether portal", true, 0xFFB030FF, Blocks.NETHER_PORTAL);
        add("End portal frame", true, 0xFF30FF90, Blocks.END_PORTAL_FRAME, Blocks.END_PORTAL);
        add("End gateway", true, 0xFFE0E0FF, Blocks.END_GATEWAY);
        add("Respawn anchor", false, 0xFFFF70A0, Blocks.RESPAWN_ANCHOR);
    }
}
