package net.donila.friend.client.okno;

import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.blaze3d.vertex.MeshData;

/** Owns the cached vertex and optional sorted index buffers for a camera section layer. */
final class CameraMesh implements AutoCloseable {
    private final GpuBuffer vertices;
    private final GpuBuffer indices;
    private final com.mojang.blaze3d.vertex.MeshData.DrawState parameters;

    CameraMesh(com.mojang.blaze3d.vertex.MeshData mesh) {
        try (mesh) {
            parameters = mesh.drawState();
            var device = RenderSystem.getDevice();
            vertices = device.createBuffer(() -> "Borya camera section vertices",
                GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
            try {
                var indexData = mesh.indexBuffer();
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
        IndexType indexType = parameters.indexType();
        int count = parameters.indexCount();
        if (indexBuffer == null) {
            var sequential = RenderSystem.getSequentialBuffer(parameters.primitiveTopology());
            indexBuffer = sequential.getBuffer(count);
            indexType = sequential.type();
        }
        pass.setVertexBuffer(0, vertices.slice());
        pass.setIndexBuffer(indexBuffer, indexType);
        pass.drawIndexed(0, 0, count, 0, 1);
    }

    void prepareIndices() {
        if (indices == null) {
            RenderSystem.getSequentialBuffer(parameters.primitiveTopology()).getBuffer(parameters.indexCount());
        }
    }

    @Override public void close() {
        vertices.close();
        if (indices != null) indices.close();
    }
}
