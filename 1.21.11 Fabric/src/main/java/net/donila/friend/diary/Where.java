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
import net.minecraft.class_1959;
import net.minecraft.class_1972;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2397;
import net.minecraft.class_2680;
import net.minecraft.class_3195;
import net.minecraft.class_3218;
import net.minecraft.class_3486;
import net.minecraft.class_6862;
import net.minecraft.class_6880;
import net.minecraft.class_6908;
import net.minecraft.class_7045;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2902.class_2903;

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
   private static final Map<class_3218, EnumMap<class_2903, Long2IntOpenHashMap>> РЕЛЬЕФ = new WeakHashMap<>();
   static final int КРЫША_ДАЛЬ = 64;

   private Where() {
   }

   public static String словами(class_3218 мир, class_2338 ноги) {
      return разобрать(мир, ноги).словами();
   }

   public static Where.Место разобрать(class_3218 мир, class_2338 ноги) {
      int крыша = крыша(мир, ноги);
      int рельеф = рельеф(мир, ноги.method_10263(), ноги.method_10260(), class_2903.field_13194);
      int ниже = рельеф - ноги.method_10264();
      class_6880<class_1959> биом = мир.method_23753(ноги);
      String имяБиома = биом.method_40230().map(к -> к.method_29177().method_12832()).orElse("?");
      String вВоде = вВоде(мир, ноги);
      if (постройка(мир, ноги, class_7045.field_37046)) {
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
               клетка -> Math.abs(клетка.method_10263() - ноги.method_10263()) <= 8
                  && Math.abs(клетка.method_10264() - ноги.method_10264()) <= 8
                  && Math.abs(клетка.method_10260() - ноги.method_10260()) <= 8
                  && мир.method_8320(клетка).method_26215()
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

   private static String вВоде(class_3218 мир, class_2338 ноги) {
      if (!мир.method_8316(ноги).method_15767(class_3486.field_15517)) {
         return "";
      } else {
         int воды = залить(мир, ноги, 400, гдеx -> мир.method_8316(гдеx).method_15767(class_3486.field_15517));
         class_6880<class_1959> чья = мир.method_23753(ноги);
         String где = воды < 12
            ? "в луже"
            : (
               воды < 250
                  ? "в пруду"
                  : (
                     !чья.method_40220(class_6908.field_36509) && !чья.method_40220(class_6908.field_36510) && !чья.method_40225(class_1972.field_9419)
                        ? (чья.method_40220(class_6908.field_36511) ? "в реке" : "в озере")
                        : "в море"
                  )
            );
         return мир.method_8316(ноги.method_10084()).method_15767(class_3486.field_15517) ? "под водой, " + где : где;
      }
   }

   private static int сверху(class_3218 мир, class_2338 ноги, class_6880<class_1959> биом, List<String> части, boolean вВоде) {
      if (постройка(мир, ноги, class_7045.field_37045)) {
         части.add("в деревне");
      }

      String край = край(биом);
      if (!край.isEmpty() && (!вВоде || !водный(биом))) {
         части.add(край);
      }

      if (!вВоде && !водный(биом)) {
         class_2338 вода = вода(мир, ноги);
         if (вода == null) {
            return 0;
         } else {
            int воды = залить(мир, вода, 400, где -> мир.method_8316(где).method_15767(class_3486.field_15517));
            if (воды < 12) {
               части.add("у лужи");
            } else if (воды < 250) {
               части.add("у пруда");
            } else {
               class_6880<class_1959> чья = мир.method_23753(вода);
               части.add(
                  !чья.method_40220(class_6908.field_36509) && !чья.method_40220(class_6908.field_36510)
                     ? (чья.method_40220(class_6908.field_36511) ? "у реки" : "у озера")
                     : "у моря"
               );
            }

            return воды;
         }
      } else {
         return 0;
      }
   }

   static String край(class_6880<class_1959> биом) {
      if (биом.method_40220(class_6908.field_36511)) {
         return "у реки";
      } else if (биом.method_40220(class_6908.field_36510) || биом.method_40225(class_1972.field_9419)) {
         return "на берегу";
      } else if (биом.method_40220(class_6908.field_36509)) {
         return "у моря";
      } else if (биом.method_40225(class_1972.field_9471) || биом.method_40225(class_1972.field_38748)) {
         return "на болоте";
      } else if (подземный(биом)) {
         return "в пещере";
      } else if (биом.method_40225(class_1972.field_9462)) {
         return "на грибном острове";
      } else if (биом.method_40225(class_1972.field_9424)) {
         return "в пустыне";
      } else if (биом.method_40220(class_6908.field_36513)) {
         return "в пустоши";
      } else if (биом.method_40220(class_6908.field_36516)) {
         return "в джунглях";
      } else if (биом.method_40220(class_6908.field_37392)) {
         return "в саванне";
      } else if (биом.method_40225(class_1972.field_42720)) {
         return "в вишнёвой роще";
      } else if (биом.method_40225(class_1972.field_34470)) {
         return "на лугу";
      } else if (биом.method_40220(class_6908.field_36512)) {
         return "в горах";
      } else if (биом.method_40220(class_6908.field_36515)) {
         return "в тайге";
      } else if (биом.method_40220(class_6908.field_36517)) {
         return "в лесу";
      } else if (биом.method_40220(class_6908.field_36514)) {
         return "на холмах";
      } else if (биом.method_40225(class_1972.field_35117) || биом.method_40225(class_1972.field_9453)) {
         return "на снежной равнине";
      } else {
         return !биом.method_40225(class_1972.field_9451) && !биом.method_40225(class_1972.field_9455) ? "" : "в поле";
      }
   }

   private static boolean водный(class_6880<class_1959> биом) {
      return биом.method_40220(class_6908.field_36511)
         || биом.method_40220(class_6908.field_36510)
         || биом.method_40225(class_1972.field_9419)
         || биом.method_40220(class_6908.field_36509);
   }

   private static boolean подземный(class_6880<class_1959> биом) {
      return биом.method_40225(class_1972.field_28107) || биом.method_40225(class_1972.field_29218) || биом.method_40225(class_1972.field_37543);
   }

   private static boolean постройка(class_3218 мир, class_2338 ноги, class_6862<class_3195> род) {
      return мир.method_27056().method_57560(ноги, род).method_16657();
   }

   public static boolean вШахте(class_3218 мир, class_2338 ноги) {
      return подЗемлёй(мир, ноги) || мир.method_8597().comp_642() && постройка(мир, ноги, class_7045.field_37046);
   }

   public static boolean подЗемлёй(class_3218 мир, class_2338 ноги) {
      if (!мир.method_8597().comp_642()) {
         return false;
      } else {
         int ниже = нижеРельефа(мир, ноги);
         if(ниже<3)return false;
         int roof=крыша(мир,ноги);
         return ниже >= 8 && roof>=2 || ниже >= 3 && roof>=3;
      }
   }

   public static int нижеРельефа(class_3218 мир, class_2338 ноги) {
      return рельеф(мир, ноги.method_10263(), ноги.method_10260(), class_2903.field_13195) - ноги.method_10264();
   }

   public static synchronized int рельеф(class_3218 мир, int x, int z, class_2903 тип) {
      Long2IntOpenHashMap карта = РЕЛЬЕФ.computeIfAbsent(мир, м -> new EnumMap<>(class_2903.class)).computeIfAbsent(тип, т -> {
         Long2IntOpenHashMap к = new Long2IntOpenHashMap();
         к.defaultReturnValue(Integer.MIN_VALUE);
         return к;
      });
      long клетка = (long)x << 32 | z & 4294967295L;
      int y = карта.get(клетка);
      if (y == Integer.MIN_VALUE) {
         y = мир.method_14178().method_12129().method_16397(x, z, тип, мир, мир.method_14178().method_41248());
         карта.put(клетка, y);
      }

      return y;
   }

   public static boolean подКрышей(class_3218 мир, class_2338 ноги) {
      return крыша(мир, ноги) > 0;
   }

   private static int крыша(class_3218 мир, class_2338 ноги) {
      int верх = Math.min(мир.method_8624(class_2903.field_13203, ноги.method_10263(), ноги.method_10260()), ноги.method_10264() + 2 + 64);
      int твёрдых = 0;
      class_2339 клетка = new class_2339();

      for (int y = ноги.method_10264() + 2; y < верх; y++) {
         class_2680 блок = мир.method_8320(клетка.method_10103(ноги.method_10263(), y, ноги.method_10260()));
         if (блок.method_51366() && !(блок.method_26204() instanceof class_2397)) {
            твёрдых++;
         }
      }

      return твёрдых;
   }

   private static int яма(class_3218 мир, class_2338 ноги) {
      int выше = 0;

      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            if (dx != 0 || dz != 0) {
               int x = ноги.method_10263() + dx * 3;
               int z = ноги.method_10260() + dz * 3;
               if (мир.method_22340(new class_2338(x, ноги.method_10264(), z))) {
                  boolean стоит = мир.method_8624(class_2903.field_13203, x, z) >= ноги.method_10264() + 2;
                  boolean рельеф = рельеф(мир, x, z, class_2903.field_13194) >= ноги.method_10264() + 2;
                  if (стоит && рельеф) {
                     выше++;
                  }
               }
            }
         }
      }

      return выше;
   }

   private static class_2338 вода(class_3218 мир, class_2338 ноги) {
      for (class_2338 клетка : class_2338.method_25996(ноги, 4, 2, 4)) {
         if (мир.method_22340(клетка) && мир.method_8316(клетка).method_15767(class_3486.field_15517)) {
            return клетка.method_10062();
         }
      }

      return открытаяВода(мир, ноги);
   }

   private static class_2338 открытаяВода(class_3218 мир, class_2338 ноги) {
      class_2338 ближняя = null;
      double ближе = Double.MAX_VALUE;

      for (int dx = -8; dx <= 8; dx++) {
         for (int dz = -8; dz <= 8; dz++) {
            if (dx * dx + dz * dz <= 64) {
               int x = ноги.method_10263() + dx;
               int z = ноги.method_10260() + dz;
               if (мир.method_22340(new class_2338(x, ноги.method_10264(), z))) {
                  class_2338 верх = new class_2338(x, мир.method_8624(class_2903.field_13202, x, z) - 1, z);
                  if (верх.method_10264() >= ноги.method_10264() - 20
                     && верх.method_10264() <= ноги.method_10264() + 2
                     && мир.method_8316(верх).method_15767(class_3486.field_15517)) {
                     double даль = верх.method_10262(ноги);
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

   private static int залить(class_3218 мир, class_2338 начало, int предел, Predicate<class_2338> годится) {
      Set<class_2338> было = new HashSet<>();
      ArrayDeque<class_2338> очередь = new ArrayDeque<>();
      очередь.add(начало);
      было.add(начало);
      int сколько = 0;

      while (!очередь.isEmpty() && сколько < предел) {
         class_2338 клетка = очередь.poll();
         if (мир.method_22340(клетка) && годится.test(клетка)) {
            сколько++;

            for (class_2350 куда : class_2350.values()) {
               class_2338 рядом = клетка.method_10093(куда);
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
