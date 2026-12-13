package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

/** Tells the server you are on the ground while falling, so you take no fall damage. */
public class NoFall extends Module {
    public NoFall() {
        super("No Fall", "Prevents fall damage.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player.isFallFlying() || mc.player.getAbilities().flying) return;
        if (mc.player.fallDistance > 2.0f && !mc.player.onGround()) {
            mc.player.connection.send(new ServerboundMovePlayerPacket.StatusOnly(true, mc.player.horizontalCollision));
            mc.player.fallDistance = 0;
        }
    }
}
