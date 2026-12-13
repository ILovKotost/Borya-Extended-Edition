package net.donila.friend.move;

import net.donila.friend.item.Чары;
import net.minecraft.class_1309;
import net.minecraft.class_1320;
import net.minecraft.class_1324;
import net.minecraft.class_1799;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2404;
import net.minecraft.class_2680;
import net.minecraft.class_5134;
import net.minecraft.class_6880;

public final class Breaking {
   private static final double WITH_TOOL = 30.0;
   private static final double WITHOUT_TOOL = 100.0;

   private Breaking() {
   }

   public static double ticks(class_1922 level, class_2338 pos, class_2680 state, class_1799 tool) {
      return ticks(level, pos, state, tool, 0.0, 1.0, true);
   }

   public static double ticks(class_1922 level, class_2338 pos, class_2680 state, class_1309 holder) {
      return ticks(level, pos, state, holder.method_6047(), mining(holder), haste(holder), holder.method_24828());
   }

   public static double ticksКакНаЗемле(class_1922 level, class_2338 pos, class_2680 state, class_1309 holder) {
      return ticks(level, pos, state, holder.method_6047(), mining(holder), haste(holder), true);
   }

   public static double mining(class_1309 holder) {
      return value(holder, class_5134.field_51581, 0.0);
   }

   public static double haste(class_1309 holder) {
      return value(holder, class_5134.field_49076, 1.0);
   }

   private static double value(class_1309 holder, class_6880<class_1320> what, double fallback) {
      class_1324 instance = holder.method_5996(what);
      return instance == null ? fallback : instance.method_6194();
   }

   public static double ticks(class_1922 level, class_2338 pos, class_2680 state, class_1799 tool, double efficiency, double haste, boolean onGround) {
      if (state.method_26215()) {
         return 0.0;
      } else if (state.method_26204() instanceof class_2404 || Hatches.hatch(state)) {
         return 1000000.0;
      } else {
         double hardness = state.method_26214(level, pos);
         if (hardness < 0.0) {
            return 1000000.0;
         } else if (hardness == 0.0) {
            return 0.0;
         } else {
            double per = perHardness(state, tool, efficiency, haste, onGround);
            return per >= 1000000.0 ? 1000000.0 : hardness * per;
         }
      }
   }

   public static double perHardness(class_2680 state, class_1799 tool, double efficiency, double haste, boolean onGround) {
      double speed = tool.method_7960() ? 1.0 : tool.method_7924(state);
      if (speed > 1.0) {
         speed += Чары.эффективность(tool);
      }

      speed *= haste;
      if (!onGround) {
         speed /= 5.0;
      }

      return speed <= 0.0 ? 1000000.0 : divisor(state, tool) / speed;
   }

   private static double divisor(class_2680 state, class_1799 tool) {
      if (!state.method_29291()) {
         return 30.0;
      } else {
         return !tool.method_7960() && tool.method_7951(state) ? 30.0 : 100.0;
      }
   }

   public static boolean сДобычей(class_2680 state, class_1799 tool) {
      return !state.method_29291() || !tool.method_7960() && tool.method_7951(state);
   }

   public static boolean лучшеДляДобычи(boolean сДобычейНовой, double ценаНовой, boolean сДобычейВыбранной, double цена) {
      return сДобычейНовой != сДобычейВыбранной ? сДобычейНовой : ценаНовой < цена;
   }

   public static boolean breakable(class_1922 level, class_2338 pos, class_2680 state) {
      return !state.method_26215() && !Hatches.hatch(state) && !(state.method_26204() instanceof class_2404) && state.method_26214(level, pos) >= 0.0;
   }
}
