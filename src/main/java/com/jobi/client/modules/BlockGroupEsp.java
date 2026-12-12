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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;

/** Base for ESPs that highlight ordinary blocks. Subclasses call add(...) to define toggleable groups. */
public abstract class BlockGroupEsp extends EspModule {
    private static final int MAX_BOXES = 5000;

    private static final class Group {
        final BoolSetting on;
        final int color;
        Block[] blocks;
        final TagKey<Block> tag;

        Group(BoolSetting on, int color, Block[] blocks, TagKey<Block> tag) {
            this.on = on;
            this.color = color;
            this.blocks = blocks;
            this.tag = tag;
        }

        /** Tag contents are not loaded when the game starts, so they are looked up on first use in a world. */
        Block[] blocks() {
            if (blocks == null) {
                blocks = BuiltInRegistries.BLOCK.stream()
                        .filter(b -> b.defaultBlockState().is(tag)).toArray(Block[]::new);
            }
            return blocks;
        }
    }

    private final List<Group> groups = new ArrayList<>();
    private final IntSetting range = integer("Range (chunks)", 5, 1, 12, 1);

    protected BlockGroupEsp(String name, String description) {
        super(name, description);
    }

    protected void add(String name, boolean enabled, int color, Block... blocks) {
        groups.add(new Group(bool(name, enabled), color, blocks, null));
    }

    /** A group made of every block in a block tag (doors, banners...). Resolved lazily. */
    protected void addTag(String name, boolean enabled, int color, TagKey<Block> tag) {
        groups.add(new Group(bool(name, enabled), color, null, tag));
    }

    @Override
    protected int interval() {
        return 40;
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        Map<Block, Integer> active = new IdentityHashMap<>();
        for (Group g : groups) {
            if (!g.on.get()) continue;
            for (Block b : g.blocks()) active.put(b, g.color);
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
