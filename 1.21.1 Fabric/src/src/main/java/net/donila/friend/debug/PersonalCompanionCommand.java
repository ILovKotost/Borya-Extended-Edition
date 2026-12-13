package net.donila.friend.debug;

import net.donila.friend.entity.Появление;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.*;
import java.util.UUID;

public final class PersonalCompanionCommand extends class_18 {
   private static final class_8645<PersonalCompanionCommand> TYPE =
      new class_8645<>(PersonalCompanionCommand::new, PersonalCompanionCommand::load, null);
   private class_2487 companions = new class_2487();

   static void register() {
      CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> {
         var root = class_2170.method_9247("borya");
         for (String action : java.util.List.of("share", "unshare")) {
            root.then(class_2170.method_9247(action)
               .then(class_2170.method_9244("игрок", class_2186.method_9305()).executes(context ->
                  share(context.getSource().method_9207(), class_2186.method_9315(context, "игрок"), action.equals("share")))));
         }
         for (String command : java.util.List.of("pen", "station", "house")) {
            var node = class_2170.method_9247(command);
            for (String action : switch (command) {
               case "pen" -> java.util.List.of("start", "end");
               case "house" -> java.util.List.of("here", "clear", "visit");
               default -> java.util.List.of("chest", "furnace", "crafting", "furnace_add", "furnace_clear");
            }) {
               node.then(class_2170.method_9247(action).executes(context -> {
                  var player = context.getSource().method_9207();
                  var cat = net.donila.friend.wheel.Wheel.ближний(player);
                  try (var progress = net.donila.friend.skills.WorldSkills.forCat(cat)) {
                     return net.donila.friend.task.CompanionCare.mark(player, action);
                  }
               }));
            }
            root.then(node);
         }
         dispatcher.register(root);
      });
      CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
         dispatcher.register(class_2170.method_9247("borya")
            .then(class_2170.method_9247("summon").requires(source -> source.method_9259(2))
               .then(class_2170.method_9244("игрок", class_2186.method_9305())
                  .executes(context -> spawn(context.getSource(), class_2186.method_9315(context, "игрок")))
                  .then(class_2170.method_9247("replace_missing").executes(context -> spawn(context.getSource(), class_2186.method_9315(context, "игрок"), true)))
                  .then(class_2170.method_9247("mcfriend:borya")
                     .executes(context -> spawn(context.getSource(), class_2186.method_9315(context, "игрок"))))))));
   }

   private static int share(class_3222 owner, class_3222 guest, boolean allow) {
      var cat = net.donila.friend.wheel.Wheel.ближний(owner);
      if (cat == null || cat.method_5858(owner) > 256 || !cat.isCompanionOwner(owner) || owner == guest) return 0;
      boolean changed = cat.setCompanionGuest(guest.method_5667(), allow);
      owner.method_7353(class_2561.method_43470(changed ? allow ? "Доступ выдан." : "Доступ отозван."
         : "Список гостей не изменился. Максимум 12 игроков."), true);
      return changed ? 1 : 0;
   }

   private static int spawn(class_2168 source, class_3222 player) { return spawn(source, player, false); }

   private static int spawn(class_2168 source, class_3222 player, boolean replaceMissing) {
      var state = source.method_9211().method_30002().method_17983()
         .method_17924(TYPE, "mcfriend_personal_companions");
      String key = player.method_5667().toString();
      if (state.companions.method_25928(key)) {
         UUID existing = state.companions.method_25926(key);
         // Only clear a registration if a loaded entity is confirmed dead.
         boolean dead = false;
         boolean found = false;
         for (var world : source.method_9211().method_3738()) {
            if (world.method_14190(existing) instanceof net.donila.friend.entity.BoryaEntity cat) {
               found = true;
               dead = !cat.method_5805() && !cat.вОбмороке() && !cat.погиб();
               break;
            }
         }
         if (!dead && (found || !replaceMissing)) {
            source.method_9213(class_2561.method_43470(found ? "У этого игрока уже есть личный Боря." : "Боря не загружен. Если точно удалён: /borya summon <игрок> replace_missing"));
            return 0;
         }
      }
      if (!net.donila.friend.entity.BoryaEntity.allowedWorld(player.method_51469())) {
         source.method_9213(class_2561.method_43470("Призови Борю в обычном мире или установи аддон для этого измерения."));
         return 0;
      }
      var cat = Появление.spawnFor(player, true);
      if (cat == null) {
         source.method_9213(class_2561.method_43470("Не удалось призвать Борю рядом с игроком."));
         return 0;
      }
      state.companions.method_25927(key, cat.method_5667());
      state.method_80();
      source.method_9226(() -> class_2561.method_43470(
         "Личный Боря появился рядом с " + player.method_5477().getString() + "."), false);
      return 1;
   }

   public static boolean hasPersonalCompanion(class_3222 player) {
      return personalCompanionId(player) != null;
   }

   public static UUID personalCompanionId(class_3222 player) {
      var state = player.method_51469().method_8503().method_30002().method_17983()
         .method_17924(TYPE, "mcfriend_personal_companions");
      String key = player.method_5667().toString();
      return state.companions.method_25928(key) ? state.companions.method_25926(key) : null;
   }

   public static void forget(class_3218 world, UUID owner, UUID cat) {
      var state = world.method_8503().method_30002().method_17983()
         .method_17924(TYPE, "mcfriend_personal_companions");
      String key = owner.toString();
      if (state.companions.method_25928(key) && state.companions.method_25926(key).equals(cat)) {
         state.companions.method_10551(key);
         state.method_80();
      }
   }

   private static PersonalCompanionCommand load(class_2487 tag, class_7225.class_7874 registries) {
      var state = new PersonalCompanionCommand();
      state.companions = tag.method_10562("companions");
      return state;
   }

   @Override
   public class_2487 method_75(class_2487 tag, class_7225.class_7874 registries) {
      tag.method_10566("companions", companions);
      return tag;
   }
}
