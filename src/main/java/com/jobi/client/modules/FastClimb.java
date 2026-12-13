package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class FastClimb extends Module {
    public FastClimb() {
        super("Fast Climb", "Climb ladders and vines faster while holding forward or jump.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player.onClimbable() && (mc.options.keyUp.isDown() || mc.options.keyJump.isDown())) {
            Vec3 v = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(v.x, 0.3, v.z);
        }
    }
}
