package net.donila.friend.entity;

import net.minecraft.class_1308;
import net.minecraft.class_1334;

public final class Hop extends class_1334 {
   public Hop(class_1308 mob) {
      super(mob);
   }

   public boolean pressed() {
      return this.field_6365;
   }

   public void release() {
      this.field_6365 = false;
   }

   public static boolean needless(class_1308 mob, double wantedY) {
      return mob.method_6101() && wantedY - mob.method_23318() <= mob.method_49476();
   }
}
