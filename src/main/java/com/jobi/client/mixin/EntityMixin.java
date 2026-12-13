package com.jobi.client.mixin;

import com.jobi.client.module.ModuleManager;
import com.jobi.client.modules.Freecam;
import com.jobi.client.modules.Freelook;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    /** While Freecam or Freelook is active, mouse movement rotates the camera instead of the player. */
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void jobi$turn(double yRot, double xRot, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        Object self = this;
        if (self != mc.player && self != mc.getCameraEntity()) return;

        Freecam freecam = ModuleManager.get(Freecam.class);
        if (freecam != null && freecam.isEnabled()) {
            freecam.mouseTurn(yRot, xRot);
            ci.cancel();
            return;
        }
        if (self != mc.player) return;
        Freelook freelook = ModuleManager.get(Freelook.class);
        if (freelook != null && freelook.isEnabled()) {
            freelook.mouseTurn(yRot, xRot);
            ci.cancel();
        }
    }
}
