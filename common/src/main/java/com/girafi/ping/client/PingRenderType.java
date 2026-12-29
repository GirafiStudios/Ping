package com.girafi.ping.client;

import com.girafi.ping.Constants;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public class PingRenderType {
    public static final RenderPipeline PING_PIPELINE = pipeline("ping")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .build();
    private static final Map<OitStage, RenderPipeline> OIT_PIPELINES = new EnumMap<>(Map.of(
            OitStage.DEPTH_BOUNDS, oitPipeline("ping_oit_depth_bounds", RenderPipelines.OIT_DEPTH_BOUNDS_SNIPPET),
            OitStage.TRANSMITTANCE, oitPipeline("ping_oit_transmittance", RenderPipelines.OIT_TRANSMITTANCE_SNIPPET),
            OitStage.ACCUMULATE, oitPipeline("ping_oit_accumulate", RenderPipelines.OIT_ACCUMULATE_SNIPPET)
    ));
    private static final Function<Identifier, RenderType> PING = Util.memoize(
            texture -> {
                RenderSetup renderSetup = RenderSetup.builder(stage -> stage == null ? PING_PIPELINE : OIT_PIPELINES.get(stage))
                        .withTexture("Sampler0", texture)
                        .sortOnUpload()
                        .createRenderSetup();
                return RenderType.create("ping", renderSetup);
            }
    );

    public static RenderType ping(Identifier identifier) {
        return PING.apply(identifier);
    }

    private static RenderPipeline.Builder pipeline(String name) {
        return RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withLocation(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "pipeline/" + name))
                .withVertexShader("core/position_tex_color")
                .withFragmentShader(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "core/ping"))
                .withCull(false);
    }

    private static RenderPipeline oitPipeline(String name, RenderPipeline.Snippet stageSnippet) {
        return pipeline(name)
                .withSnippet(stageSnippet)
                .withDepthStencilState(Optional.empty())
                .build();
    }
}
