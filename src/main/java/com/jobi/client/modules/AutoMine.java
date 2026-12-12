package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.HitResult;

/** Holds left click for you while you look at a block, so you mine without tapping. */
public class AutoMine extends Module {
    private boolean pressing = false;

    public AutoMine() {
        super("Auto Mine", "Keeps mining the block you are looking at (hold-click for you).");
    }

    @Override
    public void onTick(Minecraft mc) {
        boolean block = mc.screen == null && mc.hitResult != null
                && mc.hitResult.getType() == HitResult.Type.BLOCK;
        if (block) {
            mc.options.keyAttack.setDown(true);
            pressing = true;
        } else if (pressing) {
            mc.options.keyAttack.setDown(false);
            pressing = false;
        }
    }

    @Override
    public void onDisable() {
        if (pressing) Minecraft.getInstance().options.keyAttack.setDown(false);
        pressing = false;
    }
}
