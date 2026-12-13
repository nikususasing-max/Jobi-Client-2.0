package com.jobi.client.modules;

import com.jobi.client.module.EspModule;
import com.jobi.client.render.EspBox;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Leaves a trail of small markers where you walked, so you can find your way back. */
public class Breadcrumbs extends EspModule {
    private final Deque<Vec3> trail = new ArrayDeque<>();

    public Breadcrumbs() {
        super("Breadcrumbs", "Draws a trail of markers behind you to follow back.");
    }

    @Override
    protected int interval() {
        return 10;
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        Vec3 p = mc.player.position();
        if (trail.isEmpty() || trail.peekLast().distanceToSqr(p) > 4.0) trail.addLast(p);
        while (trail.size() > 300) trail.removeFirst();
        for (Vec3 v : trail) {
            out.add(new EspBox(new AABB(v.x - 0.1, v.y + 0.05, v.z - 0.1, v.x + 0.1, v.y + 0.25, v.z + 0.1), 0xFFFFFFFF));
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        trail.clear();
    }
}
