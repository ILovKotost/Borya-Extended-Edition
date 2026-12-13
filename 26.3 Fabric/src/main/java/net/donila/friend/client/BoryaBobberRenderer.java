package net.donila.friend.client;

import net.donila.friend.entity.BoryaBobber;
import net.donila.friend.task.Рыбалка;

/** Submits the float and its fishing line using the 1.21.11 render queue. */
public final class BoryaBobberRenderer extends net.minecraft.client.renderer.entity.EntityRenderer<BoryaBobber, BoryaBobberRenderer.State> {
    private static final net.minecraft.client.renderer.rendertype.RenderType FLOAT = net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(
        net.minecraft.resources.Identifier.withDefaultNamespace("textures/entity/fishing_hook.png"));
    private static final int SEGMENTS = 24;

    public BoryaBobberRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BoryaBobber bobber, State state, float progress) {
        super.extractRenderState(bobber, state, progress);
        var owner = bobber.owner();
        state.visible = owner != null;
        state.delta = net.minecraft.world.phys.Vec3.ZERO;
        if (owner == null) return;
        var origin = bobber.getPosition(progress).add(0, -.02, 0);
        var delta = Рыбалка.rodTip(owner, progress).subtract(origin);
        double length = delta.length();
        if (Double.isFinite(length) && length >= .001) {
            state.delta = length > 12 ? delta.scale(12 / length) : delta;
        }
    }

    @Override
    public void submit(State state, com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.SubmitNodeCollector queue, net.minecraft.client.renderer.state.level.CameraRenderState camera) {
        if (!state.visible) return;
        int light = state.lightCoords;
        pose.pushPose();
        pose.rotate(camera.orientation);
        queue.submitCustomGeometry(pose, FLOAT, (matrix, vertices) -> {
            vertex(vertices, matrix, -.125F, -.125F, 0, 1, light);
            vertex(vertices, matrix, .125F, -.125F, 1, 1, light);
            vertex(vertices, matrix, .125F, .125F, 1, 0, light);
            vertex(vertices, matrix, -.125F, .125F, 0, 0, light);
        });
        pose.popPose();

        net.minecraft.world.phys.Vec3 delta = state.delta;
        if (delta.horizontalDistanceSqr() > 0) {
            float width = net.minecraft.client.Minecraft.getInstance().getWindow().getAppropriateLineWidth();
            queue.submitCustomGeometry(pose, net.minecraft.client.renderer.rendertype.RenderTypes.lines(),
                (matrix, vertices) -> line(vertices, matrix, delta, width));
        }
        super.submit(state, pose, queue, camera);
    }

    private static void line(com.mojang.blaze3d.vertex.VertexConsumer vertices, com.mojang.blaze3d.vertex.PoseStack.Pose matrix, net.minecraft.world.phys.Vec3 delta, float width) {
        double sag = Math.min(.42, delta.length() * .035);
        for (int i = 0; i < SEGMENTS; i++) {
            var from = point(delta, sag, (double) i / SEGMENTS);
            var to = point(delta, sag, (double) (i + 1) / SEGMENTS);
            var normal = to.subtract(from).normalize();
            lineVertex(vertices, matrix, from, normal, width);
            lineVertex(vertices, matrix, to, normal, width);
        }
    }

    private static net.minecraft.world.phys.Vec3 point(net.minecraft.world.phys.Vec3 delta, double sag, double t) {
        return delta.scale(t).add(0, -4 * sag * t * (1 - t), 0);
    }

    private static void lineVertex(com.mojang.blaze3d.vertex.VertexConsumer vertices, com.mojang.blaze3d.vertex.PoseStack.Pose matrix,
                                   net.minecraft.world.phys.Vec3 p, net.minecraft.world.phys.Vec3 normal, float width) {
        vertices.addVertex(matrix, (float) p.x, (float) p.y, (float) p.z)
            .setColor(48, 39, 30, 255)
            .setNormal(matrix, (float) normal.x, (float) normal.y, (float) normal.z)
            .setLineWidth(width);
    }

    private static void vertex(com.mojang.blaze3d.vertex.VertexConsumer vertices, com.mojang.blaze3d.vertex.PoseStack.Pose matrix,
                               float x, float y, float u, float v, int light) {
        vertices.addVertex(matrix, x, y, 0).setColor(255, 255, 255, 255)
            .setUv(u, v).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
            .setLight(light).setNormal(matrix, 0, 1, 0);
    }

    public static final class State extends net.minecraft.client.renderer.entity.state.EntityRenderState {
        private boolean visible;
        private net.minecraft.world.phys.Vec3 delta = net.minecraft.world.phys.Vec3.ZERO;
    }
}

