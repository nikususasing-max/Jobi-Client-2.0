package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Longer reach on your side. The server still decides what actually hits. */
public class Reach extends Module {
    private final IntSetting entityRange = integer("Entity reach", 4, 3, 6, 1);
    private final IntSetting blockRange = integer("Block reach", 6, 5, 8, 1);

    public Reach() {
        super("Reach", "Extends how far you can hit entities and mine or place blocks.");
    }

    private static void set(AttributeInstance a, double v) {
        if (a != null) a.setBaseValue(v);
    }

    @Override
    public void onTick(Minecraft mc) {
        set(mc.player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE), entityRange.get());
        set(mc.player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE), blockRange.get());
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        set(mc.player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE), 3.0);
        set(mc.player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE), 4.5);
    }
}
