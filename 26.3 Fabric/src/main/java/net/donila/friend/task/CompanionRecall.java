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
import net.minecraft.server.MinecraftServer;

public final class CompanionRecall {
   public static final String CHOICE = "recall_companion";
   private static final int COOLDOWN = 200;
   private static final int LOAD_LIMIT = 120;
   private static final net.minecraft.server.level.TicketType TICKET =
      net.donila.friend.port.CompanionTickets.type(LOAD_LIMIT + 20);
   private static final Map<UUID, Integer> NEXT = new HashMap<>();
   private static final Map<UUID, Pending> PENDING = new HashMap<>();

   private record Location(net.minecraft.server.level.ServerLevel world, UUID cat, net.minecraft.world.level.ChunkPos chunk) {}
   private record Pending(Location location, net.minecraft.server.level.ServerLevel destination, int started) {}
   private CompanionRecall() {}

   public static void register() {
      CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
         dispatcher.register(net.minecraft.commands.Commands.literal("borya").then(net.minecraft.commands.Commands.literal("recall")
            .executes(c -> request(c.getSource().getPlayerOrException()) ? 1 : 0))));
      ServerTickEvents.END_SERVER_TICK.register(CompanionRecall::tick);
      ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
         PENDING.clear();
         NEXT.clear();
      });
   }

   public static boolean available(net.minecraft.server.level.ServerPlayer player) {
      return !player.isSpectator() && player.isAlive() && BoryaEntity.allowedWorld(player.level())
         && (PersonalCompanionCommand.hasPersonalCompanion(player) || host(player));
   }

   private static boolean host(net.minecraft.server.level.ServerPlayer player) {
      return player.level().getServer().isSingleplayerOwner(new net.minecraft.server.players.NameAndId(player.getGameProfile()));
   }

   public static boolean request(net.minecraft.server.level.ServerPlayer player) {
      if (!available(player)) return tell(player, "Вернуть можно своего личного Борю. Выбери безопасное место в доступном измерении.");
      var world = player.level();
      var server = world.getServer();
      UUID user = player.getUUID();
      int now = server.getTickCount();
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
      net.donila.friend.port.CompanionTickets.acquire(location.world.getChunkSource(), TICKET, location.chunk, 2);
      PENDING.put(user, new Pending(location, world, now));
      NEXT.put(user, now + COOLDOWN);
      tell(player, "Ищу Борю в его последнем месте…");
      return true;
   }

   private static BoryaEntity loaded(net.minecraft.server.level.ServerPlayer player, UUID id) {
      var current = player.level();
      if (id == null) {
         var nearest = current.getEntities(ModEntities.BORYA, cat -> cat.companionOwner() == null).stream()
            .min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
         if (nearest != null) return nearest;
      }
      for (var world : current.getServer().getAllLevels()) {
         if (id != null) {
            if (world.getEntity(id) instanceof BoryaEntity cat && cat.isCompanionOwner(player)) return cat;
         } else {
            var cats = world.getEntities(ModEntities.BORYA, cat -> cat.companionOwner() == null);
            if (!cats.isEmpty()) return cats.getFirst();
         }
      }
      return null;
   }

   private static Location locate(MinecraftServer server, UUID id) {
      for (var world : server.getAllLevels()) {
         var memory = OwnLoading.of(world);
         var target = id != null ? id : memory.sharedCompanion();
         if (target == null) continue;
         var chunk = memory.lastChunk(target);
         if (chunk != null) return new Location(world, target, chunk);
      }
      return null;
   }

   private static void tick(MinecraftServer server) {
      if (server.getTickCount() % 5 != 0) return;
      int now = server.getTickCount();
      NEXT.values().removeIf(until -> until <= now);
      var iterator = PENDING.entrySet().iterator();
      while (iterator.hasNext()) {
         var entry = iterator.next();
         UUID user = entry.getKey();
         var request = entry.getValue();
         var location = request.location;
         var found = location.world.getEntity(location.cat);
         var player = server.getPlayerList().getPlayer(user);
         boolean valid = player != null && player.level() == request.destination && available(player);
         if (valid && found == null && now - request.started < LOAD_LIMIT) continue;
         if (valid && found instanceof BoryaEntity cat && (cat.isCompanionOwner(player) ||
            cat.companionOwner() == null && host(player) && !PersonalCompanionCommand.hasPersonalCompanion(player))) {
            bring(player, cat);
         } else if (valid) {
            tell(player, "Боря не найден в последнем месте. Повтори вызов чуть позже.");
         }
         net.donila.friend.port.CompanionTickets.release(location.world.getChunkSource(), TICKET, location.chunk, 2);
         iterator.remove();
      }
   }

   private static boolean bring(net.minecraft.server.level.ServerPlayer player, BoryaEntity cat) {
      if (!cat.isAlive() || cat.погиб()) return tell(player, "Боря погиб. Возврат не воскрешает.");
      if (cat.isSleeping()) return tell(player, "Боря сейчас спит. Попробуй вызвать его, когда он проснётся.");
      var world = player.level();
      var at = player.blockPosition();
      if (cat.level() == world && cat.distanceToSqr(player) <= 9) return tell(player, "Боря уже рядом.");
      var safe = Spots.near(world, Spots.of(world), at, 2, 6, 2, 2, at, cat.getBbHeight(),
         pos -> world.isInWorldBounds(pos) && !Terrain.wet(world, pos) && !Terrain.ранит(world, pos)
            && !Terrain.ранит(world, pos.below()) && !Terrain.ранит(world, pos.above())
            && world.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(pos).inflate(0, .5, 0),
               entity -> entity instanceof net.minecraft.world.entity.LivingEntity || entity instanceof net.minecraft.world.entity.vehicle.boat.AbstractBoat).isEmpty());
      if (safe == null) return tell(player, "Рядом нет безопасного места. Встань на сухую площадку и попробуй снова.");
      cat.tasks().прервать(cat, "возврат к игроку");
      cat.stop();
      cat.stopRiding();
      if (!cat.teleportTo(world, safe.getX() + .5, Terrain.footHeight(world, safe), safe.getZ() + .5, Set.of(), player.getYRot(), 0, false)) {
         return tell(player, "Не получилось перенести Борю.");
      }
      tell(player, "Боря вернулся.");
      return true;
   }

   private static boolean tell(net.minecraft.server.level.ServerPlayer player, String text) {
      player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(text));
      return false;
   }
}
