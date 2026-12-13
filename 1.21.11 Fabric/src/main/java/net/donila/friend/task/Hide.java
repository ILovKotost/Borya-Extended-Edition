package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Weather;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

public final class Hide implements Task {
   static final int RANK = 2;
   static final double РЯДОМ = 2.0;
   static final int ДОШАГНУТЬ = 2;
   static final double ОТ_МЕСТА = 4.0;
   static final int ИДТИ = 1200;
   public static final String СПРЯТАЛСЯ = "спрятался от дождя";
   private Shelter.Место место;
   private int trip = -1;
   private int шёл;
   private boolean кончил;
   private int дошагивал;
   static final double СТОБОЙ_УКРЫТИЕ = 24.0;
   static final int СУХО_ВОКРУГ = 4;

   @Override
   public String name() {
      return "укрыться";
   }

   @Override
   public int rank() {
      return 2;
   }

   @Override
   public String doing() {
      return this.место == null ? "" : "идёт в укрытие: " + this.место.словами();
   }

   public static boolean сТобойПрячется(BoryaEntity who) {
      if (who.switched("ходить за мной") && who.погода().снаружиДождь() && who.тыОстановился()) {
         class_1657 ты = who.method_73183()
            .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), -1.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
         if (ты != null && сухоУТебя(who, ты)) {
            return false;
         } else if (who.погода().вУкрытии()) {
            return ты == null || Math.hypot(who.method_23317() - ты.method_23317(), who.method_23321() - ты.method_23321()) <= 24.0;
         } else {
            Shelter.Место м = who.укрытие().место();
            return м != null
               && ты != null
               && м.вид() != Shelter.Вид.ТУТ
               && Math.hypot(м.где().method_10263() + 0.5 - ты.method_23317(), м.где().method_10260() + 0.5 - ты.method_23321()) <= 24.0;
         }
      } else {
         return false;
      }
   }

   static boolean сухоУТебя(BoryaEntity who, class_1657 ты) {
      class_1937 мир = who.method_73183();
      class_2338 тут = ты.method_24515().method_10084();

      for (int dx = -4; dx <= 4; dx++) {
         for (int dz = -4; dz <= 4; dz++) {
            if (dx * dx + dz * dz <= 16 && мир.method_8520(тут.method_10069(dx, 0, dz))) {
               return false;
            }
         }
      }

      return true;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      Weather погода = who.погода();
      if (!погода.снаружиДождь() || who.ordered()) {
         return false;
      } else if (who.вПутиДомой()) {
         return false;
      } else if (who.switched("ходить за мной") && !сТобойПрячется(who)) {
         return false;
      } else {
         Shelter.Место м = who.укрытие().место();
         if (м != null && м.вид() != Shelter.Вид.ТУТ && !дошёл(who, м.где())) {
            boolean дом = м.вид() == Shelter.Вид.ДОМ || м.вид() == Shelter.Вид.ДОМ_У_ПЕЧКИ;
            class_2338 спрятался = who.укрытие().спрятался();
            boolean неТам = спрятался == null || Math.sqrt(спрятался.method_10262(м.где())) > 1.5;
            return !сухо(who) || дом && (неТам || Math.sqrt(who.method_24515().method_10262(м.где())) > 4.5);
         } else {
            return false;
         }
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.место = who.укрытие().место();
      this.шёл = 0;
      this.кончил = false;
      this.trip = -1;
      this.дошагивал = 0;
      if (this.место == null) {
         this.кончил = true;
      } else {
         who.удирает(true);
         who.безЛопаты(true);
         if (!who.sendTo(this.место.где())) {
            this.неДошёл(who, "ноги не взяли цель");
         } else {
            this.trip = who.trip();
            McFriend.LOGGER.info("Боря: иду в укрытие — {} ({})", this.место.словами(), this.место.где().method_23854());
         }
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && this.место != null) {
         if (!who.method_73183().method_8419()) {
            if (this.идёт(who)) {
               who.stop();
            }

            this.кончил = true;
            McFriend.LOGGER.info("Боря: дождь кончился — в укрытие не бегу");
         } else if (дошёл(who, this.место.где())) {
            if (this.идёт(who)) {
               who.stop();
            }

            this.дошёлСюда(who);
         } else if (!this.идёт(who)) {
            double даль = Math.sqrt(who.method_24515().method_10262(this.место.где()));
            if (даль <= 2.0 && this.дошагивал < 2 && who.sendTo(this.место.где())) {
               this.дошагивал++;
               this.trip = who.trip();
            } else if (даль <= 2.0 && сухо(who)) {
               this.дошёлСюда(who);
            } else {
               this.неДошёл(who, String.format(Locale.ROOT, "ноги встали в %.1f бл от места", даль));
            }
         } else {
            if (++this.шёл > 1200) {
               who.stop();
               this.неДошёл(who, "за 60 с не дошёл");
            }
         }
      }
   }

   private void дошёлСюда(BoryaEntity who) {
      this.кончил = true;
      who.укрытие().спрятался(this.место.где());
      who.оДожде().спрятался(who, this.место.вид());
      who.diary().write(who.method_73183().method_75260(), "спрятался от дождя", this.место.вид().слово, "", 1, "укрыться", who.погода().сейчас().что().слово);
      McFriend.LOGGER.info("Боря: спрятался от дождя — {}", this.место.вид().слово);
   }

   private void неДошёл(BoryaEntity who, String почему) {
      this.кончил = true;
      McFriend.LOGGER.info("Боря: до укрытия не дошёл — {}", почему);
      who.укрытие().неудача(who, this.место.где());
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.идёт(who)) {
         who.stop();
      }

      who.удирает(false);
      who.безЛопаты(false);
      this.trip = -1;
      this.место = null;
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   private boolean идёт(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip;
   }

   static boolean дошёл(BoryaEntity who, class_2338 где) {
      return who.method_24515().equals(где);
   }

   static boolean сухо(BoryaEntity who) {
      return who.method_73183() instanceof class_3218 мир && Shelter.сухо(мир, who.method_24515());
   }

   static {
      Diary.класс("спрятался от дождя", Diary.Класс.ВПЕЧАТЛЕНИЯ);
   }
}
