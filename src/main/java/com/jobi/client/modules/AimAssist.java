package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Gently turns your view toward the nearest target. Never snaps, so it only helps your own aim. */
public class AimAssist extends Module {
    private final IntSetting range = integer("Range (blocks)", 6, 2, 12, 1);
    private final IntSetting fov = integer("Field of view", 90, 20, 180, 10);
    private final IntSetting strength = integer("Strength", 3, 1, 10, 1);
    private final BoolSetting players = bool("Players", true);
    private final BoolSetting mobs = bool("Hostile mobs", true);

    public AimAssist() {
        super("Aim Assist", "Smoothly nudges your aim toward nearby targets.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.screen != null) return;
        Vec3 eye = mc.player.getEyePosition();
        Entity best = null;
        double bestAngle = fov.get() / 2.0;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player || !(e instanceof LivingEntity le) || !le.isAlive()) continue;
            if (!((players.get() && e instanceof Player) || (mobs.get() && e instanceof Enemy))) continue;
            if (mc.player.distanceTo(e) > range.get()) continue;
            Vec3 d = e.getBoundingBox().getCenter().subtract(eye);
            float ty = (float) (Mth.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0f;
            double dy = Mth.wrapDegrees(ty - mc.player.getYRot());
            if (Math.abs(dy) < bestAngle) {
                bestAngle = Math.abs(dy);
                best = e;
            }
        }
        if (best == null) return;
        Vec3 d = best.getBoundingBox().getCenter().subtract(eye);
        double flat = Math.sqrt(d.x * d.x + d.z * d.z);
        float ty = (float) (Mth.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0f;
        float tp = (float) -(Mth.atan2(d.y, flat) * 180.0 / Math.PI);
        float step = strength.get() * 0.6f;
        float dyaw = Mth.clamp(Mth.wrapDegrees(ty - mc.player.getYRot()), -step, step);
        float dpitch = Mth.clamp(tp - mc.player.getXRot(), -step, step);
        mc.player.setYRot(mc.player.getYRot() + dyaw);
        mc.player.setXRot(Mth.clamp(mc.player.getXRot() + dpitch, -90.0f, 90.0f));
    }
}
