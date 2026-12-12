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
 * A chunk counts as a base when it has any of these: enough storage or farm blocks (chests, barrels,
 * shulkers, hoppers, dispensers, furnaces, beds), at least one of them plus lots of man-made blocks,
 * or a crowd of mobs (mob farms, villager halls, breeders).
 * Generated structures such as villages can still show up as false positives.
 */
public class BaseFinder extends EspModule {
    private final IntSetting minStorage = integer("Min storage blocks", 4, 1, 50, 1);
    private final BoolSetting useManmade = bool("Count man-made blocks", true);
    private final IntSetting minManmade = integer("Min sus score with storage", 120, 10, 3000, 10);
    private final IntSetting minMobs = integer("Min mobs per chunk (0 = off)", 30, 0, 200, 5);
    private final BoolSetting alerts = bool("Screen alerts", true);
    private final Set<Long> seen = new HashSet<>();
    private List<String> lines = List.of();

    public BaseFinder() {
        super("Base Finder", "Finds chunks that look like bases or farms.");
    }

    public boolean usesManmade() {
        return useManmade.get();
    }

    @Override
    protected int interval() {
        return 20;
    }

    private boolean isBase(ChunkInfo c) {
        int storage = c.baseKinds();
        if (storage >= minStorage.get()) return true;
        if (useManmade.get() && storage >= 1 && c.susScore() >= minManmade.get()) return true;
        return minMobs.get() > 0 && c.mobs >= minMobs.get();
    }

    private static int score(ChunkInfo c) {
        return c.baseKinds() * 10 + c.susScore() / 10 + c.mobs;
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        List<ChunkInfo> hits = new ArrayList<>();
        for (ChunkInfo c : ChunkScanner.get(mc)) {
            if (isBase(c)) hits.add(c);
        }
        hits.sort((a, b) -> Integer.compare(score(b), score(a)));

        List<String> next = new ArrayList<>();
        for (ChunkInfo c : hits) {
            out.add(new EspBox(c.outline(), 0xFF30FF60));
            if (next.size() < 5) {
                String extra = c.mobs > 0 ? ", " + c.mobs + " mobs" : "";
                next.add("Base: " + c.centerX() + ", " + c.centerZ() + " (" + c.baseKinds() + " storage" + extra + ")");
            }
        }
        lines = next;
        if (alerts.get()) Alerts.notifyNew(mc, "Possible base", seen, hits);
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
