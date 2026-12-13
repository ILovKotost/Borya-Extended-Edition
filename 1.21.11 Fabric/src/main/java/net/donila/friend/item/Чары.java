package net.donila.friend.item;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.class_1799;
import net.minecraft.class_1887;
import net.minecraft.class_1893;
import net.minecraft.class_5321;
import net.minecraft.class_6880;

public final class Чары {
   private Чары() {
   }

   public static int уровень(class_1799 вещь, class_5321<class_1887> чары) {
      for (Entry<class_6880<class_1887>> ч : вещь.method_58657().method_57539()) {
         if (((class_6880)ч.getKey()).method_40225(чары)) {
            return ч.getIntValue();
         }
      }

      return 0;
   }

   public static double эффективность(class_1799 вещь) {
      int у = уровень(вещь, class_1893.field_9131);
      return у > 0 ? у * у + 1.0 : 0.0;
   }
}
