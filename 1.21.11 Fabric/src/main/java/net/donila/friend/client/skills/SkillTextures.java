package net.donila.friend.client.skills;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import net.donila.friend.McFriend;
import net.donila.friend.client.mixin.GuiTextureInvoker;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_9848;

final class SkillTextures {
    private static final RenderPipeline GLOW = class_10799.method_67887(
        RenderPipeline.builder(class_10799.field_56864)
            .withLocation(McFriend.id("pipeline/skill_glow"))
            .withBlend(new BlendFunction(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_COLOR,
                SourceFactor.ZERO, DestFactor.ONE))
            .build());
    private static int tint = -1;

    private SkillTextures() {}

    static void tint(double red, double green, double blue, double alpha) {
        tint = class_9848.method_61318((float)alpha, (float)red, (float)green, (float)blue);
    }

    static void reset() {
        tint = -1;
    }

    static void texture(class_332 g, class_2960 texture, double x0, double y0, double x1, double y1,
                        double u0, double v0, double u1, double v1) {
        quad(g, class_10799.field_56883, texture, x0, y0, x1, y1, u0, v0, u1, v1);
    }

    static void glow(class_332 g, class_2960 texture, double x0, double y0, double x1, double y1) {
        quad(g, GLOW, texture, x0, y0, x1, y1, 0, 0, 1, 1);
    }

    private static void quad(class_332 g, RenderPipeline pipeline, class_2960 texture,
                             double x0, double y0, double x1, double y1, double u0, double v0, double u1, double v1) {
        if (x1 <= x0 || y1 <= y0 || tint >>> 24 == 0) return;
        var matrices = g.method_51448();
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

    static void sprite(class_332 g, class_2960 sprite, int x, int y, int width, int height) {
        g.method_52707(class_10799.field_56883, sprite, x, y, width, height, tint);
    }

    static void spriteRegion(class_332 g, class_2960 sprite, int sourceWidth, int sourceHeight,
                             int u, int v, int x, int y, int width, int height) {
        g.method_52708(class_10799.field_56883, sprite, sourceWidth, sourceHeight, u, v, x, y, width, height, tint);
    }

    static void spriteLeft(class_332 g, class_2960 sprite, int x, int y, int width, int height, int left) {
        if (left <= 0) return;
        if (left >= width) {
            sprite(g, sprite, x, y, width, height);
            return;
        }
        g.method_44379(x, y, x + left, y + height);
        try {
            sprite(g, sprite, x, y, width, height);
        } finally {
            g.method_44380();
        }
    }
}
