package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Hold jump in the air to keep rising. */
public class Jetpack extends Module {
    private final IntSetting power = integer("Power", 4, 1, 10, 1);

    public Jetpack() {
        super("Jetpack", "Hold jump in mid-air to fly upward.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.screen != null || mc.player.onGround() || !mc.options.keyJump.isDown()) return;
        Vec3 v = mc.player.getDeltaMovement();
        mc.player.setDeltaMovement(v.x, Math.min(0.1 * power.get(), v.y + 0.1), v.z);
        mc.player.fallDistance = 0;
    }
}
