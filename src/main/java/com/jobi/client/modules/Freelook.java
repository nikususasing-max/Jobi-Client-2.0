package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class Freelook extends Module {
    public float yaw;
    public float pitch;

    private final BoolSetting thirdPerson = bool("Third person", true);
    private CameraType previousCamera;
    private float lockYaw;
    private float lockPitch;

    public Freelook() {
        super("Freelook", "Hold the key to look around without turning your player.");
        this.key = GLFW.GLFW_KEY_LEFT_ALT;
        this.holdMode = true;
    }

    @Override
    public void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        yaw = mc.player.getYRot();
        pitch = mc.player.getXRot();
        lockYaw = yaw;
        lockPitch = pitch;
        if (thirdPerson.get()) {
            previousCamera = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (previousCamera != null) {
            mc.options.setCameraType(previousCamera);
            previousCamera = null;
        }
    }

    @Override
    public void onTick(Minecraft mc) {
        // keep your real rotation fixed, whatever input source tries to turn it
        mc.player.setYRot(lockYaw);
        mc.player.setXRot(lockPitch);
    }

    /** Called from EntityMixin with raw mouse deltas instead of turning the player. */
    public void mouseTurn(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Mth.clamp(pitch + (float) dy * 0.15f, -90.0f, 90.0f);
    }
}
