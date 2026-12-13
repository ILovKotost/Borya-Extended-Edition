package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1657;
import net.minecraft.class_2338;

public final class ОтдаётРуду implements Task {
   static final int RANK = 11;
   static final double БЛИЖЕ = 2.5;
   static final int ДОЛЬШЕ = 300;
   private class_1657 ты;
   private int с;
   private final Посылка посылка = new Посылка();
   private int trip = -1;
   private boolean кончил;

   @Override
   public String name() {
      return "отдаёт твою руду";
   }

   @Override
   public String doing() {
      return "несёт тебе руду";
   }

   @Override
   public int rank() {
      return 11;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      return who.tasks().current() == this ? !this.кончил : who.подЗемлёй().пораОтдать(who) && ПодЗемлёй.свободен(who);
   }

   @Override
   public void begin(BoryaEntity who) {
      this.ты = ПодЗемлёй.тыДляРуды(who);
      this.с = who.field_6012;
      this.посылка.сброс();
      this.trip = -1;
      this.кончил = this.ты == null;
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && this.ты != null) {
         if (who.method_5739(this.ты) <= 2.5) {
            who.stop();
            Gaze.at(who, this.ты.method_33571());
            who.подЗемлёй().отдать(who, this.ты);
            this.кончил = true;
         } else {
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

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил || this.ты == null || !this.ты.method_5805() || who.field_6012 - this.с > 300;
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      Gaze.отпустить(who, this.ты != null ? this.ты.method_33571() : null);
      this.ты = null;
      this.trip = -1;
   }
}
