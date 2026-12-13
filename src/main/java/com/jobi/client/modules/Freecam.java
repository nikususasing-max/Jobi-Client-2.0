package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.ClientInput;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/**
 * Detaches the camera from your player. A hidden marker entity becomes the camera, so no game code is
 * patched. Fly with WASD, Space (up) and Shift (down); your player stands still.
 */
public class Freecam extends Module {
    private final IntSetting speed = integer("Speed", 3, 1, 10, 1);

    public float yaw;
    public float pitch;
    private Vec3 eye = Vec3.ZERO;
    private ArmorStand stand;
    private ClientLevel standLevel;
    private CameraType previousCamera;
    private ClientInput savedInput;
    private final ClientInput blank = new ClientInput() {};

    public Freecam() {
        super("Freecam", "Fly the camera around while your player stays put.");
        this.key = GLFW.GLFW_KEY_F6;
    }

    @Override
    public void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        eye = mc.player.getEyePosition();
        lastNs = 0;
        yaw = mc.player.getYRot();
        pitch = mc.player.getXRot();
        previousCamera = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        makeStand(mc);
    }

    private void makeStand(Minecraft mc) {
        standLevel = mc.level;
        stand = new ArmorStand(EntityType.ARMOR_STAND, mc.level);
        place(true);
        mc.setCameraEntity(stand);
    }

    private void place(boolean snap) {
        if (!snap) stand.setOldPosAndRot();
        stand.setPos(eye.x, eye.y - stand.getEyeHeight(), eye.z);
        stand.setYRot(yaw);
        stand.setXRot(pitch);
        if (snap) stand.setOldPosAndRot();
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.setCameraEntity(mc.player);
            if (savedInput != null && mc.player.input == blank) mc.player.input = savedInput;
        }
        savedInput = null;
        stand = null;
        if (previousCamera != null) {
            mc.options.setCameraType(previousCamera);
            previousCamera = null;
        }
    }

    @Override
    public void onTick(Minecraft mc) {
        if (stand == null || standLevel != mc.level) makeStand(mc);
        if (mc.getCameraEntity() != stand) mc.setCameraEntity(stand);
        if (mc.player.input != blank) {
            savedInput = mc.player.input;
            mc.player.input = blank; // the real player gets no movement input
        }

        place(false);
    }

    private long lastNs = 0;

    /** Current camera position. Moves the camera a little each frame, so flying is smooth at any frame rate. */
    public Vec3 frameEye() {
        long now = System.nanoTime();
        if (lastNs == 0 || now - lastNs > 500_000_000L) lastNs = now;
        if (now - lastNs < 2_000_000L) return eye;
        double dt = (now - lastNs) / 1.0e9;
        lastNs = now;
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) return eye;

        double s = speed.get() * 4.0 * dt;
        double fwd = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
        double side = (mc.options.keyLeft.isDown() ? 1 : 0) - (mc.options.keyRight.isDown() ? 1 : 0);
        double up = (mc.options.keyJump.isDown() ? 1 : 0) - (mc.options.keyShift.isDown() ? 1 : 0);
        double yr = Math.toRadians(yaw), pr = Math.toRadians(pitch);
        double lx = -Math.sin(yr) * Math.cos(pr), ly = -Math.sin(pr), lz = Math.cos(yr) * Math.cos(pr);
        double dx = lx * fwd + Math.cos(yr) * side;
        double dy = ly * fwd + up;
        double dz = lz * fwd + Math.sin(yr) * side;
        eye = eye.add(dx * s, dy * s, dz * s);
        return eye;
    }

    public boolean isCamera(Object entity) {
        return stand != null && entity == stand;
    }

    /** Called from EntityMixin with raw mouse deltas instead of turning the player. */
    public void mouseTurn(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Mth.clamp(pitch + (float) dy * 0.15f, -90.0f, 90.0f);
        if (stand != null) {
            // apply right away (not only on the next tick) so looking around is smooth
            stand.setYRot(yaw);
            stand.setXRot(pitch);
            stand.yRotO = yaw;
            stand.xRotO = pitch;
        }
    }
}
