package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.Module;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Hides ordinary blocks and only draws ores (and optionally spawners, chests). The block-face hook is
 * in BlockMixin. Turning it on or off rebuilds the world meshes, so expect a short freeze.
 */
public class Xray extends Module {
    private final BoolSetting ores = bool("Ores", true);
    private final BoolSetting debris = bool("Ancient debris", true);
    private final BoolSetting spawners = bool("Spawners and vaults", true);
    private final BoolSetting storage = bool("Chests", true);
    private final BoolSetting valuable = bool("Valuable blocks", false);
    private final Map<Block, Boolean> cache = new ConcurrentHashMap<>();
    private boolean savedCull = true;

    public Xray() {
        super("Xray", "See only ores and other valuables; everything else is hidden.");
    }

    /** Called from the mesher thread, so it must be cheap and thread safe. */
    public boolean visible(BlockState state) {
        return cache.computeIfAbsent(state.getBlock(), this::test);
    }

    private boolean test(Block b) {
        String id = BuiltInRegistries.BLOCK.getKey(b).getPath();
        if (ores.get() && id.endsWith("_ore")) return true;
        if (debris.get() && id.equals("ancient_debris")) return true;
        if (spawners.get() && (id.equals("spawner") || id.equals("trial_spawner") || id.equals("vault"))) return true;
        if (storage.get() && (id.equals("chest") || id.equals("trapped_chest") || id.equals("ender_chest")
                || id.equals("barrel") || id.endsWith("shulker_box"))) return true;
        return valuable.get() && (id.equals("diamond_block") || id.equals("emerald_block")
                || id.equals("netherite_block") || id.equals("gold_block") || id.equals("beacon")
                || id.equals("raw_gold_block") || id.equals("raw_iron_block") || id.equals("raw_copper_block"));
    }

    private void rebuild(Minecraft mc) {
        cache.clear();
        if (mc.levelRenderer != null) mc.levelRenderer.allChanged();
    }

    @Override
    public void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        savedCull = mc.smartCull;
        mc.smartCull = false; // otherwise sections behind solid rock are never drawn
        rebuild(mc);
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        mc.smartCull = savedCull;
        rebuild(mc);
    }
}
