package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Climb walls by walking into them. */
public class Spider extends Module {
    public Spider() {
        super("Spider", "Climb up walls by walking into them.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player.horizontalCollision && !mc.options.keyShift.isDown()) {
            Vec3 v = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(v.x, 0.2, v.z);
        }
    }
}
