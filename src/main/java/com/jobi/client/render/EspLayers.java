package com.jobi.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.util.OptionalDouble;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * VERSION-SENSITIVE: the render pipeline API changes often between Minecraft versions.
 * Written against 1.21.10. If this file stops compiling on a newer version, this is the
 * only place that builds the "lines without depth test" layer.
 */
public final class EspLayers {
    private EspLayers() {}

    public static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
            .withLocation(ResourceLocation.fromNamespaceAndPath("jobi", "pipeline/esp_lines"))
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .build();

    public static final RenderType LINES = RenderType.create(
            "jobi_esp_lines",
            1536,
            false,
            false,
            PIPELINE,
            RenderType.CompositeState.builder()
                    .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.empty()))
                    .createCompositeState(false));
}
