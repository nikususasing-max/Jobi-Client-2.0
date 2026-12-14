package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Items;

/** Places obsidian on the four sides of your feet, protecting you from crystal blasts. */
public class Surround extends Module {
    public Surround() {
        super("Surround", "Surrounds your feet with obsidian (needs obsidian in your hotbar).");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.gameMode == null || mc.screen != null || !mc.player.onGround()) return;
        int slot = HotbarUtil.find(mc, s -> s.is(Items.OBSIDIAN));
        if (slot < 0) return;
        BlockPos feet = mc.player.blockPosition();
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos spot = feet.relative(d);
            if (!mc.level.getBlockState(spot).isAir()) continue;
            BlockPos support = spot.below();
            if (mc.level.getBlockState(support).isAir()) continue;
            HotbarUtil.select(mc, slot);
            HotbarUtil.click(mc, support, Direction.UP);
            return; // one block per tick
        }
    }
}
