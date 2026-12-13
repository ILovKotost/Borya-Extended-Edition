package net.donila.friend.task;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

final class СоннаяПасхалка {
   private static final int ОКНО = 55;
   private static final int НАЖАТИЙ = 4;
   private final Map<UUID, Серия> серии = new HashMap<>();

   class_1657 заметить(class_3218 мир, class_2338 кровать) {
      long сейчас = мир.method_75260();
      серии.entrySet().removeIf(e -> сейчас - e.getValue().последнийТик > 1);
      for (var игрок : мир.method_18456()) {
         double dx = игрок.method_23317() - кровать.method_10263() - 0.5;
         double dz = игрок.method_23321() - кровать.method_10260() - 0.5;
         double dy = игрок.method_23318() - кровать.method_10264();
         if (!игрок.method_5805() || игрок.method_7325() || игрок.method_5854() != null
             || dx * dx + dz * dz > 1.44 || dy < 0.25 || dy > 1.5) continue;
         if (серии.computeIfAbsent(игрок.method_5667(), id -> new Серия()).шаг(сейчас, игрок.method_5715())) {
            очистить();
            return игрок;
         }
      }
      return null;
   }

   void очистить() {
      серии.clear();
   }

   static String реплика(int roll) {
      if (roll < 45) return "ЭЙ! ТЫ ЧЕГО УДУМАЛ?! ДАЙ МНЕ ПОСПАТЬ!";
      if (roll < 70) return "СЛЕЗЬ С КРОВАТИ! Я ВООБЩЕ-ТО СПЛЮ!";
      if (roll < 88) return "ТЫ МНЕ ЕЩЁ БУДИЛЬНИК ПОСТАВЬ! ХВАТИТ!";
      if (roll < 97) return "СЕРЬЁЗНО?! НАЙДИ СЕБЕ ДРУГУЮ КРОВАТЬ!";
      return "ПОВТОРИШЬ — БУДЕШЬ СПАТЬ НА КОВРИКЕ!";
   }

   static void ответить(BoryaEntity боря, class_1657 игрок) {
      var random = боря.method_59922();
      боря.bubble().замолчать();
      боря.eyes().смотреть(игрок);
      боря.eyes().вздрогнуть(игрок.method_33571(), 24);
      боря.вена(2.5f);
      боря.bubble().сказать(реплика(random.method_43048(100)), "злой");
      if (random.method_43048(100) < 22 && !игрок.method_68878() && боря.method_5739(игрок) <= 2.4) {
         боря.method_6104(class_1268.field_5808);
         if (игрок.method_6032() > 2.0F) {
            игрок.method_64420(боря.method_48923().method_48812(боря), 1.0f);
         }
      }
   }

   static final class Серия {
      private long последнийТик = Long.MIN_VALUE;
      private long первоеНажатие;
      private boolean былПрисевшим;
      private int нажатий;

      boolean шаг(long сейчас, boolean присел) {
         if (последнийТик == Long.MIN_VALUE || сейчас - последнийТик > 1 || сейчас < последнийТик) {
            последнийТик = сейчас;
            былПрисевшим = присел;
            нажатий = 0;
            return false;
         }
         if (сейчас == последнийТик) return false;
         последнийТик = сейчас;
         if (сейчас - первоеНажатие > ОКНО) нажатий = 0;
         boolean нажал = присел && !былПрисевшим;
         былПрисевшим = присел;
         if (!нажал) return false;
         if (нажатий++ == 0) первоеНажатие = сейчас;
         return нажатий >= НАЖАТИЙ;
      }
   }
}
