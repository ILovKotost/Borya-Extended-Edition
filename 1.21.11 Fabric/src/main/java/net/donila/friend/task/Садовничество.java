package net.donila.friend.task;

import java.util.UUID;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.FarmProgress;
import net.minecraft.*;

public final class Садовничество implements Task {
   public static final class_1792 WAND = class_2378.method_10230(class_7923.field_41178,
      net.donila.friend.McFriend.id("garden_wand"), new class_1792(new class_1792.class_1793().method_63686(net.minecraft.class_5321.method_29179(net.minecraft.class_7924.field_41197, net.donila.friend.McFriend.id("garden_wand"))).method_7889(1)));
   private record Corner(class_3218 world, class_2338 first, UUID cat, long until) {}
   private static final java.util.Map<UUID, Corner> corners = new java.util.WeakHashMap<>();

   public static void register() {
      net.fabricmc.fabric.api.event.player.AttackBlockCallback.EVENT.register((player, world, hand, pos, face) -> {
         if (!player.method_5998(hand).method_31574(WAND) || player.method_7325()) return class_1269.field_5811;
         if (player instanceof class_3222 owner) select(owner, pos, true);
         return class_1269.field_5812;
      });
      net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
         if (!player.method_5998(hand).method_31574(WAND) || player.method_7325()) return class_1269.field_5811;
         if (player instanceof class_3222 owner) select(owner, hit.method_17777(), false);
         return class_1269.field_5812;
      });
   }

   public static boolean giveWand(class_3222 owner) {
      if (!owner.method_31548().method_55753(stack -> stack.method_31574(WAND))
          && !owner.method_31548().method_7394(new class_1799(WAND))) return false;
      tell(owner, "ПКМ по двум углам — прямоугольник. ЛКМ — добавить или убрать клетку. Shift + ПКМ — сбросить первый угол. Назначь сундук через R.");
      return true;
   }

   private static void select(class_3222 owner, class_2338 hit, boolean single) {
      var id = owner.method_5667();
      var world = owner.method_51469();
      if (!single && owner.method_5715()) {
         corners.remove(id);
         tell(owner, "Разметка сброшена.");
         return;
      }
      var cat = net.donila.friend.wheel.Wheel.ближний(owner);
      try (var progress = net.donila.friend.skills.WorldSkills.forCat(cat)) {
         selectFor(owner, hit, single, id, world, cat);
      }
   }

   private static void selectFor(class_3222 owner, class_2338 hit, boolean single, UUID id, class_3218 world, BoryaEntity cat) {
      if (!открыт() || cat == null || cat.method_5858(owner) > 576
          || cat.companionOwner() != null && !cat.isCompanionOwner(owner) || !cat.свояШахта().грядка().может(owner)) {
         tell(owner, "Для разметки нужен Боря рядом и открытое садовничество.");
         return;
      }
      var block = world.method_8320(hit);
      var pos = block.method_26204() instanceof class_2344 || soil(block) ? hit.method_10084() : hit;
      if(cane(world,pos)){for(int n=0;n<16&&cane(world,pos.method_10074());n++)pos=pos.method_10074();}
      if (!world.method_8505(owner, pos) || !world.method_8505(owner, pos.method_10074()) || !world.method_8477(pos) ||
          !грядка(world, pos) && !(world.method_8320(pos.method_10074()).method_26204() instanceof class_2344)
             && !soil(world.method_8320(pos.method_10074())) && !cane(world,pos)) {
         tell(owner, "Выбери культуру, землю, дёрн или вспаханную грядку.");
         return;
      }
      if (single) {
         corners.remove(id);
         var plot = cat.свояШахта().грядка();
         if (plot.toggle(owner, pos)) {
            plot.outline(owner);
            tell(owner, "Клеток в грядке: " + plot.cells.size() + ". Сундук урожая назначается через R.");
         } else {
            tell(owner, "Грядка вмещает до 256 клеток. Отмечай землю в пределах 16 блоков от первой клетки.");
         }
         return;
      }
      var first = corners.get(id);
      if (first == null || first.world != world || first.until < world.method_75260() || !first.cat.equals(cat.method_5667())) {
         corners.put(id, new Corner(world, pos, cat.method_5667(), world.method_75260() + 1200));
         tell(owner, "Первый угол отмечен. Выбери второй.");
      } else if (cat.свояШахта().грядка().area(owner, first.first, pos)) {
         corners.remove(id);
         cat.свояШахта().грядка().outline(owner);
         tell(owner, "Грядка отмечена. Посмотри на сундук урожая и открой R.");
      } else {
         tell(owner, "Углы должны быть на одной высоте, размер — до 16×16.");
      }
   }

   public static int command(class_3222 owner, String action) {
      var cat = net.donila.friend.wheel.Wheel.ближний(owner);
      try (var progress = net.donila.friend.skills.WorldSkills.forCat(cat)) {
         return commandFor(owner, action, cat);
      }
   }

   private static int commandFor(class_3222 owner, String action, BoryaEntity cat) {
      if (!открыт() || cat == null || cat.method_5858(owner) > 576) {
         tell(owner, "Изучи садовничество и подойди к Боре.");
         return 0;
      }
      var plot = cat.свояШахта().грядка();
      if (cat.companionOwner() != null && !cat.isCompanionOwner(owner) || !plot.может(owner)) return 0;
      boolean done = switch (action) {
         case "wand" -> giveWand(owner);
         case "chest" -> plot.склад(owner, взгляд(owner));
         case "show" -> plot.outline(owner);
         default -> false;
      };
      if (action.equals("chest")) tell(owner, done ? "Сундук урожая назначен." : "Посмотри на сундук рядом с отмеченной грядкой.");
      if (action.equals("show") && !done) tell(owner, "Сначала отметь грядку палочкой.");
      return done ? 1 : 0;
   }

   private static void tell(class_3222 owner, String message) {
      owner.method_7353(class_2561.method_43470(message), true);
   }

   private class_2338 цель;
   private final java.util.Map<class_2338, Long> retry = new java.util.HashMap<>();
   private int маршрут = -1;
   private long предел;
   private long снова;
   private boolean готово;
   private int batch;
   private long nextAction;

   public static boolean открыт() {
      return OpenSkills.открыт("borya", "сад");
   }

   public static class_2338 взгляд(class_3222 игрок) {
      if (игрок.method_5745(5.0, 1.0F, false) instanceof class_3965 блок
          && блок.method_17783() == class_239.class_240.field_1332) {
         return блок.method_17777();
      }
      return null;
   }

   public static boolean грядка(class_3218 мир, class_2338 где) {
      return где != null && мир.method_8477(где) && (семена(мир.method_8320(где)) != null || cane(мир,где));
   }

   public static boolean сундук(class_3218 мир, class_2338 где) {
      return где != null && мир.method_8477(где)
         && мир.method_8320(где).method_26204() instanceof class_2281
         && !Box.trapped(мир, где) && Box.at(мир, где) != null;
   }

   private static class_1792 семена(class_2680 s) {
      if (s.method_27852(class_2246.field_10293)) return class_1802.field_8317;
      if (s.method_27852(class_2246.field_10609)) return class_1802.field_8179;
      if (s.method_27852(class_2246.field_10247)) return class_1802.field_8567;
      if (s.method_27852(class_2246.field_10341)) return class_1802.field_8309;
      return null;
   }

   public String name() { return "Садовничество"; }
   public int rank() { return 11; }

   public boolean claims(BoryaEntity боря) {
      if (!открыт() || боря.switched("ходить за мной") || net.donila.friend.meter.Tiredness.устал(боря) || боря.свояШахта().вПоходе()
          || !(боря.method_73183() instanceof class_3218 мир)
          || !мир.method_64395().method_76185(class_1928.field_19388)
          || боря.field_6012 % FarmProgress.gardenScan() != 0 || мир.method_75260() < снова) {
         return false;
      }
      Грядка план = боря.свояШахта().грядка();
      if (!план.готова(мир) || !боря.method_24515().method_19771(план.центр, 24.0)) {
         return false;
      }
      this.цель = nextCrop(боря, мир, план);
      return this.цель != null;
   }

   private class_2338 nextCrop(BoryaEntity боря, class_3218 мир, Грядка план) {
      if (!(мир.method_18470(план.игрок) instanceof class_3222 player) || !мир.method_8505(player, план.сундук)) return null;
      long now = мир.method_75260();
      retry.values().removeIf(until -> until <= now);
      class_2338 nearest = null;
      double distance = Double.MAX_VALUE;
      for (var где : план.positions()) {
         double d = где.method_19770(боря.method_73189());
         if (d < distance && !retry.containsKey(где) && мир.method_8505(player, где) && мир.method_8505(player, где.method_10074())
             && можноРаботать(боря, мир, где, план.сундук) && (достаёт(боря, мир, где) || место(боря, мир, где) != null)) {
            nearest = где.method_10062();
            distance = d;
         }
      }
      return nearest;
   }

   private static boolean достаёт(BoryaEntity боря, class_3218 мир, class_2338 где) {
      if(где.method_19770(боря.method_73189())>6.25)return false;
      if(Box.visible(мир,боря.method_33571(),где))return true;
      // Raycast can hit the top of the exact crop before reaching its center.
      if(cane(мир,где))return Box.visible(мир,боря.method_33571(),где.method_10084());
      return false;
   }

   private static boolean cane(class_3218 world,class_2338 pos){return pos!=null&&world.method_8477(pos)&&class_7923.field_41175.method_10221(world.method_8320(pos).method_26204()).toString().equals("minecraft:sugar_cane");}
   private static boolean caneReady(class_3218 world,class_2338 pos){return cane(world,pos)&&!cane(world,pos.method_10074())&&cane(world,pos.method_10084());}
   private static boolean зрелое(class_3218 мир, class_2338 где) {
      if(caneReady(мир,где))return true;
      if (!грядка(мир, где)) return false;
      class_2680 s = мир.method_8320(где);
      return s.method_26204() instanceof class_2302 растение && растение.method_9825(s);
   }

   private static class_2338 место(BoryaEntity боря, class_3218 мир, class_2338 где) {
      class_2338 ближе = null;
      double даль = Double.MAX_VALUE;
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            if (dx * dx + dz * dz > 4) continue;
            var шаг = где.method_10069(dx, 0, dz);
            if (!мир.method_8477(шаг) || Terrain.wet(мир, шаг)) continue;
            // Farmland is a partial-height floor. The route node is its own cell.
            if (мир.method_8320(шаг.method_10074()).method_26204() instanceof class_2344) шаг = шаг.method_10074();
            double до = шаг.method_19770(боря.method_73189());
            if (до >= даль || !Terrain.standable(мир, шаг, боря.method_17682())) continue;
            var eyes = new class_243(шаг.method_10263() + .5,
               Terrain.footHeight(мир, шаг) + боря.method_5751(), шаг.method_10260() + .5);
            if (!Box.visible(мир, eyes, где)) continue;
            даль = до;
            ближе = шаг;
         }
      }
      return ближе;
   }

   public void begin(BoryaEntity боря) {
      готово = false;
      batch = 0;
      nextAction = 0;
      маршрут = -1;
      предел = боря.method_73183().method_75260() + 300L;
   }

   public void tick(BoryaEntity боря) {
      if (!(боря.method_73183() instanceof class_3218 мир)) {
         готово = true;
         return;
      }
      Грядка план = боря.свояШахта().грядка();
      if (мир.method_75260() < nextAction) return;
      if (!открыт() || боря.switched("ходить за мной") || net.donila.friend.meter.Tiredness.устал(боря) || !мир.method_64395().method_76185(class_1928.field_19388) || !план.готова(мир) || !план.внутри(цель) || !можноРаботать(боря, мир, цель, план.сундук) || мир.method_75260() >= предел) {
         if (цель != null && мир.method_75260() >= предел) retry.put(цель, мир.method_75260() + FarmProgress.gardenRetry());
         снова = мир.method_75260() + 40L;
         готово = true;
         return;
      }
      if (достаёт(боря, мир, цель)) {
         if (мир.method_18470(план.игрок) instanceof class_3222 игрок
             && мир.method_8505(игрок, цель) && мир.method_8505(игрок, план.сундук)) {
            if (caneReady(мир,цель)) harvestCane(боря,мир,цель,план.сундук,игрок);
            else if (зрелое(мир, цель)) собрать(боря, мир, цель, план.сундук);
            else if (грядка(мир, цель) && !cane(мир,цель)) fertilize(боря, мир, цель);
            else if (мир.method_8505(игрок, цель.method_10074())) {
               if (soil(мир.method_8320(цель.method_10074()))) till(боря, мир, цель);
               else посадить(боря, мир, цель, план.сундук);
            }
         }
         if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
         маршрут = -1;
         if (можноРаботать(боря, мир, цель, план.сундук)) retry.put(цель, мир.method_75260() + FarmProgress.gardenRetry());
         if (++batch < FarmProgress.gardenBatch() && !net.donila.friend.meter.Tiredness.устал(боря) && (цель = nextCrop(боря, мир, план)) != null) {
            предел = мир.method_75260() + 300L;
            nextAction = мир.method_75260() + FarmProgress.gardenDelay();
            return;
         }
         снова = мир.method_75260() + 20L;
         готово = true;
         return;
      }
      if (маршрут == -1 || боря.trip() != маршрут) {
         class_2338 куда = место(боря, мир, цель);
         if (куда != null && боря.sendTo(куда)) {
            маршрут = боря.trip();
         } else {
            retry.put(цель, мир.method_75260() + FarmProgress.gardenRetry());
            снова = мир.method_75260() + 40L;
            готово = true;
         }
      }
   }

   private record Seed(class_1263 inventory, int slot, class_2302 crop) {}

   private static Seed seedIn(class_1263 inventory) {
      if (inventory == null) return null;
      for (int i = 0; i < inventory.method_5439(); i++) {
         var stack = inventory.method_5438(i);
         if (!stack.method_7960() && stack.method_7909() instanceof class_1747 item
            && item.method_7711() instanceof class_2302 crop && семена(crop.method_9564()) == item) return new Seed(inventory, i, crop);
      }
      return null;
   }

   private static Seed seed(BoryaEntity cat, class_3218 world, class_2338 chest) {
      // The harvest chest is an output. Only seeds handed to Borya are used for new cells.
      return seedIn(cat.bag());
   }

   private static boolean soil(class_2680 state) {
      return state.method_27852(class_2246.field_10566) || state.method_27852(class_2246.field_10219);
   }

   private static class_1799 hoe(BoryaEntity cat) {
      if (cat.method_6047().method_7909() instanceof class_1794) return cat.method_6047();
      for (int i = 0; i < cat.bag().method_5439(); i++) {
         var stack = cat.bag().method_5438(i);
         if (!stack.method_7960() && stack.method_7909() instanceof class_1794) return stack;
      }
      return class_1799.field_8037;
   }

   private static void till(BoryaEntity cat, class_3218 world, class_2338 pos) {
      var tool = hoe(cat);
      if (tool.method_7960() || !world.method_8320(pos).method_26215()) return;
      if (world.method_8652(pos.method_10074(), class_2246.field_10362.method_9564(), 3)) {
         tool.method_7970(1, cat, class_1304.field_6173);
         cat.bag().method_5431();
         cat.method_6104(class_1268.field_5808);
         FarmProgress.award(cat, "garden", 1);
      }
   }

   private static class_1799 meal(BoryaEntity cat) {
      if (!FarmProgress.has("garden", "fertilize")) return class_1799.field_8037;
      for (int i=0;i<cat.bag().method_5439();i++) {
         var stack=cat.bag().method_5438(i);
         if (stack.method_31574(class_1802.field_8324)) return stack;
      }
      return class_1799.field_8037;
   }

   private static void fertilize(BoryaEntity cat, class_3218 world, class_2338 pos) {
      var stack=meal(cat);
      if (!stack.method_7960() && грядка(world,pos) && !зрелое(world,pos) && class_1752.method_7720(stack,world,pos)) {
         cat.bag().method_5431();
         cat.method_6104(class_1268.field_5808);
      }
   }

   private static boolean можноРаботать(BoryaEntity cat, class_3218 world, class_2338 pos, class_2338 chest) {
      return зрелое(world, pos) || грядка(world,pos) && !cane(world,pos) && !meal(cat).method_7960() || world.method_8477(pos) && world.method_8320(pos).method_26215()
         && (world.method_8320(pos.method_10074()).method_26204() instanceof class_2344 && seed(cat, world, chest) != null
            || soil(world.method_8320(pos.method_10074())) && !hoe(cat).method_7960());
   }

   static boolean посадить(BoryaEntity cat, class_3218 world, class_2338 pos, class_2338 chest) {
      var seed = seed(cat, world, chest);
      if (seed == null || !world.method_8320(pos).method_26215()) return false;
      var state = seed.crop.method_9828(0);
      if (!state.method_26184(world, pos) || !world.method_8652(pos, state, 3)) return false;
      seed.inventory.method_5434(seed.slot, 1);
      seed.inventory.method_5431();
      cat.method_6104(class_1268.field_5808);
      FarmProgress.award(cat, "garden", 1);
      return true;
   }

   private static boolean harvestCane(BoryaEntity cat,class_3218 world,class_2338 base,class_2338 chest,class_3222 owner){
      if(!caneReady(world,base)||!сундук(world,chest))return false;
      // Only harvest normal 2-3 block tall canes, preserving the planted base.
      int top=cane(world,base.method_10086(2))?2:1;
      if(cane(world,base.method_10086(top+1)))return false;
      var box=Box.at(world,chest);if(box==null)return false;
      // Check every harvested block before making any change.
      for(int y=1;y<=top;y++)if(!world.method_8505(owner,base.method_10086(y)))return false;
      boolean harvested=false;
      for(int y=top;y>=1;y--){var pos=base.method_10086(y);if(!cane(world,pos))continue;
         var loot=class_2248.method_9609(world.method_8320(pos),world,pos,null,cat,class_1799.field_8037);
         if(!world.method_8651(pos,false,cat))continue;
         for(var stack:loot){var tmp=new class_1277(stack);Box.move(tmp,box,s->true,stack.method_7947());if(!tmp.method_5438(0).method_7960())class_2248.method_9577(world,pos,tmp.method_5438(0));}
         FarmProgress.award(cat,"garden",3);harvested=true;
      }if(harvested)cat.method_6104(class_1268.field_5808);return harvested;
   }

   static boolean собрать(BoryaEntity боря, class_3218 мир, class_2338 где, class_2338 сундук) {
      if (cane(мир,где)||!зрелое(мир, где) || !сундук(мир, сундук)) return false;
      class_2680 state = мир.method_8320(где);
      class_1792 seed = семена(state);
      var loot = class_2248.method_9609(state, мир, где, null, боря, class_1799.field_8037);
      class_1799 посадка = loot.stream().filter(s -> s.method_31574(seed)).findFirst().orElse(null);
      if (!мир.method_8652(где, ((class_2302)state.method_26204()).method_9828(0), 3)) {
         return false;
      }
      if (посадка != null) посадка.method_7934(1);
      class_1263 ящик = Box.at(мир, сундук);
      for (class_1799 урожай : loot) {
         if (урожай.method_7960()) continue;
         class_1277 временный = new class_1277(урожай);
         if (FarmProgress.has("garden", "seeds") && урожай.method_31574(seed)) {
            int held=0;
            for(int i=0;i<боря.bag().method_5439();i++) {
               var stack=боря.bag().method_5438(i);
               if(stack.method_31574(seed)) held+=stack.method_7947();
            }
            var incoming=временный.method_5438(0);
            int keep=Math.min(incoming.method_7947(),Math.max(0,16-held));
            if(keep>0) {
               var rest=боря.stow(incoming.method_46651(keep));
               incoming.method_7934(keep-rest.method_7947());
            }
         }
         if (ящик != null) Box.move(временный, ящик, s -> true, временный.method_5438(0).method_7947());
         if (!временный.method_5438(0).method_7960()) class_2248.method_9577(мир, где, временный.method_5438(0));
      }
      боря.method_6104(class_1268.field_5808);
      FarmProgress.award(боря, "garden", 3);
      return true;
   }

   public boolean done(BoryaEntity боря) { return готово; }

   public void end(BoryaEntity боря) {
      if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
      маршрут = -1;
      цель = null;
   }

   public static final class Грядка {
      private final java.util.Set<class_2338> cells = new java.util.LinkedHashSet<>();
      private class_2338 центр;
      private class_2338 min;
      private class_2338 max;
      private class_2338 сундук;
      private String измерение = "";
      private UUID игрок;

      public boolean отметить(class_3222 кто, class_2338 где) {
         if (!грядка(кто.method_51469(), где) || !может(кто) || !кто.method_51469().method_8505(кто, где)) return false;
         cells.clear();
         this.центр = где.method_10062();
         this.min = this.max = null;
         this.сундук = null;
         this.игрок = кто.method_5667();
         this.измерение = измерение(кто.method_51469());
         return true;
      }

      boolean area(class_3222 owner, class_2338 a, class_2338 b) {
         if (!может(owner) || a.method_10264() != b.method_10264() ||
             Math.abs(a.method_10263() - b.method_10263()) >= 16 || Math.abs(a.method_10260() - b.method_10260()) >= 16) return false;
         var world = owner.method_51469();
         for (var pos : class_2338.method_10097(a, b))
            if (!world.method_8477(pos) || !world.method_8505(owner, pos)) return false;
         cells.clear();
         min = new class_2338(Math.min(a.method_10263(), b.method_10263()), a.method_10264(), Math.min(a.method_10260(), b.method_10260()));
         max = new class_2338(Math.max(a.method_10263(), b.method_10263()), a.method_10264(), Math.max(a.method_10260(), b.method_10260()));
         центр = new class_2338((min.method_10263() + max.method_10263()) >> 1, a.method_10264(), (min.method_10260() + max.method_10260()) >> 1);
         игрок = owner.method_5667();
         измерение = измерение(world);
         сундук = null;
         return true;
      }

      private Iterable<class_2338> positions() {
         return cells.isEmpty() ? class_2338.method_10097(min(), max()) : cells;
      }

      private boolean toggle(class_3222 owner, class_2338 pos) {
         if (!может(owner)) return false;
         String dimension = измерение(owner.method_51469());
         if (cells.isEmpty() || !dimension.equals(измерение)) {
            cells.clear();
            центр = pos.method_10062();
            min = max = null;
            сундук = null;
         }
         if (!cells.remove(pos)) {
            if (cells.size() >= 256 || !центр.method_19771(pos, 17.0)) return false;
            cells.add(pos.method_10062());
         }
         if (cells.isEmpty()) {
            центр = null;
            сундук = null;
         }
         игрок = owner.method_5667();
         измерение = dimension;
         return true;
      }

      private class_2338 min() { return min == null ? центр.method_10069(-1,0,-1) : min; }
      private class_2338 max() { return max == null ? центр.method_10069(1,0,1) : max; }

      boolean outline(class_3222 owner) {
         var world = owner.method_51469();
         if (центр == null || !может(owner) || !измерение.equals(измерение(world))) return false;
         for (var pos : positions()) {
               world.method_14199(class_2398.field_11211, false, false, pos.method_10263() + .5, pos.method_10264() + .24, pos.method_10260() + .5, 1, .0, .0, .0, 0);
         }
         return true;
      }

      public boolean склад(class_3222 кто, class_2338 где) {
         if (центр == null || !может(кто) || !измерение.equals(измерение(кто.method_51469()))
             || !сундук(кто.method_51469(), где) || !кто.method_51469().method_8505(кто, где) || !центр.method_19771(где, min == null && cells.isEmpty() ? 8.0 : 24.0)) return false;
         сундук = где.method_10062();
         return true;
      }

      public boolean может(class_3222 кто) {
         return игрок == null || игрок.equals(кто.method_5667());
      }

      class_2338 видимая(BoryaEntity боря, class_3218 мир) {
         if (центр != null && измерение.equals(измерение(мир)) && грядка(мир, центр)
             && боря.method_24515().method_19771(центр, 5.0) && Box.visible(мир, боря.method_33571(), центр)) {
            return центр;
         }
         return null;
      }

      private boolean готова(class_3218 мир) {
         return центр != null && измерение.equals(измерение(мир)) && сундук(мир, сундук);
      }

      private boolean внутри(class_2338 где) {
         if (!cells.isEmpty()) return cells.contains(где);
         return где != null && центр != null && где.method_10264() == центр.method_10264()
            && где.method_10263() >= min().method_10263() && где.method_10263() <= max().method_10263()
            && где.method_10260() >= min().method_10260() && где.method_10260() <= max().method_10260();
      }

      private static String измерение(class_3218 мир) {
         return мир.method_27983().method_29177().toString();
      }

      void save(class_2487 tag) {
         if (центр == null || игрок == null) return;
         class_2487 nbt = new class_2487();
         nbt.method_10544("center", центр.method_10063());
         if (min != null && max != null) {
            nbt.method_10544("min", min.method_10063());
            nbt.method_10544("max", max.method_10063());
         }
         if (!cells.isEmpty()) nbt.method_10564("cells", cells.stream().mapToLong(class_2338::method_10063).toArray());
         if (сундук != null) nbt.method_10544("chest", сундук.method_10063());
         nbt.method_10582("dimension", измерение);
         nbt.method_67494("owner", net.minecraft.class_4844.field_40825, игрок);
         tag.method_10566("McFriendGarden", nbt);
      }

      void load(class_2487 tag) {
         class_2487 nbt = tag.method_68568("McFriendGarden");
         cells.clear();
         for (long pos : nbt.method_10565("cells").orElse(new long[0])) {
            if (cells.size() >= 256) break;
            cells.add(class_2338.method_10092(pos));
         }
         центр = nbt.method_10545("center") ? class_2338.method_10092(nbt.method_10537("center").orElse(0L)) : null;
         min = nbt.method_10545("min") ? class_2338.method_10092(nbt.method_10537("min").orElse(0L)) : null;
         max = nbt.method_10545("max") ? class_2338.method_10092(nbt.method_10537("max").orElse(0L)) : null;
         сундук = nbt.method_10545("chest") ? class_2338.method_10092(nbt.method_10537("chest").orElse(0L)) : null;
         измерение = nbt.method_10558("dimension").orElse("");
         игрок = nbt.method_67491("owner", net.minecraft.class_4844.field_40825).isPresent() ? nbt.method_67491("owner", net.minecraft.class_4844.field_40825).orElseThrow() : null;
      }
   }
}
