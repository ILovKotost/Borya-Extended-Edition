package net.donila.friend.task;

import java.util.function.Predicate;
import net.donila.friend.move.Terrain;
import net.minecraft.class_1297;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3532;
import net.minecraft.class_5819;

public final class Spots {
   private static final int[][] ASIDE = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

   private Spots() {
   }

   public static Spots.Columns of(class_1937 level) {
      return (x, z) -> level.method_8398().method_21730(x >> 4, z >> 4) != null;
   }

   static class_2338 wander(
      class_1922 level, Spots.Columns columns, class_1297 who, class_243 player, double least, double most, double room, int tries, int span
   ) {
      class_5819 random = who.method_59922();

      for (int attempt = 0; attempt < tries; attempt++) {
         double angle = random.method_43058() * Math.PI * 2.0;
         double reach = least + random.method_43058() * (most - least);
         int x = class_3532.method_15357(who.method_23317() + Math.cos(angle) * reach);
         int z = class_3532.method_15357(who.method_23321() + Math.sin(angle) * reach);
         double flat = Math.hypot(x + 0.5 - who.method_23317(), z + 0.5 - who.method_23321());
         if (!(flat < least) && !(flat > most) && !(Math.hypot(x + 0.5 - player.field_1352, z + 0.5 - player.field_1350) > room) && columns.loaded(x, z)) {
            class_2338 spot = ground(level, x, z, who.method_31478(), span, span, who.method_17682());
            if (spot != null && !(class_243.method_24955(spot).method_1022(player) > room)) {
               return spot;
            }
         }
      }

      return null;
   }

   public static class_2338 near(
      class_1922 level, Spots.Columns columns, class_2338 centre, int inner, int outer, int down, int up, class_2338 from, double height
   ) {
      return near(level, columns, centre, inner, outer, down, up, from, height, spot -> true);
   }

   public static class_2338 near(
      class_1922 level,
      Spots.Columns columns,
      class_2338 centre,
      int inner,
      int outer,
      int down,
      int up,
      class_2338 from,
      double height,
      Predicate<class_2338> годится
   ) {
      class_2338 best = null;
      double closest = Double.MAX_VALUE;

      for (int dx = -outer; dx <= outer; dx++) {
         for (int dz = -outer; dz <= outer; dz++) {
            int flat = dx * dx + dz * dz;
            if (flat >= inner * inner && flat <= outer * outer) {
               int x = centre.method_10263() + dx;
               int z = centre.method_10260() + dz;
               if (columns.loaded(x, z)) {
                  class_2338 spot = ground(level, x, z, centre.method_10264(), down, up, height);
                  if (spot != null) {
                     double away = spot.method_10262(from);
                     if (!(away >= closest) && годится.test(spot) && away < closest) {
                        closest = away;
                        best = spot;
                     }
                  }
               }
            }
         }
      }

      return best;
   }

   static class_2338 aside(class_1922 level, Spots.Columns columns, class_1297 who) {
      class_2338 here = who.method_24515();
      class_2680 under = level.method_8320(here);
      if (!Terrain.wet(under) && !Terrain.climbable(under)) {
         double floor = Terrain.footHeight(level, here, under);
         double height = who.method_17682();
         class_5819 random = who.method_59922();
         int[] order = new int[ASIDE.length];
         int i = 0;

         while (i < order.length) {
            order[i] = i++;
         }

         for (int ix = order.length - 1; ix > 0; ix--) {
            int j = random.method_43048(ix + 1);
            int swap = order[ix];
            order[ix] = order[j];
            order[j] = swap;
         }

         for (int index : order) {
            int dx = ASIDE[index][0];
            int dz = ASIDE[index][1];
            if (clear(level, columns, here, dx, dz, floor, height)) {
               return here.method_10069(dx, 0, dz);
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static boolean clear(class_1922 level, Spots.Columns columns, class_2338 here, int dx, int dz, double floor, double height) {
      if (dx != 0 && dz != 0) {
         return even(level, columns, here.method_10069(dx, 0, 0), floor, height)
            && even(level, columns, here.method_10069(0, 0, dz), floor, height)
            && even(level, columns, here.method_10069(dx, 0, dz), floor, height);
      } else {
         return (Math.abs(dx) == 2 || Math.abs(dz) == 2) && !even(level, columns, here.method_10069(dx / 2, 0, dz / 2), floor, height)
            ? false
            : even(level, columns, here.method_10069(dx, 0, dz), floor, height);
      }
   }

   private static boolean even(class_1922 level, Spots.Columns columns, class_2338 cell, double floor, double height) {
      if (!columns.loaded(cell.method_10263(), cell.method_10260())) {
         return false;
      } else {
         class_2680 state = level.method_8320(cell);
         if (Terrain.wet(state)
            || Terrain.climbable(state)
            || Terrain.openableGate(state)
            || Terrain.plate(state)
            || state.method_26204() instanceof class_2323) {
            return false;
         } else {
            return !Terrain.standable(level, cell, height, state) ? false : Math.abs(Terrain.footHeight(level, cell, state) - floor) < 0.01;
         }
      }
   }

   public static class_2338 ground(class_1922 level, int x, int z, int aroundY, int down, int up, double height) {
      int most = Math.max(down, up);

      for (int step = 0; step <= most; step++) {
         for (int sign = -1; sign <= 1; sign += 2) {
            if (step != 0 || sign <= 0) {
               int dy = step * sign;
               if (dy >= -down && dy <= up) {
                  int y = aroundY + dy;
                  if (!level.method_31601(y)) {
                     class_2338 feet = new class_2338(x, y, z);
                     class_2680 state = level.method_8320(feet);
                     if (!Terrain.wet(state) && !Terrain.climbable(state) && Terrain.standable(level, feet, height, state)) {
                        return feet;
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   @FunctionalInterface
   public interface Columns {
      boolean loaded(int var1, int var2);
   }
}
