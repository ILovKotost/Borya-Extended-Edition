package net.donila.friend.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.donila.friend.debug.PathReport;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_1297;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_863;
import net.minecraft.class_4587.class_4665;
import net.minecraft.class_4597.class_4598;

@Environment(EnvType.CLIENT)
public final class PathDebugRenderer {
   private static final class_1921 LINES = class_1921.method_49043(2.5);
   private static final Map<Integer, PathReport> REPORTS = new HashMap<>();
   private static boolean enabled = false;

   private PathDebugRenderer() {
   }

   public static void toggle() {
      enabled = !enabled;
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public static void accept(PathReport report) {
      REPORTS.put(report.entityId(), report);
   }

   public static void forget() {
      REPORTS.clear();
   }

   public static void render(WorldRenderContext context) {
      if (enabled && !REPORTS.isEmpty()) {
         class_310 client = class_310.method_1551();
         class_4587 stack = context.matrixStack();
         if (client.field_1687 != null && stack != null) {
            class_243 camera = context.camera().method_19326();
            class_4597 consumers = context.consumers();

            for (Entry<Integer, PathReport> entry : REPORTS.entrySet()) {
               class_1297 friend = client.field_1687.method_8469(entry.getKey());
               if (friend != null) {
                  PathReport report = entry.getValue();
                  stack.method_22903();
                  labels(stack, consumers, report);
                  stack.method_22909();
                  stack.method_22903();
                  stack.method_22904(-camera.field_1352, -camera.field_1351, -camera.field_1350);
                  class_243 from = friend.method_19538().method_1031(0.0, 0.6, 0.0);
                  boxes(stack, consumers, report);
                  route(stack, consumers, report, from);
                  attempt(stack, consumers, report, from);
                  stack.method_22909();
               }
            }
         }
      }
   }

   private static void boxes(class_4587 stack, class_4597 consumers, PathReport report) {
      for (class_2338 pos : report.rejected()) {
         class_863.method_23102(stack, consumers, new class_238(pos).method_1014(0.004), 1.0F, 0.15F, 0.15F, 0.4F);
      }

      for (class_2338 pos : report.queued()) {
         class_863.method_23102(stack, consumers, new class_238(pos).method_1014(0.004), 1.0F, 0.9F, 0.2F, 0.3F);
      }

      if (report.target() != null) {
         class_863.method_23102(stack, consumers, new class_238(report.target()).method_1014(0.02), 0.2F, 1.0F, 0.35F, 0.55F);
      }
   }

   private static void route(class_4587 stack, class_4597 consumers, PathReport report, class_243 from) {
      List<class_2338> points = report.route();
      if (points.isEmpty()) {
         if (report.target() != null) {
            strip(stack, consumers, List.of(from, class_243.method_24953(report.target())), 0.2F, 1.0F, 0.35F);
         }
      } else {
         List<class_243> line = new ArrayList<>();
         line.add(from);

         for (class_2338 pos : points) {
            line.add(step(pos));
         }

         strip(stack, consumers, line, 0.2F, 1.0F, 0.35F);

         for (int i = 0; i < points.size(); i++) {
            boolean passed = i < report.nextNode();
            class_863.method_23102(stack, consumers, box(points.get(i)), 0.2F, 1.0F, 0.35F, passed ? 0.15F : 0.45F);
         }
      }
   }

   private static void attempt(class_4587 stack, class_4597 consumers, PathReport report, class_243 from) {
      List<class_2338> points = report.attempt();
      if (!points.isEmpty()) {
         List<class_243> line = new ArrayList<>();
         line.add(from);

         for (class_2338 pos : points) {
            line.add(step(pos));
         }

         strip(stack, consumers, line, 1.0F, 0.45F, 0.05F);
         class_863.method_23102(stack, consumers, box(points.get(points.size() - 1)).method_1011(0.28), 1.0F, 0.25F, 0.05F, 0.85F);
      }
   }

   private static class_243 step(class_2338 pos) {
      return new class_243(pos.method_10263() + 0.5, pos.method_10264() + 0.15, pos.method_10260() + 0.5);
   }

   private static class_238 box(class_2338 pos) {
      return new class_238(
         pos.method_10263() + 0.25,
         pos.method_10264() + 0.02,
         pos.method_10260() + 0.25,
         pos.method_10263() + 0.75,
         pos.method_10264() + 0.1,
         pos.method_10260() + 0.75
      );
   }

   private static void strip(class_4587 stack, class_4597 consumers, List<class_243> points, float r, float g, float b) {
      if (points.size() >= 2) {
         class_4588 lines = consumers.getBuffer(LINES);
         class_4665 pose = stack.method_23760();

         for (int i = 0; i < points.size(); i++) {
            class_243 point = points.get(i);
            class_243 next = points.get(Math.min(i + 1, points.size() - 1));
            class_243 normal = next.method_1020(point);
            normal = normal.method_1027() < 1.0E-6 ? new class_243(0.0, 1.0, 0.0) : normal.method_1029();
            lines.method_56824(pose, (float)point.field_1352, (float)point.field_1351, (float)point.field_1350)
               .method_22915(r, g, b, 0.9F)
               .method_60831(pose, (float)normal.field_1352, (float)normal.field_1351, (float)normal.field_1350);
         }

         if (consumers instanceof class_4598 source) {
            source.method_22994(LINES);
         }
      }
   }

   private static void labels(class_4587 stack, class_4597 consumers, PathReport report) {
      if (report.target() != null) {
         text(stack, consumers, "ЦЕЛЬ", report.target(), -13369515);
      }

      for (class_2338 pos : report.rejected()) {
         text(stack, consumers, "НЕТ ПУТИ", pos, -48060);
      }

      for (class_2338 pos : report.queued()) {
         text(stack, consumers, "в очереди", pos, -8909);
      }
   }

   private static void text(class_4587 stack, class_4597 consumers, String label, class_2338 pos, int color) {
      class_863.method_23105(stack, consumers, label, pos.method_10263() + 0.5, pos.method_10264() + 1.1, pos.method_10260() + 0.5, color);
   }
}
