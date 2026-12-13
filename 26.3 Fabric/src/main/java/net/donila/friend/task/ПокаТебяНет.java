package net.donila.friend.task;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.wheel.Wheel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.server.level.ServerLevel;

public final class ПокаТебяНет {
   private static final List<String> THOUGHTS = List.of(
      "Куда же ты ушёл? Надеюсь, далеко не забрёл.", "Тихо без тебя. Даже шагов не слышно.",
      "Интересно, что ты там нашёл?", "Пока есть время, проверю свои запасы.",
      "Ладно, посижу ещё чуть-чуть. Потом займусь делами.", "Если вернёшься ночью, стучи громче.");
   private static final List<String> VILLAGERS = List.of(
      "Привет! Ты моего человека не видел?", "Хм-м-м? Ты всегда так отвечаешь?",
      "Как урожай? У нас тоже есть грядка.", "Нет, изумруды я сегодня не принёс.",
      "Ты сторожишь деревню? Тогда я тут немного побуду.", "Хорошо, что хоть кто-то тут есть.");

   private UUID companion;
   private long lastSeen;
   private long nextSpeech;
   private boolean wentMining;
   private boolean spokeWhileAway;

   public void tick(BoryaEntity borya) {
      if (borya.tickCount % 40 != 0 || !(borya.level() instanceof net.minecraft.server.level.ServerLevel world)) return;
      long now = world.getGameTime();
      var player = world.getNearestPlayer(borya.getX(), borya.getY(), borya.getZ(), 24,
         p -> p.isAlive() && !p.isSpectator() && (companion == null || companion.equals(p.getUUID())));
      if (player != null) {
         if (spokeWhileAway && ready(borya)) {
            borya.bubble().сказать("Ты вернулся! Пока тебя не было, я тут сам занимался делами.", "радость");
         }
         companion = player.getUUID();
         lastSeen = now;
         spokeWhileAway = false;
         wentMining = borya.свояШахта().вПоходе();
         return;
      }
      if (companion == null || now - lastSeen < 600 || now < nextSpeech || !ready(borya)
         || borya.switched("ходить за мной") || borya.свояШахта().вПоходе()) return;

      if (!wentMining && MineProgress.взят("сам") && borya.свояШахта().есть()
         && world.isLoaded(borya.свояШахта().вход())
         && borya.свояШахта().вход().distSqr(borya.blockPosition()) <= 1024
         && Wheel.вШахтуНельзя(borya).isEmpty()) {
         borya.свояШахта().начать(companion, now, 3, false);
         wentMining = true;
         borya.bubble().сказать("Схожу за рудой, пока тебя нет. Может, пригодится.");
      } else {
         var villager = world.getEntitiesOfClass(net.minecraft.world.entity.npc.villager.Villager.class, borya.getBoundingBox().inflate(5),
               v -> v.isAlive() && borya.distanceTo(v) <= 5 && borya.hasLineOfSight(v))
            .stream().min(Comparator.comparingDouble(v -> borya.distanceToSqr(v)));
         if (villager.isPresent()) borya.eyes().смотреть(villager.get());
         List<String> lines = villager.isPresent() ? VILLAGERS : THOUGHTS;
         borya.bubble().сказать(lines.get(borya.getRandom().nextInt(lines.size())));
      }
      spokeWhileAway = true;
      nextSpeech = now + 900 + borya.getRandom().nextInt(900);
   }

   private boolean ready(BoryaEntity borya) {
      return !borya.ordered() && borya.tasks().безДела() && !borya.isSleeping() && !borya.вОбмороке()
         && !borya.bubble().говорит() && !borya.fleeing();
   }
}
