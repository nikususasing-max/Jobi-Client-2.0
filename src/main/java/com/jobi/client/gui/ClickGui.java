package com.jobi.client.gui;

import com.jobi.client.Jobi;
import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import com.jobi.client.module.ModuleManager;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.HashSet;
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
    private static final int X = 20;
    private static final int W = 200;
    private static final int ROW = 16;
    private static final int TOP = 30;

    private final Set<Module> expanded = new HashSet<>();
    private Module listening;
    private int scroll = 0;

    private record Row(Module module, BoolSetting bool, IntSetting integer, int y) {}

    public ClickGui() {
        super(Component.literal("Jobi"));
    }

    private List<Row> rows() {
        List<Row> out = new ArrayList<>();
        int y = TOP + scroll;
        for (Module m : ModuleManager.all()) {
            out.add(new Row(m, null, null, y));
            y += ROW;
            if (expanded.contains(m)) {
                for (BoolSetting s : m.settings) {
                    out.add(new Row(m, s, null, y));
                    y += ROW;
                }
                for (IntSetting s : m.intSettings) {
                    out.add(new Row(m, null, s, y));
                    y += ROW;
                }
            }
        }
        return out;
    }

    private boolean visible(Row r) {
        return r.y() >= TOP - 4 && r.y() + ROW <= this.height - 20;
    }

    private static String keyName(int key) {
        return InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawString(this.font, "Jobi Client", X, 14, 0xFFFFC933);

        for (Row r : rows()) {
            if (!visible(r)) continue;
            boolean hover = mouseX >= X && mouseX < X + W && mouseY >= r.y() && mouseY < r.y() + ROW;
            if (r.bool() == null && r.integer() == null) {
                Module m = r.module();
                int bg = m.isEnabled() ? 0xE02E8B57 : (hover ? 0xE0404040 : 0xE0202020);
                g.fill(X, r.y(), X + W, r.y() + ROW - 1, bg);
                String label = m.name;
                if (m.holdMode) label += " (hold)";
                if (m.key != -1) label += "  [" + keyName(m.key) + "]";
                if (listening == m) label = m.name + "  press a key...";
                g.drawString(this.font, label, X + 4, r.y() + 4, 0xFFFFFFFF);
            } else if (r.bool() != null) {
                BoolSetting s = r.bool();
                int bg = s.get() ? 0xE0236B45 : (hover ? 0xE0383838 : 0xE0181818);
                g.fill(X + 8, r.y(), X + W, r.y() + ROW - 1, bg);
                g.drawString(this.font, s.name, X + 12, r.y() + 4, 0xFFDDDDDD);
            } else {
                IntSetting s = r.integer();
                int bg = hover ? 0xE0383838 : 0xE0181818;
                g.fill(X + 8, r.y(), X + W, r.y() + ROW - 1, bg);
                g.drawString(this.font, s.name + ": " + s.get(), X + 12, r.y() + 4, 0xFFFFD27A);
            }
        }

        g.drawString(this.font,
                "Left: toggle | Right: settings | Middle: bind | Scroll | R-Shift: close",
                X, this.height - 14, 0xFF999999);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int button = event.button();

        for (Row r : rows()) {
            if (!visible(r)) continue;
            if (mx < X || mx >= X + W || my < r.y() || my >= r.y() + ROW) continue;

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
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int minScroll = Math.min(0, this.height - TOP - 24 - rows().size() * ROW);
        scroll = Mth.clamp(scroll + (int) (scrollY * ROW), minScroll, 0);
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
