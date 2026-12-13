package net.donila.friend.home;

import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.donila.friend.move.Terrain;
import net.minecraft.world.Container;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;

public final class HomeGuess {
   public static final double ОСНОВА = -2.74;
   public static final double ЗАПАС = 0.05;
   private static final int НУЖНО_КЛЕТОК = 2;
   private static final int ТЕСНО_ДО = 3;
   private static final int ОКРЕСТ = 5;
   private static final int ВЫХОД_ЗА = 3;
   private static final int ПОТОЛОК = 3;
   public static final double ПРИРОДНЫЕ = -0.33;
   public static final double ОБЖИТО_ВЕС = 1.2;
   public static final double ОБЖИТО_ЗА = 1200.0;
   private static final int ОБЖИТО_ЗАПАС = 2;
   private static final int ДОРАСТИТЬ_ДО = 32768;
   private static final int МЕСТ_ДО = 16384;
   private static final int ОБХОД_ДО = 4096;
   private static final int ПРЫЖОК = 3;

   private HomeGuess() {
   }

   public static HomeGuess.Ступень ступень(double p) {
      HomeGuess.Ступень итог = HomeGuess.Ступень.ПОСТРОЙКА;

      for (HomeGuess.Ступень с : HomeGuess.Ступень.values()) {
         if (p >= с.от) {
            итог = с;
         }
      }

      return итог;
   }

   public static HomeGuess.Ступень ступень(double p, HomeGuess.Ступень было) {
      if (было == null) {
         return ступень(p);
      } else {
         HomeGuess.Ступень[] все = HomeGuess.Ступень.values();
         int i = было.ordinal();

         while (i + 1 < все.length && p >= все[i + 1].от + 0.05) {
            i++;
         }

         while (i > 0 && p < все[i].от - 0.05) {
            i--;
         }

         return все[i];
      }
   }

   public static String словами(int улики) {
      StringBuilder s = new StringBuilder();

      for (HomeGuess.Улика у : HomeGuess.Улика.values()) {
         if ((улики & у.бит()) != 0) {
            s.append(s.isEmpty() ? "" : ", ").append(у.слово);
         }
      }

      return s.toString();
   }

   public static String материалом(float[] доли) {
      List<HomeGuess.Материал> порядок = new ArrayList<>(List.of(HomeGuess.Материал.values()));
      порядок.sort(Comparator.<HomeGuess.Материал>comparingDouble(мx -> доли[мx.ordinal()]).reversed());
      StringBuilder s = new StringBuilder();

      for (HomeGuess.Материал м : порядок) {
         if (доли[м.ordinal()] >= 0.05F) {
            s.append(s.isEmpty() ? "" : ", ").append(String.format(Locale.ROOT, "%s %.0f%%", м.слово, доли[м.ordinal()] * 100.0F));
         }
      }

      return s.toString();
   }

   public static double вероятность(HomeGuess.Признаки п) {
      double сумма = -2.74;

      for (HomeGuess.Улика у : HomeGuess.Улика.values()) {
         if (п.есть(у)) {
            сумма += у.вес;
         }
      }

      for (HomeGuess.Материал м : HomeGuess.Материал.values()) {
         сумма += м.вес * п.доля(м);
      }

      сумма += -0.33 * п.природные();
      сумма += 1.2 * п.обжито();
      return 1.0 / (1.0 + Math.exp(-сумма));
   }

   public static List<HomeGuess.Оценка> оценить(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos центр, int радиус) {
      return оценить(level, центр, радиус, null);
   }

   public static List<HomeGuess.Оценка> оценить(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos центр, int радиус, net.minecraft.server.level.ServerPlayer игрок) {
      LongOpenHashSet клетки = клетки(level, центр, радиус);
      List<HomeGuess.Оценка> все = new ArrayList<>();

      for (Zones.Зона зона : Zones.зоны(клетки)) {
         HomeGuess.Признаки п = признаки(level, зона, клетки, игрок);
         все.add(new HomeGuess.Оценка(зона, п, вероятность(п)));
      }

      все.sort(Comparator.comparingDouble(HomeGuess.Оценка::вероятность).reversed());
      return все;
   }

   public static Optional<HomeGuess.Оценка> дом(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos центр, int радиус) {
      return дом(level, центр, радиус, null);
   }

   public static Optional<HomeGuess.Оценка> дом(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos центр, int радиус, net.minecraft.server.level.ServerPlayer игрок) {
      List<HomeGuess.Оценка> все = оценить(level, центр, радиус, игрок);
      return !все.isEmpty() && все.get(0).дом() ? Optional.of(все.get(0)) : Optional.empty();
   }

   private static LongOpenHashSet клетки(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos центр, int радиус) {
      Placed отметки = Placed.of(level);
      LongOpenHashSet клетки = new LongOpenHashSet(отметки.рядом(центр, радиус));
      LongArrayList очередь = new LongArrayList();
      LongIterator сосед = клетки.iterator();

      while (сосед.hasNext()) {
         long к = (Long)сосед.next();
         if (Math.abs(net.minecraft.core.BlockPos.getX(к) - центр.getX()) == радиус
            || Math.abs(net.minecraft.core.BlockPos.getY(к) - центр.getY()) == радиус
            || Math.abs(net.minecraft.core.BlockPos.getZ(к) - центр.getZ()) == радиус) {
            очередь.add(к);
         }
      }

      net.minecraft.core.BlockPos.MutableBlockPos соседx = new net.minecraft.core.BlockPos.MutableBlockPos();

      while (!очередь.isEmpty() && клетки.size() < 32768) {
         long к = очередь.removeLong(очередь.size() - 1);
         int x = net.minecraft.core.BlockPos.getX(к);
         int y = net.minecraft.core.BlockPos.getY(к);
         int z = net.minecraft.core.BlockPos.getZ(к);

         for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
               for (int dz = -1; dz <= 1; dz++) {
                  long с = net.minecraft.core.BlockPos.asLong(x + dx, y + dy, z + dz);
                  if (!клетки.contains(с) && отметки.есть(соседx.set(x + dx, y + dy, z + dz))) {
                     клетки.add(с);
                     очередь.add(с);
                  }
               }
            }
         }
      }

      return клетки;
   }

   public static HomeGuess.Признаки признаки(net.minecraft.server.level.ServerLevel level, Zones.Зона зона, LongOpenHashSet клетки) {
      return признаки(level, зона, клетки, null);
   }

   public static HomeGuess.Признаки признаки(net.minecraft.server.level.ServerLevel level, Zones.Зона зона, LongOpenHashSet клетки, net.minecraft.server.level.ServerPlayer игрок) {
      int улики = HomeGuess.Улика.СТЕНЫ.бит();
      int[] материал = new int[HomeGuess.Материал.values().length];
      int x0 = (int)Math.floor(мин(зона.x()));
      int x1 = (int)Math.ceil(макс(зона.x())) - 1;
      int z0 = (int)Math.floor(мин(зона.z()));
      int z1 = (int)Math.ceil(макс(зона.z())) - 1;
      net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();
      LongIterator коробка = клетки.iterator();

      while (коробка.hasNext()) {
         long к = (Long)коробка.next();
         int x = net.minecraft.core.BlockPos.getX(к);
         int y = net.minecraft.core.BlockPos.getY(к);
         int z = net.minecraft.core.BlockPos.getZ(к);
         if (y >= зона.низ() && y < зона.верх() && внутри(зона, x + 0.5, z + 0.5)) {
            net.minecraft.world.level.chunk.LevelChunk кусок = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
            if (кусок != null) {
               pos.set(x, y, z);
               net.minecraft.world.level.block.state.BlockState state = кусок.getBlockState(pos);
               net.minecraft.world.level.block.Block блок = state.getBlock();
               if (блок instanceof net.minecraft.world.level.block.DoorBlock) {
                  улики |= HomeGuess.Улика.ДВЕРЬ.бит();
               } else if (блок instanceof net.minecraft.world.level.block.BedBlock) {
                  улики |= HomeGuess.Улика.КРОВАТЬ.бит();
               } else if (блок instanceof net.minecraft.world.level.block.ChestBlock || блок instanceof net.minecraft.world.level.block.BarrelBlock) {
                  улики |= HomeGuess.Улика.СУНДУКИ.бит();
                  if (кусок.getBlockEntity(pos) instanceof net.minecraft.world.Container ящик && !ящик.isEmpty()) {
                     улики |= HomeGuess.Улика.ВЕЩИ.бит();
                  }
               } else if (печь(state)) {
                  улики |= HomeGuess.Улика.ПЕЧЬ.бит();
               } else if (рабочий(state)) {
                  улики |= HomeGuess.Улика.ВЕРСТАК.бит();
               } else if (state.getLightEmission() > 0) {
                  улики |= HomeGuess.Улика.СВЕТ.бит();
               } else if (блок instanceof net.minecraft.world.level.block.TransparentBlock || блок instanceof net.minecraft.world.level.block.IronBarsBlock) {
                  улики |= HomeGuess.Улика.ОКНА.бит();
               } else if (декор(state)) {
                  улики |= HomeGuess.Улика.ДЕКОР.бит();
               } else if (!state.getCollisionShape(кусок, pos).isEmpty()) {
                  материал[материал(state).ordinal()]++;
               }
            }
         }
      }

      if ((улики & HomeGuess.Улика.ДЕКОР.бит()) == 0
         && !level.getEntitiesOfClass(
               net.minecraft.world.entity.decoration.HangingEntity.class, new net.minecraft.world.phys.AABB(x0, зона.низ(), z0, x1 + 1, зона.верх(), z1 + 1), вещь -> внутри(зона, вещь.getX(), вещь.getZ())
            )
            .isEmpty()) {
         улики |= HomeGuess.Улика.ДЕКОР.бит();
      }

      int коробкаx = 0;
      int подКрышей = 0;
      int площадь = 0;
      int природных = 0;
      int чужих = 0;
      boolean выход = false;
      LongOpenHashSet обошли = new LongOpenHashSet();
      int ex0 = x0 - 5;
      int ex1 = x1 + 5;
      int ez0 = z0 - 5;
      int ez1 = z1 + 5;
      int ширина = ez1 - ez0 + 1;
      boolean[] колонки = new boolean[Math.max(0, (ex1 - ex0 + 1) * ширина)];
      net.minecraft.core.BlockPos.MutableBlockPos ноги = new net.minecraft.core.BlockPos.MutableBlockPos();
      net.minecraft.core.BlockPos.MutableBlockPos голова = new net.minecraft.core.BlockPos.MutableBlockPos();
      int верхНог = Math.max(зона.верх() - 2, зона.низ());
      LongOpenHashSet смотрели = new LongOpenHashSet();
      LongArrayFIFOQueue очередь = new LongArrayFIFOQueue();
      double середX = 0.0;
      double середZ = 0.0;

      for (int i = 0; i < зона.x().length; i++) {
         середX += зона.x()[i] / зона.x().length;
         середZ += зона.z()[i] / зона.z().length;
      }

      boolean дырявая = Structures.естьЧасть(level, net.minecraft.core.BlockPos.containing(середX, зона.низ(), середZ));

      for (int y = зона.низ(); y <= верхНог; y++) {
         for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
               if (внутри(зона, x + 0.5, z + 0.5)) {
                  long к = net.minecraft.core.BlockPos.asLong(x, y, z);
                  смотрели.add(к);
                  очередь.enqueue(к);
               }
            }
         }
      }

      while (!очередь.isEmpty()) {
         long к = очередь.dequeueLong();
         int x = net.minecraft.core.BlockPos.getX(к);
         int y = net.minecraft.core.BlockPos.getY(к);
         int zx = net.minecraft.core.BlockPos.getZ(к);
         голова.set(x, y + 1, zx);
         if (форма(level, голова).isEmpty()) {
            boolean подСводом = свод(level, голова);
            int удары = окружена(level, зона, голова, клетки, дырявая && подСводом ? 1 : 0);
            if (удары >= 0 || подСводом) {
               for (net.minecraft.core.Direction вбок : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                  int nx = x + вбок.getStepX();
                  int nz = zx + вбок.getStepZ();
                  if (рядом(зона, nx + 0.5, nz + 0.5, 5)) {
                     for (int ny = Math.max(зона.низ(), y - 1); ny <= Math.min(верхНог, y + 1); ny++) {
                        long сосед = net.minecraft.core.BlockPos.asLong(nx, ny, nz);
                        if (смотрели.add(сосед)) {
                           очередь.enqueue(сосед);
                        }
                     }
                  }
               }

               if (удары >= 0) {
                  int колонка = (x - ex0) * ширина + (zx - ez0);
                  if (колонка >= 0 && колонка < колонки.length && !колонки[колонка]) {
                     колонки[колонка] = true;
                     площадь++;
                  }

                  ноги.set(x, y, zx);
                  boolean стоять = встать(level, ноги);
                  if (стоять || мебель(level.getBlockState(ноги))) {
                     коробкаx++;
                     природных += удары & 7;
                     чужих += удары >> 3;
                     if (крыша(level, зона, голова, клетки)) {
                        подКрышей++;
                     }

                     if (!выход && стоять && !обошли.contains(ноги.asLong()) && пройти(level, ноги, голова)) {
                        выход = выйти(level, зона, ноги, обошли);
                     }

                     if (коробкаx >= 2 && подКрышей >= 2 && площадь > 3 && выход) {
                        break;
                     }
                  }
               }
            }
         }
      }

      if (коробкаx >= 2) {
         улики |= HomeGuess.Улика.КОРОБКА.бит();
         if (площадь <= 3) {
            улики |= HomeGuess.Улика.ТЕСНО.бит();
         }

         if (!выход) {
            улики |= HomeGuess.Улика.ЗАМУРОВАНО.бит();
         }
      }

      if (подКрышей >= 2) {
         улики |= HomeGuess.Улика.КРЫША.бит();
      }

      int всего = 0;

      for (int n : материал) {
         всего += n;
      }

      float[] доли = new float[материал.length];

      for (int i = 0; i < материал.length && всего > 0; i++) {
         доли[i] = (float)материал[i] / всего;
      }

      float природные = коробкаx >= 2 ? природных / (4.0F * коробкаx) : 0.0F;
      float чужие = коробкаx >= 2 ? чужих / (4.0F * коробкаx) : 0.0F;
      float обжито = 0.0F;
      if (игрок != null) {
         net.minecraft.core.BlockPos кровать = (игрок.getRespawnConfig() == null ? null : игрок.getRespawnConfig().respawnData().pos());
         if (кровать != null
            && (игрок.getRespawnConfig() == null ? null : игрок.getRespawnConfig().respawnData().dimension()) == level.dimension()
            && кровать.getY() >= зона.низ() - 1
            && кровать.getY() <= зона.верх()
            && рядом(зона, кровать.getX() + 0.5, кровать.getZ() + 0.5, 1)) {
            улики |= HomeGuess.Улика.НОЧУЕТ.бит();
         }

         double секунд = Presence.of(level).сколько(игрок.getUUID(), зона, 2, level.getGameTime());
         обжито = (float)(1.0 - Math.exp(-секунд / 1200.0));
      }

      return new HomeGuess.Признаки(улики, доли, площадь, природные, обжито, чужие);
   }

   public static HomeGuess.Материал материал(net.minecraft.world.level.block.state.BlockState state) {
      if (state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL) || state.is(net.minecraft.world.level.block.Blocks.NETHERRACK)) {
         return HomeGuess.Материал.ПОДРУЧНОЕ;
      } else if (state.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
         || state.is(net.minecraft.tags.BlockTags.BASE_STONE_NETHER)
         || state.is(net.minecraft.world.level.block.Blocks.COBBLESTONE)
         || state.is(net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE)
         || state.is(net.minecraft.world.level.block.Blocks.COBBLED_DEEPSLATE)) {
         return HomeGuess.Материал.КАМЕНЬ;
      } else {
         return !state.is(net.minecraft.tags.BlockTags.LOGS)
               && !state.is(net.minecraft.tags.BlockTags.PLANKS)
               && !state.is(net.minecraft.tags.BlockTags.WOODEN_SLABS)
               && !state.is(net.minecraft.tags.BlockTags.WOODEN_STAIRS)
               && !state.is(net.minecraft.tags.BlockTags.WOODEN_FENCES)
            ? HomeGuess.Материал.ОБРАБОТАННОЕ
            : HomeGuess.Материал.ДЕРЕВО;
      }
   }

   public static boolean мебель(net.minecraft.world.level.block.state.BlockState state) {
      net.minecraft.world.level.block.Block блок = state.getBlock();
      return блок instanceof net.minecraft.world.level.block.BedBlock || блок instanceof net.minecraft.world.level.block.ChestBlock || блок instanceof net.minecraft.world.level.block.BarrelBlock || рабочий(state) || декор(state);
   }

   private static boolean декор(net.minecraft.world.level.block.state.BlockState state) {
      return state.is(net.minecraft.tags.BlockTags.WOOL_CARPETS)
         || state.is(net.minecraft.tags.BlockTags.FLOWER_POTS)
         || state.is(net.minecraft.tags.BlockTags.BANNERS)
         || state.is(net.minecraft.tags.BlockTags.CANDLES)
         || state.is(net.minecraft.tags.BlockTags.ALL_SIGNS)
         || state.is(net.minecraft.world.level.block.Blocks.BOOKSHELF)
         || state.is(net.minecraft.world.level.block.Blocks.CHISELED_BOOKSHELF)
         || state.is(net.minecraft.world.level.block.Blocks.DECORATED_POT)
         || state.is(net.minecraft.world.level.block.Blocks.LECTERN)
         || state.is(net.minecraft.world.level.block.Blocks.JUKEBOX)
         || state.is(net.minecraft.world.level.block.Blocks.CAKE)
         || state.getBlock() instanceof net.minecraft.world.level.block.AbstractSkullBlock;
   }

   public static List<net.minecraft.core.BlockPos> места(net.minecraft.server.level.ServerLevel level, Zones.Зона зона, double рост) {
      int x0 = (int)Math.floor(мин(зона.x()));
      int x1 = (int)Math.ceil(макс(зона.x())) - 1;
      int z0 = (int)Math.floor(мин(зона.z()));
      int z1 = (int)Math.ceil(макс(зона.z())) - 1;
      int верхНог = Math.max(зона.верх() - 2, зона.низ());
      double середX = 0.0;
      double середZ = 0.0;

      for (int i = 0; i < зона.x().length; i++) {
         середX += зона.x()[i] / зона.x().length;
         середZ += зона.z()[i] / зона.z().length;
      }

      boolean дырявая = Structures.естьЧасть(level, net.minecraft.core.BlockPos.containing(середX, зона.низ(), середZ));
      LongOpenHashSet ничьи = new LongOpenHashSet();
      LongOpenHashSet смотрели = new LongOpenHashSet();
      LongArrayFIFOQueue очередь = new LongArrayFIFOQueue();
      List<net.minecraft.core.BlockPos> места = new ArrayList<>();
      List<net.minecraft.core.BlockPos> проходы = new ArrayList<>();
      net.minecraft.core.BlockPos.MutableBlockPos голова = new net.minecraft.core.BlockPos.MutableBlockPos();

      for (int y = зона.низ(); y <= верхНог; y++) {
         for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
               if (внутри(зона, x + 0.5, z + 0.5)) {
                  long к = net.minecraft.core.BlockPos.asLong(x, y, z);
                  смотрели.add(к);
                  очередь.enqueue(к);
               }
            }
         }
      }

      while (!очередь.isEmpty() && смотрели.size() < 16384) {
         long к = очередь.dequeueLong();
         int x = net.minecraft.core.BlockPos.getX(к);
         int y = net.minecraft.core.BlockPos.getY(к);
         int zx = net.minecraft.core.BlockPos.getZ(к);
         if (level.getChunkSource().getChunkNow(x >> 4, zx >> 4) != null) {
            голова.set(x, y + 1, zx);
            if (форма(level, голова).isEmpty()) {
               boolean подСводом = свод(level, голова);
               int удары = окружена(level, зона, голова, ничьи, дырявая && подСводом ? 1 : 0);
               if (удары >= 0 || подСводом) {
                  for (net.minecraft.core.Direction вбок : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                     int nx = x + вбок.getStepX();
                     int nz = zx + вбок.getStepZ();
                     if (рядом(зона, nx + 0.5, nz + 0.5, 5)) {
                        for (int ny = Math.max(зона.низ(), y - 1); ny <= Math.min(верхНог, y + 1); ny++) {
                           long сосед = net.minecraft.core.BlockPos.asLong(nx, ny, nz);
                           if (смотрели.add(сосед)) {
                              очередь.enqueue(сосед);
                           }
                        }
                     }
                  }

                  net.minecraft.core.BlockPos ноги = new net.minecraft.core.BlockPos(x, y, zx);
                  net.minecraft.world.level.block.state.BlockState state = блок(level, ноги);
                  if (встать(level, ноги) && !Terrain.wet(state) && Terrain.standable(level, ноги, рост, state)) {
                     (удары < 0 ? проходы : места).add(ноги);
                  }
               }
            }
         }
      }

      if (!места.isEmpty() && !проходы.isEmpty()) {
         int мx0 = Integer.MAX_VALUE;
         int мx1 = Integer.MIN_VALUE;
         int мy0 = Integer.MAX_VALUE;
         int мy1 = Integer.MIN_VALUE;
         int мz0 = Integer.MAX_VALUE;
         int мz1 = Integer.MIN_VALUE;

         for (net.minecraft.core.BlockPos p : места) {
            мx0 = Math.min(мx0, p.getX());
            мx1 = Math.max(мx1, p.getX());
            мy0 = Math.min(мy0, p.getY());
            мy1 = Math.max(мy1, p.getY());
            мz0 = Math.min(мz0, p.getZ());
            мz1 = Math.max(мz1, p.getZ());
         }

         for (net.minecraft.core.BlockPos p : проходы) {
            if (p.getX() >= мx0
               && p.getX() <= мx1
               && p.getY() >= мy0
               && p.getY() <= мy1
               && p.getZ() >= мz0
               && p.getZ() <= мz1) {
               места.add(p);
            }
         }

         return места;
      } else {
         return места;
      }
   }

   private static boolean выйти(net.minecraft.server.level.ServerLevel level, Zones.Зона зона, net.minecraft.core.BlockPos откуда, LongOpenHashSet обошли) {
      LongArrayList очередь = new LongArrayList();
      очередь.add(откуда.asLong());
      обошли.add(откуда.asLong());
      net.minecraft.core.BlockPos.MutableBlockPos ноги = new net.minecraft.core.BlockPos.MutableBlockPos();
      net.minecraft.core.BlockPos.MutableBlockPos голова = new net.minecraft.core.BlockPos.MutableBlockPos();
      int обойдено = 0;

      while (!очередь.isEmpty()) {
         if (++обойдено > 4096) {
            return true;
         }

         long к = очередь.removeLong(очередь.size() - 1);
         int x = net.minecraft.core.BlockPos.getX(к);
         int y = net.minecraft.core.BlockPos.getY(к);
         int z = net.minecraft.core.BlockPos.getZ(к);

         for (net.minecraft.core.Direction сторона : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            int nx = x + сторона.getStepX();
            int nz = z + сторона.getStepZ();
            boolean снаружи = !рядом(зона, nx + 0.5, nz + 0.5, 3);

            for (int dy = -1; dy <= 1; dy++) {
               int ny = y + dy;
               ноги.set(nx, ny, nz);
               голова.set(nx, ny + 1, nz);
               if (снаружи) {
                  if (пройти(level, ноги, голова)) {
                     return true;
                  }
               } else {
                  long с = ноги.asLong();
                  if (ny >= зона.низ() - 1 - 3 && ny <= зона.верх() && !обошли.contains(с) && пройти(level, ноги, голова)) {
                     обошли.add(с);
                     очередь.add(с);
                  }
               }
            }

            ноги.set(nx, y, nz);
            голова.set(nx, y + 1, nz);
            if (форма(level, ноги).isEmpty() && форма(level, голова).isEmpty()) {
               for (int k = 2; k <= 3; k++) {
                  int ny = y - k;
                  ноги.set(nx, ny, nz);
                  голова.set(nx, ny + 1, nz);
                  if (!форма(level, голова).isEmpty()) {
                     break;
                  }

                  if (пройти(level, ноги, голова)) {
                     if (снаружи) {
                        return true;
                     }

                     long с = ноги.asLong();
                     if (ny >= зона.низ() - 1 - 3 && обошли.add(с)) {
                        очередь.add(с);
                     }
                     break;
                  }
               }
            }
         }
      }

      return false;
   }

   private static boolean пройти(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos ноги, net.minecraft.core.BlockPos голова) {
      net.minecraft.world.level.block.Block н = блок(level, ноги).getBlock();
      net.minecraft.world.level.block.Block г = блок(level, голова).getBlock();
      boolean головаДа = г instanceof net.minecraft.world.level.block.DoorBlock || форма(level, голова).isEmpty();
      if (!(н instanceof net.minecraft.world.level.block.DoorBlock) && !(н instanceof net.minecraft.world.level.block.FenceGateBlock)) {
         net.minecraft.world.phys.shapes.VoxelShape низ = форма(level, ноги);
         return !низ.isEmpty() ? низ.max(net.minecraft.core.Direction.Axis.Y) <= 0.5 && головаДа : !форма(level, ноги.below()).isEmpty() && головаДа;
      } else {
         return головаДа;
      }
   }

   private static boolean встать(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos ноги) {
      net.minecraft.world.phys.shapes.VoxelShape низ = форма(level, ноги);
      return низ.isEmpty() || низ.max(net.minecraft.core.Direction.Axis.Y) <= 0.5;
   }

   private static int окружена(net.minecraft.server.level.ServerLevel level, Zones.Зона зона, net.minecraft.core.BlockPos клетка, LongOpenHashSet клетки, int допуск) {
      int природных = 0;
      int чужих = 0;
      int мимо = 0;

      for (net.minecraft.core.Direction сторона : net.minecraft.core.Direction.Plane.HORIZONTAL) {
         net.minecraft.core.BlockPos.MutableBlockPos луч = клетка.mutable();
         boolean упёрся = false;

         for (int шаг = 0; шаг < 256; шаг++) {
            луч.move(сторона);
            if (!рядом(зона, луч.getX() + 0.5, луч.getZ() + 0.5, 5)) {
               break;
            }

            if (твёрдое(level, луч)) {
               упёрся = true;
               if (!клетки.contains(луч.asLong())) {
                  природных++;
                  if (!природа(блок(level, луч))) {
                     чужих++;
                  }
               }
               break;
            }
         }

         if (!упёрся) {
            if (++мимо > допуск) {
               return -1;
            }
         }
      }

      return природных + 8 * чужих;
   }

   public static boolean природа(net.minecraft.world.level.block.state.BlockState state) {
      return state.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
         || state.is(net.minecraft.tags.BlockTags.BASE_STONE_NETHER)
         || state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL)
         || state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("coal_ores")))
         || state.is(net.minecraft.tags.BlockTags.IRON_ORES)
         || state.is(net.minecraft.tags.BlockTags.COPPER_ORES)
         || state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("gold_ores")))
         || state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("redstone_ores")))
         || state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("lapis_ores")))
         || state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("diamond_ores")))
         || state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("emerald_ores")))
         || state.is(net.minecraft.world.level.block.Blocks.SANDSTONE)
         || state.is(net.minecraft.world.level.block.Blocks.RED_SANDSTONE)
         || state.is(net.minecraft.world.level.block.Blocks.OBSIDIAN)
         || state.is(net.minecraft.world.level.block.Blocks.BEDROCK)
         || state.is(net.minecraft.world.level.block.Blocks.CALCITE)
         || state.is(net.minecraft.world.level.block.Blocks.DRIPSTONE_BLOCK)
         || state.is(net.minecraft.world.level.block.Blocks.AMETHYST_BLOCK)
         || state.is(net.minecraft.world.level.block.Blocks.MOSS_BLOCK)
         || state.is(net.minecraft.world.level.block.Blocks.ICE)
         || state.is(net.minecraft.world.level.block.Blocks.PACKED_ICE)
         || state.is(net.minecraft.world.level.block.Blocks.BLUE_ICE);
   }

   private static boolean крыша(net.minecraft.server.level.ServerLevel level, Zones.Зона зона, net.minecraft.core.BlockPos голова, LongOpenHashSet клетки) {
      net.minecraft.core.BlockPos.MutableBlockPos луч = голова.mutable();
      int доСвода = голова.getY() + 3;

      for (int y = голова.getY() + 1; y <= Math.max(зона.верх(), доСвода); y++) {
         луч.setY(y);
         if (твёрдое(level, луч) && (y <= зона.верх() || !клетки.contains(луч.asLong()) && y <= доСвода)) {
            return true;
         }
      }

      return false;
   }

   static boolean рядом(Zones.Зона зона, double px, double pz, int радиус) {
      if (внутри(зона, px, pz)) {
         return true;
      } else {
         double[] x = зона.x();
         double[] z = зона.z();
         int n = x.length;
         double ближе = Double.MAX_VALUE;

         for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            double dx = x[j] - x[i];
            double dz = z[j] - z[i];
            double длина = dx * dx + dz * dz;
            double t = длина == 0.0 ? 0.0 : Math.max(0.0, Math.min(1.0, ((px - x[i]) * dx + (pz - z[i]) * dz) / длина));
            double qx = x[i] + t * dx - px;
            double qz = z[i] + t * dz - pz;
            ближе = Math.min(ближе, qx * qx + qz * qz);
         }

         return ближе <= радиус * радиус;
      }
   }

   private static net.minecraft.world.level.block.state.BlockState блок(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos) {
      net.minecraft.world.level.chunk.LevelChunk кусок = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
      return кусок == null ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : кусок.getBlockState(pos);
   }

   private static net.minecraft.world.phys.shapes.VoxelShape форма(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos) {
      return блок(level, pos).getCollisionShape(level, pos);
   }

   private static boolean твёрдое(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos) {
      return !форма(level, pos).isEmpty();
   }

   private static boolean свод(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos голова) {
      net.minecraft.core.BlockPos.MutableBlockPos луч = голова.mutable();

      for (int i = 1; i <= 3; i++) {
         луч.setY(голова.getY() + i);
         if (твёрдое(level, луч)) {
            return true;
         }
      }

      return false;
   }

   static boolean печь(net.minecraft.world.level.block.state.BlockState state) {
      return state.getBlock() instanceof net.minecraft.world.level.block.AbstractFurnaceBlock;
   }

   static boolean рабочий(net.minecraft.world.level.block.state.BlockState state) {
      return state.is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE)
         || state.getBlock() instanceof net.minecraft.world.level.block.AbstractFurnaceBlock
         || state.is(net.minecraft.world.level.block.Blocks.ANVIL)
         || state.is(net.minecraft.world.level.block.Blocks.CHIPPED_ANVIL)
         || state.is(net.minecraft.world.level.block.Blocks.DAMAGED_ANVIL)
         || state.is(net.minecraft.world.level.block.Blocks.SMITHING_TABLE)
         || state.is(net.minecraft.world.level.block.Blocks.STONECUTTER)
         || state.is(net.minecraft.world.level.block.Blocks.LOOM)
         || state.is(net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE)
         || state.is(net.minecraft.world.level.block.Blocks.FLETCHING_TABLE)
         || state.is(net.minecraft.world.level.block.Blocks.BREWING_STAND)
         || state.is(net.minecraft.world.level.block.Blocks.ENCHANTING_TABLE)
         || state.is(net.minecraft.world.level.block.Blocks.GRINDSTONE);
   }

   public static boolean внутри(Zones.Зона зона, double px, double pz) {
      double[] x = зона.x();
      double[] z = зона.z();
      int n = x.length;

      for (int i = 0; i < n; i++) {
         int j = (i + 1) % n;
         if ((x[j] - x[i]) * (pz - z[i]) - (z[j] - z[i]) * (px - x[i]) < -1.0E-9) {
            return false;
         }
      }

      return true;
   }

   private static double мин(double[] a) {
      double m = Double.MAX_VALUE;

      for (double v : a) {
         m = Math.min(m, v);
      }

      return m;
   }

   private static double макс(double[] a) {
      double m = -Double.MAX_VALUE;

      for (double v : a) {
         m = Math.max(m, v);
      }

      return m;
   }

   public static enum Материал {
      ПОДРУЧНОЕ("подручное", -0.74),
      КАМЕНЬ("камень", -0.08),
      ДЕРЕВО("дерево", 0.0),
      ОБРАБОТАННОЕ("обработанное", 0.53);

      public final String слово;
      public final double вес;

      private Материал(String слово, double вес) {
         this.слово = слово;
         this.вес = вес;
      }
   }

   public record Оценка(Zones.Зона зона, HomeGuess.Признаки признаки, double вероятность) {
      public int улики() {
         return this.признаки.улики();
      }

      public HomeGuess.Ступень ступень() {
         return HomeGuess.ступень(this.вероятность);
      }

      public boolean дом() {
         return this.ступень() == HomeGuess.Ступень.ДОМ;
      }

      public boolean есть(HomeGuess.Улика у) {
         return this.признаки.есть(у);
      }

      public String словами() {
         return HomeGuess.словами(this.улики());
      }

      public String материалом() {
         return HomeGuess.материалом(this.признаки.доли());
      }
   }

   public record Признаки(int улики, float[] доли, int площадь, float природные, float обжито, float чужие) {
      public boolean есть(HomeGuess.Улика у) {
         return (this.улики & у.бит()) != 0;
      }

      public float доля(HomeGuess.Материал м) {
         return this.доли[м.ordinal()];
      }
   }

   public static enum Ступень {
      ПОСТРОЙКА("просто постройка", 0.0),
      ВРЕМЯНКА("времянка", 0.2),
      ПОЧТИ_ДОМ("почти дом", 0.5),
      ДОМ("дом", 0.8);

      public final String слово;
      public final double от;

      private Ступень(String слово, double от) {
         this.слово = слово;
         this.от = от;
      }
   }

   public static enum Улика {
      СТЕНЫ("стены", 0.0),
      КОРОБКА("коробка", 0.69),
      КРЫША("крыша", 0.62),
      ДВЕРЬ("дверь", 0.45),
      ОКНА("окна", 0.52),
      КРОВАТЬ("кровать", 1.0),
      СУНДУКИ("сундуки", 0.79),
      ВЕЩИ("вещи в сундуках", 0.06),
      ВЕРСТАК("верстак", 0.515),
      ПЕЧЬ("печь", 0.515),
      СВЕТ("свет", 0.26),
      ДЕКОР("декор", 0.72),
      ТЕСНО("тесно", -0.31),
      ЗАМУРОВАНО("замуровано", -0.83),
      НОЧУЕТ("ночует тут", 1.5);

      public final String слово;
      public final double вес;

      private Улика(String слово, double вес) {
         this.слово = слово;
         this.вес = вес;
      }

      public int бит() {
         return 1 << this.ordinal();
      }
   }
}
