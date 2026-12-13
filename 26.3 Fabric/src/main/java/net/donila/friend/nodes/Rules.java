package net.donila.friend.nodes;

import java.util.function.Predicate;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.core.component.DataComponents;

final class Rules {
   static final String ЛИШНЕЕ = "лишнее";
   static final String ЕДА = "еда";
   static final String СЪЕДОБНАЯ_ЕДА = "съедобная еда";
   static final String ОТРАВА = "отрава";
   static final String ИНСТРУМЕНТ = "инструмент";
   static final String ЧТО_НИБУДЬ = "что-нибудь";

   private Rules() {
   }

   static Predicate<net.minecraft.world.item.ItemStack> of(String name) {
      return switch (name) {
         case "лишнее" -> stack -> !mine(stack);
         case "еда" -> stack -> stack.has(net.minecraft.core.component.DataComponents.FOOD);
         case "съедобная еда" -> stack -> stack.has(net.minecraft.core.component.DataComponents.FOOD) && !poisons(stack);
         case "отрава" -> Rules::poisons;
         case "инструмент" -> Rules::tool;
         case "что-нибудь" -> stack -> !stack.isEmpty();
         default -> throw new IllegalArgumentException("правила «" + name + "» мод не знает");
      };
   }

   private static boolean poisons(net.minecraft.world.item.ItemStack stack) {
      return net.donila.friend.port.FoodEffects.hasAdverseEffect(stack);
   }

   private static boolean tool(net.minecraft.world.item.ItemStack stack) {
      return net.donila.friend.port.ToolKinds.miningTool(stack) || stack.is(net.minecraft.tags.ItemTags.SWORDS) || stack.getItem() instanceof net.minecraft.world.item.ShearsItem;
   }

   private static boolean mine(net.minecraft.world.item.ItemStack stack) {
      return tool(stack) || stack.has(net.minecraft.core.component.DataComponents.FOOD);
   }
}
