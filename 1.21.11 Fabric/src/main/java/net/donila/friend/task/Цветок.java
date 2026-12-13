package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1304;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_3489;
import net.minecraft.class_3532;

public final class Цветок implements Task {
   static final int RANK = 11;
   static final int СМОТРЕТЬ = 10;
   static final int ДОВЕРНУТЬСЯ = 12;
   static final int ДОЛЬШЕ = 200;
   static final int ТЫ_КАЖДЫЕ = 10;
   static final int НЕ_ВОЗВРАЩАТЬСЯ = 40;
   private static final float ВЫПАДЕТ = 0.085F;
   private Цветок.Шаг шаг = Цветок.Шаг.СМОТРИТ;
   private class_1542 цветок;
   private class_1657 ты;
   private class_243 рука;
   private class_243 тыБыл;
   private int с;
   private final Посылка посылка = new Посылка();
   private int взялВ;
   private int смотритС;
   private int неИдтиДо;
   private boolean кончил;

   @Override
   public String name() {
      return "цветок";
   }

   @Override
   public int rank() {
      return 11;
   }

   @Override
   public String doing() {
      return switch (this.шаг) {
         case ИДЁТ -> "идёт к цветку";
         case СМОТРИТ -> "смотрит на цветок";
         case ГОВОРИТ -> "говорит про цветок";
      };
   }

   @Override
   public boolean claims(BoryaEntity who) {
      return who.цветы().ждёт(who.method_73183().method_75260())
         ? Цветы.свободен(who) && !who.bubble().говорит()
         : who.field_6012 >= this.неИдтиДо && Follow.стоитСТобой(who) && лежит(who) != null;
   }

   private static class_1542 лежит(BoryaEntity who) {
      class_1542 e = who.брошеноМне(s -> Цветы.вид(s) != null);
      return e != null && Цветы.вид(e.method_6983()) != null && !who.цветокМусор(e) && Pickup.лежит(e) && !Pickup.достаёт(who, e) && e.method_5739(who) <= 8.0
         ? e
         : null;
   }

   @Override
   public void begin(BoryaEntity who) {
      this.с = who.field_6012;
      this.кончил = false;
      this.ты = null;
      this.рука = null;
      this.тыБыл = null;
      if (who.цветы().ждёт(who.method_73183().method_75260())) {
         this.смотреть(who);
      } else {
         this.шаг = Цветок.Шаг.ИДЁТ;
         this.цветок = лежит(who);
         this.посылка.сброс();
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      switch (this.шаг) {
         case ИДЁТ:
            this.идёт(who);
            break;
         case СМОТРИТ:
            this.смотрит(who);
            break;
         case ГОВОРИТ:
            if (this.ты != null) {
               Gaze.глазами(who, this.ты);
            }
      }
   }

   private void идёт(BoryaEntity who) {
      if (who.цветы().ждёт(who.method_73183().method_75260())) {
         this.смотреть(who);
      } else if (this.цветок != null && this.цветок.method_5805()) {
         if (this.тыПошёл(who)) {
            this.неИдтиДо = who.field_6012 + 40;
            this.кончил = true;
         } else {
            Gaze.глазами(who, this.цветок);
            if (Pickup.достаёт(who, this.цветок)) {
               who.stop();
            } else {
               this.посылка.к(who, this.цветок.method_24515(), this.цветок.method_73189(), 1.5);
            }
         }
      }
   }

   private boolean тыПошёл(BoryaEntity who) {
      if (this.цветок.method_24921() instanceof class_1657 бросил && (who.field_6012 - this.с) % 10 == 0) {
         class_243 где = бросил.method_73189();
         boolean пошёл = this.тыБыл != null && где.method_1022(this.тыБыл) > 0.5;
         this.тыБыл = где;
         return пошёл;
      } else {
         return false;
      }
   }

   private void смотреть(BoryaEntity who) {
      who.stop();
      Цветы.Подарок первый = who.цветы().первый();
      this.шаг = Цветок.Шаг.СМОТРИТ;
      this.ты = первый.от();
      this.взялВ = who.field_6012;
      this.смотритС = -1;
      this.вРуку(who, первый.что());
      this.рука = гдеРука(who);
      who.eyes().смотреть(this.рука, false);
   }

   private void вРуку(BoryaEntity who, class_1799 что) {
      who.method_5673(class_1304.field_6171, что.method_46651(1));
      who.method_5946(class_1304.field_6171, 0.0F);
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

   private void смотрит(BoryaEntity who) {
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

   private void сказать(BoryaEntity who) {
      Цветы цветы = who.цветы();
      if (!цветы.ждёт(who.method_73183().method_75260())) {
         this.кончил = true;
      } else {
         class_2960 запасное = цветы.первый().вид();
         Цветы.Выбор выбор = цветы.выбрать(who);
         if (выбор == null) {
            this.лицо(who, запасное);
         } else {
            this.вРуку(who, выбор.вРуке());
            if (this.ты != null) {
               who.eyes().смотреть(this.ты);
            }

            if (!Remark.сказать(who, выбор.вид(), this, выбор.есть())) {
               McFriend.LOGGER.info("Боря: цветок, сказать не вышло: {}", выбор.вид().method_12832());
               this.лицо(who, запасное);
            } else {
               цветы.сказал(who, выбор);
               this.шаг = Цветок.Шаг.ГОВОРИТ;
            }
         }
      }
   }

   private void лицо(BoryaEntity who, class_2960 вид) {
      who.цветы().забыть();
      who.eyes().выходка(Цветы.лицо(вид), 1.5F);
      this.кончил = true;
   }

   @Override
   public boolean done(BoryaEntity who) {
      if (this.кончил) {
         return true;
      } else {
         return switch (this.шаг) {
            case ИДЁТ -> !who.цветы().ждёт(who.method_73183().method_75260())
               && (this.цветок == null || !this.цветок.method_5805() || who.field_6012 - this.с > 200 || this.цветок.method_5739(who) > 12.0);
            case СМОТРИТ -> false;
            case ГОВОРИТ -> !who.bubble().моя(this);
         };
      }
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.шаг == Цветок.Шаг.ИДЁТ) {
         who.stop();
         Gaze.отпустить(who, this.цветок);
      }

      who.цветы().забыть();
      убратьИзРуки(who);
      Gaze.отпустить(who, this.рука);
      Gaze.отпустить(who, this.ты);
      this.цветок = null;
      this.ты = null;
      this.рука = null;
   }

   public static void убратьИзРуки(BoryaEntity who) {
      if (who.method_6079().method_31573(class_3489.field_58042)) {
         who.method_5673(class_1304.field_6171, class_1799.field_8037);
         who.method_5946(class_1304.field_6171, 0.085F);
      }
   }

   private static enum Шаг {
      ИДЁТ,
      СМОТРИТ,
      ГОВОРИТ;
   }
}
