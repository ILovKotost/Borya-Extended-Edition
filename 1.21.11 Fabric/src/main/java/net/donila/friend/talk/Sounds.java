package net.donila.friend.talk;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.task.Постройки;
import net.minecraft.class_1297;
import net.minecraft.class_2378;
import net.minecraft.class_2960;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_7923;

public final class Sounds {
   private static final Map<String, List<class_3414>> ГОЛОСА = new LinkedHashMap<>();
   private static final Map<String, Integer> ПРОШЛЫЙ = new LinkedHashMap<>();
   private static final Map<String, String> ПОКА = Map.of("злой", "ворчит");
   public static final String УРОН = "урон";
   public static final String МУРЧИТ = "мурчит";

   private Sounds() {
   }

   public static void register() {
      завести("спокойно", "calm", 6);
      завести("радость", "joy", 0);
      завести("испуг", "fear", 0);
      завести("вопрос", "ask", 0);
      завести("ворчит", "mad", 5);
      завести("злой", "angry", 0);
   }

   private static String какое(String настроение) {
      if (есть(настроение)) {
         return настроение;
      } else {
         String замена = ПОКА.get(настроение);
         return замена != null && есть(замена) ? замена : "спокойно";
      }
   }

   private static boolean есть(String настроение) {
      return ГОЛОСА.containsKey(настроение) && !ГОЛОСА.get(настроение).isEmpty();
   }

   public static void ай(class_1297 who) {
      who.method_73183().method_43129(null, who, class_3417.field_14867, class_3419.field_15254, Постройки.тише(who), 1.0F);
   }

   public static void голосом(class_1297 who, String настроение) {
      if ("урон".equals(настроение)) {
         ай(who);
      } else {
         List<class_3414> голоса = ГОЛОСА.get(какое(настроение));
         if (голоса != null && !голоса.isEmpty()) {
            who.method_73183()
               .method_43129(null, who, голоса.get(who.method_59922().method_43048(голоса.size())), class_3419.field_15254, Постройки.тише(who), 1.0F);
         }
      }
   }

   public static boolean знаю(String настроение) {
      return "урон".equals(настроение) || ГОЛОСА.containsKey(настроение);
   }

   private static void завести(String настроение, String файл, int сколько) {
      List<class_3414> голоса = new ArrayList<>();

      for (int номер = 1; номер <= сколько; номер++) {
         class_2960 имя = McFriend.id(файл + номер);
         голоса.add((class_3414)class_2378.method_10230(class_7923.field_41172, имя, class_3414.method_47908(имя)));
      }

      ГОЛОСА.put(настроение, голоса);
   }

   public static void мяу(class_1297 who, String настроение) {
      float громкость = Постройки.тише(who);
      if ("урон".equals(настроение)) {
         who.method_73183().method_55116(who, class_3417.field_14867, class_3419.field_15254, громкость, 1.0F);
      } else if ("мурчит".equals(настроение)) {
         who.method_73183().method_55116(who, class_3417.field_14741, class_3419.field_15254, громкость, 1.0F);
      } else {
         String какое = какое(настроение);
         List<class_3414> голоса = ГОЛОСА.get(какое);
         if (голоса != null && !голоса.isEmpty()) {
            who.method_73183().method_55116(who, выбрать(какое, голоса), class_3419.field_15254, громкость, 1.0F);
         }
      }
   }

   private static class_3414 выбрать(String настроение, List<class_3414> голоса) {
      if (голоса.size() == 1) {
         return голоса.get(0);
      } else {
         Integer прошлый = ПРОШЛЫЙ.get(настроение);
         int взят = (int)(Math.random() * (голоса.size() - (прошлый == null ? 0 : 1)));
         if (прошлый != null && взят >= прошлый) {
            взят++;
         }

         ПРОШЛЫЙ.put(настроение, взят);
         return голоса.get(взят);
      }
   }
}
