package net.donila.friend.client.wheel;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.client.mixin.GuiTextureInvoker;
import net.minecraft.class_10799;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.class_332;
import net.minecraft.class_4588;
import net.minecraft.class_8030;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;

final class WheelGeometry implements class_11244 {
    private record Vertex(float x, float y, int color) {}

    private final Matrix3x2f matrix;
    private final List<Vertex> vertices = new ArrayList<>();
    private final Vector2f point = new Vector2f();
    private float left = Float.POSITIVE_INFINITY;
    private float top = Float.POSITIVE_INFINITY;
    private float right = Float.NEGATIVE_INFINITY;
    private float bottom = Float.NEGATIVE_INFINITY;

    WheelGeometry(class_332 context) {
        matrix = new Matrix3x2f(context.method_51448());
    }

    void vertex(float x, float y, int color) {
        matrix.transformPosition(x, y, point);
        vertices.add(new Vertex(point.x, point.y, color));
        left = Math.min(left, point.x);
        top = Math.min(top, point.y);
        right = Math.max(right, point.x);
        bottom = Math.max(bottom, point.y);
    }

    void submit(class_332 context) {
        if (!vertices.isEmpty()) {
            ((GuiTextureInvoker)context).boryaGuiState().method_70919(this);
            context.method_71048();
        }
    }

    @Override public void method_70917(class_4588 buffer) {
        for (Vertex vertex : vertices) {
            buffer.method_22912(vertex.x(), vertex.y(), 0).method_39415(vertex.color());
        }
    }

    @Override public RenderPipeline comp_4055() { return class_10799.field_56879; }
    @Override public class_11231 comp_4056() { return class_11231.method_70899(); }
    @Override public class_8030 comp_4069() { return null; }

    @Override public class_8030 comp_4274() {
        int x = (int)Math.floor(left);
        int y = (int)Math.floor(top);
        return new class_8030(x, y, (int)Math.ceil(right) - x, (int)Math.ceil(bottom) - y);
    }
}
