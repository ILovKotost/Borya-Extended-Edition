package net.donila.friend.food;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.core.component.DataComponents;

public final class Food {
   public static final double SCALE = 2.0;

   private Food() {
   }

   public static boolean edible(net.minecraft.world.item.ItemStack stack) {
      return !stack.isEmpty() && stack.has(net.minecraft.core.component.DataComponents.FOOD);
   }

   public static double restores(net.minecraft.world.item.ItemStack stack) {
      net.minecraft.world.food.FoodProperties food = (net.minecraft.world.food.FoodProperties)stack.get(net.minecraft.core.component.DataComponents.FOOD);
      return food == null ? 0.0 : food.nutrition() / 2.0;
   }

   public static net.minecraft.world.item.ItemStack best(net.minecraft.world.Container bag, double room) {
      net.minecraft.world.item.ItemStack best = net.minecraft.world.item.ItemStack.EMPTY;
      double most = 0.0;
      if (bag != null && !(room <= 0.0)) {
         for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            net.minecraft.world.item.ItemStack stack = bag.getItem(slot);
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

   public static net.minecraft.world.item.ItemStack modest(net.minecraft.world.Container bag, double room) {
      net.minecraft.world.item.ItemStack best = net.minecraft.world.item.ItemStack.EMPTY;
      double least = Double.MAX_VALUE;
      if (bag != null && !(room <= 0.0)) {
         for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            net.minecraft.world.item.ItemStack stack = bag.getItem(slot);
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

   public static net.minecraft.world.item.ItemStack smallest(net.minecraft.world.Container bag) {
      net.minecraft.world.item.ItemStack best = net.minecraft.world.item.ItemStack.EMPTY;
      double least = Double.MAX_VALUE;
      if (bag == null) {
         return best;
      } else {
         for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            net.minecraft.world.item.ItemStack stack = bag.getItem(slot);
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

   public static int chewTicks(net.minecraft.world.item.ItemStack stack) {
      return net.donila.friend.port.FoodEffects.chewTicks(stack);
   }

   public static double eat(net.minecraft.world.Container bag, net.minecraft.world.item.ItemStack stack) {
      if (bag != null && edible(stack)) {
         double gives = restores(stack);
         stack.shrink(1);

         for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            if (bag.getItem(slot) == stack && stack.isEmpty()) {
               bag.setItem(slot, net.minecraft.world.item.ItemStack.EMPTY);
               break;
            }
         }

         bag.setChanged();
         return gives;
      } else {
         return 0.0;
      }
   }
}
