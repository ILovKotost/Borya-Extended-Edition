package net.donila.friend.move;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class Tools {
   public static final Tools BARE = new Tools(List.of(), 0.0);
   private final List<net.minecraft.world.item.ItemStack> kit;
   private final double efficiency;
   private final Map<net.minecraft.world.level.block.state.BlockState, net.minecraft.world.item.ItemStack> memory = new ConcurrentHashMap<>();

   private Tools(List<net.minecraft.world.item.ItemStack> kit, double efficiency) {
      this.kit = kit;
      this.efficiency = efficiency;
   }

   public static Tools of(net.minecraft.world.item.ItemStack hand, net.minecraft.world.Container bag, double efficiency) {
      List<net.minecraft.world.item.ItemStack> kit = new ArrayList<>();
      add(kit, hand);
      if (bag != null) {
         for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            add(kit, bag.getItem(slot));
         }
      }

      return new Tools(List.copyOf(kit), efficiency);
   }

   public static Tools of(net.minecraft.world.item.ItemStack hand, net.minecraft.world.Container bag, double efficiency, Predicate<net.minecraft.world.item.ItemStack> можно) {
      List<net.minecraft.world.item.ItemStack> kit = new ArrayList<>();
      if (можно.test(hand)) {
         add(kit, hand);
      }

      if (bag != null) {
         for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            net.minecraft.world.item.ItemStack stack = bag.getItem(slot);
            if (можно.test(stack)) {
               add(kit, stack);
            }
         }
      }

      return new Tools(List.copyOf(kit), efficiency);
   }

   public static Tools of(List<net.minecraft.world.item.ItemStack> stacks, double efficiency) {
      List<net.minecraft.world.item.ItemStack> kit = new ArrayList<>();

      for (net.minecraft.world.item.ItemStack stack : stacks) {
         add(kit, stack);
      }

      return new Tools(List.copyOf(kit), efficiency);
   }

   private static void add(List<net.minecraft.world.item.ItemStack> kit, net.minecraft.world.item.ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         for (net.minecraft.world.item.ItemStack had : kit) {
            if (net.minecraft.world.item.ItemStack.isSameItemSameComponents(had, stack)) {
               return;
            }
         }

         kit.add(stack.copy());
      }
   }

   public net.minecraft.world.item.ItemStack best(net.minecraft.world.level.block.state.BlockState state) {
      if (this.kit.isEmpty()) {
         return net.minecraft.world.item.ItemStack.EMPTY;
      } else {
         net.minecraft.world.item.ItemStack known = this.memory.get(state);
         if (known != null) {
            return known;
         } else {
            net.minecraft.world.item.ItemStack pick = net.minecraft.world.item.ItemStack.EMPTY;
            double cheapest = Breaking.perHardness(state, net.minecraft.world.item.ItemStack.EMPTY, this.efficiency, 1.0, true);
            boolean добыча = Breaking.сДобычей(state, net.minecraft.world.item.ItemStack.EMPTY);

            for (net.minecraft.world.item.ItemStack stack : this.kit) {
               double price = Breaking.perHardness(state, stack, this.efficiency, 1.0, true);
               boolean сДобычей = Breaking.сДобычей(state, stack);
               if (Breaking.лучшеДляДобычи(сДобычей, price, добыча, cheapest)) {
                  cheapest = price;
                  pick = stack;
                  добыча = сДобычей;
               }
            }

            this.memory.put(state, pick);
            return pick;
         }
      }
   }

   public boolean isEmpty() {
      return this.kit.isEmpty();
   }

   public int size() {
      return this.kit.size();
   }

   @Override
   public String toString() {
      if (this.kit.isEmpty()) {
         return "набор пуст";
      } else {
         StringBuilder sb = new StringBuilder("набор из " + this.kit.size() + ": ");

         for (int i = 0; i < this.kit.size(); i++) {
            sb.append(i == 0 ? "" : ", ").append(this.kit.get(i).getItem());
         }

         return sb.toString();
      }
   }
}
