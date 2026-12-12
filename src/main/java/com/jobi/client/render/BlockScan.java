package com.jobi.client.render;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class BlockScan {
    private BlockScan() {}

    /** Visits every loaded block entity within render distance of the player. */
    public static void forEach(Minecraft mc, Consumer<BlockEntity> action) {
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) return;

        int radius = mc.options.renderDistance().get();
        int pcx = mc.player.getBlockX() >> 4;
        int pcz = mc.player.getBlockZ() >> 4;

        for (int cx = pcx - radius; cx <= pcx + radius; cx++) {
            for (int cz = pcz - radius; cz <= pcz + radius; cz++) {
                var chunk = level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false);
                if (!(chunk instanceof LevelChunk levelChunk)) continue;
                for (BlockEntity be : levelChunk.getBlockEntities().values()) {
                    action.accept(be);
                }
            }
        }
    }
}
