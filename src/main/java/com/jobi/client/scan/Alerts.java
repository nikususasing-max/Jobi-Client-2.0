package com.jobi.client.scan;

import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Chat messages for chunks the finders have not reported yet. */
public final class Alerts {
    private static final int MAX_PER_SCAN = 3;

    private Alerts() {}

    public static void notifyNew(Minecraft mc, String label, Set<Long> seen, List<ChunkInfo> hits) {
        if (mc.player == null) return;
        int sent = 0;
        for (ChunkInfo c : hits) {
            if (!seen.add(c.key())) continue;
            if (sent++ < MAX_PER_SCAN) {
                mc.player.displayClientMessage(
                        Component.literal("[Jobi] " + label + " at " + c.centerX() + ", " + c.centerZ()), false);
            }
        }
    }
}
