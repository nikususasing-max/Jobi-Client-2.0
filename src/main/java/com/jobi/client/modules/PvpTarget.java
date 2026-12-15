package com.jobi.client.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/** Picks the nearest player (and, optionally, hostile mob) for the crystal and anchor modules. */
public final class PvpTarget {
    private PvpTarget() {}

    public static LivingEntity nearest(Minecraft mc, double range, boolean mobs) {
        LivingEntity best = null;
        double bd = range;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player || !(e instanceof LivingEntity le) || !le.isAlive()) continue;
            boolean ok = (e instanceof Player p && !p.isSpectator()) || (mobs && e instanceof Enemy);
            if (!ok) continue;
            double d = mc.player.distanceTo(e);
            if (d <= bd) {
                bd = d;
                best = le;
            }
        }
        return best;
    }
}
