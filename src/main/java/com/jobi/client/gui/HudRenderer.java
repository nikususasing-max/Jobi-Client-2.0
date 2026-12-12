package com.jobi.client.gui;

import com.jobi.client.module.Module;
import com.jobi.client.module.ModuleManager;
import com.jobi.client.modules.HudModule;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * VERSION-SENSITIVE: HudRenderCallback is deprecated in newer Fabric API versions in favour of
 * HudElementRegistry. If it stops compiling, swap the registration in init().
 */
public final class HudRenderer {
    private HudRenderer() {}

    public static void init() {
        HudRenderCallback.EVENT.register((graphics, tickCounter) -> render(graphics));
    }

    private static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        Notifier.render(g);
        HudModule hud = ModuleManager.get(HudModule.class);
        if (hud == null || !hud.isEnabled()) return;

        Font font = mc.font;
        int y = 4;

        if (hud.watermark.get()) {
            g.drawString(font, "Jobi Client", 4, y, 0xFFFFC933);
            y += 11;
        }
        if (hud.fps.get()) {
            g.drawString(font, mc.getFps() + " FPS", 4, y, 0xFFFFFFFF);
            y += 10;
        }
        if (hud.coords.get()) {
            String xyz = "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
            g.drawString(font, xyz, 4, y, 0xFFFFFFFF);
            y += 10;
        }
        if (hud.finds.get()) {
            for (Module m : ModuleManager.all()) {
                if (!m.isEnabled()) continue;
                for (String line : m.hudLines()) {
                    g.drawString(font, line, 4, y, 0xFFA0FFA0);
                    y += 10;
                }
            }
        }
        if (hud.moduleList.get()) {
            List<String> names = new ArrayList<>();
            for (Module m : ModuleManager.all()) {
                if (m.isEnabled() && m != hud) names.add(m.name);
            }
            names.sort((a, b) -> Integer.compare(font.width(b), font.width(a)));
            int right = mc.getWindow().getGuiScaledWidth() - 4;
            int ry = 4;
            for (String name : names) {
                g.drawString(font, name, right - font.width(name), ry, 0xFFFFC933);
                ry += 10;
            }
        }
    }
}
