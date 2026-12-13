package net.donila.friend.client.okno;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_10366;
import net.minecraft.class_276;
import net.minecraft.class_758;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;

final class CameraRenderScope {
    private CameraRenderScope() {}

    static void render(class_276 target, Matrix4f projection, Matrix4f view, float[] color,
                       float fogStart, float fogEnd, Runnable draw) {
        var oldProjection = RenderSystem.getProjectionMatrixBuffer();
        var oldProjectionType = RenderSystem.getProjectionType();
        var oldColor = RenderSystem.outputColorTextureOverride;
        var oldDepth = RenderSystem.outputDepthTextureOverride;
        var oldFog = RenderSystem.getShaderFog();
        var matrices = RenderSystem.getModelViewStack();
        var device = RenderSystem.getDevice();
        try (var stack = MemoryStack.stackPush()) {
            var projectionData = stack.malloc(64);
            projection.get(projectionData);
            var fogData = stack.calloc(class_758.field_60096);
            fogData.putFloat(color[0]).putFloat(color[1]).putFloat(color[2]).putFloat(1);
            fogData.putFloat(fogStart).putFloat(fogEnd).putFloat(fogStart).putFloat(fogEnd);
            fogData.putFloat(fogEnd).putFloat(fogEnd);
            fogData.position(0);
            try (var projectionBuffer = device.createBuffer(() -> "Borya camera projection",
                     GpuBuffer.USAGE_UNIFORM, projectionData);
                 var fogBuffer = device.createBuffer(() -> "Borya camera fog", GpuBuffer.USAGE_UNIFORM, fogData)) {
                matrices.pushMatrix();
                try {
                    matrices.set(view);
                    RenderSystem.setProjectionMatrix(projectionBuffer.slice(), class_10366.field_54953);
                    RenderSystem.setShaderFog(fogBuffer.slice());
                    RenderSystem.outputColorTextureOverride = target.method_71639();
                    RenderSystem.outputDepthTextureOverride = target.method_71640();
                    draw.run();
                } finally {
                    RenderSystem.outputColorTextureOverride = oldColor;
                    RenderSystem.outputDepthTextureOverride = oldDepth;
                    RenderSystem.setShaderFog(oldFog);
                    RenderSystem.setProjectionMatrix(oldProjection, oldProjectionType);
                    matrices.popMatrix();
                }
            }
        }
    }
}
