package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;

public class AutoRespawn extends Module {
    public AutoRespawn() {
        super("Auto Respawn", "Clicks Respawn the moment you die.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player.isDeadOrDying()) mc.player.respawn();
    }
}
