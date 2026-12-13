package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.MineProgress;
import net.minecraft.class_1890;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1889;
import net.minecraft.class_1893;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import net.minecraft.class_7924;

final class Находки {
   private Находки() {}

   static void послеРуды(BoryaEntity боря, class_3218 мир, class_2338 где) {
      if (!MineProgress.взят("находки")) {
         return;
      }

      // One roll per successfully mined ore block, with a total chance of 2%.
      int бросок = боря.method_59922().method_43048(100);
      if (бросок >= 2) {
         return;
      }

      int вид = боря.method_59922().method_43048(3);
      class_1799 находка = switch (вид) {
         case 0 -> new class_1799(class_1802.field_8463);
         case 1 -> new class_1799(class_1802.field_8075);
         default -> class_1890.method_61711(new class_1889(
            мир.method_30349().method_30530(class_7924.field_41265).method_46747(class_1893.field_9131), 2));
      };

      class_1799 остаток = боря.stow(находка);
      if (!остаток.method_7960()) {
         class_2248.method_9577(мир, где, остаток);
         return;
      }
      String имя = switch (вид) {
         case 0 -> "золотое яблоко";
         case 1 -> "пластинку Cat";
         default -> "книгу «Эффективность II»";
      };
      СвояШахта.Поход поход = боря.свояШахта().поход();
      if (поход != null) {
         поход.находка = имя;
      } else {
         var игрок = мир.method_8604(боря.method_23317(), боря.method_23318(), боря.method_23321(), 8.0, кто -> кто.method_5805());
         if (игрок != null) {
            боря.свояШахта().память.находка = имя;
            боря.свояШахта().память.кому = игрок.method_5667();
         }
      }
   }
   static net.minecraft.class_1792 тип(String имя) {
      return switch (имя) {
         case "золотое яблоко" -> class_1802.field_8463;
         case "пластинку Cat" -> class_1802.field_8075;
         case "книгу «Эффективность II»" -> class_1802.field_8598;
         default -> null;
      };
   }

   static void показать(BoryaEntity боря, net.minecraft.class_1657 игрок, String имя, class_1799 вРуке) {
      var тип = тип(имя);
      if (тип == null) return;
      if (вРуке != null && боря.method_6079() == вРуке) {
         сообщить(боря, игрок, имя, вРуке);
         return;
      }
      var мешок = боря.bag();
      for (int i = 0; i < мешок.method_5439(); i++) {
         var вещь = мешок.method_5438(i);
         if (вещь.method_31574(тип)) {
            сообщить(боря, игрок, имя, вещь);
            return;
         }
      }
   }
   private static void сообщить(BoryaEntity боря, net.minecraft.class_1657 игрок, String имя, class_1799 вещь) {
      боря.bubble().сказать("Смотри, я нашёл " + имя + "!");
      игрок.method_7353(net.minecraft.class_2561.method_43470("Находка Бори: ").method_10852(вещь.method_7954()), false);
   }
}
