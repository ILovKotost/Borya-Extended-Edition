package net.donila.friend.item;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;

public final class Чары {
   private Чары() {
   }

   public static int уровень(net.minecraft.world.item.ItemStack вещь, net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> чары) {
      for (Entry<net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment>> ч : вещь.getEnchantments().entrySet()) {
         if (((net.minecraft.core.Holder)ч.getKey()).is(чары)) {
            return ч.getIntValue();
         }
      }

      return 0;
   }

   public static double эффективность(net.minecraft.world.item.ItemStack вещь) {
      int у = уровень(вещь, net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY);
      return у > 0 ? у * у + 1.0 : 0.0;
   }
}
