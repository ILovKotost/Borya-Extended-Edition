package net.donila.friend.home;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_18;
import net.minecraft.class_1923;
import net.minecraft.class_2338;
import net.minecraft.class_2404;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2501;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3481;

import net.minecraft.class_7225.class_7874;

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

   public static Placed of(class_3218 level) {
      return (Placed)level.method_17983().method_17924(FACTORY.type("mcfriend_placed"));
   }

   public static void сменился(class_3218 level, class_2338 pos, class_2680 было, class_2680 стало) {
      if (было.method_26204() != стало.method_26204()) {
         Placed отметки = of(level);
         if (ставит > 0 && !стало.method_26215() && !(стало.method_26204() instanceof class_2404)) {
            отметки.отметить(pos);
            отметки.запомнить(pos, level.method_75260());
         } else {
            if (стало.method_26164(class_3481.field_15475)
               && отметки.саженецУбран == pos.method_10063()
               && отметки.саженецКогда == level.method_75260()
               && отметки.выросло.add(pos.method_10063())) {
               отметки.method_80();
            }

            if (!отметки.выросло.isEmpty() && !стало.method_26164(class_3481.field_15475) && отметки.выросло.remove(pos.method_10063())) {
               отметки.method_80();
            }

            if (отметки.есть(pos)) {
               if (было.method_26164(class_3481.field_15462) && стало.method_26215()) {
                  отметки.саженецУбран = pos.method_10063();
                  отметки.саженецКогда = level.method_75260();
               }

               if (было.method_26164(class_3481.field_15462) && стало.method_26164(class_3481.field_15475) && отметки.выросло.add(pos.method_10063())) {
                  отметки.method_80();
               }

               if (стало.method_26215()
                  || стало.method_26204() instanceof class_2404
                  || было.method_26220(level, pos).method_1110()
                  || стало.method_26220(level, pos).method_1110()) {
                  отметки.снять(pos);
               }
            }
         }
      }
   }

   public boolean есть(class_2338 pos) {
      LongOpenHashSet клетки = (LongOpenHashSet)this.куски.get(class_1923.method_8331(pos.method_10263() >> 4, pos.method_10260() >> 4));
      return клетки != null && клетки.contains(pos.method_10063());
   }

   public boolean выросло(class_2338 pos) {
      return this.выросло.contains(pos.method_10063());
   }

   void запомнить(class_2338 pos, long когда) {
      this.свежиеГде.add(pos.method_10063());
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

   public List<class_2338> свежие(class_2338 центр, int радиус, long сЧего) {
      List<class_2338> найдено = new ArrayList<>();

      for (int i = 0; i < this.свежиеГде.size(); i++) {
         if (this.свежиеКогда.getLong(i) >= сЧего) {
            class_2338 p = class_2338.method_10092(this.свежиеГде.getLong(i));
            if (Math.abs(p.method_10263() - центр.method_10263()) <= радиус
               && Math.abs(p.method_10264() - центр.method_10264()) <= радиус
               && Math.abs(p.method_10260() - центр.method_10260()) <= радиус) {
               найдено.add(p);
            }
         }
      }

      return найдено;
   }

   public boolean естьРядом(class_2338 центр, int радиус) {
      for (int dx = -радиус; dx <= радиус; dx++) {
         for (int dz = -радиус; dz <= радиус; dz++) {
            int x = центр.method_10263() + dx;
            int z = центр.method_10260() + dz;
            LongOpenHashSet клетки = (LongOpenHashSet)this.куски.get(class_1923.method_8331(x >> 4, z >> 4));
            if (клетки != null) {
               for (int dy = -радиус; dy <= радиус; dy++) {
                  if (клетки.contains(class_2338.method_10064(x, центр.method_10264() + dy, z))) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public void отметить(class_2338 pos) {
      long кусок = class_1923.method_8331(pos.method_10263() >> 4, pos.method_10260() >> 4);
      if (((LongOpenHashSet)this.куски.computeIfAbsent(кусок, к -> new LongOpenHashSet())).add(pos.method_10063())) {
         this.method_80();
      }
   }

   public void снять(class_2338 pos) {
      long кусок = class_1923.method_8331(pos.method_10263() >> 4, pos.method_10260() >> 4);
      LongOpenHashSet клетки = (LongOpenHashSet)this.куски.get(кусок);
      if (клетки != null && клетки.remove(pos.method_10063())) {
         if (клетки.isEmpty()) {
            this.куски.remove(кусок);
         }

         this.method_80();
      }
   }

   public long[] рядом(class_2338 центр, int радиус) {
      LongArrayList найдено = new LongArrayList();
      int кx0 = центр.method_10263() - радиус >> 4;
      int кx1 = центр.method_10263() + радиус >> 4;
      int кz0 = центр.method_10260() - радиус >> 4;
      int кz1 = центр.method_10260() + радиус >> 4;

      for (int кx = кx0; кx <= кx1; кx++) {
         for (int кz = кz0; кz <= кz1; кz++) {
            LongOpenHashSet клетки = (LongOpenHashSet)this.куски.get(class_1923.method_8331(кx, кz));
            if (клетки != null) {
               LongIterator var11 = клетки.iterator();

               while (var11.hasNext()) {
                  long к = (Long)var11.next();
                  if (Math.abs(class_2338.method_10061(к) - центр.method_10263()) <= радиус
                     && Math.abs(class_2338.method_10071(к) - центр.method_10264()) <= радиус
                     && Math.abs(class_2338.method_10083(к) - центр.method_10260()) <= радиус) {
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

   public class_2487 method_75(class_2487 tag) {
      class_2499 список = new class_2499();
      ObjectIterator var4 = this.куски.values().iterator();

      while (var4.hasNext()) {
         LongOpenHashSet клетки = (LongOpenHashSet)var4.next();
         список.add(new class_2501(клетки.toLongArray()));
      }

      tag.method_10566("cells", список);
      tag.method_10566("grown", new class_2501(this.выросло.toLongArray()));
      return tag;
   }

   public static Placed load(class_2487 tag) {
      Placed отметки = new Placed();
      class_2499 список = tag.method_68569("cells");

      for (int i = 0; i < список.size(); i++) {
         for (long к : ((class_2501)список.method_10534(i)).method_10615()) {
            отметки.отметить(class_2338.method_10092(к));
         }
      }

      for (long к : tag.method_10565("grown").orElse(new long[0])) {
         отметки.выросло.add(к);
      }

      return отметки;
   }
}
