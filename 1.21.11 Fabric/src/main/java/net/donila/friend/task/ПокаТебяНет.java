package net.donila.friend.task;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.wheel.Wheel;
import net.minecraft.class_1646;
import net.minecraft.class_3218;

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
      if (borya.field_6012 % 40 != 0 || !(borya.method_73183() instanceof class_3218 world)) return;
      long now = world.method_75260();
      var player = world.method_8604(borya.method_23317(), borya.method_23318(), borya.method_23321(), 24,
         p -> p.method_5805() && !p.method_7325() && (companion == null || companion.equals(p.method_5667())));
      if (player != null) {
         if (spokeWhileAway && ready(borya)) {
            borya.bubble().сказать("Ты вернулся! Пока тебя не было, я тут сам занимался делами.", "радость");
         }
         companion = player.method_5667();
         lastSeen = now;
         spokeWhileAway = false;
         wentMining = borya.свояШахта().вПоходе();
         return;
      }
      if (companion == null || now - lastSeen < 600 || now < nextSpeech || !ready(borya)
         || borya.switched("ходить за мной") || borya.свояШахта().вПоходе()) return;

      if (!wentMining && MineProgress.взят("сам") && borya.свояШахта().есть()
         && world.method_8477(borya.свояШахта().вход())
         && borya.свояШахта().вход().method_10262(borya.method_24515()) <= 1024
         && Wheel.вШахтуНельзя(borya).isEmpty()) {
         borya.свояШахта().начать(companion, now, 3, false);
         wentMining = true;
         borya.bubble().сказать("Схожу за рудой, пока тебя нет. Может, пригодится.");
      } else {
         var villager = world.method_8390(class_1646.class, borya.method_5829().method_1014(5),
               v -> v.method_5805() && borya.method_5739(v) <= 5 && borya.method_6057(v))
            .stream().min(Comparator.comparingDouble(v -> borya.method_5858(v)));
         if (villager.isPresent()) borya.eyes().смотреть(villager.get());
         List<String> lines = villager.isPresent() ? VILLAGERS : THOUGHTS;
         borya.bubble().сказать(lines.get(borya.method_59922().method_43048(lines.size())));
      }
      spokeWhileAway = true;
      nextSpeech = now + 900 + borya.method_59922().method_43048(900);
   }

   private boolean ready(BoryaEntity borya) {
      return !borya.ordered() && borya.tasks().безДела() && !borya.method_6113() && !borya.вОбмороке()
         && !borya.bubble().говорит() && !borya.fleeing();
   }
}
