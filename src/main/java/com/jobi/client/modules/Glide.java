package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Falls slowly, like a feather fall. */
public class Glide extends Module {
    public Glide() {
        super("Glide", "Slows your fall.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player.onGround() || mc.player.isFallFlying() || mc.player.isInWater()) return;
        Vec3 v = mc.player.getDeltaMovement();
        if (v.y < -0.1) mc.player.setDeltaMovement(v.x, -0.1, v.z);
    }
}
