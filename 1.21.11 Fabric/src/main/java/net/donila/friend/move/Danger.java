package net.donila.friend.move;

import java.util.List;
import net.minecraft.class_2338;
import net.minecraft.class_243;

public record Danger(List<class_243> где) implements Hazard {
   public static final Danger NONE = new Danger(List.of());
   public static final double РАДИУС = 16.0;
   static final double ЗА_БЛОК = 2.0;

   public boolean есть() {
      return !this.где.isEmpty();
   }

   private double ближе(class_2338 feet) {
      double лучше = Double.MAX_VALUE;

      for (class_243 з : this.где) {
         double д = Math.hypot(feet.method_10263() + 0.5 - з.field_1352, feet.method_10260() + 0.5 - з.field_1350);
         if (д < лучше) {
            лучше = д;
         }
      }

      return лучше;
   }

   public double дальность(class_2338 feet) {
      return this.ближе(feet);
   }

   @Override
   public int body(class_2338 feet) {
      double д = this.ближе(feet);
      return д >= 2.147483647E9 ? Integer.MAX_VALUE : (int)Math.floor(д);
   }

   @Override
   public double toll(class_2338 feet, double walkCost) {
      if (this.где.isEmpty()) {
         return 0.0;
      } else {
         double д = this.ближе(feet);
         return д >= 16.0 ? 0.0 : (16.0 - д) * 2.0 * walkCost;
      }
   }
}
