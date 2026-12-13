package net.donila.friend.blueprint;

import java.util.*;
import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.*;

public final class Blueprint {
   public static final int LIMIT = 10_000;
   public static final int DEFAULT_LIMIT = 512;
   public static final int RADIUS = 48;
   public static final class_1792 ITEM = class_2378.method_10230(class_7923.field_41178,
      McFriend.id("blueprint"), new class_1792(new class_1792.class_1793().method_63686(net.minecraft.class_5321.method_29179(net.minecraft.class_7924.field_41197, net.donila.friend.McFriend.id("blueprint"))).method_7889(1)));
   public record Cell(class_2338 pos, class_2680 state) {}

   public record Request(String name, long[] positions, int[] states) implements class_8710 {
      public static final class_9154<Request> TYPE = new class_9154<>(McFriend.id("blueprint_export"));
      static final class_9139<class_2540, Request> CODEC = class_8710.method_56484(Request::write, Request::read);

      public class_9154<Request> method_56479() { return TYPE; }

      private void write(class_2540 buffer) {
         buffer.method_10788(name, 64);
         buffer.method_10804(positions.length);
         for (int i = 0; i < positions.length; i++) {
            buffer.writeLong(positions[i]);
            buffer.method_10804(states[i]);
         }
      }

      private static Request read(class_2540 buffer) {
         String name = buffer.method_10800(64);
         int size = buffer.method_10816();
         if (size < 1 || size > LIMIT) throw new io.netty.handler.codec.DecoderException("Invalid blueprint size");
         long[] positions = new long[size];
         int[] states = new int[size];
         for (int i = 0; i < size; i++) {
            positions[i] = buffer.readLong();
            states[i] = buffer.method_10816();
         }
         return new Request(name, positions, states);
      }
   }

   public static void register() {
      PayloadTypeRegistry.playC2S().register(Request.TYPE, Request.CODEC);
      // Keep the payload codec for compatibility with existing clients.
      // Export is disabled while the Litematica integration is being reworked.
   }

   public static boolean supported(class_2680 state) {
      var block = state.method_26204();
      return !state.method_26215() && (!state.method_31709() || block instanceof class_2244 || block instanceof class_2281) && state.method_26227().method_15769()
         && block.method_8389() instanceof class_1747 item && item.method_7711() == block
         && !(block instanceof class_2302) && !(block instanceof class_2320)
         && !(block instanceof class_2488)
         && !(block instanceof class_2482 && state.method_11654(class_2741.field_12485) == class_2771.field_12682);
   }

   public static boolean primary(Cell cell) {
      var state = cell.state();
      return (!(state.method_26204() instanceof class_2323) || state.method_11654(class_2741.field_12533) == class_2756.field_12607)
          && (!(state.method_26204() instanceof class_2244) || state.method_11654(class_2741.field_12483) != class_2742.field_12560);
   }

   static class_2338 partner(Cell cell) {
      var state = cell.state();
      if (state.method_26204() instanceof class_2323) return cell.pos().method_10084();
      if (state.method_26204() instanceof class_2244) return cell.pos().method_10093(state.method_11654(class_2741.field_12481));
      return null;
   }

   public static boolean completePairs(List<Cell> cells) {
      var byPos = new HashMap<class_2338, Cell>();
      for (var cell : cells) if (byPos.put(cell.pos(), cell) != null) return false;
      int paired = 0;
      for (var cell : cells) {
         if (!primary(cell)) continue;
         var pos = partner(cell);
         if (pos == null) continue;
         var other = byPos.get(pos);
         if (other == null || primary(other) || cell.state().method_26204() != other.state().method_26204()
             || !cell.state().method_11654(class_2741.field_12481).equals(other.state().method_11654(class_2741.field_12481))) return false;
         paired++;
      }
      return paired == cells.stream().filter(cell -> !primary(cell)).count();
   }

   static boolean allowed(class_3222 player, class_2338 pos) {
      var world = player.method_51469();
      return pos.method_10262(player.method_24515()) <= RADIUS * RADIUS
         && world.method_24794(pos) && world.method_8477(pos) && world.method_8505(player, pos);
   }

   private static void export(Request request, class_3222 player) {
      if (player.method_7325() || player.method_31548().method_55753(stack -> stack.method_31574(ITEM))) return;
      var world = player.method_51469();
      if (request.positions.length < 1 || request.positions.length > LIMIT || request.positions.length != request.states.length) return;
      var palette = new class_2499();
      var indices = new HashMap<class_2680, Integer>();
      var stateIds = new int[request.positions.length];
      var plan = new ArrayList<Cell>(request.positions.length);
      var seen = new HashSet<class_2338>();
      for (int i = 0; i < request.positions.length; i++) {
         var pos = class_2338.method_10092(request.positions[i]);
         var state = clean(class_2248.method_9531(request.states[i]));
         if (!allowed(player, pos) || !seen.add(pos) || !supported(state)) {
            tell(player, "Чертёж содержит неподдерживаемые блоки или выходит за доступную область.");
            return;
         }
         stateIds[i] = indices.computeIfAbsent(state, key -> {
            int index = palette.size();
            palette.add(class_2512.method_10686(key));
            return index;
         });
         plan.add(new Cell(pos, state));
      }
      if (!completePairs(plan)) {
         tell(player, "В схеме есть дверь или кровать без второй половины.");
         return;
      }
      class_1799 stack = new class_1799(ITEM);
      class_9279.method_57452(class_9334.field_49628, stack, tag -> {
         tag.method_10582("name", request.name.strip());
         tag.method_10582("world", world.method_27983().method_29177().toString());
         tag.method_10564("positions", request.positions.clone());
         tag.method_10539("indices", stateIds);
         tag.method_10566("palette", palette);
      });
      if (player.method_31548().method_7394(stack)) {
         tell(player, "Чертёж в инвентаре. ПКМ — материалы. Брось лист Боре и нажми R.");
      } else {
         tell(player, "Освободи одну ячейку для чертежа.");
      }
   }

   private static class_2680 clean(class_2680 state) {
      return state.method_26204() instanceof class_2244 ? state.method_11657(class_2244.field_9968, false) : state;
   }

   public static class_2487 data(class_1799 stack) {
      var component = stack.method_58694(class_9334.field_49628);
      return component == null ? new class_2487() : component.method_57461();
   }

   public static List<Cell> cells(class_2487 tag, class_7225.class_7874 registries) {
      if (tag.method_10545("positions")) return packedCells(tag, registries);
      var entries = tag.method_68569("cells");
      if (entries.size() > LIMIT) return List.of();
      var registry = registries.method_46762(class_7924.field_41254);
      List<Cell> result = new ArrayList<>();
      for (int i = 0; i < entries.size(); i++) {
         var entry = entries.method_68582(i);
         var state = class_2512.method_10681(registry, entry.method_68568("state"));
         if (!supported(state)) return List.of();
         result.add(new Cell(class_2338.method_10092(entry.method_10537("pos").orElse(0L)), state));
      }
      result.sort(Comparator.comparingInt(cell -> cell.pos().method_10264()));
      return result;
   }

   private static List<Cell> packedCells(class_2487 tag, class_7225.class_7874 registries) {
      var positions = tag.method_10565("positions").orElse(new long[0]);
      var ids = tag.method_10561("indices").orElse(new int[0]);
      var palette = tag.method_68569("palette");
      if (positions.length > LIMIT || positions.length != ids.length || palette.size() > positions.length) return List.of();
      var registry = registries.method_46762(class_7924.field_41254);
      var states = new class_2680[palette.size()];
      for (int i = 0; i < states.length; i++) {
         states[i] = class_2512.method_10681(registry, palette.method_68582(i));
         if (!supported(states[i])) return List.of();
      }
      List<Cell> result = new ArrayList<>(positions.length);
      for (int i = 0; i < positions.length; i++) {
         if (ids[i] < 0 || ids[i] >= states.length) return List.of();
         result.add(new Cell(class_2338.method_10092(positions[i]), states[ids[i]]));
      }
      result.sort(Comparator.comparingInt(cell -> cell.pos().method_10264()));
      return result;
   }

   static void tell(class_3222 player, String message) {
      player.method_7353(class_2561.method_43470(message), false);
   }
}
