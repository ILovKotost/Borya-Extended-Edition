package net.donila.friend.okno;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_2338;
import net.minecraft.class_2394;
import net.minecraft.class_2673;
import net.minecraft.class_2675;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class ЧастицыОкну {
   static final double У_БОРИ = 30.0;
   static final double ИГРА_ЧАСТИЦЫ = 32.0;
   static final double ИГРА_СОБЫТИЯ = 64.0;

   private ЧастицыОкну() {
   }

   public static <T extends class_2394> void частицы(
      class_3218 мир, T что, double x, double y, double z, int сколько, double dx, double dy, double dz, double скорость
   ) {
      for (class_3222 игрок : мир.method_18456()) {
         if (смотрит(игрок, мир, x, y, z, 32.0)) {
            игрок.field_13987.method_14364(new class_2675(что, true, false, x, y, z, (float)dx, (float)dy, (float)dz, (float)скорость, сколько));
         }
      }
   }

   public static void событие(class_3218 мир, int вид, class_2338 где, int данные) {
      for (class_3222 игрок : мир.method_18456()) {
         if (смотрит(игрок, мир, где.method_10263() + 0.5, где.method_10264() + 0.5, где.method_10260() + 0.5, 64.0)) {
            игрок.field_13987.method_14364(new class_2673(вид, где, данные, false));
         }
      }
   }

   private static boolean смотрит(class_3222 игрок, class_3218 мир, double x, double y, double z, double играШлёт) {
      if (игрок.field_7512 instanceof ОкноБори окно) {
         BoryaEntity var13 = окно.чей();
         if (var13 instanceof BoryaEntity && var13.method_73183() == мир) {
            return var13.method_5649(x, y, z) <= 900.0 && игрок.method_5649(x, y, z) > играШлёт * играШлёт && МирВокругБори.видноБоре(var13, x, y, z);
         }
      }

      return false;
   }
}
