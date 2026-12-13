package com.jobi.client.modules;

import com.jobi.client.module.EspModule;
import com.jobi.client.module.IntSetting;
import com.jobi.client.render.EspBox;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** Finds 1x2 tunnels dug through solid ground, which often lead to hidden bases. */
public class TunnelEsp extends EspModule {
    private static final int MAX_BOXES = 1500;
    private final IntSetting range = integer("Range (blocks)", 10, 3, 20, 1);

    public TunnelEsp() {
        super("Tunnel ESP", "Marks 1x2 tunnels with solid floor, walls and ceiling.");
    }

    @Override
    protected int interval() {
        return 20;
    }

    private static boolean solid(ClientLevel level, BlockPos.MutableBlockPos p, int x, int y, int z, Direction face) {
        p.set(x, y, z);
        return level.getBlockState(p).isFaceSturdy(level, p, face);
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        ClientLevel level = mc.level;
        int r = range.get();
        BlockPos c = mc.player.blockPosition();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = -5; dy <= 5; dy++) {
                    int x = c.getX() + dx, y = c.getY() + dy, z = c.getZ() + dz;
                    p.set(x, y, z);
                    if (!level.getBlockState(p).isAir()) continue;
                    p.set(x, y + 1, z);
                    if (!level.getBlockState(p).isAir()) continue;
                    if (!solid(level, p, x, y - 1, z, Direction.UP)) continue;
                    if (!solid(level, p, x, y + 2, z, Direction.DOWN)) continue;

                    boolean wallsX = solid(level, p, x - 1, y, z, Direction.EAST)
                            && solid(level, p, x + 1, y, z, Direction.WEST)
                            && solid(level, p, x - 1, y + 1, z, Direction.EAST)
                            && solid(level, p, x + 1, y + 1, z, Direction.WEST);
                    boolean wallsZ = solid(level, p, x, y, z - 1, Direction.SOUTH)
                            && solid(level, p, x, y, z + 1, Direction.NORTH)
                            && solid(level, p, x, y + 1, z - 1, Direction.SOUTH)
                            && solid(level, p, x, y + 1, z + 1, Direction.NORTH);
                    if (wallsX == wallsZ) continue; // need walls on exactly one axis

                    out.add(new EspBox(new AABB(x + 0.1, y, z + 0.1, x + 0.9, y + 2, z + 0.9), 0xFF30D0FF));
                    if (out.size() >= MAX_BOXES) return;
                }
            }
        }
    }
}
