package net.donila.friend.skills;

import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;
import net.donila.friend.McFriend;
import net.donila.friend.debug.PersonalCompanionCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.*;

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
   private final java.util.Map<java.util.UUID, class_2487> last = new java.util.HashMap<>();

   public void onInitialize() {
      PayloadTypeRegistry.playS2C().register(State.TYPE, State.CODEC);
      PayloadTypeRegistry.playC2S().register(Buy.TYPE, Buy.CODEC);
      ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sendCurrent(handler.method_32311()));
      ServerPlayNetworking.registerGlobalReceiver(Buy.TYPE, (request, context) -> context.server().execute(() -> {
         var player = context.player();
         var cat = net.donila.friend.wheel.Wheel.ближний(player);
         var access = access(player, cat);
         if (!access.allowed()) {
            var data = snapshotFor(player, access);
            last.put(player.method_5667(), data.method_10553());
            data.method_10582("buyNotice", access.message());
            send(player, data);
            player.method_7353(class_2561.method_43470("Боря: " + access.message()), false);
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
            data.method_10582("purchaseAccess", access.name());
            last.put(player.method_5667(), data.method_10553());
            data.method_10582("buyNotice", bought ? "Навык изучен!" : "Покупка отклонена: проверь условия");
            if (!bought) player.method_7353(class_2561.method_43470("Боря: покупка отклонена, проверь условия."), false);
            send(player, data);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register(server -> {
         if (server.method_3780() % 20 != 0) return;
         var players = server.method_3760().method_14571();
         var online = new java.util.HashSet<java.util.UUID>();
         for (var player : players) {
            online.add(player.method_5667());
            var data = snapshotFor(player);
            if (!data.equals(last.put(player.method_5667(), data))) send(player, data);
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

   private static PurchaseAccess access(class_3222 player, net.donila.friend.entity.BoryaEntity cat) {
      boolean foreignNearby = cat == null && !player.method_51469().method_18198(
         net.donila.friend.entity.ModEntities.BORYA, b -> b.method_5805() && b.method_5858(player) <= 1024
            && b.companionOwner() != null && !b.isCompanionOwner(player)).isEmpty();
      return PurchaseAccess.evaluate(cat != null, cat == null ? 0 : cat.method_5858(player),
         cat != null && cat.isCompanionOwner(player), cat != null && cat.companionOwner() != null,
         PersonalCompanionCommand.hasPersonalCompanion(player), foreignNearby);
   }

   private static class_2487 snapshotFor(class_3222 player) {
      return snapshotFor(player, access(player, net.donila.friend.wheel.Wheel.ближний(player)));
   }

   private static class_2487 snapshotFor(class_3222 player, PurchaseAccess access) {
      boolean personal = PersonalCompanionCommand.hasPersonalCompanion(player);
      try (var progress = personal ? WorldSkills.forOwner(player.method_51469(), player.method_5667())
            : WorldSkills.forCat(null)) {
         var tag = snapshot();
         tag.method_10582("purchaseAccess", access.name());
         return tag;
      }
   }

   private static void sendCurrent(class_3222 player) {
      send(player, snapshotFor(player));
   }

   private static void send(class_3222 player, class_2487 data) {
      if (ServerPlayNetworking.canSend(player, State.TYPE)) ServerPlayNetworking.send(player, new State(data));
   }

   static class_2487 snapshot() {
      var w = WorldSkills.get();
      var tag = new class_2487();
      var keys = new class_2499();
      w.открытые.forEach(k -> keys.add(class_2519.method_23256(k)));
      tag.method_10566("skills", keys);
      tag.method_10569("gardenXp", w.gardenXp);
      tag.method_10569("herdXp", w.herdXp);
      tag.method_10569("mineLevel", w.уровеньШахты);
      tag.method_10569("minePoints", w.очкиШахты);
      tag.method_10569("mineXp", w.опытШахты);
      tag.method_10569("fightLevel", w.уровеньБоя);
      tag.method_10569("fightPoints", w.очкиБоя);
      tag.method_10569("fightXp", w.опытБоя);
      tag.method_10556("fightOpen", w.замокБояСломан);
      tag.method_10544("time", w.прожито);
      tag.method_10569("used", w.очкиБориВзято);
      return tag;
   }

   public static void apply(class_2487 tag) {
      clientAccess = PurchaseAccess.decode(tag.method_10558("purchaseAccess").orElse(""));
      if (tag.method_10545("buyNotice")) localNotice(tag.method_10558("buyNotice").orElse(""));
      else if (!tag.method_10545("skills")) localNotice("");
      var w = WorldSkills.clientState();
      var keys = new java.util.ArrayList<String>();
      var nbt = tag.method_68569("skills");
      for (int i = 0; i < nbt.size(); i++) keys.add(nbt.method_10608(i).orElse(""));
      w.открытые = List.copyOf(keys);
      w.gardenXp = FarmRules.clampXp(tag.method_10550("gardenXp").orElse(0));
      w.herdXp = FarmRules.clampXp(tag.method_10550("herdXp").orElse(0));
      w.уровеньШахты = tag.method_10550("mineLevel").orElse(0);
      w.очкиШахты = tag.method_10550("minePoints").orElse(0);
      w.опытШахты = tag.method_10550("mineXp").orElse(0);
      w.уровеньБоя = tag.method_10550("fightLevel").orElse(0);
      w.очкиБоя = tag.method_10550("fightPoints").orElse(0);
      w.опытБоя = tag.method_10550("fightXp").orElse(0);
      w.замокБояСломан = tag.method_10577("fightOpen").orElse(false);
      w.прожито = tag.method_10537("time").orElse(0L);
      w.очкиБориВзято = tag.method_10550("used").orElse(0);
   }

   public record State(class_2487 data) implements class_8710 {
      public static final class_9154<State> TYPE = new class_9154<>(McFriend.id("skill_state"));
      static final class_9139<class_2540, State> CODEC = class_8710.method_56484((p,b) -> b.method_10794(p.data), b -> new State(b.method_10798()));
      public class_9154<State> method_56479() { return TYPE; }
   }

   public record Buy(String branch, String id) implements class_8710 {
      public static final class_9154<Buy> TYPE = new class_9154<>(McFriend.id("skill_buy"));
      static final class_9139<class_2540, Buy> CODEC = class_8710.method_56484(
         (p,b) -> { b.method_10814(p.branch); b.method_10814(p.id); },
         b -> new Buy(b.method_10800(16), b.method_10800(24)));
      public class_9154<Buy> method_56479() { return TYPE; }
   }
}
