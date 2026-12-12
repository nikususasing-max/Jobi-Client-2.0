package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;

public class AutoWalk extends Module {
    public AutoWalk() {
        super("Auto Walk", "Holds the forward key for you.");
    }

    @Override
    public void onTick(Minecraft mc) {
        mc.options.keyUp.setDown(true);
    }

    @Override
    public void onDisable() {
        Minecraft.getInstance().options.keyUp.setDown(false);
    }
}
