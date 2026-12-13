package net.donila.friend.debug;

import net.donila.friend.entity.Появление;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import java.util.UUID;

public final class PersonalCompanionCommand extends net.donila.friend.port.LegacyState {
   private static final net.donila.friend.port.LegacyState.Factory<PersonalCompanionCommand> TYPE =
      new net.donila.friend.port.LegacyState.Factory<>(PersonalCompanionCommand::new, PersonalCompanionCommand::load, null);
   private net.minecraft.nbt.CompoundTag companions = new net.minecraft.nbt.CompoundTag();

   static void register() {
      CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> {
         var root = net.minecraft.commands.Commands.literal("borya");
         for (String action : java.util.List.of("share", "unshare")) {
            root.then(net.minecraft.commands.Commands.literal(action)
               .then(net.minecraft.commands.Commands.argument("игрок", net.minecraft.commands.arguments.EntityArgument.player()).executes(context ->
                  share(context.getSource().getPlayerOrException(), net.minecraft.commands.arguments.EntityArgument.getPlayer(context, "игрок"), action.equals("share")))));
         }
         for (String command : java.util.List.of("pen", "station", "house")) {
            var node = net.minecraft.commands.Commands.literal(command);
            for (String action : switch (command) {
               case "pen" -> java.util.List.of("start", "end");
               case "house" -> java.util.List.of("here", "clear", "visit");
               default -> java.util.List.of("chest", "furnace", "crafting", "furnace_add", "furnace_clear");
            }) {
               node.then(net.minecraft.commands.Commands.literal(action).executes(context -> {
                  var player = context.getSource().getPlayerOrException();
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
         dispatcher.register(net.minecraft.commands.Commands.literal("borya")
            .then(net.minecraft.commands.Commands.literal("summon").requires(source -> source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
               .then(net.minecraft.commands.Commands.argument("игрок", net.minecraft.commands.arguments.EntityArgument.player())
                  .executes(context -> spawn(context.getSource(), net.minecraft.commands.arguments.EntityArgument.getPlayer(context, "игрок")))
                  .then(net.minecraft.commands.Commands.literal("replace_missing").executes(context -> spawn(context.getSource(), net.minecraft.commands.arguments.EntityArgument.getPlayer(context, "игрок"), true)))
                  .then(net.minecraft.commands.Commands.literal("mcfriend:borya")
                     .executes(context -> spawn(context.getSource(), net.minecraft.commands.arguments.EntityArgument.getPlayer(context, "игрок"))))))));
   }

   private static int share(net.minecraft.server.level.ServerPlayer owner, net.minecraft.server.level.ServerPlayer guest, boolean allow) {
      var cat = net.donila.friend.wheel.Wheel.ближний(owner);
      if (cat == null || cat.distanceToSqr(owner) > 256 || !cat.isCompanionOwner(owner) || owner == guest) return 0;
      boolean changed = cat.setCompanionGuest(guest.getUUID(), allow);
      owner.sendOverlayMessage(net.minecraft.network.chat.Component.literal(changed ? allow ? "Доступ выдан." : "Доступ отозван."
         : "Список гостей не изменился. Максимум 12 игроков."));
      return changed ? 1 : 0;
   }

   private static int spawn(net.minecraft.commands.CommandSourceStack source, net.minecraft.server.level.ServerPlayer player) { return spawn(source, player, false); }

   private static int spawn(net.minecraft.commands.CommandSourceStack source, net.minecraft.server.level.ServerPlayer player, boolean replaceMissing) {
      var state = source.getServer().overworld().getDataStorage()
         .computeIfAbsent(TYPE.type("mcfriend_personal_companions"));
      String key = player.getUUID().toString();
      if (state.companions.read(key, net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).isPresent()) {
         UUID existing = state.companions.read(key, net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).orElseThrow();
         // Only clear a registration if a loaded entity is confirmed dead.
         boolean dead = false;
         boolean found = false;
         for (var world : source.getServer().getAllLevels()) {
            if (world.getEntity(existing) instanceof net.donila.friend.entity.BoryaEntity cat) {
               found = true;
               dead = !cat.isAlive() && !cat.вОбмороке() && !cat.погиб();
               break;
            }
         }
         if (!dead && (found || !replaceMissing)) {
            source.sendFailure(net.minecraft.network.chat.Component.literal(found ? "У этого игрока уже есть личный Боря." : "Боря не загружен. Если точно удалён: /borya summon <игрок> replace_missing"));
            return 0;
         }
      }
      if (!net.donila.friend.entity.BoryaEntity.allowedWorld(player.level())) {
         source.sendFailure(net.minecraft.network.chat.Component.literal("Призови Борю в обычном мире или установи аддон для этого измерения."));
         return 0;
      }
      var cat = existingSingleplayerCompanion(source, player);
      boolean adopted = cat != null;
      if (adopted) {
         cat.bindCompanion(player.getUUID());
      } else {
         cat = Появление.spawnFor(player, true);
      }
      if (cat == null) {
         source.sendFailure(net.minecraft.network.chat.Component.literal("Не удалось призвать Борю рядом с игроком."));
         return 0;
      }
      state.companions.store(key, net.minecraft.core.UUIDUtil.AUTHLIB_CODEC, cat.getUUID());
      state.setDirty();
      source.sendSuccess(() -> net.minecraft.network.chat.Component.literal(adopted
         ? "Боря из этого мира теперь твой напарник."
         : "Личный Боря появился рядом с " + player.getName().getString() + "."), false);
      return 1;
   }

   private static net.donila.friend.entity.BoryaEntity existingSingleplayerCompanion(net.minecraft.commands.CommandSourceStack source, net.minecraft.server.level.ServerPlayer player) {
      if (!source.getServer().isSingleplayer()) return null;
      return source.getServer().overworld().getEntities(net.donila.friend.entity.ModEntities.BORYA,
            cat -> cat.isAlive() && cat.companionOwner() == null)
         .stream().min(java.util.Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
   }

   public static boolean hasPersonalCompanion(net.minecraft.server.level.ServerPlayer player) {
      return personalCompanionId(player) != null;
   }

   public static UUID personalCompanionId(net.minecraft.server.level.ServerPlayer player) {
      var state = player.level().getServer().overworld().getDataStorage()
         .computeIfAbsent(TYPE.type("mcfriend_personal_companions"));
      String key = player.getUUID().toString();
      return state.companions.read(key, net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).isPresent() ? state.companions.read(key, net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).orElseThrow() : null;
   }

   public static void forget(net.minecraft.server.level.ServerLevel world, UUID owner, UUID cat) {
      var state = world.getServer().overworld().getDataStorage()
         .computeIfAbsent(TYPE.type("mcfriend_personal_companions"));
      String key = owner.toString();
      if (state.companions.read(key, net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).isPresent() && state.companions.read(key, net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).orElseThrow().equals(cat)) {
         state.companions.remove(key);
         state.setDirty();
      }
   }

   private static PersonalCompanionCommand load(net.minecraft.nbt.CompoundTag tag) {
      var state = new PersonalCompanionCommand();
      state.companions = tag.getCompoundOrEmpty("companions");
      return state;
   }

   @Override
   public net.minecraft.nbt.CompoundTag method_75(net.minecraft.nbt.CompoundTag tag) {
      tag.put("companions", companions);
      return tag;
   }
}
