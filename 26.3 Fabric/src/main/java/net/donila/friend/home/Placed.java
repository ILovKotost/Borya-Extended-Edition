package net.donila.friend.home;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;

import net.minecraft.core.HolderLookup.Provider;

public final class Placed extends net.donila.friend.port.LegacyState {
   private static final String ИМЯ = "mcfriend_placed";
   public static final net.donila.friend.port.LegacyState.Factory<Placed> FACTORY = new net.donila.friend.port.LegacyState.Factory<>(Placed::new, Placed::load, null);
   private static final int ПРЕДЕЛ = 16384;
   private final Long2ObjectOpenHashMap<LongOpenHashSet> куски = new Long2ObjectOpenHashMap();
   private static int ставит;
   private final LongOpenHashSet выросло = new LongOpenHashSet();
   private long саженецУбран = Long.MIN_VALUE;
   private long саженецКогда = -1L;
   private final LongArrayList свежиеГде = new LongArrayList();
   private final LongArrayList свежиеКогда = new LongArrayList();
   public static final long ПОМНИТ_СВЕЖЕЕ = 6000L;

   public static void ставитНачал() {
      ставит++;
   }

   public static void ставитКончил() {
      if (ставит > 0) {
         ставит--;
      }
   }

   public static void сброс() {
      ставит = 0;
   }

   public static Placed of(net.minecraft.server.level.ServerLevel level) {
      return (Placed)level.getDataStorage().computeIfAbsent(FACTORY.type("mcfriend_placed"));
   }

   public static void сменился(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState было, net.minecraft.world.level.block.state.BlockState стало) {
      if (было.getBlock() != стало.getBlock()) {
         Placed отметки = of(level);
         if (ставит > 0 && !стало.isAir() && !(стало.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock)) {
            отметки.отметить(pos);
            отметки.запомнить(pos, level.getGameTime());
         } else {
            if (стало.is(net.minecraft.tags.BlockTags.LOGS)
               && отметки.саженецУбран == pos.asLong()
               && отметки.саженецКогда == level.getGameTime()
               && отметки.выросло.add(pos.asLong())) {
               отметки.setDirty();
            }

            if (!отметки.выросло.isEmpty() && !стало.is(net.minecraft.tags.BlockTags.LOGS) && отметки.выросло.remove(pos.asLong())) {
               отметки.setDirty();
            }

            if (отметки.есть(pos)) {
               if (было.is(net.minecraft.tags.BlockTags.SAPLINGS) && стало.isAir()) {
                  отметки.саженецУбран = pos.asLong();
                  отметки.саженецКогда = level.getGameTime();
               }

               if (было.is(net.minecraft.tags.BlockTags.SAPLINGS) && стало.is(net.minecraft.tags.BlockTags.LOGS) && отметки.выросло.add(pos.asLong())) {
                  отметки.setDirty();
               }

               if (стало.isAir()
                  || стало.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock
                  || было.getCollisionShape(level, pos).isEmpty()
                  || стало.getCollisionShape(level, pos).isEmpty()) {
                  отметки.снять(pos);
               }
            }
         }
      }
   }

   public boolean есть(net.minecraft.core.BlockPos pos) {
      LongOpenHashSet клетки = (LongOpenHashSet)this.куски.get(net.minecraft.world.level.ChunkPos.pack(pos.getX() >> 4, pos.getZ() >> 4));
      return клетки != null && клетки.contains(pos.asLong());
   }

   public boolean выросло(net.minecraft.core.BlockPos pos) {
      return this.выросло.contains(pos.asLong());
   }

   void запомнить(net.minecraft.core.BlockPos pos, long когда) {
      this.свежиеГде.add(pos.asLong());
      this.свежиеКогда.add(когда);
      int старых = 0;

      while (старых < this.свежиеКогда.size() && когда - this.свежиеКогда.getLong(старых) > 6000L) {
         старых++;
      }

      if (старых > 0) {
         this.свежиеГде.removeElements(0, старых);
         this.свежиеКогда.removeElements(0, старых);
      }
   }

   public List<net.minecraft.core.BlockPos> свежие(net.minecraft.core.BlockPos центр, int радиус, long сЧего) {
      List<net.minecraft.core.BlockPos> найдено = new ArrayList<>();

      for (int i = 0; i < this.свежиеГде.size(); i++) {
         if (this.свежиеКогда.getLong(i) >= сЧего) {
            net.minecraft.core.BlockPos p = net.minecraft.core.BlockPos.of(this.свежиеГде.getLong(i));
            if (Math.abs(p.getX() - центр.getX()) <= радиус
               && Math.abs(p.getY() - центр.getY()) <= радиус
               && Math.abs(p.getZ() - центр.getZ()) <= радиус) {
               найдено.add(p);
            }
         }
      }

      return найдено;
   }

   public boolean естьРядом(net.minecraft.core.BlockPos центр, int радиус) {
      for (int dx = -радиус; dx <= радиус; dx++) {
         for (int dz = -радиус; dz <= радиус; dz++) {
            int x = центр.getX() + dx;
            int z = центр.getZ() + dz;
            LongOpenHashSet клетки = (LongOpenHashSet)this.куски.get(net.minecraft.world.level.ChunkPos.pack(x >> 4, z >> 4));
            if (клетки != null) {
               for (int dy = -радиус; dy <= радиус; dy++) {
                  if (клетки.contains(net.minecraft.core.BlockPos.asLong(x, центр.getY() + dy, z))) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public void отметить(net.minecraft.core.BlockPos pos) {
      long кусок = net.minecraft.world.level.ChunkPos.pack(pos.getX() >> 4, pos.getZ() >> 4);
      if (((LongOpenHashSet)this.куски.computeIfAbsent(кусок, к -> new LongOpenHashSet())).add(pos.asLong())) {
         this.setDirty();
      }
   }

   public void снять(net.minecraft.core.BlockPos pos) {
      long кусок = net.minecraft.world.level.ChunkPos.pack(pos.getX() >> 4, pos.getZ() >> 4);
      LongOpenHashSet клетки = (LongOpenHashSet)this.куски.get(кусок);
      if (клетки != null && клетки.remove(pos.asLong())) {
         if (клетки.isEmpty()) {
            this.куски.remove(кусок);
         }

         this.setDirty();
      }
   }

   public long[] рядом(net.minecraft.core.BlockPos центр, int радиус) {
      LongArrayList найдено = new LongArrayList();
      int кx0 = центр.getX() - радиус >> 4;
      int кx1 = центр.getX() + радиус >> 4;
      int кz0 = центр.getZ() - радиус >> 4;
      int кz1 = центр.getZ() + радиус >> 4;

      for (int кx = кx0; кx <= кx1; кx++) {
         for (int кz = кz0; кz <= кz1; кz++) {
            LongOpenHashSet клетки = (LongOpenHashSet)this.куски.get(net.minecraft.world.level.ChunkPos.pack(кx, кz));
            if (клетки != null) {
               LongIterator var11 = клетки.iterator();

               while (var11.hasNext()) {
                  long к = (Long)var11.next();
                  if (Math.abs(net.minecraft.core.BlockPos.getX(к) - центр.getX()) <= радиус
                     && Math.abs(net.minecraft.core.BlockPos.getY(к) - центр.getY()) <= радиус
                     && Math.abs(net.minecraft.core.BlockPos.getZ(к) - центр.getZ()) <= радиус) {
                     найдено.add(к);
                     if (найдено.size() >= 16384) {
                        return найдено.toLongArray();
                     }
                  }
               }
            }
         }
      }

      return найдено.toLongArray();
   }

   public net.minecraft.nbt.CompoundTag method_75(net.minecraft.nbt.CompoundTag tag) {
      net.minecraft.nbt.ListTag список = new net.minecraft.nbt.ListTag();
      ObjectIterator var4 = this.куски.values().iterator();

      while (var4.hasNext()) {
         LongOpenHashSet клетки = (LongOpenHashSet)var4.next();
         список.add(new net.minecraft.nbt.LongArrayTag(клетки.toLongArray()));
      }

      tag.put("cells", список);
      tag.put("grown", new net.minecraft.nbt.LongArrayTag(this.выросло.toLongArray()));
      return tag;
   }

   public static Placed load(net.minecraft.nbt.CompoundTag tag) {
      Placed отметки = new Placed();
      net.minecraft.nbt.ListTag список = tag.getListOrEmpty("cells");

      for (int i = 0; i < список.size(); i++) {
         for (long к : ((net.minecraft.nbt.LongArrayTag)список.get(i)).getAsLongArray()) {
            отметки.отметить(net.minecraft.core.BlockPos.of(к));
         }
      }

      for (long к : tag.getLongArray("grown").orElse(new long[0])) {
         отметки.выросло.add(к);
      }

      return отметки;
   }
}
