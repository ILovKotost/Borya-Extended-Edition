package net.donila.friend.client.skills;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import net.donila.friend.McFriend;
import net.donila.friend.client.mixin.GuiTextureInvoker;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;

final class SkillTextures {
    private static final RenderPipeline GLOW = net.minecraft.client.renderer.RenderPipelines.register(
        RenderPipeline.builder(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED_SNIPPET)
            .withLocation(McFriend.id("pipeline/skill_glow"))
            .withColorTargetState(new com.mojang.renderpearl.api.pipeline.ColorTargetState(new BlendFunction(BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_COLOR,
                BlendFactor.ZERO, BlendFactor.ONE)))
            .build());
    private static int tint = -1;

    private SkillTextures() {}

    static void tint(double red, double green, double blue, double alpha) {
        tint = net.minecraft.util.ARGB.colorFromFloat((float)alpha, (float)red, (float)green, (float)blue);
    }

    static void reset() {
        tint = -1;
    }

    static void texture(net.minecraft.client.gui.GuiGraphicsExtractor g, net.minecraft.resources.Identifier texture, double x0, double y0, double x1, double y1,
                        double u0, double v0, double u1, double v1) {
        quad(g, net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture, x0, y0, x1, y1, u0, v0, u1, v1);
    }

    static void glow(net.minecraft.client.gui.GuiGraphicsExtractor g, net.minecraft.resources.Identifier texture, double x0, double y0, double x1, double y1) {
        quad(g, GLOW, texture, x0, y0, x1, y1, 0, 0, 1, 1);
    }

    private static void quad(net.minecraft.client.gui.GuiGraphicsExtractor g, RenderPipeline pipeline, net.minecraft.resources.Identifier texture,
                             double x0, double y0, double x1, double y1, double u0, double v0, double u1, double v1) {
        if (x1 <= x0 || y1 <= y0 || tint >>> 24 == 0) return;
        var matrices = g.pose();
        matrices.pushMatrix();
        try {
            matrices.translate((float)x0, (float)y0);
            matrices.scale((float)(x1 - x0), (float)(y1 - y0));
            ((GuiTextureInvoker)g).submitTexture(pipeline, texture, 0, 1, 0, 1,
                (float)u0, (float)u1, (float)v0, (float)v1, tint);
        } finally {
            matrices.popMatrix();
        }
    }

    static void sprite(net.minecraft.client.gui.GuiGraphicsExtractor g, net.minecraft.resources.Identifier sprite, int x, int y, int width, int height) {
        g.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, tint);
    }

    static void spriteRegion(net.minecraft.client.gui.GuiGraphicsExtractor g, net.minecraft.resources.Identifier sprite, int sourceWidth, int sourceHeight,
                             int u, int v, int x, int y, int width, int height) {
        g.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, sprite, sourceWidth, sourceHeight, u, v, x, y, width, height, tint);
    }

    static void spriteLeft(net.minecraft.client.gui.GuiGraphicsExtractor g, net.minecraft.resources.Identifier sprite, int x, int y, int width, int height, int left) {
        if (left <= 0) return;
        if (left >= width) {
            sprite(g, sprite, x, y, width, height);
            return;
        }
        g.enableScissor(x, y, x + left, y + height);
        try {
            sprite(g, sprite, x, y, width, height);
        } finally {
            g.disableScissor();
        }
    }
}
