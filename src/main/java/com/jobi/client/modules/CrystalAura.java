package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Crystal PvP helper: places end crystals next to the nearest player and breaks crystals near them. */
public class CrystalAura extends Module {
    private final BoolSetting place = bool("Place crystals", true);
    private final BoolSetting breakIt = bool("Break crystals", true);
    private final BoolSetting mobs = bool("Also target hostile mobs", true);
    private final BoolSetting autoSwitch = bool("Auto switch to crystals", true);
    private final IntSetting targetRange = integer("Target range", 10, 3, 14, 1);
    private final IntSetting delay = integer("Delay (ticks)", 1, 0, 10, 1);
    private final IntSetting minSelf = integer("Min distance from you", 2, 0, 6, 1);
    private int cooldown;

    public CrystalAura() {
        super("Crystal Aura", "Places and breaks end crystals around the nearest player.");
    }

    private String status = "starting";

    @Override
    public List<String> hudLines() {
        return List.of("Crystal Aura: " + status);
    }

    @Override
    public void onEnable() {
        status = "starting";
    }

    private boolean crystalAt(Minecraft mc, BlockPos base) {
        AABB box = new AABB(base.getX(), base.getY() + 1, base.getZ(), base.getX() + 1, base.getY() + 3, base.getZ() + 1);
        return !mc.level.getEntitiesOfClass(EndCrystal.class, box).isEmpty();
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.gameMode == null || mc.screen != null) return;
        if (cooldown-- > 0) return;
        LivingEntity t = PvpTarget.nearest(mc, targetRange.get(), mobs.get());
        if (t == null) {
            status = "no target in range";
            return;
        }
        Vec3 eye = mc.player.getEyePosition();

        if (breakIt.get()) {
            for (Entity e : mc.level.entitiesForRendering()) {
                if (!(e instanceof EndCrystal) || !e.isAlive()) continue;
                // the server only accepts hits within about 3 blocks
                if (e.getBoundingBox().distanceToSqr(eye) > 2.9 * 2.9 || e.distanceTo(t) > 7.0) continue;
                mc.gameMode.attack(mc.player, e);
                mc.player.swing(InteractionHand.MAIN_HAND);
                cooldown = delay.get();
                return;
            }
        }

        if (!place.get()) {
            status = "breaking only";
            return;
        }
        InteractionHand hand = null;
        if (mc.player.getOffhandItem().is(Items.END_CRYSTAL)) hand = InteractionHand.OFF_HAND;
        else if (mc.player.getMainHandItem().is(Items.END_CRYSTAL)) hand = InteractionHand.MAIN_HAND;
        else if (autoSwitch.get()) {
            int slot = HotbarUtil.find(mc, s -> s.is(Items.END_CRYSTAL));
            if (slot >= 0) {
                HotbarUtil.select(mc, slot);
                hand = InteractionHand.MAIN_HAND;
            }
        }
        if (hand == null) {
            status = "no end crystals in your hotbar";
            return;
        }

        BlockPos base = mc.player.blockPosition();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -5; dx <= 5; dx++) {
            for (int dy = -4; dy <= 3; dy++) {
                for (int dz = -5; dz <= 5; dz++) {
                    p.set(base.getX() + dx, base.getY() + dy, base.getZ() + dz);
                    BlockState s = mc.level.getBlockState(p);
                    if (!s.is(Blocks.OBSIDIAN) && !s.is(Blocks.BEDROCK)) continue;
                    Vec3 top = new Vec3(p.getX() + 0.5, p.getY() + 1.0, p.getZ() + 0.5);
                    if (eye.distanceTo(top) > 4.5) continue;
                    if (top.distanceTo(mc.player.position()) < minSelf.get()) continue;
                    if (!mc.level.getBlockState(p.above()).isAir()) continue;
                    if (!mc.level.getBlockState(p.above(2)).isAir()) continue;
                    double d = top.distanceTo(t.position());
                    if (d > 7.0 || d >= bestDist) continue;
                    if (crystalAt(mc, p)) continue;
                    bestDist = d;
                    best = p.immutable();
                }
            }
        }
        if (best == null) {
            status = "no obsidian/bedrock spot near " + t.getName().getString();
            return;
        }
        status = "placing near " + t.getName().getString();
        Vec3 hit = new Vec3(best.getX() + 0.5, best.getY() + 1.0, best.getZ() + 0.5);
        mc.gameMode.useItemOn(mc.player, hand, new BlockHitResult(hit, Direction.UP, best, false));
        mc.player.swing(hand);
        cooldown = delay.get();
    }
}
