package com.jobi.client.modules;

import com.jobi.client.module.Module;
import com.jobi.client.module.ModuleManager;
import org.lwjgl.glfw.GLFW;

/** One key press turns every module off and hides the HUD, so your screen looks like plain Minecraft. */
public class Panic extends Module {
    public Panic() {
        super("Panic", "Press the key to switch off every module and hide the HUD at once.");
        this.key = GLFW.GLFW_KEY_END;
    }

    @Override
    public void onEnable() {
        for (Module m : ModuleManager.all()) {
            if (m != this) m.setEnabled(false);
        }
        setEnabled(false);
    }
}
