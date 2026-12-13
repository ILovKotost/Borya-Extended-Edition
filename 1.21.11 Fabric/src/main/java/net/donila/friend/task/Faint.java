package net.donila.friend.task;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1308;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_4050;

public final class Faint implements Task {
   static final int RANK = 60;
   static final int ПОСЛЕ_УДАРА = 200;
   private long очнулсяОтУдара = -1L;
   private boolean лежит;
   private int падает = -1;
   static final int ПАДАЕТ_ДОЛЬШЕ = 60;
   private boolean убегает;
   private long прочьВ = -1L;
   private long спокойноС = -1L;
   static final double УГРОЗА_БЛИЖЕ = 12.0;
   static final int ПРОЧЬ = 14;
   static final int СПОКОЙНО = 60;
   static final double ВПЛОТНУЮ = 3.0;
   private Burrow нора;
   private boolean неСпрятаться;

   public static boolean лежит(BoryaEntity who) {
      return who.tasks().current() instanceof Faint обморок && обморок.лежит && !обморок.убегает;
   }

   @Override
   public String name() {
      return "обморок";
   }

   @Override
   public int rank() {
      return 60;
   }

   @Override
   public String doing() {
      return "лежит без сил";
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.обморокСохранён()) {
         if (who.meters().value("энергия") < 3.0 && who.method_5805() && !who.method_6113()) {
            return true;
         }

         who.обморокСохранён(false);
      }

      if (!(who.meters().value("энергия") > 0.0) && !who.method_6113() && who.method_5805()) {
         return this.очнулсяОтУдара >= 0L && who.method_73183().method_75260() - this.очнулсяОтУдара < 200L
            ? false
            : who.method_5799() || who.method_24828() && !who.method_6101();
      } else {
         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      boolean дальше = who.обморокСохранён();
      who.обморокСохранён(false);
      this.лежит = false;
      this.убегает = false;
      this.спокойноС = -1L;
      who.stop();
      if (!дальше && !who.method_5799() && Remark.сказать(who, Lines.ПАДАЮ, this)) {
         this.падает = 0;
         McFriend.LOGGER.info("Боря: силы кончаются — «падаю»");
      } else {
         this.упасть(who, дальше);
      }
   }

   private void упасть(BoryaEntity who, boolean дальше) {
      this.падает = -1;
      this.лежит = true;
      who.bubble().спит(true);
      who.method_18380(class_4050.field_18078);
      if (дальше) {
         McFriend.LOGGER.info("Боря: перезашли — лежу в обмороке дальше");
      } else {
         long сейчас = who.method_73183().method_75260();
         who.diary().write(сейчас, "обморок", "упал в обморок", "", 1, this.name(), who.method_5799() ? "кончились силы в воде" : "кончились силы");
         if (who.method_73183() instanceof class_3218 мир) {
            мир.method_8503().method_3760().method_43514(class_2561.method_43471(who.method_5799() ? "mcfriend.faint.water" : "mcfriend.faint"), false);
         }

         McFriend.LOGGER.info("Боря: ОБМОРОК — силы кончились{}", who.method_5799() ? " в воде" : "");
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (this.падает >= 0) {
         class_243 стоит = who.method_18798();
         who.method_18800(0.0, стоит.field_1351, 0.0);
         if (++this.падает >= 60 || !who.bubble().моя(this) || who.method_5799()) {
            this.упасть(who, false);
         }
      } else if (who.method_73183() instanceof class_3218 мир) {
         if (this.лежит && !this.убегает && !who.нораОткрыть().isEmpty() && who.meters().value("энергия") >= 3.0) {
            Burrow.открыть(who, мир, this);
         } else if (this.нора != null && this.нора.лёг && this.нора.шаг != Burrow.Шаг.ЛЕЖИТ) {
            this.нора.tick(who, мир);
            if (!who.method_41328(class_4050.field_18078)) {
               who.method_18380(class_4050.field_18078);
            }
         } else {
            boolean вНоре = !who.нораОткрыть().isEmpty() || this.нора != null && this.нора.шаг == Burrow.Шаг.ЛЕЖИТ;
            class_1308 угроза = вНоре || who.field_6012 % 10 != 0 && !this.убегает ? null : угроза(who);
            if (this.убегает) {
               if (this.нора != null) {
                  this.прятаться(who, мир, угроза);
               } else {
                  this.убегать(who, мир, угроза);
               }
            } else if (угроза != null) {
               this.убегает = true;
               this.спокойноС = -1L;
               who.method_18380(class_4050.field_18076);
               who.bubble().спит(false);
               who.diary()
                  .write(who.method_73183().method_75260(), "обморок", "встал от угрозы", "", 1, this.name(), угроза.method_5864().method_5897().getString());
               if (угроза.method_5739(who) >= 3.0 && !this.неСпрятаться) {
                  this.нора = Burrow.найти(who, мир);
               }

               if (this.нора != null) {
                  McFriend.LOGGER.info("Боря: в обмороке — рядом {}, встаю и прячусь: {}", угроза.method_5864().method_5897().getString(), this.нора);
               } else {
                  McFriend.LOGGER.info("Боря: в обмороке — рядом {}, встаю и бегу", угроза.method_5864().method_5897().getString());
                  this.прочь(who, угроза);
               }
            } else {
               if (!who.method_41328(class_4050.field_18078)) {
                  who.method_18380(class_4050.field_18078);
               }

               class_243 v = who.method_18798();
               who.method_18800(0.0, v.field_1351, 0.0);
            }
         }
      }
   }

   private void прятаться(BoryaEntity who, class_3218 мир, class_1308 угроза) {
      if (угроза != null && угроза.method_5739(who) < 2.0 && !this.нора.лёг) {
         McFriend.LOGGER.info("Боря: прятался — {} настиг, бегу", угроза.method_5864().method_5897().getString());
         this.нора = null;
         this.прочь(who, угроза);
      } else if (!this.нора.tick(who, мир)) {
         McFriend.LOGGER.info("Боря: спрятаться не вышло — {}", this.нора);
         this.нора = null;
         this.неСпрятаться = true;
         who.stop();
      } else {
         if (this.нора.лёг) {
            this.убегает = false;
            who.удирает(false);
            who.bubble().спит(true);
            who.method_18380(class_4050.field_18078);
         }
      }
   }

   private void убегать(BoryaEntity who, class_3218 мир, class_1308 угроза) {
      long сейчас = who.method_73183().method_75260();
      if (угроза != null) {
         this.спокойноС = -1L;
         if (сейчас - this.прочьВ >= 40L) {
            this.прочь(who, угроза);
         }
      } else {
         if (this.спокойноС < 0L) {
            this.спокойноС = сейчас;
         }

         if (сейчас - this.спокойноС >= 60L && (who.method_24828() || who.method_5799())) {
            if (!this.неСпрятаться) {
               this.нора = Burrow.найти(who, мир);
               if (this.нора != null) {
                  McFriend.LOGGER.info("Боря: отбежал — прячусь: {}", this.нора);
                  return;
               }
            }

            this.убегает = false;
            who.удирает(false);
            who.stop();
            who.bubble().спит(true);
            who.method_18380(class_4050.field_18078);
            McFriend.LOGGER.info("Боря: угрозы нет — снова падаю");
         }
      }
   }

   private void прочь(BoryaEntity who, class_1308 угроза) {
      class_243 от = who.method_73189().method_1020(угроза.method_73189());
      class_243 куда = от.method_37268() < 1.0E-4 ? new class_243(1.0, 0.0, 0.0) : от.method_1029();
      class_2338 цель = class_2338.method_49637(who.method_23317() + куда.field_1352 * 14.0, who.method_23318(), who.method_23321() + куда.field_1350 * 14.0);
      who.удирает(true);
      who.sendTo(цель);
      this.прочьВ = who.method_73183().method_75260();
   }

   private static class_1308 угроза(BoryaEntity who) {
      return who.method_73183()
         .method_8390(class_1308.class, who.method_5829().method_1014(12.0), Threat::угроза)
         .stream()
         .min(Comparator.comparingDouble(who::method_5858))
         .orElse(null);
   }

   @Override
   public boolean done(BoryaEntity who) {
      return who.meters().value("энергия") >= 3.0 && who.нораОткрыть().isEmpty() || !who.method_5805();
   }

   @Override
   public void end(BoryaEntity who) {
      this.падает = -1;
      this.нора = null;
      this.неСпрятаться = false;
      if (!who.нораОткрыть().isEmpty() && who.method_73183() instanceof class_3218 мир) {
         for (class_2338 где : who.нораОткрыть()) {
            мир.method_8651(где, true, who);
            who.подобрать(где);
         }

         who.нораОткрыть(List.of());
      }

      if (this.лежит) {
         this.лежит = false;
         if (this.убегает) {
            this.убегает = false;
            who.удирает(false);
         }

         who.method_18380(class_4050.field_18076);
         who.bubble().спит(false);
         long сейчас = who.method_73183().method_75260();
         boolean выспался = who.meters().value("энергия") >= 3.0;
         if (!выспался) {
            this.очнулсяОтУдара = сейчас;
            if (who.method_5805()) {
               Remark.сказать(who, Lines.УДАРИЛИ_СОННОГО, null, Set.of("в обмороке"));
            }
         }

         if (выспался) {
            Remark.сказать(who, Lines.ОЧНУЛСЯ, null);
         }

         who.diary()
            .write(
               сейчас,
               "обморок",
               выспался ? "очнулся" : "очнулся от удара",
               "",
               1,
               this.name(),
               String.format(Locale.ROOT, "энергия %.1f", who.meters().value("энергия"))
            );
         McFriend.LOGGER
            .info("Боря: очнулся{} — энергия {}", выспался ? "" : " раньше времени", String.format(Locale.ROOT, "%.1f", who.meters().value("энергия")));
      }
   }
}
