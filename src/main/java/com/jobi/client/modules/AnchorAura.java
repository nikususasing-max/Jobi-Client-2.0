package com.jobi.client.modules;

import com.jobi.client.gui.Notifier;
import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Anchor PvP: places a respawn anchor (two with "Double anchor") next to the nearest player, charges
 * them with glowstone, then detonates them. Anchors only explode outside the Nether.
 * Needs respawn anchors and glowstone in your hotbar.
 */
public class AnchorAura extends Module {
    private final BoolSetting doubleAnchor = bool("Double anchor", true);
    private final IntSetting delay = integer("Delay (ticks)", 1, 0, 10, 1);
    private final BoolSetting mobs = bool("Also target hostile mobs", true);
    private final IntSetting targetRange = integer("Target range", 6, 3, 8, 1);

    private final List<BlockPos> spots = new ArrayList<>();
    private int phase; // 0 idle, 1 placing, 2 charging, 3 detonating
    private int idx;
    private int cooldown;
    private int timeout;
    private int origSlot = -1;

    public AnchorAura() {
        super("Anchor Aura", "Places, charges and detonates respawn anchors (double anchor option).");
    }

    @Override
    public void onEnable() {
        reset();
    }

    private void reset() {
        spots.clear();
        phase = 0;
        idx = 0;
        timeout = 0;
    }

    private String status = "starting";
    private int wait;

    @Override
    public List<String> hudLines() {
        return List.of("Anchor Aura: " + status);
    }

    private void findSpots(Minecraft mc, LivingEntity t) {
        Vec3 eye = mc.player.getEyePosition();
        Vec3 aim = t.getEyePosition();
        BlockPos base = t.blockPosition();
        List<BlockPos> cands = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 2; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0 && dy <= 1) continue; // where the target stands
                    BlockPos s = base.offset(dx, dy, dz);
                    if (!mc.level.getBlockState(s).isAir()) continue;
                    if (HotbarUtil.supportFace(mc, s) == null) continue;
                    if (eye.distanceTo(Vec3.atCenterOf(s)) > 4.5) continue;
                    if (mc.player.position().distanceTo(Vec3.atCenterOf(s)) < 2.0) continue;
                    cands.add(s);
                }
            }
        }
        cands.sort((a, b) -> Double.compare(Vec3.atCenterOf(a).distanceTo(aim), Vec3.atCenterOf(b).distanceTo(aim)));
        spots.clear();
        int n = doubleAnchor.get() ? 2 : 1;
        for (int i = 0; i < cands.size() && spots.size() < n; i++) spots.add(cands.get(i));
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.gameMode == null || mc.screen != null) return;
        if (mc.level.dimension() == Level.NETHER) {
            Notifier.push("Anchor Aura: anchors do not explode in the Nether", 0xFFFF5555);
            setEnabled(false);
            return;
        }
        if (cooldown-- > 0) return;
        if (phase != 0 && timeout++ > 120) {
            reset();
            return;
        }

        if (phase == 0) {
            LivingEntity t = PvpTarget.nearest(mc, targetRange.get(), mobs.get());
            if (t == null) {
                status = "no target in range";
                return;
            }
            if (HotbarUtil.find(mc, s -> s.is(Items.RESPAWN_ANCHOR)) < 0) {
                status = "need respawn anchors in your hotbar";
                return;
            }
            if (HotbarUtil.find(mc, s -> s.is(Items.GLOWSTONE)) < 0) {
                status = "need glowstone in your hotbar";
                return;
            }
            findSpots(mc, t);
            if (spots.isEmpty()) {
                status = "no free spot next to " + t.getName().getString();
                return;
            }
            status = "working";
            wait = 0;
            origSlot = HotbarUtil.selected(mc);
            phase = 1;
            idx = 0;
            timeout = 0;
            return;
        }

        if (idx >= spots.size()) {
            idx = 0;
            phase++;
            if (phase > 3) {
                HotbarUtil.select(mc, origSlot);
                reset();
                cooldown = 20;
            }
            return;
        }
        BlockPos spot = spots.get(idx);

        if (phase == 1) {
            if (mc.level.getBlockState(spot).is(Blocks.RESPAWN_ANCHOR)) {
                idx++;
                return;
            }
            Direction face = HotbarUtil.supportFace(mc, spot);
            int slot = HotbarUtil.find(mc, s -> s.is(Items.RESPAWN_ANCHOR));
            if (face == null || slot < 0) {
                reset();
                return;
            }
            HotbarUtil.select(mc, slot);
            HotbarUtil.click(mc, spot.relative(face.getOpposite()), face);
            idx++;
            cooldown = delay.get();
        } else if (phase == 2) {
            int slot = HotbarUtil.find(mc, s -> s.is(Items.GLOWSTONE));
            if (!mc.level.getBlockState(spot).is(Blocks.RESPAWN_ANCHOR)) {
                if (wait++ < 12) return; // wait for the server to confirm the anchor
                wait = 0;
                idx++;
                return;
            }
            wait = 0;
            if (slot < 0) {
                idx++;
                return;
            }
            HotbarUtil.select(mc, slot);
            HotbarUtil.click(mc, spot, Direction.UP);
            idx++;
            cooldown = delay.get();
        } else {
            // detonate with anything that is not glowstone in hand
            int slot = HotbarUtil.find(mc, s -> !s.is(Items.GLOWSTONE));
            if (!mc.level.getBlockState(spot).is(Blocks.RESPAWN_ANCHOR)) {
                idx++;
                return;
            }
            if (slot < 0) {
                idx++;
                return;
            }
            HotbarUtil.select(mc, slot);
            HotbarUtil.click(mc, spot, Direction.UP);
            idx++;
            cooldown = delay.get();
        }
    }
}
