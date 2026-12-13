package net.donila.friend.home;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Sleep;
import net.minecraft.class_1309;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_5575;

public final class NightSkip {
   static final int НАДПИСЬ_КАЖДЫЕ = 20;
   public static final String ИДЁТ = "mcfriend.sleep.borya_going";
   public static final String ЗАСЫПАЕТ = "mcfriend.sleep.borya_falling_asleep";
   public static final String ЗЛИТСЯ = "mcfriend.sleep.borya_angry";
   public static final String НЕ_НАШЁЛ = "mcfriend.sleep.borya_no_bed";
   public static volatile String надпись;
   public static volatile long надписьКогда = -1L;

   private NightSkip() {
   }

   public static boolean можно(class_3218 мир) {
      List<? extends BoryaEntity> бори = мир.method_18198(class_5575.method_31795(BoryaEntity.class), class_1309::method_5805);
      if (бори.isEmpty()) {
         return true;
      } else {
         boolean спятВсе = true;

         for (BoryaEntity боря : бори) {
            if (!Sleep.спитДолго(боря) && !боря.вОбмороке()) {
               спятВсе = false;
            }
         }

         if (спятВсе) {
            return true;
         } else {
            if (мир.method_75260() % 20L == 0L) {
               boolean ненашёл = false;
               boolean идёт = false;
               boolean злится = false;

               for (BoryaEntity боряx : бори) {
                  if (!Sleep.спитДолго(боряx) && !боряx.method_6113() && !боряx.вОбмороке()) {
                     if (мир.method_75260() < боряx.обиделсяДо()) {
                        злится = true;
                     } else {
                        боряx.кровать().проверить(боряx);
                        if (Sleep.идётСпать(боряx)) {
                           идёт = true;
                        } else {
                           ненашёл = true;
                        }
                     }
                  }
               }

               String ключ = злится
                  ? "mcfriend.sleep.borya_angry"
                  : (ненашёл ? "mcfriend.sleep.borya_no_bed" : (идёт ? "mcfriend.sleep.borya_going" : "mcfriend.sleep.borya_falling_asleep"));
               class_2561 текст = class_2561.method_43471(ключ);

               for (class_3222 игрок : мир.method_18456()) {
                  if (игрок.method_6113()) {
                     игрок.method_7353(текст, true);
                  }
               }

               надпись = ключ;
               надписьКогда = мир.method_75260();
            }

            return false;
         }
      }
   }
}
