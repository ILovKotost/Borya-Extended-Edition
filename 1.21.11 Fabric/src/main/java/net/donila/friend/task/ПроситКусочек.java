package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

public final class ПроситКусочек implements Task {
   static final int RANK = 11;
   static final double РЯДОМ = 8.0;
   static final double ПОДОЙТИ = 2.5;
   static final int ПОСЛЕ = 30;
   private class_1657 ты;
   private int неЕшьС = -1;
   private boolean идёт;
   private class_2338 куда;
   private int послалВ;

   @Override
   public String name() {
      return "просит кусочек";
   }

   @Override
   public int rank() {
      return 11;
   }

   @Override
   public String doing() {
      return this.идёт ? "подходит к тебе" : "смотрит, как ты ешь";
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (!(who.method_73183() instanceof class_3218 мир && !who.method_6113() && !who.вОбмороке() && !who.погиб() && !who.злится())) {
         return false;
      } else if (!who.голод().ждётОтвета() && who.голод().кусочекДали() == null) {
         Task сейчас = who.tasks().current();
         return сейчас != null
               && !(сейчас instanceof NothingToDo)
               && !(сейчас instanceof HomeIdle)
               && !(сейчас instanceof УВхода)
               && !(сейчас instanceof Follow)
            ? false
            : Поесть.просилБыКусочек(who, Поесть.сытость(who)) && кто(who, мир) != null;
      } else {
         return false;
      }
   }

   private static class_1657 кто(BoryaEntity who, class_3218 мир) {
      class_1657 ты = мир.method_18460(who, 8.0);
      return ты != null && !ты.method_7325() && ты.method_5805() && Поесть.тыЕшь(ты) && who.method_6057(ты) ? ты : null;
   }

   @Override
   public void begin(BoryaEntity who) {
      class_3218 мир = (class_3218)who.method_73183();
      this.ты = кто(who, мир);
      this.неЕшьС = -1;
      this.идёт = false;
      this.куда = null;
      this.послалВ = 0;
      if (this.ты != null) {
         long сейчас = мир.method_75260();
         if (who.голод().можноКусочек(сейчас) && Remark.сказать(who, Lines.ЕДА_ТЫ_ЕШЬ, this)) {
            who.голод().кусочек(this.ты.method_5667(), сейчас);
         }

         McFriend.LOGGER.info("Боря: ты ешь, а я голоден и своей еды нет — подхожу, смотрю, прошу кусочек");
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (this.ты != null && who.method_73183() instanceof class_3218 мир) {
         Gaze.глазами(who, this.ты);
         if (Поесть.тыЕшь(this.ты)) {
            this.неЕшьС = -1;
         } else if (this.неЕшьС < 0) {
            this.неЕшьС = who.field_6012;
         }

         boolean подКрышей = who.погода().вУкрытии() && мир.method_8520(this.ты.method_24515().method_10084());
         double до = who.method_5739(this.ты);
         if (до > 3.0 && !подКрышей) {
            class_2338 где = this.ты.method_24515();
            if (!this.идёт || who.field_6012 - this.послалВ >= 10 && где.method_10262(this.куда) > 2.25) {
               who.sendTo(где);
               this.идёт = true;
               this.куда = где;
               this.послалВ = who.field_6012;
            }
         } else if (this.идёт && (до <= 2.5 || подКрышей)) {
            who.stop();
            this.идёт = false;
            this.куда = null;
         }
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      if (this.ты == null || !this.ты.method_5805() || this.ты.method_7325() || this.ты.method_73183() != who.method_73183()) {
         return true;
      } else if (who.голод().кусочекДали() != null || who.голод().ждётОтвета()) {
         return true;
      } else {
         return !(who.method_5739(this.ты) > 16.0) && Поесть.просилБыКусочек(who, Поесть.сытость(who))
            ? this.неЕшьС >= 0 && who.field_6012 - this.неЕшьС > 30
            : true;
      }
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.идёт) {
         who.stop();
         this.идёт = false;
      }

      Gaze.отпустить(who, this.ты);
      this.ты = null;
      this.куда = null;
   }
}
