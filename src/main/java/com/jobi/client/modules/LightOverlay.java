package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.EspModule;
import com.jobi.client.module.IntSetting;
import com.jobi.client.render.EspBox;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;

/** Marks floor spots where hostile mobs can spawn (red = always, yellow = at night). */
public class LightOverlay extends EspModule {
    private static final int MAX_BOXES = 3000;

    private final IntSetting range = integer("Range (blocks)", 12, 4, 32, 2);
    private final BoolSetting night = bool("Yellow: only spawns at night", true);

    public LightOverlay() {
        super("Light Overlay", "Shows where mobs can spawn: red squares on dark floor spots.");
    }

    @Override
    protected int interval() {
        return 20;
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        ClientLevel level = mc.level;
        int r = range.get();
        BlockPos center = mc.player.blockPosition();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos below = new BlockPos.MutableBlockPos();

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = -r / 2; dy <= r / 2; dy++) {
                    pos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!level.getBlockState(pos).isAir()) continue;
                    below.set(pos.getX(), pos.getY() - 1, pos.getZ());
                    if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) continue;

                    // mobs need block light 0; red = dark enough any time, yellow = only dark enough at night
                    if (level.getBrightness(LightLayer.BLOCK, pos) != 0) continue;
                    int color = level.getBrightness(LightLayer.SKY, pos) <= 7 ? 0xFFFF3030 : 0xFFFFD030;
                    if (color == 0xFFFFD030 && !night.get()) continue;

                    double x = pos.getX(), y = pos.getY(), z = pos.getZ();
                    out.add(new EspBox(new AABB(x + 0.1, y + 0.02, z + 0.1, x + 0.9, y + 0.06, z + 0.9), color));
                    if (out.size() >= MAX_BOXES) return;
                }
            }
        }
    }
}
