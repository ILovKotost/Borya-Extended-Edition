package net.donila.friend.client;

import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Terrain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_1297;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_757;
import net.minecraft.class_863;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_4587.class_4665;
import net.minecraft.class_4597.class_4598;

@Environment(EnvType.CLIENT)
public final class RouteDebugRenderer {
   private static final class_1921 LINES = class_1921.method_49043(3.0);
   private static final Map<Long, RouteReport> ROUTES = new HashMap<>();
   private static int mode;
   private static final float[] HUMAN = new float[]{0.75F, 0.45F, 1.0F};
   private static final float[] START = new float[]{1.0F, 1.0F, 1.0F};
   private static final float[] WALK_THROUGH = new float[]{1.0F, 1.0F, 1.0F};
   private static final float[] DIGGING = new float[]{0.62F, 0.42F, 0.22F};

   private static long key(RouteReport report) {
      return (long)report.entityId() << 8 | report.channel() & 0xFF;
   }

   private RouteDebugRenderer() {
   }

   public static int cycle() {
      mode = (mode + 1) % 3;
      return mode;
   }

   public static void accept(RouteReport report) {
      if (report.steps().isEmpty()) {
         ROUTES.remove(key(report));
      } else {
         ROUTES.put(key(report), report);
         clock(report);
      }
   }

   private static void clock(RouteReport report) {
      if (mode != 0 && report.cells() > 0) {
         class_310 client = class_310.method_1551();
         if (client.field_1724 != null) {
            double perCell = report.millis() * 1000.0 / report.cells();
            client.field_1724
               .method_7353(
                  class_2561.method_43470(
                     String.format(
                        "%s  %.1f мс · %d клеток · %.0f мкс/клетка", report.channel() == 1 ? "Указка:" : "Ходок:", report.millis(), report.cells(), perCell
                     )
                  ),
                  true
               );
         }
      }
   }

   public static void forget() {
      ROUTES.clear();
   }

   public static void render(WorldRenderContext context) {
      if (mode != 0 && !ROUTES.isEmpty()) {
         class_310 client = class_310.method_1551();
         class_4587 stack = context.matrixStack();
         if (client.field_1687 != null && stack != null) {
            class_243 camera = context.camera().method_19326();
            class_4597 consumers = context.consumers();

            for (Entry<Long, RouteReport> entry : ROUTES.entrySet()) {
               class_1297 author = client.field_1687.method_8469((int)(entry.getKey() >> 8));
               if (author != null) {
                  RouteReport report = entry.getValue();
                  boolean owned = report.step() >= 0;
                  boolean human = report.channel() == 2;
                  stack.method_22903();
                  if (report.goal() != null) {
                     class_863.method_23105(
                        stack,
                        consumers,
                        "ЦЕЛЬ",
                        report.goal().method_10263() + 0.5,
                        report.goal().method_10264() + 1.2,
                        report.goal().method_10260() + 0.5,
                        -1
                     );
                  }

                  if (mode == 2) {
                     List<class_2338> steps = report.steps();

                     for (int i = 0; i < steps.size(); i++) {
                        class_2338 pos = steps.get(i);
                        class_863.method_23105(stack, consumers, String.valueOf(i), pos.method_10263() + 0.5, floor(pos) + 0.35, pos.method_10260() + 0.5, -1);
                     }
                  }

                  stack.method_22909();
                  stack.method_22903();
                  stack.method_22904(-camera.field_1352, -camera.field_1351, -camera.field_1350);
                  class_2338 first = report.steps().isEmpty() ? null : report.steps().get(0);
                  class_243 from = !owned && first != null
                     ? new class_243(first.method_10263() + 0.5, first.method_10264() + 0.2, first.method_10260() + 0.5)
                     : author.method_19538().method_1031(0.0, 0.5, 0.0);
                  draw(stack, consumers, report, from, human, owned);
                  stack.method_22909();
               }
            }
         }
      }
   }

   private static void draw(class_4587 stack, class_4597 consumers, RouteReport report, class_243 from, boolean human, boolean owned) {
      List<class_2338> steps = report.steps();
      List<RouteDebugRenderer.Ghost> ghosts = new ArrayList<>();
      List<class_243[]> threads = new ArrayList<>();
      List<class_2338> cells = new ArrayList<>(3);
      List<class_243> line = new ArrayList<>(steps.size() + 1);
      line.add(from);

      for (class_2338 pos : steps) {
         line.add(new class_243(pos.method_10263() + 0.5, floor(pos) + 0.2, pos.method_10260() + 0.5));
      }

      strip(stack, consumers, line);

      for (int i = 0; i < steps.size(); i++) {
         boolean passed = i <= report.step();
         float[] rgb = human ? HUMAN : (i == 0 ? START : colorOf(kindAt(report, i - 1)));
         class_2338 pos = steps.get(i);
         class_238 shape = human ? new class_238(pos).method_1011(0.25) : (owned ? tile(pos) : footing(pos));
         class_863.method_23102(stack, consumers, shape, rgb[0], rgb[1], rgb[2], human ? 0.55F : (passed ? 0.15F : 0.55F));
         if (!human && i > 0) {
            class_2338 was = steps.get(i - 1);
            cells.clear();
            Moves.broken(class_310.method_1551().field_1687, was, pos, height(), width(), Move.Kind.values()[kindAt(report, i - 1)], cells);
            if (!cells.isEmpty()) {
               for (class_2338 cell : cells) {
                  ghosts.add(new RouteDebugRenderer.Ghost(new class_238(cell).method_1014(0.006), DIGGING));
               }

               ghosts.add(
                  new RouteDebugRenderer.Ghost(
                     new class_238(
                        pos.method_10263() + 0.18,
                        pos.method_10264() + 0.03,
                        pos.method_10260() + 0.18,
                        pos.method_10263() + 0.82,
                        pos.method_10264() + 0.09,
                        pos.method_10260() + 0.82
                     ),
                     WALK_THROUGH
                  )
               );
               threads.add(
                  new class_243[]{
                     new class_243(was.method_10263() + 0.5, floor(was) + 0.06, was.method_10260() + 0.5),
                     new class_243(pos.method_10263() + 0.5, pos.method_10264() + 0.06, pos.method_10260() + 0.5)
                  }
               );
            }
         }
      }

      if (report.goal() != null) {
         class_863.method_23102(stack, consumers, new class_238(report.goal()).method_1011(0.2), 1.0F, 1.0F, 1.0F, 0.35F);
      }

      if (consumers instanceof class_4598 source) {
         source.method_22993();
      }

      outline(stack, ghosts, threads);
   }

   private static int kindAt(RouteReport report, int index) {
      return index >= 0 && index < report.kinds().size() ? report.kinds().get(index) : 0;
   }

   private static double floor(class_2338 pos) {
      class_310 client = class_310.method_1551();
      return client.field_1687 == null ? pos.method_10264() : Terrain.footHeight(client.field_1687, pos);
   }

   private static class_238 tile(class_2338 pos) {
      double y = floor(pos);
      return new class_238(pos.method_10263() + 0.2, y + 0.02, pos.method_10260() + 0.2, pos.method_10263() + 0.8, y + 0.12, pos.method_10260() + 0.8);
   }

   private static class_238 footing(class_2338 pos) {
      class_310 client = class_310.method_1551();
      if (client.field_1687 == null) {
         return tile(pos);
      } else {
         double y = floor(pos);
         double east = Terrain.footingReach(client.field_1687, pos, 1.0, 0.0);
         double west = Terrain.footingReach(client.field_1687, pos, -1.0, 0.0);
         double south = Terrain.footingReach(client.field_1687, pos, 0.0, 1.0);
         double north = Terrain.footingReach(client.field_1687, pos, 0.0, -1.0);
         return new class_238(
            pos.method_10263() + 0.5 - west,
            y + 0.02,
            pos.method_10260() + 0.5 - north,
            pos.method_10263() + 0.5 + east,
            y + 0.14,
            pos.method_10260() + 0.5 + south
         );
      }
   }

   private static float[] colorOf(int kind) {
      return switch (kind) {
         case 0 -> new float[]{0.25F, 1.0F, 0.35F};
         case 1 -> new float[]{0.3F, 0.8F, 1.0F};
         case 2 -> new float[]{1.0F, 0.9F, 0.2F};
         case 3 -> new float[]{1.0F, 0.55F, 0.15F};
         case 4 -> new float[]{1.0F, 0.2F, 0.5F};
         default -> new float[]{0.62F, 0.42F, 0.22F};
      };
   }

   private static double height() {
      return ModEntities.WALKER.method_18386().comp_2186();
   }

   private static double width() {
      return ModEntities.WALKER.method_18386().comp_2185();
   }

   private static void outline(class_4587 stack, List<RouteDebugRenderer.Ghost> ghosts, List<class_243[]> threads) {
      if (!ghosts.isEmpty() || !threads.isEmpty()) {
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE_MINUS_SRC_ALPHA, class_4535.ONE, class_4534.ZERO);
         RenderSystem.lineWidth(3.0F);
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.disableDepthTest();
         RenderSystem.setShader(class_757::method_34535);
         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27377, class_290.field_29337);

         for (RouteDebugRenderer.Ghost ghost : ghosts) {
            edges(buffer, stack, ghost.box(), ghost.rgb());
         }

         for (class_243[] thread : threads) {
            edge(
               buffer,
               stack,
               thread[0].field_1352,
               thread[0].field_1351,
               thread[0].field_1350,
               thread[1].field_1352,
               thread[1].field_1351,
               thread[1].field_1350,
               WALK_THROUGH
            );
         }

         class_286.method_43433(buffer.method_60800());
         RenderSystem.enableDepthTest();
         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
         RenderSystem.disableBlend();
      }
   }

   private static void edges(class_287 buffer, class_4587 stack, class_238 b, float[] rgb) {
      double[][] corners = new double[][]{
         {b.field_1323, b.field_1321}, {b.field_1320, b.field_1321}, {b.field_1320, b.field_1324}, {b.field_1323, b.field_1324}
      };

      for (int i = 0; i < 4; i++) {
         double[] a = corners[i];
         double[] c = corners[(i + 1) % 4];
         edge(buffer, stack, a[0], b.field_1322, a[1], c[0], b.field_1322, c[1], rgb);
         edge(buffer, stack, a[0], b.field_1325, a[1], c[0], b.field_1325, c[1], rgb);
         edge(buffer, stack, a[0], b.field_1322, a[1], a[0], b.field_1325, a[1], rgb);
      }
   }

   private static void edge(class_287 buffer, class_4587 stack, double x1, double y1, double z1, double x2, double y2, double z2, float[] rgb) {
      double dx = x2 - x1;
      double dy = y2 - y1;
      double dz = z2 - z1;
      double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
      if (!(len < 1.0E-9)) {
         float nx = (float)(dx / len);
         float ny = (float)(dy / len);
         float nz = (float)(dz / len);
         class_4665 pose = stack.method_23760();
         buffer.method_56824(pose, (float)x1, (float)y1, (float)z1).method_22915(rgb[0], rgb[1], rgb[2], 1.0F).method_60831(pose, nx, ny, nz);
         buffer.method_56824(pose, (float)x2, (float)y2, (float)z2).method_22915(rgb[0], rgb[1], rgb[2], 1.0F).method_60831(pose, nx, ny, nz);
      }
   }

   private static void strip(class_4587 stack, class_4597 consumers, List<class_243> points) {
      strip(stack, consumers, points, null);
   }

   private static void strip(class_4587 stack, class_4597 consumers, List<class_243> points, float[] rgb) {
      if (points.size() >= 2) {
         class_4588 lines = consumers.getBuffer(LINES);
         class_4665 pose = stack.method_23760();

         for (int i = 0; i < points.size(); i++) {
            class_243 point = points.get(i);
            class_243 next = points.get(Math.min(i + 1, points.size() - 1));
            class_243 normal = next.method_1020(point);
            normal = normal.method_1027() < 1.0E-6 ? new class_243(0.0, 1.0, 0.0) : normal.method_1029();
            lines.method_56824(pose, (float)point.field_1352, (float)point.field_1351, (float)point.field_1350)
               .method_22915(rgb == null ? 1.0F : rgb[0], rgb == null ? 1.0F : rgb[1], rgb == null ? 1.0F : rgb[2], 0.9F)
               .method_60831(pose, (float)normal.field_1352, (float)normal.field_1351, (float)normal.field_1350);
         }

         if (consumers instanceof class_4598 source) {
            source.method_22994(LINES);
         }
      }
   }

   @Environment(EnvType.CLIENT)
   private record Ghost(class_238 box, float[] rgb) {
   }
}
