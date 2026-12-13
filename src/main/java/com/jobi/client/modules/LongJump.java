package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class LongJump extends Module {
    private final IntSetting power = integer("Power", 3, 1, 10, 1);
    private boolean wasOnGround = true;

    public LongJump() {
        super("Long Jump", "Jump much farther forward.");
    }

    @Override
    public void onTick(Minecraft mc) {
        Vec3 v = mc.player.getDeltaMovement();
        if (wasOnGround && !mc.player.onGround() && v.y > 0.2 && mc.options.keyJump.isDown()) {
            double f = 1.0 + power.get() * 0.25;
            mc.player.setDeltaMovement(v.x * f, v.y, v.z * f);
        }
        wasOnGround = mc.player.onGround();
    }
}
