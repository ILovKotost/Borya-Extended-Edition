package net.donila.friend.client.okno;

import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;

final class CameraRenderScope {
    private CameraRenderScope() {}

    static void render(com.mojang.blaze3d.pipeline.RenderTarget target, Matrix4f projection, Matrix4f view, float[] color,
                       float fogStart, float fogEnd, Runnable draw) {
        var oldProjection = RenderSystem.getProjectionMatrixBuffer();
        var oldProjectionType = RenderSystem.getProjectionType();


        var oldFog = RenderSystem.getShaderFog();
        var matrices = RenderSystem.getModelViewStack();
        var device = RenderSystem.getDevice();
        try (var stack = MemoryStack.stackPush()) {
            var projectionData = stack.malloc(64);
            projection.get(projectionData);
            var fogData = stack.calloc(net.minecraft.client.renderer.fog.FogRenderer.FOG_UBO_SIZE);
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
                    RenderSystem.setProjectionMatrix(projectionBuffer.slice(), com.mojang.blaze3d.ProjectionType.PERSPECTIVE);
                    RenderSystem.setShaderFog(fogBuffer.slice());


                    draw.run();
                } finally {


                    RenderSystem.setShaderFog(oldFog);
                    RenderSystem.setProjectionMatrix(oldProjection, oldProjectionType);
                    matrices.popMatrix();
                }
            }
        }
    }

    static void submit(RenderTarget target, net.minecraft.client.renderer.feature.FeatureRenderDispatcher dispatcher,
                       net.minecraft.client.renderer.SubmitNodeStorage queue) {
        var frame = dispatcher.prepareFrame(queue);
        var encoder = RenderSystem.getDevice().createCommandEncoder();
        try (var pass = encoder.createRenderPass(() -> "Borya camera features", target.getColorTextureView(),
                java.util.Optional.empty(), target.getDepthTextureView(), java.util.OptionalDouble.empty())) {
            net.minecraft.client.renderer.feature.FeatureRenderDispatcher.renderAllFeatures(pass, frame);
        }
    }
}
