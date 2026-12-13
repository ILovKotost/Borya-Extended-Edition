package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Terrain;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

final class Вылазка {
   static final double КРОШКА = 4.0;
   static final int ОБХОД = 10;
   static final int КЛЕТОК = 700;
   static final double ПОВОДОК = 48.0;
   static final int НЕ_ДОЛЬШЕ = 3600;
   static final int ПРОХОД = 8;
   private static final int[][] СТОРОНЫ = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
   final class_2338 окно;
   final List<class_2338> путь = new ArrayList<>();
   final int начал;
   boolean назад;

   Вылазка(class_2338 окно, int тик) {
      this.окно = окно.method_10062();
      this.начал = тик;
   }

   double длина() {
      double длина = 0.0;
      class_2338 прошлая = this.окно;

      for (class_2338 точка : this.путь) {
         длина += Math.sqrt(точка.method_10262(прошлая));
         прошлая = точка;
      }

      return длина;
   }

   static class_2338 дальше(class_3218 мир, BoryaEntity who, СвояШахта ш, class_2338 от, Set<class_2338> дошёл, boolean начало) {
      дошёл.clear();
      double рост = who.method_17682();
      Heat жар = Heat.of(мир);
      Map<class_2338, Integer> шаги = new HashMap<>();
      ArrayDeque<class_2338> очередь = new ArrayDeque<>();
      class_2338 старт = от.method_10062();
      шаги.put(старт, 0);
      очередь.add(старт);
      дошёл.add(старт);
      class_2338 лучшая = null;
      boolean проход = !начало;

      while (!очередь.isEmpty() && шаги.size() < 700) {
         class_2338 здесь = очередь.poll();
         int шаг = шаги.get(здесь);
         if ((лучшая == null && шаг >= 3 || !проход && шаг >= 8)
            && !ш.место(здесь)
            && !ш.былТут(здесь, 4.0)
            && !ш.опасноБлиже(здесь, 12.0)
            && !рядомСШахтой(ш, здесь)
            && Where.подЗемлёй(мир, здесь)) {
            if (лучшая == null) {
               лучшая = здесь;
            }

            проход |= шаг >= 8;
         }

         if (шаг < 10) {
            for (int[] с : СТОРОНЫ) {
               for (int dy = -1; dy <= 1; dy++) {
                  class_2338 туда = здесь.method_10069(с[0], dy, с[1]);
                  if (!шаги.containsKey(туда) && мир.method_8477(туда) && встанет(мир, жар, здесь, туда, dy, рост)) {
                     шаги.put(туда, шаг + 1);
                     очередь.add(туда);
                     дошёл.add(туда);
                  }
               }
            }
         }
      }

      return !проход && шаги.size() < 700 ? null : лучшая;
   }

   private static boolean встанет(class_3218 мир, Heat жар, class_2338 здесь, class_2338 туда, int dy, double рост) {
      if (Terrain.standable(мир, туда, рост) && мир.method_8316(туда).method_15769() && мир.method_8316(туда.method_10084()).method_15769()) {
         class_2338 надГоловой = dy > 0 ? здесь.method_10086(2) : (dy < 0 ? туда.method_10086(2) : null);
         return надГоловой != null && !мир.method_8320(надГоловой).method_26220(мир, надГоловой).method_1110()
            ? false
            : жар.body(туда) > 3 && !Теснота.подСталактитом(мир, туда);
      } else {
         return false;
      }
   }

   private static boolean рядомСШахтой(СвояШахта ш, class_2338 где) {
      for (class_2338 к : class_2338.method_10097(где.method_10069(-2, -1, -2), где.method_10069(2, 1, 2))) {
         if (ш.место(к)) {
            return true;
         }
      }

      return false;
   }
}
