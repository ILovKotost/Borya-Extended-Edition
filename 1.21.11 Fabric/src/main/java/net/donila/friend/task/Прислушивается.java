package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.class_1308;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_243;

public final class Прислушивается implements Task {
   static final int RANK = 11;
   static final int ДОЛЬШЕ = 120;
   static final int ЗАМИРАЕТ = 25;
   static final int СЛУШАЕТ_ОТ = 20;
   static final int СЛУШАЕТ_ДО = 40;
   private int сказатьВ;
   private boolean сказал;
   static final double ТЫ_ПОШЁЛ = 0.6;
   static final double МЕЖДУ = 1.5;
   static final double ЖМЁТСЯ = 1.2;
   private class_1308 моб;
   private class_243 звук;
   private class_1657 ты;
   private boolean небоится;
   private boolean кончил;
   private int с;
   private class_243 тыГде;
   private int тыПошёлВ;
   private int trip = -1;
   private boolean наМесте;

   @Override
   public String name() {
      return "прислушивается";
   }

   @Override
   public String doing() {
      return this.небоится ? "встал между тобой и звуком" : "жмётся к тебе";
   }

   @Override
   public int rank() {
      return 11;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      return who.tasks().current() == this ? !this.кончил : who.подЗемлёй().услышал(who) != null;
   }

   @Override
   public void begin(BoryaEntity who) {
      this.моб = who.подЗемлёй().взятьУслышанного();
      this.ты = ПодЗемлёй.ты(who);
      this.с = who.field_6012;
      this.кончил = this.моб == null || this.ты == null;
      this.trip = -1;
      this.наМесте = false;
      this.тыПошёлВ = -1;
      if (!this.кончил) {
         who.подЗемлёй().слушает(who, this.моб);
         who.враги().оглянулся(this.моб);
         this.звук = this.моб.method_33571();
         this.небоится = ПодЗемлёй.небоится(who, this.моб);
         this.тыГде = this.ты.method_73189();
         who.stop();
         who.eyes().смотреть(this.звук, false);
         this.сказал = false;
         this.сказатьВ = this.с + 20 + who.method_59922().method_43048(21);
         McFriend.LOGGER
            .info(
               "Боря: под землёй слышу злого, не вижу — {} в {} бл: {}",
               new Object[]{
                  this.моб.method_5864().method_5897().getString(),
                  String.format(Locale.ROOT, "%.1f", this.моб.method_5739(who)),
                  this.небоится ? "встаю между тобой и звуком" : "жмусь к тебе"
               }
            );
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && this.ты != null) {
         who.eyes().бой(this.небоится ? 10 : 15);
         Gaze.at(who, this.звук);
         boolean пошёл = this.ты.method_73189().method_1022(this.тыГде) > 0.6;
         if (пошёл && this.тыПошёлВ < 0) {
            this.тыПошёлВ = who.field_6012;
         }

         if (!this.сказал && (who.field_6012 >= this.сказатьВ || this.тыПошёлВ >= 0 && who.field_6012 - this.тыПошёлВ >= 25)) {
            this.сказал = true;
            long рано = who.подЗемлёй().проВидРано(who, this.моб);
            boolean сказано = рано < 0L && ПодЗемлёй.сказатьПроЗлого(who, this.моб, this, false, this.небоится);
            if (сказано) {
               who.подЗемлёй().проВидСказал(who, this.моб);
            }

            McFriend.LOGGER
               .info(
                  "Боря: дослушал — слышно злых, не видных: {}{}",
                  who.враги().слышноНевидных(),
                  сказано ? "" : (рано >= 0L ? ", промолчал: про этот вид говорил " + рано + " с назад" : ", промолчал")
               );
         }

         if (пошёл) {
            if (who.field_6012 - this.тыПошёлВ >= 25) {
               this.кончил = true;
            }
         } else {
            if (this.trip < 0 && !this.наМесте && who.field_6012 - this.с >= 10) {
               class_2338 место = this.место(who);
               if (место != null && !(who.method_73189().method_1022(class_243.method_24955(место)) <= 0.8)) {
                  who.sendTo(место);
                  this.trip = who.trip();
               } else {
                  this.наМесте = true;
               }
            }
         }
      }
   }

   private class_2338 место(BoryaEntity who) {
      class_243 т = this.ты.method_73189();
      class_243 кЗвуку = this.звук.method_1020(т).method_18805(1.0, 0.0, 1.0);
      if (кЗвуку.method_1033() < 0.001) {
         кЗвуку = who.method_73189().method_1020(т).method_18805(1.0, 0.0, 1.0);
      }

      if (кЗвуку.method_1033() < 0.001) {
         return null;
      } else {
         class_243 точка = т.method_1019(кЗвуку.method_1029().method_1021(this.небоится ? 1.5 : -1.2));
         class_2338 ц = class_2338.method_49638(точка);
         class_2338 лучшая = null;
         double ближе = Double.MAX_VALUE;

         for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
               for (int dz = -1; dz <= 1; dz++) {
                  class_2338 к = ц.method_10069(dx, dy, dz);
                  if (!к.equals(this.ты.method_24515()) && Terrain.standable(who.method_73183(), к, who.method_17682())) {
                     double даль = class_243.method_24955(к).method_1025(точка);
                     if (даль < ближе) {
                        ближе = даль;
                        лучшая = к;
                     }
                  }
               }
            }
         }

         return лучшая;
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил || this.ты == null || !this.ты.method_5805() || this.моб == null || who.field_6012 - this.с > 120 || who.враги().видит(this.моб);
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      if (this.звук != null) {
         Gaze.отпустить(who, this.звук);
      }

      this.моб = null;
      this.ты = null;
      this.trip = -1;
   }
}
