package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Walk up blocks without jumping by raising your step height. */
public class Step extends Module {
    private final IntSetting height = integer("Height (blocks)", 2, 1, 5, 1);

    public Step() {
        super("Step", "Walk up whole blocks without jumping.");
    }

    @Override
    public void onTick(Minecraft mc) {
        AttributeInstance a = mc.player.getAttribute(Attributes.STEP_HEIGHT);
        if (a != null) a.setBaseValue(height.get() + 0.1);
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        AttributeInstance a = mc.player.getAttribute(Attributes.STEP_HEIGHT);
        if (a != null) a.setBaseValue(0.6);
    }
}
