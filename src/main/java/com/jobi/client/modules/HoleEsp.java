package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.EspModule;
import com.jobi.client.render.EspBox;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** One-block holes you can stand in. Green = walled by obsidian or bedrock only, yellow = other blocks. */
public class HoleEsp extends EspModule {
    private static final int MAX_BOXES = 1500;
    private final IntSetting range = integer("Range (blocks)", 8, 3, 16, 1);

    public HoleEsp() {
        super("Hole ESP", "Marks 1x1 holes: green is obsidian or bedrock all around, yellow is mixed.");
    }

    @Override
    protected int interval() {
        return 20;
    }

    private static boolean tough(BlockState s) {
        return s.is(Blocks.OBSIDIAN) || s.is(Blocks.BEDROCK);
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        ClientLevel level = mc.level;
        int r = range.get();
        BlockPos c = mc.player.blockPosition();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos n = new BlockPos.MutableBlockPos();

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = -4; dy <= 4; dy++) {
                    pos.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
                    if (!level.getBlockState(pos).isAir()) continue;
                    if (!level.getBlockState(pos.above()).isAir()) continue;

                    n.set(pos.getX(), pos.getY() - 1, pos.getZ());
                    BlockState floor = level.getBlockState(n);
                    if (!floor.isFaceSturdy(level, n, Direction.UP)) continue;

                    boolean allTough = tough(floor);
                    boolean hole = true;
                    for (Direction d : Direction.Plane.HORIZONTAL) {
                        n.set(pos.getX() + d.getStepX(), pos.getY(), pos.getZ() + d.getStepZ());
                        BlockState s = level.getBlockState(n);
                        if (!s.isFaceSturdy(level, n, d.getOpposite())) {
                            hole = false;
                            break;
                        }
                        if (!tough(s)) allTough = false;
                    }
                    if (!hole) continue;

                    double x = pos.getX(), y = pos.getY(), z = pos.getZ();
                    out.add(new EspBox(new AABB(x + 0.05, y, z + 0.05, x + 0.95, y + 0.05, z + 0.95),
                            allTough ? 0xFF30FF60 : 0xFFFFD030));
                    if (out.size() >= MAX_BOXES) return;
                }
            }
        }
    }
}
