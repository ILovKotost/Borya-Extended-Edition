package net.donila.friend.client;

import net.donila.friend.debug.BoxReport;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_863;
import net.minecraft.class_4587.class_4665;

@Environment(EnvType.CLIENT)
public final class BoxRenderer {
   private static final float[] EDGE = new float[]{1.0F, 0.82F, 0.15F};
   private static final float[] FIRST = new float[]{0.35F, 0.85F, 1.0F};
   private static final float[] SECOND = new float[]{1.0F, 0.45F, 0.35F};
   private static final double FAR = 192.0;
   private static BoxReport shown = BoxReport.none();

   private BoxRenderer() {
   }

   public static void accept(BoxReport report) {
      shown = report;
   }

   public static void forget() {
      shown = BoxReport.none();
   }

   public static void render(WorldRenderContext context) {
      BoxReport box = shown;
      if (box.hasA() || box.hasB()) {
         class_310 client = class_310.method_1551();
         class_4587 stack = context.matrices();
         if (client.field_1687 != null && stack != null) {
            class_243 camera = context.worldState().field_63082.field_63078;
            class_4597 consumers = context.consumers();
            stack.method_22903();
            stack.method_22904(-camera.field_1352, -camera.field_1351, -camera.field_1350);
            if (box.hasA() && box.hasB()) {
               class_238 whole = whole(box.a(), box.b());
               if (whole.method_1005().method_1022(camera) < 192.0) {
                  net.donila.friend.port.WorldOutlines.draw(stack, consumers, whole.method_1011(0.01), EDGE[0], EDGE[1], EDGE[2], 0.06F);
               }
            }

            if (box.hasA()) {
               net.donila.friend.port.WorldOutlines.draw(stack, consumers, new class_238(box.a()).method_1014(0.01), FIRST[0], FIRST[1], FIRST[2], 0.55F);
            }

            if (box.hasB()) {
               net.donila.friend.port.WorldOutlines.draw(stack, consumers, new class_238(box.b()).method_1014(0.01), SECOND[0], SECOND[1], SECOND[2], 0.55F);
            }

            lines(stack, consumers, box);
            stack.method_22909();
         }
      }
   }

   private static void lines(class_4587 stack, class_4597 consumers, BoxReport box) {
      if (!box.hasA() || !box.hasB()) return;
      edges(consumers.method_73477(WorldLineLayers.THROUGH), stack, whole(box.a(), box.b()));
   }

   private static class_238 whole(class_2338 a, class_2338 b) {
      return new class_238(
         Math.min(a.method_10263(), b.method_10263()),
         Math.min(a.method_10264(), b.method_10264()),
         Math.min(a.method_10260(), b.method_10260()),
         Math.max(a.method_10263(), b.method_10263()) + 1.0,
         Math.max(a.method_10264(), b.method_10264()) + 1.0,
         Math.max(a.method_10260(), b.method_10260()) + 1.0
      );
   }

   private static void edges(net.minecraft.class_4588 buffer, class_4587 stack, class_238 b) {
      double[][] corners = new double[][]{
         {b.field_1323, b.field_1321}, {b.field_1320, b.field_1321}, {b.field_1320, b.field_1324}, {b.field_1323, b.field_1324}
      };

      for (int i = 0; i < 4; i++) {
         double[] a = corners[i];
         double[] c = corners[(i + 1) % 4];
         edge(buffer, stack, a[0], b.field_1322, a[1], c[0], b.field_1322, c[1]);
         edge(buffer, stack, a[0], b.field_1325, a[1], c[0], b.field_1325, c[1]);
         edge(buffer, stack, a[0], b.field_1322, a[1], a[0], b.field_1325, a[1]);
      }
   }

   private static void edge(net.minecraft.class_4588 buffer, class_4587 stack, double x1, double y1, double z1, double x2, double y2, double z2) {
      double dx = x2 - x1;
      double dy = y2 - y1;
      double dz = z2 - z1;
      double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
      if (!(len < 1.0E-9)) {
         float nx = (float)(dx / len);
         float ny = (float)(dy / len);
         float nz = (float)(dz / len);
         class_4665 pose = stack.method_23760();
         buffer.method_56824(pose, (float)x1, (float)y1, (float)z1).method_22915(EDGE[0], EDGE[1], EDGE[2], 1.0F).method_60831(pose, nx, ny, nz).method_75298(3f);
         buffer.method_56824(pose, (float)x2, (float)y2, (float)z2).method_22915(EDGE[0], EDGE[1], EDGE[2], 1.0F).method_60831(pose, nx, ny, nz).method_75298(3f);
      }
   }
}
