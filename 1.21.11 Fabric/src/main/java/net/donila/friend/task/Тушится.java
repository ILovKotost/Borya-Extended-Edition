package net.donila.friend.task;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.class_1937;
import net.minecraft.class_2338;

public final class Тушится implements Task {
   static final int RANK = 57;
   static final int ШАГОВ = 8;
   static final int ВНИЗ = 3;
   static final double ЗЛОЙ_БЛИЖЕ = 8.0;
   private static final double НАИСКОСЬ = Math.sqrt(2.0);
   static final int ИСКАТЬ_КАЖДЫЕ = 5;
   static final int БЕЖАТЬ = 160;
   static final int НЕ_ИСКАТЬ = 60;
   private class_2338 куда;
   private boolean подДождь;
   private int с;
   private int искалВ = -1073741824;
   private class_2338 нашёл;
   private int неИскатьДо;
   private boolean кончил;

   @Override
   public String name() {
      return "тушится";
   }

   @Override
   public int rank() {
      return 57;
   }

   @Override
   public String doing() {
      return this.подДождь ? "горит, бежит под дождь" : "горит, бежит в воду";
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.method_5809()
         && !who.method_5799()
         && !who.method_5771()
         && !who.method_6113()
         && !who.вОбмороке()
         && !who.method_5765()
         && who.field_6012 >= this.неИскатьДо) {
         Task дело = who.tasks().current();
         if (!(дело instanceof Fight)
            && !who.дерётсяСейчас()
            && !(дело instanceof Foe foe && !foe.провожают())
            && !(дело instanceof Faint)
            && !(дело instanceof Fallen)
            && !(дело instanceof Замурован)
            && who.враги().нацелился(who) == null
            && who.враги().ближний(who, 8.0) == null) {
            if (who.field_6012 - this.искалВ >= 5) {
               this.искалВ = who.field_6012;
               this.нашёл = куда(who);
            }

            return this.нашёл != null;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   static class_2338 куда(BoryaEntity who) {
      class_1937 мир = who.method_73183();
      double рост = who.method_17682();
      boolean дождь = мир.method_8419();
      class_2338 старт = who.method_24515();
      PriorityQueue<Тушится.Путь> очередь = new PriorityQueue<>((а, б) -> Double.compare(а.блоков(), б.блоков()));
      Map<class_2338, Double> лучше = new HashMap<>();
      очередь.add(new Тушится.Путь(старт, 0.0));
      лучше.put(старт, 0.0);

      while (!очередь.isEmpty()) {
         Тушится.Путь п = очередь.poll();
         class_2338 где = п.где();
         if (!(п.блоков() > лучше.getOrDefault(где, Double.MAX_VALUE))) {
            if (п.блоков() > 0.0 && (Terrain.wet(мир, где) || дождь && мир.method_8520(где.method_10084()))) {
               return где;
            }

            for (int dx = -1; dx <= 1; dx++) {
               for (int dz = -1; dz <= 1; dz++) {
                  if (dx != 0 || dz != 0) {
                     boolean наискось = dx != 0 && dz != 0;
                     if (!наискось || свободно(мир, где.method_10069(dx, 0, 0)) && свободно(мир, где.method_10069(0, 0, dz))) {
                        double блоков = п.блоков() + (наискось ? НАИСКОСЬ : 1.0);
                        class_2338 рядом = блоков <= 8.0 ? следующая(мир, где.method_10069(dx, 0, dz), рост) : null;
                        if (рядом != null && блоков < лучше.getOrDefault(рядом, Double.MAX_VALUE)) {
                           лучше.put(рядом, блоков);
                           очередь.add(new Тушится.Путь(рядом, блоков));
                        }
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   private static boolean свободно(class_1937 мир, class_2338 клетка) {
      return Terrain.passable(мир, клетка) && Terrain.passable(мир, клетка.method_10084());
   }

   private static class_2338 следующая(class_1937 мир, class_2338 клетка, double рост) {
      if (годится(мир, клетка, рост)) {
         return клетка;
      } else if (Terrain.passable(мир, клетка.method_10086(2)) && годится(мир, клетка.method_10084(), рост)) {
         return клетка.method_10084();
      } else if (!Terrain.passable(мир, клетка)) {
         return null;
      } else {
         for (int вниз = 1; вниз <= 3; вниз++) {
            class_2338 ниже = клетка.method_10087(вниз);
            if (годится(мир, ниже, рост)) {
               return ниже;
            }

            if (!Terrain.passable(мир, ниже)) {
               return null;
            }
         }

         return null;
      }
   }

   private static boolean годится(class_1937 мир, class_2338 ноги, double рост) {
      return Terrain.wet(мир, ноги) && Terrain.passable(мир, ноги.method_10084()) || Terrain.standable(мир, ноги, рост);
   }

   @Override
   public void begin(BoryaEntity who) {
      this.с = who.field_6012;
      this.кончил = false;
      this.куда = this.нашёл != null ? this.нашёл : куда(who);
      if (this.куда == null) {
         this.кончил = true;
      } else {
         this.подДождь = !Terrain.wet(who.method_73183(), this.куда);
         who.вплавь(true);
         if (!who.sendTo(this.куда)) {
            this.кончил = true;
            this.неИскатьДо = who.field_6012 + 60;
         } else {
            McFriend.LOGGER.info("Боря: горю — бегу {} {}", this.подДождь ? "под дождь" : "в воду", this.куда.method_23854());
         }
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!who.method_5809()) {
         McFriend.LOGGER.info("Боря: потушился за {} тиков{}", who.field_6012 - this.с, who.method_5799() ? ", в воде" : "");
         this.кончил = true;
      } else {
         if (who.field_6012 - this.с > 160) {
            McFriend.LOGGER.info("Боря: горю — к {} не добежал за {} с, бросаю", this.куда.method_23854(), 8);
            this.кончил = true;
            this.неИскатьДо = who.field_6012 + 60;
         }
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил || !who.method_5809();
   }

   @Override
   public void end(BoryaEntity who) {
      who.вплавь(false);
      who.stop();
      this.куда = null;
      this.нашёл = null;
   }

   private record Путь(class_2338 где, double блоков) {
   }
}
