package com.jobi.client.mixin;

import com.jobi.client.module.ModuleManager;
import com.jobi.client.modules.Freecam;
import com.jobi.client.modules.Freelook;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Camera.class)
public abstract class CameraMixin {
    // Camera#setRotation(float yRot, float xRot) runs before the third-person offset is applied,
    // so changing its arguments keeps the camera orbiting correctly.
    @ModifyVariable(method = "setRotation", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float jobi$yaw(float yRot) {
        Freecam c = ModuleManager.get(Freecam.class);
        if (c != null && c.isEnabled()) return c.yaw;
        Freelook f = ModuleManager.get(Freelook.class);
        return f != null && f.isEnabled() ? f.yaw : yRot;
    }

    @ModifyVariable(method = "setRotation", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float jobi$pitch(float xRot) {
        Freecam c = ModuleManager.get(Freecam.class);
        if (c != null && c.isEnabled()) return c.pitch;
        Freelook f = ModuleManager.get(Freelook.class);
        return f != null && f.isEnabled() ? f.pitch : xRot;
    }

    // While Freecam is on, the camera position comes from Freecam itself (updated every frame).
    @ModifyVariable(method = "setPosition(DDD)V", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private double jobi$x(double x) {
        Freecam c = ModuleManager.get(Freecam.class);
        return c != null && c.isEnabled() ? c.frameEye().x : x;
    }

    @ModifyVariable(method = "setPosition(DDD)V", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private double jobi$y(double y) {
        Freecam c = ModuleManager.get(Freecam.class);
        return c != null && c.isEnabled() ? c.frameEye().y : y;
    }

    @ModifyVariable(method = "setPosition(DDD)V", at = @At("HEAD"), argsOnly = true, ordinal = 2, require = 0)
    private double jobi$z(double z) {
        Freecam c = ModuleManager.get(Freecam.class);
        return c != null && c.isEnabled() ? c.frameEye().z : z;
    }
}
