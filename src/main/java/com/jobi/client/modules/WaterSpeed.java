package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Swim faster. */
public class WaterSpeed extends Module {
    private final IntSetting boost = integer("Boost %", 20, 5, 60, 5);

    public WaterSpeed() {
        super("Water Speed", "Makes you swim faster.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (!mc.player.isInWater()) return;
        double f = 1.0 + boost.get() / 100.0;
        Vec3 v = mc.player.getDeltaMovement();
        mc.player.setDeltaMovement(v.x * f, v.y, v.z * f);
    }
}
