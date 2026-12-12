package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.EspModule;
import com.jobi.client.module.IntSetting;
import com.jobi.client.render.EspBox;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;

/** Highlights non block-entity blocks that show up in farms and bases. Each group has its own toggle. */
public class BlockEsp extends EspModule {
    private static final int MAX_BOXES = 5000;

    private record Group(BoolSetting on, int color, Block[] blocks) {}

    private final List<Group> groups = new ArrayList<>();
    private final IntSetting range = integer("Range (chunks)", 5, 1, 12, 1);

    public BlockEsp() {
        super("Block ESP", "Farm and base blocks: observers, pistons, redstone, crops and more.");

        add("Observers", true, 0xFFFF8040, Blocks.OBSERVER);
        add("Pistons", true, 0xFF70FF70, Blocks.PISTON, Blocks.STICKY_PISTON);
        add("Slime / honey blocks", true, 0xFF90E060, Blocks.SLIME_BLOCK, Blocks.HONEY_BLOCK);
        add("TNT", true, 0xFFFF2020, Blocks.TNT);
        add("Nether portals", true, 0xFFA040FF, Blocks.NETHER_PORTAL);
        add("End portal frames", true, 0xFF40FFA0, Blocks.END_PORTAL_FRAME);
        add("Redstone blocks", false, 0xFFE03030, Blocks.REDSTONE_BLOCK);
        add("Repeaters / comparators", false, 0xFFC04040, Blocks.REPEATER, Blocks.COMPARATOR);
        add("Rails (powered, detector, activator)", false, 0xFFD0A060,
                Blocks.POWERED_RAIL, Blocks.DETECTOR_RAIL, Blocks.ACTIVATOR_RAIL);
        add("Crafters", false, 0xFFC0C0FF, Blocks.CRAFTER);
        add("Redstone lamps", false, 0xFFFFE070, Blocks.REDSTONE_LAMP);
        add("Daylight detectors / lightning rods", false, 0xFFE0E070,
                Blocks.DAYLIGHT_DETECTOR, Blocks.LIGHTNING_ROD);
        add("Composters / cauldrons", false, 0xFF8060A0, Blocks.COMPOSTER, Blocks.CAULDRON,
                Blocks.WATER_CAULDRON, Blocks.LAVA_CAULDRON, Blocks.POWDER_SNOW_CAULDRON);
        add("Scaffolding", false, 0xFFE0C070, Blocks.SCAFFOLDING);
        add("Farmland", false, 0xFF9A6B3A, Blocks.FARMLAND);
        add("Crops (wheat, carrots, potatoes, beets, nether wart)", false, 0xFF60C060,
                Blocks.WHEAT, Blocks.CARROTS, Blocks.POTATOES, Blocks.BEETROOTS, Blocks.NETHER_WART);
        add("Sugar cane / bamboo / cactus / kelp", false, 0xFF40D080,
                Blocks.SUGAR_CANE, Blocks.BAMBOO, Blocks.CACTUS, Blocks.KELP, Blocks.KELP_PLANT);
        add("Melons / pumpkins", false, 0xFFE08040, Blocks.MELON, Blocks.PUMPKIN);
        add("Torches / lanterns", false, 0xFFFFE090, Blocks.TORCH, Blocks.WALL_TORCH, Blocks.SOUL_TORCH,
                Blocks.SOUL_WALL_TORCH, Blocks.LANTERN, Blocks.SOUL_LANTERN);
    }

    private void add(String name, boolean enabled, int color, Block... blocks) {
        groups.add(new Group(bool(name, enabled), color, blocks));
    }

    @Override
    protected int interval() {
        return 40;
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        Map<Block, Integer> active = new IdentityHashMap<>();
        for (Group g : groups) {
            if (!g.on().get()) continue;
            for (Block b : g.blocks()) active.put(b, g.color());
        }
        if (active.isEmpty()) return;

        ClientLevel level = mc.level;
        int radius = Math.min(range.get(), mc.options.renderDistance().get());
        int pcx = mc.player.getBlockX() >> 4;
        int pcz = mc.player.getBlockZ() >> 4;

        for (int cx = pcx - radius; cx <= pcx + radius; cx++) {
            for (int cz = pcz - radius; cz <= pcz + radius; cz++) {
                var chunk = level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false);
                if (!(chunk instanceof LevelChunk levelChunk)) continue;

                LevelChunkSection[] sections = levelChunk.getSections();
                for (int i = 0; i < sections.length; i++) {
                    LevelChunkSection section = sections[i];
                    if (section.hasOnlyAir() || !section.maybeHas(s -> active.containsKey(s.getBlock()))) continue;
                    int baseY = level.getSectionYFromSectionIndex(i) << 4;

                    for (int x = 0; x < 16; x++) {
                        for (int y = 0; y < 16; y++) {
                            for (int z = 0; z < 16; z++) {
                                BlockState state = section.getBlockState(x, y, z);
                                int color = active.getOrDefault(state.getBlock(), 0);
                                if (color == 0) continue;
                                double wx = cx * 16 + x, wy = baseY + y, wz = cz * 16 + z;
                                out.add(new EspBox(new AABB(wx, wy, wz, wx + 1, wy + 1, wz + 1).inflate(0.002), color));
                                if (out.size() >= MAX_BOXES) return;
                            }
                        }
                    }
                }
            }
        }
    }
}
