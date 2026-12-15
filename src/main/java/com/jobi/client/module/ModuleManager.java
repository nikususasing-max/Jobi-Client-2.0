package com.jobi.client.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.jobi.client.gui.HudRenderer;
import com.jobi.client.gui.Notifier;
import com.jobi.client.modules.*;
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
        reg(new HudModule(), Category.MISC);
        reg(new KillAura(), Category.COMBAT);
        reg(new TriggerBot(), Category.COMBAT);
        reg(new AutoClicker(), Category.COMBAT);
        reg(new BowAimbot(), Category.COMBAT);
        reg(new AutoTotem(), Category.COMBAT);
        reg(new AutoRespawn(), Category.PLAYER);
        reg(new AntiAfk(), Category.PLAYER);
        reg(new DeathPoint(), Category.PLAYER);
        reg(new Warnings(), Category.PLAYER);
        reg(new Sneak(), Category.PLAYER);
        reg(new AutoEat(), Category.PLAYER);
        reg(new Reach(), Category.PLAYER);
        reg(new NoFall(), Category.PLAYER);
        reg(new Panic(), Category.MISC);
        reg(new CoordSnapper(), Category.MISC);
        reg(new Sprint(), Category.MOVEMENT);
        reg(new AutoJump(), Category.MOVEMENT);
        reg(new AutoWalk(), Category.MOVEMENT);
        reg(new Fly(), Category.MOVEMENT);
        reg(new Speed(), Category.MOVEMENT);
        reg(new Step(), Category.MOVEMENT);
        reg(new HighJump(), Category.MOVEMENT);
        reg(new AirJump(), Category.MOVEMENT);
        reg(new Spider(), Category.MOVEMENT);
        reg(new Jesus(), Category.MOVEMENT);
        reg(new LongJump(), Category.MOVEMENT);
        reg(new FastClimb(), Category.MOVEMENT);
        reg(new ElytraBoost(), Category.MOVEMENT);
        reg(new AntiVoid(), Category.MOVEMENT);
        reg(new Parkour(), Category.MOVEMENT);
        reg(new SafeWalk(), Category.MOVEMENT);
        reg(new Freelook(), Category.RENDER);
        reg(new Freecam(), Category.RENDER);
        reg(new Xray(), Category.RENDER);
        reg(new PortalEsp(), Category.RENDER);
        reg(new UtilityEsp(), Category.RENDER);
        reg(new FarmEsp(), Category.RENDER);
        reg(new Glide(), Category.MOVEMENT);
        reg(new Jetpack(), Category.MOVEMENT);
        reg(new WaterSpeed(), Category.MOVEMENT);
        reg(new AutoLog(), Category.PLAYER);
        reg(new SpawnerEsp(), Category.RENDER);
        reg(new AimAssist(), Category.COMBAT);
        reg(new CrystalAura(), Category.COMBAT);
        reg(new AutoArmor(), Category.COMBAT);
        reg(new ShieldBreaker(), Category.COMBAT);
        reg(new AnchorAura(), Category.COMBAT);
        reg(new Surround(), Category.COMBAT);
        reg(new ChestStealer(), Category.WORLD);
        reg(new Scaffold(), Category.MOVEMENT);
        reg(new ItemCounter(), Category.MISC);
        reg(new PlayerLog(), Category.PLAYER);
        reg(new Fullbright(), Category.RENDER);
        reg(new PlayerEsp(), Category.RENDER);
        reg(new ItemEsp(), Category.RENDER);
        reg(new EntityEsp(), Category.RENDER);
        reg(new StorageEsp(), Category.RENDER);
        reg(new BedEsp(), Category.RENDER);
        reg(new BlockEsp(), Category.RENDER);
        reg(new RedstoneEsp(), Category.RENDER);
        reg(new ValuableEsp(), Category.RENDER);
        reg(new StructureEsp(), Category.RENDER);
        reg(new BaseBlocksEsp(), Category.RENDER);
        reg(new LightOverlay(), Category.RENDER);
        reg(new HoleEsp(), Category.RENDER);
        reg(new HazardEsp(), Category.RENDER);
        reg(new NetherEsp(), Category.RENDER);
        reg(new ChunkBorders(), Category.RENDER);
        reg(new NatureEsp(), Category.RENDER);
        reg(new LogoutSpots(), Category.RENDER);
        reg(new TunnelEsp(), Category.RENDER);
        reg(new Trajectories(), Category.RENDER);
        reg(new Breadcrumbs(), Category.RENDER);
        reg(new AutoMine(), Category.WORLD);
        reg(new PlayerDetector(), Category.MISC);
        reg(new ChunkFinder(), Category.WORLD);
        reg(new SusChunkFinder(), Category.WORLD);
        reg(new BaseFinder(), Category.WORLD);

        for (Macro m : Macro.presets()) reg(m, Category.MACRO);
        for (Macro m : MacroFile.load()) reg(m, Category.MACRO);

        get(HudModule.class).setEnabled(true); // on by default; a saved config can turn it off
        load();
        HudRenderer.init();
    }

    private static void reg(Module m, Category c) {
        m.category = c;
        MODULES.add(m);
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
                if (m.holdMode) {
                    if (down) m.holdGrace = 4;
                    else if (m.holdGrace > 0) m.holdGrace--;
                    m.setEnabled(down || m.holdGrace > 0);
                }
                else if (down && !m.wasDown) m.toggle();
                m.wasDown = down;
            }
            if (m.isEnabled()) {
                try {
                    m.onTick(mc);
                } catch (RuntimeException | LinkageError e) {
                    // a broken module is switched off and reported instead of crashing the game
                    m.setEnabled(false);
                    Notifier.push(m.name + " crashed: " + e, 0xFFFF5555);
                    e.printStackTrace();
                }
            }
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
            o.addProperty("hold", m.holdMode);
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
                if (o.has("hold")) m.holdMode = o.get("hold").getAsBoolean();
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
