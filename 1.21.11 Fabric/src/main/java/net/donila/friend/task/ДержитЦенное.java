package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_3532;

public final class ДержитЦенное implements Task {
   static final int RANK = 11;
   private static final float ВЫПАДЕТ = 0.085F;
   private ДержитЦенное.Шаг шаг = ДержитЦенное.Шаг.СМОТРИТ;
   private Ценности.Подарок подарок;
   private class_1657 ты;
   private class_243 рука;
   private class_1799 былоВЛевой = class_1799.field_8037;
   private boolean держит;
   private int взялВ;
   private int смотритС;
   private boolean кончил;

   @Override
   public String name() {
      return "ценное";
   }

   @Override
   public int rank() {
      return 11;
   }

   @Override
   public String doing() {
      return this.шаг == ДержитЦенное.Шаг.СМОТРИТ ? "смотрит, что дали" : "говорит про ценное";
   }

   @Override
   public boolean claims(BoryaEntity who) {
      return who.tasks().current() instanceof ДержитЦенное
         ? true
         : (Цветы.свободен(who) || Follow.самСтоит(who)) && !who.bubble().говорит() && who.ценности().первый(who) != null;
   }

   @Override
   public void begin(BoryaEntity who) {
      this.шаг = ДержитЦенное.Шаг.СМОТРИТ;
      this.кончил = false;
      this.держит = false;
      this.былоВЛевой = class_1799.field_8037;
      this.подарок = who.ценности().первый(who);
      if (this.подарок == null) {
         this.кончил = true;
      } else {
         who.stop();
         this.ты = this.подарок.от();
         this.взялВ = who.field_6012;
         this.смотритС = -1;
         this.былоВЛевой = who.method_6079();
         who.method_5673(class_1304.field_6171, this.подарок.вещь().method_46651(1));
         who.method_5946(class_1304.field_6171, 0.0F);
         this.держит = true;
         who.показывать(true);
         this.рука = гдеРука(who);
         who.eyes().смотреть(this.рука, false);
      }
   }

   private static class_243 гдеРука(BoryaEntity who) {
      float угол = who.field_6283 * (float) (Math.PI / 180.0);
      double вперёд = 0.55;
      double влево = 0.3;
      return new class_243(
         who.method_23317() - class_3532.method_15374(угол) * вперёд + class_3532.method_15362(угол) * влево,
         who.method_23318() + who.method_17682() * 0.58,
         who.method_23321() + class_3532.method_15362(угол) * вперёд + class_3532.method_15374(угол) * влево
      );
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил) {
         if (this.шаг == ДержитЦенное.Шаг.ГОВОРИТ) {
            if (this.ты != null) {
               Gaze.глазами(who, this.ты);
            }
         } else {
            if (this.смотритС < 0) {
               if (!who.eyes().наЦели() && who.field_6012 - this.взялВ < 12) {
                  return;
               }

               this.смотритС = who.field_6012;
            }

            if (who.field_6012 - this.смотритС >= 10) {
               if (this.ты != null) {
                  who.eyes().смотреть(this.ты);
               }

               Ценности ц = who.ценности();
               if (!Remark.сказать(who, Ценности.вид(this.подарок), this, Ценности.метки(this.подарок), Ценности.метки(this.подарок))) {
                  ц.забыть(this.подарок);
                  this.кончил = true;
               } else {
                  ц.сказал(this.подарок, who.method_73183().method_75260());
                  this.шаг = ДержитЦенное.Шаг.ГОВОРИТ;
               }
            }
         }
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил || this.шаг == ДержитЦенное.Шаг.ГОВОРИТ && !who.bubble().моя(this);
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.держит) {
         this.держит = false;
         who.показывать(false);
         who.method_5673(class_1304.field_6171, this.былоВЛевой);
         who.method_5946(class_1304.field_6171, 0.085F);
         this.былоВЛевой = class_1799.field_8037;
      }

      Gaze.отпустить(who, this.рука);
      Gaze.отпустить(who, this.ты);
      this.ты = null;
      this.рука = null;
      this.подарок = null;
   }

   private static enum Шаг {
      СМОТРИТ,
      ГОВОРИТ;
   }
}
