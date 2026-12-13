package net.donila.friend.client.skills;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.donila.friend.McFriend;
import net.donila.friend.client.mixin.GuiTextureInvoker;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import org.joml.Matrix4f;

final class SkillArtwork {
    private static final RenderPipeline OVER = pipeline("over",
        new BlendFunction(BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_ALPHA));
    private static final RenderPipeline ADD = pipeline("add",
        new BlendFunction(BlendFactor.ONE, BlendFactor.ONE));
    private static final RenderPipeline MULTIPLY = pipeline("multiply",
        new BlendFunction(BlendFactor.DST_COLOR, BlendFactor.ONE_MINUS_SRC_ALPHA,
            BlendFactor.ZERO, BlendFactor.ONE));

    private SkillArtwork() {}

    private static RenderPipeline pipeline(String name, BlendFunction blend) {
        return net.minecraft.client.renderer.RenderPipelines.register(RenderPipeline.builder(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED_SNIPPET)
            .withLocation(McFriend.id("pipeline/skill_art_" + name))
            .withColorTargetState(new com.mojang.renderpearl.api.pipeline.ColorTargetState(blend))
            .build());
    }

    static void draw(net.minecraft.client.gui.GuiGraphicsExtractor context, Matrix4f transform, net.minecraft.client.renderer.texture.DynamicTexture texture, boolean smooth,
                     float x0, float y0, float x1, float y1, float red, float green, float blue,
                     float alpha, int blend) {
        var matrices = context.pose();
        matrices.pushMatrix();
        try {
            matrices.set(transform.m00(), transform.m01(), transform.m10(), transform.m11(),
                transform.m30(), transform.m31());
            matrices.translate(x0, y0);
            matrices.scale(x1 - x0, y1 - y0);
            var sampler = RenderSystem.getSamplerCache().getClampToEdge(smooth ? FilterMode.LINEAR : FilterMode.NEAREST);
            int color = net.minecraft.util.ARGB.colorFromFloat(alpha, red, green, blue);
            var pipeline = switch (blend) {
                case 1 -> ADD;
                case 2 -> MULTIPLY;
                default -> OVER;
            };
            ((GuiTextureInvoker)context).submitTextureView(pipeline, texture.getTextureView(), sampler,
                0, 0, 1, 1, 0, 1, 0, 1, color);
        } finally {
            matrices.popMatrix();
        }
    }
}
