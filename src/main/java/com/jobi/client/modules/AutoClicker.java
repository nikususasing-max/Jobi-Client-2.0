package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;

/** Clicks the attack button for you at a steady rate while it is on. */
public class AutoClicker extends Module {
    private final IntSetting cps = integer("Clicks per second", 8, 1, 20, 1);
    private int timer = 0;
    private boolean down = false;

    public AutoClicker() {
        super("Auto Clicker", "Presses attack for you at a set clicks-per-second rate.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.screen != null) return;
        if (down) {
            mc.options.keyAttack.setDown(false);
            down = false;
            return;
        }
        int interval = Math.max(2, 20 / cps.get());
        if (++timer >= interval) {
            timer = 0;
            mc.options.keyAttack.setDown(true);
            down = true;
        }
    }

    @Override
    public void onDisable() {
        if (down) Minecraft.getInstance().options.keyAttack.setDown(false);
        down = false;
        timer = 0;
    }
}
