package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.Module;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Shows how many totems, crystals and other PvP items you are carrying on the HUD. */
public class ItemCounter extends Module {
    private final BoolSetting totems = bool("Totems", true);
    private final BoolSetting crystals = bool("End crystals", true);
    private final BoolSetting gapples = bool("Golden apples", true);
    private final BoolSetting anchors = bool("Anchors and glowstone", false);
    private final BoolSetting obsidian = bool("Obsidian", false);
    private final BoolSetting pearls = bool("Ender pearls", false);
    private List<String> lines = List.of();

    public ItemCounter() {
        super("Item Counter", "HUD counts of totems, crystals and other PvP items.");
    }

    private static int count(Minecraft mc, Item item) {
        int n = 0;
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getItem(i).is(item)) n += mc.player.getInventory().getItem(i).getCount();
        }
        if (mc.player.getOffhandItem().is(item)) n += mc.player.getOffhandItem().getCount();
        return n;
    }

    @Override
    public void onTick(Minecraft mc) {
        List<String> out = new ArrayList<>();
        if (totems.get()) out.add("Totems: " + count(mc, Items.TOTEM_OF_UNDYING));
        if (crystals.get()) out.add("Crystals: " + count(mc, Items.END_CRYSTAL));
        if (gapples.get()) {
            out.add("Gapples: " + (count(mc, Items.GOLDEN_APPLE) + count(mc, Items.ENCHANTED_GOLDEN_APPLE)));
        }
        if (anchors.get()) {
            out.add("Anchors: " + count(mc, Items.RESPAWN_ANCHOR) + "  Glowstone: " + count(mc, Items.GLOWSTONE));
        }
        if (obsidian.get()) out.add("Obsidian: " + count(mc, Items.OBSIDIAN));
        if (pearls.get()) out.add("Pearls: " + count(mc, Items.ENDER_PEARL));
        lines = out;
    }

    @Override
    public void onDisable() {
        lines = List.of();
    }

    @Override
    public List<String> hudLines() {
        return lines;
    }
}
