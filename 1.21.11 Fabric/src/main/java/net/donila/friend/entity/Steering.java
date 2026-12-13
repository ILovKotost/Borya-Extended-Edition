package net.donila.friend.entity;

import net.minecraft.class_1308;
import net.minecraft.class_1335;
import net.minecraft.class_5134;

final class Steering extends class_1335 {
   private boolean свойХод;
   private float скоростьХода;

   Steering(class_1308 mob) {
      super(mob);
   }

   void ходом(float вперёд, float вбок, double скорость) {
      this.field_6368 = вперёд;
      this.field_6373 = вбок;
      this.field_6372 = скорость;
      this.field_6374 = class_1336.field_6376;
      this.свойХод = true;
   }

   public void method_6239(double x, double y, double z, double speed) {
      super.method_6239(x, y, z, speed);
      if (this.afloat()) {
         this.field_6374 = class_1336.field_6378;
      }
   }

   public void method_6240() {
      if (this.field_6374 == class_1336.field_6379 && this.afloat()) {
         this.field_6374 = class_1336.field_6377;
      }

      Hop hop = this.field_6371.method_5993() instanceof Hop own ? own : null;
      boolean ours = hop != null && hop.pressed();
      boolean moving = this.field_6374 == class_1336.field_6378;
      boolean вбок = this.field_6374 == class_1336.field_6376;
      if (вбок && this.свойХод) {
         this.field_6371.method_6125((float)(this.field_6372 * this.field_6371.method_45325(class_5134.field_23719)));
         this.field_6371.method_5930(this.field_6368);
         this.field_6371.method_5938(this.field_6373);
         this.field_6374 = class_1336.field_6377;
      } else {
         super.method_6240();
      }

      if (this.field_6371 instanceof BoryaEntity && this.field_6371.method_24828() && !this.afloat()
          && this.field_6374 != class_1336.field_6379 && !ours) {
         float цель = moving || вбок ? this.field_6371.method_6029() : 0.0F;
         скоростьХода += Math.max(-0.075F, Math.min(0.055F, цель - скоростьХода));
         this.field_6371.method_6125(скоростьХода);
      } else {
         скоростьХода = this.field_6371.method_6029();
      }
      this.свойХод = false;
      if (!вбок) {
         this.field_6371.method_5938(0.0F);
      }

      if (hop != null && moving && !ours && this.field_6374 == class_1336.field_6379 && Hop.needless(this.field_6371, this.field_6369)) {
         hop.release();
         this.field_6374 = class_1336.field_6378;
      }
   }

   private boolean afloat() {
      return this.field_6371.method_5799() || this.field_6371.method_5771() || this.field_6371.method_6101();
   }
}
