package com.jobi.client.gui;

import com.jobi.client.Jobi;
import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.Category;
import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import com.jobi.client.module.ModuleManager;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/**
 * Module menu. Left click: toggle (or +1 step on number settings). Right click: show settings
 * (or -1 step on number settings). Middle click: set keybind. Scroll wheel: scroll the list.
 * VERSION-SENSITIVE: input event signatures (KeyEvent, MouseButtonEvent) changed in 1.21.9.
 */
public class ClickGui extends Screen {
    private int W = 118;
    private static final int GAP = 4;
    private static final int ROW = 13;
    private static final int HEAD = 15;

    private static class Panel {
        int x, y;
        boolean collapsed;
        boolean moved;
    }

    private static final String[] TABS = {"Modules", "HUD", "Config"};
    private int tab = 0;

    private record Btn(String label, java.util.function.BooleanSupplier on, Runnable action) {}

    private static final Map<Category, Panel> PANELS = new EnumMap<>(Category.class);

    private final Set<Module> expanded = new HashSet<>();
    private Module listening;
    private Panel dragging;
    private int scroll = 0;
    private String query = "";
    private boolean searching;

    private record Row(Module module, BoolSetting bool, IntSetting integer, int y, String special) {}

    public ClickGui() {
        super(Component.literal("Jobi"));
    }

    @Override
    protected void init() {
        int n = Category.values().length;
        W = Mth.clamp((this.width - 12 - GAP * (n - 1)) / n, 48, 118);
        int total = n * W + (n - 1) * GAP;
        int left = Math.max(2, (this.width - total) / 2);
        int i = 0;
        for (Category c : Category.values()) {
            Panel p = PANELS.computeIfAbsent(c, k -> new Panel());
            if (!p.moved) {
                p.x = left + i * (W + GAP);
                p.y = 40;
            }
            i++;
        }
    }

    private List<Btn> tabButtons() {
        List<Btn> out = new ArrayList<>();
        if (tab == 1) {
            com.jobi.client.modules.HudModule hud = ModuleManager.get(com.jobi.client.modules.HudModule.class);
            out.add(new Btn("HUD enabled", hud::isEnabled, hud::toggle));
            for (BoolSetting s : hud.settings) out.add(new Btn(s.name, s::get, s::toggle));
        } else if (tab == 2) {
            out.add(new Btn("Save config now", () -> false, ModuleManager::save));
            out.add(new Btn("Reset panel layout", () -> false, () -> {
                for (Panel p : PANELS.values()) p.moved = false;
                scroll = 0;
                init();
            }));
            out.add(new Btn("Turn off all modules", () -> false, () -> {
                for (Module m : ModuleManager.all()) {
                    if (m.category != Category.MISC || !m.name.equals("HUD")) m.setEnabled(false);
                }
            }));
        }
        return out;
    }

    private List<Module> modulesIn(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : ModuleManager.all()) {
            if (m.category == c && (query.isEmpty() || m.name.toLowerCase().contains(query))) out.add(m);
        }
        return out;
    }

    private List<Row> rows(Category c) {
        Panel p = PANELS.get(c);
        List<Row> out = new ArrayList<>();
        if (p.collapsed) return out;
        int y = p.y + scroll + HEAD;
        for (Module m : modulesIn(c)) {
            out.add(new Row(m, null, null, y, null));
            y += ROW;
            if (expanded.contains(m)) {
                out.add(new Row(m, null, null, y, "bind"));
                y += ROW;
                out.add(new Row(m, null, null, y, "mode"));
                y += ROW;
                for (BoolSetting s : m.settings) {
                    out.add(new Row(m, s, null, y, null));
                    y += ROW;
                }
                for (IntSetting s : m.intSettings) {
                    out.add(new Row(m, null, s, y, null));
                    y += ROW;
                }
            }
        }
        return out;
    }

    private static String keyName(int key) {
        return InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
    }

    /** Draws text, shrinking it (down to 60%) to fit maxW, then trimming if still too long. */
    private void fit(GuiGraphics g, String s, int x, int y, int color, int maxW, boolean center) {
        int w = this.font.width(s);
        float sc = 1f;
        if (w > maxW) sc = Math.max(0.6f, (float) maxW / w);
        String out = s;
        if (w * sc > maxW) out = this.font.plainSubstrByWidth(s, (int) (maxW / sc));
        float ow = this.font.width(out) * sc;
        float dx = center ? (maxW - ow) / 2f : 0f;
        g.pose().pushMatrix();
        g.pose().translate(x + dx, y + (9 - 9 * sc) / 2f);
        g.pose().scale(sc, sc);
        g.drawString(this.font, out, 0, 0, color);
        g.pose().popMatrix();
    }

    private void text(GuiGraphics g, String s, int x, int y, int color, int width) {
        fit(g, s, x, y, color, width, false);
    }

    private int sbW() {
        return Math.min(170, this.width - 12);
    }

    private boolean inSearch(double mx, double my) {
        return mx >= 6 && mx < 6 + sbW() && my >= 23 && my < 37;
    }

    private static void border(GuiGraphics g, int x1, int y1, int x2, int y2, int c) {
        g.fill(x1, y1, x2, y1 + 1, c);
        g.fill(x1, y2 - 1, x2, y2, c);
        g.fill(x1, y1, x1 + 1, y2, c);
        g.fill(x2 - 1, y1, x2, y2, c);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);

        // top bar
        g.fillGradient(0, 0, this.width, 19, 0xF0300808, 0xE0140606);
        g.fill(0, 19, this.width, 20, 0xFFD02828);
        g.drawString(this.font, "JOBI", 6, 6, 0xFFFF4A4A);
        g.drawString(this.font, "CLIENT", 6 + this.font.width("JOBI "), 6, 0xFFFFFFFF);

        int tabsW = 0;
        for (String t : TABS) tabsW += this.font.width(t) + 16;
        int tx = this.width / 2 - tabsW / 2;
        for (int i = 0; i < TABS.length; i++) {
            int w = this.font.width(TABS[i]) + 16;
            boolean sel = i == tab;
            boolean hov = mouseX >= tx && mouseX < tx + w && mouseY >= 2 && mouseY < 16;
            if (sel) g.fillGradient(tx, 2, tx + w, 17, 0xF0E03030, 0xF0902020);
            else g.fill(tx, 2, tx + w, 17, hov ? 0xA0602020 : 0x60301010);
            if (sel) g.fill(tx, 17, tx + w, 19, 0xFFFFFFFF);
            g.drawString(this.font, TABS[i], tx + 8, 6, sel ? 0xFFFFFFFF : 0xFFE0B0B0);
            tx += w;
        }

        if (tab == 0) {
            int sw = sbW();
            g.fill(6, 23, 6 + sw, 37, 0xE0140A0C);
            border(g, 6, 23, 6 + sw, 37, searching ? 0xFFFF5050 : 0xFF601818);
            String shown = query.isEmpty() && !searching ? "Search modules..." : query + (searching ? "_" : "");
            text(g, shown, 10, 27, query.isEmpty() && !searching ? 0xFF887878 : 0xFFFFFFFF, sw - 8);
        }

        if (tab != 0) {
            int by = 28;
            for (Btn b : tabButtons()) {
                boolean hover = mouseX >= 6 && mouseX < 6 + 200 && mouseY >= by && mouseY < by + ROW;
                boolean on = b.on().getAsBoolean();
                g.fill(6, by, 206, by + ROW, on ? 0xE02A6A45 : (hover ? 0xE0482828 : 0xE0181012));
                g.fill(6, by, 8, by + ROW, on ? 0xFF50E090 : 0xFFD02828);
                text(g, b.label(), 13, by + 3, 0xFFFFFFFF, 188);
                by += ROW + 2;
            }
            return;
        }

        for (Category c : Category.values()) {
            Panel p = PANELS.get(c);
            int hy = p.y + scroll;
            List<Row> rs = rows(c);
            int bottom = hy + HEAD - 1;
            for (Row r : rs) bottom = Math.max(bottom, r.y() + ROW);

            // panel body + shadow + border
            g.fill(p.x + 2, hy + 2, p.x + W + 2, bottom + 3, 0x50000000);
            g.fill(p.x, hy, p.x + W, bottom + 1, 0xD00C0709);
            border(g, p.x - 1, hy - 1, p.x + W + 1, bottom + 2, 0xFF601818);

            // header
            g.fillGradient(p.x, hy, p.x + W, hy + HEAD - 1, 0xFFE03030, 0xFF8A1818);
            g.fill(p.x, hy + HEAD - 1, p.x + W, hy + HEAD, 0xFFFF6060);
            fit(g, c.title, p.x + 4, hy + 3, 0xFFFFFFFF, W - 18, true);
            g.drawString(this.font, p.collapsed ? "+" : "-", p.x + W - 9, hy + 3, 0xFFFFFFFF);

            for (Row r : rs) {
                boolean hover = mouseX >= p.x && mouseX < p.x + W && mouseY >= r.y() && mouseY < r.y() + ROW;
                if (r.special() != null) {
                    Module m = r.module();
                    g.fill(p.x + 3, r.y(), p.x + W - 1, r.y() + ROW, hover ? 0xE0302838 : 0xE0141020);
                    String label = r.special().equals("bind")
                            ? (listening == m ? "Press a key... (Esc cancels)"
                                    : "Keybind: " + (m.key == -1 ? "none" : keyName(m.key)))
                            : "Mode: " + (m.holdMode ? "hold" : "toggle");
                    text(g, label, p.x + 7, r.y() + 3, 0xFF9FD8FF, W - 12);
                } else if (r.bool() == null && r.integer() == null) {
                    Module m = r.module();
                    boolean on = m.isEnabled();
                    if (on) g.fillGradient(p.x + 1, r.y(), p.x + W - 1, r.y() + ROW, 0xF0C02828, 0xF0801818);
                    else g.fill(p.x + 1, r.y(), p.x + W - 1, r.y() + ROW, hover ? 0xE0402020 : 0x90181012);
                    g.fill(p.x + 1, r.y(), p.x + 3, r.y() + ROW, on ? 0xFFFFFFFF : (hover ? 0xFFFF6060 : 0xFF501818));
                    String label = m.name;
                    if (m.holdMode) label += " (hold)";
                    if (m.key != -1) label += " [" + keyName(m.key) + "]";
                    if (listening == m) label = "press a key...";
                    fit(g, label, p.x + 5, r.y() + 3, on ? 0xFFFFFFFF : 0xFFD0C0C0, W - 8, true);
                } else if (r.bool() != null) {
                    BoolSetting s = r.bool();
                    boolean on = s.get();
                    g.fill(p.x + 3, r.y(), p.x + W - 1, r.y() + ROW, on ? 0xE02A6A45 : (hover ? 0xE0302838 : 0xE0141020));
                    g.fill(p.x + 3, r.y(), p.x + 5, r.y() + ROW, on ? 0xFF50E090 : 0xFF404050);
                    text(g, s.name, p.x + 8, r.y() + 3, 0xFFDDDDDD, W - 13);
                } else {
                    IntSetting s = r.integer();
                    g.fill(p.x + 3, r.y(), p.x + W - 1, r.y() + ROW, hover ? 0xE0302838 : 0xE0141020);
                    g.fill(p.x + 3, r.y(), p.x + 5, r.y() + ROW, 0xFFFFD27A);
                    text(g, s.name + ": " + s.get(), p.x + 8, r.y() + 3, 0xFFFFD27A, W - 13);
                }
            }
        }

        g.fill(0, this.height - 13, this.width, this.height, 0xB0100606);
        fit(g, "Left: toggle | Right: settings + keybind | Tap search to type | Drag titles | Scroll | R-Shift: close",
                6, this.height - 10, 0xFFAAAAAA, this.width - 12, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int button = event.button();

        int tabsW = 0;
        for (String t : TABS) tabsW += this.font.width(t) + 16;
        int tx = this.width / 2 - tabsW / 2;
        for (int i = 0; i < TABS.length; i++) {
            int w = this.font.width(TABS[i]) + 16;
            if (mx >= tx && mx < tx + w && my >= 2 && my < 16) {
                tab = i;
                return true;
            }
            tx += w;
        }
        if (tab != 0) {
            int by = 28;
            for (Btn b : tabButtons()) {
                if (button == 0 && mx >= 6 && mx < 206 && my >= by && my < by + ROW) {
                    b.action().run();
                    return true;
                }
                by += ROW + 2;
            }
            return super.mouseClicked(event, doubleClick);
        }

        searching = inSearch(mx, my);
        if (searching) return true;
        for (Category c : Category.values()) {
            Panel p = PANELS.get(c);
            int hy = p.y + scroll;
            if (mx >= p.x && mx < p.x + W && my >= hy && my < hy + HEAD) {
                if (button == 0) {
                    dragging = p;
                    p.moved = true;
                }
                else if (button == 1) p.collapsed = !p.collapsed;
                return true;
            }
            for (Row r : rows(c)) {
                if (mx < p.x || mx >= p.x + W || my < r.y() || my >= r.y() + ROW) continue;

                if (r.special() != null) {
                    Module sm = r.module();
                    if (r.special().equals("bind")) {
                        if (button == 0) listening = sm;
                        else if (button == 1) sm.key = -1;
                    } else if (button == 0) {
                        sm.setEnabled(false);
                        sm.holdMode = !sm.holdMode;
                    }
                    return true;
                }
                if (r.bool() != null) {
                    if (button == 0) r.bool().toggle();
                    return true;
                }
                if (r.integer() != null) {
                    if (button == 0) r.integer().increase();
                    else if (button == 1) r.integer().decrease();
                    return true;
                }

                Module m = r.module();
                if (button == 0) {
                    if (!m.holdMode) m.toggle();
                } else if (button == 1) {
                    if (!expanded.remove(m)) expanded.add(m);
                } else if (button == 2) {
                    listening = m;
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging != null) {
            dragging.x += (int) dragX;
            dragging.y += (int) dragY;
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Mth.clamp(scroll + (int) (scrollY * ROW * 2), -2000, 0);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int k = event.key();
        if (listening != null) {
            if (k == GLFW.GLFW_KEY_BACKSPACE || k == GLFW.GLFW_KEY_DELETE) {
                listening.key = -1;
            } else if (k != GLFW.GLFW_KEY_ESCAPE) {
                listening.key = k;
            }
            listening = null;
            return true;
        }
        if (searching && tab == 0) {
            boolean changed = true;
            if (k >= GLFW.GLFW_KEY_A && k <= GLFW.GLFW_KEY_Z) query += (char) ('a' + (k - GLFW.GLFW_KEY_A));
            else if (k >= GLFW.GLFW_KEY_0 && k <= GLFW.GLFW_KEY_9) query += (char) ('0' + (k - GLFW.GLFW_KEY_0));
            else if (k == GLFW.GLFW_KEY_SPACE) query += " ";
            else if (k == GLFW.GLFW_KEY_BACKSPACE) {
                if (!query.isEmpty()) query = query.substring(0, query.length() - 1);
            } else if (k == GLFW.GLFW_KEY_ESCAPE || k == GLFW.GLFW_KEY_ENTER) {
                searching = false;
                return true;
            } else changed = false;
            if (changed) {
                if (query.length() > 24) query = query.substring(0, 24);
                scroll = 0;
                return true;
            }
        }
        if (k == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            Jobi.guiKeyDown = true;
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void removed() {
        ModuleManager.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
