package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Creative-style flight by setting your velocity. Most servers kick for this. */
public class Fly extends Module {
    private final IntSetting speed = integer("Speed", 3, 1, 10, 1);

    public Fly() {
        super("Fly", "Fly with WASD, Space to go up, Shift to go down.");
    }

    @Override
    public void onTick(Minecraft mc) {
        double s = speed.get() * 0.1;
        double fwd = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
        double side = (mc.options.keyLeft.isDown() ? 1 : 0) - (mc.options.keyRight.isDown() ? 1 : 0);
        double up = (mc.options.keyJump.isDown() ? 1 : 0) - (mc.options.keyShift.isDown() ? 1 : 0);

        double yaw = Math.toRadians(mc.player.getYRot());
        double sin = Mth.sin((float) yaw);
        double cos = Mth.cos((float) yaw);
        double vx = (-sin * fwd + cos * side) * s;
        double vz = (cos * fwd + sin * side) * s;
        mc.player.setDeltaMovement(new Vec3(vx, up * s, vz));
        mc.player.fallDistance = 0;
    }
}
