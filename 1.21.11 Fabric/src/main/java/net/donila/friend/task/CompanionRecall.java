package net.donila.friend.task;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.debug.PersonalCompanionCommand;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.OwnLoading;
import net.donila.friend.move.Terrain;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.*;
import net.minecraft.server.MinecraftServer;

public final class CompanionRecall {
   public static final String CHOICE = "recall_companion";
   private static final int COOLDOWN = 200;
   private static final int LOAD_LIMIT = 120;
   private static final class_3230 TICKET =
      net.donila.friend.port.CompanionTickets.type(LOAD_LIMIT + 20);
   private static final Map<UUID, Integer> NEXT = new HashMap<>();
   private static final Map<UUID, Pending> PENDING = new HashMap<>();

   private record Location(class_3218 world, UUID cat, class_1923 chunk) {}
   private record Pending(Location location, class_3218 destination, int started) {}
   private CompanionRecall() {}

   public static void register() {
      CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
         dispatcher.register(class_2170.method_9247("borya").then(class_2170.method_9247("recall")
            .executes(c -> request(c.getSource().method_9207()) ? 1 : 0))));
      ServerTickEvents.END_SERVER_TICK.register(CompanionRecall::tick);
      ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
         PENDING.clear();
         NEXT.clear();
      });
   }

   public static boolean available(class_3222 player) {
      return !player.method_7325() && player.method_5805() && BoryaEntity.allowedWorld(player.method_51469())
         && (PersonalCompanionCommand.hasPersonalCompanion(player) || host(player));
   }

   private static boolean host(class_3222 player) {
      return player.method_51469().method_8503().method_19466(new net.minecraft.class_11560(player.method_7334()));
   }

   public static boolean request(class_3222 player) {
      if (!available(player)) return tell(player, "Вернуть можно своего личного Борю. Выбери безопасное место в доступном измерении.");
      var world = player.method_51469();
      var server = world.method_8503();
      UUID user = player.method_5667();
      int now = server.method_3780();
      if (PENDING.containsKey(user)) return tell(player, "Боря уже в пути. Подожди немного.");
      if (NEXT.getOrDefault(user, now) > now) return tell(player, "Подожди несколько секунд перед следующим вызовом.");
      UUID id = PersonalCompanionCommand.personalCompanionId(player);
      BoryaEntity live = loaded(player, id);
      if (live != null) {
         if (!bring(player, live)) return false;
         NEXT.put(user, now + COOLDOWN);
         return true;
      }
      if (PENDING.size() >= 16) return tell(player, "Сейчас слишком много вызовов. Попробуй через несколько секунд.");
      var location = locate(server, id);
      if (location == null) return tell(player, "Боря не найден. В мире нет записи о его последнем месте.");
      net.donila.friend.port.CompanionTickets.acquire(location.world.method_14178(), TICKET, location.chunk, 2);
      PENDING.put(user, new Pending(location, world, now));
      NEXT.put(user, now + COOLDOWN);
      tell(player, "Ищу Борю в его последнем месте…");
      return true;
   }

   private static BoryaEntity loaded(class_3222 player, UUID id) {
      var current = player.method_51469();
      if (id == null) {
         var nearest = current.method_18198(ModEntities.BORYA, cat -> cat.companionOwner() == null).stream()
            .min(Comparator.comparingDouble(player::method_5858)).orElse(null);
         if (nearest != null) return nearest;
      }
      for (var world : current.method_8503().method_3738()) {
         if (id != null) {
            if (world.method_66347(id) instanceof BoryaEntity cat && cat.isCompanionOwner(player)) return cat;
         } else {
            var cats = world.method_18198(ModEntities.BORYA, cat -> cat.companionOwner() == null);
            if (!cats.isEmpty()) return cats.getFirst();
         }
      }
      return null;
   }

   private static Location locate(MinecraftServer server, UUID id) {
      for (var world : server.method_3738()) {
         var memory = OwnLoading.of(world);
         var target = id != null ? id : memory.sharedCompanion();
         if (target == null) continue;
         var chunk = memory.lastChunk(target);
         if (chunk != null) return new Location(world, target, chunk);
      }
      return null;
   }

   private static void tick(MinecraftServer server) {
      if (server.method_3780() % 5 != 0) return;
      int now = server.method_3780();
      NEXT.values().removeIf(until -> until <= now);
      var iterator = PENDING.entrySet().iterator();
      while (iterator.hasNext()) {
         var entry = iterator.next();
         UUID user = entry.getKey();
         var request = entry.getValue();
         var location = request.location;
         var found = location.world.method_66347(location.cat);
         var player = server.method_3760().method_14602(user);
         boolean valid = player != null && player.method_51469() == request.destination && available(player);
         if (valid && found == null && now - request.started < LOAD_LIMIT) continue;
         if (valid && found instanceof BoryaEntity cat && (cat.isCompanionOwner(player) ||
            cat.companionOwner() == null && host(player) && !PersonalCompanionCommand.hasPersonalCompanion(player))) {
            bring(player, cat);
         } else if (valid) {
            tell(player, "Боря не найден в последнем месте. Повтори вызов чуть позже.");
         }
         net.donila.friend.port.CompanionTickets.release(location.world.method_14178(), TICKET, location.chunk, 2);
         iterator.remove();
      }
   }

   private static boolean bring(class_3222 player, BoryaEntity cat) {
      if (!cat.method_5805() || cat.погиб()) return tell(player, "Боря погиб. Возврат не воскрешает.");
      if (cat.method_6113()) return tell(player, "Боря сейчас спит. Попробуй вызвать его, когда он проснётся.");
      var world = player.method_51469();
      var at = player.method_24515();
      if (cat.method_73183() == world && cat.method_5858(player) <= 9) return tell(player, "Боря уже рядом.");
      var safe = Spots.near(world, Spots.of(world), at, 2, 6, 2, 2, at, cat.method_17682(),
         pos -> world.method_24794(pos) && !Terrain.wet(world, pos) && !Terrain.ранит(world, pos)
            && !Terrain.ранит(world, pos.method_10074()) && !Terrain.ранит(world, pos.method_10084())
            && world.method_8390(class_1297.class, new class_238(pos).method_1009(0, .5, 0),
               entity -> entity instanceof class_1309 || entity instanceof class_10255).isEmpty());
      if (safe == null) return tell(player, "Рядом нет безопасного места. Встань на сухую площадку и попробуй снова.");
      cat.tasks().прервать(cat, "возврат к игроку");
      cat.stop();
      cat.method_5848();
      if (!cat.method_48105(world, safe.method_10263() + .5, Terrain.footHeight(world, safe), safe.method_10260() + .5, Set.of(), player.method_36454(), 0, false)) {
         return tell(player, "Не получилось перенести Борю.");
      }
      tell(player, "Боря вернулся.");
      return true;
   }

   private static boolean tell(class_3222 player, String text) {
      player.method_7353(class_2561.method_43470(text), true);
      return false;
   }
}
