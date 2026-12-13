package net.donila.friend.blueprint;

import java.util.*;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Task;
import net.donila.friend.wheel.WheelShow;
public final class Construction implements Task {
   public static final String CONFIRM = "blueprint_confirm";
   public static final String CANCEL = "blueprint_cancel";
   private static final Map<BoryaEntity, Job> jobs = new WeakHashMap<>();
   private record Job(UUID owner, net.minecraft.server.level.ServerLevel world, List<Blueprint.Cell> cells, Map<net.minecraft.core.BlockPos, Blueprint.Cell> byPos) {
      Job(UUID owner, net.minecraft.server.level.ServerLevel world, List<Blueprint.Cell> cells) {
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

   private static net.minecraft.world.entity.item.ItemEntity dropped(BoryaEntity cat, net.minecraft.server.level.ServerPlayer player) {
      if (cat.distanceToSqr(player) > 64) return null;
      return player.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, cat.getBoundingBox().inflate(3),
         item -> item.isAlive() && item.getOwner() == player && item.getItem().is(Blueprint.ITEM))
         .stream().min(Comparator.comparingDouble(cat::distanceToSqr)).orElse(null);
   }

   public static void answers(net.minecraft.server.level.ServerPlayer player, BoryaEntity cat, List<WheelShow.Ответ> answers) {
      Job active = jobs.get(cat);
      if (active != null && active.owner.equals(player.getUUID())) {
         answers.add(new WheelShow.Ответ(CANCEL, "Остановить стройку", true, ""));
      } else if (dropped(cat, player) != null) {
         String reason = cat.relationship() < 7 ? "Нужно доверие 7" : active != null ? "Боря уже строит" : "";
         answers.add(new WheelShow.Ответ(CONFIRM, "Строй по чертежу", reason.isEmpty(), reason));
      }
   }

   public static boolean choose(net.minecraft.server.level.ServerPlayer player, BoryaEntity cat, String choice) {
      if (CANCEL.equals(choice)) {
         Job active = jobs.get(cat);
         if (active != null && active.owner.equals(player.getUUID())) jobs.remove(cat);
         return true;
      }
      var item = dropped(cat, player);
      if (item == null || player.isSpectator() || cat.relationship() < 7 || jobs.containsKey(cat)) return false;
      var world = player.level();
      var data = Blueprint.data(item.getItem());
      var cells = Blueprint.cells(data, player.registryAccess());
      if (!world.dimension().identifier().toString().equals(data.getString("world").orElse(""))
         || cells.isEmpty() || !Blueprint.completePairs(cells) || cells.stream().anyMatch(cell -> !Blueprint.allowed(player, cell.pos()))) {
         Blueprint.tell(player, "Чертёж недоступен здесь. Проверь измерение и расстояние до стройки.");
         return true;
      }
      if (!player.getInventory().add(item.getItem().copy())) {
         Blueprint.tell(player, "Освободи ячейку, чтобы забрать чертёж обратно.");
         return true;
      }
      item.discard();
      jobs.put(cat, new Job(player.getUUID(), world, cells));
      cat.bubble().сказать("Начинаю стройку. Материалы возьму из мешка.");
      return true;
   }

   public String name() { return "строит по чертежу"; }
   public int rank() { return 19; }

   public boolean claims(BoryaEntity cat) {
      if (!(cat.level() instanceof net.minecraft.server.level.ServerLevel world) || cat.isSleeping() || cat.вОбмороке()
         || cat.свояШахта().вПоходе() || cat.getVehicle() != null) return false;
      Job next = jobs.get(cat);
      if (next != null) return next.world == world;
      if (cat.tickCount % 20 == 0) {
         var nearby = world.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, cat.getBoundingBox().inflate(3),
            item -> item.isAlive() && item.getItem().is(Blueprint.ITEM)
               && item.getOwner() instanceof net.minecraft.server.level.ServerPlayer player && cat.allowsCompanionUse(player));
         if (!nearby.isEmpty() && !nearby.getFirst().getUUID().equals(asked) && !cat.bubble().говорит()) {
            asked = nearby.getFirst().getUUID();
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
      var item = cell.state().getBlock().asItem();
      for (int i = 0; i < cat.bag().getContainerSize(); i++)
         if (cat.bag().getItem(i).is(item)) return i;
      return -1;
   }

   public void tick(BoryaEntity cat) {
      var world = job.world;
      var owner = world.players().stream().filter(p -> p.getUUID().equals(job.owner)).findFirst().orElse(null);
      if (owner == null || owner.isSpectator() || cat.relationship() < 7) {
         finished = true;
         return;
      }
      if (cat.tickCount % 5 != 0) return;
      if (fetching) {
         fetchMaterials(cat, owner);
         return;
      }
      var alreadyBuilt = new HashSet<net.minecraft.core.BlockPos>();
      for (var cell : job.cells) {
         if (!Blueprint.primary(cell) || !world.isLoaded(cell.pos()) || !world.getBlockState(cell.pos()).equals(cell.state())) continue;
         var other = pairedCell(cell);
         if (other != null && world.isLoaded(other.pos()) && world.getBlockState(other.pos()).equals(other.state())) {
            alreadyBuilt.add(cell.pos());
            alreadyBuilt.add(other.pos());
         }
      }
      job.cells.removeIf(cell -> alreadyBuilt.contains(cell.pos()));
      job.cells.removeIf(cell -> world.isLoaded(cell.pos()) && world.getBlockState(cell.pos()).equals(cell.state()) && Blueprint.partner(cell) == null && Blueprint.primary(cell));
      if (target == null) {
         target = job.cells.stream().filter(Blueprint::primary).filter(cell -> Blueprint.allowed(owner, cell.pos())
            && world.getBlockState(cell.pos()).isAir()
            && cell.state().canSurvive(world, cell.pos()) && readyPair(world, cell) && material(cat, cell) >= 0).findFirst().orElse(null);
         if (target == null) {
            if (!job.cells.isEmpty() && fetchMaterials(cat, owner)) return;
            Blueprint.tell(owner, job.cells.isEmpty() ? "Боря: Стройка готова!" :
               "Боря: Поставил блоков: " + placed + ". " + missing(cat));
            finished = true;
            return;
         }
         deadline = world.getGameTime() + 240;
      }
      var pos = target.pos();
      var partner = pairedCell(target);
      if (partner != null && (!Blueprint.allowed(owner, partner.pos()) || !readyPair(world, target))) {
         finished = true;
         Blueprint.tell(owner, "Боря: Освободи место для обеих половин двери или кровати.");
         return;
      }
      if (!Blueprint.allowed(owner, pos) || !world.getBlockState(pos).isAir() ||
         !target.state().canSurvive(world, pos) || world.getGameTime() >= deadline) {
         Blueprint.tell(owner, "Боря: Не могу добраться до блока или поставить его. Чертёж остался у тебя.");
         finished = true;
         return;
      }
      if (cat.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 9 && Box.visible(world, cat.getEyePosition(), pos)
         && clear(world, pos) && (partner == null || clear(world, partner.pos()))) {
         int slot = material(cat, target);
         if (slot >= 0) {
            Placed.ставитНачал();
            try {
               if (place(world, target, partner)) {
                  cat.bag().removeItem(slot, 1);
                  cat.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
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
         for (var side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            var near = pos.relative(side);
            if (world.isLoaded(near) && Terrain.standable(world, near, cat.getBbHeight())
               && Box.visible(world, net.minecraft.world.phys.Vec3.atCenterOf(near).add(0, cat.getEyeHeight(), 0), pos)
               && cat.sendTo(near)) {
               route = cat.trip();
               break;
            }
         }
      }
   }

   private boolean fetchMaterials(BoryaEntity cat, net.minecraft.server.level.ServerPlayer owner) {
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
      var needed = new LinkedHashMap<net.minecraft.world.item.Item, Integer>();
      for (var cell : job.cells) {
         if (Blueprint.primary(cell) && Blueprint.allowed(owner, cell.pos())
            && world.getBlockState(cell.pos()).isAir() && cell.state().canSurvive(world, cell.pos())
            && readyPair(world, cell) && material(cat, cell) < 0) {
            needed.merge(cell.state().getBlock().asItem(), 1, Integer::sum);
         }
      }
      needed.keySet().removeIf(item -> !Box.has(inventory, stack -> stack.is(item)));
      if (needed.isEmpty() || fetching && world.getGameTime() >= deadline) {
         fetching = false;
         clearRoute(cat);
         if (!needed.isEmpty()) {
            finished = true;
            Blueprint.tell(owner, "Боря: Не смог дойти до своего сундука за материалами.");
         }
         return false;
      }
      if (cat.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(chest)) <= 9 && Box.visible(world, cat.getEyePosition(), chest)) {
         int moved = 0;
         for (var entry : needed.entrySet()) {
            moved += Box.move(inventory, cat.bag(), stack -> stack.is(entry.getKey()),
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
      for (var side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
         var near = chest.relative(side);
         if (world.isLoaded(near) && Terrain.standable(world, near, cat.getBbHeight()) && cat.sendTo(near)) {
            route = cat.trip();
            fetching = true;
            deadline = world.getGameTime() + 240;
            return true;
         }
      }
      return false;
   }

   private Blueprint.Cell pairedCell(Blueprint.Cell first) {
      var pos = Blueprint.partner(first);
      return pos == null ? null : job.byPos.get(pos);
   }

   private boolean readyPair(net.minecraft.server.level.ServerLevel world, Blueprint.Cell first) {
      var other = pairedCell(first);
      if (Blueprint.partner(first) == null) return true;
      return other != null && world.isLoaded(other.pos()) && world.getBlockState(other.pos()).isAir()
         && (!(first.state().getBlock() instanceof net.minecraft.world.level.block.BedBlock)
             || world.getBlockState(other.pos().below()).isCollisionShapeFullBlock(world, other.pos().below()));
   }

   private static boolean clear(net.minecraft.server.level.ServerLevel world, net.minecraft.core.BlockPos pos) {
      return world.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(pos), entity -> entity instanceof net.minecraft.world.entity.LivingEntity || entity instanceof net.minecraft.world.entity.vehicle.boat.AbstractBoat).isEmpty();
   }

   private static boolean place(net.minecraft.server.level.ServerLevel world, Blueprint.Cell first, Blueprint.Cell other) {
      if (other == null) return world.setBlock(first.pos(), first.state(), 3);
      var previous = world.getBlockState(first.pos());
      if (!world.setBlock(first.pos(), first.state(), 2)) return false;
      if (world.setBlock(other.pos(), other.state(), 3)) {
         world.updateNeighborsAt(first.pos(), first.state().getBlock(), null);
         return true;
      }
      world.setBlock(first.pos(), previous, 3);
      return false;
   }

   private String missing(BoryaEntity cat) {
      var counts = new LinkedHashMap<net.minecraft.world.item.Item, Integer>();
      for (var cell : job.cells) if (Blueprint.primary(cell))
         counts.merge(cell.state().getBlock().asItem(), 1, Integer::sum);
      for (int i = 0; i < cat.bag().getContainerSize(); i++) {
         var stack = cat.bag().getItem(i);
         counts.computeIfPresent(stack.getItem(), (item, n) -> n - stack.getCount());
      }
      var list = counts.entrySet().stream().filter(entry -> entry.getValue() > 0)
         .map(entry -> new net.minecraft.world.item.ItemStack(entry.getKey()).getHoverName().getString() + " × " + entry.getValue()).toList();
      return list.isEmpty() ? "Проверь, свободно ли место и можно ли туда подойти." : "Не хватает: " + String.join(", ", list);
   }

   private void clearRoute(BoryaEntity cat) {
      if (route >= 0 && cat.trip() == route) cat.stop();
      route = -1;
   }

   public boolean done(BoryaEntity cat) { return finished || jobs.get(cat) != job || cat.level() != job.world; }
   public void end(BoryaEntity cat) {
      clearRoute(cat);
      if (finished || cat.level() != job.world) jobs.remove(cat, job);
   }
}
