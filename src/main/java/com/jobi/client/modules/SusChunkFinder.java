package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.EspModule;
import com.jobi.client.module.IntSetting;
import com.jobi.client.render.EspBox;
import com.jobi.client.scan.Alerts;
import com.jobi.client.scan.ChunkInfo;
import com.jobi.client.scan.ChunkScanner;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;

/**
 * Scores chunks by man-made looking blocks (planks, glass, bricks, redstone parts...) and counts
 * pistons, observers, TNT and similar blocks extra. Chunks over the threshold are outlined and,
 * with chat alerts on, reported once. Villages and other generated structures can trigger it too,
 * so raise the threshold if it is noisy.
 */
public class SusChunkFinder extends EspModule {
    private final IntSetting minScore = integer("Min sus score", 100, 10, 3000, 10);
    private final BoolSetting alerts = bool("Screen alerts", true);
    private final Set<Long> seen = new HashSet<>();
    private List<String> lines = List.of();

    public SusChunkFinder() {
        super("Sus Chunk Detector", "Flags chunks that look player-built and alerts you.");
    }

    @Override
    protected int interval() {
        return 20;
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        List<ChunkInfo> hits = new ArrayList<>();
        for (ChunkInfo c : ChunkScanner.get(mc)) {
            if (c.susScore() >= minScore.get()) hits.add(c);
        }
        hits.sort((a, b) -> Integer.compare(b.susScore(), a.susScore()));

        List<String> next = new ArrayList<>();
        for (ChunkInfo c : hits) {
            out.add(new EspBox(c.outline(), 0xFFFFE030));
            if (next.size() < 5) {
                next.add("Sus chunk: " + c.centerX() + ", " + c.centerZ() + " (" + c.susScore() + ")");
            }
        }
        lines = next;
        if (alerts.get()) Alerts.notifyNew(mc, "Sus chunk", seen, hits);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        lines = List.of();
        seen.clear();
    }

    @Override
    public List<String> hudLines() {
        return lines;
    }
}
