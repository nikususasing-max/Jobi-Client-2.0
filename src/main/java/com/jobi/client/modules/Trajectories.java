package com.jobi.client.modules;

import com.jobi.client.module.EspModule;
import com.jobi.client.render.EspBox;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Predicts where a bow shot (full charge), ender pearl, snowball, egg or trident will land. */
public class Trajectories extends EspModule {
    public Trajectories() {
        super("Trajectories", "Shows the flight path of what you are holding: bow, pearl, trident, snowball.");
    }

    @Override
    protected int interval() {
        return 1;
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        ItemStack held = mc.player.getMainHandItem();
        Item item = held.getItem();
        double speed;
        double gravity;
        if (item == Items.BOW || item == Items.CROSSBOW) {
            speed = 3.0;
            gravity = 0.05;
        } else if (item == Items.TRIDENT) {
            speed = 2.5;
            gravity = 0.05;
        } else if (item == Items.ENDER_PEARL || item == Items.SNOWBALL || item == Items.EGG) {
            speed = 1.5;
            gravity = 0.03;
        } else {
            return;
        }

        Vec3 pos = mc.player.getEyePosition();
        Vec3 vel = mc.player.getLookAngle().scale(speed);
        for (int i = 0; i < 120; i++) {
            pos = pos.add(vel);
            vel = new Vec3(vel.x * 0.99, vel.y * 0.99 - gravity, vel.z * 0.99);
            BlockPos bp = BlockPos.containing(pos.x, pos.y, pos.z);
            if (!mc.level.getBlockState(bp).getCollisionShape(mc.level, bp).isEmpty()) {
                out.add(new EspBox(new AABB(pos.x - 0.25, pos.y - 0.25, pos.z - 0.25,
                        pos.x + 0.25, pos.y + 0.25, pos.z + 0.25), 0xFFFF4040));
                return;
            }
            if (i % 2 == 0) {
                out.add(new EspBox(new AABB(pos.x - 0.05, pos.y - 0.05, pos.z - 0.05,
                        pos.x + 0.05, pos.y + 0.05, pos.z + 0.05), 0xFFFFFFFF));
            }
        }
    }
}
