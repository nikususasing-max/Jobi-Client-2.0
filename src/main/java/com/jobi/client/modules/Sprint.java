package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;

public class Sprint extends Module {
    public Sprint() {
        super("Sprint", "Sprints automatically while you walk forward.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.options.keyUp.isDown() && !mc.player.horizontalCollision
                && mc.player.getFoodData().getFoodLevel() > 6 && !mc.player.isUsingItem()) {
            mc.player.setSprinting(true);
        }
    }
}
