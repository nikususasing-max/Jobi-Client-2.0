package com.jobi.client.render;

import net.minecraft.world.phys.AABB;

/** A box in world coordinates with an ARGB colour. When tracer is set, a line is drawn to it. */
public record EspBox(AABB box, int argb, boolean tracer) {
    public EspBox(AABB box, int argb) {
        this(box, argb, false);
    }

    public EspBox withTracer() {
        return new EspBox(box, argb, true);
    }
}
