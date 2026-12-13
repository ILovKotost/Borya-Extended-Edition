package net.donila.friend.task;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1720;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2363;
import net.minecraft.class_243;
import net.minecraft.class_2609;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3419;
import net.minecraft.class_4076;
import net.minecraft.class_5712;
import net.minecraft.class_5712.class_7397;

public final class Печка {
   public static final int ДАЛЬ = 32;
   public static final int БУЛЫЖНИКА = 8;
   static final int ВХОД = 0;
   static final int ТОПЛИВО = 1;
   static final int ВЫХОД = 2;
   static final int УГОЛЬ_ГОРИТ = 1600;
   static final int ДОСКА_ГОРИТ = 300;
   private static final Map<class_2338, Печка.Сломал> СЛОМАЛ = new HashMap<>();

   private Печка() {
   }

   static class_2609 тут(class_3218 мир, class_2338 p) {
      if (p != null && мир.method_8320(p).method_27852(class_2246.field_10181)) {
         return мир.method_8321(p) instanceof class_2609 печь ? печь : null;
      } else {
         return null;
      }
   }

   static int руды(class_2609 печь) {
      class_1799 s = печь.method_5438(0);
      return ЖелезныеВещи.сырьё(s) ? s.method_7947() : 0;
   }

   static int слитков(class_2609 печь) {
      class_1799 s = печь.method_5438(2);
      return ЖелезныеВещи.слиток(s) ? s.method_7947() : 0;
   }

   static int горит(class_3218 мир, class_2609 печь) {
      return печь.method_38244(мир.method_30349()).method_10550("lit_time_remaining").orElse(0);
   }

   static int огня(class_3218 мир, class_2609 печь) {
      class_1799 s = печь.method_5438(1);
      return горит(мир, печь) + s.method_7947() * мир.method_61269().method_61755(s);
   }

   static boolean свободна(class_3218 мир, class_2338 p) {
      class_2609 печь = тут(мир, p);
      if (печь != null && печь.method_5438(0).method_7960() && печь.method_5438(2).method_7960()) {
         for (class_2350 d : class_2350.values()) {
            if (мир.method_8320(p.method_10093(d)).method_27852(class_2246.field_10312)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   static class_2338 свободнаяРядом(class_3218 мир, class_2338 где, class_2338 кроме) {return свободнаяРядом(мир,где,кроме,p->true);}

   static class_2338 свободнаяРядом(class_3218 мир, class_2338 где, class_2338 кроме, java.util.function.Predicate<class_2338> allow) {
      class_2338 лучшая = null;
      double ближе = 1024.0;

      for (int кx = class_4076.method_18675(где.method_10263() - 32); кx <= class_4076.method_18675(где.method_10263() + 32); кx++) {
         for (int кz = class_4076.method_18675(где.method_10260() - 32); кz <= class_4076.method_18675(где.method_10260() + 32); кz++) {
            class_2818 кусок = мир.method_14178().method_21730(кx, кz);
            if (кусок != null) {
               class_2826[] части = кусок.method_12006();

               for (int ч = 0; ч < части.length; ч++) {
                  class_2826 часть = части[ч];
                  int низЧасти = class_4076.method_18688(кусок.method_32891() + ч);
                  if (часть != null
                     && !часть.method_38292()
                     && низЧасти <= где.method_10264()+32 && низЧасти+15 >= где.method_10264()-32
                     && часть.method_19523(s -> s.method_27852(class_2246.field_10181))) {
                     for (int x = 0; x < 16; x++) {
                        for (int y = 0; y < 16; y++) {
                           for (int z = 0; z < 16; z++) {
                              if (часть.method_12254(x, y, z).method_27852(class_2246.field_10181)) {
                                 class_2338 p = new class_2338(class_4076.method_18688(кx) + x, низЧасти + y, class_4076.method_18688(кz) + z);
                                 double д = p.method_10262(где);
                                 if (д <= ближе && !p.equals(кроме) && allow.test(p) && свободна(мир, p)) {
                                    ближе = д;
                                    лучшая = p;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return лучшая;
   }

   static class_2338 выбрать(BoryaEntity who, class_3218 мир, class_2338 уДома) {
      ЗапасЖелеза ж = who.запасЖелеза();
      if (ж.плавит() != null) {
         return тут(мир, ж.плавит()) != null ? ж.плавит() : null;
      } else {
         if (who.care().assigned("furnace")) {
            var assigned = who.care().assignedPosition(мир, "furnace");
            return assigned != null && свободна(мир, assigned) ? assigned : null;
         }
         class_2338 своя = ж.печка();
         if (своя != null && мир.method_8477(своя)) {
            if (тут(мир, своя) == null) {
               ж.печка(null, false);
            } else if (свободна(мир, своя)) {
               return своя;
            }
         }

         return свободнаяРядом(мир, уДома, null,p->!who.care().parallel.contains(мир,p));
      }
   }

   static boolean вМешке(BoryaEntity who) {
      return Box.has(who.bag(), s -> s.method_31574(class_1802.field_8732));
   }

   static boolean сделать(BoryaEntity who, class_3218 мир) {
      if (!ДеревянныеВещи.вынутьКамень(who, 8)) {
         return false;
      } else {
         class_1799 остаток = who.stow(new class_1799(class_1802.field_8732));
         if (!остаток.method_7960()) {
            if (who.method_73183() instanceof net.minecraft.class_3218 dropWorld) who.method_5775(dropWorld, остаток);
         }

         McFriend.LOGGER.info("Боря: железо — сделал печку из {} булыжника", 8);
         return true;
      }
   }

   static boolean поставить(BoryaEntity who, class_3218 мир, class_2338 где) {
      if (ДеревянныеВещи.можноПоставить(мир, who, где) && !Toss.take(who.bag(), new class_1799(class_1802.field_8732), 1).method_7960()) {
         if (!мир.method_8320(где).method_26215()) {
            мир.method_8651(где, false, who);
         }

         class_2350 к = class_2350.method_10142(who.method_23317() - (где.method_10263() + 0.5), 0.0, who.method_23321() - (где.method_10260() + 0.5));
         class_2680 s = (class_2680)class_2246.field_10181
            .method_9564()
            .method_11657(class_2363.field_11104, к.method_10166().method_10179() ? к : class_2350.field_11043);
         мир.method_8652(где, s, 3);
         мир.method_8396(null, где, s.method_26231().method_10598(), class_3419.field_15245, 1.0F, 0.8F);
         мир.method_43276(class_5712.field_28164, где, class_7397.method_43286(who, s));
         who.method_6104(class_1268.field_5808);
         return true;
      } else {
         return false;
      }
   }

   static boolean забрать(BoryaEntity who, class_3218 мир, class_2338 где) {
      class_2609 печь = тут(мир, где);
      if (печь != null && печь.method_5442()) {
         who.method_6104(class_1268.field_5808);
         мир.method_8651(где, false, who);
         class_1799 остаток = who.stow(new class_1799(class_1802.field_8732));
         if (!остаток.method_7960()) {
            if (who.method_73183() instanceof net.minecraft.class_3218 dropWorld) who.method_5775(dropWorld, остаток);
         }

         return true;
      } else {
         return false;
      }
   }

   static int положитьРуду(BoryaEntity who, class_2609 печь, int сколько) {
      class_1799 вход = печь.method_5438(0);
      if (!вход.method_7960() && !ЖелезныеВещи.сырьё(вход)) {
         return 0;
      } else {
         class_1263 мешок = who.bag();
         class_1792 вид = вход.method_7960() ? чегоБольше(мешок, ЖелезныеВещи::сырьё) : вход.method_7909();
         if (вид == null) {
            return 0;
         } else {
            int место = вход.method_7960() ? new class_1799(вид).method_7914() : вход.method_7914() - вход.method_7947();
            class_1799 взял = Toss.take(мешок, new class_1799(вид), Math.min(сколько, место));
            if (взял.method_7960()) {
               return 0;
            } else {
               if (вход.method_7960()) {
                  печь.method_5447(0, взял);
               } else {
                  вход.method_7933(взял.method_7947());
                  печь.method_5431();
               }

               return взял.method_7947();
            }
         }
      }
   }

   private static class_1792 чегоБольше(class_1263 мешок, Predicate<class_1799> что) {
      Map<class_1792, Integer> счёт = new HashMap<>();

      for (int i = 0; i < мешок.method_5439(); i++) {
         class_1799 s = мешок.method_5438(i);
         if (!s.method_7960() && что.test(s)) {
            счёт.merge(s.method_7909(), s.method_7947(), Integer::sum);
         }
      }

      return счёт.entrySet().stream().max(Entry.comparingByValue()).map(Entry::getKey).orElse(null);
   }

   static boolean топить(BoryaEntity who, class_3218 мир, class_2609 печь, int руды) {
      int надо = руды * 200 - огня(мир, печь);
      if (надо <= 0) {
         return true;
      } else {
         class_1263 мешок = who.bag();
         class_1799 топка = печь.method_5438(1);
         class_1792 уголь = топка.method_7960() ? чегоБольше(мешок, ЖелезныеВещи::уголь) : (ЖелезныеВещи.уголь(топка) ? топка.method_7909() : null);
         if (уголь != null) {
            надо -= доложить(who, мир, печь, уголь, (надо + 1600 - 1) / 1600) * 1600;
            топка = печь.method_5438(1);
         }

         if (надо <= 0) {
            return true;
         } else {
            if (топка.method_7960() || ДеревянныеВещи.доска(топка)) {
               int досок = (надо + 300 - 1) / 300;
               ДеревянныеВещи.вДоски(who, мир, досок);
               class_1792 доска = топка.method_7960() ? чегоБольше(мешок, ДеревянныеВещи::доска) : топка.method_7909();
               if (доска != null) {
                  надо -= доложить(who, мир, печь, доска, досок) * 300;
               }
            }

            return надо <= 0;
         }
      }
   }

   private static int доложить(BoryaEntity who, class_3218 мир, class_2609 печь, class_1792 что, int сколько) {
      class_1799 топка = печь.method_5438(1);
      if (!топка.method_7960() && !топка.method_31574(что)) {
         return 0;
      } else {
         int место = топка.method_7960() ? new class_1799(что).method_7914() : топка.method_7914() - топка.method_7947();
         class_1799 взял = Toss.take(who.bag(), new class_1799(что), Math.min(сколько, место));
         if (взял.method_7960()) {
            return 0;
         } else {
            if (топка.method_7960()) {
               печь.method_5447(1, взял);
            } else {
               топка.method_7933(взял.method_7947());
               печь.method_5431();
            }

            who.запасЖелеза().положилТопливо(мир, что);
            McFriend.LOGGER.info("Боря: железо — положил в печку топливо: {} × {}", взял.method_7947(), что);
            return взял.method_7947();
         }
      }
   }

   static boolean естьЧемТопить(BoryaEntity who) {
      return ЖелезныеВещи.угляУНего(who) > 0 || ДеревянныеВещи.вМешке(who).вДосках() > 0;
   }

   static int взятьСлитки(BoryaEntity who, class_2609 печь, int сколько) {
      class_1799 выход = печь.method_5438(2);
      if (ЖелезныеВещи.слиток(выход) && сколько > 0) {
         int n = Math.min(сколько, выход.method_7947());
         class_1799 остаток = who.stow(выход.method_7971(n));
         if (!остаток.method_7960()) {
            выход.method_7933(остаток.method_7947());
         }

         печь.method_5431();
         return n - остаток.method_7947();
      } else {
         return 0;
      }
   }

   static void убратьМоё(class_3218 мир, class_2338 где, int сколько) {
      class_2609 печь = тут(мир, где);
      if (печь != null) {
         int осталось = сколько;
         class_1799 выход = печь.method_5438(2);
         if (ЖелезныеВещи.слиток(выход)) {
            int n = Math.min(сколько, выход.method_7947());
            выход.method_7934(n);
            осталось = сколько - n;
         }

         class_1799 вход = печь.method_5438(0);
         if (осталось > 0 && ЖелезныеВещи.сырьё(вход)) {
            вход.method_7934(Math.min(осталось, вход.method_7947()));
         }

         печь.method_5431();
      }
   }

   static class_3222 ктоУПечки(class_3218 мир, class_2338 p) {
      class_243 центр = class_243.method_24953(p);
      class_3222 сМеню = null;
      class_3222 ближний = null;
      double ближеМеню = 64.0;
      double ближе = 36.0;

      for (class_3222 игрок : мир.method_18456()) {
         if (!игрок.method_7325() && игрок.method_5805()) {
            double д = игрок.method_5707(центр);
            if (игрок.field_7512 instanceof class_1720 && д <= ближеМеню) {
               ближеМеню = д;
               сМеню = игрок;
            }

            if (д <= ближе) {
               ближе = д;
               ближний = игрок;
            }
         }
      }

      return сМеню != null ? сМеню : ближний;
   }

   static int отнять(class_3222 игрок, ЗапасЖелеза.Что что, class_1792 вещь, int сколько) {
      int осталось = сколько;
      class_1799 вРуке = игрок.field_7512.method_34255();
      if (подходит(вРуке, что, вещь)) {
         int n = Math.min(сколько, вРуке.method_7947());
         вРуке.method_7934(n);
         осталось = сколько - n;
      }

      class_1263 инвентарь = игрок.method_31548();

      for (int круг = 0; круг < 2 && осталось > 0; круг++) {
         for (int i = 0; i < инвентарь.method_5439() && осталось > 0; i++) {
            class_1799 s = инвентарь.method_5438(i);
            boolean годится = круг == 0 ? подходит(s, что, вещь) : что != ЗапасЖелеза.Что.ТОПЛИВО && ЖелезныеВещи.железо(s);
            if (!s.method_7960() && годится) {
               int n = Math.min(осталось, s.method_7947());
               s.method_7934(n);
               осталось -= n;
            }
         }
      }

      инвентарь.method_5431();
      игрок.field_7512.method_7623();
      игрок.field_7498.method_7623();
      return сколько - осталось;
   }

   private static boolean подходит(class_1799 s, ЗапасЖелеза.Что что, class_1792 вещь) {
      if (s.method_7960()) {
         return false;
      } else {
         return switch (что) {
            case СЛИТКИ -> ЖелезныеВещи.слиток(s);
            case РУДА -> ЖелезныеВещи.сырьё(s);
            case ТОПЛИВО -> s.method_31574(вещь);
         };
      }
   }

   public static void сломал(class_1937 level, class_1657 игрок, class_2338 где, class_2680 что) {
      if (level instanceof class_3218 мир && что.method_27852(class_2246.field_10181)) {
         long сейчас = мир.method_75260();
         СЛОМАЛ.values().removeIf(с -> сейчас - с.когда() > 200L || сейчас < с.когда());
         СЛОМАЛ.put(где.method_10062(), new Печка.Сломал(игрок.method_5667(), сейчас));
      }
   }

   static UUID ктоСломал(class_3218 мир, class_2338 где) {
      Печка.Сломал с = СЛОМАЛ.remove(где);
      return с != null && мир.method_75260() - с.когда() <= 200L && мир.method_75260() >= с.когда() ? с.кто() : null;
   }

   private record Сломал(UUID кто, long когда) {
   }
}
