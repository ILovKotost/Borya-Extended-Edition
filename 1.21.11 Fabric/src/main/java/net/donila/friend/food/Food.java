package net.donila.friend.food;

import net.minecraft.class_1263;
import net.minecraft.class_1799;
import net.minecraft.class_4174;
import net.minecraft.class_9334;

public final class Food {
   public static final double SCALE = 2.0;

   private Food() {
   }

   public static boolean edible(class_1799 stack) {
      return !stack.method_7960() && stack.method_57826(class_9334.field_50075);
   }

   public static double restores(class_1799 stack) {
      class_4174 food = (class_4174)stack.method_58694(class_9334.field_50075);
      return food == null ? 0.0 : food.comp_2491() / 2.0;
   }

   public static class_1799 best(class_1263 bag, double room) {
      class_1799 best = class_1799.field_8037;
      double most = 0.0;
      if (bag != null && !(room <= 0.0)) {
         for (int slot = 0; slot < bag.method_5439(); slot++) {
            class_1799 stack = bag.method_5438(slot);
            if (edible(stack)) {
               double gives = restores(stack);
               if (gives <= room && gives > most) {
                  most = gives;
                  best = stack;
               }
            }
         }

         return best;
      } else {
         return best;
      }
   }

   public static class_1799 modest(class_1263 bag, double room) {
      class_1799 best = class_1799.field_8037;
      double least = Double.MAX_VALUE;
      if (bag != null && !(room <= 0.0)) {
         for (int slot = 0; slot < bag.method_5439(); slot++) {
            class_1799 stack = bag.method_5438(slot);
            if (edible(stack)) {
               double gives = restores(stack);
               if (gives <= room && gives < least) {
                  least = gives;
                  best = stack;
               }
            }
         }

         return best;
      } else {
         return best;
      }
   }

   public static class_1799 smallest(class_1263 bag) {
      class_1799 best = class_1799.field_8037;
      double least = Double.MAX_VALUE;
      if (bag == null) {
         return best;
      } else {
         for (int slot = 0; slot < bag.method_5439(); slot++) {
            class_1799 stack = bag.method_5438(slot);
            if (edible(stack)) {
               double gives = restores(stack);
               if (gives < least) {
                  least = gives;
                  best = stack;
               }
            }
         }

         return best;
      }
   }

   public static int chewTicks(class_1799 stack) {
      return net.donila.friend.port.FoodEffects.chewTicks(stack);
   }

   public static double eat(class_1263 bag, class_1799 stack) {
      if (bag != null && edible(stack)) {
         double gives = restores(stack);
         stack.method_7934(1);

         for (int slot = 0; slot < bag.method_5439(); slot++) {
            if (bag.method_5438(slot) == stack && stack.method_7960()) {
               bag.method_5447(slot, class_1799.field_8037);
               break;
            }
         }

         bag.method_5431();
         return gives;
      } else {
         return 0.0;
      }
   }
}
