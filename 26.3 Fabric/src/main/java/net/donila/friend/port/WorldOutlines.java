package net.donila.friend.port;

import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.donila.friend.client.GeometryBuffers;
import net.minecraft.util.ARGB;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public final class WorldOutlines {
    private WorldOutlines() {}

    public static void draw(com.mojang.blaze3d.vertex.PoseStack matrices, net.donila.friend.client.GeometryBuffers consumers, net.minecraft.world.phys.AABB box,
                            float red, float green, float blue, float alpha) {
        var lines = consumers.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.linesTranslucent());
        int color = net.minecraft.util.ARGB.colorFromFloat(alpha, red, green, blue);
        net.minecraft.world.phys.shapes.Shapes.create(box).forAllEdges((x, y, z, endX, endY, endZ) ->
            strip(matrices, consumers, List.of(new Vec3(x, y, z),
                new Vec3(endX, endY, endZ)), color, 2.5f));
    }

    public static void strip(com.mojang.blaze3d.vertex.PoseStack matrices, net.donila.friend.client.GeometryBuffers consumers, List<net.minecraft.world.phys.Vec3> points,
                             int color, float width) {
        var buffer = consumers.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.linesTranslucent());
        var pose = matrices.last();
        for (int i = 1; i < points.size(); i++) {
            var from = points.get(i - 1);
            var to = points.get(i);
            var direction = to.subtract(from);
            if (direction.lengthSqr() < 1e-8) continue;
            var normal = direction.normalize();
            vertex(buffer, pose, from, normal, color, width);
            vertex(buffer, pose, to, normal, color, width);
        }
    }

    private static void vertex(com.mojang.blaze3d.vertex.VertexConsumer out, com.mojang.blaze3d.vertex.PoseStack.Pose pose, net.minecraft.world.phys.Vec3 point,
                               net.minecraft.world.phys.Vec3 normal, int color, float width) {
        out.addVertex(pose, (float)point.x, (float)point.y, (float)point.z)
            .setColor(color)
            .setNormal(pose, (float)normal.x, (float)normal.y, (float)normal.z)
            .setLineWidth(width);
    }

    public static void label(LevelRenderContext context, String label, double x, double y, double z, int color, float scale) {
        var camera = context.levelState().cameraRenderState;
        var stack = context.poseStack();
        var font = net.minecraft.client.Minecraft.getInstance().font;
        var line = net.minecraft.network.chat.Component.literal(label).getVisualOrderText();
        stack.pushPose();
        try {
            stack.translate(x - camera.pos.x,
                y - camera.pos.y, z - camera.pos.z);
            stack.rotate(camera.orientation);
            stack.scale(scale, -scale, scale);
            context.submitNodeCollector().submitText(stack, -font.width(line) / 2f, 0, line, false, net.minecraft.client.gui.Font.DisplayMode.NORMAL, 0xF000F0, color, 0, 0);
        } finally {
            stack.popPose();
        }
    }
}
