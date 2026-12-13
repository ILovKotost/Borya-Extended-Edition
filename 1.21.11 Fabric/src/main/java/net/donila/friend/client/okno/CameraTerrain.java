package net.donila.friend.client.okno;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.donila.friend.McFriend;
import net.minecraft.class_1044;
import net.minecraft.class_10789;
import net.minecraft.class_10799;
import net.minecraft.class_276;
import net.minecraft.class_290;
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
            .withSampler("Sampler0").withSampler("MaskSampler")
            .withUniform(UNIFORM, class_10789.field_60031)
            .withVertexFormat(class_290.field_1590, VertexFormat.class_5596.field_27382)
            .withCull(cull).withDepthWrite(depthWrite)
            .withDepthTestFunction(mask ? DepthTestFunction.NO_DEPTH_TEST : DepthTestFunction.LEQUAL_DEPTH_TEST);
        if (translucent) builder.withBlend(BlendFunction.TRANSLUCENT);
        return class_10799.method_67887(builder.build());
    }

    static void draw(class_276 target, class_276 mask, class_1044 atlas, Matrix4f viewProjection, Lighting light,
                     List<Section> sections, int mode, float alphaCut, boolean translucent) {
        draw(target, mask, atlas, viewProjection, light, sections, mode, alphaCut, translucent, false);
    }

    static void weather(class_276 target, class_1044 texture, Matrix4f viewProjection, Lighting light, CameraMesh mesh) {
        draw(target, target, texture, viewProjection, light, List.of(new Section(mesh, 0, 0, 0)), 0, .01F, true, true);
    }

    private static void draw(class_276 target, class_276 mask, class_1044 atlas, Matrix4f viewProjection, Lighting light,
                             List<Section> sections, int mode, float alphaCut, boolean translucent, boolean weather) {
        if (sections.isEmpty()) return;
        var device = RenderSystem.getDevice();
        int alignment = device.getUniformOffsetAlignment();
        int stride = Math.ceilDiv(UNIFORM_BYTES, alignment) * alignment;
        try (var stack = MemoryStack.stackPush()) {
            var data = stack.malloc(UNIFORM_BYTES);
            int bytes = Math.multiplyExact(stride, sections.size());
            try (var parameters = device.createBuffer(() -> "Borya camera draw parameters",
                    GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, bytes)) {
                var encoder = device.createCommandEncoder();
                var slices = new ArrayList<com.mojang.blaze3d.buffers.GpuBufferSlice>(sections.size());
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
                    data.putFloat(light.waterEnd()).putFloat(target.field_1482).putFloat(target.field_1481).putFloat(0);
                    data.putFloat(.07F).putFloat(.06F).putFloat(.055F).putFloat(1);
                    data.putFloat(0).putFloat(0).putFloat(0).putFloat(0);
                    data.flip();
                    var slice = parameters.slice((long)i * stride, UNIFORM_BYTES);
                    encoder.writeToBuffer(slice, data);
                    slices.add(slice);
                }
                var maskSampler = RenderSystem.getSamplerCache().method_75294(FilterMode.NEAREST);
                try (var pass = encoder.createRenderPass(() -> "Borya camera terrain", target.method_71639(),
                        OptionalInt.empty(), target.method_71640(), OptionalDouble.empty())) {
                    pass.setPipeline(weather ? WEATHER : mode == 1 ? MASK : mode == 2 ? CAP : translucent ? TRANSLUCENT : SOLID);
                    var sampler = weather ? RenderSystem.getSamplerCache().method_75297(FilterMode.NEAREST) : atlas.method_75484();
                    pass.bindTexture("Sampler0", atlas.method_71659(), sampler);
                    pass.bindTexture("MaskSampler", mode == 2 ? mask.method_71639() : atlas.method_71659(), maskSampler);
                    for (int i = 0; i < sections.size(); i++) {
                        pass.setUniform(UNIFORM, slices.get(i));
                        sections.get(i).mesh().draw(pass);
                    }
                }
            }
        }
    }
}
