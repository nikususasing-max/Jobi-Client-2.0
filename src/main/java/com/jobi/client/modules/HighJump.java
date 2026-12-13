package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class HighJump extends Module {
    private final IntSetting power = integer("Power", 3, 1, 10, 1);
    private boolean wasOnGround = true;

    public HighJump() {
        super("High Jump", "Jump much higher while holding the jump key.");
    }

    @Override
    public void onTick(Minecraft mc) {
        Vec3 v = mc.player.getDeltaMovement();
        if (wasOnGround && !mc.player.onGround() && v.y > 0.2 && mc.options.keyJump.isDown()) {
            mc.player.setDeltaMovement(v.x, v.y + power.get() * 0.15, v.z);
        }
        wasOnGround = mc.player.onGround();
    }
}
