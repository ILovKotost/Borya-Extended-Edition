package net.donila.friend.move;

import net.minecraft.class_1922;
import net.minecraft.class_2338;

public final class Campfires implements Hazard {
   private final class_1922 level;

   public Campfires(class_1922 level) {
      this.level = level;
   }

   @Override
   public int body(class_2338 feet) {
      return !Terrain.litCampfire(this.level.method_8320(feet)) && !Terrain.litCampfire(this.level.method_8320(feet.method_10084())) ? 1 : 0;
   }

   @Override
   public double toll(class_2338 feet, double walkCost) {
      return 0.0;
   }
}
