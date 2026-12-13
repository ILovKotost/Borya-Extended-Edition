package net.donila.friend.move;

import java.util.concurrent.CompletableFuture;
import java.util.ArrayDeque;
import net.minecraft.server.MinecraftServer;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2794;
import net.minecraft.class_3215;
import net.minecraft.class_3218;
import net.minecraft.class_3610;
import net.minecraft.class_7138;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_2902.class_2903;

public final class Surface {
   public static final int NEAR = 48;
   private static final int FAR = 512;
   private static final int FAR_STEP = 16;
   static final int НЕБО_РЯДОМ = 6;

   private static final ArrayDeque<FarScan> scans = new ArrayDeque<>();
   private static final int MAX_PENDING = 32;
   private static final int SAMPLES_PER_TICK = 32;

   public static void register() {
      net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(Surface::tick);
      net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
         scans.removeIf(scan -> {
            if (scan.level.method_8503() != server) return false;
            scan.result.cancel(false);
            return true;
         });
      });
   }

   private static void tick(MinecraftServer server) {
      for (int i = 0; i < SAMPLES_PER_TICK && !scans.isEmpty(); i++) {
         FarScan scan = scans.removeFirst();
         if (scan.result.isDone()) continue;
         if (scan.level.method_8503() != server) { scans.addLast(scan); continue; }
         try {
            scan.step();
            if (!scan.result.isDone()) scans.addLast(scan);
         } catch (RuntimeException error) { scan.result.completeExceptionally(error); }
      }
   }

   private static final class FarScan {
      final class_3218 level;
      final class_2338 from;
      final CompletableFuture<Exit> result = new CompletableFuture<>();
      int d = 64, dx = -64, dz = -64;
      double bestGap = Double.MAX_VALUE;
      class_2338 best;
      FarScan(class_3218 level, class_2338 from) { this.level = level; this.from = from; }
      void step() {
         class_3215 source = level.method_14178();
         int x = from.method_10263() + dx, z = from.method_10260() + dz;
         int ground = source.method_12129().method_16397(x, z, class_2903.field_13195, level, source.method_41248());
         double gap = (double)dx * dx + (double)dz * dz;
         if (ground > level.method_8615() && gap < bestGap) {
            best = new class_2338(x, ground, z); bestGap = gap;
         }
         // Walk only the perimeter of each square.
         if (dx == -d || dx == d) dz += FAR_STEP;
         else dz = dz == -d ? d : d + FAR_STEP;
         if (dz > d) { dx += FAR_STEP; dz = -d; }
         if (dx > d) {
            if (best != null) { result.complete(new Exit(best, "суша по карте мира в " + d + " бл")); return; }
            d += FAR_STEP;
            if (d > FAR) { result.complete(null); return; }
            dx = dz = -d;
         }
      }
   }

   private Surface() {
   }

   public static Surface.Exit find(class_3218 level, class_2338 from) {
      Surface.Exit near = near(level, from);
      return near != null ? near : fromMap(level, from);
   }

   public static Surface.Exit near(class_3218 level, class_2338 from) {
      Surface.Exit небо = небоРядом(level, from);
      if (небо != null) {
         return небо;
      } else if (open(level, from.method_10263(), from.method_10260(), from.method_10264())) {
         return new Surface.Exit(top(level, from.method_10263(), from.method_10260()), "свой столб");
      } else {
         for (int d = 1; d <= 48; d++) {
            for (int dx = -d; dx <= d; dx++) {
               for (int dz = -d; dz <= d; dz++) {
                  if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                     int x = from.method_10263() + dx;
                     int z = from.method_10260() + dz;
                     if (level.method_14178().method_12123(x >> 4, z >> 4) && open(level, x, z, from.method_10264())) {
                        return new Surface.Exit(top(level, x, z), "сухой столб в " + d + " бл");
                     }
                  }
               }
            }
         }

         return null;
      }
   }

   private static Surface.Exit небоРядом(class_3218 level, class_2338 from) {
      for (int d = 1; d <= 6; d++) {
         for (int dx = -d; dx <= d; dx++) {
            for (int dz = -d; dz <= d; dz++) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                  int x = from.method_10263() + dx;
                  int z = from.method_10260() + dz;
                  if (level.method_14178().method_12123(x >> 4, z >> 4)) {
                     for (int dy : new int[]{0, 1, -1}) {
                        class_2338 ноги = new class_2338(x, from.method_10264() + dy, z);
                        if (outside(level, ноги) && Terrain.standable(level, ноги, 1.9)) {
                           return new Surface.Exit(ноги, "небо рядом в " + d + " бл");
                        }
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   public static CompletableFuture<Surface.Exit> farLater(class_3218 level, class_2338 from) {
      class_2338 at = from.method_10062();
      FarScan scan = new FarScan(level, at);
      if (scans.size() >= MAX_PENDING) return CompletableFuture.completedFuture(null);
      scans.addLast(scan);
      return scan.result;
   }

   public static boolean outside(class_3218 level, class_2338 feet) {
      return level.method_8316(feet).method_15769() && feet.method_10264() >= level.method_8615() - 1
         ? feet.method_10264() >= level.method_8624(class_2903.field_13203, feet.method_10263(), feet.method_10260())
         : false;
   }

   private static class_2338 top(class_3218 level, int x, int z) {
      return new class_2338(x, level.method_8624(class_2903.field_13203, x, z), z);
   }

   private static boolean open(class_3218 level, int x, int z, int feetY) {
      int top = level.method_8624(class_2903.field_13203, x, z);
      if (!level.method_8316(new class_2338(x, top - 1, z)).method_15769()) {
         return false;
      } else {
         for (int y = feetY + 1; y < top; y++) {
            class_2338 cell = new class_2338(x, y, z);
            if (!level.method_8316(cell).method_15769()) {
               return false;
            }

            for (class_2350 side : class_2353.field_11062) {
               class_3610 fluid = level.method_8316(cell.method_10093(side));
               if (!fluid.method_15769() && fluid.method_15771()) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   private static Surface.Exit fromMap(class_3218 level, class_2338 from) {
      class_3215 source = level.method_14178();
      class_2794 generator = source.method_12129();
      class_7138 random = source.method_41248();
      int sea = level.method_8615();

      for (int d = 64; d <= 512; d += 16) {
         class_2338 best = null;
         double bestGap = Double.MAX_VALUE;

         for (int dx = -d; dx <= d; dx += 16) {
            for (int dz = -d; dz <= d; dz += 16) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                  int x = from.method_10263() + dx;
                  int z = from.method_10260() + dz;
                  int ground = generator.method_16397(x, z, class_2903.field_13195, level, random);
                  if (ground > sea) {
                     double gap = (double)dx * dx + (double)dz * dz;
                     if (gap < bestGap) {
                        bestGap = gap;
                        best = new class_2338(x, ground, z);
                     }
                  }
               }
            }
         }

         if (best != null) {
            return new Surface.Exit(best, "суша по карте мира в " + d + " бл");
         }
      }

      return null;
   }

   public record Exit(class_2338 feet, String how) {
   }
}
