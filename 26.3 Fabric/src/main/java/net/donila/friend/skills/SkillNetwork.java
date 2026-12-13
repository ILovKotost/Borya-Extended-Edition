package net.donila.friend.skills;

import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;
import net.donila.friend.McFriend;
import net.donila.friend.debug.PersonalCompanionCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
public final class SkillNetwork implements ModInitializer {
   private static final List<String> MINE = List.of("к1", "к2", "к3", "к4", "к5", "сам", "удача1", "удача2", "удача3", "находки");
   private static final List<String> FIGHT = List.of("м1", "м2", "м3", "м4", "м5", "б1", "б2", "б3", "б4", "лук", "скелеты", "крипер", "размах", "щит", "прыжок");
   private static final Set<String> BORYA = Set.of("и1", "и2", "и3", "и4", "и5", "бой", "шахта", "добыча", "мешок", "сад", "ферма", "рыболов", "дыхание", "передышка", "закалка", "карманы", "сборщик");
   private static PurchaseAccess clientAccess = PurchaseAccess.UNKNOWN;
   private static String clientNotice = "";
   private static long noticeAt;
   public static PurchaseAccess clientAccess(){return clientAccess;}
   public static String clientNotice(){return System.nanoTime()-noticeAt<4_000_000_000L?clientNotice:"";}
   public static void localNotice(String message){clientNotice=message;noticeAt=System.nanoTime();}
   private final java.util.Map<java.util.UUID, net.minecraft.nbt.CompoundTag> last = new java.util.HashMap<>();

   public void onInitialize() {
      PayloadTypeRegistry.clientboundPlay().register(State.TYPE, State.CODEC);
      PayloadTypeRegistry.serverboundPlay().register(Buy.TYPE, Buy.CODEC);
      ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sendCurrent(handler.getPlayer()));
      ServerPlayNetworking.registerGlobalReceiver(Buy.TYPE, (request, context) -> context.server().execute(() -> {
         var player = context.player();
         var cat = net.donila.friend.wheel.Wheel.ближний(player);
         var access = access(player, cat);
         if (!access.allowed()) {
            var data = snapshotFor(player, access);
            last.put(player.getUUID(), data.copy());
            data.putString("buyNotice", access.message());
            send(player, data);
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Боря: " + access.message()));
            return;
         }
         try (var progress = WorldSkills.forCat(cat)) {
            var id = request.id();
            boolean bought = switch (request.branch()) {
               case "borya" -> {
                  boolean ok = BORYA.contains(id) && BoryaProgress.взять(id);
                  if (ok && id.equals("бой")) FightProgress.замокСломан(true);
                  yield ok;
               }
               case "mine" -> OpenSkills.шахта() && MINE.contains(id) && доступШахта(id) && MineProgress.взять(id);
               case "fight" -> OpenSkills.бой() && FIGHT.contains(id) && доступБой(id) && FightProgress.взять(id);
               case "garden", "herd" -> FarmProgress.buy(request.branch(), id);
               default -> false;
            };
            var data = snapshot();
            data.putString("purchaseAccess", access.name());
            last.put(player.getUUID(), data.copy());
            data.putString("buyNotice", bought ? "Навык изучен!" : "Покупка отклонена: проверь условия");
            if (!bought) player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Боря: покупка отклонена, проверь условия."));
            send(player, data);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register(server -> {
         if (server.getTickCount() % 20 != 0) return;
         var players = server.getPlayerList().getPlayers();
         var online = new java.util.HashSet<java.util.UUID>();
         for (var player : players) {
            online.add(player.getUUID());
            var data = snapshotFor(player);
            if (!data.equals(last.put(player.getUUID(), data))) send(player, data);
         }
         last.keySet().retainAll(online);
      });
   }

   static boolean canSpendMinePoint() {
      return OpenSkills.шахта() && MINE.stream().anyMatch(id -> !MineProgress.взят(id) && доступШахта(id));
   }

   static boolean canSpendFightPoint() {
      return OpenSkills.бой() && FIGHT.stream().anyMatch(id -> !FightProgress.взят(id) && доступБой(id));
   }

   private static boolean доступШахта(String id) {
      int stage = switch (id) {
         case "к2" -> 2;
         case "к3", "сам", "удача1" -> 3;
         case "к4", "удача2", "находки" -> 4;
         case "к5", "удача3" -> 5;
         default -> 1;
      };
      if ((id.equals("сам") || id.equals("удача1")) && !MineProgress.взят("к3")) return false;
      if (id.equals("находки") && !MineProgress.взят("сам")) return false;
      if (id.startsWith("к") && stage > 1 && !MineProgress.взят("к" + (stage - 1))) return false;
      if (id.startsWith("удача") && !id.equals("удача1") &&
          !MineProgress.взят("удача" + (id.charAt(id.length()-1) - '1'))) return false;
      int count = 0;
      for (int i = 1; i < stage; i++) {
         if (MineProgress.взят("к" + i)) count++;
         if (i >= 3 && MineProgress.взят("удача" + (i-2))) count++;
         if (i == 3 && MineProgress.взят("сам")) count++;
         if (i == 4 && MineProgress.взят("находки")) count++;
         if (count < MineProgress.НУЖНО[i-1]) return false;
      }
      return true;
   }

   private static boolean доступБой(String id) {
      String предыдущий = switch (id) {
         case "размах" -> "м1";
         default -> id.length() == 2 && Character.isDigit(id.charAt(1)) && id.charAt(1) > '1'
            ? id.substring(0,1) + (id.charAt(1)-'1') : "";
      };
      if (!предыдущий.isEmpty() && !FightProgress.взят(предыдущий)) return false;
      int этап = этапБоя(id);
      for (int before = 1; before < этап; before++) {
         int граница = before;
         long открыто = FIGHT.stream().filter(k -> этапБоя(k) <= граница && FightProgress.взят(k)).count();
         if (открыто < FightProgress.НУЖНО[before - 1]) return false;
      }
      return true;
   }

   private static int этапБоя(String id) {
      return switch (id) {
         case "лук", "размах" -> 2;
         case "скелеты", "щит" -> 3;
         case "крипер", "прыжок" -> 4;
         default -> id.charAt(1) - '0';
      };
   }

   public static synchronized void unlockAll() {
      WorldSkills w = WorldSkills.get();
      var keys = new LinkedHashSet<>(w.открытые);
      BORYA.forEach(k -> keys.add("borya." + k));
      MINE.forEach(k -> keys.add("mine." + k));
      FIGHT.forEach(k -> keys.add("fight." + k));
      for (String branch : List.of("garden", "herd")) FarmRules.upgrades(branch).forEach(u -> keys.add(branch + "." + u.id()));
      w.gardenXp = w.herdXp = FarmRules.MAX_XP;
      keys.add("borya.все_разделы");
      w.открытые = List.copyOf(keys);
      w.уровеньШахты = MineProgress.ПОСЛЕДНИЙ;
      w.уровеньБоя = FightProgress.ПОСЛЕДНИЙ;
      w.опытШахты = w.опытБоя = 0;
      w.замокБояСломан = true;
      w.изменено();
   }

   private static PurchaseAccess access(net.minecraft.server.level.ServerPlayer player, net.donila.friend.entity.BoryaEntity cat) {
      boolean foreignNearby = cat == null && !player.level().getEntities(
         net.donila.friend.entity.ModEntities.BORYA, b -> b.isAlive() && b.distanceToSqr(player) <= 1024
            && b.companionOwner() != null && !b.isCompanionOwner(player)).isEmpty();
      return PurchaseAccess.evaluate(cat != null, cat == null ? 0 : cat.distanceToSqr(player),
         cat != null && cat.isCompanionOwner(player), cat != null && cat.companionOwner() != null,
         PersonalCompanionCommand.hasPersonalCompanion(player), foreignNearby);
   }

   private static net.minecraft.nbt.CompoundTag snapshotFor(net.minecraft.server.level.ServerPlayer player) {
      return snapshotFor(player, access(player, net.donila.friend.wheel.Wheel.ближний(player)));
   }

   private static net.minecraft.nbt.CompoundTag snapshotFor(net.minecraft.server.level.ServerPlayer player, PurchaseAccess access) {
      boolean personal = PersonalCompanionCommand.hasPersonalCompanion(player);
      try (var progress = personal ? WorldSkills.forOwner(player.level(), player.getUUID())
            : WorldSkills.forCat(null)) {
         var tag = snapshot();
         tag.putString("purchaseAccess", access.name());
         return tag;
      }
   }

   private static void sendCurrent(net.minecraft.server.level.ServerPlayer player) {
      send(player, snapshotFor(player));
   }

   private static void send(net.minecraft.server.level.ServerPlayer player, net.minecraft.nbt.CompoundTag data) {
      if (ServerPlayNetworking.canSend(player, State.TYPE)) ServerPlayNetworking.send(player, new State(data));
   }

   static net.minecraft.nbt.CompoundTag snapshot() {
      var w = WorldSkills.get();
      var tag = new net.minecraft.nbt.CompoundTag();
      var keys = new net.minecraft.nbt.ListTag();
      w.открытые.forEach(k -> keys.add(net.minecraft.nbt.StringTag.valueOf(k)));
      tag.put("skills", keys);
      tag.putInt("gardenXp", w.gardenXp);
      tag.putInt("herdXp", w.herdXp);
      tag.putInt("mineLevel", w.уровеньШахты);
      tag.putInt("minePoints", w.очкиШахты);
      tag.putInt("mineXp", w.опытШахты);
      tag.putInt("fightLevel", w.уровеньБоя);
      tag.putInt("fightPoints", w.очкиБоя);
      tag.putInt("fightXp", w.опытБоя);
      tag.putBoolean("fightOpen", w.замокБояСломан);
      tag.putLong("time", w.прожито);
      tag.putInt("used", w.очкиБориВзято);
      return tag;
   }

   public static void apply(net.minecraft.nbt.CompoundTag tag) {
      clientAccess = PurchaseAccess.decode(tag.getString("purchaseAccess").orElse(""));
      if (tag.contains("buyNotice")) localNotice(tag.getString("buyNotice").orElse(""));
      else if (!tag.contains("skills")) localNotice("");
      var w = WorldSkills.clientState();
      var keys = new java.util.ArrayList<String>();
      var nbt = tag.getListOrEmpty("skills");
      for (int i = 0; i < nbt.size(); i++) keys.add(nbt.getString(i).orElse(""));
      w.открытые = List.copyOf(keys);
      w.gardenXp = FarmRules.clampXp(tag.getInt("gardenXp").orElse(0));
      w.herdXp = FarmRules.clampXp(tag.getInt("herdXp").orElse(0));
      w.уровеньШахты = tag.getInt("mineLevel").orElse(0);
      w.очкиШахты = tag.getInt("minePoints").orElse(0);
      w.опытШахты = tag.getInt("mineXp").orElse(0);
      w.уровеньБоя = tag.getInt("fightLevel").orElse(0);
      w.очкиБоя = tag.getInt("fightPoints").orElse(0);
      w.опытБоя = tag.getInt("fightXp").orElse(0);
      w.замокБояСломан = tag.getBoolean("fightOpen").orElse(false);
      w.прожито = tag.getLong("time").orElse(0L);
      w.очкиБориВзято = tag.getInt("used").orElse(0);
   }

   public record State(net.minecraft.nbt.CompoundTag data) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
      public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<State> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(McFriend.id("skill_state"));
      static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, State> CODEC = net.minecraft.network.protocol.common.custom.CustomPacketPayload.codec((p,b) -> b.writeNbt(p.data), b -> new State(b.readNbt()));
      public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<State> type() { return TYPE; }
   }

   public record Buy(String branch, String id) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
      public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<Buy> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(McFriend.id("skill_buy"));
      static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, Buy> CODEC = net.minecraft.network.protocol.common.custom.CustomPacketPayload.codec(
         (p,b) -> { b.writeUtf(p.branch); b.writeUtf(p.id); },
         b -> new Buy(b.readUtf(16), b.readUtf(24)));
      public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<Buy> type() { return TYPE; }
   }
}
