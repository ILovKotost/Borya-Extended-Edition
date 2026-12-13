package net.donila.friend.diary;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class Where {
   static final int ПОД_ЗЕМЛЁЙ = 4;
   static final int ПЕЩЕРА = 150;
   static final int УЩЕЛЬЕ = 8;
   static final int ВОЗДУХ_ДАЛЬ = 8;
   static final int ВОЗДУХА_НЕ_БОЛЬШЕ = 2000;
   static final int ЯМА_ВЫШЕ = 2;
   static final int ЯМА_ДАЛЬ = 3;
   static final int ЯМА_СТОРОН = 7;
   static final int ВОДА_ДАЛЬ = 4;
   static final int ОТКРЫТАЯ_ДАЛЬ = 8;
   static final int ОТКРЫТАЯ_ВНИЗ = 20;
   static final int ЛУЖА = 12;
   static final int ПРУД = 250;
   static final int ВОДЫ_НЕ_БОЛЬШЕ = 400;
   static final int ШАХТА_ГЛУБЖЕ = 5;
   static final int ШАХТА_КРЫША = 3;
   private static final Map<net.minecraft.server.level.ServerLevel, EnumMap<net.minecraft.world.level.levelgen.Heightmap.Types, Long2IntOpenHashMap>> РЕЛЬЕФ = new WeakHashMap<>();
   static final int КРЫША_ДАЛЬ = 64;

   private Where() {
   }

   public static String словами(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      return разобрать(мир, ноги).словами();
   }

   public static Where.Место разобрать(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      int крыша = крыша(мир, ноги);
      int рельеф = рельеф(мир, ноги.getX(), ноги.getZ(), net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG);
      int ниже = рельеф - ноги.getY();
      net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> биом = мир.getBiome(ноги);
      String имяБиома = биом.unwrapKey().map(к -> к.identifier().getPath()).orElse("?");
      String вВоде = вВоде(мир, ноги);
      if (постройка(мир, ноги, net.minecraft.tags.StructureTags.MINESHAFT)) {
         return new Where.Место(вВоде.isEmpty() ? "в заброшенной шахте" : вВоде + ", в заброшенной шахте", имяБиома, крыша, ниже, 0, 0, 0);
      } else if (крыша > 0) {
         if (ниже < 4) {
            List<String> части = new ArrayList<>();
            части.add("под крышей");
            if (!вВоде.isEmpty()) {
               части.add(вВоде);
            }

            сверху(мир, ноги, биом, части, !вВоде.isEmpty());
            return new Where.Место(String.join(", ", части), имяБиома, крыша, ниже, 0, 0, 0);
         } else {
            int воздуха = залить(
               мир,
               ноги,
               2000,
               клетка -> Math.abs(клетка.getX() - ноги.getX()) <= 8
                  && Math.abs(клетка.getY() - ноги.getY()) <= 8
                  && Math.abs(клетка.getZ() - ноги.getZ()) <= 8
                  && мир.getBlockState(клетка).isAir()
            );
            String подЗемлёй = !подземный(биом) && воздуха < 150 ? "под землёй" : "в пещере";
            return new Where.Место(вВоде.isEmpty() ? подЗемлёй : вВоде + ", " + подЗемлёй, имяБиома, крыша, ниже, воздуха, 0, 0);
         }
      } else {
         List<String> части = new ArrayList<>();
         if (!вВоде.isEmpty()) {
            части.add(вВоде);
            сверху(мир, ноги, биом, части, true);
            return new Where.Место(String.join(", ", части), имяБиома, крыша, ниже, 0, 0, 0);
         } else {
            int яма = яма(мир, ноги);
            if (яма >= 7) {
               части.add("в яме");
            } else if (ниже >= 8) {
               части.add("в ущелье");
            }

            int воды = сверху(мир, ноги, биом, части, false);
            return new Where.Место(String.join(", ", части), имяБиома, крыша, ниже, 0, воды, яма);
         }
      }
   }

   private static String вВоде(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      if (!мир.getFluidState(ноги).is(net.minecraft.tags.FluidTags.WATER)) {
         return "";
      } else {
         int воды = залить(мир, ноги, 400, гдеx -> мир.getFluidState(гдеx).is(net.minecraft.tags.FluidTags.WATER));
         net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> чья = мир.getBiome(ноги);
         String где = воды < 12
            ? "в луже"
            : (
               воды < 250
                  ? "в пруду"
                  : (
                     !чья.is(net.minecraft.tags.BiomeTags.IS_OCEAN) && !чья.is(net.minecraft.tags.BiomeTags.IS_BEACH) && !чья.is(net.minecraft.world.level.biome.Biomes.STONY_SHORE)
                        ? (чья.is(net.minecraft.tags.BiomeTags.IS_RIVER) ? "в реке" : "в озере")
                        : "в море"
                  )
            );
         return мир.getFluidState(ноги.above()).is(net.minecraft.tags.FluidTags.WATER) ? "под водой, " + где : где;
      }
   }

   private static int сверху(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги, net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> биом, List<String> части, boolean вВоде) {
      if (постройка(мир, ноги, net.minecraft.tags.StructureTags.VILLAGE)) {
         части.add("в деревне");
      }

      String край = край(биом);
      if (!край.isEmpty() && (!вВоде || !водный(биом))) {
         части.add(край);
      }

      if (!вВоде && !водный(биом)) {
         net.minecraft.core.BlockPos вода = вода(мир, ноги);
         if (вода == null) {
            return 0;
         } else {
            int воды = залить(мир, вода, 400, где -> мир.getFluidState(где).is(net.minecraft.tags.FluidTags.WATER));
            if (воды < 12) {
               части.add("у лужи");
            } else if (воды < 250) {
               части.add("у пруда");
            } else {
               net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> чья = мир.getBiome(вода);
               части.add(
                  !чья.is(net.minecraft.tags.BiomeTags.IS_OCEAN) && !чья.is(net.minecraft.tags.BiomeTags.IS_BEACH)
                     ? (чья.is(net.minecraft.tags.BiomeTags.IS_RIVER) ? "у реки" : "у озера")
                     : "у моря"
               );
            }

            return воды;
         }
      } else {
         return 0;
      }
   }

   static String край(net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> биом) {
      if (биом.is(net.minecraft.tags.BiomeTags.IS_RIVER)) {
         return "у реки";
      } else if (биом.is(net.minecraft.tags.BiomeTags.IS_BEACH) || биом.is(net.minecraft.world.level.biome.Biomes.STONY_SHORE)) {
         return "на берегу";
      } else if (биом.is(net.minecraft.tags.BiomeTags.IS_OCEAN)) {
         return "у моря";
      } else if (биом.is(net.minecraft.world.level.biome.Biomes.SWAMP) || биом.is(net.minecraft.world.level.biome.Biomes.MANGROVE_SWAMP)) {
         return "на болоте";
      } else if (подземный(биом)) {
         return "в пещере";
      } else if (биом.is(net.minecraft.world.level.biome.Biomes.MUSHROOM_FIELDS)) {
         return "на грибном острове";
      } else if (биом.is(net.minecraft.world.level.biome.Biomes.DESERT)) {
         return "в пустыне";
      } else if (биом.is(net.minecraft.tags.BiomeTags.IS_BADLANDS)) {
         return "в пустоши";
      } else if (биом.is(net.minecraft.tags.BiomeTags.IS_JUNGLE)) {
         return "в джунглях";
      } else if (биом.is(net.minecraft.tags.BiomeTags.IS_SAVANNA)) {
         return "в саванне";
      } else if (биом.is(net.minecraft.world.level.biome.Biomes.CHERRY_GROVE)) {
         return "в вишнёвой роще";
      } else if (биом.is(net.minecraft.world.level.biome.Biomes.MEADOW)) {
         return "на лугу";
      } else if (биом.is(net.minecraft.tags.BiomeTags.IS_MOUNTAIN)) {
         return "в горах";
      } else if (биом.is(net.minecraft.tags.BiomeTags.IS_TAIGA)) {
         return "в тайге";
      } else if (биом.is(net.minecraft.tags.BiomeTags.IS_FOREST)) {
         return "в лесу";
      } else if (биом.is(net.minecraft.tags.BiomeTags.IS_HILL)) {
         return "на холмах";
      } else if (биом.is(net.minecraft.world.level.biome.Biomes.SNOWY_PLAINS) || биом.is(net.minecraft.world.level.biome.Biomes.ICE_SPIKES)) {
         return "на снежной равнине";
      } else {
         return !биом.is(net.minecraft.world.level.biome.Biomes.PLAINS) && !биом.is(net.minecraft.world.level.biome.Biomes.SUNFLOWER_PLAINS) ? "" : "в поле";
      }
   }

   private static boolean водный(net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> биом) {
      return биом.is(net.minecraft.tags.BiomeTags.IS_RIVER)
         || биом.is(net.minecraft.tags.BiomeTags.IS_BEACH)
         || биом.is(net.minecraft.world.level.biome.Biomes.STONY_SHORE)
         || биом.is(net.minecraft.tags.BiomeTags.IS_OCEAN);
   }

   private static boolean подземный(net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> биом) {
      return биом.is(net.minecraft.world.level.biome.Biomes.DRIPSTONE_CAVES) || биом.is(net.minecraft.world.level.biome.Biomes.LUSH_CAVES) || биом.is(net.minecraft.world.level.biome.Biomes.DEEP_DARK);
   }

   private static boolean постройка(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги, net.minecraft.tags.TagKey<net.minecraft.world.level.levelgen.structure.Structure> род) {
      return мир.structureManager().getStructureWithPieceAt(ноги, род).isValid();
   }

   public static boolean вШахте(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      return подЗемлёй(мир, ноги) || мир.dimensionType().hasSkyLight() && постройка(мир, ноги, net.minecraft.tags.StructureTags.MINESHAFT);
   }

   public static boolean подЗемлёй(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      if (!мир.dimensionType().hasSkyLight()) {
         return false;
      } else {
         int ниже = нижеРельефа(мир, ноги);
         if(ниже<3)return false;
         int roof=крыша(мир,ноги);
         return ниже >= 8 && roof>=2 || ниже >= 3 && roof>=3;
      }
   }

   public static int нижеРельефа(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      return рельеф(мир, ноги.getX(), ноги.getZ(), net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG) - ноги.getY();
   }

   public static synchronized int рельеф(net.minecraft.server.level.ServerLevel мир, int x, int z, net.minecraft.world.level.levelgen.Heightmap.Types тип) {
      Long2IntOpenHashMap карта = РЕЛЬЕФ.computeIfAbsent(мир, м -> new EnumMap<>(net.minecraft.world.level.levelgen.Heightmap.Types.class)).computeIfAbsent(тип, т -> {
         Long2IntOpenHashMap к = new Long2IntOpenHashMap();
         к.defaultReturnValue(Integer.MIN_VALUE);
         return к;
      });
      long клетка = (long)x << 32 | z & 4294967295L;
      int y = карта.get(клетка);
      if (y == Integer.MIN_VALUE) {
         y = мир.getChunkSource().getGenerator().getBaseHeight(x, z, тип, мир, мир.getChunkSource().randomState());
         карта.put(клетка, y);
      }

      return y;
   }

   public static boolean подКрышей(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      return крыша(мир, ноги) > 0;
   }

   private static int крыша(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      int верх = Math.min(мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ноги.getX(), ноги.getZ()), ноги.getY() + 2 + 64);
      int твёрдых = 0;
      net.minecraft.core.BlockPos.MutableBlockPos клетка = new net.minecraft.core.BlockPos.MutableBlockPos();

      for (int y = ноги.getY() + 2; y < верх; y++) {
         net.minecraft.world.level.block.state.BlockState блок = мир.getBlockState(клетка.set(ноги.getX(), y, ноги.getZ()));
         if (блок.isSolid() && !(блок.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock)) {
            твёрдых++;
         }
      }

      return твёрдых;
   }

   private static int яма(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      int выше = 0;

      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            if (dx != 0 || dz != 0) {
               int x = ноги.getX() + dx * 3;
               int z = ноги.getZ() + dz * 3;
               if (мир.hasChunkAt(new net.minecraft.core.BlockPos(x, ноги.getY(), z))) {
                  boolean стоит = мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) >= ноги.getY() + 2;
                  boolean рельеф = рельеф(мир, x, z, net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG) >= ноги.getY() + 2;
                  if (стоит && рельеф) {
                     выше++;
                  }
               }
            }
         }
      }

      return выше;
   }

   private static net.minecraft.core.BlockPos вода(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      for (net.minecraft.core.BlockPos клетка : net.minecraft.core.BlockPos.withinBoxByManhattanDistance(ноги, 4, 2, 4)) {
         if (мир.hasChunkAt(клетка) && мир.getFluidState(клетка).is(net.minecraft.tags.FluidTags.WATER)) {
            return клетка.immutable();
         }
      }

      return открытаяВода(мир, ноги);
   }

   private static net.minecraft.core.BlockPos открытаяВода(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      net.minecraft.core.BlockPos ближняя = null;
      double ближе = Double.MAX_VALUE;

      for (int dx = -8; dx <= 8; dx++) {
         for (int dz = -8; dz <= 8; dz++) {
            if (dx * dx + dz * dz <= 64) {
               int x = ноги.getX() + dx;
               int z = ноги.getZ() + dz;
               if (мир.hasChunkAt(new net.minecraft.core.BlockPos(x, ноги.getY(), z))) {
                  net.minecraft.core.BlockPos верх = new net.minecraft.core.BlockPos(x, мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
                  if (верх.getY() >= ноги.getY() - 20
                     && верх.getY() <= ноги.getY() + 2
                     && мир.getFluidState(верх).is(net.minecraft.tags.FluidTags.WATER)) {
                     double даль = верх.distSqr(ноги);
                     if (даль < ближе) {
                        ближняя = верх;
                        ближе = даль;
                     }
                  }
               }
            }
         }
      }

      return ближняя;
   }

   private static int залить(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos начало, int предел, Predicate<net.minecraft.core.BlockPos> годится) {
      Set<net.minecraft.core.BlockPos> было = new HashSet<>();
      ArrayDeque<net.minecraft.core.BlockPos> очередь = new ArrayDeque<>();
      очередь.add(начало);
      было.add(начало);
      int сколько = 0;

      while (!очередь.isEmpty() && сколько < предел) {
         net.minecraft.core.BlockPos клетка = очередь.poll();
         if (мир.hasChunkAt(клетка) && годится.test(клетка)) {
            сколько++;

            for (net.minecraft.core.Direction куда : net.minecraft.core.Direction.values()) {
               net.minecraft.core.BlockPos рядом = клетка.relative(куда);
               if (было.add(рядом)) {
                  очередь.add(рядом);
               }
            }
         }
      }

      return сколько;
   }

   public record Место(String словами, String биом, int крыша, int ниже, int воздуха, int воды, int яма) {
   }
}
