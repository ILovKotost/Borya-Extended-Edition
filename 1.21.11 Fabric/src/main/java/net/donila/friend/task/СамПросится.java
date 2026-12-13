package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Появление;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.wheel.Wheel;
import net.minecraft.class_124;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class СамПросится {
   static final double РЯДОМ = 16.0;
   static final long ДЕНЬ_С = 1000L;
   static final long ДЕНЬ_ДО = 11000L;
   private static final boolean НА_СТЕНДЕ = System.getProperty("fabric-api.gametest") != null;
   static final int ТОЛЬКО_ПОЯВИЛСЯ = 40;
   private long деньЖребия = -1L;
   private boolean хочетВШахту;
   private boolean просится;
   private boolean ждётОтвета;
   private long ждётОтветаС = -1L;
   private long деньВШахте = -1L;
   static final double ДРАЛИСЬ_РЯДОМ = 32.0;
   private long ночьЖребия = -1L;
   private boolean хочетДраться;
   private boolean проситсяДраться;
   private long ночьПросьбы = -1L;
   private long ночьДраки = -1L;
   static final int ОПОВЕЩЕНИЙ = 6;
   private int оповещений;
   private String оповещение = "";

   public int оповещений() {
      return this.оповещений;
   }

   public String оповещение() {
      return this.оповещение;
   }

   void оповестить(BoryaEntity who, class_1657 ты, String какое) {
      if (ты instanceof class_3222 игрок) {
         int n = 1 + who.method_59922().method_43048(6);
         if (("mcfriend.ask." + какое + "." + n).equals(this.оповещение)) {
            n = n % 6 + 1;
         }

         this.оповещение = "mcfriend.ask." + какое + "." + n;
         this.оповещений++;
         игрок.method_7353(
            class_2561.method_43469(this.оповещение, new Object[]{class_2561.method_43472("key.mcfriend.wheel")}).method_27692(class_124.field_1060), false
         );
         McFriend.LOGGER.info("Боря: оповещение тебе в чат — {}", this.оповещение);
      }
   }

   static long день(class_3218 мир) {
      return мир.method_8532() / 24000L;
   }

   void tick(BoryaEntity who, boolean вместеВШахте) {
      if (who.method_73183() instanceof class_3218 мир) {
         if (вместеВШахте) {
            this.деньВШахте = день(мир);
         }

         if (Sleep.ночь(мир)
            && who.tasks().current() instanceof Fight
            && this.ночьДраки != день(мир)
            && who.method_73183()
                  .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 32.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805())
               != null) {
            this.ночьДраки = день(мир);
            McFriend.LOGGER.info("Боря: ночью дерусь, а ты рядом — дрались вместе: этой и следующей ночью тренироваться не прошусь");
         }
      }
   }

   public boolean проситсяДраться() {
      return this.проситсяДраться;
   }

   boolean пораДраться(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир && who.field_6012 >= 40 && OpenSkills.бой() && !FightProgress.взят("м3") && Sleep.ночь(мир)) {
         long ночь = день(мир);
         if (this.ночьЖребия != ночь) {
            this.ночьЖребия = ночь;
            this.хочетДраться = !НА_СТЕНДЕ && who.method_59922().method_43056();
            McFriend.LOGGER.info("Боря: жребий ночи {} — тренироваться драться {}", ночь, this.хочетДраться ? "попрошусь" : "не прошусь");
         }

         if (!this.хочетДраться || this.ночьДраки >= 0L && this.ночьДраки >= ночь - 1L) {
            return false;
         } else if (!who.method_6113()
            && !who.вОбмороке()
            && !who.погиб()
            && !who.ordered()
            && безДела(who)
            && !(who.meters().value("сытость") < 5.0)
            && !Tiredness.устал(who)
            && !who.шахта().нельзяЗаТобой()
            && !who.шахта().заперта()
            && !Wheel.ждётОтвета(who)) {
            class_1657 ты = тыРядом(who);
            return ты != null && !Where.подЗемлёй(мир, who.method_24515()) && !Where.подЗемлёй(мир, ты.method_24515());
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   void началНочью() {
      this.проситсяДраться = true;
   }

   void попросилсяНочью(BoryaEntity who) {
      this.проситсяДраться = false;
      this.хочетДраться = false;
      if (who.method_73183() instanceof class_3218 мир) {
         this.ночьПросьбы = день(мир);
      }
   }

   void неПопросилсяНочью(BoryaEntity who, String почему) {
      this.проситсяДраться = false;
      this.хочетДраться = false;
      McFriend.LOGGER.info("Боря: шёл проситься тренироваться — {}: этой ночью не прошусь", почему);
   }

   void проситьНочьюСнова() {
      this.проситсяДраться = false;
   }

   public boolean тренировочнаяНочь(BoryaEntity who) {
      return this.ночьПросьбы >= 0L && who.method_73183() instanceof class_3218 мир && this.ночьПросьбы == день(мир) && Sleep.ночь(мир);
   }

   public boolean хотелДраться(BoryaEntity who) {
      return this.тренировочнаяНочь(who) && this.ночьДраки != this.ночьПросьбы;
   }

   public void жребийНочи(BoryaEntity who, boolean выпал) {
      if (who.method_73183() instanceof class_3218 мир) {
         this.ночьЖребия = день(мир);
         this.хочетДраться = выпал;
         this.проситсяДраться = false;
         this.ночьПросьбы = -1L;
         this.ночьДраки = -1L;
      }
   }

   public void прошлойНочьюДрались(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир) {
         this.ночьДраки = день(мир) - 1L;
      }
   }

   public boolean дралисьЭтойНочью(BoryaEntity who) {
      return this.ночьДраки >= 0L && who.method_73183() instanceof class_3218 мир && this.ночьДраки == день(мир);
   }

   public boolean проситсяВШахту() {
      return this.просится;
   }

   public boolean ждётОтветаВШахту() {
      return this.просится && this.ждётОтвета;
   }

   private static class_1657 тыРядом(BoryaEntity who) {
      class_1657 ты = who.method_73183()
         .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 16.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
      return ты != null && !ты.method_6113() ? ты : null;
   }

   private static boolean безДела(BoryaEntity who) {
      Task сейчас = who.tasks().current();
      return сейчас == null || сейчас instanceof NothingToDo || сейчас instanceof Follow за && за.стоитРядом(who);
   }

   boolean пораВШахту(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир && who.field_6012 >= 40 && OpenSkills.шахта() && !MineProgress.взят("сам") && !Появление.первыеДни(мир)) {
         long сегодня = день(мир);
         if (this.деньЖребия != сегодня) {
            this.деньЖребия = сегодня;
            this.хочетВШахту = !НА_СТЕНДЕ && who.method_59922().method_43056();
            McFriend.LOGGER.info("Боря: жребий дня {} — в шахту сегодня {}", сегодня, this.хочетВШахту ? "попрошусь" : "не прошусь");
         }

         if (!this.хочетВШахту) {
            return false;
         } else {
            long час = мир.method_8532() % 24000L;
            if (час < 1000L || час >= 11000L || this.деньВШахте >= сегодня - 1L && this.деньВШахте >= 0L) {
               return false;
            } else if (!who.method_6113()
               && !who.вОбмороке()
               && !who.погиб()
               && !who.ordered()
               && безДела(who)
               && !who.погода().снаружиДождь()
               && !(who.meters().value("сытость") < 5.0)
               && !Tiredness.шагом(who)
               && !who.шахта().нельзяЗаТобой()
               && !who.шахта().заперта()
               && !Wheel.ждётОтвета(who)) {
               class_1657 ты = тыРядом(who);
               return ты != null && !Where.подЗемлёй(мир, who.method_24515()) && !Where.подЗемлёй(мир, ты.method_24515());
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   void начал() {
      this.просится = true;
      this.ждётОтвета = false;
      this.ждётОтветаС = -1L;
   }

   void попросился() {
      this.ждётОтвета = true;
      this.ждётОтветаС = -1L;
   }

   void проситьСнова() {
      this.просится = false;
      this.ждётОтвета = false;
      this.ждётОтветаС = -1L;
   }

   boolean ждётДолго(long сейчас) {
      if (!this.ждётОтвета) {
         return false;
      } else {
         if (this.ждётОтветаС < 0L) {
            this.ждётОтветаС = сейчас;
         }

         return сейчас - this.ждётОтветаС >= 400L;
      }
   }

   private void кончил() {
      this.просится = false;
      this.ждётОтвета = false;
      this.ждётОтветаС = -1L;
      this.хочетВШахту = false;
   }

   void ответ(BoryaEntity who, boolean пошли) {
      if (this.ждётОтветаВШахту()) {
         this.кончил();
         if (пошли) {
            who.flip("ходить за мной", true);
            Remark.сказать(who, Lines.ШАХТА_ДНЁМ_ПОШЛИ, null);
            McFriend.LOGGER.info("Боря: колесо — «Пошли»: «Иди за мной» включена, идём в шахту");
         } else {
            Remark.сказать(who, Lines.ШАХТА_ДНЁМ_НЕТ, null);
            McFriend.LOGGER.info("Боря: колесо — «Нет»: в шахту сегодня больше не прошусь");
         }
      }
   }

   void промолчал(BoryaEntity who) {
      if (this.просится) {
         boolean сказал = Remark.сказать(who, Lines.ШАХТА_ДНЁМ_НЕТ, null);
         this.кончил();
         McFriend.LOGGER
            .info(
               "Боря: просился в шахту — не ответил за {} секунд: как «Нет», {}; сегодня больше не прошусь",
               20L,
               сказал ? "фраза, как на «Нет»" : "фразу сказать не вышло"
            );
      }
   }

   void неОтветил(BoryaEntity who, String почему) {
      if (this.просится) {
         this.кончил();
         McFriend.LOGGER.info("Боря: просился в шахту — {}: как «Нет», молча; сегодня больше не прошусь", почему);
      }
   }

   public void жребий(BoryaEntity who, boolean выпал) {
      if (who.method_73183() instanceof class_3218 мир) {
         this.деньЖребия = день(мир);
         this.хочетВШахту = выпал;
         this.просится = false;
         this.ждётОтвета = false;
         this.ждётОтветаС = -1L;
         this.деньВШахте = -1L;
      }
   }

   public void вчераВШахте(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир) {
         this.деньВШахте = день(мир) - 1L;
      }
   }

   public boolean хочетВШахту() {
      return this.хочетВШахту;
   }

   void save(class_2487 tag) {
      tag.method_10544("СамДеньЖребия", this.деньЖребия);
      tag.method_10556("СамХочетВШахту", this.хочетВШахту);
      tag.method_10544("СамДеньВШахте", this.деньВШахте);
      tag.method_10544("СамНочьЖребия", this.ночьЖребия);
      tag.method_10556("СамХочетДраться", this.хочетДраться);
      tag.method_10544("СамНочьПросьбы", this.ночьПросьбы);
      tag.method_10544("СамНочьДраки", this.ночьДраки);
   }

   void load(class_2487 tag) {
      this.деньЖребия = tag.method_10545("СамДеньЖребия") ? tag.method_10537("СамДеньЖребия").orElse(0L) : -1L;
      this.хочетВШахту = tag.method_10577("СамХочетВШахту").orElse(false);
      this.деньВШахте = tag.method_10545("СамДеньВШахте") ? tag.method_10537("СамДеньВШахте").orElse(0L) : -1L;
      this.ночьЖребия = tag.method_10545("СамНочьЖребия") ? tag.method_10537("СамНочьЖребия").orElse(0L) : -1L;
      this.хочетДраться = tag.method_10577("СамХочетДраться").orElse(false);
      this.ночьПросьбы = tag.method_10545("СамНочьПросьбы") ? tag.method_10537("СамНочьПросьбы").orElse(0L) : -1L;
      this.ночьДраки = tag.method_10545("СамНочьДраки") ? tag.method_10537("СамНочьДраки").orElse(0L) : -1L;
      this.проситсяДраться = false;
      this.просится = false;
      this.ждётОтвета = false;
      this.ждётОтветаС = -1L;
   }
}
