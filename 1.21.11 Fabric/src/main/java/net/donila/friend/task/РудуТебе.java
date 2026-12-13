package net.donila.friend.task;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1935;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

public final class РудуТебе implements Task {
   static final int RANK = 12;
   static final double БЛИЖЕ = 2.5;
   static final int ДОЛЬШЕ = 300;
   static final long ПРОСЬБА_ЖИВЁТ = 600L;
   private class_1657 ты;
   private int с;
   private final Посылка посылка = new Посылка();
   private int trip = -1;
   private boolean кончил;

   @Override
   public String name() {
      return "отдаёт свою руду";
   }

   @Override
   public String doing() {
      return "несёт тебе свою руду";
   }

   @Override
   public int rank() {
      return 12;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else {
         Кирка к = who.кирка();
         return к.рудуТебеВ >= 0L
            && who.method_73183().method_75260() - к.рудуТебеВ <= 600L
            && !who.method_6113()
            && !who.вОбмороке()
            && к.рудуТебе(who) != null;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.ты = who.кирка().рудуТебе(who);
      this.с = who.field_6012;
      this.посылка.сброс();
      this.trip = -1;
      this.кончил = this.ты == null || who.кирка().своя(who).isEmpty();
      who.кирка().рудуТебеВ = -1L;
      if (!this.кончил) {
         McFriend.LOGGER.info("Боря: «Отдай мне руду» — несу тебе свою руду: {}", who.кирка().своя(who));
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && this.ты != null) {
         boolean долго = who.field_6012 - this.с > 300;
         if (!(who.method_5739(this.ты) <= 2.5) && (!долго || !(who.method_5739(this.ты) <= 5.0))) {
            if (долго) {
               McFriend.LOGGER.info("Боря: «Отдай мне руду» — до тебя не дошёл, руда пока у меня");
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
         } else {
            who.stop();
            Gaze.at(who, this.ты.method_33571());
            this.кинуть(who);
            this.кончил = true;
         }
      }
   }

   private void кинуть(BoryaEntity who) {
      Кирка к = who.кирка();
      int кинул = 0;
      Map<class_1792, Integer> отдаёт = new LinkedHashMap<>(к.своя(who));
      int себе = ЖелезныеВещи.оставитьСебе(who, отдаёт);

      for (Entry<class_1792, Integer> е : отдаёт.entrySet()) {
         int осталось = е.getValue();

         while (осталось > 0) {
            class_1799 взял = Toss.take(who.bag(), new class_1799((class_1935)е.getKey()), Math.min(осталось, е.getKey().method_7882()));
            if (взял.method_7960()) {
               break;
            }

            осталось -= взял.method_7947();
            кинул += взял.method_7947();
            к.отдал(е.getKey(), взял.method_7947());
            Toss.подНоги(who, взял, this.ты.method_73189());
         }
      }

      if (кинул > 0) {
         Remark.сказать(who, Lines.ШАХТА_ОТДАЛ_РУДУ, null);
      }

      if (себе > 0) {
         Remark.сказать(who, Lines.ШАХТА_ОСТАВИЛ_СЕБЕ, null);
      }

      McFriend.LOGGER.info("Боря: «Отдай мне руду» — кинул тебе {} шт., себе оставил {}", кинул, себе);
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил || this.ты == null || !this.ты.method_5805();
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

   public static void нажал(BoryaEntity who, class_1657 ты) {
      if (who.method_73183() instanceof class_3218 мир) {
         who.кирка().рудуТебеВ = мир.method_75260();
         who.кирка().рудуТебеКому = ты.method_5667();
      }
   }
}
