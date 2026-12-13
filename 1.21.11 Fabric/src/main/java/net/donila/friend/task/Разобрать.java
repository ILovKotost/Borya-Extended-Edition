package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.move.Carved;
import net.donila.friend.move.Terrain;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3532;
import net.minecraft.class_3726;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

final class Разобрать implements Task {
   static final int RANK = 1;
   static final double ДОМ_БЛИЖЕ = 32.0;
   static final double СВОЙ_ДВОР = 48.0;
   static final int СТОЛБ = 3;
   static final double РЯДОМ_С_ВЕРХОМ = 8.0;
   static final double РУКА = 4.5;
   static final int ПАДАТЬ = 3;
   static final int ИДТИ_ДОЛЬШЕ = 400;
   static final int МЕСТ = 3;
   static final int ТЫ_НА_НЁМ = 1200;
   static final int СМОТРЕТЬ_КАЖДЫЕ = 20;
   private class_2338 цель;
   private class_2338 стать;
   private int мест;
   private final Set<class_2338> неСтать = new HashSet<>();
   private int trip = -1;
   private long идтиДо;
   private boolean кончил;
   private final Map<class_2338, Long> позже = new HashMap<>();
   private final Set<class_2338> слезает = new HashSet<>();
   private long смотрелВ = -1L;
   private boolean было;
   static final int ДОЙТИ_КЛЕТОК = 4000;
   static final double ДОМ_РЯДОМ = 3.5;
   static final int ДОЙТИ_ЗА_ТИК = 500;
   private static final Set<class_2338> ЕЩЁ_СЧИТАЮ = Collections.unmodifiableSet(new HashSet<>());
   private class_2338 дойдётДля;
   private Set<class_2338> дойдётОткуда;
   private ArrayDeque<class_2338> дойдётОчередь;
   private boolean дойдётГотово;
   private double дойдётМс;
   private double дойдётДолгийТик;
   private int дойдётТиков;

   @Override
   public String name() {
      return "разобрать стройку";
   }

   @Override
   public int rank() {
      return 1;
   }

   @Override
   public String doing() {
      return this.цель == null ? "разбирает своё" : "разбирает свой блок " + this.цель.method_23854();
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (!who.ordered() && !who.method_6113() && !who.method_5799() && !who.постройка().блоки().isEmpty() && who.method_73183() instanceof class_3218 мир) {
         long var5 = мир.method_75260();
         if (this.смотрелВ < 0L || var5 - this.смотрелВ >= 20L) {
            this.смотрелВ = var5;
            this.было = !this.что(who, мир).isEmpty();
         }

         return this.было;
      } else {
         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.кончил = false;
      this.новая();
   }

   @Override
   public void tick(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир) {
         long var8 = мир.method_75260();
         if (this.цель != null && !Постройка.стоит(мир, this.цель)) {
            who.постройка().забыть(this.цель);
            this.новая();
         }

         if (this.цель == null) {
            if (!who.method_24828()) {
               return;
            }

            List<class_2338> вРаботе = this.что(who, мир);
            if (вРаботе.isEmpty()) {
               this.кончил = true;
               return;
            }

            this.цель = следующий(мир, вРаботе, new HashSet<>(who.постройка().блоки()));
         }

         class_2338 б = this.цель;

         for (class_1657 ты : мир.method_18456()) {
            if (!ты.method_7325() && ты.method_5829().method_994(new class_238(б).method_1012(0.0, 1.0, 0.0))) {
               this.отложить(who, б, var8);
               return;
            }
         }

         Set<class_2338> дойдёт = this.дойдёт(мир, who, б);
         if (дойдёт != ЕЩЁ_СЧИТАЮ) {
            if (who.method_24828() && можно(мир, who.method_73189(), who.method_33571(), б, дойдёт)) {
               if (this.trip >= 0 && who.trip() == this.trip) {
                  who.stop();
               }

               this.trip = -1;
               if (Burrow.выкопать(who, мир, б, this)) {
                  who.постройка().забыть(б);
                  McFriend.LOGGER.info("Боря: разобрал свой блок {}, помню ещё {}", б.method_23854(), who.постройка().блоки().size());
                  this.новая();
               }
            } else if (this.trip < 0 || who.trip() != this.trip || var8 >= this.идтиДо) {
               if (this.стать != null) {
                  if (this.trip >= 0 && who.trip() == this.trip) {
                     who.stop();
                  }

                  this.неСтать.add(this.стать);
                  this.мест++;
               }

               this.trip = -1;
               this.стать = this.мест < 3 ? this.место(мир, who, б, дойдёт) : null;
               if (this.стать == null) {
                  this.оставить(who, б);
               } else {
                  who.строить(false);
                  who.вплавь(false);
                  who.sendTo(this.стать);
                  this.trip = who.trip();
                  this.идтиДо = var8 + 400L;
               }
            }
         }
      } else {
         this.кончил = true;
      }
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      if (this.цель != null) {
         who.method_73183().method_8517(who.method_5628(), this.цель, -1);
      }

      this.новая();
      this.слезает.clear();
      this.trip = -1;
      this.смотрелВ = -1L;
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   private void новая() {
      this.цель = null;
      this.стать = null;
      this.мест = 0;
      this.неСтать.clear();
      this.дойдётДля = null;
      this.дойдётОткуда = null;
      this.дойдётОчередь = null;
      this.дойдётГотово = false;
   }

   private Set<class_2338> дойдёт(class_3218 мир, BoryaEntity who, class_2338 б) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null || this.слезает.contains(б) || Math.hypot(б.method_10263() + 0.5 - дом.x(), б.method_10260() + 0.5 - дом.z()) > 32.0) {
         return null;
      } else if (б.equals(this.дойдётДля) && this.дойдётГотово) {
         return this.дойдётОткуда;
      } else {
         long начал = System.nanoTime();
         class_1922 вид = new Carved(мир, Set.of(б));
         double рост = who.method_17682();
         boolean сНачала = !б.equals(this.дойдётДля) || this.дойдётОчередь == null;
         if (сНачала) {
            this.дойдётДля = б.method_10062();
            this.дойдётОткуда = new HashSet<>();
            this.дойдётОчередь = new ArrayDeque<>();
            this.дойдётГотово = false;
            this.дойдётМс = 0.0;
            this.дойдётДолгийТик = 0.0;
            this.дойдётТиков = 0;
         }

         ArrayDeque<class_2338> очередь = this.дойдётОчередь;
         Set<class_2338> были = this.дойдётОткуда;

         for (int dx = -4; сНачала && dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
               for (int dy = -1; dy <= 1; dy++) {
                  class_2338 к = class_2338.method_49637(дом.x() + dx, дом.низ() + dy, дом.z() + dz);
                  if (Math.hypot(к.method_10263() + 0.5 - дом.x(), к.method_10260() + 0.5 - дом.z()) <= 3.5
                     && мир.method_22340(к)
                     && !Terrain.wet(мир, к)
                     && Terrain.standable(вид, к, рост)
                     && были.add(к)) {
                     очередь.add(к);
                  }
               }
            }
         }

         int взято = 0;

         while (!очередь.isEmpty() && были.size() < 4000 && взято++ < 500) {
            class_2338 сюда = очередь.poll();

            for (class_2350 сторона : class_2353.field_11062) {
               for (int dyx : new int[]{0, -1, 1, 2, 3}) {
                  class_2338 оттуда = сюда.method_10093(сторона).method_10086(dyx);
                  if (!были.contains(оттуда) && мир.method_22340(оттуда) && !Terrain.wet(мир, оттуда) && Terrain.standable(вид, оттуда, рост)) {
                     boolean пусто = true;

                     for (int y = 2; y <= dyx + 1 && пусто; y++) {
                        class_2338 над = сюда.method_10086(y);
                        пусто = вид.method_8320(над).method_26220(вид, над).method_1110();
                     }

                     if (пусто) {
                        были.add(оттуда);
                        очередь.add(оттуда);
                     }
                  }
               }
            }
         }

         double мс = (System.nanoTime() - начал) / 1000000.0;
         this.дойдётМс += мс;
         this.дойдётДолгийТик = Math.max(this.дойдётДолгийТик, мс);
         this.дойдётТиков++;
         if (!очередь.isEmpty() && были.size() < 4000) {
            return ЕЩЁ_СЧИТАЮ;
         } else {
            this.дойдётГотово = true;
            this.дойдётОчередь = null;
            McFriend.LOGGER
               .info(
                  "Боря: разобрать — откуда дойду до дома без блока {}: клеток {}, сосчитано за {} мс в {} тиков (самый долгий тик {} мс)",
                  new Object[]{
                     б.method_23854(),
                     были.size(),
                     String.format(Locale.ROOT, "%.1f", this.дойдётМс),
                     this.дойдётТиков,
                     String.format(Locale.ROOT, "%.1f", this.дойдётДолгийТик)
                  }
               );
            return были;
         }
      }
   }

   private static class_2338 окажется(class_3218 мир, class_243 ноги, class_2338 б, double рост) {
      class_2338 тут = class_2338.method_49637(ноги.field_1352, ноги.field_1351 + 0.01, ноги.field_1350);
      if (!class_2338.method_49637(ноги.field_1352, ноги.field_1351 - 0.01, ноги.field_1350).equals(б)) {
         return тут;
      } else {
         class_1922 вид = new Carved(мир, Set.of(б));
         class_2338 к = б;

         for (int i = 0; i <= 3 && !Terrain.standable(вид, к, рост); i++) {
            к = к.method_10074();
         }

         return к;
      }
   }

   private List<class_2338> что(BoryaEntity who, class_3218 мир) {
      Постройка постройка = who.постройка();
      long сейчас = мир.method_75260();
      List<class_2338> есть = new ArrayList<>();

      for (class_2338 б : new ArrayList<>(постройка.блоки())) {
         if (мир.method_22340(б)) {
            if (!Постройка.стоит(мир, б)) {
               постройка.забыть(б);
            } else {
               Long до = this.позже.get(б);
               if (до == null || сейчас >= до) {
                  есть.add(б);
               }
            }
         }
      }

      List<class_2338> вРаботе = new ArrayList<>();
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z()) <= 48.0) {
         for (class_2338 бx : есть) {
            if (Math.hypot(бx.method_10263() + 0.5 - дом.x(), бx.method_10260() + 0.5 - дом.z()) <= 32.0) {
               вРаботе.add(бx);
            }
         }
      }

      this.слезает.addAll(наверху(who, есть));

      for (class_2338 бxx : есть) {
         if (this.слезает.contains(бxx) && !вРаботе.contains(бxx)) {
            вРаботе.add(бxx);
         }
      }

      return вРаботе;
   }

   private static List<class_2338> наверху(BoryaEntity who, List<class_2338> есть) {
      if (!who.method_24828()) {
         return List.of();
      } else {
         Set<class_2338> свои = new HashSet<>(есть);
         int ноги = class_3532.method_15357(who.method_23318() + 0.01);

         for (class_2338 б : есть) {
            if (б.method_10264() <= ноги - 1
               && б.method_10264() >= ноги - 2
               && !свои.contains(б.method_10084())
               && !(Math.abs(б.method_10263() + 0.5 - who.method_23317()) > 8.0)
               && !(Math.abs(б.method_10260() + 0.5 - who.method_23321()) > 8.0)) {
               List<class_2338> столб = new ArrayList<>();

               for (class_2338 к = б; свои.contains(к); к = к.method_10074()) {
                  столб.add(к);
               }

               if (столб.size() >= 3) {
                  return столб;
               }
            }
         }

         return List.of();
      }
   }

   private static class_2338 следующий(class_3218 мир, List<class_2338> вРаботе, Set<class_2338> свои) {
      Map<class_2338, Integer> даль = отОпоры(мир, вРаботе, свои);
      return вРаботе.stream()
         .max(Comparator.comparingInt(class_2382::method_10264).thenComparingInt(б -> даль.getOrDefault(б, Integer.MAX_VALUE)))
         .orElse(null);
   }

   private static Map<class_2338, Integer> отОпоры(class_3218 мир, List<class_2338> вРаботе, Set<class_2338> свои) {
      Map<class_2338, Integer> даль = new HashMap<>();
      ArrayDeque<class_2338> очередь = new ArrayDeque<>();
      Set<class_2338> в = new HashSet<>(вРаботе);

      for (class_2338 б : вРаботе) {
         for (class_2350 сторона : class_2350.values()) {
            class_2338 р = б.method_10093(сторона);
            if (!свои.contains(р) && !мир.method_8320(р).method_26220(мир, р).method_1110()) {
               даль.put(б, 0);
               очередь.add(б);
               break;
            }
         }
      }

      while (!очередь.isEmpty()) {
         class_2338 б = очередь.poll();

         for (class_2350 сторонаx : class_2350.values()) {
            class_2338 р = б.method_10093(сторонаx);
            if (в.contains(р) && !даль.containsKey(р)) {
               даль.put(р, даль.get(б) + 1);
               очередь.add(р);
            }
         }
      }

      return даль;
   }

   private static boolean можно(class_3218 мир, class_243 ноги, class_243 глаза, class_2338 б, Set<class_2338> дойдёт) {
      if (глаза.method_1022(class_243.method_24953(б)) > 4.5) {
         return false;
      } else if (дойдёт != null && !дойдёт.contains(окажется(мир, ноги, б, глаза.field_1351 - ноги.field_1351 + 0.2))) {
         return false;
      } else {
         return class_2338.method_49637(ноги.field_1352, ноги.field_1351 - 0.01, ноги.field_1350).equals(б)
            ? падать(мир, б) <= 3
            : (ноги.field_1351 <= б.method_10264() + 1.01 || дойдёт != null) && видно(мир, глаза, б);
      }
   }

   private static boolean видно(class_3218 мир, class_243 глаза, class_2338 б) {
      double[] к = new double[]{0.05, 0.5, 0.95};

      for (double x : к) {
         for (double y : к) {
            for (double z : к) {
               if ((x == 0.5 ? 0 : 1) + (y == 0.5 ? 0 : 1) + (z == 0.5 ? 0 : 1) != 2) {
                  class_243 точка = new class_243(б.method_10263() + x, б.method_10264() + y, б.method_10260() + z);
                  class_3965 луч = мир.method_17742(new class_3959(глаза, точка, class_3960.field_17558, class_242.field_1348, class_3726.method_16194()));
                  if (луч.method_17783() == class_240.field_1333 || луч.method_17777().equals(б)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private static int падать(class_3218 мир, class_2338 б) {
      for (int i = 1; i <= 4; i++) {
         class_2338 к = б.method_10087(i);
         if (Terrain.burning(мир, к)) {
            return Integer.MAX_VALUE;
         }

         if (!мир.method_8320(к).method_26220(мир, к).method_1110()) {
            return i;
         }
      }

      return 4;
   }

   private class_2338 место(class_3218 мир, BoryaEntity who, class_2338 б, Set<class_2338> дойдёт) {
      double рост = who.method_17682();
      double глаза = who.method_5751();
      class_2338 лучшее = null;
      double ближе = Double.MAX_VALUE;

      for (int dx = -4; dx <= 4; dx++) {
         for (int dz = -4; dz <= 4; dz++) {
            for (int dy = -4; dy <= (дойдёт != null ? 3 : 1); dy++) {
               class_2338 м = б.method_10069(dx, dy, dz);
               if (!this.неСтать.contains(м) && мир.method_22340(м) && !Terrain.wet(мир, м) && Terrain.standable(мир, м, рост)) {
                  class_243 ноги = class_243.method_24955(м);
                  if (можно(мир, ноги, ноги.method_1031(0.0, глаза, 0.0), б, дойдёт)) {
                     double д = who.method_73189().method_1025(ноги);
                     if (д < ближе) {
                        ближе = д;
                        лучшее = м;
                     }
                  }
               }
            }
         }
      }

      return лучшее;
   }

   private void оставить(BoryaEntity who, class_2338 б) {
      Set<class_2338> свои = new HashSet<>(who.постройка().блоки());
      int сколько = 0;

      for (class_2338 к = б; свои.contains(к); к = к.method_10074()) {
         who.постройка().забыть(к);
         сколько++;
      }

      McFriend.LOGGER.info("Боря: свой блок {} не достать — оставляю его и под ним, {} бл", б.method_23854(), сколько);
      this.новая();
   }

   private void отложить(BoryaEntity who, class_2338 б, long сейчас) {
      Set<class_2338> свои = new HashSet<>(who.постройка().блоки());

      for (class_2338 к = б; свои.contains(к); к = к.method_10074()) {
         this.позже.put(к, сейчас + 1200L);
      }

      McFriend.LOGGER.info("Боря: ты стоишь на моём блоке {} — минуту не трогаю", б.method_23854());
      this.новая();
   }
}
