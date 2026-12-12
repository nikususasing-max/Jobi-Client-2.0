package com.jobi.client.scan;

import com.jobi.client.module.ModuleManager;
import com.jobi.client.modules.BaseFinder;
import com.jobi.client.modules.SusChunkFinder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/** Shared chunk analysis for Chunk Finder, Sus Chunk Detector and Base Finder. Rescans every 40 ticks. */
public final class ChunkScanner {
    private static final int RESCAN_TICKS = 40;
    private static final int MAX_RADIUS = 12;

    private static final Set<Block> STRONG = Set.of(
            Blocks.TNT, Blocks.OBSERVER, Blocks.PISTON, Blocks.STICKY_PISTON, Blocks.REDSTONE_LAMP,
            Blocks.REPEATER, Blocks.COMPARATOR, Blocks.CRAFTING_TABLE, Blocks.SLIME_BLOCK,
            Blocks.HONEY_BLOCK, Blocks.REDSTONE_BLOCK);

    private static final Set<Block> MANMADE = Set.of(
            Blocks.STONE_BRICKS, Blocks.BRICKS, Blocks.SMOOTH_STONE, Blocks.REDSTONE_WIRE,
            Blocks.TNT, Blocks.OBSERVER, Blocks.PISTON, Blocks.STICKY_PISTON, Blocks.REDSTONE_LAMP,
            Blocks.REPEATER, Blocks.COMPARATOR, Blocks.CRAFTING_TABLE, Blocks.SLIME_BLOCK,
            Blocks.HONEY_BLOCK, Blocks.REDSTONE_BLOCK);

    private static List<ChunkInfo> cache = List.of();
    private static long lastScan = Long.MIN_VALUE;
    private static boolean lastHadManmade = false;

    private ChunkScanner() {}

    public static boolean isManmade(BlockState state) {
        return MANMADE.contains(state.getBlock())
                || state.is(BlockTags.PLANKS)
                || state.is(BlockTags.WOOL)
                || state.is(BlockTags.DOORS)
                || state.is(BlockTags.TRAPDOORS)
                || state.is(BlockTags.IMPERMEABLE); // glass
    }

    /** Man-made blocks are only counted while a module that uses them is on, since that is the slow part. */
    private static boolean needManmade() {
        SusChunkFinder sus = ModuleManager.get(SusChunkFinder.class);
        BaseFinder base = ModuleManager.get(BaseFinder.class);
        return (sus != null && sus.isEnabled()) || (base != null && base.isEnabled() && base.usesManmade());
    }

    public static List<ChunkInfo> get(Minecraft mc) {
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) return List.of();

        long now = level.getGameTime();
        boolean fresh = now >= lastScan && now - lastScan < RESCAN_TICKS;
        boolean manmade = needManmade();
        if (fresh && (!manmade || lastHadManmade)) return cache;

        int radius = Math.min(mc.options.renderDistance().get(), MAX_RADIUS);
        int pcx = mc.player.getBlockX() >> 4;
        int pcz = mc.player.getBlockZ() >> 4;
        Map<Long, int[]> mobs = countMobs(level);
        List<ChunkInfo> out = new ArrayList<>();

        for (int cx = pcx - radius; cx <= pcx + radius; cx++) {
            for (int cz = pcz - radius; cz <= pcz + radius; cz++) {
                var chunk = level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false);
                if (!(chunk instanceof LevelChunk levelChunk)) continue;

                ChunkInfo info = new ChunkInfo(cx, cz);
                for (BlockEntity be : levelChunk.getBlockEntities().values()) {
                    Kind kind = Kind.of(be);
                    if (kind != null) info.add(kind, be.getBlockPos().getY());
                }
                if (manmade) countManmade(level, levelChunk, info);
                int[] m = mobs.get(info.key());
                if (m != null) info.addMobs(m[0], m[1], m[2]);
                if (info.total() > 0 || info.manmade > 0 || info.mobs > 0) out.add(info);
            }
        }

        cache = out;
        lastScan = now;
        lastHadManmade = manmade;
        return cache;
    }

    /** Per chunk: {count, lowest Y, highest Y} of living mobs. */
    private static Map<Long, int[]> countMobs(ClientLevel level) {
        Map<Long, int[]> out = new HashMap<>();
        for (Entity e : level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity) || e instanceof Player || e.getType() == EntityType.ARMOR_STAND) continue;
            long key = ChunkInfo.keyOf(e.getBlockX() >> 4, e.getBlockZ() >> 4);
            int y = e.getBlockY();
            int[] m = out.computeIfAbsent(key, k -> new int[] {0, Integer.MAX_VALUE, Integer.MIN_VALUE});
            m[0]++;
            m[1] = Math.min(m[1], y);
            m[2] = Math.max(m[2], y);
        }
        return out;
    }

    private static void countManmade(ClientLevel level, LevelChunk chunk, ChunkInfo info) {
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            if (section.hasOnlyAir() || !section.maybeHas(ChunkScanner::isManmade)) continue;
            int baseY = level.getSectionYFromSectionIndex(i) << 4;
            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        BlockState state = section.getBlockState(x, y, z);
                        if (!isManmade(state)) continue;
                        info.manmade++;
                        if (STRONG.contains(state.getBlock())) info.strong++;
                        info.touchY(baseY + y);
                    }
                }
            }
        }
    }
}
