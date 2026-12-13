package net.donila.friend.client;

import net.minecraft.*;
import net.donila.friend.entity.BoryaBobber;
import net.donila.friend.task.Рыбалка;

/** Submits the float and its fishing line using the 1.21.11 render queue. */
public final class BoryaBobberRenderer extends class_897<BoryaBobber, BoryaBobberRenderer.State> {
    private static final class_1921 FLOAT = class_12249.method_75994(
        class_2960.method_60656("textures/entity/fishing_hook.png"));
    private static final int SEGMENTS = 24;

    public BoryaBobberRenderer(class_5617.class_5618 context) {
        super(context);
    }

    @Override
    public State method_55269() {
        return new State();
    }

    @Override
    public void method_62354(BoryaBobber bobber, State state, float progress) {
        super.method_62354(bobber, state, progress);
        var owner = bobber.owner();
        state.visible = owner != null;
        state.delta = class_243.field_1353;
        if (owner == null) return;
        var origin = bobber.method_30950(progress).method_1031(0, -.02, 0);
        var delta = Рыбалка.rodTip(owner, progress).method_1020(origin);
        double length = delta.method_1033();
        if (Double.isFinite(length) && length >= .001) {
            state.delta = length > 12 ? delta.method_1021(12 / length) : delta;
        }
    }

    @Override
    public void method_3936(State state, class_4587 pose, class_11659 queue, class_12075 camera) {
        if (!state.visible) return;
        int light = state.field_61820;
        pose.method_22903();
        pose.method_22907(camera.field_63081);
        queue.method_73483(pose, FLOAT, (matrix, vertices) -> {
            vertex(vertices, matrix, -.125F, -.125F, 0, 1, light);
            vertex(vertices, matrix, .125F, -.125F, 1, 1, light);
            vertex(vertices, matrix, .125F, .125F, 1, 0, light);
            vertex(vertices, matrix, -.125F, .125F, 0, 0, light);
        });
        pose.method_22909();

        class_243 delta = state.delta;
        if (delta.method_37268() > 0) {
            float width = class_310.method_1551().method_22683().method_75291();
            queue.method_73483(pose, class_12249.method_76015(),
                (matrix, vertices) -> line(vertices, matrix, delta, width));
        }
        super.method_3936(state, pose, queue, camera);
    }

    private static void line(class_4588 vertices, class_4587.class_4665 matrix, class_243 delta, float width) {
        double sag = Math.min(.42, delta.method_1033() * .035);
        for (int i = 0; i < SEGMENTS; i++) {
            var from = point(delta, sag, (double) i / SEGMENTS);
            var to = point(delta, sag, (double) (i + 1) / SEGMENTS);
            var normal = to.method_1020(from).method_1029();
            lineVertex(vertices, matrix, from, normal, width);
            lineVertex(vertices, matrix, to, normal, width);
        }
    }

    private static class_243 point(class_243 delta, double sag, double t) {
        return delta.method_1021(t).method_1031(0, -4 * sag * t * (1 - t), 0);
    }

    private static void lineVertex(class_4588 vertices, class_4587.class_4665 matrix,
                                   class_243 p, class_243 normal, float width) {
        vertices.method_56824(matrix, (float) p.field_1352, (float) p.field_1351, (float) p.field_1350)
            .method_1336(48, 39, 30, 255)
            .method_60831(matrix, (float) normal.field_1352, (float) normal.field_1351, (float) normal.field_1350)
            .method_75298(width);
    }

    private static void vertex(class_4588 vertices, class_4587.class_4665 matrix,
                               float x, float y, float u, float v, int light) {
        vertices.method_56824(matrix, x, y, 0).method_1336(255, 255, 255, 255)
            .method_22913(u, v).method_22922(class_4608.field_21444)
            .method_60803(light).method_60831(matrix, 0, 1, 0);
    }

    public static final class State extends class_10017 {
        private boolean visible;
        private class_243 delta = class_243.field_1353;
    }
}

