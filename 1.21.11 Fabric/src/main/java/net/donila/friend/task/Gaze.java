package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_4050;

public final class Gaze {
   public static final float HEAD_SLACK = 10.0F;
   static final float BODY_STEP = 9.0F;
   public static boolean ТЕЛО_У_НОГ = true;
   static final double ТА_ЖЕ_ТОЧКА = 1.0E-4;

   private Gaze() {
   }

   public static double вбокДо(class_1308 who, class_243 point) {
      double dx = point.field_1352 - who.method_23317();
      double dz = point.field_1350 - who.method_23321();
      if (dx * dx + dz * dz < 1.0E-6) {
         return 0.0;
      } else {
         float надо = (float)(class_3532.method_15349(dz, dx) * (180.0 / Math.PI)) - 90.0F;
         return Math.abs(class_3532.method_15393(надо - who.method_5791()));
      }
   }

   public static void глазами(BoryaEntity who, class_243 point) {
      class_243 было = who.eyes().точка();
      if (было == null || было.method_1025(point) > 1.0E-4) {
         who.eyes().смотреть(point, false);
      }
   }

   public static class_243 вПределахЗрачков(BoryaEntity who, class_243 point) {
      class_243 глаза = who.method_33571();
      double dx = point.field_1352 - глаза.field_1352;
      double dz = point.field_1350 - глаза.field_1350;
      double даль = Math.hypot(dx, dz);
      if (даль < 0.001) {
         return point;
      } else {
         float надо = (float)(class_3532.method_15349(dz, dx) * (180.0 / Math.PI)) - 90.0F;
         float мимо = class_3532.method_15393(надо - who.method_5791());
         float ход = who.eyes().ходЗрачков() * 0.9F;
         if (Math.abs(мимо) <= ход) {
            return point;
         } else {
            double поворот = Math.toRadians(who.method_5791() + Math.copySign(ход, мимо));
            return new class_243(глаза.field_1352 - Math.sin(поворот) * даль, point.field_1351, глаза.field_1350 + Math.cos(поворот) * даль);
         }
      }
   }

   public static void глазами(BoryaEntity who, class_1297 кто) {
      if (who.eyes().кто() != кто) {
         who.eyes().смотреть(кто);
      }
   }

   public static void отпустить(BoryaEntity who, Object куда) {
      if (куда != null) {
         class_243 глаза = who.eyes().точка();
         boolean наш = куда instanceof class_1297 кто
            ? who.eyes().кто() == кто
            : куда instanceof class_243 точка && глаза != null && глаза.method_1025(точка) <= 1.0E-4;
         if (наш) {
            who.eyes().отпустить();
         }
      }
   }

   public static void at(class_1308 who, class_243 point) {
      if (!who.method_41328(class_4050.field_18078)) {
         who.method_5988().method_20248(point.field_1352, point.field_1351, point.field_1350);
         double dx = point.field_1352 - who.method_23317();
         double dz = point.field_1350 - who.method_23321();
         if (!(dx * dx + dz * dz < 1.0E-4)) {
            float want = (float)(class_3532.method_15349(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            float off = class_3532.method_15393(want - who.field_6283);
            float reach = who.method_5986() - 10.0F;
            if (!(Math.abs(off) <= reach)) {
               if (!(ТЕЛО_У_НОГ && who instanceof WalkerEntity ходок) || !ходок.ногиВедутТело()) {
                  if (!(who instanceof BoryaEntity боря && боря.бежитОтЗлого())) {
                     float turn = class_3532.method_15363(off - Math.copySign(reach, off), -9.0F, 9.0F);
                     float yaw = who.field_6283 + turn;
                     who.method_5636(yaw);
                     who.method_36456(yaw);
                  }
               }
            }
         }
      }
   }
}
