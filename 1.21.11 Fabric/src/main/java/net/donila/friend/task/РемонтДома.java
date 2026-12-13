package net.donila.friend.task;

import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Terrain;
import net.minecraft.*;

public final class РемонтДома implements Task {
   private static final int MAX_DAMAGE = 1024;

   private static final class Damage extends net.donila.friend.port.LegacyState {
      private static final net.donila.friend.port.LegacyState.Factory<Damage> TYPE = new net.donila.friend.port.LegacyState.Factory<>(Damage::new, Damage::load, null);
      private final Map<class_2338, class_2680> blocks = new LinkedHashMap<>();

      static Damage of(class_3218 world) {
         return world.method_17983().method_17924(TYPE.type("mcfriend_creeper_damage"));
      }

      static Damage load(class_2487 tag) {
         var damage = new Damage();
         var blocks = tag.method_68569("blocks");
         var registry = class_7923.method_62715(class_7923.field_41175);
         for (int i = 0; i < Math.min(blocks.size(), MAX_DAMAGE); i++) {
            var entry = blocks.method_68582(i);
            var state = class_2512.method_10681(registry, entry.method_68568("state"));
            if (supported(state)) damage.blocks.put(class_2338.method_10092(entry.method_10537("pos").orElse(0L)), state);
         }
         return damage;
      }

      public class_2487 method_75(class_2487 tag) {
         var entries = new class_2499();
         blocks.forEach((pos, state) -> {
            var entry = new class_2487();
            entry.method_10544("pos", pos.method_10063());
            entry.method_10566("state", class_2512.method_10686(state));
            entries.add(entry);
         });
         tag.method_10566("blocks", entries);
         return tag;
      }
   }
   private class_2338 target;
   private class_2338 chest;
   private class_1542 dropped;
   private class_2680 state;
   private long retryAt;
   private int trip = -1;
   private boolean finished;

   public static boolean supported(class_2680 state) {
      var block = state.method_26204();
      return !state.method_26215() && !state.method_31709()
         && !(block instanceof class_2323) && !(block instanceof class_2244)
         && block.method_8389() != class_1802.field_8162;
   }

   public static void record(class_3218 world, Map<class_2338, class_2680> before) {
      if (before.isEmpty()) return;
      var damage = Damage.of(world);
      var queue = damage.blocks;
      if (queue.keySet().removeIf(pos -> world.method_8477(pos) && !world.method_8320(pos).method_26215())) damage.method_80();
      before.forEach((pos, state) -> {
         if (queue.size() < MAX_DAMAGE && world.method_8320(pos).method_26215()
            && queue.putIfAbsent(pos, state) == null) damage.method_80();
      });
   }

   public String name() { return "чинит дом"; }
   public int rank() { return 2; }

   public boolean claims(BoryaEntity borya) {
      if (!(borya.method_73183() instanceof class_3218 world) || world.method_75260() < retryAt
         || borya.method_6113() || borya.вОбмороке() || borya.switched("ходить за мной")
         || borya.свояШахта().вПоходе() || borya.дом().дом() == null) return false;
      retryAt = world.method_75260() + 100;
      var queue = Damage.of(world).blocks;
      if (queue.isEmpty()) return false;
      var candidates = queue.entrySet().stream()
         .filter(e -> e.getKey().method_10262(borya.method_24515()) <= 576)
         .filter(e -> BoryaBed.вДоме(borya.дом().дом(), e.getKey()))
         .filter(e -> world.method_8477(e.getKey()) && world.method_8320(e.getKey()).method_26215())
         .filter(e -> e.getValue().method_26184(world, e.getKey()))
         .sorted(Comparator.comparingDouble(e -> e.getKey().method_10262(borya.method_24515())))
         .toList();
      var missing = new HashSet<class_1792>();
      var home = borya.дом().дом();
      var drops = world.method_8390(class_1542.class, borya.method_5829().method_1014(16),
         item -> item.method_5805() && !item.method_6977() && !(item.method_24921() instanceof class_1657)
            && BoryaBed.вДоме(home, item.method_24515()));
      for (var entry : candidates) {
         state = entry.getValue();
         var item = state.method_26204().method_8389();
         if (missing.contains(item)) continue;
         chest = slot(borya) >= 0 ? null : ДеревянныеВещи.сундукС(borya, world, stack -> stack.method_31574(item));
         dropped = chest != null || slot(borya) >= 0 ? null : drops.stream()
            .filter(drop -> drop.method_6983().method_31574(item))
            .min(Comparator.comparingDouble(drop -> drop.method_24515().method_10262(borya.method_24515())))
            .orElse(null);
         if (chest != null || dropped != null || slot(borya) >= 0) {
            target = entry.getKey();
            return true;
         }
         missing.add(item);
      }
      state = null;
      return false;
   }

   private int slot(BoryaEntity borya) {
      for (int i = 0; i < borya.bag().method_5439(); i++) {
         if (borya.bag().method_5438(i).method_31574(state.method_26204().method_8389())) return i;
      }
      return -1;
   }

   public void begin(BoryaEntity borya) {
      finished = false;
      trip = -1;
      retryAt = borya.method_73183().method_75260() + 240;
   }

   public void tick(BoryaEntity borya) {
      if (!(borya.method_73183() instanceof class_3218 world) || !world.method_8477(target)
         || !world.method_8320(target).method_26215() || borya.дом().дом() == null
         || !BoryaBed.вДоме(borya.дом().дом(), target)) {
         finished = true;
         return;
      }
      if (dropped != null && (!dropped.method_5805() || dropped.method_6977()
         || !BoryaBed.вДоме(borya.дом().дом(), dropped.method_24515()))) {
         finished = true;
         return;
      }
      var destination = dropped != null ? dropped.method_24515() : chest == null ? target : chest;
      if (destination.method_10262(borya.method_24515()) <= 9
         && ((chest == null && dropped == null) || Box.visible(world, borya.method_33571(), destination))) {
         if (dropped != null) {
            var stack = dropped.method_6983();
            if (!stack.method_31574(state.method_26204().method_8389())
               || !borya.stow(stack.method_46651(1)).method_7960()) {
               finished = true;
               return;
            }
            stack.method_7934(1);
            if (stack.method_7960()) dropped.method_31472();
            dropped = null;
            if (trip >= 0 && borya.trip() == trip) borya.stop();
            trip = -1;
         } else if (chest != null) {
            var inventory = Box.at(world, chest);
            chest = null;
            if (inventory == null || Box.move(inventory, borya.bag(),
               item -> item.method_31574(state.method_26204().method_8389()), 1) == 0) finished = true;
            if (trip >= 0 && borya.trip() == trip) borya.stop();
            trip = -1;
         } else {
            int material = slot(borya);
            if (material >= 0 && world.method_8333(null, new class_238(target), entity -> entity instanceof class_1309 || entity instanceof class_10255).isEmpty()
               && state.method_26184(world, target) && place(world)) {
               borya.bag().method_5434(material, 1);
               borya.method_6104(class_1268.field_5808);
               var damage = Damage.of(world);
               if (damage.blocks.remove(target) != null) damage.method_80();
            }
            finished = true;
         }
         return;
      }
      if (trip >= 0) return;
      for (var side : class_2350.class_2353.field_11062) {
         var near = destination.method_10093(side);
         if (world.method_8477(near) && Terrain.standable(world, near, borya.method_17682()) && borya.sendTo(near)) {
            trip = borya.trip();
            return;
         }
      }
      finished = true;
   }

   private boolean place(class_3218 world) {
      Placed.ставитНачал();
      try {
         return world.method_8652(target, state, 3);
      } finally {
         Placed.ставитКончил();
      }
   }

   public boolean done(BoryaEntity borya) {
      return finished || borya.method_73183().method_75260() >= retryAt;
   }

   public void end(BoryaEntity borya) {
      if (trip >= 0 && borya.trip() == trip) borya.stop();
      target = null;
      chest = null;
      dropped = null;
      state = null;
      trip = -1;
   }
}
