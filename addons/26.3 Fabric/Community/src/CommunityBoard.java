package mcfriend.addons.community;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
public final class CommunityBoard implements ModInitializer {
   @Override public void onInitialize() {
      CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
         dispatcher.register(net.minecraft.commands.Commands.literal("borya").then(net.minecraft.commands.Commands.literal("board")
            .executes(c -> status(c.getSource()))
            .then(net.minecraft.commands.Commands.literal("set").requires(source -> source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
               .then(net.minecraft.commands.Commands.argument("goal", IntegerArgumentType.integer(1, 4096))
                  .executes(c -> set(c.getSource(), c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "goal")))))
            .then(net.minecraft.commands.Commands.literal("give").executes(c -> give(c.getSource(), c.getSource().getPlayerOrException())))
            .then(net.minecraft.commands.Commands.literal("take").requires(source -> source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
               .executes(c -> take(c.getSource(), c.getSource().getPlayerOrException()))))));
   }

   private static final class Board extends net.donila.friend.port.LegacyState {
      private static final net.donila.friend.port.LegacyState.Factory<Board> TYPE = new net.donila.friend.port.LegacyState.Factory<>(Board::new, Board::load, null);
      String item = "";
      int goal;
      int progress;
      int stored;
      net.minecraft.nbt.CompoundTag contributions = new net.minecraft.nbt.CompoundTag();

      private static Board load(net.minecraft.nbt.CompoundTag tag) {
         var board = new Board();
         board.item = tag.getString("item").orElse("");
         board.goal = tag.getInt("goal").orElse(0);
         board.progress = tag.getInt("progress").orElse(0);
         board.stored = tag.getInt("stored").orElse(0);
         board.contributions = tag.getCompoundOrEmpty("contributions");
         return board;
      }

      @Override public net.minecraft.nbt.CompoundTag method_75(net.minecraft.nbt.CompoundTag tag) {
         tag.putString("item", item);
         tag.putInt("goal", goal);
         tag.putInt("progress", progress);
         tag.putInt("stored", stored);
         tag.put("contributions", contributions);
         return tag;
      }
   }

   private static Board board(net.minecraft.commands.CommandSourceStack source) {
      return source.getServer().overworld().getDataStorage().computeIfAbsent(Board.TYPE.type("mcfriend_community_board"));
   }

   private static String id(net.minecraft.world.item.ItemStack stack) {
      return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
   }

   private static int status(net.minecraft.commands.CommandSourceStack source) {
      var board = board(source);
      if (board.goal == 0) return tell(source, "На доске пока нет общего поручения.", false);
      String personal = source.getEntity() instanceof net.minecraft.server.level.ServerPlayer player
         ? " Твой вклад: " + board.contributions.getInt(player.getUUID().toString()).orElse(0) + "." : "";
      return tell(source, "Соберите " + board.item + ": " + board.progress + "/" + board.goal + "." + personal, true);
   }

   private static int set(net.minecraft.commands.CommandSourceStack source, net.minecraft.server.level.ServerPlayer player, int goal) {
      var board = board(source);
      var held = player.getMainHandItem();
      if (held.isEmpty()) return tell(source, "Возьми в руку предмет, который нужно собирать.", false);
      if (board.stored != 0) return tell(source, "Сначала забери собранные предметы через /borya board take.", false);
      board.item = id(held);
      board.goal = goal;
      board.progress = 0;
      board.contributions = new net.minecraft.nbt.CompoundTag();
      board.setDirty();
      return status(source);
   }

   private static int give(net.minecraft.commands.CommandSourceStack source, net.minecraft.server.level.ServerPlayer player) {
      var board = board(source);
      if (board.goal == 0 || board.progress >= board.goal) return status(source);
      var held = player.getMainHandItem();
      if (player.isSpectator() || player.getAbilities().instabuild || held.isEmpty() || !id(held).equals(board.item)
         || !net.minecraft.world.item.ItemStack.isSameItemSameComponents(held, new net.minecraft.world.item.ItemStack(held.getItem()))) {
         return tell(source, "Возьми в руку обычный предмет из поручения. Участие доступно в выживании.", false);
      }
      int count = Math.min(board.goal - board.progress, held.getCount());
      held.shrink(count);
      board.progress += count;
      board.stored += count;
      String who = player.getUUID().toString();
      board.contributions.putInt(who, board.contributions.getInt(who).orElse(0) + count);
      board.setDirty();
      if (board.progress == board.goal) {
         for (var other : source.getServer().getPlayerList().getPlayers()) {
            other.sendSystemMessage(net.minecraft.network.chat.Component.literal("Боря: Общее поручение выполнено! Спасибо всем, кто помог."));
         }
      }
      return status(source);
   }

   private static int take(net.minecraft.commands.CommandSourceStack source, net.minecraft.server.level.ServerPlayer player) {
      var board = board(source);
      if (board.stored <= 0) return tell(source, "На доске пока нечего забирать.", false);
      var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(board.item));
      var stack = new net.minecraft.world.item.ItemStack(item);
      if (stack.isEmpty()) return tell(source, "Предмет из поручения больше недоступен.", false);
      int count = Math.min(board.stored, stack.getMaxStackSize());
      stack.setCount(count);
      player.getInventory().add(stack);
      int moved = count - stack.getCount();
      if (moved <= 0) return tell(source, "Освободи место в инвентаре.", false);
      board.stored -= moved;
      board.setDirty();
      return tell(source, "Забрано: " + moved + ". На доске осталось: " + board.stored + ".", true);
   }

   private static int tell(net.minecraft.commands.CommandSourceStack source, String message, boolean ok) {
      if (ok) source.sendSuccess(() -> net.minecraft.network.chat.Component.literal(message), false);
      else source.sendFailure(net.minecraft.network.chat.Component.literal(message));
      return ok ? 1 : 0;
   }
}
