package net.donila.friend.port;

import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_259;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_9848;
import net.minecraft.class_9974;
import net.minecraft.class_12249;

public final class WorldOutlines {
    private WorldOutlines() {}

    public static void draw(class_4587 matrices, class_4597 consumers, class_238 box,
                            float red, float green, float blue, float alpha) {
        var lines = consumers.method_73477(class_12249.method_76668());
        int color = class_9848.method_61318(alpha, red, green, blue);
        class_9974.method_62296(matrices, lines, class_259.method_1078(box), 0, 0, 0, color, 2.5f);
    }

    public static void strip(class_4587 matrices, class_4597 consumers, List<class_243> points,
                             int color, float width) {
        var buffer = consumers.method_73477(class_12249.method_76668());
        var pose = matrices.method_23760();
        for (int i = 1; i < points.size(); i++) {
            var from = points.get(i - 1);
            var to = points.get(i);
            var direction = to.method_1020(from);
            if (direction.method_1027() < 1e-8) continue;
            var normal = direction.method_1029();
            vertex(buffer, pose, from, normal, color, width);
            vertex(buffer, pose, to, normal, color, width);
        }
    }

    private static void vertex(class_4588 out, class_4587.class_4665 pose, class_243 point,
                               class_243 normal, int color, float width) {
        out.method_56824(pose, (float)point.field_1352, (float)point.field_1351, (float)point.field_1350)
            .method_39415(color)
            .method_60831(pose, (float)normal.field_1352, (float)normal.field_1351, (float)normal.field_1350)
            .method_75298(width);
    }

    public static void label(WorldRenderContext context, String label, double x, double y, double z, int color, float scale) {
        var camera = context.worldState().field_63082;
        var stack = context.matrices();
        var font = class_310.method_1551().field_1772;
        var line = class_2561.method_43470(label).method_30937();
        stack.method_22903();
        try {
            stack.method_22904(x - camera.field_63078.field_1352,
                y - camera.field_63078.field_1351, z - camera.field_63078.field_1350);
            stack.method_22907(camera.field_63081);
            stack.method_22905(scale, -scale, scale);
            font.method_22942(line, -font.method_30880(line) / 2f, 0, color, false,
                stack.method_23760().method_23761(), context.consumers(), class_327.class_6415.field_33993, 0, 0xF000F0);
        } finally {
            stack.method_22909();
        }
    }
}
