package net.donila.friend.task;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

final class СоннаяПасхалка {
   private static final int ОКНО = 55;
   private static final int НАЖАТИЙ = 4;
   private final Map<UUID, Серия> серии = new HashMap<>();

   net.minecraft.world.entity.player.Player заметить(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos кровать) {
      long сейчас = мир.getGameTime();
      серии.entrySet().removeIf(e -> сейчас - e.getValue().последнийТик > 1);
      for (var игрок : мир.players()) {
         double dx = игрок.getX() - кровать.getX() - 0.5;
         double dz = игрок.getZ() - кровать.getZ() - 0.5;
         double dy = игрок.getY() - кровать.getY();
         if (!игрок.isAlive() || игрок.isSpectator() || игрок.getVehicle() != null
             || dx * dx + dz * dz > 1.44 || dy < 0.25 || dy > 1.5) continue;
         if (серии.computeIfAbsent(игрок.getUUID(), id -> new Серия()).шаг(сейчас, игрок.isShiftKeyDown())) {
            очистить();
            return игрок;
         }
      }
      return null;
   }

   void очистить() {
      серии.clear();
   }

   static String реплика(int roll) {
      if (roll < 45) return "ЭЙ! ТЫ ЧЕГО УДУМАЛ?! ДАЙ МНЕ ПОСПАТЬ!";
      if (roll < 70) return "СЛЕЗЬ С КРОВАТИ! Я ВООБЩЕ-ТО СПЛЮ!";
      if (roll < 88) return "ТЫ МНЕ ЕЩЁ БУДИЛЬНИК ПОСТАВЬ! ХВАТИТ!";
      if (roll < 97) return "СЕРЬЁЗНО?! НАЙДИ СЕБЕ ДРУГУЮ КРОВАТЬ!";
      return "ПОВТОРИШЬ — БУДЕШЬ СПАТЬ НА КОВРИКЕ!";
   }

   static void ответить(BoryaEntity боря, net.minecraft.world.entity.player.Player игрок) {
      var random = боря.getRandom();
      боря.bubble().замолчать();
      боря.eyes().смотреть(игрок);
      боря.eyes().вздрогнуть(игрок.getEyePosition(), 24);
      боря.вена(2.5f);
      боря.bubble().сказать(реплика(random.nextInt(100)), "злой");
      if (random.nextInt(100) < 22 && !игрок.isCreative() && боря.distanceTo(игрок) <= 2.4) {
         боря.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
         if (игрок.getHealth() > 2.0F) {
            игрок.hurtOrSimulate(боря.damageSources().mobAttack(боря), 1.0f);
         }
      }
   }

   static final class Серия {
      private long последнийТик = Long.MIN_VALUE;
      private long первоеНажатие;
      private boolean былПрисевшим;
      private int нажатий;

      boolean шаг(long сейчас, boolean присел) {
         if (последнийТик == Long.MIN_VALUE || сейчас - последнийТик > 1 || сейчас < последнийТик) {
            последнийТик = сейчас;
            былПрисевшим = присел;
            нажатий = 0;
            return false;
         }
         if (сейчас == последнийТик) return false;
         последнийТик = сейчас;
         if (сейчас - первоеНажатие > ОКНО) нажатий = 0;
         boolean нажал = присел && !былПрисевшим;
         былПрисевшим = присел;
         if (!нажал) return false;
         if (нажатий++ == 0) первоеНажатие = сейчас;
         return нажатий >= НАЖАТИЙ;
      }
   }
}
