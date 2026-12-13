package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;

public class Sneak extends Module {
    private boolean pressing = false;

    public Sneak() {
        super("Sneak", "Keeps you sneaking.");
    }

    @Override
    public void onTick(Minecraft mc) {
        mc.options.keyShift.setDown(true);
        pressing = true;
    }

    @Override
    public void onDisable() {
        if (pressing) Minecraft.getInstance().options.keyShift.setDown(false);
        pressing = false;
    }
}
