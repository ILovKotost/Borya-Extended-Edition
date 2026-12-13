package net.donila.friend.client;

import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.List;
import java.util.Locale;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeZones;
import net.donila.friend.home.PlacedAsk;
import net.donila.friend.home.PlacedMarks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_4587.class_4665;

@Environment(EnvType.CLIENT)
public final class PlacedRenderer {
   private static final int ОКРЕСТ = 48;
   private static final int КАЖДЫЕ = 20;
   private static final float[] ЦВЕТ = new float[]{1.0F, 0.78F, 0.25F};
   private static int режим;
   private static int ждать;
   private static LongOpenHashSet клетки = new LongOpenHashSet();
   private static int[] рёбра = new int[0];
   private static List<HomeZones.Зона> зоны = List.of();

   private PlacedRenderer() {
   }

   public static int toggle() {
      режим = (режим + 1) % 3;
      ждать = 0;
      if (режим == 0) {
         forget();
      }

      return режим;
   }

   public static void forget() {
      клетки = new LongOpenHashSet();
      рёбра = new int[0];
      зоны = List.of();
   }

   public static void tick(class_310 client) {
      if (режим != 0 && client.field_1724 != null && client.method_1562() != null) {
         if (--ждать <= 0) {
            ждать = 20;
            ClientPlayNetworking.send(new PlacedAsk(48));
         }
      }
   }

   public static void accept(PlacedMarks marks) {
      if (режим != 0) {
         LongOpenHashSet новые = new LongOpenHashSet(marks.cells());
         if (!новые.equals(клетки)) {
            клетки = новые;
            рёбра = контур(новые);
         }
      }
   }

   public static void accept(HomeZones оценки) {
      if (режим != 0) {
         зоны = оценки.зоны();
         class_310 client = class_310.method_1551();
         if (режим == 2 && client.field_1724 != null) {
            HomeZones.Зона здесь = где(client.field_1724.method_23317(), client.field_1724.method_23321());
            client.field_1724
               .method_7353(
                  class_2561.method_43470(
                     здесь == null
                        ? "[дом] зон рядом нет"
                        : String.format(
                              Locale.ROOT,
                              "[дом] %.0f%%, %s — %s%s",
                              здесь.вероятность() * 100.0,
                              HomeGuess.ступень(здесь.вероятность()).слово,
                              HomeGuess.словами(здесь.улики()),
                              HomeGuess.материалом(здесь.доли()).isEmpty() ? "" : "; " + HomeGuess.материалом(здесь.доли())
                           )
                           + (здесь.природные() < 0.05F ? "" : String.format(Locale.ROOT, "; стены природные %.0f%%", здесь.природные() * 100.0F))
                           + (здесь.обжито() < 0.05F ? "" : String.format(Locale.ROOT, "; обжито %.0f%%", здесь.обжито() * 100.0F))
                           + (здесь.боря() < 0 ? "" : "; Боря: «" + HomeGuess.Ступень.values()[здесь.боря()].слово + "»")
                  ),
                  true
               );
         }
      }
   }

   private static HomeZones.Зона где(double px, double pz) {
      HomeZones.Зона ближе = null;
      double лучше = Double.MAX_VALUE;

      for (HomeZones.Зона з : зоны) {
         if (внутри(з, px, pz)) {
            return з;
         }

         double cx = 0.0;
         double cz = 0.0;

         for (int i = 0; i < з.x().length; i++) {
            cx += з.x()[i] / з.x().length;
            cz += з.z()[i] / з.z().length;
         }

         double д = (cx - px) * (cx - px) + (cz - pz) * (cz - pz);
         if (д < лучше) {
            лучше = д;
            ближе = з;
         }
      }

      return ближе;
   }

   private static boolean внутри(HomeZones.Зона з, double px, double pz) {
      int n = з.x().length;

      for (int i = 0; i < n; i++) {
         int j = (i + 1) % n;
         if ((з.x()[j] - з.x()[i]) * (pz - з.z()[i]) - (з.z()[j] - з.z()[i]) * (px - з.x()[i]) < 0.0) {
            return false;
         }
      }

      return true;
   }

   public static int[] контур(LongOpenHashSet s) {
      IntArrayList out = new IntArrayList();
      LongOpenHashSet[] видел = new LongOpenHashSet[]{new LongOpenHashSet(), new LongOpenHashSet(), new LongOpenHashSet()};
      LongIterator var3 = s.iterator();

      while (var3.hasNext()) {
         long к = (Long)var3.next();
         int x = class_2338.method_10061(к);
         int y = class_2338.method_10071(к);
         int z = class_2338.method_10083(к);

         for (int ось = 0; ось < 3; ось++) {
            for (int a = 0; a <= 1; a++) {
               for (int b = 0; b <= 1; b++) {
                  int ex = x + (ось == 0 ? 0 : a);
                  int ey = y + (ось == 1 ? 0 : (ось == 0 ? a : b));
                  int ez = z + (ось == 2 ? 0 : b);
                  if (видел[ось].add(class_2338.method_10064(ex, ey, ez))) {
                     boolean p00;
                     boolean p10;
                     boolean p01;
                     boolean p11;
                     if (ось == 0) {
                        p00 = s.contains(class_2338.method_10064(ex, ey - 1, ez - 1));
                        p10 = s.contains(class_2338.method_10064(ex, ey, ez - 1));
                        p01 = s.contains(class_2338.method_10064(ex, ey - 1, ez));
                        p11 = s.contains(class_2338.method_10064(ex, ey, ez));
                     } else if (ось == 1) {
                        p00 = s.contains(class_2338.method_10064(ex - 1, ey, ez - 1));
                        p10 = s.contains(class_2338.method_10064(ex, ey, ez - 1));
                        p01 = s.contains(class_2338.method_10064(ex - 1, ey, ez));
                        p11 = s.contains(class_2338.method_10064(ex, ey, ez));
                     } else {
                        p00 = s.contains(class_2338.method_10064(ex - 1, ey - 1, ez));
                        p10 = s.contains(class_2338.method_10064(ex, ey - 1, ez));
                        p01 = s.contains(class_2338.method_10064(ex - 1, ey, ez));
                        p11 = s.contains(class_2338.method_10064(ex, ey, ez));
                     }

                     int n = (p00 ? 1 : 0) + (p10 ? 1 : 0) + (p01 ? 1 : 0) + (p11 ? 1 : 0);
                     if (n == 1 || n == 3 || n == 2 && p00 == p11) {
                        out.add(ex);
                        out.add(ey);
                        out.add(ez);
                        out.add(ex + (ось == 0 ? 1 : 0));
                        out.add(ey + (ось == 1 ? 1 : 0));
                        out.add(ez + (ось == 2 ? 1 : 0));
                     }
                  }
               }
            }
         }
      }

      return out.toIntArray();
   }

   public static void render(WorldRenderContext context) {
      if (режим != 0 && (режим == 1 ? рёбра.length != 0 : !зоны.isEmpty())) {
         class_4587 stack = context.matrixStack();
         class_243 камера = context.camera().method_19326();
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE_MINUS_SRC_ALPHA, class_4535.ONE, class_4534.ZERO);
         RenderSystem.lineWidth(2.5F);
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.setShader(class_757::method_34535);
         RenderSystem.disableDepthTest();
         показать(stack, камера, 0.3F);
         RenderSystem.enableDepthTest();
         показать(stack, камера, 1.0F);
         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
         RenderSystem.disableBlend();
      }
   }

   private static void показать(class_4587 stack, class_243 камера, float альфа) {
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27377, class_290.field_29337);
      class_4665 pose = stack.method_23760();
      if (режим == 1) {
         for (int i = 0; i + 5 < рёбра.length; i += 6) {
            линия(buffer, pose, камера, ЦВЕТ, альфа, рёбра[i], рёбра[i + 1], рёбра[i + 2], рёбра[i + 3], рёбра[i + 4], рёбра[i + 5]);
         }
      } else {
         for (HomeZones.Зона з : зоны) {
            float[] цвет = цвет(з.вероятность());
            int n = з.x().length;

            for (int i = 0; i < n; i++) {
               int j = (i + 1) % n;
               линия(buffer, pose, камера, цвет, альфа, з.x()[i], з.низ(), з.z()[i], з.x()[j], з.низ(), з.z()[j]);
               линия(buffer, pose, камера, цвет, альфа, з.x()[i], з.верх(), з.z()[i], з.x()[j], з.верх(), з.z()[j]);
               линия(buffer, pose, камера, цвет, альфа, з.x()[i], з.низ(), з.z()[i], з.x()[i], з.верх(), з.z()[i]);
            }
         }
      }

      class_286.method_43433(buffer.method_60800());
   }

   private static float[] цвет(float p) {
      return switch (HomeGuess.ступень(p)) {
         case ПОСТРОЙКА -> new float[]{0.6F, 0.6F, 0.6F};
         case ВРЕМЯНКА -> new float[]{1.0F, 0.65F, 0.2F};
         case ПОЧТИ_ДОМ -> new float[]{0.75F, 0.95F, 0.3F};
         case ДОМ -> new float[]{0.25F, 1.0F, 0.35F};
      };
   }

   private static void линия(
      class_287 buffer, class_4665 pose, class_243 камера, float[] цвет, float альфа, double x1, double y1, double z1, double x2, double y2, double z2
   ) {
      double dx = x2 - x1;
      double dy = y2 - y1;
      double dz = z2 - z1;
      double длина = Math.sqrt(dx * dx + dy * dy + dz * dz);
      if (!(длина < 1.0E-9)) {
         float nx = (float)(dx / длина);
         float ny = (float)(dy / длина);
         float nz = (float)(dz / длина);
         buffer.method_56824(pose, (float)(x1 - камера.field_1352), (float)(y1 - камера.field_1351), (float)(z1 - камера.field_1350))
            .method_22915(цвет[0], цвет[1], цвет[2], альфа)
            .method_60831(pose, nx, ny, nz);
         buffer.method_56824(pose, (float)(x2 - камера.field_1352), (float)(y2 - камера.field_1351), (float)(z2 - камера.field_1350))
            .method_22915(цвет[0], цвет[1], цвет[2], альфа)
            .method_60831(pose, nx, ny, nz);
      }
   }
}
