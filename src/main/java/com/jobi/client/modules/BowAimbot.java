package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** While you draw a bow, turns your aim to the nearest player and leads the shot. */
public class BowAimbot extends Module {
    public BowAimbot() {
        super("Bow Aimbot", "Aims your bow at the nearest player while you draw it.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (!mc.player.isUsingItem() || !mc.player.getUseItem().is(Items.BOW)) return;

        Player best = null;
        double bestD = 60;
        for (Player p : mc.level.players()) {
            if (p == mc.player || p.isSpectator() || !p.isAlive()) continue;
            double d = mc.player.distanceTo(p);
            if (d < bestD) {
                bestD = d;
                best = p;
            }
        }
        if (best == null) return;

        double flight = bestD / 2.8;
        Vec3 aim = best.getEyePosition().add(best.getDeltaMovement().scale(flight));
        Vec3 eye = mc.player.getEyePosition();
        double dx = aim.x - eye.x;
        double dz = aim.z - eye.z;
        double dy = aim.y - eye.y + 0.0125 * flight * flight;
        double horiz = Math.sqrt(dx * dx + dz * dz);
        mc.player.setYRot((float) Math.toDegrees(Math.atan2(-dx, dz)));
        mc.player.setXRot((float) -Math.toDegrees(Math.atan2(dy, horiz)));
    }
}
