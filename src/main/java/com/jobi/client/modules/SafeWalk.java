package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Sneaks for you at the edge of a block so you cannot walk off. */
public class SafeWalk extends Module {
    private boolean pressing = false;

    public SafeWalk() {
        super("Safe Walk", "Stops you at the edge of blocks by sneaking for you.");
    }

    @Override
    public void onTick(Minecraft mc) {
        Vec3 v = mc.player.getDeltaMovement();
        boolean edge = false;
        if (mc.player.onGround() && v.horizontalDistanceSqr() > 0.0004) {
            Vec3 dir = new Vec3(v.x, 0, v.z).normalize().scale(0.4);
            edge = mc.level.noCollision(mc.player, mc.player.getBoundingBox().move(dir.x, -0.6, dir.z));
        }
        if (edge) {
            mc.options.keyShift.setDown(true);
            pressing = true;
        } else if (pressing) {
            mc.options.keyShift.setDown(false);
            pressing = false;
        }
    }

    @Override
    public void onDisable() {
        if (pressing) Minecraft.getInstance().options.keyShift.setDown(false);
        pressing = false;
    }
}
