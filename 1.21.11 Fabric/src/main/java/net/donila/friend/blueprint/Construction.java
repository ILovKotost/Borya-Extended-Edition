package net.donila.friend.blueprint;

import java.util.*;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Task;
import net.donila.friend.wheel.WheelShow;
import net.minecraft.*;

public final class Construction implements Task {
   public static final String CONFIRM = "blueprint_confirm";
   public static final String CANCEL = "blueprint_cancel";
   private static final Map<BoryaEntity, Job> jobs = new WeakHashMap<>();
   private record Job(UUID owner, class_3218 world, List<Blueprint.Cell> cells, Map<class_2338, Blueprint.Cell> byPos) {
      Job(UUID owner, class_3218 world, List<Blueprint.Cell> cells) {
         this(owner, world, new ArrayList<>(cells), new HashMap<>());
         cells.forEach(cell -> byPos.put(cell.pos(), cell));
      }
   }
   private UUID asked;
   private Job job;
   private Blueprint.Cell target;
   private int route = -1;
   private int placed;
   private long deadline;
   private boolean finished;
   private boolean fetching;

   private static class_1542 dropped(BoryaEntity cat, class_3222 player) {
      if (cat.method_5858(player) > 64) return null;
      return player.method_51469().method_8390(class_1542.class, cat.method_5829().method_1014(3),
         item -> item.method_5805() && item.method_24921() == player && item.method_6983().method_31574(Blueprint.ITEM))
         .stream().min(Comparator.comparingDouble(cat::method_5858)).orElse(null);
   }

   public static void answers(class_3222 player, BoryaEntity cat, List<WheelShow.Ответ> answers) {
      Job active = jobs.get(cat);
      if (active != null && active.owner.equals(player.method_5667())) {
         answers.add(new WheelShow.Ответ(CANCEL, "Остановить стройку", true, ""));
      } else if (dropped(cat, player) != null) {
         String reason = cat.relationship() < 7 ? "Нужно доверие 7" : active != null ? "Боря уже строит" : "";
         answers.add(new WheelShow.Ответ(CONFIRM, "Строй по чертежу", reason.isEmpty(), reason));
      }
   }

   public static boolean choose(class_3222 player, BoryaEntity cat, String choice) {
      if (CANCEL.equals(choice)) {
         Job active = jobs.get(cat);
         if (active != null && active.owner.equals(player.method_5667())) jobs.remove(cat);
         return true;
      }
      var item = dropped(cat, player);
      if (item == null || player.method_7325() || cat.relationship() < 7 || jobs.containsKey(cat)) return false;
      var world = player.method_51469();
      var data = Blueprint.data(item.method_6983());
      var cells = Blueprint.cells(data, player.method_56673());
      if (!world.method_27983().method_29177().toString().equals(data.method_10558("world").orElse(""))
         || cells.isEmpty() || !Blueprint.completePairs(cells) || cells.stream().anyMatch(cell -> !Blueprint.allowed(player, cell.pos()))) {
         Blueprint.tell(player, "Чертёж недоступен здесь. Проверь измерение и расстояние до стройки.");
         return true;
      }
      if (!player.method_31548().method_7394(item.method_6983().method_7972())) {
         Blueprint.tell(player, "Освободи ячейку, чтобы забрать чертёж обратно.");
         return true;
      }
      item.method_31472();
      jobs.put(cat, new Job(player.method_5667(), world, cells));
      cat.bubble().сказать("Начинаю стройку. Материалы возьму из мешка.");
      return true;
   }

   public String name() { return "строит по чертежу"; }
   public int rank() { return 19; }

   public boolean claims(BoryaEntity cat) {
      if (!(cat.method_73183() instanceof class_3218 world) || cat.method_6113() || cat.вОбмороке()
         || cat.свояШахта().вПоходе() || cat.method_5854() != null) return false;
      Job next = jobs.get(cat);
      if (next != null) return next.world == world;
      if (cat.field_6012 % 20 == 0) {
         var nearby = world.method_8390(class_1542.class, cat.method_5829().method_1014(3),
            item -> item.method_5805() && item.method_6983().method_31574(Blueprint.ITEM)
               && item.method_24921() instanceof class_3222 player && cat.allowsCompanionUse(player));
         if (!nearby.isEmpty() && !nearby.getFirst().method_5667().equals(asked) && !cat.bubble().говорит()) {
            asked = nearby.getFirst().method_5667();
            cat.bubble().сказать(cat.relationship() < 7 ? "Я пока не умею строить по чертежам." : "Что мне с этим делать? Нажми R.");
         }
      }
      return false;
   }

   public void begin(BoryaEntity cat) {
      job = jobs.get(cat);
      finished = false;
      target = null;
      route = -1;
      placed = 0;
      fetching = false;
   }

   private int material(BoryaEntity cat, Blueprint.Cell cell) {
      var item = cell.state().method_26204().method_8389();
      for (int i = 0; i < cat.bag().method_5439(); i++)
         if (cat.bag().method_5438(i).method_31574(item)) return i;
      return -1;
   }

   public void tick(BoryaEntity cat) {
      var world = job.world;
      var owner = world.method_18456().stream().filter(p -> p.method_5667().equals(job.owner)).findFirst().orElse(null);
      if (owner == null || owner.method_7325() || cat.relationship() < 7) {
         finished = true;
         return;
      }
      if (cat.field_6012 % 5 != 0) return;
      if (fetching) {
         fetchMaterials(cat, owner);
         return;
      }
      var alreadyBuilt = new HashSet<class_2338>();
      for (var cell : job.cells) {
         if (!Blueprint.primary(cell) || !world.method_8477(cell.pos()) || !world.method_8320(cell.pos()).equals(cell.state())) continue;
         var other = pairedCell(cell);
         if (other != null && world.method_8477(other.pos()) && world.method_8320(other.pos()).equals(other.state())) {
            alreadyBuilt.add(cell.pos());
            alreadyBuilt.add(other.pos());
         }
      }
      job.cells.removeIf(cell -> alreadyBuilt.contains(cell.pos()));
      job.cells.removeIf(cell -> world.method_8477(cell.pos()) && world.method_8320(cell.pos()).equals(cell.state()) && Blueprint.partner(cell) == null && Blueprint.primary(cell));
      if (target == null) {
         target = job.cells.stream().filter(Blueprint::primary).filter(cell -> Blueprint.allowed(owner, cell.pos())
            && world.method_8320(cell.pos()).method_26215()
            && cell.state().method_26184(world, cell.pos()) && readyPair(world, cell) && material(cat, cell) >= 0).findFirst().orElse(null);
         if (target == null) {
            if (!job.cells.isEmpty() && fetchMaterials(cat, owner)) return;
            Blueprint.tell(owner, job.cells.isEmpty() ? "Боря: Стройка готова!" :
               "Боря: Поставил блоков: " + placed + ". " + missing(cat));
            finished = true;
            return;
         }
         deadline = world.method_75260() + 240;
      }
      var pos = target.pos();
      var partner = pairedCell(target);
      if (partner != null && (!Blueprint.allowed(owner, partner.pos()) || !readyPair(world, target))) {
         finished = true;
         Blueprint.tell(owner, "Боря: Освободи место для обеих половин двери или кровати.");
         return;
      }
      if (!Blueprint.allowed(owner, pos) || !world.method_8320(pos).method_26215() ||
         !target.state().method_26184(world, pos) || world.method_75260() >= deadline) {
         Blueprint.tell(owner, "Боря: Не могу добраться до блока или поставить его. Чертёж остался у тебя.");
         finished = true;
         return;
      }
      if (cat.method_5707(pos.method_46558()) <= 9 && Box.visible(world, cat.method_33571(), pos)
         && clear(world, pos) && (partner == null || clear(world, partner.pos()))) {
         int slot = material(cat, target);
         if (slot >= 0) {
            Placed.ставитНачал();
            try {
               if (place(world, target, partner)) {
                  cat.bag().method_5434(slot, 1);
                  cat.method_6104(class_1268.field_5808);
                  job.cells.remove(target);
                  if (partner != null) job.cells.remove(partner);
                  placed++;
               }
            } finally {
               Placed.ставитКончил();
            }
         }
         clearRoute(cat);
         target = null;
      } else if (route < 0) {
         for (var side : class_2350.class_2353.field_11062) {
            var near = pos.method_10093(side);
            if (world.method_8477(near) && Terrain.standable(world, near, cat.method_17682())
               && Box.visible(world, near.method_46558().method_1031(0, cat.method_5751(), 0), pos)
               && cat.sendTo(near)) {
               route = cat.trip();
               break;
            }
         }
      }
   }

   private boolean fetchMaterials(BoryaEntity cat, class_3222 owner) {
      var world = job.world;
      var chest = cat.care().assignedPosition(world, "chest");
      if (chest == null || !cat.isCompanionOwner(owner) || !Blueprint.allowed(owner, chest)) {
         fetching = false;
         clearRoute(cat);
         return false;
      }
      var inventory = Box.at(world, chest);
      if (inventory == null || Box.trapped(world, chest)) {
         fetching = false;
         clearRoute(cat);
         return false;
      }
      var needed = new LinkedHashMap<class_1792, Integer>();
      for (var cell : job.cells) {
         if (Blueprint.primary(cell) && Blueprint.allowed(owner, cell.pos())
            && world.method_8320(cell.pos()).method_26215() && cell.state().method_26184(world, cell.pos())
            && readyPair(world, cell) && material(cat, cell) < 0) {
            needed.merge(cell.state().method_26204().method_8389(), 1, Integer::sum);
         }
      }
      needed.keySet().removeIf(item -> !Box.has(inventory, stack -> stack.method_31574(item)));
      if (needed.isEmpty() || fetching && world.method_75260() >= deadline) {
         fetching = false;
         clearRoute(cat);
         if (!needed.isEmpty()) {
            finished = true;
            Blueprint.tell(owner, "Боря: Не смог дойти до своего сундука за материалами.");
         }
         return false;
      }
      if (cat.method_5707(chest.method_46558()) <= 9 && Box.visible(world, cat.method_33571(), chest)) {
         int moved = 0;
         for (var entry : needed.entrySet()) {
            moved += Box.move(inventory, cat.bag(), stack -> stack.method_31574(entry.getKey()),
               Math.min(64, entry.getValue()));
            if (moved >= 64) break;
         }
         fetching = false;
         clearRoute(cat);
         if (moved > 0) {
            cat.bubble().сказать("Взял материалы из своего сундука.");
            return true;
         }
         finished = true;
         Blueprint.tell(owner, "Боря: В мешке нет места для материалов.");
         return false;
      }
      if (fetching) return true;
      for (var side : class_2350.class_2353.field_11062) {
         var near = chest.method_10093(side);
         if (world.method_8477(near) && Terrain.standable(world, near, cat.method_17682()) && cat.sendTo(near)) {
            route = cat.trip();
            fetching = true;
            deadline = world.method_75260() + 240;
            return true;
         }
      }
      return false;
   }

   private Blueprint.Cell pairedCell(Blueprint.Cell first) {
      var pos = Blueprint.partner(first);
      return pos == null ? null : job.byPos.get(pos);
   }

   private boolean readyPair(class_3218 world, Blueprint.Cell first) {
      var other = pairedCell(first);
      if (Blueprint.partner(first) == null) return true;
      return other != null && world.method_8477(other.pos()) && world.method_8320(other.pos()).method_26215()
         && (!(first.state().method_26204() instanceof class_2244)
             || world.method_8320(other.pos().method_10074()).method_26234(world, other.pos().method_10074()));
   }

   private static boolean clear(class_3218 world, class_2338 pos) {
      return world.method_8333(null, new class_238(pos), entity -> entity instanceof class_1309 || entity instanceof class_10255).isEmpty();
   }

   private static boolean place(class_3218 world, Blueprint.Cell first, Blueprint.Cell other) {
      if (other == null) return world.method_8652(first.pos(), first.state(), 3);
      var previous = world.method_8320(first.pos());
      if (!world.method_8652(first.pos(), first.state(), 2)) return false;
      if (world.method_8652(other.pos(), other.state(), 3)) {
         world.method_8452(first.pos(), first.state().method_26204(), null);
         return true;
      }
      world.method_8652(first.pos(), previous, 3);
      return false;
   }

   private String missing(BoryaEntity cat) {
      var counts = new LinkedHashMap<class_1792, Integer>();
      for (var cell : job.cells) if (Blueprint.primary(cell))
         counts.merge(cell.state().method_26204().method_8389(), 1, Integer::sum);
      for (int i = 0; i < cat.bag().method_5439(); i++) {
         var stack = cat.bag().method_5438(i);
         counts.computeIfPresent(stack.method_7909(), (item, n) -> n - stack.method_7947());
      }
      var list = counts.entrySet().stream().filter(entry -> entry.getValue() > 0)
         .map(entry -> new class_1799(entry.getKey()).method_7964().getString() + " × " + entry.getValue()).toList();
      return list.isEmpty() ? "Проверь, свободно ли место и можно ли туда подойти." : "Не хватает: " + String.join(", ", list);
   }

   private void clearRoute(BoryaEntity cat) {
      if (route >= 0 && cat.trip() == route) cat.stop();
      route = -1;
   }

   public boolean done(BoryaEntity cat) { return finished || jobs.get(cat) != job || cat.method_73183() != job.world; }
   public void end(BoryaEntity cat) {
      clearRoute(cat);
      if (finished || cat.method_73183() != job.world) jobs.remove(cat, job);
   }
}
