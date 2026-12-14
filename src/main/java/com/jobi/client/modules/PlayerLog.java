package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/** Disconnects when another player comes within range. Handy when you are at a base you want to keep hidden. */
public class PlayerLog extends Module {
    private final IntSetting range = integer("Range (blocks)", 40, 5, 128, 5);

    public PlayerLog() {
        super("Player Log", "Disconnects if another player comes within range.");
    }

    @Override
    public void onTick(Minecraft mc) {
        for (Player p : mc.level.players()) {
            if (p == mc.player || p.isSpectator()) continue;
            if (mc.player.distanceTo(p) <= range.get()) {
                setEnabled(false);
                mc.player.connection.getConnection().disconnect(
                        Component.literal("Jobi Player Log: " + p.getName().getString() + " came near"));
                return;
            }
        }
    }
}
