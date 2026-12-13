package com.jobi.client.module;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

public abstract class Module {
    public final String name;
    public final String description;
    public final List<BoolSetting> settings = new ArrayList<>();
    public final List<IntSetting> intSettings = new ArrayList<>();

    /** GLFW key code, or -1 when unbound. */
    public int key = -1;
    /** Hold modules are active only while their key is held down. */
    public boolean holdMode = false;
    /** Which menu column this module lives in. Set by ModuleManager. */
    public Category category = Category.MISC;

    boolean wasDown = false;
    /** Ticks a hold module stays on after its key is released, so flickering key input does not make it twitch. */
    int holdGrace = 0;
    private boolean enabled = false;

    protected Module(String name, String description) {
        this.name = name;
        this.description = description;
    }

    protected BoolSetting bool(String name, boolean defaultValue) {
        BoolSetting setting = new BoolSetting(name, defaultValue);
        settings.add(setting);
        return setting;
    }

    protected IntSetting integer(String name, int defaultValue, int min, int max, int step) {
        IntSetting setting = new IntSetting(name, defaultValue, min, max, step);
        intSettings.add(setting);
        return setting;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean on) {
        if (on == enabled) return;
        enabled = on;
        if (on) onEnable();
        else onDisable();
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void onEnable() {}

    public void onDisable() {}

    public void onTick(Minecraft mc) {}

    /** Lines shown on the HUD while this module is enabled. */
    public List<String> hudLines() {
        return List.of();
    }
}
