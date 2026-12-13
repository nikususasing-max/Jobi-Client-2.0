package com.jobi.client.modules;

import com.jobi.client.gui.Notifier;
import com.jobi.client.module.EspModule;
import com.jobi.client.render.EspBox;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Marks where a nearby player vanished (usually logging out or teleporting) so you can check the spot. */
public class LogoutSpots extends EspModule {
    private final Map<String, Vec3> lastSeen = new HashMap<>();
    private final Map<String, Vec3> spots = new HashMap<>();

    public LogoutSpots() {
        super("Logout Spots", "Draws a box where a player disappeared while close to you.");
    }

    @Override
    protected int interval() {
        return 5;
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        double limit = Math.max(16, mc.options.renderDistance().get() * 16 - 24);
        Map<String, Vec3> now = new HashMap<>();
        for (Player p : mc.level.players()) {
            if (p == mc.player) continue;
            String name = p.getName().getString();
            now.put(name, p.position());
            spots.remove(name);
        }
        for (Map.Entry<String, Vec3> e : lastSeen.entrySet()) {
            if (now.containsKey(e.getKey())) continue;
            Vec3 pos = e.getValue();
            if (pos.distanceTo(mc.player.position()) < limit) {
                spots.put(e.getKey(), pos);
                Notifier.push(e.getKey() + " vanished at " + (int) pos.x + ", " + (int) pos.y + ", " + (int) pos.z, 0xFFFFAA33);
            }
        }
        lastSeen.clear();
        lastSeen.putAll(now);
        for (Vec3 v : spots.values()) {
            out.add(new EspBox(new AABB(v.x - 0.3, v.y, v.z - 0.3, v.x + 0.3, v.y + 1.8, v.z + 0.3), 0xFFFFAA33));
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        lastSeen.clear();
        spots.clear();
    }
}
