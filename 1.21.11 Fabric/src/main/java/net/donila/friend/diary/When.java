package net.donila.friend.diary;

import net.minecraft.class_1937;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_1959.class_1963;

public final class When {
   private When() {
   }

   public static String словами(class_1937 мир, class_2338 где) {
      String пора = пора(мир.method_8532());
      String погода = погода(мир, где);
      return погода.isEmpty() ? пора : пора + ", " + погода;
   }

   public static String пора(long часы) {
      long т = Math.floorMod(часы, 24000L);
      if (т < 500L || т >= 23000L) {
         return "рассвет";
      } else if (т < 4000L) {
         return "утро";
      } else if (т < 5500L) {
         return "почти день";
      } else if (т < 7500L) {
         return "день";
      } else if (т < 10500L) {
         return "вторая половина дня";
      } else if (т < 13000L) {
         return "вечер";
      } else {
         return т < 22000L ? "ночь" : "перед рассветом";
      }
   }

   static String погода(class_1937 мир, class_2338 где) {
      if (!мир.method_8401().method_156()) {
         return "";
      } else {
         class_1963 осадки = ((class_1959)мир.method_23753(где).comp_349()).method_48162(где, мир.method_8615());
         if (осадки == class_1963.field_9384) {
            return "";
         } else if (осадки == class_1963.field_9383) {
            return "снег";
         } else {
            return мир.method_8401().method_203() ? "гроза" : "дождь";
         }
      }
   }
}
