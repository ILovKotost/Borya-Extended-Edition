package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1268;
import net.minecraft.class_1277;
import net.minecraft.class_1304;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1748;
import net.minecraft.class_1799;
import net.minecraft.class_2244;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_3218;

public final class ПослеСна implements Task {
   static final int RANK = 12;
   static final double БЛИЖЕ = 3.0;
   static final int ПЕШКОМ = 300;
   static final long ЖИВЁТ = 2400L;
   static final double ЗА_СПИНОЙ = 6.0;
   private class_1657 ты;
   private int с;
   private final Посылка посылка = new Посылка();
   private int trip = -1;
   private boolean кончил;
   private boolean вРуке;

   @Override
   public String name() {
      return "после сна в шахте";
   }

   @Override
   public String doing() {
      return "несёт тебе кровать";
   }

   @Override
   public int rank() {
      return 12;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else if (!who.method_6113() && !who.вОбмороке() && who.method_73183() instanceof class_3218 мир) {
         Кирка к = who.кирка();
         boolean проснулся = к.проснулсяВ >= 0L && мир.method_75260() - к.проснулсяВ <= 2400L;
         if (!проснулся && к.проснулсяВ >= 0L) {
            к.проснулсяВ = -1L;
         }

         return (к.несётКровать && естьКровать(who) || проснулся) && Кирка.ты(мир, who, 512.0) != null;
      } else {
         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.кончил = false;
      this.с = who.field_6012;
      this.посылка.сброс();
      this.trip = -1;
      this.вРуке = false;
      if (!(who.method_73183() instanceof class_3218 мир)) {
         this.кончил = true;
      } else {
         Кирка var4 = who.кирка();
         this.ты = Кирка.ты(мир, who, 512.0);
         if (!var4.несётКровать) {
            var4.проснулсяВ = -1L;
            if (var4.тыБылТут || this.ты == null) {
               if (this.ты != null) {
                  Remark.сказать(who, Lines.СОН_ТЫ_ТУТ, null);
               }

               McFriend.LOGGER.info("Боря: сон в шахте — проснулся, ты рядом: кровать оставил");
               this.кончил = true;
               return;
            }

            if (!this.снять(who, мир, var4.кроватьПослеСна)) {
               McFriend.LOGGER.info("Боря: сон в шахте — проснулся, тебя нет, а кровати уже нет: иду к тебе");
               this.кончил = true;
               return;
            }

            var4.несётКровать = true;
         }

         this.показать(who);
         McFriend.LOGGER.info("Боря: сон в шахте — несу тебе кровать, ты в {} бл", String.format(Locale.ROOT, "%.0f", who.method_5739(this.ты)));
         if (who.method_5739(this.ты) > 60.0) {
            this.перенестись(who);
         }
      }
   }

   static boolean естьКровать(BoryaEntity who) {
      for (int i = 0; i < who.bag().method_5439(); i++) {
         if (who.bag().method_5438(i).method_7909() instanceof class_1748) {
            return true;
         }
      }

      return false;
   }

   static class_2338 изголовье(class_2338 где, class_2680 s) {
      return s.method_11654(class_2244.field_9967) == class_2742.field_12560
         ? где.method_10062()
         : где.method_10093((class_2350)s.method_11654(class_2244.field_11177)).method_10062();
   }

   private boolean снять(BoryaEntity who, class_3218 мир, class_2338 где) {
      if (где != null && мир.method_8320(где).method_26204() instanceof class_2244) {
         class_2680 s = мир.method_8320(где);
         class_2338 голова = изголовье(где, s);
         class_2680 г = мир.method_8320(голова);
         if (г.method_26204() instanceof class_2244 && !голова.equals(who.кровать().где())) {
            class_1799 кровать = new class_1799(г.method_26204());
            if (who.bag() instanceof class_1277 мешок && мешок.method_27070(кровать)) {
               class_2338 ноги = голова.method_10093(((class_2350)г.method_11654(class_2244.field_11177)).method_10153());
               class_2680 н = мир.method_8320(ноги);
               who.method_6104(class_1268.field_5808);
               мир.method_8651(голова, false, who);
               if (н.method_26204() instanceof class_2244) {
                  мир.method_20290(2001, ноги, class_2248.method_9507(н));
                  if (мир.method_8320(ноги).method_26204() instanceof class_2244) {
                     мир.method_8650(ноги, false);
                  }
               }

               мешок.method_5491(кровать);
               McFriend.LOGGER.info("Боря: сон в шахте — снял кровать {}, несу тебе", голова.method_23854());
               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void показать(BoryaEntity who) {
      for (int i = 0; i < who.bag().method_5439(); i++) {
         class_1799 s = who.bag().method_5438(i);
         if (s.method_7909() instanceof class_1748) {
            who.method_5673(class_1304.field_6171, s.method_46651(1));
            who.method_5946(class_1304.field_6171, 0.0F);
            this.вРуке = true;
            return;
         }
      }
   }

   private void убрать(BoryaEntity who) {
      if (this.вРуке && who.method_6079().method_7909() instanceof class_1748) {
         who.method_5673(class_1304.field_6171, class_1799.field_8037);
         who.method_5946(class_1304.field_6171, 0.085F);
      }

      this.вРуке = false;
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && this.ты != null) {
         if (!this.ты.method_5805()) {
            this.кончил = true;
         } else if (who.method_5739(this.ты) <= 3.0) {
            who.stop();
            Gaze.at(who, this.ты.method_33571());
            Remark.сказать(who, Lines.СОН_ТЫ_НЕДАЛЕКО, null);
            this.кинуть(who);
         } else if (who.field_6012 - this.с <= 300 && !(who.method_5739(this.ты) > 60.0) || !this.перенестись(who)) {
            if (this.посылка.пора(who, this.ты.method_73189(), 2.0)) {
               class_2338 к = Spots.near(
                  who.method_73183(), Spots.of(who.method_73183()), this.ты.method_24515(), 1, 2, 2, 2, who.method_24515(), who.method_17682()
               );
               this.посылка.кТебе(who, к != null ? к : this.ты.method_24515(), this.ты.method_73189(), 2.0);
               this.trip = who.trip();
            }
         }
      }
   }

   private boolean перенестись(BoryaEntity who) {
      if (!Teleport.заСпину(who, this.ты, 6.0) && !Teleport.поближе(who, this.ты)) {
         return false;
      } else {
         Gaze.at(who, this.ты.method_33571());
         Remark.сказать(who, Lines.СОН_ОДИН_ДАЛЕКО, null);
         this.кинуть(who);
         McFriend.LOGGER.info("Боря: сон в шахте — проснулся один, ты далеко: перенёсся к тебе с кроватью");
         return true;
      }
   }

   private void кинуть(BoryaEntity who) {
      this.убрать(who);

      for (int i = 0; i < who.bag().method_5439(); i++) {
         class_1799 s = who.bag().method_5438(i);
         if (s.method_7909() instanceof class_1748) {
            class_1799 одна = s.method_7971(1);
            who.bag().method_5447(i, s.method_7960() ? class_1799.field_8037 : s);
            class_1542 лежит = Toss.подНоги(who, одна, this.ты.method_73189());
            McFriend.LOGGER.info("Боря: сон в шахте — кинул тебе кровать {}", лежит == null ? "(не вышло)" : лежит.method_24515().method_23854());
            break;
         }
      }

      who.кирка().несётКровать = false;
      this.кончил = true;
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      this.убрать(who);
      Gaze.отпустить(who, this.ты != null ? this.ты.method_33571() : null);
      this.ты = null;
      this.trip = -1;
   }
}
