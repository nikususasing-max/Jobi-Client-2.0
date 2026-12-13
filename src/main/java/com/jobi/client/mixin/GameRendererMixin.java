package com.jobi.client.mixin;

import com.jobi.client.module.ModuleManager;
import com.jobi.client.modules.Freecam;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    // Freecam: keep the field of view at your FOV setting, so it never zooms like a lens.
    // Two variants because the return type differs between Minecraft versions; require = 0 means the
    // one that does not exist is simply skipped.
    @Inject(method = "getFov(Lnet/minecraft/client/Camera;FZ)F", at = @At("RETURN"), cancellable = true, require = 0)
    private void jobi$fovFloat(Camera camera, float partialTick, boolean useFovSetting,
                               CallbackInfoReturnable<Float> cir) {
        Freecam c = ModuleManager.get(Freecam.class);
        if (c != null && c.isEnabled() && useFovSetting) {
            cir.setReturnValue((float) (int) Minecraft.getInstance().options.fov().get());
        }
    }

    @Inject(method = "getFov(Lnet/minecraft/client/Camera;FZ)D", at = @At("RETURN"), cancellable = true, require = 0)
    private void jobi$fovDouble(Camera camera, float partialTick, boolean useFovSetting,
                                CallbackInfoReturnable<Double> cir) {
        Freecam c = ModuleManager.get(Freecam.class);
        if (c != null && c.isEnabled() && useFovSetting) {
            cir.setReturnValue((double) (int) Minecraft.getInstance().options.fov().get());
        }
    }
}
