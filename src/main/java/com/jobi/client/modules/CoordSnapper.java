package com.jobi.client.modules;

import com.jobi.client.gui.Notifier;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;

/** Copies your coordinates to the clipboard each time you switch it on. */
public class CoordSnapper extends Module {
    public CoordSnapper() {
        super("Coord Snapper", "Copies your XYZ to the clipboard when you turn it on.");
    }

    @Override
    public void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        String xyz = mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
        mc.keyboardHandler.setClipboard(xyz);
        Notifier.push("Copied coords: " + xyz, 0xFF88DDFF);
        setEnabled(false);
    }
}
