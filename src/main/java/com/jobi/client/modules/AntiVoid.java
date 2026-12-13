package com.jobi.client.modules;

import com.jobi.client.gui.Notifier;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Bounces you back up if you fall below the world in the overworld. */
public class AntiVoid extends Module {
    public AntiVoid() {
        super("Anti Void", "Pushes you upward if you fall into the void.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player.getY() < -62 && !mc.player.onGround()) {
            Vec3 v = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(v.x, 1.0, v.z);
            Notifier.push("Anti Void saved you", 0xFF55FF55);
        }
    }
}
