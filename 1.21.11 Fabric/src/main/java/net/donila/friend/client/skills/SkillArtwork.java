package net.donila.friend.client.skills;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.donila.friend.McFriend;
import net.donila.friend.client.mixin.GuiTextureInvoker;
import net.minecraft.class_1043;
import net.minecraft.class_10799;
import net.minecraft.class_332;
import net.minecraft.class_9848;
import org.joml.Matrix4f;

final class SkillArtwork {
    private static final RenderPipeline OVER = pipeline("over",
        new BlendFunction(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA));
    private static final RenderPipeline ADD = pipeline("add",
        new BlendFunction(SourceFactor.ONE, DestFactor.ONE));
    private static final RenderPipeline MULTIPLY = pipeline("multiply",
        new BlendFunction(SourceFactor.DST_COLOR, DestFactor.ONE_MINUS_SRC_ALPHA,
            SourceFactor.ZERO, DestFactor.ONE));

    private SkillArtwork() {}

    private static RenderPipeline pipeline(String name, BlendFunction blend) {
        return class_10799.method_67887(RenderPipeline.builder(class_10799.field_56864)
            .withLocation(McFriend.id("pipeline/skill_art_" + name))
            .withBlend(blend)
            .build());
    }

    static void draw(class_332 context, Matrix4f transform, class_1043 texture, boolean smooth,
                     float x0, float y0, float x1, float y1, float red, float green, float blue,
                     float alpha, int blend) {
        var matrices = context.method_51448();
        matrices.pushMatrix();
        try {
            matrices.set(transform.m00(), transform.m01(), transform.m10(), transform.m11(),
                transform.m30(), transform.m31());
            matrices.translate(x0, y0);
            matrices.scale(x1 - x0, y1 - y0);
            var sampler = RenderSystem.getSamplerCache().method_75294(smooth ? FilterMode.LINEAR : FilterMode.NEAREST);
            int color = class_9848.method_61318(alpha, red, green, blue);
            var pipeline = switch (blend) {
                case 1 -> ADD;
                case 2 -> MULTIPLY;
                default -> OVER;
            };
            ((GuiTextureInvoker)context).submitTextureView(pipeline, texture.method_71659(), sampler,
                0, 0, 1, 1, 0, 1, 0, 1, color);
        } finally {
            matrices.popMatrix();
        }
    }
}
