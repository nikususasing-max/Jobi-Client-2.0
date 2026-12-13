package com.jobi.client.modules;

import com.jobi.client.gui.Notifier;
import com.jobi.client.module.Module;
import java.util.List;
import net.minecraft.client.Minecraft;

/** Remembers where you last died and shows the coordinates and distance on the HUD. */
public class DeathPoint extends Module {
    private boolean wasDead = false;
    private boolean has = false;
    private double dx, dy, dz;
    private List<String> lines = List.of();

    public DeathPoint() {
        super("Death Point", "Shows the coordinates and distance of your last death on the HUD.");
    }

    @Override
    public void onTick(Minecraft mc) {
        boolean dead = mc.player.isDeadOrDying();
        if (dead && !wasDead) {
            dx = mc.player.getX();
            dy = mc.player.getY();
            dz = mc.player.getZ();
            has = true;
            Notifier.push("Died at " + (int) dx + ", " + (int) dy + ", " + (int) dz, 0xFFFF5555);
        }
        wasDead = dead;
        if (has) {
            long dist = Math.round(Math.sqrt(mc.player.distanceToSqr(dx, dy, dz)));
            lines = List.of("Death: " + (int) dx + " " + (int) dy + " " + (int) dz + " (" + dist + "m)");
        }
    }

    @Override
    public void onDisable() {
        lines = List.of();
    }

    @Override
    public List<String> hudLines() {
        return lines;
    }
}
