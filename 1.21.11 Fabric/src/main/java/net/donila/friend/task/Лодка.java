package net.donila.friend.task;

import java.util.Map;
import java.util.WeakHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.*;

public final class Лодка implements Task {
   private static final Map<BoryaEntity, Рейс> ЗАКАЗЫ = new WeakHashMap<>();
   private class_10255 лодка;
   private class_1657 игрок;
   private class_2338 берег;
   private long до;
   private boolean готово;
   private boolean вёл;
   private int маршрут = -1;

   public static boolean вРейсе(BoryaEntity боря) {
      return ЗАКАЗЫ.containsKey(боря) || боря.tasks().current() instanceof Лодка поездка && поездка.игрок == null;
   }

   public static void отменить(BoryaEntity боря) {
      ЗАКАЗЫ.remove(боря);
      if (боря.tasks().current() instanceof Лодка поездка && поездка.игрок == null) поездка.готово = true;
   }

   public static boolean заказать(BoryaEntity боря, class_3222 кто) {
      if (!(кто.method_5745(24, 1, false) instanceof class_3965 hit)
          || hit.method_17783() != class_239.class_240.field_1332) return false;
      var мир = кто.method_51469();
      var цель = hit.method_17777().method_10084();
      if (!мир.method_8477(цель) || !Terrain.standable(мир, цель, боря.method_17682())
          || Terrain.wet(мир, цель) || Terrain.burning(мир, цель)) return false;
      for (class_10255 судно : мир.method_18467(class_10255.class, боря.method_5829().method_1014(4))) {
         if (судно instanceof class_7264 || !судно.method_5805() || !судно.method_5685().isEmpty()) continue;
         if (путьПоВоде(мир, судно, цель)) {
            ЗАКАЗЫ.put(боря, new Рейс(судно, цель, мир.method_75260() + 200));
            return true;
         }
      }
      return false;
   }

   static boolean путьПоВоде(class_3218 мир, class_10255 судно, class_2338 берег) {
      var от = судно.method_73189();
      var к = берег.method_46558();
      double x = к.field_1352 - от.field_1352;
      double z = к.field_1350 - от.field_1350;
      double даль = Math.hypot(x, z);
      if (даль < 3 || даль > 28 || Math.abs(к.field_1351 - от.field_1351) > 2.5) return false;
      for (double шаг = 0; шаг < даль - 1.5; шаг += 0.5) {
         var точка = class_2338.method_49637(от.field_1352 + x * шаг / даль, от.field_1351, от.field_1350 + z * шаг / даль);
         if (!мир.method_8477(точка) || !вода(мир, точка)) return false;
      }
      return true;
   }

   private static boolean вода(class_3218 мир, class_2338 точка) {
      return (Terrain.wet(мир, точка) || Terrain.wet(мир, точка.method_10074()))
         && мир.method_8320(точка.method_10084()).method_26215();
   }

   public String name() { return "едет на лодке"; }
   public int rank() { return 15; }

   public boolean claims(BoryaEntity боря) {
      if (!(боря.method_73183() instanceof class_3218 мир) || боря.свояШахта().вПоходе()
          || боря.method_6113() || боря.вОбмороке() || боря.method_5854() != null) return false;
      Рейс рейс = ЗАКАЗЫ.get(боря);
      if (рейс != null) {
         if (рейс.до < мир.method_75260() || !рейс.лодка.method_5805()
             || рейс.лодка.method_73183() != мир || !рейс.лодка.method_5685().isEmpty()) {
            ЗАКАЗЫ.remove(боря);
         } else {
            игрок = null;
            лодка = рейс.лодка;
            берег = рейс.берег;
            return true;
         }
      }
      // Auto-board the companion's leader as soon as they enter a nearby two-seat boat.
      // Do not require the general follow toggle: entering a boat is itself a clear
      // request to travel together. Prefer the explicitly selected leader, then owner.
      java.util.UUID ведущий = боря.ктоВедёт();
      if (ведущий == null) ведущий = боря.companionOwner();
      final java.util.UUID цель = ведущий;
      игрок = мир.method_8604(боря.method_23317(), боря.method_23318(), боря.method_23321(), 24.0,
         кто -> кто.method_5805() && (цель == null || цель.equals(кто.method_5667()))
            && кто.method_5854() instanceof class_10255 судно
            && !(судно instanceof class_7264) && судно.method_5685().size() == 1
            && судно.method_5685().contains(кто));
      if (игрок == null) return false;
      лодка = (class_10255)игрок.method_5854();
      берег = null;
      return true;
   }

   public void begin(BoryaEntity боря) {
      ЗАКАЗЫ.remove(боря);
      готово = false;
      вёл = false;
      маршрут = -1;
      // Give Borya enough time to walk around the shore and reach the boat.
      до = боря.method_73183().method_75260() + 400;
   }

   public void tick(BoryaEntity боря) {
      if (!(боря.method_73183() instanceof class_3218 мир) || !лодка.method_5805()
          || лодка.method_73183() != мир || игрок != null && (!игрок.method_5805() || игрок.method_5854() != лодка)) {
         готово = true;
         return;
      }
      if (боря.method_5854() != лодка) {
         if (вёл || мир.method_75260() >= до || лодка.method_5685().size() >= (игрок == null ? 1 : 2)) {
            готово = true;
         } else if (боря.method_5739(лодка) <= 4.0) {
            if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
            маршрут = -1;
            if (боря.method_5804(лодка)) {
               вёл = true;
               до = мир.method_75260() + 340;
            }
         } else if (боря.field_6012 % 12 == 0) {
            class_2338 подход = точкаПосадки(мир, боря);
            boolean пошёл = подход != null && боря.sendTo(подход);
            if (!пошёл) пошёл = боря.sendTo(лодка.method_24515());
            if (пошёл) маршрут = боря.trip();
         }
         return;
      }
      if (игрок != null) return;
      if (лодка.method_5685().size() != 1 || мир.method_75260() >= до
          || !мир.method_8477(берег) || !Terrain.standable(мир, берег, боря.method_17682())) {
         готово = true;
         return;
      }
      var delta = берег.method_46558().method_1020(лодка.method_73189());
      double даль = Math.hypot(delta.field_1352, delta.field_1350);
      if (даль <= 1.65) {
         готово = true;
         return;
      }
      var шаг = class_2338.method_49637(лодка.method_23317() + delta.field_1352 / даль * 0.6,
          лодка.method_23318(), лодка.method_23321() + delta.field_1350 / даль * 0.6);
      if (!мир.method_8477(шаг) || !вода(мир, шаг)) {
         готово = true;
         return;
      }
      лодка.method_36456((float)Math.toDegrees(Math.atan2(-delta.field_1352, delta.field_1350)));
      лодка.method_64490(true, true);
      лодка.method_18799(new class_243(delta.field_1352 / даль * 0.22, лодка.method_18798().field_1351, delta.field_1350 / даль * 0.22));
   }

   private class_2338 точкаПосадки(class_3218 мир, BoryaEntity боря) {
      class_2338 центр = лодка.method_24515();
      class_2338 лучший = null;
      double лучшийБалл = Double.MAX_VALUE;
      for (int dx = -3; dx <= 3; dx++) {
         for (int dz = -3; dz <= 3; dz++) {
            for (int dy = -1; dy <= 1; dy++) {
               class_2338 клетка = new class_2338(центр.method_10263() + dx,
                  центр.method_10264() + dy, центр.method_10260() + dz);
               if (!мир.method_8477(клетка) || !Terrain.standable(мир, клетка, боря.method_17682())
                   || Terrain.wet(мир, клетка) || Terrain.burning(мир, клетка)) continue;
               double bx = клетка.method_10263() + 0.5 - лодка.method_23317();
               double bz = клетка.method_10260() + 0.5 - лодка.method_23321();
               double доЛодки = Math.hypot(bx, bz);
               if (доЛодки > 4.0) continue;
               double отБори = боря.method_73189().method_1022(клетка.method_46558());
               double балл = доЛодки + отБори * 0.04;
               if (балл < лучшийБалл) {
                  лучшийБалл = балл;
                  лучший = клетка;
               }
            }
         }
      }
      return лучший;
   }

   public boolean done(BoryaEntity боря) { return готово; }

   public void end(BoryaEntity боря) {
      if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
      if (лодка != null && боря.method_5854() == лодка) {
         if (игрок == null && лодка.method_5685().size() == 1) лодка.method_64490(false, false);
         боря.method_5848();
      }
      лодка = null;
      игрок = null;
      берег = null;
      маршрут = -1;
   }

   private record Рейс(class_10255 лодка, class_2338 берег, long до) {}
}
