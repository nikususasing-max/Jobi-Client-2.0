package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/** When a nearby player is blocking with a shield, swaps to an axe and hits to disable it. */
public class ShieldBreaker extends Module {
    private final IntSetting range = integer("Range (blocks)", 3, 1, 4, 1);
    private int back = -1;
    private int cooldown;

    public ShieldBreaker() {
        super("Shield Breaker", "Axes the shield of players who are blocking.");
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (back >= 0 && mc.player != null) HotbarUtil.select(mc, back);
        back = -1;
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.gameMode == null || mc.screen != null) return;
        if (back >= 0) { // the tick after the hit, go back to the weapon
            HotbarUtil.select(mc, back);
            back = -1;
            return;
        }
        if (cooldown-- > 0) return;
        for (Player p : mc.level.players()) {
            if (p == mc.player || !p.isAlive() || !p.isBlocking()) continue;
            if (mc.player.distanceTo(p) > range.get()) continue;
            int axe = HotbarUtil.find(mc, s -> s.is(ItemTags.AXES));
            if (axe < 0) return;
            back = HotbarUtil.selected(mc);
            HotbarUtil.select(mc, axe);
            mc.gameMode.attack(mc.player, p);
            mc.player.swing(InteractionHand.MAIN_HAND);
            cooldown = 10;
            return;
        }
    }
}
