package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_3489;
import net.minecraft.class_3532;

public final class Получил implements Task {
   static final int RANK = 11;
   static final int СМОТРЕТЬ = 10;
   static final int ДОВЕРНУТЬСЯ = 12;
   static final int ЖДЁТ = 60;
   private static final float ВЫПАДЕТ = 0.085F;
   private Получил.Шаг шаг = Получил.Шаг.СМОТРИТ;
   private class_1657 ты;
   private class_243 рука;
   private int взялВ;
   private int смотритС;
   private boolean кончил;

   static boolean можно(BoryaEntity who) {
      return Цветы.свободен(who) || Follow.самСтоит(who) || who.tasks().current() instanceof Wood || who.tasks().current() instanceof Получил;
   }

   @Override
   public String name() {
      return "получил";
   }

   @Override
   public int rank() {
      return 11;
   }

   @Override
   public String doing() {
      return this.шаг == Получил.Шаг.СМОТРИТ ? "смотрит, что дали" : "говорит спасибо";
   }

   @Override
   public boolean claims(BoryaEntity who) {
      Снаряжение.Получено дали = who.снаряжение().получено();
      if (дали == null) {
         return false;
      } else if (who.method_73183().method_75260() - дали.когда() > 60L) {
         who.снаряжение().забытьПолученное();
         who.ответить(дали.вид(), дали.от(), дали.метки());
         return false;
      } else {
         return можно(who) && !who.bubble().говорит();
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      Снаряжение.Получено дали = who.снаряжение().получено();
      this.шаг = Получил.Шаг.СМОТРИТ;
      this.кончил = дали == null;
      this.ты = null;
      this.рука = null;
      if (дали != null) {
         who.stop();
         this.ты = дали.от();
         this.взялВ = who.field_6012;
         this.смотритС = -1;
         who.method_5673(class_1304.field_6171, дали.что().method_46651(1));
         who.method_5946(class_1304.field_6171, 0.0F);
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
      if (this.шаг == Получил.Шаг.ГОВОРИТ) {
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
            this.сказать(who);
         }
      }
   }

   private void сказать(BoryaEntity who) {
      Снаряжение.Получено дали = who.снаряжение().получено();
      who.снаряжение().забытьПолученное();
      if (дали == null) {
         this.кончил = true;
      } else {
         if (this.ты != null) {
            who.eyes().смотреть(this.ты);
         }

         if (!Remark.сказать(who, дали.вид(), this, дали.метки())) {
            this.кончил = true;
         } else {
            this.шаг = Получил.Шаг.ГОВОРИТ;
         }
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил || this.шаг == Получил.Шаг.ГОВОРИТ && !who.bubble().моя(this);
   }

   @Override
   public void end(BoryaEntity who) {
      убратьИзРуки(who);
      Gaze.отпустить(who, this.рука);
      Gaze.отпустить(who, this.ты);
      this.ты = null;
      this.рука = null;
   }

   public static void убратьИзРуки(BoryaEntity who) {
      class_1799 в = who.method_6079();
      if (в.method_31573(class_3489.field_42611) || в.method_31573(class_3489.field_42612) || Инструменты.род(в) != null) {
         who.method_5673(class_1304.field_6171, class_1799.field_8037);
         who.method_5946(class_1304.field_6171, 0.085F);
      }
   }

   private static enum Шаг {
      СМОТРИТ,
      ГОВОРИТ;
   }
}
