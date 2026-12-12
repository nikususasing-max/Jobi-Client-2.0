package com.jobi.client;

import com.jobi.client.gui.ClickGui;
import com.jobi.client.module.ModuleManager;
import com.jobi.client.render.EspRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class Jobi implements ClientModInitializer {
    public static final String ID = "jobi";

    /** Set by the GUI when it closes via the open key, so the same key press does not reopen it. */
    public static boolean guiKeyDown = false;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        EspRenderer.init();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ModuleManager.save());
    }

    private void tick(Minecraft mc) {
        // Raw GLFW polling keeps this independent of vanilla keybinding API changes between versions
        long window = GLFW.glfwGetCurrentContext();
        boolean down = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (down && !guiKeyDown && mc.screen == null && mc.level != null) {
            mc.setScreen(new ClickGui());
        }
        guiKeyDown = down;

        ModuleManager.tick(mc);
    }
}
