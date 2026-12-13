package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/** Jumps for you right at the edge of a block while you run forward. */
public class Parkour extends Module {
    private boolean pressing = false;

    public Parkour() {
        super("Parkour", "Jumps automatically at the edge of blocks while you run.");
    }

    @Override
    public void onTick(Minecraft mc) {
        boolean edge = false;
        if (mc.options.keyUp.isDown() && mc.player.onGround() && !mc.options.keyShift.isDown()) {
            double yaw = Math.toRadians(mc.player.getYRot());
            double dx = -Mth.sin((float) yaw) * 0.35;
            double dz = Mth.cos((float) yaw) * 0.35;
            edge = mc.level.noCollision(mc.player, mc.player.getBoundingBox().move(dx, -1.0, dz));
        }
        if (edge) {
            mc.options.keyJump.setDown(true);
            pressing = true;
        } else if (pressing) {
            mc.options.keyJump.setDown(false);
            pressing = false;
        }
    }

    @Override
    public void onDisable() {
        if (pressing) Minecraft.getInstance().options.keyJump.setDown(false);
        pressing = false;
    }
}
