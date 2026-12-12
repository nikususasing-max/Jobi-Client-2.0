package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

/** Swings and nudges your view every 10 seconds so idle kickers think you are active. */
public class AntiAfk extends Module {
    private int timer = 0;
    private boolean flip = false;

    public AntiAfk() {
        super("Anti AFK", "Swings and turns slightly every 10 seconds.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (++timer < 200) return;
        timer = 0;
        flip = !flip;
        mc.player.swing(InteractionHand.MAIN_HAND);
        mc.player.setYRot(mc.player.getYRot() + (flip ? 5.0f : -5.0f));
    }
}
