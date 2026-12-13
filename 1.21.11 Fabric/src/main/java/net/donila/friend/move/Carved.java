package net.donila.friend.move;

import java.util.Set;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_3486;
import net.minecraft.class_3610;
import net.minecraft.class_3612;

public final class Carved implements class_1922 {
   private final class_1922 under;
   private final Set<class_2338> gone;
   private final Set<class_2338> laid;
   private final class_2680 brick;
   private final Set<class_2338> drained;

   public Carved(class_1922 under, Set<class_2338> gone) {
      this(under, gone, Set.of(), null);
   }

   Carved(class_1922 under, Set<class_2338> gone, Set<class_2338> laid, class_2680 brick) {
      this(under, gone, laid, brick, Set.of());
   }

   Carved(class_1922 under, Set<class_2338> gone, Set<class_2338> laid, class_2680 brick, Set<class_2338> drained) {
      this.under = under;
      this.gone = gone;
      this.laid = laid;
      this.brick = brick;
      this.drained = drained;
   }

   public class_2680 method_8320(class_2338 pos) {
      if (!this.laid.isEmpty() && this.laid.contains(pos)) {
         return this.brick;
      } else if (!this.drained.isEmpty() && this.drained.contains(pos)) {
         return class_2246.field_10124.method_9564();
      } else if (this.gone.contains(pos)) {
         return this.soaked(pos) ? class_2246.field_10382.method_9564() : class_2246.field_10124.method_9564();
      } else {
         return this.under.method_8320(pos);
      }
   }

   private boolean soaked(class_2338 pos) {
      return this.under.method_8316(pos).method_15767(class_3486.field_15517);
   }

   public class_3610 method_8316(class_2338 pos) {
      if (!this.laid.isEmpty() && this.laid.contains(pos)) {
         return this.brick.method_26227();
      } else if (!this.drained.isEmpty() && this.drained.contains(pos)) {
         return class_3612.field_15906.method_15785();
      } else if (this.gone.contains(pos)) {
         return this.soaked(pos) ? class_3612.field_15910.method_15729(false) : class_3612.field_15906.method_15785();
      } else {
         return this.under.method_8316(pos);
      }
   }

   public class_2586 method_8321(class_2338 pos) {
      if (!this.laid.isEmpty() && this.laid.contains(pos)) {
         return null;
      } else {
         return this.gone.contains(pos) ? null : this.under.method_8321(pos);
      }
   }

   public int method_31605() {
      return this.under.method_31605();
   }

   public int method_31607() {
      return this.under.method_31607();
   }
}
