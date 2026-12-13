package net.donila.friend.task;

import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_2960;
import net.minecraft.class_3218;

public final class TiredTalk {
   public static final double ЗЕВАЕТ = 5.0;
   static final double РЯДОМ = 16.0;
   static final int УТРОМ_ЧЕРЕЗ = 100;
   static final int УТРОМ_РАЗБРОС = 100;
   private class_2960 утроВид;
   private long утроВ;

   public void утром(BoryaEntity who, class_2960 вид) {
      long сейчас = who.method_73183().method_75260();
      this.утроВид = вид;
      this.утроВ = сейчас + 100L + who.method_59922().method_43048(101);
      if (Lines.НЕ_ВЫСПАЛСЯ.equals(вид)) {
         who.said().сказал(Lines.УСТАЛ, сейчас);
      }
   }

   private void утроСказать(BoryaEntity who) {
      class_2960 вид = this.утроВид;
      this.утроВид = null;
      Task дело = who.tasks().current();
      if (!who.method_6113()
         && !who.вОбмороке()
         && !(дело instanceof Boom)
         && !(дело instanceof Fear)
         && !(дело instanceof Foe)
         && !(дело instanceof Fight)
         && !(дело instanceof Fallen)) {
         Remark.сказать(who, вид, null);
      }
   }

   public void tick(BoryaEntity who) {
      if (this.утроВид != null && who.method_73183().method_75260() >= this.утроВ) {
         this.утроСказать(who);
      }

      if (who.field_6012 % 20 == 0 && !who.method_6113() && !who.вОбмороке() && !(who.meters().value("энергия") >= 5.0) && !who.bubble().говорит()) {
         Task дело = who.tasks().current();
         if (!(дело instanceof Boom)
            && !(дело instanceof Fear)
            && !(дело instanceof Tell)
            && !(дело instanceof Ashore)
            && !(дело instanceof Faint)
            && !(дело instanceof Foe)
            && !(дело instanceof Fallen)) {
            double сил = who.meters().value("энергия");
            if (!who.method_5799() || !(сил <= 1.0) || !this.вместо(who, Lines.В_ВОДЕ_БЕЗ_СИЛ)) {
               if (!(дело instanceof Sleep)) {
                  if (who.switched("ходить за мной")
                     || !(who.method_73183() instanceof class_3218 мир0 && Sleep.ночь(мир0) && Sleep.кудаЛечь(мир0, who) != null)) {
                     if (!Tiredness.безСил(who)
                        || !who.шахта().заперта()
                        || !(
                           who.method_73183() instanceof class_3218 мирШ
                              && мирШ.method_18460(who, 16.0) != null
                              && Sleep.кроватьВШахте(мирШ, who) == null
                              && this.вместо(who, Lines.ШАХТА_БЕЗ_СИЛ)
                        )) {
                        if (!Tiredness.устал(who)
                           || who.шахта().заперта()
                           || !(
                              who.method_73183() instanceof class_3218 мир
                                 && мир.method_18460(who, 16.0) != null
                                 && Sleep.кудаЛечь(мир, who) == null
                                 && this.вместо(
                                    who,
                                    who.дом().дом() == null ? Lines.НЕТ_ДОМА : Lines.НЕТ_КРОВАТИ,
                                    Sleep.домОченьДалеко(who) ? Set.of("дом далеко") : Set.of("кровати нет")
                                 )
                           )) {
                           if (Tiredness.устал(who) && who.switched("ходить за мной")) {
                              if (who.method_73183() instanceof class_3218 мир3 && мир3.method_18460(who, 16.0) != null) {
                                 this.вместо(who, Lines.УСТАЛ_ЗА_ТОБОЙ);
                              }
                           } else if (who.ждётНочиУ() == null
                              || !(who.method_73183() instanceof class_3218 мир2 && мир2.method_18460(who, 16.0) != null && this.вместо(who, Lines.ЖДУ_НОЧИ))) {
                              Remark.сказать(who, Lines.УСТАЛ, this);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private boolean вместо(BoryaEntity who, class_2960 вид) {
      return this.вместо(who, вид, Set.of());
   }

   private boolean вместо(BoryaEntity who, class_2960 вид, Set<String> есть) {
      if (!Remark.сказать(who, вид, this, есть)) {
         return false;
      } else {
         who.said().сказал(Lines.УСТАЛ, who.method_73183().method_75260());
         return true;
      }
   }
}
