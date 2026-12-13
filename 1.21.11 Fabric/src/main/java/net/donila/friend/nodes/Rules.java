package net.donila.friend.nodes;

import java.util.function.Predicate;
import net.minecraft.class_1291;
import net.minecraft.class_1799;
import net.minecraft.class_1820;
import net.minecraft.class_4174;
import net.minecraft.class_9334;

final class Rules {
   static final String ЛИШНЕЕ = "лишнее";
   static final String ЕДА = "еда";
   static final String СЪЕДОБНАЯ_ЕДА = "съедобная еда";
   static final String ОТРАВА = "отрава";
   static final String ИНСТРУМЕНТ = "инструмент";
   static final String ЧТО_НИБУДЬ = "что-нибудь";

   private Rules() {
   }

   static Predicate<class_1799> of(String name) {
      return switch (name) {
         case "лишнее" -> stack -> !mine(stack);
         case "еда" -> stack -> stack.method_57826(class_9334.field_50075);
         case "съедобная еда" -> stack -> stack.method_57826(class_9334.field_50075) && !poisons(stack);
         case "отрава" -> Rules::poisons;
         case "инструмент" -> Rules::tool;
         case "что-нибудь" -> stack -> !stack.method_7960();
         default -> throw new IllegalArgumentException("правила «" + name + "» мод не знает");
      };
   }

   private static boolean poisons(class_1799 stack) {
      return net.donila.friend.port.FoodEffects.hasAdverseEffect(stack);
   }

   private static boolean tool(class_1799 stack) {
      return net.donila.friend.port.ToolKinds.miningTool(stack) || stack.method_31573(net.minecraft.class_3489.field_42611) || stack.method_7909() instanceof class_1820;
   }

   private static boolean mine(class_1799 stack) {
      return tool(stack) || stack.method_57826(class_9334.field_50075);
   }
}
