package com.jobi.client.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.jobi.client.gui.HudRenderer;
import com.jobi.client.modules.BaseFinder;
import com.jobi.client.modules.BedEsp;
import com.jobi.client.modules.BlockEsp;
import com.jobi.client.modules.ChunkFinder;
import com.jobi.client.modules.EntityEsp;
import com.jobi.client.modules.Freelook;
import com.jobi.client.modules.HudModule;
import com.jobi.client.modules.ItemEsp;
import com.jobi.client.modules.PlayerEsp;
import com.jobi.client.modules.StorageEsp;
import com.jobi.client.modules.SusChunkFinder;
import com.jobi.client.render.EspBox;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ModuleManager() {}

    public static void init() {
        MODULES.add(new HudModule());
        MODULES.add(new Freelook());
        MODULES.add(new PlayerEsp());
        MODULES.add(new ItemEsp());
        MODULES.add(new EntityEsp());
        MODULES.add(new StorageEsp());
        MODULES.add(new BedEsp());
        MODULES.add(new BlockEsp());
        MODULES.add(new ChunkFinder());
        MODULES.add(new SusChunkFinder());
        MODULES.add(new BaseFinder());

        get(HudModule.class).setEnabled(true); // on by default; a saved config can turn it off
        load();
        HudRenderer.init();
    }

    public static List<Module> all() {
        return MODULES;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Module> T get(Class<T> type) {
        for (Module m : MODULES) {
            if (type.isInstance(m)) return (T) m;
        }
        return null;
    }

    public static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            for (Module m : MODULES) {
                if (m.holdMode) m.setEnabled(false);
            }
            return;
        }

        long window = GLFW.glfwGetCurrentContext();
        for (Module m : MODULES) {
            if (m.key != -1) {
                boolean down = mc.screen == null && GLFW.glfwGetKey(window, m.key) == GLFW.GLFW_PRESS;
                if (m.holdMode) m.setEnabled(down);
                else if (down && !m.wasDown) m.toggle();
                m.wasDown = down;
            }
            if (m.isEnabled()) m.onTick(mc);
        }
    }

    public static List<EspBox> collectBoxes() {
        List<EspBox> out = new ArrayList<>();
        for (Module m : MODULES) {
            if (m.isEnabled() && m instanceof EspModule esp) out.addAll(esp.boxes());
        }
        return out;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("jobi.json");
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : MODULES) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled() && !m.holdMode);
            o.addProperty("key", m.key);
            JsonObject settings = new JsonObject();
            for (BoolSetting s : m.settings) settings.addProperty(s.name, s.get());
            for (IntSetting s : m.intSettings) settings.addProperty(s.name, s.get());
            o.add("settings", settings);
            root.add(m.name, o);
        }
        try {
            Files.writeString(file(), GSON.toJson(root));
        } catch (IOException ignored) {
        }
    }

    private static void load() {
        Path path = file();
        if (!Files.exists(path)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            for (Module m : MODULES) {
                JsonElement el = root.get(m.name);
                if (el == null || !el.isJsonObject()) continue;
                JsonObject o = el.getAsJsonObject();
                if (o.has("key")) m.key = o.get("key").getAsInt();
                if (o.has("settings")) {
                    JsonObject s = o.getAsJsonObject("settings");
                    for (BoolSetting setting : m.settings) {
                        if (s.has(setting.name)) setting.set(s.get(setting.name).getAsBoolean());
                    }
                    for (IntSetting setting : m.intSettings) {
                        if (s.has(setting.name)) setting.set(s.get(setting.name).getAsInt());
                    }
                }
                if (o.has("enabled") && !m.holdMode) m.setEnabled(o.get("enabled").getAsBoolean());
            }
        } catch (Exception ignored) {
        }
    }
}
