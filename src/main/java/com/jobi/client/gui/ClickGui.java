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
    private static final int W = 118;
    private static final int GAP = 4;
    private static final int ROW = 13;
    private static final int HEAD = 15;

    private static class Panel {
        int x, y;
        boolean collapsed;
    }

    private static final Map<Category, Panel> PANELS = new EnumMap<>(Category.class);

    private final Set<Module> expanded = new HashSet<>();
    private Module listening;
    private Panel dragging;
    private int scroll = 0;

    private record Row(Module module, BoolSetting bool, IntSetting integer, int y, String special) {}

    public ClickGui() {
        super(Component.literal("Jobi"));
    }

    @Override
    protected void init() {
        int i = 0;
        for (Category c : Category.values()) {
            Panel p = PANELS.computeIfAbsent(c, k -> new Panel());
            if (p.x == 0 && p.y == 0) {
                p.x = 6 + i * (W + GAP);
                p.y = 22;
            }
            i++;
        }
    }

    private List<Module> modulesIn(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : ModuleManager.all()) {
            if (m.category == c) out.add(m);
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

    private void text(GuiGraphics g, String s, int x, int y, int color, int width) {
        g.drawString(this.font, this.font.plainSubstrByWidth(s, width), x, y, color);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);

        String tabs = "Modules   Config   GUI   HUD   Friends";
        int tw = this.font.width(tabs) + 12;
        g.fill(this.width / 2 - tw / 2, 2, this.width / 2 + tw / 2, 15, 0xE0301050);
        g.drawString(this.font, tabs, this.width / 2 - tw / 2 + 6, 5, 0xFFE0C0FF);

        for (Category c : Category.values()) {
            Panel p = PANELS.get(c);
            int hy = p.y + scroll;
            g.fill(p.x, hy, p.x + W, hy + HEAD - 1, 0xF09B30E8);
            g.drawCenteredString(this.font, c.title, p.x + W / 2, hy + 3, 0xFFFFFFFF);
            g.drawString(this.font, p.collapsed ? "+" : "-", p.x + W - 10, hy + 3, 0xFFFFFFFF);

            for (Row r : rows(c)) {
                boolean hover = mouseX >= p.x && mouseX < p.x + W && mouseY >= r.y() && mouseY < r.y() + ROW;
                if (r.special() != null) {
                    Module m = r.module();
                    g.fill(p.x + 4, r.y(), p.x + W, r.y() + ROW, hover ? 0xE0302838 : 0xE0100C16);
                    String label = r.special().equals("bind")
                            ? (listening == m ? "Press a key... (Esc cancels)"
                                    : "Keybind: " + (m.key == -1 ? "none" : keyName(m.key)))
                            : "Mode: " + (m.holdMode ? "hold" : "toggle");
                    text(g, label, p.x + 7, r.y() + 3, 0xFF9FD8FF, W - 12);
                } else if (r.bool() == null && r.integer() == null) {
                    Module m = r.module();
                    int bg = m.isEnabled() ? 0xE0702AB0 : (hover ? 0xE0383048 : 0xE0181420);
                    g.fill(p.x, r.y(), p.x + W, r.y() + ROW, bg);
                    String label = m.name;
                    if (m.holdMode) label += " (hold)";
                    if (m.key != -1) label += " [" + keyName(m.key) + "]";
                    if (listening == m) label = "press a key...";
                    g.drawCenteredString(this.font, this.font.plainSubstrByWidth(label, W - 6),
                            p.x + W / 2, r.y() + 3, m.isEnabled() ? 0xFFFFFFFF : 0xFFD8D0E8);
                } else if (r.bool() != null) {
                    BoolSetting s = r.bool();
                    int bg = s.get() ? 0xE02A6A45 : (hover ? 0xE0302838 : 0xE0100C16);
                    g.fill(p.x + 4, r.y(), p.x + W, r.y() + ROW, bg);
                    text(g, s.name, p.x + 7, r.y() + 3, 0xFFDDDDDD, W - 12);
                } else {
                    IntSetting s = r.integer();
                    g.fill(p.x + 4, r.y(), p.x + W, r.y() + ROW, hover ? 0xE0302838 : 0xE0100C16);
                    text(g, s.name + ": " + s.get(), p.x + 7, r.y() + 3, 0xFFFFD27A, W - 12);
                }
            }
        }

        g.drawString(this.font,
                "Left: toggle | Right: settings (set keybind there) | Drag titles | R-Shift: close",
                6, this.height - 11, 0xFF999999);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int button = event.button();

        for (Category c : Category.values()) {
            Panel p = PANELS.get(c);
            int hy = p.y + scroll;
            if (mx >= p.x && mx < p.x + W && my >= hy && my < hy + HEAD) {
                if (button == 0) dragging = p;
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
