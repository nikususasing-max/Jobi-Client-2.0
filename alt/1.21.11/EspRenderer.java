package com.jobi.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.jobi.client.gui.Notifier;
import com.jobi.client.module.ModuleManager;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * VERSION-SENSITIVE: world render events and Camera#position() have moved or been renamed
 * between versions. Newer versions also need a line width on each vertex. Everything that touches them is in this file.
 */
public final class EspRenderer {
    private static boolean failed = false;

    private EspRenderer() {}

    public static void init() {
        WorldRenderEvents.END_MAIN.register(EspRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (failed || mc.level == null || mc.player == null) return;

        List<EspBox> boxes = ModuleManager.collectBoxes();
        if (boxes.isEmpty()) return;

        try {
            MultiBufferSource consumers = context.consumers();
            PoseStack stack = context.matrices();
            Vec3 cam = mc.gameRenderer.getMainCamera().position();

            VertexConsumer vc = consumers.getBuffer(EspLayers.LINES);
            PoseStack.Pose pose = stack.last();
            Vec3 look = mc.player.getLookAngle();
            float sx = (float) (look.x * 0.5), sy = (float) (look.y * 0.5), sz = (float) (look.z * 0.5);
            for (EspBox box : boxes) {
                drawBox(pose, vc, box, cam);
                if (box.tracer()) {
                    Vec3 center = box.box().getCenter();
                    line(pose, vc, sx, sy, sz,
                            (float) (center.x - cam.x), (float) (center.y - cam.y), (float) (center.z - cam.z),
                            box.argb());
                }
            }

            if (consumers instanceof MultiBufferSource.BufferSource source) {
                source.endBatch(EspLayers.LINES);
            }
        } catch (RuntimeException | LinkageError e) {
            failed = true; // stop drawing instead of crashing the game
            Notifier.push("ESP drawing error: " + e, 0xFFFF5555);
            e.printStackTrace();
        }
    }

    private static void drawBox(PoseStack.Pose pose, VertexConsumer vc, EspBox b, Vec3 cam) {
        AABB a = b.box();
        float x1 = (float) (a.minX - cam.x), y1 = (float) (a.minY - cam.y), z1 = (float) (a.minZ - cam.z);
        float x2 = (float) (a.maxX - cam.x), y2 = (float) (a.maxY - cam.y), z2 = (float) (a.maxZ - cam.z);
        int c = b.argb();

        // bottom face
        line(pose, vc, x1, y1, z1, x2, y1, z1, c);
        line(pose, vc, x2, y1, z1, x2, y1, z2, c);
        line(pose, vc, x2, y1, z2, x1, y1, z2, c);
        line(pose, vc, x1, y1, z2, x1, y1, z1, c);
        // top face
        line(pose, vc, x1, y2, z1, x2, y2, z1, c);
        line(pose, vc, x2, y2, z1, x2, y2, z2, c);
        line(pose, vc, x2, y2, z2, x1, y2, z2, c);
        line(pose, vc, x1, y2, z2, x1, y2, z1, c);
        // pillars
        line(pose, vc, x1, y1, z1, x1, y2, z1, c);
        line(pose, vc, x2, y1, z1, x2, y2, z1, c);
        line(pose, vc, x2, y1, z2, x2, y2, z2, c);
        line(pose, vc, x1, y1, z2, x1, y2, z2, c);
    }

    private static void line(PoseStack.Pose pose, VertexConsumer vc,
                             float x1, float y1, float z1, float x2, float y2, float z2, int argb) {
        float dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len == 0) return;
        dx /= len;
        dy /= len;
        dz /= len;
        vc.addVertex(pose, x1, y1, z1).setColor(argb).setNormal(pose, dx, dy, dz).setLineWidth(2.0f);
        vc.addVertex(pose, x2, y2, z2).setColor(argb).setNormal(pose, dx, dy, dz).setLineWidth(2.0f);
    }
}
