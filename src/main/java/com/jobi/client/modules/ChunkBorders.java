package com.jobi.client.modules;

import com.jobi.client.module.EspModule;
import com.jobi.client.module.IntSetting;
import com.jobi.client.render.EspBox;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.AABB;

/** Draws the edges of nearby chunks, plus a flat outline at your feet. */
public class ChunkBorders extends EspModule {
    private final IntSetting radius = integer("Range (chunks)", 1, 0, 3, 1);

    public ChunkBorders() {
        super("Chunk Borders", "Shows chunk edges around you.");
    }

    @Override
    protected int interval() {
        return 5;
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        int pcx = mc.player.getBlockX() >> 4;
        int pcz = mc.player.getBlockZ() >> 4;
        double y = mc.player.getBlockY();
        int r = radius.get();
        for (int cx = pcx - r; cx <= pcx + r; cx++) {
            for (int cz = pcz - r; cz <= pcz + r; cz++) {
                double x0 = cx * 16, z0 = cz * 16;
                boolean home = cx == pcx && cz == pcz;
                out.add(new EspBox(new AABB(x0, -64, z0, x0 + 16, 320, z0 + 16), home ? 0xFFFFD030 : 0xFF60A0FF));
                out.add(new EspBox(new AABB(x0, y, z0, x0 + 16, y + 0.1, z0 + 16), 0xFFFF5050));
            }
        }
    }
}
