package net.donila.friend.move;

import java.util.concurrent.CompletableFuture;
import java.util.ArrayDeque;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.level.levelgen.Heightmap.Types;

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
            if (scan.level.getServer() != server) return false;
            scan.result.cancel(false);
            return true;
         });
      });
   }

   private static void tick(MinecraftServer server) {
      for (int i = 0; i < SAMPLES_PER_TICK && !scans.isEmpty(); i++) {
         FarScan scan = scans.removeFirst();
         if (scan.result.isDone()) continue;
         if (scan.level.getServer() != server) { scans.addLast(scan); continue; }
         try {
            scan.step();
            if (!scan.result.isDone()) scans.addLast(scan);
         } catch (RuntimeException error) { scan.result.completeExceptionally(error); }
      }
   }

   private static final class FarScan {
      final net.minecraft.server.level.ServerLevel level;
      final net.minecraft.core.BlockPos from;
      final CompletableFuture<Exit> result = new CompletableFuture<>();
      int d = 64, dx = -64, dz = -64;
      double bestGap = Double.MAX_VALUE;
      net.minecraft.core.BlockPos best;
      FarScan(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos from) { this.level = level; this.from = from; }
      void step() {
         net.minecraft.server.level.ServerChunkCache source = level.getChunkSource();
         int x = from.getX() + dx, z = from.getZ() + dz;
         int ground = source.getGenerator().getBaseHeight(x, z, net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, level, source.randomState());
         double gap = (double)dx * dx + (double)dz * dz;
         if (ground > level.getSeaLevel() && gap < bestGap) {
            best = new net.minecraft.core.BlockPos(x, ground, z); bestGap = gap;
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

   public static Surface.Exit find(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos from) {
      Surface.Exit near = near(level, from);
      return near != null ? near : fromMap(level, from);
   }

   public static Surface.Exit near(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos from) {
      Surface.Exit небо = небоРядом(level, from);
      if (небо != null) {
         return небо;
      } else if (open(level, from.getX(), from.getZ(), from.getY())) {
         return new Surface.Exit(top(level, from.getX(), from.getZ()), "свой столб");
      } else {
         for (int d = 1; d <= 48; d++) {
            for (int dx = -d; dx <= d; dx++) {
               for (int dz = -d; dz <= d; dz++) {
                  if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                     int x = from.getX() + dx;
                     int z = from.getZ() + dz;
                     if (level.getChunkSource().hasChunk(x >> 4, z >> 4) && open(level, x, z, from.getY())) {
                        return new Surface.Exit(top(level, x, z), "сухой столб в " + d + " бл");
                     }
                  }
               }
            }
         }

         return null;
      }
   }

   private static Surface.Exit небоРядом(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos from) {
      for (int d = 1; d <= 6; d++) {
         for (int dx = -d; dx <= d; dx++) {
            for (int dz = -d; dz <= d; dz++) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                  int x = from.getX() + dx;
                  int z = from.getZ() + dz;
                  if (level.getChunkSource().hasChunk(x >> 4, z >> 4)) {
                     for (int dy : new int[]{0, 1, -1}) {
                        net.minecraft.core.BlockPos ноги = new net.minecraft.core.BlockPos(x, from.getY() + dy, z);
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

   public static CompletableFuture<Surface.Exit> farLater(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos from) {
      net.minecraft.core.BlockPos at = from.immutable();
      FarScan scan = new FarScan(level, at);
      if (scans.size() >= MAX_PENDING) return CompletableFuture.completedFuture(null);
      scans.addLast(scan);
      return scan.result;
   }

   public static boolean outside(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos feet) {
      return level.getFluidState(feet).isEmpty() && feet.getY() >= level.getSeaLevel() - 1
         ? feet.getY() >= level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, feet.getX(), feet.getZ())
         : false;
   }

   private static net.minecraft.core.BlockPos top(net.minecraft.server.level.ServerLevel level, int x, int z) {
      return new net.minecraft.core.BlockPos(x, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
   }

   private static boolean open(net.minecraft.server.level.ServerLevel level, int x, int z, int feetY) {
      int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
      if (!level.getFluidState(new net.minecraft.core.BlockPos(x, top - 1, z)).isEmpty()) {
         return false;
      } else {
         for (int y = feetY + 1; y < top; y++) {
            net.minecraft.core.BlockPos cell = new net.minecraft.core.BlockPos(x, y, z);
            if (!level.getFluidState(cell).isEmpty()) {
               return false;
            }

            for (net.minecraft.core.Direction side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
               net.minecraft.world.level.material.FluidState fluid = level.getFluidState(cell.relative(side));
               if (!fluid.isEmpty() && fluid.isSource()) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   private static Surface.Exit fromMap(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos from) {
      net.minecraft.server.level.ServerChunkCache source = level.getChunkSource();
      net.minecraft.world.level.chunk.ChunkGenerator generator = source.getGenerator();
      net.minecraft.world.level.levelgen.RandomState random = source.randomState();
      int sea = level.getSeaLevel();

      for (int d = 64; d <= 512; d += 16) {
         net.minecraft.core.BlockPos best = null;
         double bestGap = Double.MAX_VALUE;

         for (int dx = -d; dx <= d; dx += 16) {
            for (int dz = -d; dz <= d; dz += 16) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                  int x = from.getX() + dx;
                  int z = from.getZ() + dz;
                  int ground = generator.getBaseHeight(x, z, net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, level, random);
                  if (ground > sea) {
                     double gap = (double)dx * dx + (double)dz * dz;
                     if (gap < bestGap) {
                        bestGap = gap;
                        best = new net.minecraft.core.BlockPos(x, ground, z);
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

   public record Exit(net.minecraft.core.BlockPos feet, String how) {
   }
}
