package net.donila.friend.okno;

import io.netty.buffer.Unpooled;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2540;
import net.minecraft.class_2680;
import net.minecraft.class_2804;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_3218;
import net.minecraft.class_3532;
import net.minecraft.class_3562;
import net.minecraft.class_4076;
import net.minecraft.class_5321;
import net.minecraft.class_2338.class_2339;

public final class МирВокругБори {
   public static final int ВОКРУГ = 2;
   public static final int ВВЕРХ_ВНИЗ = 1;
   static final int ПРЕДЕЛ = 700000;
   static final long ЗАЛИВАТЬ_РАЗ_В = 20L;
   static final Map<Integer, МирВокругБори.Видно> ВИДНО = new HashMap<>();
   static final int ДОЛИТЬ_ДО = 32768;

   private МирВокругБори() {
   }

   public static boolean видноБоре(BoryaEntity боря, double x, double y, double z) {
      МирВокругБори.Видно в = ВИДНО.get(боря.method_5628());
      return в == null || в.виден(class_3532.method_15357(x), class_3532.method_15357(y), class_3532.method_15357(z), false);
   }

   static boolean открыт(class_3218 мир, class_2680 что, class_2338 где) {
      return что.method_26215() || !что.method_26227().method_15769() || !что.method_26216();
   }

   static МирВокругБори.Видно залить(class_3218 мир, BoryaEntity боря, int sx, int sy, int sz) {
      int x0 = sx - 2 << 4;
      int y0 = sy - 1 << 4;
      int z0 = sz - 2 << 4;
      МирВокругБори.Видно в = new МирВокругБори.Видно(x0, y0, z0, 80, 48);
      class_2826[] секции = new class_2826[75];

      for (int dx = 0; dx <= 4; dx++) {
         for (int dz = 0; dz <= 4; dz++) {
            class_2818 чанк = мир.method_14178().method_21730(sx - 2 + dx, sz - 2 + dz);

            for (int dy = 0; dy <= 2; dy++) {
               int y = sy - 1 + dy;
               if (чанк != null && y >= мир.method_32891() && y < мир.method_31597()) {
                  секции[(dx * 3 + dy) * 5 + dz] = чанк.method_38259(чанк.method_31603(y));
               }
            }
         }
      }

      int[] очередь = new int[в.шир * в.выс * в.шир];
      int голова = 0;
      int хвост = 0;
      class_2339 p = new class_2339();

      for (class_2338 с : List.of(боря.method_24515(), class_2338.method_49638(боря.method_33571()))) {
         int i = в.где(с.method_10263(), с.method_10264(), с.method_10260());
         if (i >= 0 && !в.залито.get(i)) {
            в.залито.set(i);
            очередь[хвост++] = i;
         }
      }

      int[][] стороны = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

      while (голова < хвост) {
         int i = очередь[голова++];
         int dz = i % в.шир;
         int dyx = i / в.шир % в.выс;
         int dx = i / (в.шир * в.выс);

         for (int[] ст : стороны) {
            int nx = dx + ст[0];
            int ny = dyx + ст[1];
            int nz = dz + ст[2];
            if (nx >= 0 && ny >= 0 && nz >= 0 && nx < в.шир && ny < в.выс && nz < в.шир) {
               int j = (nx * в.выс + ny) * в.шир + nz;
               if (!в.залито.get(j)) {
                  class_2826 секция = секции[((nx >> 4) * 3 + (ny >> 4)) * 5 + (nz >> 4)];
                  if (секция != null) {
                     class_2680 что = секция.method_12254(nx & 15, ny & 15, nz & 15);
                     if (открыт(мир, что, p.method_10103(x0 + nx, y0 + ny, z0 + nz))) {
                        в.залито.set(j);
                        очередь[хвост++] = j;
                     }
                  }
               }
            }
         }
      }

      return в;
   }

   static boolean долить(class_3218 мир, МирВокругБори.Видно в, class_4076 sp) {
      class_2339 p = new class_2339();
      class_2339 q = new class_2339();
      ArrayDeque<int[]> очередь = new ArrayDeque<>();
      int долито = 0;

      for (int y = 0; y < 16; y++) {
         for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
               int bx = sp.method_19527() + x;
               int by = sp.method_19528() + y;
               int bz = sp.method_19529() + z;
               int i = в.где(bx, by, bz);
               if (i >= 0 && !в.залито.get(i) && уЗалитого(в, bx, by, bz)) {
                  class_2680 что = состояние(мир, q, bx, by, bz);
                  if (что != null && открыт(мир, что, p.method_10103(bx, by, bz))) {
                     в.залито.set(i);
                     очередь.add(new int[]{bx, by, bz});
                     долито++;
                  }
               }
            }
         }
      }

      int[][] стороны = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

      while (!очередь.isEmpty() && долито < 32768) {
         int[] к = очередь.poll();

         for (int[] ст : стороны) {
            int nx = к[0] + ст[0];
            int ny = к[1] + ст[1];
            int nz = к[2] + ст[2];
            int j = в.где(nx, ny, nz);
            if (j >= 0 && !в.залито.get(j)) {
               class_2680 что = состояние(мир, q, nx, ny, nz);
               if (что != null && открыт(мир, что, p.method_10103(nx, ny, nz))) {
                  в.залито.set(j);
                  очередь.add(new int[]{nx, ny, nz});
                  долито++;
               }
            }
         }
      }

      return долито > 0;
   }

   private static boolean уЗалитого(МирВокругБори.Видно в, int x, int y, int z) {
      return в.залит(x + 1, y, z) || в.залит(x - 1, y, z) || в.залит(x, y + 1, z) || в.залит(x, y - 1, z) || в.залит(x, y, z + 1) || в.залит(x, y, z - 1);
   }

   private static class_2680 состояние(class_3218 мир, class_2339 q, int x, int y, int z) {
      if (y >= мир.method_31607() && y < мир.method_31600()) {
         class_2818 чанк = мир.method_14178().method_21730(x >> 4, z >> 4);
         return чанк == null ? null : чанк.method_8320(q.method_10103(x, y, z));
      } else {
         return null;
      }
   }

   static class_2826 скрыть(class_3218 мир, class_2826 было, class_4076 sp, МирВокругБори.Видно в) {
      class_2826 стало = null;
      class_2339 p = new class_2339();
      class_2680 камень = class_2246.field_10340.method_9564();
      class_2680 сланец = class_2246.field_28888.method_9564();

      for (int y = 0; y < 16; y++) {
         int by = sp.method_19528() + y;
         class_2680 вместо = by < 0 ? сланец : камень;

         for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
               class_2680 что = было.method_12254(x, y, z);
               int bx = sp.method_19527() + x;
               int bz = sp.method_19529() + z;
               if (что != вместо && !в.виден(bx, by, bz, открыт(мир, что, p.method_10103(bx, by, bz)))) {
                  if (стало == null) {
                     стало = new class_2826(своя(было.method_12265()), было.method_38294());
                  }

                  стало.method_12256(x, y, z, вместо, false);
               }
            }
         }
      }

      if (стало == null) {
         return было;
      } else {
         стало.method_12253();
         return стало;
      }
   }

   private static class_2841<class_2680> своя(class_2841<class_2680> было) {
      class_2540 buf = new class_2540(Unpooled.buffer(было.method_12327()));
      было.method_12325(buf);
      class_2841<class_2680> стало = было.method_44350();
      стало.method_12326(buf);
      return стало;
   }

   public static ОкноБориМир что(МирВокругБори.Послано было, BoryaEntity боря) {
      if (!(боря.method_73183() instanceof class_3218 мир)) {
         return null;
      } else {
         if (было.боря != боря.method_5628() || было.мир != мир.method_27983()) {
            было.куски.clear();
            было.боря = боря.method_5628();
            было.мир = мир.method_27983();
         }

         int sx = class_4076.method_18675(боря.method_31477());
         int sy = class_4076.method_18675(боря.method_31478());
         int sz = class_4076.method_18675(боря.method_31479());
         long сейчас = мир.method_75260();
         long стоит = боря.method_24515().method_10063();
         boolean залил = было.видно == null || было.видноГде != стоит || сейчас - было.видноВ >= 20L || сейчас < было.видноВ;
         if (залил) {
            было.видно = залить(мир, боря, sx, sy, sz);
            было.видноГде = стоит;
            было.видноВ = сейчас;
            было.видноНомер++;
            ВИДНО.put(боря.method_5628(), было.видно);
         }

         Map<Long, ОкноБориМир.Кусок> сырые = new HashMap<>();
         boolean долил = false;

         for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
               class_2818 чанк = мир.method_14178().method_21730(sx + dx, sz + dz);
               if (чанк != null) {
                  for (int dy = -1; dy <= 1; dy++) {
                     int y = sy + dy;
                     if (y >= мир.method_32891() && y < мир.method_31597()) {
                        long где = class_4076.method_18685(sx + dx, y, sz + dz);
                        ОкноБориМир.Кусок как = снять(мир, где, чанк.method_38259(чанк.method_31603(y)));
                        сырые.put(где, как);
                        МирВокругБори.Снимок прежний = было.снимки.get(где);
                        if (!залил && было.видно != null && прежний != null && прежний.сырой() != отпечаток(как)) {
                           долил |= долить(мир, было.видно, class_4076.method_18677(где));
                        }
                     }
                  }
               }
            }
         }

         if (долил) {
            было.видноНомер++;
         }

         Set<Long> нужны = new HashSet<>();
         List<ОкноБориМир.Кусок> куски = new ArrayList<>();
         int размер = 0;

         for (int dx = -2; dx <= 2; dx++) {
            for (int dzx = -2; dzx <= 2; dzx++) {
               class_2818 чанк = мир.method_14178().method_21730(sx + dx, sz + dzx);
               if (чанк != null) {
                  for (int dyx = -1; dyx <= 1; dyx++) {
                     int y = sy + dyx;
                     if (y >= мир.method_32891() && y < мир.method_31597()) {
                        long где = class_4076.method_18685(sx + dx, y, sz + dzx);
                        нужны.add(где);
                        ОкноБориМир.Кусок к = снятьДляОкна(мир, чанк, где, было, сырые.get(где));
                        int отпечаток = отпечаток(к);
                        Integer прежний = было.куски.get(где);
                        if (прежний == null || прежний != отпечаток) {
                           int вес = к.блоки().length + к.небо().length + к.свет().length + 16;
                           if (куски.isEmpty() || размер + вес <= 700000) {
                              куски.add(к);
                              размер += вес;
                              было.куски.put(где, отпечаток);
                           }
                        }
                     }
                  }
               }
            }
         }

         long[] убрать = было.куски.keySet().stream().filter(гдеx -> !нужны.contains(гдеx)).mapToLong(Long::longValue).toArray();

         for (long где : убрать) {
            было.куски.remove(где);
            было.снимки.remove(где);
         }

         return куски.isEmpty() && убрать.length == 0 ? null : new ОкноБориМир(боря.method_5628(), куски, убрать);
      }
   }

   static ОкноБориМир.Кусок снятьДляОкна(class_3218 мир, class_2818 чанк, long где, МирВокругБори.Послано было) {
      return снятьДляОкна(мир, чанк, где, было, null);
   }

   static ОкноБориМир.Кусок снятьДляОкна(class_3218 мир, class_2818 чанк, long где, МирВокругБори.Послано было, ОкноБориМир.Кусок уже) {
      class_2826 секция = чанк.method_38259(чанк.method_31603(class_4076.method_18689(где)));
      ОкноБориМир.Кусок как = уже != null ? уже : снять(мир, где, секция);
      int сырой = отпечаток(как);
      МирВокругБори.Снимок прежний = было.снимки.get(где);
      if (прежний != null && прежний.сырой() == сырой && прежний.заливка() == было.видноНомер) {
         return прежний.кусок();
      } else {
         class_2826 скрытый = было.видно == null ? секция : скрыть(мир, секция, class_4076.method_18677(где), было.видно);
         ОкноБориМир.Кусок вОкно = скрытый == секция ? как : снять(мир, где, скрытый);
         было.снимки.put(где, new МирВокругБори.Снимок(сырой, было.видноНомер, вОкно));
         return вОкно;
      }
   }

   public static ОкноБориМир.Кусок снять(class_3218 мир, class_2818 чанк, long где) {
      return снять(мир, где, чанк.method_38259(чанк.method_31603(class_4076.method_18689(где))));
   }

   static ОкноБориМир.Кусок снять(class_3218 мир, long где, class_2826 секция) {
      class_2540 buf = new class_2540(Unpooled.buffer(секция.method_12260()));
      секция.method_12257(buf);
      byte[] блоки = new byte[buf.readableBytes()];
      buf.method_52979(блоки);
      class_4076 sp = class_4076.method_18677(где);
      return new ОкноБориМир.Кусок(где, блоки, свет(мир, class_1944.field_9284, sp), свет(мир, class_1944.field_9282, sp));
   }

   static byte[] свет(class_3218 мир, class_1944 слой, class_4076 sp) {
      class_3562 слушатель = мир.method_22336().method_15562(слой);
      class_2804 данные = слушатель.method_15544(sp);
      byte[] байты;
      if (данные != null) {
         if (данные.method_51380()) {
            return new byte[]{(byte)данные.method_12139(0, 0, 0)};
         }

         байты = данные.method_12144().method_12137();
      } else {
         if (слой == class_1944.field_9282) {
            return new byte[]{0};
         }

         байты = new byte[2048];
         class_2339 p = new class_2339();

         for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
               int v = слушатель.method_15543(p.method_10103(sp.method_19527() + x, sp.method_19528(), sp.method_19529() + z));

               for (int y = 0; y < 16; y++) {
                  положить(байты, x, y, z, v);
               }
            }
         }
      }

      byte первый = байты[0];
      if ((первый & 15) == (первый >> 4 & 15)) {
         for (byte b : байты) {
            if (b != первый) {
               return байты;
            }
         }

         return new byte[]{(byte)(первый & 15)};
      } else {
         return байты;
      }
   }

   static void положить(byte[] байты, int x, int y, int z, int v) {
      int i = y << 8 | z << 4 | x;
      int сдвиг = (i & 1) << 2;
      байты[i >> 1] = (byte)(байты[i >> 1] & ~(15 << сдвиг) | (v & 15) << сдвиг);
   }

   static int отпечаток(ОкноБориМир.Кусок к) {
      return (Arrays.hashCode(к.блоки()) * 31 + Arrays.hashCode(к.небо())) * 31 + Arrays.hashCode(к.свет());
   }

   static final class Видно {
      final int x0;
      final int y0;
      final int z0;
      final int шир;
      final int выс;
      final BitSet залито;

      Видно(int x0, int y0, int z0, int шир, int выс) {
         this.x0 = x0;
         this.y0 = y0;
         this.z0 = z0;
         this.шир = шир;
         this.выс = выс;
         this.залито = new BitSet(шир * выс * шир);
      }

      int где(int x, int y, int z) {
         int dx = x - this.x0;
         int dy = y - this.y0;
         int dz = z - this.z0;
         return dx >= 0 && dy >= 0 && dz >= 0 && dx < this.шир && dy < this.выс && dz < this.шир ? (dx * this.выс + dy) * this.шир + dz : -1;
      }

      boolean залит(int x, int y, int z) {
         int i = this.где(x, y, z);
         return i >= 0 && this.залито.get(i);
      }

      boolean виден(int x, int y, int z, boolean открыт) {
         return this.залит(x, y, z)
            ? true
            : !открыт
               && (
                  this.залит(x + 1, y, z)
                     || this.залит(x - 1, y, z)
                     || this.залит(x, y + 1, z)
                     || this.залит(x, y - 1, z)
                     || this.залит(x, y, z + 1)
                     || this.залит(x, y, z - 1)
               );
      }
   }

   public static final class Послано {
      int боря = -1;
      class_5321<class_1937> мир;
      final Map<Long, Integer> куски = new HashMap<>();
      МирВокругБори.Видно видно;
      long видноГде = Long.MIN_VALUE;
      long видноВ = Long.MIN_VALUE;
      int видноНомер;
      final Map<Long, МирВокругБори.Снимок> снимки = new HashMap<>();
   }

   record Снимок(int сырой, int заливка, ОкноБориМир.Кусок кусок) {
   }
}
