package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.donila.friend.home.BoryaBeds;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.class_1921;
import net.minecraft.class_2244;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_638;
import net.minecraft.class_761;
import net.minecraft.class_4587.class_4665;

@Environment(EnvType.CLIENT)
public final class BedPawRenderer {
   private static final class_2960 ЛАПКА = McFriend.id("textures/block/borya_paw.png");
   private static final float ПИКСЕЛЬ = 0.015625F;
   static final float ШИРЕ = 0.375F;
   static final float ДЛИНЕ = 0.328125F;
   static final float ОТ_ИЗГОЛОВЬЯ = 0.1015625F;
   static final float ВЫСОТА = 0.5665F;
   private static final double ВИДНО = 48.0;
   private static long[] кровати = new long[0];

   private BedPawRenderer() {
   }

   public static void accept(BoryaBeds пакет) {
      кровати = пакет.heads();
   }

   public static void forget() {
      кровати = new long[0];
   }

   static float[][] углы(class_2350 смотрит) {
      float кИзголовьюX = смотрит.method_10148();
      float кИзголовьюZ = смотрит.method_10165();
      float поперёкX = -кИзголовьюZ;
      float поперёкZ = кИзголовьюX;
      float[][] текстура = new float[][]{{0.0F, 0.0F}, {1.0F, 0.0F}, {1.0F, 1.0F}, {0.0F, 1.0F}};
      float[][] углы = new float[4][];

      for (int i = 0; i < 4; i++) {
         float поперёк = (текстура[i][0] - 0.5F) * 0.375F;
         float отИзголовья = 0.1015625F + текстура[i][1] * 0.328125F;
         float x = 0.5F + кИзголовьюX * (0.5F - отИзголовья) + поперёкX * поперёк;
         float z = 0.5F + кИзголовьюZ * (0.5F - отИзголовья) + поперёкZ * поперёк;
         углы[i] = new float[]{x, z, текстура[i][0], текстура[i][1]};
      }

      return углы;
   }

   public static void render(WorldRenderContext context) {
      if (кровати.length != 0) {
         class_638 мир = net.minecraft.class_310.method_1551().field_1687;
         class_4597 буферы = context.consumers();
         if (мир != null && буферы != null) {
            class_243 камера = context.worldState().field_63082.field_63078;
            class_4587 стопка = context.matrices();
            class_4588 кисть = null;

            for (long к : кровати) {
               class_2338 где = class_2338.method_10092(к);
               if (!(где.method_19770(камера) > 2304.0)) {
                  class_2680 s = мир.method_8320(где);
                  if (s.method_26204() instanceof class_2244 && s.method_11654(class_2244.field_9967) == class_2742.field_12560) {
                     if (кисть == null) {
                        кисть = буферы.method_73477(net.minecraft.class_12249.method_75994(ЛАПКА));
                     }

                     int свет = class_761.method_23794(мир, где);
                     стопка.method_22903();
                     стопка.method_22904(где.method_10263() - камера.field_1352, где.method_10264() - камера.field_1351, где.method_10260() - камера.field_1350);
                     class_4665 поза = стопка.method_23760();

                     for (float[] у : углы((class_2350)s.method_11654(class_2244.field_11177))) {
                        кисть.method_56824(поза, у[0], 0.5665F, у[1])
                           .method_1336(255, 255, 255, 255)
                           .method_22913(у[2], у[3])
                           .method_22922(class_4608.field_21444)
                           .method_60803(свет)
                           .method_60831(поза, 0.0F, 1.0F, 0.0F);
                     }

                     стопка.method_22909();
                  }
               }
            }
         }
      }
   }
}
