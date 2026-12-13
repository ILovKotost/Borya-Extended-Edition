package net.donila.friend.client.okno;

import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.donila.friend.McFriend;
import net.minecraft.client.renderer.texture.AbstractTexture;
import com.mojang.renderpearl.api.pipeline.UniformType;
import net.minecraft.client.renderer.RenderPipelines;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;

final class CameraTerrain {
    private static final String UNIFORM = "CameraDraw";
    private static final int UNIFORM_BYTES = 192;
    private static final RenderPipeline SOLID = pipeline("solid", false, false, true, true);
    private static final RenderPipeline MASK = pipeline("mask", true, false, true, false);
    private static final RenderPipeline CAP = pipeline("cap", false, false, false, true);
    private static final RenderPipeline TRANSLUCENT = pipeline("translucent", false, true, true, true);
    private static final RenderPipeline WEATHER = pipeline("weather", false, true, false, false);

    record Section(CameraMesh mesh, float x, float y, float z) {}
    record Lighting(float sky, float skyTint, Vector3f cut, float end, float feet,
                    Vector3f fogCenter, float[] fog, float waterStart, float waterEnd) {}

    private CameraTerrain() {}

    private static RenderPipeline pipeline(String name, boolean mask, boolean translucent, boolean cull, boolean depthWrite) {
        var shader = McFriend.id("core/okno_mir_12111");
        var builder = RenderPipeline.builder()
            .withLocation(McFriend.id("pipeline/borya_camera_" + name))
            .withVertexShader(shader).withFragmentShader(shader)
            .withBindGroupLayout(BindGroupLayout.builder()
                .withUniform("Sampler0", UniformType.COMBINED_IMAGE_SAMPLER)
                .withUniform("MaskSampler", UniformType.COMBINED_IMAGE_SAMPLER)
                .withUniform(UNIFORM, UniformType.UNIFORM_BUFFER).build())
            .withVertexBinding(0, DefaultVertexFormat.BLOCK)
            .withPrimitiveTopology(com.mojang.renderpearl.api.pipeline.PrimitiveTopology.QUADS)
            .withCull(cull)
            .withDepthStencilState(mask ? java.util.Optional.empty() :
                java.util.Optional.of(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, depthWrite)));
        builder.withColorTargetState(translucent ? new ColorTargetState(BlendFunction.TRANSLUCENT) : ColorTargetState.DEFAULT);
        return net.minecraft.client.renderer.RenderPipelines.register(builder.build());
    }

    static void draw(com.mojang.blaze3d.pipeline.RenderTarget target, com.mojang.blaze3d.pipeline.RenderTarget mask, net.minecraft.client.renderer.texture.AbstractTexture atlas, Matrix4f viewProjection, Lighting light,
                     List<Section> sections, int mode, float alphaCut, boolean translucent) {
        draw(target, mask, atlas, viewProjection, light, sections, mode, alphaCut, translucent, false);
    }

    static void weather(com.mojang.blaze3d.pipeline.RenderTarget target, net.minecraft.client.renderer.texture.AbstractTexture texture, Matrix4f viewProjection, Lighting light, CameraMesh mesh) {
        draw(target, target, texture, viewProjection, light, List.of(new Section(mesh, 0, 0, 0)), 0, .01F, true, true);
    }

    private static void draw(com.mojang.blaze3d.pipeline.RenderTarget target, com.mojang.blaze3d.pipeline.RenderTarget mask, net.minecraft.client.renderer.texture.AbstractTexture atlas, Matrix4f viewProjection, Lighting light,
                             List<Section> sections, int mode, float alphaCut, boolean translucent, boolean weather) {
        if (sections.isEmpty()) return;
        var device = RenderSystem.getDevice();
        int alignment = device.getDeviceInfo().limits().minUniformOffsetAlignment();
        int stride = Math.ceilDiv(UNIFORM_BYTES, alignment) * alignment;
        try (var stack = MemoryStack.stackPush()) {
            var data = stack.malloc(UNIFORM_BYTES);
            int bytes = Math.multiplyExact(stride, sections.size());
            try (var parameters = device.createBuffer(() -> "Borya camera draw parameters",
                    GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, bytes)) {
                var encoder = device.createCommandEncoder();
                var slices = new ArrayList<com.mojang.renderpearl.api.buffers.GpuBufferSlice>(sections.size());
                for (int i = 0; i < sections.size(); i++) {
                    Section section = sections.get(i);
                    section.mesh().prepareIndices();
                    data.clear();
                    viewProjection.get(data);
                    data.position(64);
                    data.putFloat(section.x()).putFloat(section.y()).putFloat(section.z()).putFloat(mode);
                    data.putFloat(light.sky()).putFloat(light.skyTint()).putFloat(alphaCut).putFloat(translucent ? 0 : 1.25F);
                    data.putFloat(light.cut().x).putFloat(light.cut().y).putFloat(light.cut().z).putFloat(light.end());
                    data.putFloat(light.fogCenter().x).putFloat(light.fogCenter().y).putFloat(light.fogCenter().z).putFloat(light.feet());
                    data.putFloat(light.fog()[0]).putFloat(light.fog()[1]).putFloat(light.fog()[2]).putFloat(light.waterStart());
                    data.putFloat(light.waterEnd()).putFloat(target.width).putFloat(target.height).putFloat(0);
                    data.putFloat(.07F).putFloat(.06F).putFloat(.055F).putFloat(1);
                    data.putFloat(0).putFloat(0).putFloat(0).putFloat(0);
                    data.flip();
                    var slice = parameters.slice((long)i * stride, UNIFORM_BYTES);
                    encoder.writeToBuffer(slice, data);
                    slices.add(slice);
                }
                var maskSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
                try (var pass = encoder.createRenderPass(() -> "Borya camera terrain", target.getColorTextureView(),
                        java.util.Optional.empty(), target.getDepthTextureView(), OptionalDouble.empty())) {
                    pass.setPipeline(RenderSystem.getCompiledPipeline(weather ? WEATHER : mode == 1 ? MASK : mode == 2 ? CAP : translucent ? TRANSLUCENT : SOLID));
                    var sampler = weather ? RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST) : atlas.getSampler();
                    pass.setUniform("Sampler0", atlas.getTextureView(), sampler);
                    pass.setUniform("MaskSampler", mode == 2 ? mask.getColorTextureView() : atlas.getTextureView(), maskSampler);
                    for (int i = 0; i < sections.size(); i++) {
                        pass.setUniform(UNIFORM, slices.get(i));
                        sections.get(i).mesh().draw(pass);
                    }
                }
            }
        }
    }
}
