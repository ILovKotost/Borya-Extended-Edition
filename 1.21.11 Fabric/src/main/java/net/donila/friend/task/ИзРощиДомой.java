package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;

final class ИзРощиДомой {
   static final int ДОЛЬШЕ = 2400;
   static final double ДОШЁЛ = 1.0;
   private int начал;
   private final Посылка посылка = new Посылка();

   void начать(BoryaEntity who) {
      this.начал = who.field_6012;
      this.посылка.сброс();
      McFriend.LOGGER.info("Боря: роща — посадил всё, иду домой");
   }

   boolean тик(class_3218 мир, BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null) {
         return true;
      } else if (!(ЗапасБлоков.отКраяДома(дом, who.method_23317(), who.method_23321()) <= 1.0) && who.field_6012 - this.начал <= 2400) {
         class_2338 ц = class_2338.method_49637(дом.x(), дом.низ(), дом.z());
         this.посылка.к(who, ц, class_243.method_24955(ц), 2.0);
         return false;
      } else {
         McFriend.LOGGER.info("Боря: роща — {}", who.field_6012 - this.начал > 2400 ? "домой не дошёл за 2 минуты" : "дома");
         this.стоп(who);
         return true;
      }
   }

   void стоп(BoryaEntity who) {
      if (this.посылка.идёт(who)) {
         who.stop();
      }
   }
}
