package net.donila.friend.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.donila.friend.client.GeometryBuffers;

/** Captures model-local vertices so rendering needs no access to the live entity. */
public final class QueuedGeometry implements net.donila.friend.client.GeometryBuffers {
    private final Map<net.minecraft.client.renderer.rendertype.RenderType, Batch> batches = new LinkedHashMap<>();

    @Override
    public com.mojang.blaze3d.vertex.VertexConsumer getBuffer(net.minecraft.client.renderer.rendertype.RenderType layer) {
        return batches.computeIfAbsent(layer, ignored -> new Batch());
    }

    public void submit(com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.SubmitNodeCollector queue) {
        batches.forEach((layer, batch) -> {
            if (!batch.vertices.isEmpty()) queue.submitCustomGeometry(pose, layer, batch::draw);
        });
    }

    private static final class Vertex {
        final float x, y, z;
        int color = -1;
        float u, v, nx, ny, nz;
        float width, u3, v3;
        boolean hasUv3;
        int overlayU, overlayV, lightU, lightV;
        boolean textured, overlay, lit, line;

        Vertex(float x, float y, float z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        void draw(com.mojang.blaze3d.vertex.PoseStack.Pose pose, com.mojang.blaze3d.vertex.VertexConsumer out) {
            out.addVertex(pose, x, y, z).setColor(color);
            if (textured) out.setUv(u, v);
            if (overlay) out.setUv1(overlayU, overlayV);
            if (lit) out.setUv2(lightU, lightV);
            if (hasUv3) out.setUv3(u3, v3);
            out.setNormal(pose, nx, ny, nz);
            if (line) out.setLineWidth(width);
        }
    }

    private static final class Batch implements com.mojang.blaze3d.vertex.VertexConsumer {
        final ArrayList<Vertex> vertices = new ArrayList<>();
        private Vertex current;

        void draw(com.mojang.blaze3d.vertex.PoseStack.Pose pose, com.mojang.blaze3d.vertex.VertexConsumer out) {
            for (Vertex vertex : vertices) vertex.draw(pose, out);
        }

        @Override public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float x, float y, float z) {
            current = new Vertex(x, y, z);
            vertices.add(current);
            return this;
        }

        @Override public com.mojang.blaze3d.vertex.VertexConsumer setColor(int r, int g, int b, int a) {
            return setColor((a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255);
        }

        @Override public com.mojang.blaze3d.vertex.VertexConsumer setColor(int color) {
            current.color = color;
            return this;
        }

        @Override public com.mojang.blaze3d.vertex.VertexConsumer setUv(float u, float v) {
            current.u = u;
            current.v = v;
            current.textured = true;
            return this;
        }

        @Override public com.mojang.blaze3d.vertex.VertexConsumer setUv1(int u, int v) {
            current.overlayU = u;
            current.overlayV = v;
            current.overlay = true;
            return this;
        }

        @Override public com.mojang.blaze3d.vertex.VertexConsumer setUv2(int u, int v) {
            current.lightU = u;
            current.lightV = v;
            current.lit = true;
            return this;
        }

        @Override public VertexConsumer setUv3(float u, float v) {
            current.u3 = u;
            current.v3 = v;
            current.hasUv3 = true;
            return this;
        }

        @Override public com.mojang.blaze3d.vertex.VertexConsumer setNormal(float x, float y, float z) {
            current.nx = x;
            current.ny = y;
            current.nz = z;
            return this;
        }

        @Override public com.mojang.blaze3d.vertex.VertexConsumer setLineWidth(float width) {
            current.width = width;
            current.line = true;
            return this;
        }
    }
}
