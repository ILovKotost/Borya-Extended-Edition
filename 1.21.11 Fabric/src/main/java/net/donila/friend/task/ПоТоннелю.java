package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import net.donila.friend.move.Terrain;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2350.class_2353;

final class ПоТоннелю {
   static final int ДАЛЬ = 12;
   static final int КЛЕТОК = 400;
   private final class_1937 мир;
   private final double рост;
   private final class_2338 ты;
   private final Long2IntOpenHashMap шагов = new Long2IntOpenHashMap();
   private final Long2LongOpenHashMap откуда = new Long2LongOpenHashMap();
   private final LongOpenHashSet черезНего = new LongOpenHashSet();

   private ПоТоннелю(class_1937 мир, class_2338 ты, double рост) {
      this.мир = мир;
      this.ты = ты;
      this.рост = рост;
      this.шагов.defaultReturnValue(-1);
   }

   static ПоТоннелю от(class_1937 мир, class_2338 ты, class_2338 он, double рост) {
      ПоТоннелю д = new ПоТоннелю(мир, ты, рост);
      ArrayDeque<class_2338> очередь = new ArrayDeque<>();
      д.шагов.put(ты.method_10063(), 0);
      очередь.add(ты);
      if (ты.equals(он)) {
         д.черезНего.add(ты.method_10063());
      }

      while (!очередь.isEmpty() && д.шагов.size() < 400) {
         class_2338 к = очередь.poll();
         long кл = к.method_10063();
         int сколько = д.шагов.get(кл);
         if (сколько < 12) {
            for (class_2338 с : соседи(мир, к, рост)) {
               long сл = с.method_10063();
               if (!д.шагов.containsKey(сл)) {
                  д.шагов.put(сл, сколько + 1);
                  д.откуда.put(сл, кл);
                  if (д.черезНего.contains(кл) || с.equals(он)) {
                     д.черезНего.add(сл);
                  }

                  очередь.add(с);
               }
            }
         }
      }

      return д;
   }

   static class_2338 клетка(class_1937 мир, class_2338 ноги, double рост) {
      for (class_2338 к : List.of(ноги, ноги.method_10074(), ноги.method_10084())) {
         if (Terrain.standable(мир, к, рост)) {
            return к;
         }
      }

      return null;
   }

   static List<class_2338> соседи(class_1937 мир, class_2338 к, double рост) {
      List<class_2338> вот = new ArrayList<>(4);
      boolean надГоловой = Terrain.passable(мир, к.method_10086(2));

      for (class_2350 сторона : class_2353.field_11062) {
         class_2338 р = к.method_10093(сторона);
         if (Terrain.standable(мир, р, рост)) {
            вот.add(р);
         } else if (надГоловой && Terrain.standable(мир, р.method_10084(), рост)) {
            вот.add(р.method_10084());
         } else if (Terrain.passable(мир, р) && Terrain.passable(мир, р.method_10084()) && Terrain.standable(мир, р.method_10074(), рост)) {
            вот.add(р.method_10074());
         }
      }

      return вот;
   }

   int шагов(class_2338 к) {
      return this.шагов.get(к.method_10063());
   }

   List<class_2338> путьМимо(class_243 ход) {
      long лучшая = 0L;
      int дальше = -1;
      double поХоду = -Double.MAX_VALUE;
      class_243 куда = ход.method_1027() < 1.0E-6 ? class_243.field_1353 : ход.method_1029();
      LongIterator путь = this.черезНего.iterator();

      while (путь.hasNext()) {
         long кл = (Long)путь.next();
         int сколько = this.шагов.get(кл);
         class_2338 к = class_2338.method_10092(кл);
         double х = (к.method_10263() - this.ты.method_10263()) * куда.field_1352 + (к.method_10260() - this.ты.method_10260()) * куда.field_1350;
         if (сколько > дальше || сколько == дальше && х > поХоду) {
            дальше = сколько;
            поХоду = х;
            лучшая = кл;
         }
      }

      if (дальше < 0) {
         return List.of();
      } else {
         LinkedList<class_2338> путьx = new LinkedList<>();
         long к = лучшая;

         for (int шаг = 0; к != this.ты.method_10063() && шаг <= 13; шаг++) {
            путьx.addFirst(class_2338.method_10092(к));
            к = this.откуда.get(к);
         }

         путьx.addFirst(this.ты);
         return new ArrayList<>(путьx);
      }
   }

   class_2338 сбоку(List<class_2338> путь, int он, int вперёд) {
      Set<class_2338> наПути = new HashSet<>(путь);

      for (int j = он; j <= Math.min(он + вперёд, путь.size() - 1); j++) {
         for (class_2338 с : соседи(this.мир, путь.get(j), this.рост)) {
            if (!наПути.contains(с) && !Теснота.подСталактитом(this.мир, с)) {
               return с;
            }
         }
      }

      return null;
   }
}
