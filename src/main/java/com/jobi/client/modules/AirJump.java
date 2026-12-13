package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Lets you jump again while in the air. */
public class AirJump extends Module {
    private boolean wasDown = false;

    public AirJump() {
        super("Air Jump", "Press jump in mid-air to jump again.");
    }

    @Override
    public void onTick(Minecraft mc) {
        boolean down = mc.options.keyJump.isDown();
        if (down && !wasDown && !mc.player.onGround() && !mc.player.isInWater()) {
            Vec3 v = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(v.x, 0.42, v.z);
            mc.player.fallDistance = 0;
        }
        wasDown = down;
    }
}
