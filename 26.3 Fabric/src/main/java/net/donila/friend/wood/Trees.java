package net.donila.friend.wood;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.SectionPos;

public final class Trees {
   private static final int БРЁВЕН_МАКС = 400;
   private static final int ВБОК = 12;
   private static final int ЛИСТВЫ_МИН = 4;
   private static final int УЛЕЙ = 4;
   private static final int КРОНА = 6;

   private Trees() {
   }

   public static boolean бревно(net.minecraft.world.level.block.state.BlockState s) {
      return s.is(net.minecraft.tags.BlockTags.LOGS);
   }

   public static boolean живаяЛиства(net.minecraft.world.level.block.state.BlockState s) {
      return s.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock && s.hasProperty(net.minecraft.world.level.block.LeavesBlock.PERSISTENT) && !(Boolean)s.getValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT);
   }

   public static Trees.Дерево разглядеть(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos бревно, StringBuilder почему) {
      return разглядеть(мир, бревно, почему, false);
   }

   public static Trees.Дерево разглядеть(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos бревно, StringBuilder почему, boolean начатое) {
      net.minecraft.world.level.block.state.BlockState первое = мир.getBlockState(бревно);
      if (!бревно(первое)) {
         return отказ(почему, "не бревно");
      } else {
         net.minecraft.world.level.block.Block порода = первое.getBlock();
         LongOpenHashSet видел = new LongOpenHashSet();
         ArrayDeque<net.minecraft.core.BlockPos> очередь = new ArrayDeque<>();
         List<net.minecraft.core.BlockPos> брёвна = new ArrayList<>();
         очередь.add(бревно.immutable());
         видел.add(бревно.asLong());

         while (!очередь.isEmpty()) {
            net.minecraft.core.BlockPos б = очередь.poll();
            брёвна.add(б);
            if (брёвна.size() > 400) {
               return отказ(почему, "брёвен больше 400 — не дерево");
            }

            for (int dx = -1; dx <= 1; dx++) {
               for (int dy = -1; dy <= 1; dy++) {
                  for (int dz = -1; dz <= 1; dz++) {
                     net.minecraft.core.BlockPos с = б.offset(dx, dy, dz);
                     if (Math.abs(с.getX() - бревно.getX()) <= 12
                        && Math.abs(с.getZ() - бревно.getZ()) <= 12
                        && видел.add(с.asLong())
                        && мир.isLoaded(с)
                        && мир.getBlockState(с).is(порода)) {
                        очередь.add(с);
                     }
                  }
               }
            }
         }

         брёвна.sort(Comparator.<net.minecraft.core.BlockPos>comparingInt(б -> б.getY()).thenComparingInt(б -> б.getX()).thenComparingInt(б -> б.getZ()));
         net.minecraft.core.BlockPos низ = брёвна.get(0);
         net.minecraft.world.level.block.state.BlockState под = мир.getBlockState(низ.below());
         boolean висит = под.isAir() || под.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock;
         Placed отметки = Placed.of(мир);
         boolean твоё = false;
         int листвы = 0;

         for (net.minecraft.core.BlockPos б : брёвна) {
            if (отметки.есть(б)) {
               return отказ(почему, "бревно поставил игрок: " + б.toShortString());
            }

            твоё |= отметки.выросло(б);

            for (net.minecraft.core.Direction к : net.minecraft.core.Direction.values()) {
               net.minecraft.core.BlockPos с = б.relative(к);
               if (отметки.есть(с) && !мир.getBlockState(с).is(net.minecraft.tags.BlockTags.SAPLINGS) && !факел(мир.getBlockState(с))) {
                  return отказ(почему, "к дереву прижат блок игрока: " + с.toShortString());
               }

               if (живаяЛиства(мир.getBlockState(с))) {
                  листвы++;
               }
            }
         }

         if (листвы < 4 && !начатое) {
            return отказ(почему, висит ? "ствол не на земле, живой листвы " + листвы + " — остатки" : "живой листвы у брёвен " + листвы + " — не дерево");
         } else {
            net.minecraft.core.BlockPos наКроне = твоёНаКроне(мир, отметки, брёвна);
            if (наКроне != null) {
               return отказ(почему, "на кроне твоя постройка: " + наКроне.toShortString());
            } else if (вПостройке(мир, брёвна) && касаетсяПостройки(мир, брёвна)) {
               return отказ(почему, "в постройке игры");
            } else if (улейРядом(мир, брёвна)) {
               return отказ(почему, "рядом улей");
            } else {
               boolean гигант = false;

               for (net.minecraft.core.BlockPos б : брёвна) {
                  if (б.getY() > низ.getY() + 3) {
                     break;
                  }

                  if (мир.getBlockState(б.east()).is(порода)
                     && мир.getBlockState(б.south()).is(порода)
                     && мир.getBlockState(б.east().south()).is(порода)) {
                     гигант = true;
                     низ = б;
                     break;
                  }
               }

               return new Trees.Дерево(низ, порода, List.copyOf(брёвна), гигант, твоё);
            }
         }
      }
   }

   private static net.minecraft.core.BlockPos твоёНаКроне(net.minecraft.server.level.ServerLevel мир, Placed отметки, List<net.minecraft.core.BlockPos> брёвна) {
      int x0 = Integer.MAX_VALUE;
      int y0 = Integer.MAX_VALUE;
      int z0 = Integer.MAX_VALUE;
      int x1 = Integer.MIN_VALUE;
      int y1 = Integer.MIN_VALUE;
      int z1 = Integer.MIN_VALUE;
      LongOpenHashSet свои = new LongOpenHashSet();

      for (net.minecraft.core.BlockPos б : брёвна) {
         x0 = Math.min(x0, б.getX());
         y0 = Math.min(y0, б.getY());
         z0 = Math.min(z0, б.getZ());
         x1 = Math.max(x1, б.getX());
         y1 = Math.max(y1, б.getY());
         z1 = Math.max(z1, б.getZ());
         свои.add(б.asLong());
      }

      int д = 7;
      net.minecraft.core.BlockPos центр = new net.minecraft.core.BlockPos((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2);
      int радиус = Math.max(Math.max(x1 - x0, y1 - y0), z1 - z0) / 2 + д + 1;

      for (long к : отметки.рядом(центр, радиус)) {
         net.minecraft.core.BlockPos твоё = net.minecraft.core.BlockPos.of(к);
         if (твоё.getX() >= x0 - д
            && твоё.getX() <= x1 + д
            && твоё.getY() >= y0 - д
            && твоё.getY() <= y1 + д
            && твоё.getZ() >= z0 - д
            && твоё.getZ() <= z1 + д) {
            net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(твоё);
            if (!s.isAir() && !s.is(net.minecraft.tags.BlockTags.SAPLINGS) && !факел(s)) {
               for (net.minecraft.core.Direction сторона : net.minecraft.core.Direction.values()) {
                  net.minecraft.core.BlockPos с = твоё.relative(сторона);
                  if (!отметки.есть(с) && живаяЛиства(мир.getBlockState(с)) && держится(мир, с, свои)) {
                     return твоё;
                  }
               }
            }
         }
      }

      return null;
   }

   private static boolean держится(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos лист, LongOpenHashSet свои) {
      LongOpenHashSet видел = new LongOpenHashSet();
      ArrayDeque<net.minecraft.core.BlockPos> очередь = new ArrayDeque<>();
      ArrayDeque<Integer> шаги = new ArrayDeque<>();
      видел.add(лист.asLong());
      очередь.add(лист);
      шаги.add(0);

      while (!очередь.isEmpty()) {
         net.minecraft.core.BlockPos б = очередь.poll();
         int шаг = шаги.poll();

         for (net.minecraft.core.Direction сторона : net.minecraft.core.Direction.values()) {
            net.minecraft.core.BlockPos с = б.relative(сторона);
            if (свои.contains(с.asLong())) {
               return true;
            }

            if (шаг + 1 < 6 && видел.add(с.asLong()) && мир.isLoaded(с) && мир.getBlockState(с).getBlock() instanceof net.minecraft.world.level.block.LeavesBlock) {
               очередь.add(с);
               шаги.add(шаг + 1);
            }
         }
      }

      return false;
   }

   private static Trees.Дерево отказ(StringBuilder почему, String что) {
      if (почему != null) {
         почему.setLength(0);
         почему.append(что);
      }

      return null;
   }

   private static boolean вПостройке(net.minecraft.server.level.ServerLevel мир, List<net.minecraft.core.BlockPos> брёвна) {
      for (net.minecraft.core.BlockPos б : брёвна) {
         if (Structures.естьЧасть(мир, б)) {
            return true;
         }
      }

      return false;
   }

   private static boolean касаетсяПостройки(net.minecraft.server.level.ServerLevel мир, List<net.minecraft.core.BlockPos> брёвна) {
      for (net.minecraft.core.BlockPos б : брёвна) {
         for (net.minecraft.core.Direction к : net.minecraft.core.Direction.values()) {
            if (стройка(мир.getBlockState(б.relative(к)))) {
               return true;
            }
         }
      }

      return false;
   }

   static boolean стройка(net.minecraft.world.level.block.state.BlockState s) {
      return !s.isAir()
         && !s.is(net.minecraft.tags.BlockTags.LOGS)
         && !s.is(net.minecraft.tags.BlockTags.LEAVES)
         && !s.canBeReplaced()
         && !s.is(net.minecraft.tags.BlockTags.DIRT)
         && !s.is(net.minecraft.tags.BlockTags.SAND)
         && !s.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
         && !s.is(net.minecraft.tags.BlockTags.SAPLINGS)
         && !s.is(net.minecraft.tags.BlockTags.FLOWERS)
         && !s.is(net.minecraft.tags.BlockTags.CROPS)
         && s.getFluidState().isEmpty()
         && !s.is(net.minecraft.world.level.block.Blocks.GRAVEL)
         && !s.is(net.minecraft.world.level.block.Blocks.FARMLAND)
         && !s.is(net.minecraft.world.level.block.Blocks.DIRT_PATH)
         && !s.is(net.minecraft.world.level.block.Blocks.SNOW_BLOCK)
         && !s.is(net.minecraft.world.level.block.Blocks.ICE)
         && !s.is(net.minecraft.world.level.block.Blocks.VINE)
         && !s.is(net.minecraft.world.level.block.Blocks.COCOA)
         && !s.is(net.minecraft.world.level.block.Blocks.BEE_NEST);
   }

   static boolean факел(net.minecraft.world.level.block.state.BlockState s) {
      return s.is(net.minecraft.world.level.block.Blocks.TORCH)
         || s.is(net.minecraft.world.level.block.Blocks.WALL_TORCH)
         || s.is(net.minecraft.world.level.block.Blocks.SOUL_TORCH)
         || s.is(net.minecraft.world.level.block.Blocks.SOUL_WALL_TORCH);
   }

   private static boolean улейРядом(net.minecraft.server.level.ServerLevel мир, List<net.minecraft.core.BlockPos> брёвна) {
      net.minecraft.core.BlockPos низ = брёвна.get(0);
      net.minecraft.core.BlockPos верх = брёвна.get(брёвна.size() - 1);
      int x0 = Integer.MAX_VALUE;
      int x1 = Integer.MIN_VALUE;
      int z0 = Integer.MAX_VALUE;
      int z1 = Integer.MIN_VALUE;

      for (net.minecraft.core.BlockPos б : брёвна) {
         x0 = Math.min(x0, б.getX());
         x1 = Math.max(x1, б.getX());
         z0 = Math.min(z0, б.getZ());
         z1 = Math.max(z1, б.getZ());
      }

      for (net.minecraft.core.BlockPos с : net.minecraft.core.BlockPos.betweenClosed(x0 - 4 - 2, низ.getY() - 1, z0 - 4 - 2, x1 + 4 + 2, верх.getY() + 4, z1 + 4 + 2)) {
         if (мир.isLoaded(с) && мир.getBlockState(с).is(net.minecraft.tags.BlockTags.BEEHIVES)) {
            return true;
         }
      }

      return false;
   }

   public record Дерево(net.minecraft.core.BlockPos низ, net.minecraft.world.level.block.Block порода, List<net.minecraft.core.BlockPos> брёвна, boolean гигант, boolean твоё) {
      public int осталось(net.minecraft.server.level.ServerLevel мир) {
         int n = 0;

         for (net.minecraft.core.BlockPos б : this.брёвна) {
            if (мир.getBlockState(б).is(this.порода)) {
               n++;
            }
         }

         return n;
      }

      public net.minecraft.world.phys.AABB рамка() {
         net.minecraft.world.phys.AABB р = new net.minecraft.world.phys.AABB(this.низ);

         for (net.minecraft.core.BlockPos б : this.брёвна) {
            р = р.minmax(new net.minecraft.world.phys.AABB(б));
         }

         return р.inflate(4.0, 3.0, 4.0);
      }
   }

   public static final class Поиск {
      static final int ЗА_ТИК = 12;
      private final net.minecraft.core.BlockPos центр;
      private final int радиус;
      private final List<net.minecraft.world.level.ChunkPos> куски = new ArrayList<>();
      private int следующий;
      private final LongOpenHashSet стволы = new LongOpenHashSet();
      private final List<Trees.Дерево> найдено = new ArrayList<>();
      private final Map<String, Integer> негодные = new TreeMap<>();

      public Поиск(net.minecraft.core.BlockPos центр, int радиус) {
         this.центр = центр.immutable();
         this.радиус = радиус;
         int к = (радиус >> 4) + 1;
         net.minecraft.world.level.ChunkPos середина = net.minecraft.world.level.ChunkPos.containing(центр);

         for (int dx = -к; dx <= к; dx++) {
            for (int dz = -к; dz <= к; dz++) {
               this.куски.add(new net.minecraft.world.level.ChunkPos(середина.x() + dx, середина.z() + dz));
            }
         }

         this.куски.sort(Comparator.comparingDouble(ч -> Math.hypot(ч.getMiddleBlockX() - центр.getX(), ч.getMiddleBlockZ() - центр.getZ())));
      }

      public boolean шаг(net.minecraft.server.level.ServerLevel мир) {
         for (int n = 0; n < 12 && this.следующий < this.куски.size(); n++) {
            this.кусок(мир, this.куски.get(this.следующий++));
         }

         return this.готов();
      }

      public boolean готов() {
         return this.следующий >= this.куски.size();
      }

      public List<Trees.Дерево> найдено() {
         return this.найдено;
      }

      public String негодные() {
         return this.негодные.toString();
      }

      private void кусок(net.minecraft.server.level.ServerLevel мир, net.minecraft.world.level.ChunkPos ч) {
         net.minecraft.world.level.chunk.LevelChunk кусок = мир.getChunkSource().getChunkNow(ч.x(), ч.z());
         if (кусок != null) {
            net.minecraft.world.level.chunk.LevelChunkSection[] секции = кусок.getSections();

            for (int i = 0; i < секции.length; i++) {
               net.minecraft.world.level.chunk.LevelChunkSection секция = секции[i];
               if (секция != null && !секция.hasOnlyAir() && секция.maybeHas(Trees::бревно)) {
                  int y0 = net.minecraft.core.SectionPos.sectionToBlockCoord(кусок.getSectionYFromSectionIndex(i));

                  for (int y = 0; y < 16; y++) {
                     for (int z = 0; z < 16; z++) {
                        for (int x = 0; x < 16; x++) {
                           net.minecraft.world.level.block.state.BlockState s = секция.getBlockState(x, y, z);
                           if (Trees.бревно(s)) {
                              net.minecraft.core.BlockPos где = new net.minecraft.core.BlockPos(ч.getMinBlockX() + x, y0 + y, ч.getMinBlockZ() + z);
                              if (!(Math.hypot(где.getX() - this.центр.getX(), где.getZ() - this.центр.getZ()) > this.радиус)
                                 && !мир.getBlockState(где.below()).is(s.getBlock())) {
                                 this.ствол(мир, где);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      private void ствол(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
         if (!this.стволы.contains(где.asLong())) {
            StringBuilder почему = new StringBuilder();
            Trees.Дерево д = Trees.разглядеть(мир, где, почему);
            if (д == null) {
               this.стволы.add(где.asLong());
               this.негодные.merge(почему.toString().replaceAll(":.*$", ""), 1, Integer::sum);
            } else {
               for (net.minecraft.core.BlockPos б : д.брёвна()) {
                  if (!мир.getBlockState(б.below()).is(д.порода())) {
                     this.стволы.add(б.asLong());
                  }
               }

               this.найдено.add(д);
            }
         }
      }
   }
}
