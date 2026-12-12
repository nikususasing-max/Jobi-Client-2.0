package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.EspModule;
import com.jobi.client.render.EspBox;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public class PlayerEsp extends EspModule {
    private final BoolSetting hudList = bool("Show nearby list on HUD", true);
    private List<String> lines = List.of();

    public PlayerEsp() {
        super("Player ESP", "Draws a box around other players through walls.");
    }

    @Override
    protected int interval() {
        return 1;
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        List<Player> others = new ArrayList<>();
        for (Player p : mc.level.players()) {
            if (p == mc.player || p.isSpectator()) continue;
            others.add(p);
            out.add(new EspBox(p.getBoundingBox(), 0xFFFFFFFF));
        }

        if (!hudList.get()) {
            lines = List.of();
            return;
        }
        others.sort(Comparator.comparingDouble((Player p) -> mc.player.distanceTo(p)));
        List<String> next = new ArrayList<>();
        for (int i = 0; i < Math.min(5, others.size()); i++) {
            Player p = others.get(i);
            next.add(p.getName().getString() + "  " + Math.round(mc.player.distanceTo(p)) + "m");
        }
        lines = next;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        lines = List.of();
    }

    @Override
    public List<String> hudLines() {
        return lines;
    }
}
