package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;

/** Holds jump for you while you move on the ground. */
public class AutoJump extends Module {
    private boolean pressing = false;

    public AutoJump() {
        super("Auto Jump", "Jumps constantly while you are moving.");
    }

    @Override
    public void onTick(Minecraft mc) {
        boolean moving = mc.options.keyUp.isDown() || mc.options.keyDown.isDown()
                || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown();
        if (moving && mc.player.onGround()) {
            mc.options.keyJump.setDown(true);
            pressing = true;
        } else if (pressing) {
            mc.options.keyJump.setDown(false);
            pressing = false;
        }
    }

    @Override
    public void onDisable() {
        if (pressing) Minecraft.getInstance().options.keyJump.setDown(false);
        pressing = false;
    }
}
