package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_2960;

public final class Afar implements Task {
   static final int RANK = 1;
   static final double ДАЛЬ = 32.0;
   static final int ПРОВЕРЯТЬ = 4;
   static final int ВСЛЕД = 20;
   private class_1297 кто;
   private boolean сказал;
   private int вслед;
   private boolean кончилось = true;

   @Override
   public String name() {
      return "издали";
   }

   @Override
   public int rank() {
      return 1;
   }

   @Override
   public String doing() {
      return this.кто == null ? "" : "смотрит на " + this.кто.method_5864().method_5897().getString();
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.field_6012 % 4 != 0) {
         return false;
      } else if (who.неДоРазговоров()) {
         return false;
      } else if (who.вода().занят(who)) {
         return false;
      } else if (who.погода().вСухомУДождя()) {
         return false;
      } else {
         Task сейчас = who.tasks().current();
         return сейчас != null && !(сейчас instanceof NothingToDo) ? false : кого(who) != null;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.кто = кого(who);
      this.сказал = false;
      this.вслед = 20;
      this.кончилось = this.кто == null;
      if (!this.кончилось) {
         class_2960 вид = Lines.имя(this.кто);
         long сейчас = who.method_73183().method_75260();
         Lines.Фраза фраза = Lines.про(this.кто, who.met(), who.method_59922());
         if (фраза.пусто()) {
            this.кончилось = true;
         } else {
            who.said().сказал(вид, сейчас);
            who.met().встретил(вид);
            who.bubble().сказать(фраза, this);
            who.eyes().смотреть(this.кто);
            who.eyes().выходка(фраза.взглядНачала(), фраза.прогон(0));
            this.сказал = true;
            McFriend.LOGGER.info("Боря: заметил издалека {} — «{}»", вид, фраза.текст());
         }
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончилось) {
         if (this.кто != null && this.кто.method_5805() && !this.кто.method_31481()) {
            who.eyes().смотреть(this.кто);
            if (!who.bubble().говорит()) {
               if (--this.вслед <= 0) {
                  this.кончилось = true;
               }
            }
         } else {
            this.кончилось = true;
         }
      }
   }

   @Override
   public void end(BoryaEntity who) {
      who.eyes().отпустить();
      this.кто = null;
      this.кончилось = true;
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончилось;
   }

   static class_1297 кого(BoryaEntity who) {
      long сейчас = who.method_73183().method_75260();
      List<class_1308> рядом = who.method_73183()
         .method_8390(
            class_1308.class,
            who.method_5829().method_1014(32.0),
            ктоx -> ктоx.method_5805()
               && Lines.издалека(ктоx)
               && !Threat.угроза(ктоx)
               && ктоx.method_5739(who) <= Lines.издалекаДаль(ктоx)
               && who.said().можно(Lines.имя(ктоx), сейчас)
         );
      class_1297 ближний = null;
      double ближе = 1024.0;

      for (class_1308 кто : рядом) {
         double даль = кто.method_5858(who);
         if (даль <= ближе && Sights.видно(who, кто)) {
            ближе = даль;
            ближний = кто;
         }
      }

      return ближний;
   }
}
