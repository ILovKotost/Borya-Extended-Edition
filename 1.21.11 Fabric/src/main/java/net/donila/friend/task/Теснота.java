package net.donila.friend.task;

import net.donila.friend.diary.Where;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_5689;

public final class Теснота {
   static final int ПРОХОДОВ = 3;
   static final int ПОТОЛОК = 4;
   static final int СТАЛАКТИТ_ВЫШЕ = 12;

   private Теснота() {
   }

   public static boolean узко(class_1937 мир, class_2338 ноги) {
      int проходов = 0;

      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            if (dx != 0 || dz != 0) {
               class_2338 к = ноги.method_10069(dx, 0, dz);
               if (Terrain.passable(мир, к) && Terrain.passable(мир, к.method_10084())) {
                  if (++проходов > 3) {
                     return false;
                  }
               }
            }
         }
      }

      for (int h = 2; h <= 4; h++) {
         if (!Terrain.passable(мир, ноги.method_10086(h))) {
            return true;
         }
      }

      return false;
   }

   public static boolean подСталактитом(class_1937 мир, class_2338 ноги) {
      for (int h = 2; h <= 12; h++) {
         class_2680 что = мир.method_8320(ноги.method_10086(h));
         if (!что.method_26215()) {
            return что.method_27852(class_2246.field_28048) && что.method_11654(class_5689.field_28050) == class_2350.field_11033;
         }
      }

      return false;
   }

   public static boolean подЗемлёй(class_1937 мир, class_2338 ноги) {
      return !OpenSkills.шахта() ? false : мир instanceof class_3218 сервер && Where.подЗемлёй(сервер, ноги);
   }
}
