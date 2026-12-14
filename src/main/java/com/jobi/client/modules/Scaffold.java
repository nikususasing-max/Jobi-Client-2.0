package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;

/** Places a block under your feet as you walk, so you can bridge over gaps. Needs blocks in your hotbar. */
public class Scaffold extends Module {
    public Scaffold() {
        super("Scaffold", "Places blocks under you while you move (needs blocks in the hotbar).");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.gameMode == null || mc.screen != null) return;
        BlockPos spot = mc.player.blockPosition().below();
        if (!mc.level.getBlockState(spot).isAir()) return;
        Direction face = HotbarUtil.supportFace(mc, spot);
        if (face == null) return;
        int slot = HotbarUtil.find(mc, s -> s.getItem() instanceof BlockItem);
        if (slot < 0) return;
        HotbarUtil.select(mc, slot);
        HotbarUtil.click(mc, spot.relative(face.getOpposite()), face);
    }
}
