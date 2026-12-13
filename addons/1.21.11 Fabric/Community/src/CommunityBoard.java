package mcfriend.addons.community;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.*;

public final class CommunityBoard implements ModInitializer {
   @Override public void onInitialize() {
      CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
         dispatcher.register(class_2170.method_9247("borya").then(class_2170.method_9247("board")
            .executes(c -> status(c.getSource()))
            .then(class_2170.method_9247("set").requires(source -> source.method_75037().hasPermission(net.minecraft.class_12099.field_63210))
               .then(class_2170.method_9244("goal", IntegerArgumentType.integer(1, 4096))
                  .executes(c -> set(c.getSource(), c.getSource().method_9207(), IntegerArgumentType.getInteger(c, "goal")))))
            .then(class_2170.method_9247("give").executes(c -> give(c.getSource(), c.getSource().method_9207())))
            .then(class_2170.method_9247("take").requires(source -> source.method_75037().hasPermission(net.minecraft.class_12099.field_63210))
               .executes(c -> take(c.getSource(), c.getSource().method_9207()))))));
   }

   private static final class Board extends net.donila.friend.port.LegacyState {
      private static final net.donila.friend.port.LegacyState.Factory<Board> TYPE = new net.donila.friend.port.LegacyState.Factory<>(Board::new, Board::load, null);
      String item = "";
      int goal;
      int progress;
      int stored;
      class_2487 contributions = new class_2487();

      private static Board load(class_2487 tag) {
         var board = new Board();
         board.item = tag.method_10558("item").orElse("");
         board.goal = tag.method_10550("goal").orElse(0);
         board.progress = tag.method_10550("progress").orElse(0);
         board.stored = tag.method_10550("stored").orElse(0);
         board.contributions = tag.method_68568("contributions");
         return board;
      }

      @Override public class_2487 method_75(class_2487 tag) {
         tag.method_10582("item", item);
         tag.method_10569("goal", goal);
         tag.method_10569("progress", progress);
         tag.method_10569("stored", stored);
         tag.method_10566("contributions", contributions);
         return tag;
      }
   }

   private static Board board(class_2168 source) {
      return source.method_9211().method_30002().method_17983().method_17924(Board.TYPE.type("mcfriend_community_board"));
   }

   private static String id(class_1799 stack) {
      return class_7923.field_41178.method_10221(stack.method_7909()).toString();
   }

   private static int status(class_2168 source) {
      var board = board(source);
      if (board.goal == 0) return tell(source, "На доске пока нет общего поручения.", false);
      String personal = source.method_9228() instanceof class_3222 player
         ? " Твой вклад: " + board.contributions.method_10550(player.method_5667().toString()).orElse(0) + "." : "";
      return tell(source, "Соберите " + board.item + ": " + board.progress + "/" + board.goal + "." + personal, true);
   }

   private static int set(class_2168 source, class_3222 player, int goal) {
      var board = board(source);
      var held = player.method_6047();
      if (held.method_7960()) return tell(source, "Возьми в руку предмет, который нужно собирать.", false);
      if (board.stored != 0) return tell(source, "Сначала забери собранные предметы через /borya board take.", false);
      board.item = id(held);
      board.goal = goal;
      board.progress = 0;
      board.contributions = new class_2487();
      board.method_80();
      return status(source);
   }

   private static int give(class_2168 source, class_3222 player) {
      var board = board(source);
      if (board.goal == 0 || board.progress >= board.goal) return status(source);
      var held = player.method_6047();
      if (player.method_7325() || player.method_31549().field_7477 || held.method_7960() || !id(held).equals(board.item)
         || !class_1799.method_31577(held, new class_1799(held.method_7909()))) {
         return tell(source, "Возьми в руку обычный предмет из поручения. Участие доступно в выживании.", false);
      }
      int count = Math.min(board.goal - board.progress, held.method_7947());
      held.method_7934(count);
      board.progress += count;
      board.stored += count;
      String who = player.method_5667().toString();
      board.contributions.method_10569(who, board.contributions.method_10550(who).orElse(0) + count);
      board.method_80();
      if (board.progress == board.goal) {
         for (var other : source.method_9211().method_3760().method_14571()) {
            other.method_64398(class_2561.method_43470("Боря: Общее поручение выполнено! Спасибо всем, кто помог."));
         }
      }
      return status(source);
   }

   private static int take(class_2168 source, class_3222 player) {
      var board = board(source);
      if (board.stored <= 0) return tell(source, "На доске пока нечего забирать.", false);
      var item = class_7923.field_41178.method_63535(class_2960.method_60654(board.item));
      var stack = new class_1799(item);
      if (stack.method_7960()) return tell(source, "Предмет из поручения больше недоступен.", false);
      int count = Math.min(board.stored, stack.method_7914());
      stack.method_7939(count);
      player.method_31548().method_7394(stack);
      int moved = count - stack.method_7947();
      if (moved <= 0) return tell(source, "Освободи место в инвентаре.", false);
      board.stored -= moved;
      board.method_80();
      return tell(source, "Забрано: " + moved + ". На доске осталось: " + board.stored + ".", true);
   }

   private static int tell(class_2168 source, String message, boolean ok) {
      if (ok) source.method_9226(() -> class_2561.method_43470(message), false);
      else source.method_9213(class_2561.method_43470(message));
      return ok ? 1 : 0;
   }
}
