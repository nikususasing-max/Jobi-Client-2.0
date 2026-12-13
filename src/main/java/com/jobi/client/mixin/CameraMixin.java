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
}
