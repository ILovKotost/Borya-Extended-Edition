package net.donila.friend.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.mind.Settings;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class ЗлыеВокругБори {
   private static final double ИГРОК_БЛИЗКО = 128.0;
   private static final int КУСКОВ_НА_ПРЕДЕЛ = 289;
   private static final Map<net.minecraft.server.level.ServerLevel, List<net.minecraft.world.phys.Vec3>> ГДЕ = new WeakHashMap<>();
   public static long дал;

   private ЗлыеВокругБори() {
   }

   public static double ближе(double игроку, net.minecraft.world.level.Level мир, double x, double y, double z) {
      List<net.minecraft.world.phys.Vec3> бори = мир instanceof net.minecraft.server.level.ServerLevel с ? ГДЕ.get(с) : null;
      if (бори == null) {
         return игроку;
      } else {
         double d = игроку;

         for (net.minecraft.world.phys.Vec3 б : бори) {
            d = Math.min(d, б.distanceToSqr(x, y, z));
         }

         return d;
      }
   }

   public static void тик(net.minecraft.server.level.ServerLevel мир) {
      List<? extends BoryaEntity> бори = мир.getEntities(ModEntities.BORYA, б -> б.isAlive());
      if (бори.isEmpty()) {
         ГДЕ.remove(мир);
      } else {
         List<net.minecraft.world.phys.Vec3> где = new ArrayList<>(бори.size());

         for (BoryaEntity б : бори) {
            где.add(б.position());
         }

         ГДЕ.put(мир, где);
         if (мир.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.SPAWN_MOBS) && мир.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL) {
            Set<Long> куски = куски(мир, бори);
            if (!куски.isEmpty()) {
               int предел = net.minecraft.world.entity.MobCategory.MONSTER.getMaxInstancesPerChunk() * куски.size() / 289;
               int[] злых = new int[]{злых(мир, куски)};
               if (злых[0] < предел) {
                  List<Long> порядок = new ArrayList<>(куски);
                  Collections.shuffle(порядок, new Random(мир.getRandom().nextLong()));

                  for (long к : порядок) {
                     if (злых[0] >= предел) {
                        break;
                     }

                     net.minecraft.world.level.chunk.LevelChunk кусок = мир.getChunkSource().getChunkNow(net.minecraft.world.level.ChunkPos.getX(к), net.minecraft.world.level.ChunkPos.getZ(к));
                     if (кусок != null) {
                        net.minecraft.world.level.NaturalSpawner.spawnCategoryForChunk(net.minecraft.world.entity.MobCategory.MONSTER, мир, кусок, (тип, уровень, место, ч) -> злых[0] < предел, (моб, ч) -> {
                           злых[0]++;
                           дал++;
                        });
                     }
                  }
               }
            }
         }
      }
   }

   public static Set<Long> куски(net.minecraft.server.level.ServerLevel мир, List<? extends BoryaEntity> бори) {
      int радиус = Math.max(0, Settings.get().ownLoading() - 2);
      Set<Long> куски = new LinkedHashSet<>();

      for (BoryaEntity б : бори) {
         net.minecraft.world.level.ChunkPos ц = б.chunkPosition();

         for (int dx = -радиус; dx <= радиус; dx++) {
            for (int dz = -радиус; dz <= радиус; dz++) {
               net.minecraft.world.level.ChunkPos к = new net.minecraft.world.level.ChunkPos(ц.x() + dx, ц.z() + dz);
               if (!игрокБлизко(мир, к) && мир.anyPlayerCloseEnoughForSpawning(к) && мир.getWorldBorder().isWithinBounds(к)) {
                  куски.add(к.pack());
               }
            }
         }
      }

      return куски;
   }

   private static boolean игрокБлизко(net.minecraft.server.level.ServerLevel мир, net.minecraft.world.level.ChunkPos к) {
      double x = к.getMiddleBlockX();
      double z = к.getMiddleBlockZ();

      for (net.minecraft.server.level.ServerPlayer игрок : мир.players()) {
         double dx = x - игрок.getX();
         double dz = z - игрок.getZ();
         if (!игрок.isSpectator() && dx * dx + dz * dz < 16384.0) {
            return true;
         }
      }

      return false;
   }

   public static int злых(net.minecraft.server.level.ServerLevel мир, Set<Long> куски) {
      int x0 = Integer.MAX_VALUE;
      int z0 = Integer.MAX_VALUE;
      int x1 = Integer.MIN_VALUE;
      int z1 = Integer.MIN_VALUE;

      for (long к : куски) {
         x0 = Math.min(x0, net.minecraft.world.level.ChunkPos.getX(к));
         z0 = Math.min(z0, net.minecraft.world.level.ChunkPos.getZ(к));
         x1 = Math.max(x1, net.minecraft.world.level.ChunkPos.getX(к));
         z1 = Math.max(z1, net.minecraft.world.level.ChunkPos.getZ(к));
      }

      net.minecraft.world.phys.AABB рамка = new net.minecraft.world.phys.AABB(x0 * 16.0, мир.getMinY(), z0 * 16.0, (x1 + 1) * 16.0, мир.getMaxY(), (z1 + 1) * 16.0);
      return мир.getEntitiesOfClass(
            net.minecraft.world.entity.Mob.class,
            рамка,
            м -> м.getType().getCategory() == net.minecraft.world.entity.MobCategory.MONSTER
               && !м.isPersistenceRequired()
               && !м.requiresCustomPersistence()
               && куски.contains(net.minecraft.world.level.ChunkPos.pack(м.blockPosition()))
         )
         .size();
   }
}
