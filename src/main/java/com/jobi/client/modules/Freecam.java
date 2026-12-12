package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/**
 * Detaches the camera from your player. Fly around with WASD, Space (up) and Shift (down) while your
 * player stands still. The server never sees the camera move. Toggle with the bound key.
 */
public class Freecam extends Module {
    public float yaw;
    public float pitch;

    private final IntSetting speed = integer("Speed", 3, 1, 10, 1);

    private Vec3 pos = Vec3.ZERO;
    private Vec3 vel = Vec3.ZERO;
    private long lastTick = 0;
    private CameraType previousCamera;
    private ClientInput savedInput;
    private final ClientInput blank = new ClientInput() {};

    public Freecam() {
        super("Freecam", "Fly the camera around while your player stays put.");
        this.key = GLFW.GLFW_KEY_LEFT_ALT;
    }

    @Override
    public void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        pos = mc.player.getEyePosition();
        vel = Vec3.ZERO;
        yaw = mc.player.getYRot();
        pitch = mc.player.getXRot();
        lastTick = System.nanoTime();
        previousCamera = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && savedInput != null && mc.player.input == blank) {
            mc.player.input = savedInput;
        }
        savedInput = null;
        if (previousCamera != null) {
            mc.options.setCameraType(previousCamera);
            previousCamera = null;
        }
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player.input != blank) {
            savedInput = mc.player.input;
            mc.player.input = blank; // the real player gets no movement input
        }

        double s = speed.get() * 0.2;
        double fwd = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
        double side = (mc.options.keyLeft.isDown() ? 1 : 0) - (mc.options.keyRight.isDown() ? 1 : 0);
        double up = (mc.options.keyJump.isDown() ? 1 : 0) - (mc.options.keyShift.isDown() ? 1 : 0);

        double yawRad = Math.toRadians(yaw);
        double sin = Mth.sin((float) yawRad);
        double cos = Mth.cos((float) yawRad);
        vel = new Vec3((-sin * fwd + cos * side) * s, up * s, (cos * fwd + sin * side) * s);
        pos = pos.add(vel);
        lastTick = System.nanoTime();
    }

    /** Smoothly extrapolated camera position, so movement is not choppy at 20 ticks per second. */
    public Vec3 cameraPos() {
        double t = Mth.clamp((System.nanoTime() - lastTick) / 50_000_000.0, 0.0, 1.0);
        return pos.add(vel.scale(t));
    }

    /** Called from EntityMixin with raw mouse deltas instead of turning the player. */
    public void mouseTurn(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Mth.clamp(pitch + (float) dy * 0.15f, -90.0f, 90.0f);
    }
}
