package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.EspModule;
import com.jobi.client.module.IntSetting;
import com.jobi.client.render.EspBox;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/** Finds narrow tunnels (2 or 3 blocks high) dug through solid ground, which often lead to hidden bases. */
public class TunnelEsp extends EspModule {
    private static final int MAX_BOXES = 2500;
    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private final IntSetting range = integer("Range (blocks)", 16, 3, 32, 1);
    private final IntSetting height = integer("Tunnel height", 2, 2, 3, 1);
    private final BoolSetting corners = bool("Include corners", true);
    private final BoolSetting deadEnds = bool("Include dead ends", true);

    public TunnelEsp() {
        super("Tunnel ESP", "Marks narrow tunnels with solid floor, walls and ceiling.");
    }

    @Override
    protected int interval() {
        return 20;
    }

    private static boolean solid(ClientLevel level, BlockPos.MutableBlockPos p, int x, int y, int z) {
        p.set(x, y, z);
        return !level.getBlockState(p).getCollisionShape(level, p).isEmpty();
    }

    private static boolean passable(ClientLevel level, BlockPos.MutableBlockPos p, int x, int y, int z) {
        p.set(x, y, z);
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty()
                && level.getBlockState(p).getFluidState().isEmpty();
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        ClientLevel level = mc.level;
        int r = range.get();
        int h = height.get();
        BlockPos c = mc.player.blockPosition();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = -8; dy <= 8; dy++) {
                    int x = c.getX() + dx, y = c.getY() + dy, z = c.getZ() + dz;

                    boolean air = true;
                    for (int k = 0; k < h; k++) {
                        if (!passable(level, p, x, y + k, z)) { air = false; break; }
                    }
                    if (!air) continue;
                    if (!solid(level, p, x, y - 1, z)) continue;
                    if (!solid(level, p, x, y + h, z)) continue;

                    int blocked = 0;
                    boolean opposite = false;
                    boolean[] b = new boolean[4];
                    for (int d = 0; d < 4; d++) {
                        boolean all = true;
                        for (int k = 0; k < h; k++) {
                            if (!solid(level, p, x + DIRS[d][0], y + k, z + DIRS[d][1])) { all = false; break; }
                        }
                        b[d] = all;
                        if (all) blocked++;
                    }
                    if (blocked < 2 || blocked > 3) continue;
                    if (blocked == 2) {
                        opposite = (b[0] && b[1]) || (b[2] && b[3]);
                        if (!opposite && !corners.get()) continue;
                    } else if (!deadEnds.get()) {
                        continue;
                    }

                    out.add(new EspBox(new AABB(x + 0.1, y, z + 0.1, x + 0.9, y + h, z + 0.9), 0xFF30D0FF));
                    if (out.size() >= MAX_BOXES) return;
                }
            }
        }
    }
}
