package com.jobi.client.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Small popups in the bottom right corner of the screen, used instead of chat messages. */
public final class Notifier {
    private static final int MAX = 6;
    private static final long LIFETIME_MS = 8000;

    private record Entry(String text, int color, long expires) {}

    private static final List<Entry> ENTRIES = new ArrayList<>();

    private Notifier() {}

    public static synchronized void push(String text, int argb) {
        long now = System.currentTimeMillis();
        ENTRIES.removeIf(e -> e.text().equals(text));
        ENTRIES.add(new Entry(text, argb, now + LIFETIME_MS));
        while (ENTRIES.size() > MAX) ENTRIES.remove(0);
    }

    public static void push(String text) {
        push(text, 0xFFFFC933);
    }

    public static synchronized void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        ENTRIES.removeIf(e -> e.expires() < now);
        Font font = mc.font;
        int right = mc.getWindow().getGuiScaledWidth() - 6;
        int y = mc.getWindow().getGuiScaledHeight() - 30;
        for (int i = ENTRIES.size() - 1; i >= 0; i--) {
            Entry e = ENTRIES.get(i);
            int w = font.width(e.text());
            g.fill(right - w - 8, y - 3, right + 2, y + 11, 0xC0101018);
            g.fill(right + 2, y - 3, right + 4, y + 11, e.color());
            g.drawString(font, e.text(), right - w - 4, y + 1, e.color());
            y -= 17;
        }
    }
}
