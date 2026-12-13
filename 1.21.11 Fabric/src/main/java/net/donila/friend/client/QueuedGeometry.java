package net.donila.friend.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.class_11659;
import net.minecraft.class_1921;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;

/** Captures model-local vertices so rendering needs no access to the live entity. */
public final class QueuedGeometry implements class_4597 {
    private final Map<class_1921, Batch> batches = new LinkedHashMap<>();

    @Override
    public class_4588 method_73477(class_1921 layer) {
        return batches.computeIfAbsent(layer, ignored -> new Batch());
    }

    public void submit(class_4587 pose, class_11659 queue) {
        batches.forEach((layer, batch) -> {
            if (!batch.vertices.isEmpty()) queue.method_73483(pose, layer, batch::draw);
        });
    }

    private static final class Vertex {
        final float x, y, z;
        int color = -1;
        float u, v, nx, ny, nz;
        float width;
        int overlayU, overlayV, lightU, lightV;
        boolean textured, overlay, lit, line;

        Vertex(float x, float y, float z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        void draw(class_4587.class_4665 pose, class_4588 out) {
            out.method_56824(pose, x, y, z).method_39415(color);
            if (textured) out.method_22913(u, v);
            if (overlay) out.method_60796(overlayU, overlayV);
            if (lit) out.method_22921(lightU, lightV);
            out.method_60831(pose, nx, ny, nz);
            if (line) out.method_75298(width);
        }
    }

    private static final class Batch implements class_4588 {
        final ArrayList<Vertex> vertices = new ArrayList<>();
        private Vertex current;

        void draw(class_4587.class_4665 pose, class_4588 out) {
            for (Vertex vertex : vertices) vertex.draw(pose, out);
        }

        @Override public class_4588 method_22912(float x, float y, float z) {
            current = new Vertex(x, y, z);
            vertices.add(current);
            return this;
        }

        @Override public class_4588 method_1336(int r, int g, int b, int a) {
            return method_39415((a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255);
        }

        @Override public class_4588 method_39415(int color) {
            current.color = color;
            return this;
        }

        @Override public class_4588 method_22913(float u, float v) {
            current.u = u;
            current.v = v;
            current.textured = true;
            return this;
        }

        @Override public class_4588 method_60796(int u, int v) {
            current.overlayU = u;
            current.overlayV = v;
            current.overlay = true;
            return this;
        }

        @Override public class_4588 method_22921(int u, int v) {
            current.lightU = u;
            current.lightV = v;
            current.lit = true;
            return this;
        }

        @Override public class_4588 method_22914(float x, float y, float z) {
            current.nx = x;
            current.ny = y;
            current.nz = z;
            return this;
        }

        @Override public class_4588 method_75298(float width) {
            current.width = width;
            current.line = true;
            return this;
        }
    }
}
