package net.donila.friend.home;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2378;
import net.minecraft.class_2794;
import net.minecraft.class_2960;
import net.minecraft.class_3195;
import net.minecraft.class_3218;
import net.minecraft.class_3341;
import net.minecraft.class_3443;
import net.minecraft.class_3449;
import net.minecraft.class_3790;
import net.minecraft.class_7924;
import net.minecraft.class_2338.class_2339;

public final class Structures {
   public static final String ЧУЖАЯ = "чужая постройка";
   public static final String ПОДЗЕМЕЛЬЕ = "подземелье";
   private static final int РАССАДНИК = 8;
   private static final Map<String, String[]> ТАБЛИЦА = Map.ofEntries(
      Map.entry("village_plains", new String[]{"деревня на равнине", "деревня"}),
      Map.entry("village_desert", new String[]{"деревня в пустыне", "деревня"}),
      Map.entry("village_savanna", new String[]{"деревня в саванне", "деревня"}),
      Map.entry("village_snowy", new String[]{"деревня в снегах", "деревня"}),
      Map.entry("village_taiga", new String[]{"деревня в тайге", "деревня"}),
      Map.entry("pillager_outpost", new String[]{"аванпост разбойников"}),
      Map.entry("mansion", new String[]{"лесной особняк"}),
      Map.entry("jungle_pyramid", new String[]{"храм в джунглях"}),
      Map.entry("desert_pyramid", new String[]{"пирамида в пустыне"}),
      Map.entry("igloo", new String[]{"иглу"}),
      Map.entry("swamp_hut", new String[]{"хижина ведьмы"}),
      Map.entry("shipwreck", new String[]{"затонувший корабль", "корабль"}),
      Map.entry("shipwreck_beached", new String[]{"корабль на берегу", "корабль"}),
      Map.entry("stronghold", new String[]{"крепость"}),
      Map.entry("monument", new String[]{"подводная крепость"}),
      Map.entry("ocean_ruin_cold", new String[]{"подводные руины"}),
      Map.entry("ocean_ruin_warm", new String[]{"подводные руины"}),
      Map.entry("fortress", new String[]{"крепость Нижнего мира"}),
      Map.entry("bastion_remnant", new String[]{"бастион"}),
      Map.entry("end_city", new String[]{"город Края"}),
      Map.entry("ancient_city", new String[]{"древний город"}),
      Map.entry("trail_ruins", new String[]{"руины троп"}),
      Map.entry("trial_chambers", new String[]{"испытательные палаты"}),
      Map.entry("mineshaft", new String[]{"заброшенная шахта"}),
      Map.entry("mineshaft_mesa", new String[]{"заброшенная шахта"}),
      Map.entry("ruined_portal", new String[]{"разрушенный портал"}),
      Map.entry("ruined_portal_desert", new String[]{"разрушенный портал"}),
      Map.entry("ruined_portal_jungle", new String[]{"разрушенный портал"}),
      Map.entry("ruined_portal_swamp", new String[]{"разрушенный портал"}),
      Map.entry("ruined_portal_mountain", new String[]{"разрушенный портал"}),
      Map.entry("ruined_portal_ocean", new String[]{"разрушенный портал"}),
      Map.entry("ruined_portal_nether", new String[]{"разрушенный портал"}),
      Map.entry("nether_fossil", new String[]{"окаменелость"}),
      Map.entry("buried_treasure", new String[]{"клад"})
   );

   private Structures() {
   }

   public static Set<String> имена() {
      return new TreeSet<>(ТАБЛИЦА.keySet());
   }

   public static boolean знаем(class_2960 имя) {
      return "minecraft".equals(имя.method_12836()) && ТАБЛИЦА.containsKey(имя.method_12832());
   }

   public static class_3449 поставить(class_3218 мир, class_2960 имя, class_2338 где) {
      class_2378<class_3195> реестр = мир.method_30349().method_30530(class_7924.field_41246);
      var запись = реестр.method_10223(имя).orElse(null);
      if (запись == null) {
         return null;
      } else {
         class_2794 генератор = мир.method_14178().method_12129();
         class_3195 постройка = запись.comp_349();
         class_3449 начало = постройка.method_41614(
            запись, мир.method_27983(),
            мир.method_30349(),
            генератор,
            генератор.method_12098(),
            мир.method_14178().method_41248(),
            мир.method_14183(),
            мир.method_8412(),
            new class_1923(где),
            0,
            мир,
            биом -> true
         );
         if (!начало.method_16657()) {
            return null;
         } else {
            class_3341 рамка = начало.method_14969();
            class_1923 от = new class_1923(рамка.method_35415() >> 4, рамка.method_35417() >> 4);
            class_1923 до = new class_1923(рамка.method_35418() >> 4, рамка.method_35420() >> 4);
            long домашний = начало.method_34000().method_8324();
            class_1923.method_19281(от, до)
               .forEach(
                  кусок -> {
                     начало.method_14974(
                        мир,
                        мир.method_27056(),
                        генератор,
                        мир.method_8409(),
                        new class_3341(
                           кусок.method_8326(), мир.method_31607(), кусок.method_8328(), кусок.method_8327(), мир.method_31600(), кусок.method_8329()
                        ),
                        кусок
                     );
                     мир.method_8497(кусок.field_9181, кусок.field_9180).method_12182(постройка, домашний);
                  }
               );
            мир.method_8497(начало.method_34000().field_9181, начало.method_34000().field_9180).method_12184(постройка, начало);
            return начало;
         }
      }
   }

   public static Set<String> метки() {
      Set<String> все = new LinkedHashSet<>();

      for (String[] м : ТАБЛИЦА.values()) {
         for (String одна : м) {
            все.add(одна);
         }
      }

      все.add("чужая постройка");
      все.add("подземелье");
      return все;
   }

   public static boolean естьЧасть(class_3218 мир, class_2338 где) {
      for (class_3195 постройка : мир.method_27056().method_41037(где).keySet()) {
         class_3449 начало = мир.method_27056().method_38854(где, постройка);
         if (начало != null && начало.method_16657()) {
            return true;
         }
      }

      return false;
   }

   public static Structures.Постройка какая(class_3218 мир, class_2338 где) {
      class_2378<class_3195> реестр = мир.method_30349().method_30530(class_7924.field_41246);

      for (class_3195 постройка : мир.method_27056().method_41037(где).keySet()) {
         class_3449 начало = мир.method_27056().method_38854(где, постройка);
         if (начало != null && начало.method_16657()) {
            class_2960 имя = реестр.method_10221(постройка);
            String[] м = имя != null && "minecraft".equals(имя.method_12836()) ? ТАБЛИЦА.get(имя.method_12832()) : null;
            String часть = часть(начало, где);
            if (м == null) {
               return new Structures.Постройка("чужая постройка", null, (имя == null ? "?" : имя.toString()) + " " + часть);
            }

            return new Structures.Постройка(м[0], м.length > 1 ? м[1] : null, часть);
         }
      }

      return рассадник(мир, где) ? new Structures.Постройка("подземелье", null, "") : null;
   }

   public static boolean уДеревни(class_3218 мир, class_2338 где, int блоков) {
      class_2378<class_3195> реестр = мир.method_30349().method_30530(class_7924.field_41246);
      int cx = где.method_10263() >> 4;
      int cz = где.method_10260() >> 4;
      int вокруг = (блоков >> 4) + 1;
      double предел = (double)блоков * блоков;

      for (int dx = -вокруг; dx <= вокруг; dx++) {
         for (int dz = -вокруг; dz <= вокруг; dz++) {
            if (мир.method_8393(cx + dx, cz + dz)) {
               for (class_3449 начало : мир.method_27056().method_41035(new class_1923(cx + dx, cz + dz), постройка -> деревня(реестр, постройка))) {
                  if (начало.method_16657()) {
                     for (class_3443 кусок : начало.method_14963()) {
                        class_3341 р = кусок.method_14935();
                        double x = Math.max(Math.max(р.method_35415() - где.method_10263(), 0), где.method_10263() - р.method_35418());
                        double z = Math.max(Math.max(р.method_35417() - где.method_10260(), 0), где.method_10260() - р.method_35420());
                        if (x * x + z * z < предел) {
                           return true;
                        }
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private static boolean деревня(class_2378<class_3195> реестр, class_3195 постройка) {
      class_2960 имя = реестр.method_10221(постройка);
      String[] м = имя != null && "minecraft".equals(имя.method_12836()) ? ТАБЛИЦА.get(имя.method_12832()) : null;
      if (м == null) {
         return false;
      } else {
         for (String одна : м) {
            if ("деревня".equals(одна)) {
               return true;
            }
         }

         return false;
      }
   }

   private static String часть(class_3449 начало, class_2338 где) {
      for (class_3443 кусок : начало.method_14963()) {
         if (кусок.method_14935().method_14662(где)) {
            if (кусок instanceof class_3790 из) {
               String s = из.method_16644().toString();
               int с = s.indexOf("Left[");
               int по = с < 0 ? -1 : s.indexOf(93, с);
               return с >= 0 && по >= 0 ? s.substring(с + 5, по).replace("minecraft:", "") : s;
            }

            return кусок.getClass().getSimpleName();
         }
      }

      return "";
   }

   private static boolean рассадник(class_3218 мир, class_2338 где) {
      class_2339 p = new class_2339();

      for (int x = -8; x <= 8; x++) {
         for (int y = -8; y <= 8; y++) {
            for (int z = -8; z <= 8; z++) {
               p.method_10103(где.method_10263() + x, где.method_10264() + y, где.method_10260() + z);
               if (мир.method_14178().method_21730(p.method_10263() >> 4, p.method_10260() >> 4) != null
                  && мир.method_8320(p).method_27852(class_2246.field_10260)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public record Постройка(String метка, String группа, String часть) {
      public Set<String> метки() {
         Set<String> все = new LinkedHashSet<>();
         все.add(this.метка);
         if (this.группа != null) {
            все.add(this.группа);
         }

         return все;
      }
   }
}
