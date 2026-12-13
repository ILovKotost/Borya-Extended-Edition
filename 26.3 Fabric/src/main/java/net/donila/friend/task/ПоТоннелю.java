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
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction.Plane;

final class ПоТоннелю {
   static final int ДАЛЬ = 12;
   static final int КЛЕТОК = 400;
   private final net.minecraft.world.level.Level мир;
   private final double рост;
   private final net.minecraft.core.BlockPos ты;
   private final Long2IntOpenHashMap шагов = new Long2IntOpenHashMap();
   private final Long2LongOpenHashMap откуда = new Long2LongOpenHashMap();
   private final LongOpenHashSet черезНего = new LongOpenHashSet();

   private ПоТоннелю(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos ты, double рост) {
      this.мир = мир;
      this.ты = ты;
      this.рост = рост;
      this.шагов.defaultReturnValue(-1);
   }

   static ПоТоннелю от(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos ты, net.minecraft.core.BlockPos он, double рост) {
      ПоТоннелю д = new ПоТоннелю(мир, ты, рост);
      ArrayDeque<net.minecraft.core.BlockPos> очередь = new ArrayDeque<>();
      д.шагов.put(ты.asLong(), 0);
      очередь.add(ты);
      if (ты.equals(он)) {
         д.черезНего.add(ты.asLong());
      }

      while (!очередь.isEmpty() && д.шагов.size() < 400) {
         net.minecraft.core.BlockPos к = очередь.poll();
         long кл = к.asLong();
         int сколько = д.шагов.get(кл);
         if (сколько < 12) {
            for (net.minecraft.core.BlockPos с : соседи(мир, к, рост)) {
               long сл = с.asLong();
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

   static net.minecraft.core.BlockPos клетка(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos ноги, double рост) {
      for (net.minecraft.core.BlockPos к : List.of(ноги, ноги.below(), ноги.above())) {
         if (Terrain.standable(мир, к, рост)) {
            return к;
         }
      }

      return null;
   }

   static List<net.minecraft.core.BlockPos> соседи(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos к, double рост) {
      List<net.minecraft.core.BlockPos> вот = new ArrayList<>(4);
      boolean надГоловой = Terrain.passable(мир, к.above(2));

      for (net.minecraft.core.Direction сторона : net.minecraft.core.Direction.Plane.HORIZONTAL) {
         net.minecraft.core.BlockPos р = к.relative(сторона);
         if (Terrain.standable(мир, р, рост)) {
            вот.add(р);
         } else if (надГоловой && Terrain.standable(мир, р.above(), рост)) {
            вот.add(р.above());
         } else if (Terrain.passable(мир, р) && Terrain.passable(мир, р.above()) && Terrain.standable(мир, р.below(), рост)) {
            вот.add(р.below());
         }
      }

      return вот;
   }

   int шагов(net.minecraft.core.BlockPos к) {
      return this.шагов.get(к.asLong());
   }

   List<net.minecraft.core.BlockPos> путьМимо(net.minecraft.world.phys.Vec3 ход) {
      long лучшая = 0L;
      int дальше = -1;
      double поХоду = -Double.MAX_VALUE;
      net.minecraft.world.phys.Vec3 куда = ход.lengthSqr() < 1.0E-6 ? net.minecraft.world.phys.Vec3.ZERO : ход.normalize();
      LongIterator путь = this.черезНего.iterator();

      while (путь.hasNext()) {
         long кл = (Long)путь.next();
         int сколько = this.шагов.get(кл);
         net.minecraft.core.BlockPos к = net.minecraft.core.BlockPos.of(кл);
         double х = (к.getX() - this.ты.getX()) * куда.x + (к.getZ() - this.ты.getZ()) * куда.z;
         if (сколько > дальше || сколько == дальше && х > поХоду) {
            дальше = сколько;
            поХоду = х;
            лучшая = кл;
         }
      }

      if (дальше < 0) {
         return List.of();
      } else {
         LinkedList<net.minecraft.core.BlockPos> путьx = new LinkedList<>();
         long к = лучшая;

         for (int шаг = 0; к != this.ты.asLong() && шаг <= 13; шаг++) {
            путьx.addFirst(net.minecraft.core.BlockPos.of(к));
            к = this.откуда.get(к);
         }

         путьx.addFirst(this.ты);
         return new ArrayList<>(путьx);
      }
   }

   net.minecraft.core.BlockPos сбоку(List<net.minecraft.core.BlockPos> путь, int он, int вперёд) {
      Set<net.minecraft.core.BlockPos> наПути = new HashSet<>(путь);

      for (int j = он; j <= Math.min(он + вперёд, путь.size() - 1); j++) {
         for (net.minecraft.core.BlockPos с : соседи(this.мир, путь.get(j), this.рост)) {
            if (!наПути.contains(с) && !Теснота.подСталактитом(this.мир, с)) {
               return с;
            }
         }
      }

      return null;
   }
}
