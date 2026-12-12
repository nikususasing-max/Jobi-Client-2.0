package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/** Attacks the closest valid target in reach whenever your weapon is charged. */
public class KillAura extends Module {
    private final IntSetting range = integer("Range (blocks)", 4, 1, 6, 1);
    private final BoolSetting players = bool("Players", true);
    private final BoolSetting mobs = bool("Hostile mobs", true);
    private final BoolSetting animals = bool("Animals", false);

    public KillAura() {
        super("Kill Aura", "Auto-attacks nearby targets (players, hostile mobs, animals).");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.gameMode == null || mc.player.isSpectator()) return;
        if (mc.player.getAttackStrengthScale(0.5f) < 1.0f) return;

        Entity best = null;
        double bestDist = range.get();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player || !(e instanceof LivingEntity le) || !le.isAlive()) continue;
            boolean ok = (players.get() && e instanceof Player)
                    || (mobs.get() && e instanceof Enemy)
                    || (animals.get() && e instanceof Animal);
            if (!ok) continue;
            double d = mc.player.distanceTo(e);
            if (d <= bestDist) {
                bestDist = d;
                best = e;
            }
        }
        if (best == null) return;
        mc.gameMode.attack(mc.player, best);
        mc.player.swing(InteractionHand.MAIN_HAND);
    }
}
