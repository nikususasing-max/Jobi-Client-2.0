package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Float on the surface of water instead of sinking. Hold Shift to dive. */
public class Jesus extends Module {
    public Jesus() {
        super("Jesus", "Float on top of water. Hold Shift to dive.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player.isInWater() && !mc.options.keyShift.isDown()) {
            Vec3 v = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(v.x, 0.11, v.z);
        }
    }
}
