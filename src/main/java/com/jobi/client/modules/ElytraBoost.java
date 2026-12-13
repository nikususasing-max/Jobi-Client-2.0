package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** While gliding, hold jump to speed up in the direction you look. */
public class ElytraBoost extends Module {
    private final IntSetting power = integer("Power", 3, 1, 10, 1);

    public ElytraBoost() {
        super("Elytra Boost", "Hold jump while gliding to accelerate forward.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player.isFallFlying() && mc.options.keyJump.isDown()) {
            Vec3 look = mc.player.getLookAngle();
            mc.player.setDeltaMovement(mc.player.getDeltaMovement().add(look.scale(power.get() * 0.02)));
        }
    }
}
