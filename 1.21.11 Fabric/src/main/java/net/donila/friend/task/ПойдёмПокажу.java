package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Surface;
import net.donila.friend.move.Terrain;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2902.class_2903;
import net.minecraft.class_3218;

final class ПойдёмПокажу implements Task {
   private class_1657 игрок;
   private class_2338 место;
   private class_2338 прошлое;
   private class_243 откудаИгрок;
   private int маршрут = -1;
   private long скоро;
   private long срок;
   private long доСледующегоШага;
   private boolean ведёт;
   private boolean готово;

   public String name() { return "зовёт посмотреть"; }
   public int rank() { return 1; }

   public boolean claims(BoryaEntity боря) {
      if (!(боря.method_73183() instanceof class_3218 мир) || боря.field_6012 < 200
          || боря.field_6012 % 20 != 0 || мир.method_75260() < скоро
          || !боря.уДома() || боря.switched("ходить за мной") || боря.свояШахта().вПоходе()
          || боря.цельХода() != null || боря.method_6113() || боря.вОбмороке()
          || боря.bubble().говорит() || Tiredness.устал(боря)
          || мир.method_8419() || !Surface.outside(мир, боря.method_24515())) return false;
      скоро = мир.method_75260() + 600L;
      игрок = мир.method_8604(боря.method_23317(), боря.method_23318(), боря.method_23321(), 6.0,
         кто -> class_1301.field_6155.test(кто) && кто.method_5805() && боря.method_6057(кто));
      if (игрок == null || боря.method_59922().method_43048(3) != 0) return false;
      место = выбрать(боря, мир);
      return место != null;
   }

   private class_2338 выбрать(BoryaEntity боря, class_3218 мир) {
      class_2338 тут = боря.method_24515();
      class_2338 лучшее = null;
      int лучшийБалл = 0;
      for (int i = 0; i < 24; i++) {
         int x = боря.method_59922().method_43048(45) - 22;
         int z = боря.method_59922().method_43048(45) - 22;
         int квадрат = x * x + z * z;
         if (квадрат < 100 || квадрат > 484) continue;
         class_2338 где = тут.method_10069(x, 0, z);
         if (!мир.method_8477(где)) continue;
         где = где.method_10069(0, мир.method_8624(class_2903.field_13203, где.method_10263(), где.method_10260()) - где.method_10264(), 0);
         if (!годится(боря, мир, где) || Math.abs(где.method_10264() - тут.method_10264()) > 6
             || прошлое != null && где.method_19771(прошлое, 7)) continue;
         int балл = Math.max(0, где.method_10264() - тут.method_10264() - 1);
         for (int dx = -5; dx <= 5; dx += 5) {
            for (int dz = -5; dz <= 5; dz += 5) {
               if (dx == 0 && dz == 0) continue;
               class_2338 рядом = где.method_10069(dx, 0, dz);
               if (!мир.method_8477(рядом)) continue;
               int верх = мир.method_8624(class_2903.field_13203, рядом.method_10263(), рядом.method_10260());
               if (верх <= где.method_10264() - 3) балл++;
               if (Terrain.wet(мир, new class_2338(рядом.method_10263(), верх - 1, рядом.method_10260()))) балл += 2;
            }
         }
         if (балл > лучшийБалл) {
            лучшийБалл = балл;
            лучшее = где;
         }
      }
      return лучшее;
   }

   static boolean годится(BoryaEntity боря, class_3218 мир, class_2338 где) {
      return мир.method_8477(где) && Surface.outside(мир, где) && Terrain.standable(мир, где, боря.method_17682())
         && мир.method_8316(где).method_15769() && мир.method_8316(где.method_10074()).method_15769()
         && !боря.свояШахта().опасноБлиже(где, 4);
   }

   static boolean пошёлСледом(class_243 начало, class_243 сейчас, class_243 цель) {
      return сейчас.method_1025(начало) >= 2.25 && сейчас.method_1022(цель) + 1.25 <= начало.method_1022(цель);
   }

   public void begin(BoryaEntity боря) {
      long сейчас = боря.method_73183().method_75260();
      скоро = сейчас + 4800L;
      срок = сейчас + 100L;
      доСледующегоШага = сейчас + 18L;
      готово = false;
      ведёт = false;
      маршрут = -1;
      откудаИгрок = игрок.method_73189();
      Gaze.глазами(боря, игрок);
      боря.bubble().сказать("Пойдём, кое-что покажу. Тут недалеко.");
   }

   public void tick(BoryaEntity боря) {
      if (!(боря.method_73183() instanceof class_3218 мир)
          || игрок == null || !игрок.method_5805() || игрок.method_73183() != мир
          || мир.method_75260() >= срок || боря.method_5739(игрок) > 14
          || !годится(боря, мир, место)) {
         готово = true;
         return;
      }
      long сейчас = мир.method_75260();
      if (!ведёт) {
         if (сейчас >= доСледующегоШага && маршрут == -1) {
            var впереди = место.method_46558().method_1020(боря.method_73189()).method_1029();
            var точка = боря.method_73189().method_1019(впереди.method_1021(3.0));
            var шаг = class_2338.method_49638(точка);
            if (годится(боря, мир, шаг)) идти(боря, шаг);
            else маршрут = -2;
         }
         Gaze.глазами(боря, игрок);
         if (пошёлСледом(откудаИгрок, игрок.method_73189(), место.method_46558())) {
            ведёт = true;
            срок = сейчас + 500L;
            доСледующегоШага = сейчас;
            остановить(боря);
         }
         return;
      }
      if (место.method_19770(боря.method_73189()) <= 4.0) {
         остановить(боря);
         if (боря.method_5739(игрок) <= 5) {
            прошлое = место;
            боря.bubble().сказать("Вот. Отсюда хорошо видно, правда?");
            готово = true;
         } else {
            Gaze.глазами(боря, игрок);
         }
         return;
      }
      if (боря.method_5739(игрок) > 6.0) {
         остановить(боря);
         Gaze.глазами(боря, игрок);
         return;
      }
      Gaze.отпустить(боря, игрок);
      if (боря.цельХода() == null && сейчас >= доСледующегоШага) {
         доСледующегоШага = сейчас + 40L;
         if (!идти(боря, место)) готово = true;
      }
   }

   private boolean идти(BoryaEntity боря, class_2338 куда) {
      боря.пешком(true);
      if (!боря.sendTo(куда)) return false;
      маршрут = боря.trip();
      return true;
   }

   private void остановить(BoryaEntity боря) {
      if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
      маршрут = -1;
   }

   public boolean done(BoryaEntity боря) { return готово; }

   public void end(BoryaEntity боря) {
      остановить(боря);
      боря.пешком(false);
      Gaze.отпустить(боря, игрок);
      игрок = null;
      место = null;
      откудаИгрок = null;
   }
}
