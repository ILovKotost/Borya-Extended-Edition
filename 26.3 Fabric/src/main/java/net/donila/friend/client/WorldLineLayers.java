package net.donila.friend.client;

import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import net.donila.friend.McFriend;
import net.donila.friend.client.mixin.RenderLayerInvoker;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/** Two line passes for the existing route and placement overlays. */
final class WorldLineLayers {
    static final RenderType THROUGH = through();
    static final RenderType VISIBLE = RenderTypes.linesTranslucentNoDepthWrite();

    private WorldLineLayers() {}

    private static RenderType through() {
        RenderPipeline base = RenderPipelines.LINES_TRANSLUCENT_NO_DEPTH_WRITE;
        var builder = RenderPipeline.builder()
            .withLocation(McFriend.id("pipeline/overlay_lines_through"))
            .withVertexShader(base.getShaders().get(ShaderType.VERTEX))
            .withFragmentShader(base.getShaders().get(ShaderType.FRAGMENT))
            .withColorTargetState(base.getColorTargetStates().getFirst())
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
            .withCull(false)
            .withPrimitiveTopology(base.getPrimitiveTopology())
            .withVertexBinding(0, base.getVertexFormatBinding(0));
        base.getBindGroupLayouts().forEach(builder::withBindGroupLayout);
        return RenderLayerInvoker.create("mcfriend_overlay_lines_through",
            RenderSetup.builder(builder.build()).sortOnUpload().createRenderSetup());
    }
}
