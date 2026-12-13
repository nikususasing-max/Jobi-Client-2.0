package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Leaves the server when your health gets too low. */
public class AutoLog extends Module {
    private final IntSetting health = integer("Health (half hearts)", 6, 1, 19, 1);

    public AutoLog() {
        super("Auto Log", "Disconnects when your health drops to the limit.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player.getHealth() <= health.get() && mc.player.isAlive()) {
            setEnabled(false);
            mc.player.connection.getConnection().disconnect(Component.literal("Jobi Auto Log: health low"));
        }
    }
}
