package net.donila.friend.drop;

import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1799;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3959;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class Toss {
   public static final float SPEED = 0.3F;
   public static final float LIFT = 0.1F;
   public static final int DELAY = 40;
   static final double ДАЛЬ_НА_СКОРОСТЬ = 11.1;
   static final int ПОД_НОГИ_ЖДАТЬ = 10;
   static final float ПОД_НОГИ_ДАЛЬШЕ = 0.5F;
   static final double ВВЕРХ_ВПЛОТНУЮ = 1.2;
   static final double ВВЕРХ_НЕ_РЕЗЧЕ = 1.0;
   static final double ВВЕРХ_ВБОК_НЕ_РЕЗЧЕ = 0.6;

   private Toss() {
   }

   public static class_1542 toss(class_1309 who, class_1799 what, class_243 where) {
      return бросить(who, what, where, 0.3F, 40);
   }

   public static class_1542 подНоги(class_1309 who, class_1799 what, class_243 where) {
      double даль = Math.hypot(where.field_1352 - who.method_23317(), where.field_1350 - who.method_23321());
      return бросить(who, what, where, (float)Math.min(0.5, даль / 11.1), 10);
   }

   public static class_1542 вверх(class_1309 who, class_1799 what, class_243 where) {
      if (what != null && !what.method_7960()) {
         class_243 рука = new class_243(who.method_23317(), who.method_23320() - 0.3, who.method_23321());
         class_243 дуга = дугаВверх(who, рука, where);
         if (дуга == null) {
            return null;
         } else {
            class_1542 thrown = new class_1542(who.method_73183(), рука.field_1352, рука.field_1351, рука.field_1350, what.method_7972());
            thrown.method_18799(дуга);
            thrown.method_6981(who);
            thrown.method_6982(0);
            who.method_73183().method_8649(thrown);
            who.method_6104(class_1268.field_5808);
            return thrown;
         }
      } else {
         return null;
      }
   }

   public static boolean можноВверх(class_1309 who, class_243 where) {
      return дугаВверх(who, new class_243(who.method_23317(), who.method_23320() - 0.3, who.method_23321()), where) != null;
   }

   private static class_243 дугаВверх(class_1309 who, class_243 рука, class_243 where) {
      boolean вплотную = Math.hypot(where.field_1352 - рука.field_1352, where.field_1350 - рука.field_1350) <= 1.2;
      class_243 куда = вплотную ? new class_243(рука.field_1352, where.field_1351 + 0.3, рука.field_1350) : where.method_1031(0.0, 0.3, 0.0);
      double вбокX = куда.field_1352 - рука.field_1352;
      double вбокZ = куда.field_1350 - рука.field_1350;
      double вбок = Math.hypot(вбокX, вбокZ);
      double вверх = куда.field_1351 - рука.field_1351;
      double g = 0.04;
      double d = 0.98;
      double предел = -g / (1.0 - d);

      for (int тиков = 6; тиков <= 40; тиков++) {
         double сумма = (1.0 - Math.pow(d, тиков)) / (1.0 - d);
         double v0 = g + предел + (вверх - тиков * предел) / сумма;
         double w0 = вбок / сумма;
         double подлёт = предел + (v0 - g - предел) * Math.pow(d, тиков - 1);
         if (!(подлёт > -0.05) && !(v0 > 1.0) && !(w0 > 0.6)) {
            double wx = вбок < 1.0E-4 ? 0.0 : вбокX / вбок * w0;
            double wz = вбок < 1.0E-4 ? 0.0 : вбокZ / вбок * w0;
            if (чисто(who, рука, wx, v0, wz, тиков)) {
               return new class_243(wx, v0, wz);
            }
         }
      }

      return null;
   }

   private static boolean чисто(class_1309 who, class_243 от, double wx, double vy, double wz, int тиков) {
      class_243 было = от;
      double x = wx;
      double y = vy;
      double z = wz;
      if (!who.method_73183().method_18026(class_238.method_30048(от, 0.25, 0.25, 0.25))) {
         return false;
      } else {
         for (int т = 0; т < тиков; т++) {
            y -= 0.04;
            class_243 стало = было.method_1031(x, y, z);
            if (who.method_73183().method_17742(new class_3959(было, стало, class_3960.field_17558, class_242.field_1348, who)).method_17783()
                  != class_240.field_1333
               || !who.method_73183().method_18026(class_238.method_30048(стало, 0.25, 0.25, 0.25))) {
               return false;
            }

            было = стало;
            x *= 0.98;
            y *= 0.98;
            z *= 0.98;
         }

         return true;
      }
   }

   private static class_1542 бросить(class_1309 who, class_1799 what, class_243 where, float скорость, int ждать) {
      if (what != null && !what.method_7960()) {
         class_1542 thrown = new class_1542(who.method_73183(), who.method_23317(), who.method_23320() - 0.3, who.method_23321(), what.method_7972());
         class_243 aim = where == null ? who.method_5720() : where.method_1023(who.method_23317(), who.method_23320() - 0.3, who.method_23321());
         class_243 flat = new class_243(aim.field_1352, 0.0, aim.field_1350);
         class_243 push = flat.method_1027() < 1.0E-4 ? new class_243(0.0, 0.1F, 0.0) : flat.method_1029().method_1021(скорость).method_1031(0.0, 0.1F, 0.0);
         thrown.method_18799(push);
         thrown.method_6981(who);
         thrown.method_6982(ждать);
         who.method_73183().method_8649(thrown);
         who.method_6104(class_1268.field_5808);
         return thrown;
      } else {
         return null;
      }
   }

   public static class_1799 take(class_1263 bag, class_1799 like, int howMany) {
      if (bag != null && like != null && !like.method_7960() && howMany > 0) {
         class_1799 out = class_1799.field_8037;
         int left = howMany;

         for (int slot = 0; slot < bag.method_5439() && left > 0; slot++) {
            class_1799 there = bag.method_5438(slot);
            if (!there.method_7960() && class_1799.method_31577(there, like)) {
               int taken = Math.min(left, there.method_7947());
               if (out.method_7960()) {
                  out = there.method_46651(taken);
               } else {
                  out.method_7933(taken);
               }

               there.method_7934(taken);
               left -= taken;
               if (there.method_7960()) {
                  bag.method_5447(slot, class_1799.field_8037);
               }
            }
         }

         if (!out.method_7960()) {
            bag.method_5431();
         }

         return out;
      } else {
         return class_1799.field_8037;
      }
   }

   public static String name(class_1799 what) {
      if (what != null && !what.method_7960()) {
         String label = what.method_7964().getString();
         return what.method_7947() > 1 ? label + " ×" + what.method_7947() : label;
      } else {
         return "ничего";
      }
   }
}
