package net.donila.friend.client;

import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import net.donila.friend.debug.BoxReport;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_757;
import net.minecraft.class_863;
import net.minecraft.class_293.class_5596;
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
         class_4587 stack = context.matrixStack();
         if (client.field_1687 != null && stack != null) {
            class_243 camera = context.camera().method_19326();
            class_4597 consumers = context.consumers();
            stack.method_22903();
            stack.method_22904(-camera.field_1352, -camera.field_1351, -camera.field_1350);
            if (box.hasA() && box.hasB()) {
               class_238 whole = whole(box.a(), box.b());
               if (whole.method_1005().method_1022(camera) < 192.0) {
                  class_863.method_23102(stack, consumers, whole.method_1011(0.01), EDGE[0], EDGE[1], EDGE[2], 0.06F);
               }
            }

            if (box.hasA()) {
               class_863.method_23102(stack, consumers, new class_238(box.a()).method_1014(0.01), FIRST[0], FIRST[1], FIRST[2], 0.55F);
            }

            if (box.hasB()) {
               class_863.method_23102(stack, consumers, new class_238(box.b()).method_1014(0.01), SECOND[0], SECOND[1], SECOND[2], 0.55F);
            }

            lines(stack, box);
            stack.method_22909();
         }
      }
   }

   private static void lines(class_4587 stack, BoxReport box) {
      if (box.hasA() && box.hasB()) {
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE_MINUS_SRC_ALPHA, class_4535.ONE, class_4534.ZERO);
         RenderSystem.lineWidth(3.0F);
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.disableDepthTest();
         RenderSystem.setShader(class_757::method_34535);
         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27377, class_290.field_29337);
         edges(buffer, stack, whole(box.a(), box.b()));
         class_286.method_43433(buffer.method_60800());
         RenderSystem.enableDepthTest();
         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
         RenderSystem.disableBlend();
      }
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

   private static void edges(class_287 buffer, class_4587 stack, class_238 b) {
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

   private static void edge(class_287 buffer, class_4587 stack, double x1, double y1, double z1, double x2, double y2, double z2) {
      double dx = x2 - x1;
      double dy = y2 - y1;
      double dz = z2 - z1;
      double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
      if (!(len < 1.0E-9)) {
         float nx = (float)(dx / len);
         float ny = (float)(dy / len);
         float nz = (float)(dz / len);
         class_4665 pose = stack.method_23760();
         buffer.method_56824(pose, (float)x1, (float)y1, (float)z1).method_22915(EDGE[0], EDGE[1], EDGE[2], 1.0F).method_60831(pose, nx, ny, nz);
         buffer.method_56824(pose, (float)x2, (float)y2, (float)z2).method_22915(EDGE[0], EDGE[1], EDGE[2], 1.0F).method_60831(pose, nx, ny, nz);
      }
   }
}
