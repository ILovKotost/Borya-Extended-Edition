package net.donila.friend.home;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.class_18;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2495;
import net.minecraft.class_2499;
import net.minecraft.class_2501;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

import net.minecraft.class_7225.class_7874;
import net.minecraft.server.MinecraftServer;

public final class Presence extends net.donila.friend.port.LegacyState {
   private static final String ИМЯ = "mcfriend_presence";
   public static final net.donila.friend.port.LegacyState.Factory<Presence> FACTORY = new net.donila.friend.port.LegacyState.Factory<>(Presence::new, Presence::load, null);
   public static final long ПОЛУРАСПАД = 120000L;
   private static final int РЯДОМ = 6;
   private static final int КЛЕТКА = 2;
   private static final double ЗАБЫТО = 1.0;
   private final Map<UUID, Long2ObjectOpenHashMap<Presence.Копилка>> игроки = new HashMap<>();

   public static Presence of(class_3218 level) {
      return (Presence)level.method_17983().method_17924(FACTORY.type("mcfriend_presence"));
   }

   public static void тик(MinecraftServer server) {
      if (server.method_3780() % 20 == 0) {
         for (class_3222 игрок : server.method_3760().method_14571()) {
            if (!игрок.method_7325()) {
               class_3218 level = игрок.method_51469();
               class_2338 где = игрок.method_24515();
               if (Placed.of(level).естьРядом(где, 6)) {
                  of(level).побыть(игрок.method_5667(), где, level.method_23886() ? 2.0 : 1.0, level.method_75260());
               }
            }
         }

         if (server.method_3780() % 1200 == 0) {
            for (class_3218 level : server.method_3738()) {
               of(level).подмести(level.method_75260());
            }
         }
      }
   }

   private static long клетка(class_2338 где) {
      return class_2338.method_10064(где.method_10263() >> 2, где.method_10264() >> 2, где.method_10260() >> 2);
   }

   private static double тает(double секунд, long было, long сейчас) {
      return секунд * Math.pow(0.5, Math.max(0L, сейчас - было) / 120000.0);
   }

   public void побыть(UUID кто, class_2338 где, double секунд, long сейчас) {
      Presence.Копилка к = (Presence.Копилка)this.игроки
         .computeIfAbsent(кто, u -> new Long2ObjectOpenHashMap())
         .computeIfAbsent(клетка(где), ключ -> new Presence.Копилка());
      к.секунд = тает(к.секунд, к.тик, сейчас) + секунд;
      к.тик = сейчас;
      this.method_80();
   }

   public double сколько(UUID кто, Zones.Зона зона, int запас, long сейчас) {
      double сумма = 0.0;

      for (Entry<UUID, Long2ObjectOpenHashMap<Presence.Копилка>> игрок : this.игроки.entrySet()) {
         if (кто == null || кто.equals(игрок.getKey())) {
            ObjectIterator var10 = игрок.getValue().long2ObjectEntrySet().iterator();

            while (var10.hasNext()) {
               it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry<Presence.Копилка> е = (it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry<Presence.Копилка>)var10.next();
               long ключ = е.getLongKey();
               double cx = (class_2338.method_10061(ключ) << 2) + 2.0;
               double cy = (class_2338.method_10071(ключ) << 2) + 2.0;
               double cz = (class_2338.method_10083(ключ) << 2) + 2.0;
               if (!(cy < зона.низ() - запас) && !(cy > зона.верх() + запас) && HomeGuess.рядом(зона, cx, cz, запас)) {
                  сумма += тает(((Presence.Копилка)е.getValue()).секунд, ((Presence.Копилка)е.getValue()).тик, сейчас);
               }
            }
         }
      }

      return сумма;
   }

   public long последний(UUID кто, double x, double z, int низ, int верх, double радиус) {
      Long2ObjectOpenHashMap<Presence.Копилка> клетки = this.игроки.get(кто);
      long когда = Long.MIN_VALUE;
      if (клетки == null) {
         return когда;
      } else {
         ObjectIterator var13 = клетки.long2ObjectEntrySet().iterator();

         while (var13.hasNext()) {
            it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry<Presence.Копилка> е = (it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry<Presence.Копилка>)var13.next();
            long ключ = е.getLongKey();
            double cx = (class_2338.method_10061(ключ) << 2) + 2.0;
            double cy = (class_2338.method_10071(ключ) << 2) + 2.0;
            double cz = (class_2338.method_10083(ключ) << 2) + 2.0;
            if (cy >= низ - радиус && cy <= верх + радиус && Math.hypot(cx - x, cz - z) <= радиус) {
               когда = Math.max(когда, ((Presence.Копилка)е.getValue()).тик);
            }
         }

         return когда;
      }
   }

   public void подмести(long сейчас) {
      boolean было = false;

      for (Long2ObjectOpenHashMap<Presence.Копилка> клетки : this.игроки.values()) {
         было |= клетки.values().removeIf(к -> тает(к.секунд, к.тик, сейчас) < 1.0);
      }

      this.игроки.values().removeIf(Map::isEmpty);
      if (было) {
         this.method_80();
      }
   }

   public class_2487 method_75(class_2487 tag) {
      class_2499 список = new class_2499();

      for (Entry<UUID, Long2ObjectOpenHashMap<Presence.Копилка>> игрок : this.игроки.entrySet()) {
         int n = игрок.getValue().size();
         long[] ключи = new long[n];
         int[] секунды = new int[n];
         long[] тики = new long[n];
         int i = 0;

         for (ObjectIterator один = игрок.getValue().long2ObjectEntrySet().iterator(); один.hasNext(); i++) {
            it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry<Presence.Копилка> е = (it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry<Presence.Копилка>)один.next();
            ключи[i] = е.getLongKey();
            секунды[i] = Float.floatToIntBits((float)((Presence.Копилка)е.getValue()).секунд);
            тики[i] = ((Presence.Копилка)е.getValue()).тик;
         }

         class_2487 один = new class_2487();
         один.method_67494("player", net.minecraft.class_4844.field_40825, игрок.getKey());
         один.method_10566("cells", new class_2501(ключи));
         один.method_10566("seconds", new class_2495(секунды));
         один.method_10566("ticks", new class_2501(тики));
         список.add(один);
      }

      tag.method_10566("players", список);
      return tag;
   }

   public static Presence load(class_2487 tag) {
      Presence p = new Presence();
      class_2499 список = tag.method_68569("players");

      for (int i = 0; i < список.size(); i++) {
         class_2487 один = список.method_68582(i);
         long[] ключи = один.method_10565("cells").orElse(new long[0]);
         int[] секунды = один.method_10561("seconds").orElse(new int[0]);
         long[] тики = один.method_10565("ticks").orElse(new long[0]);
         Long2ObjectOpenHashMap<Presence.Копилка> клетки = new Long2ObjectOpenHashMap();

         for (int j = 0; j < Math.min(ключи.length, Math.min(секунды.length, тики.length)); j++) {
            Presence.Копилка к = new Presence.Копилка();
            к.секунд = Float.intBitsToFloat(секунды[j]);
            к.тик = тики[j];
            клетки.put(ключи[j], к);
         }

         if (!клетки.isEmpty()) {
            p.игроки.put(один.method_67491("player", net.minecraft.class_4844.field_40825).orElseThrow(), клетки);
         }
      }

      return p;
   }

   private static final class Копилка {
      double секунд;
      long тик;
   }
}
