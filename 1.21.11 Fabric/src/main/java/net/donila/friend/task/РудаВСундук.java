package net.donila.friend.task;

import java.util.LinkedHashMap;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2614;
import net.minecraft.class_3218;
import net.minecraft.class_3532;

public final class РудаВСундук implements Task {
   static final int RANK = 1;
   static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
   static final int НЕТ_СУНДУКА = 200;
   static final double ДАЛЬ = 64.0;
   static final int ДОЙТИ = 1200;
   static final int У_СУНДУКА = 10;
   static final int СУНДУКОВ = 4;
   private class_2338 решено;
   private long смотрелВ = -4611686018427387904L;
   private boolean кончил;
   private class_2338 сундук;
   private class_2338 открыт;
   private int шаг;
   private long паузаДо;
   private long с;
   private int trip = -1;
   private int послалВ = -1073741824;
   private int сундуков;
   private int положено;

   @Override
   public String name() {
      return "кладёт руду в сундук";
   }

   @Override
   public String doing() {
      return this.сундук == null ? "" : "сундук " + this.сундук.method_23854();
   }

   @Override
   public int rank() {
      return 1;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else if (Кирка.умеет()
         && !who.ordered()
         && !who.method_6113()
         && !who.method_5799()
         && !who.вОбмороке()
         && who.method_73183() instanceof class_3218 мир) {
         Task сейчас = who.tasks().current();
         if (сейчас != null && !(сейчас instanceof NothingToDo) && !(сейчас instanceof HomeIdle)) {
            return false;
         } else {
            long t = мир.method_75260();
            if (t - this.смотрелВ < 40L) {
               return this.решено != null;
            } else {
               this.смотрелВ = t;
               this.решено = null;
               if (who.дом().дом() != null && who.запасБлоков().уСвоегоДома(who) && !нести(who).isEmpty()) {
                  this.решено = сундук(who, мир);
                  if (this.решено == null) {
                     this.смотрелВ = t + 200L;
                  }

                  return this.решено != null;
               } else {
                  return false;
               }
            }
         }
      } else {
         return false;
      }
   }

   static Map<class_1792, Integer> нести(BoryaEntity who) {
      Map<class_1792, Integer> есть = new LinkedHashMap<>();
      class_1263 мешок = who.bag();

      for (int i = 0; i < мешок.method_5439(); i++) {
         class_1799 s = мешок.method_5438(i);
         if (ПодЗемлёй.рудное(s)) {
            есть.merge(s.method_7909(), s.method_7947(), Integer::sum);
         }
      }

      есть.replaceAll((что, n) -> n - who.подЗемлёй().твоей(что));
      есть.values().removeIf(n -> n <= 0);
      ЖелезныеВещи.оставитьСебе(who, есть);
      return есть;
   }

   static class_2338 сундук(BoryaEntity who, class_3218 мир) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && !(Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z()) > 88.0)) {
         Map<class_1792, Integer> руда = нести(who);
         if (руда.isEmpty()) {
            return null;
         } else {
            int cx = class_3532.method_15357(дом.x());
            int cz = class_3532.method_15357(дом.z());
            class_2338 лучший = null;
            int лучшийРод = Integer.MAX_VALUE;
            double ближе = 4096.0;

            for (class_2338 p : class_2338.method_10094(cx - 24, дом.низ() - 1, cz - 24, cx + 24, дом.верх() + 1, cz + 24)) {
               if (мир.method_8477(p) && мир.method_8320(p).method_26204() instanceof class_2281 && !Box.trapped(мир, p) && BoryaBed.вДоме(дом, p)) {
                  double d = who.method_5707(class_243.method_24953(p));
                  if (!(d > 4096.0)) {
                     class_1263 ящик = Box.at(мир, p);
                     if (ящик != null && местоЕсть(ящик, руда)) {
                        int род = род(ящик, руда);
                        if (род < 3 && (род < лучшийРод || род == лучшийРод && d < ближе)) {
                           лучший = p.method_10062();
                           лучшийРод = род;
                           ближе = d;
                        }
                     }
                  }
               }
            }

            return лучший;
         }
      } else {
         return null;
      }
   }

   static int род(class_1263 ящик, Map<class_1792, Integer> руда) {
      int род = ящик.method_5442() ? 2 : 3;

      for (int i = 0; i < ящик.method_5439(); i++) {
         class_1799 s = ящик.method_5438(i);
         if (!s.method_7960()) {
            if (руда.containsKey(s.method_7909())) {
               return 0;
            }

            if (ПодЗемлёй.рудное(s)) {
               род = 1;
            }
         }
      }

      return род;
   }

   static boolean местоЕсть(class_1263 ящик, Map<class_1792, Integer> руда) {
      for (int i = 0; i < ящик.method_5439(); i++) {
         class_1799 s = ящик.method_5438(i);
         if (s.method_7960() || руда.containsKey(s.method_7909()) && s.method_7947() < s.method_7914()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void begin(BoryaEntity who) {
      this.кончил = this.решено == null;
      this.сундук = this.решено;
      this.решено = null;
      this.шаг = 0;
      this.с = who.method_73183().method_75260();
      this.trip = -1;
      this.послалВ = -1073741824;
      this.сундуков = 1;
      this.положено = 0;
      if (!this.кончил) {
         McFriend.LOGGER.info("Боря: дома — несу руду в сундук {}: {}", this.сундук.method_23854(), нести(who));
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && who.method_73183() instanceof class_3218 мир) {
         long var9 = мир.method_75260();
         if (this.сундук == null || !(мир.method_8320(this.сундук).method_26204() instanceof class_2281)) {
            this.дальше(who, мир);
         } else if (this.шаг == 0) {
            double dx = who.method_23317() - (this.сундук.method_10263() + 0.5);
            double dz = who.method_23321() - (this.сундук.method_10260() + 0.5);
            if (Math.hypot(dx, dz) <= 1.8 && Math.abs(who.method_23318() - this.сундук.method_10264()) < 2.5) {
               this.стоп(who);
               Box.open(мир, this.сундук);
               this.открыт = this.сундук;
               Gaze.глазами(who, class_243.method_24953(this.сундук));
               this.шаг = 1;
               this.паузаДо = var9 + 10L;
            } else if (var9 - this.с > 1200L) {
               McFriend.LOGGER.info("Боря: дома — до сундука {} с рудой не дошёл", this.сундук.method_23854());
               this.кончил = true;
            } else {
               if (who.field_6012 - this.послалВ >= 20) {
                  this.послалВ = who.field_6012;
                  if (who.sendTo(this.сундук)) {
                     this.trip = who.trip();
                  }
               }
            }
         } else {
            Gaze.глазами(who, class_243.method_24953(this.сундук));
            if (var9 >= this.паузаДо) {
               if (this.шаг == 1) {
                  class_1263 ящик = Box.at(мир, this.сундук);
                  int n = ящик == null ? 0 : положить(who, ящик);
                  this.положено += n;
                  McFriend.LOGGER.info("Боря: дома — положил руду в сундук {}: {} шт.", this.сундук.method_23854(), n);
                  who.method_6104(class_1268.field_5808);
                  this.шаг = 2;
                  this.паузаДо = var9 + 10L;
               } else {
                  this.закрыть(мир);
                  this.дальше(who, мир);
               }
            }
         }
      }
   }

   private void дальше(BoryaEntity who, class_3218 мир) {
      this.закрыть(мир);
      if (this.сундуков < 4 && !нести(who).isEmpty()) {
         class_2338 другой = сундук(who, мир);
         if (другой != null && !другой.equals(this.сундук)) {
            this.сундук = другой;
            this.сундуков++;
            this.шаг = 0;
            this.с = мир.method_75260();
            this.послалВ = -1073741824;
         } else {
            this.кончил = true;
         }
      } else {
         this.кончил = true;
      }
   }

   static int положить(BoryaEntity who, class_1263 ящик) {
      Map<class_1792, Integer> нести = нести(who);
      class_1263 мешок = who.bag();
      int положил = 0;

      for (int i = 0; i < мешок.method_5439(); i++) {
         class_1799 s = мешок.method_5438(i);
         Integer можно = s.method_7960() ? null : нести.get(s.method_7909());
         if (можно != null && можно > 0) {
            int сколько = Math.min(можно, s.method_7947());
            class_1799 кладу = s.method_46651(сколько);
            class_1799 не = class_2614.method_11260(мешок, ящик, кладу, class_2350.field_11036);
            int легло = сколько - не.method_7947();
            if (легло > 0) {
               s.method_7934(легло);
               мешок.method_5447(i, s.method_7960() ? class_1799.field_8037 : s);
               нести.put(кладу.method_7909(), можно - легло);
               who.кирка().отдал(кладу.method_7909(), легло);
               положил += легло;
            }
         }
      }

      ящик.method_5431();
      мешок.method_5431();
      return положил;
   }

   private void стоп(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      this.trip = -1;
   }

   private void закрыть(class_3218 мир) {
      if (this.открыт != null) {
         Box.close(мир, this.открыт);
         this.открыт = null;
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   @Override
   public void end(BoryaEntity who) {
      this.стоп(who);
      if (who.method_73183() instanceof class_3218 мир) {
         this.закрыть(мир);
      }

      this.сундук = null;
      this.смотрелВ = who.method_73183().method_75260();
   }
}
