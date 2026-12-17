package xyz.revampes.Revamp.utility;

import java.util.Optional;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public enum ShaderPipelines {
    ;

    /**
     * Similar to the RENDERTYPE_LINES Snippet, but without fog.
     */
    public static final Snippet FOGLESS_LINES_SNIPPET = RenderPipeline
            .builder(RenderPipelines.LINES_SNIPPET)
            .withVertexShader(Identifier.parse("revampes:fogless_lines"))
            .withFragmentShader(Identifier.parse("revampes:fogless_lines"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .withVertexBinding(0,
                    DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
            .withPrimitiveTopology(PrimitiveTopology.LINES).buildSnippet();

    /**
     * Similar to the LINES ShaderPipeline, but with no fog.
     */
    public static final RenderPipeline DEPTH_TEST_LINES =
            RenderPipelines.register(RenderPipeline.builder(FOGLESS_LINES_SNIPPET)
                    .withLocation(
                            Identifier.parse("revampes:pipeline/depth_test_lines"))
                    .withDepthStencilState(DepthStencilState.DEFAULT).build());

    /**
     * Similar to the LINES ShaderPipeline, but with no depth test or fog.
     */
    public static final RenderPipeline ESP_LINES =
            RenderPipelines.register(RenderPipeline.builder(FOGLESS_LINES_SNIPPET)
                    .withLocation(Identifier.parse("revampes:pipeline/esp_lines"))
                    .withDepthStencilState(Optional.empty()).build());

    /**
     * Similar to the DEBUG_QUADS ShaderPipeline, but with culling enabled.
     */
    public static final RenderPipeline QUADS = RenderPipelines
            .register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(Identifier.parse("revampes:pipeline/quads"))
                    .withDepthStencilState(DepthStencilState.DEFAULT).build());

    /**
     * Similar to the DEBUG_QUADS ShaderPipeline, but with culling enabled
     * and no depth test.
     */
    public static final RenderPipeline ESP_QUADS = RenderPipelines
            .register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(Identifier.parse("revampes:pipeline/esp_quads"))
                    .withDepthStencilState(Optional.empty()).build());

    /**
     * Similar to the DEBUG_QUADS ShaderPipeline, but with no depth test.
     */
    public static final RenderPipeline ESP_QUADS_NO_CULLING = RenderPipelines
            .register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(Identifier.parse("revampes:pipeline/esp_quads"))
                    .withDepthStencilState(Optional.empty()).withCull(false).build());

    /**
     * Camera facing geometry written as an unordered triangle list, mirroring IQAddons'
     * {@code circleFilled*} pipelines (POSITION_COLOR, culling off).
     */
    public static final Snippet WORLD_TRIANGLES_SNIPPET = RenderPipeline
            .builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withCull(false)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .buildSnippet();

    public static final RenderPipeline WORLD_TRIANGLES = RenderPipelines.register(
            RenderPipeline.builder(WORLD_TRIANGLES_SNIPPET)
                    .withLocation(Identifier.parse("revampes:pipeline/world_triangles"))
                    .withDepthStencilState(DepthStencilState.DEFAULT)
                    .build());

    public static final RenderPipeline ESP_WORLD_TRIANGLES = RenderPipelines.register(
            RenderPipeline.builder(WORLD_TRIANGLES_SNIPPET)
                    .withLocation(Identifier.parse("revampes:pipeline/esp_world_triangles"))
                    .withDepthStencilState(Optional.empty())
                    .build());

    public static final RenderPipeline ENTITY_TRANSLUCENT_NO_DEPTH = RenderPipelines
            .register(copyWithoutDepth(RenderPipelines.ENTITY_TRANSLUCENT,
                    Identifier.parse("revampes:pipeline/entity_translucent_no_depth")));

    private static RenderPipeline copyWithoutDepth(RenderPipeline source, Identifier location) {
        RenderPipeline.Builder builder = RenderPipeline.builder()
                .withLocation(location)
                .withVertexShader(source.getVertexShader())
                .withFragmentShader(source.getFragmentShader())
                .withCull(source.isCull())
                .withPrimitiveTopology(source.getPrimitiveTopology())
                .withDepthStencilState(Optional.empty());

        ColorTargetState[] colorTargetStates = source.getColorTargetStates();
        for (int i = 0; i < colorTargetStates.length; i++) {
            ColorTargetState state = colorTargetStates[i];
            if (state == null) {
                builder.withUnusedColorTargetState(i);
            } else {
                builder.withColorTargetState(i, state);
            }
        }

        for (int i = 0; i < source.getVertexFormatBindings().length; i++) {
            builder.withVertexBinding(i, source.getVertexFormatBinding(i));
        }
        source.getBindGroupLayouts().forEach(builder::withBindGroupLayout);

        return builder.build();
    }
}
