package net.donila.friend.client.wheel;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.client.mixin.GuiTextureInvoker;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;

final class WheelGeometry implements net.minecraft.client.renderer.state.gui.GuiElementRenderState {
    private record Vertex(float x, float y, int color) {}

    private final Matrix3x2f matrix;
    private final List<Vertex> vertices = new ArrayList<>();
    private final Vector2f point = new Vector2f();
    private float left = Float.POSITIVE_INFINITY;
    private float top = Float.POSITIVE_INFINITY;
    private float right = Float.NEGATIVE_INFINITY;
    private float bottom = Float.NEGATIVE_INFINITY;

    WheelGeometry(net.minecraft.client.gui.GuiGraphicsExtractor context) {
        matrix = new Matrix3x2f(context.pose());
    }

    void vertex(float x, float y, int color) {
        matrix.transformPosition(x, y, point);
        vertices.add(new Vertex(point.x, point.y, color));
        left = Math.min(left, point.x);
        top = Math.min(top, point.y);
        right = Math.max(right, point.x);
        bottom = Math.max(bottom, point.y);
    }

    void submit(net.minecraft.client.gui.GuiGraphicsExtractor context) {
        if (!vertices.isEmpty()) {
            ((GuiTextureInvoker)context).boryaGuiState().addGuiElement(this);
            context.nextStratum();
        }
    }

    @Override public void buildVertices(com.mojang.blaze3d.vertex.VertexConsumer buffer) {
        for (Vertex vertex : vertices) {
            buffer.addVertex(vertex.x(), vertex.y(), 0).setColor(vertex.color());
        }
    }

    @Override public RenderPipeline pipeline() { return net.minecraft.client.renderer.RenderPipelines.GUI; }
    @Override public net.minecraft.client.gui.render.TextureSetup textureSetup() { return net.minecraft.client.gui.render.TextureSetup.noTexture(); }
    @Override public net.minecraft.client.gui.navigation.ScreenRectangle scissorArea() { return null; }

    @Override public net.minecraft.client.gui.navigation.ScreenRectangle bounds() {
        int x = (int)Math.floor(left);
        int y = (int)Math.floor(top);
        return new net.minecraft.client.gui.navigation.ScreenRectangle(x, y, (int)Math.ceil(right) - x, (int)Math.ceil(bottom) - y);
    }
}
