package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_243;

public final class Watched {
   public static final double ДАЛЬ = 16.0;
   static final double ГОЛОВА_ШИРЕ = 0.6;
   public static final int ПОТОЛОК = 140;
   public static final int ПОСЛЕ_РЕЧИ = 40;
   private int копилка;
   private int молчит = 40;
   private boolean смотрит;
   private boolean началось;
   private class_1657 кто;

   public void tick(BoryaEntity who) {
      class_1657 игрок = who.method_73183()
         .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 16.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
      int было = this.копилка;
      this.молчит = who.bubble().говорит() ? 0 : Math.min(40, this.молчит + 1);
      this.кто = игрок;
      this.смотрит = смотритНа(игрок, who);
      boolean копить = this.смотрит && this.молчит >= 40;
      this.копилка = копить ? Math.min(140, this.копилка + 1) : Math.max(0, this.копилка - 1);
      this.началось = было == 0 && this.копилка > 0;
   }

   public boolean смотрит() {
      return this.смотрит;
   }

   public int копилка() {
      return this.копилка;
   }

   public boolean началось() {
      return this.началось;
   }

   public class_1657 кто() {
      return this.кто;
   }

   static boolean смотритНа(class_1657 игрок, BoryaEntity who) {
      if (игрок != null && игрок.method_5805() && !игрок.method_7325()) {
         class_243 туда = who.method_33571().method_1020(игрок.method_33571());
         double даль = туда.method_1033();
         if (!(даль < 0.5) && !(даль > 16.0)) {
            double косинус = игрок.method_5828(1.0F).method_1026(туда.method_1021(1.0 / даль));
            double угол = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, косинус))));
            return угол > Math.toDegrees(Math.atan2(0.6, даль)) ? false : Sights.видно(игрок, who);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
