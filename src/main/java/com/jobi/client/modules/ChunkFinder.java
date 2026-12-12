package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.EspModule;
import com.jobi.client.module.IntSetting;
import com.jobi.client.render.EspBox;
import com.jobi.client.scan.Alerts;
import com.jobi.client.scan.ChunkInfo;
import com.jobi.client.scan.ChunkScanner;
import com.jobi.client.scan.Kind;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;

/** Outlines chunks that contain the block entity types you pick. */
public class ChunkFinder extends EspModule {
    private final Map<Kind, BoolSetting> kinds = new EnumMap<>(Kind.class);
    private final IntSetting minMatches = integer("Min blocks per chunk", 1, 1, 50, 1);
    private final BoolSetting alerts = bool("Screen alerts", false);
    private final Set<Long> seen = new HashSet<>();
    private List<String> lines = List.of();

    public ChunkFinder() {
        super("Chunk Finder", "Outlines chunks containing the block types you pick.");
        for (Kind k : Kind.values()) {
            kinds.put(k, bool(k.label, k == Kind.SPAWNER || k == Kind.ENDER || k == Kind.SHULKER));
        }
    }

    @Override
    protected int interval() {
        return 20;
    }

    private int matches(ChunkInfo c) {
        int n = 0;
        for (Map.Entry<Kind, BoolSetting> e : kinds.entrySet()) {
            if (e.getValue().get()) n += c.count(e.getKey());
        }
        return n;
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        List<ChunkInfo> hits = new ArrayList<>();
        for (ChunkInfo c : ChunkScanner.get(mc)) {
            if (matches(c) >= minMatches.get()) hits.add(c);
        }
        hits.sort((a, b) -> Integer.compare(matches(b), matches(a)));

        List<String> next = new ArrayList<>();
        for (ChunkInfo c : hits) {
            out.add(new EspBox(c.outline(), 0xFF30D5FF));
            if (next.size() < 5) {
                next.add("Chunk Finder: " + c.centerX() + ", " + c.centerZ() + " (" + matches(c) + ")");
            }
        }
        lines = next;
        if (alerts.get()) Alerts.notifyNew(mc, "Chunk match", seen, hits);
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
