package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1799;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;

final class НоваяКирка implements Task, Мастерит {
   static final int RANK = 12;
   static final double ЗЛЫЕ_РЯДОМ = 10.0;
   private long пробовалЗа = Long.MIN_VALUE;
   private ДеревянныеВещи.Заказ какую;
   private class_2338 верстак;
   private Мастерская мастерская;
   private boolean кончил;

   @Override
   public String name() {
      return "делает кирку";
   }

   @Override
   public String doing() {
      return (this.какую == null ? "" : this.какую.имя()) + (this.верстак == null ? "" : ", верстак " + this.верстак.method_23854());
   }

   @Override
   public int rank() {
      return 12;
   }

   @Override
   public class_1799 мастерит() {
      return this.мастерская != null ? this.мастерская.мастерит() : (this.какую == null ? class_1799.field_8037 : new class_1799(this.какую.предмет()));
   }

   static ДеревянныеВещи.Заказ какую(BoryaEntity who) {
      ДеревянныеВещи.Дерево д = ДеревянныеВещи.вМешке(who);

      for (ДеревянныеВещи.Ступень с : new ДеревянныеВещи.Ступень[]{ДеревянныеВещи.Ступень.КАМЕНЬ, ДеревянныеВещи.Ступень.ДЕРЕВО}) {
         ДеревянныеВещи.Заказ з = new ДеревянныеВещи.Заказ(ДеревянныеВещи.Вещь.КИРКА, с);
         if (ДеревянныеВещи.умеет(з.вещь(), с) && ДеревянныеВещи.хватит(д, List.of(з), false) && ДеревянныеВещи.камняУНего(who) >= з.камня()) {
            return з;
         }
      }

      return null;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218
         && ДеревянныеВещи.наборНужен()
         && !who.естьКирка()
         && !who.method_6113()
         && !who.method_5799()
         && !who.вОбмороке()
         && !who.ordered()) {
         long когда = who.кирка().сломаласьВ;
         if (когда < 0L || когда == this.пробовалЗа || who.tasks().current() instanceof Fear || who.враги().рядом(who, 10.0)) {
            return false;
         } else if (ДеревянныеВещи.верстакВМешке(who) && (this.какую = какую(who)) != null) {
            return true;
         } else {
            this.пробовалЗа = когда;
            McFriend.LOGGER
               .info(
                  "Боря: кирка сломалась — новую на месте сделать не из чего (верстак {}, палок {}, досок {}, камня {})",
                  new Object[]{
                     ДеревянныеВещи.верстакВМешке(who),
                     ДеревянныеВещи.вМешке(who).палок(),
                     ДеревянныеВещи.вМешке(who).вДосках(),
                     ДеревянныеВещи.камняУНего(who)
                  }
               );
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.кончил = false;
      this.мастерская = null;
      this.верстак = null;
      this.пробовалЗа = who.кирка().сломаласьВ;
      if (who.method_73183() instanceof class_3218 мир && this.какую != null) {
         who.stop();
         class_2338 где = ДеревянныеВещи.гдеПоставить(мир, who, who.method_24515());
         if (где != null && ДеревянныеВещи.поставитьВерстак(who, мир, где)) {
            this.верстак = где;
            this.мастерская = new Мастерская(где, List.of(this.какую));
            this.мастерская.безФразы = true;
            if (ДеревянныеВещи.тыРядом(who) != null) {
               Remark.сказать(who, Lines.КАМЕНЬ_КИРКА_ТУТ, this);
            }

            McFriend.LOGGER.info("Боря: кирка сломалась — ставлю верстак {} и делаю {} на месте", где.method_23854(), this.какую.имя());
         } else {
            McFriend.LOGGER.info("Боря: кирка сломалась — верстак поставить негде, новую на месте не делаю");
            this.кончил = true;
         }
      } else {
         this.кончил = true;
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!(who.method_73183() instanceof class_3218 мир && !this.кончил && this.мастерская != null)) {
         this.кончил = true;
      } else if (this.мастерская.тик(who, мир, this)) {
         McFriend.LOGGER
            .info("Боря: кирка — на месте сделал {}{}", this.мастерская.сделал, this.мастерская.почему.isEmpty() ? "" : ", " + this.мастерская.почему);
         this.мастерская = null;
         this.забрать(who, мир);
         this.кончил = true;
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.мастерская != null) {
         this.мастерская.бросить(who);
         this.мастерская = null;
      }

      if (who.method_73183() instanceof class_3218 мир) {
         this.забрать(who, мир);
      }

      this.какую = null;
   }

   private void забрать(BoryaEntity who, class_3218 мир) {
      if (this.верстак != null && мир.method_8320(this.верстак).method_27852(class_2246.field_9980)) {
         if (this.верстак.method_19770(who.method_73189()) <= 36.0) {
            Gaze.глазами(who, class_243.method_24953(this.верстак));
            ДеревянныеВещи.забратьВерстак(who, мир, this.верстак);
         } else {
            who.запасДерева().уличныйВерстак(this.верстак);
         }

         this.верстак = null;
      } else {
         this.верстак = null;
      }
   }
}
