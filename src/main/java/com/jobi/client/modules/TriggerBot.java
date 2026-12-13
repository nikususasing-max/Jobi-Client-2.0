package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Attacks automatically the moment your crosshair is on a living entity and your weapon is charged. */
public class TriggerBot extends Module {
    public TriggerBot() {
        super("Trigger Bot", "Attacks whatever your crosshair is on once your weapon is charged.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.gameMode == null || mc.screen != null) return;
        if (mc.hitResult == null || mc.hitResult.getType() != HitResult.Type.ENTITY) return;
        if (mc.player.getAttackStrengthScale(0.5f) < 1.0f) return;
        if (((EntityHitResult) mc.hitResult).getEntity() instanceof LivingEntity target && target.isAlive()) {
            mc.gameMode.attack(mc.player, target);
            mc.player.swing(InteractionHand.MAIN_HAND);
        }
    }
}
