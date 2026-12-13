package net.donila.friend.home;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Sleep;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.entity.EntityTypeTest;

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

   public static boolean можно(net.minecraft.server.level.ServerLevel мир) {
      List<? extends BoryaEntity> бори = мир.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(BoryaEntity.class), net.minecraft.world.entity.LivingEntity::isAlive);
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
            if (мир.getGameTime() % 20L == 0L) {
               boolean ненашёл = false;
               boolean идёт = false;
               boolean злится = false;

               for (BoryaEntity боряx : бори) {
                  if (!Sleep.спитДолго(боряx) && !боряx.isSleeping() && !боряx.вОбмороке()) {
                     if (мир.getGameTime() < боряx.обиделсяДо()) {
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
               net.minecraft.network.chat.Component текст = net.minecraft.network.chat.Component.translatable(ключ);

               for (net.minecraft.server.level.ServerPlayer игрок : мир.players()) {
                  if (игрок.isSleeping()) {
                     игрок.sendOverlayMessage(текст);
                  }
               }

               надпись = ключ;
               надписьКогда = мир.getGameTime();
            }

            return false;
         }
      }
   }
}
