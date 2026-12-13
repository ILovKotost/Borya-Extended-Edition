package net.donila.friend.client.okno;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.class_9801;

/** Owns the cached vertex and optional sorted index buffers for a camera section layer. */
final class CameraMesh implements AutoCloseable {
    private final GpuBuffer vertices;
    private final GpuBuffer indices;
    private final class_9801.class_4574 parameters;

    CameraMesh(class_9801 mesh) {
        try (mesh) {
            parameters = mesh.method_60822();
            var device = RenderSystem.getDevice();
            vertices = device.createBuffer(() -> "Borya camera section vertices",
                GpuBuffer.USAGE_VERTEX, mesh.method_60818());
            try {
                var indexData = mesh.method_60821();
                indices = indexData == null ? null : device.createBuffer(() -> "Borya camera section indices",
                    GpuBuffer.USAGE_INDEX, indexData);
            } catch (RuntimeException | Error failure) {
                vertices.close();
                throw failure;
            }
        }
    }

    void draw(RenderPass pass) {
        GpuBuffer indexBuffer = indices;
        VertexFormat.class_5595 indexType = parameters.comp_753();
        int count = parameters.comp_751();
        if (indexBuffer == null) {
            var sequential = RenderSystem.getSequentialBuffer(parameters.comp_752());
            indexBuffer = sequential.method_68274(count);
            indexType = sequential.method_31924();
        }
        pass.setVertexBuffer(0, vertices);
        pass.setIndexBuffer(indexBuffer, indexType);
        pass.drawIndexed(0, 0, count, 1);
    }

    void prepareIndices() {
        if (indices == null) {
            RenderSystem.getSequentialBuffer(parameters.comp_752()).method_68274(parameters.comp_751());
        }
    }

    @Override public void close() {
        vertices.close();
        if (indices != null) indices.close();
    }
}
