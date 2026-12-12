package com.jobi.client.mixin;

import com.jobi.client.module.ModuleManager;
import com.jobi.client.modules.Freecam;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    @ModifyVariable(method = "setRotation", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float jobi$yaw(float yRot) {
        Freecam f = ModuleManager.get(Freecam.class);
        return f != null && f.isEnabled() ? f.yaw : yRot;
    }

    @ModifyVariable(method = "setRotation", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float jobi$pitch(float xRot) {
        Freecam f = ModuleManager.get(Freecam.class);
        return f != null && f.isEnabled() ? f.pitch : xRot;
    }

    /** After the camera has been set up on the player, move it to the freecam position. */
    @Inject(method = "setup", at = @At("RETURN"))
    private void jobi$position(CallbackInfo ci) {
        Freecam f = ModuleManager.get(Freecam.class);
        if (f != null && f.isEnabled()) {
            Vec3 p = f.cameraPos();
            setPosition(p.x, p.y, p.z);
        }
    }
}
