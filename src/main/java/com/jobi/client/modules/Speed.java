package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class Speed extends Module {
    private final IntSetting boost = integer("Boost (%)", 30, 5, 100, 5);

    public Speed() {
        super("Speed", "Moves faster on the ground while you hold a movement key.");
    }

    @Override
    public void onTick(Minecraft mc) {
        boolean moving = mc.options.keyUp.isDown() || mc.options.keyDown.isDown()
                || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown();
        if (!moving || !mc.player.onGround()) return;
        Vec3 v = mc.player.getDeltaMovement();
        double f = 1.0 + boost.get() / 100.0;
        mc.player.setDeltaMovement(v.x * f, v.y, v.z * f);
    }
}
