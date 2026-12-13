package net.donila.friend.task;

import java.util.List;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.FarmProgress;
import net.donila.friend.wheel.Wheel;
public final class CompanionCare implements Task {
   private static final List<String> STATIONS = List.of("chest", "furnace", "crafting");
   private net.minecraft.core.BlockPos first;
   private net.minecraft.core.BlockPos second;
   private java.util.UUID penOwner;
   private String dimension = "";
   private net.minecraft.world.entity.animal.Animal animal;
   private int route = -1;
   private net.minecraft.core.BlockPos routedAnimal;
   private long nextRoute;
   private int failedRoutes;
   private final java.util.Map<java.util.UUID,Long> retryAfter=new java.util.HashMap<>();
   private long deadline;
   private long nextWork;
   private long nextMilk;
   private boolean finished;
   private long nextAid;
   private net.minecraft.core.BlockPos pinnedBed;
   private String homeWorld = "";
   private final net.minecraft.nbt.CompoundTag stations = new net.minecraft.nbt.CompoundTag();
   final ParallelFurnaces parallel = new ParallelFurnaces(this);

   public static int mark(net.minecraft.server.level.ServerPlayer player, String action) {
      var cat = Wheel.ближний(player);
      var world = player.level();
      if (cat == null || cat.distanceToSqr(player) > 256) return 0;
      var care = cat.care();
      boolean pen = action.equals("start") || action.equals("end");
      if (cat.companionOwner() != null) {
         if (!cat.isCompanionOwner(player)) return 0;
      } else {
         // The normal single-player companion is unowned. Only grant pen-related access,
         // not the unrelated personal-home or station controls.
         if (net.donila.friend.debug.PersonalCompanionCommand.hasPersonalCompanion(player)) return 0;
         boolean hostFurnace=action.startsWith("furnace")&&world.getServer().isSingleplayerOwner(new net.minecraft.server.players.NameAndId(player.getGameProfile()));
         if ((!pen && !hostFurnace && !(action.equals("chest") && player.getUUID().equals(care.penOwner)))
            || (care.penOwner != null && !care.penOwner.equals(player.getUUID()))) return 0;
      }
      if (action.equals("furnace_clear")) return say(player, care.parallel.clear() ? "Печи сняты с учёта. Их содержимое оставлено на месте." : "Не удалось снять печи с учёта.");
      if (action.equals("clear")) {
         care.pinnedBed = null;
         care.homeWorld = "";
         cat.дом().забыть();
         return say(player, "Боря снова сам ищет, где жить.");
      }
      if (action.equals("visit")) {
         var pos = Spots.near(world, Spots.of(world), player.blockPosition(), 1, 3, 2, 2,
            cat.blockPosition(), cat.getBbHeight());
         if (pos == null || !cat.sendTo(pos, player)) return say(player, "Боря сейчас не может прийти.");
         cat.bubble().сказать("Иду к тебе. Пойду обычной дорогой.");
         return 1;
      }
      var pos = Садовничество.взгляд(player);
      if (pos == null || !world.mayInteract(player, pos)) return 0;
      if (action.equals("here")) return care.assignHome(cat, player, pos);
      if (action.equals("furnace_add")) {
         if (!care.assigned("furnace")) return say(player,"Сначала отметь основную печь: /borya station furnace");
         if (pos.equals(care.assignedPosition(world,"furnace")) || pos.equals(cat.запасЖелеза().плавит()) || pos.equals(cat.запасЖелеза().печка()) || Печка.тут(world,pos)==null) return say(player,"Выбери другую обычную печь.");
         return say(player,care.parallel.add(world,pos,player.getUUID())?"Дополнительная печь отмечена.":"Печь уже отмечена или достигнут лимит 8.");
      }
      if (action.equals("furnace") && care.parallel.contains(world,pos)) return say(player,"Эта печь уже дополнительная.");
      if (STATIONS.contains(action)) return care.station(player, action, pos);
      if (!OpenSkills.открыт("borya", "ферма")) return say(player, "Сначала открой животноводство.");
      String key = dimension(world);
      if ("start".equals(action)) {
         care.penOwner = player.getUUID();
         care.first = pos.above().immutable();
         care.second = null;
         care.dimension = key;
         return say(player, "Первый угол загона отмечен. Теперь отметь противоположный.");
      }
      if (care.first == null || (care.penOwner != null && !player.getUUID().equals(care.penOwner)) || !key.equals(care.dimension) || !care.first.closerThan(pos, 21.0)) {
         return say(player, "Сначала отметь первый угол загона на расстоянии до 20 блоков.");
      }
      care.penOwner = player.getUUID();
      care.second = pos.above().immutable();
      return say(player, "Загон отмечен. Оставь Боре корм, ножницы или пустые вёдра в мешке.");
   }

   int assignHome(BoryaEntity cat, net.minecraft.server.level.ServerPlayer owner, net.minecraft.core.BlockPos pos) {
      var world = owner.level();
      var state = world.getBlockState(pos);
      if (!(state.getBlock() instanceof net.minecraft.world.level.block.BedBlock)) return say(owner, "Наведи прицел на кровать Бори.");
      var bed = state.getValue(net.minecraft.world.level.block.BedBlock.PART) == net.minecraft.world.level.block.state.properties.BedPart.HEAD
         ? pos : pos.relative((net.minecraft.core.Direction)state.getValue(net.minecraft.world.level.block.BedBlock.FACING));
      if (!world.mayInteract(owner, bed) || !net.donila.friend.home.BoryaBed.изголовье(world, bed)) return 0;
      pinnedBed = bed.immutable();
      homeWorld = dimension(world);
      float x = bed.getX() + .5F;
      float z = bed.getZ() + .5F;
      cat.дом().поставить(new net.donila.friend.home.HomeMemory.Дом(x, z, bed.getY(), bed.getY() + 3,
         new float[]{x-2,x+2,x+2,x-2}, new float[]{z-2,z-2,z+2,z+2},
         net.donila.friend.home.HomeGuess.Ступень.ДОМ, 1.0, true, world.getGameTime(), owner.getUUID()));
      cat.кровать().назначить(cat, bed);
      cat.bubble().сказать("Значит, это мой дом. Хорошо. Я запомню дорогу.");
      return 1;
   }

   public boolean holdsHome(net.minecraft.server.level.ServerLevel world) {
      if (pinnedBed == null) return false;
      if (!homeWorld.equals(dimension(world)) || !world.isLoaded(pinnedBed)) return true;
      if (net.donila.friend.home.BoryaBed.изголовье(world, pinnedBed)) return true;
      pinnedBed = null;
      homeWorld = "";
      return false;
   }

   private int station(net.minecraft.server.level.ServerPlayer player, String name, net.minecraft.core.BlockPos pos) {
      var world = player.level();
      var block = world.getBlockState(pos).getBlock();
      boolean valid = switch (name) {
         case "chest" -> Садовничество.сундук(world, pos);
         case "furnace" -> world.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
         case "crafting" -> block instanceof net.minecraft.world.level.block.CraftingTableBlock;
         default -> false;
      };
      if (!valid) return say(player, "Наведи прицел на подходящий блок.");
      var tag = new net.minecraft.nbt.CompoundTag();
      tag.putLong("pos", pos.asLong());
      tag.putString("world", dimension(world));
      stations.put(name, tag);
      return say(player, "Место отмечено как личное для Бори.");
   }

   private static int say(net.minecraft.server.level.ServerPlayer player, String words) {
      player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(words));
      return 1;
   }

   private static String dimension(net.minecraft.server.level.ServerLevel world) {
      return world.dimension().identifier().toString();
   }

   public boolean assigned(String station) { return stations.contains(station); }

   public net.minecraft.core.BlockPos assignedPosition(net.minecraft.server.level.ServerLevel world, String station) {
      var tag = stations.getCompoundOrEmpty(station);
      if (!dimension(world).equals(tag.getString("world").orElse(""))) return null;
      var pos = net.minecraft.core.BlockPos.of(tag.getLong("pos").orElse(0L));
      return world.isLoaded(pos) ? pos : null;
   }

   private net.minecraft.core.BlockPos chest(net.minecraft.server.level.ServerLevel world) {
      var tag = stations.getCompoundOrEmpty("chest");
      if (!dimension(world).equals(tag.getString("world").orElse(""))) return null;
      var pos = net.minecraft.core.BlockPos.of(tag.getLong("pos").orElse(0L));
      return Садовничество.сундук(world, pos) ? pos : null;
   }

   private java.util.UUID workOwner(BoryaEntity cat) {
      return cat.companionOwner() == null ? penOwner : cat.companionOwner();
   }

   @Override public String name() { return "ухаживает за животными"; }
   @Override public int rank() { return 13; }

   @Override public boolean claims(BoryaEntity cat) {
      if (!(cat.level() instanceof net.minecraft.server.level.ServerLevel world) || workOwner(cat) == null
         || cat.switched("ходить за мной") || net.donila.friend.meter.Tiredness.устал(cat)
         || first == null || second == null || cat.tickCount % FarmProgress.herdScan() != 0 || nextWork > world.getGameTime()
         || !OpenSkills.открыт("borya", "ферма") || !dimension.equals(dimension(world))
         || cat.position().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(first)) > 576 || cat.isSleeping() || cat.вОбмороке()
         || !world.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING)
         || !(world.getPlayerByUUID(workOwner(cat)) instanceof net.minecraft.server.level.ServerPlayer owner)) return false;
      var area = penArea();
      retryAfter.values().removeIf(t->t<=world.getGameTime());
      animal = world.getEntitiesOfClass(net.minecraft.world.entity.animal.Animal.class, area,
         a -> a.isAlive() && !a.isBaby() && !retryAfter.containsKey(a.getUUID()) && world.isLoaded(a.blockPosition()) && world.mayInteract(owner, a.blockPosition())
            && workSlot(cat, a, world.getGameTime()) >= 0).stream()
         .min(java.util.Comparator.comparingDouble(cat::distanceToSqr)).orElse(null);
      return animal != null;
   }

   private net.minecraft.world.phys.AABB penArea() {
      return new net.minecraft.world.phys.AABB(net.minecraft.world.phys.Vec3.atCenterOf(first), net.minecraft.world.phys.Vec3.atCenterOf(second)).inflate(0.5).inflate(0,1,0);
   }

   private int workSlot(BoryaEntity cat, net.minecraft.world.entity.animal.Animal animal, long now) {
      for (int i = 0; i < cat.bag().getContainerSize(); i++) {
         var stack = cat.bag().getItem(i);
         if (stack.isEmpty()) continue;
         if (stack.is(net.minecraft.world.item.Items.SHEARS) && animal instanceof net.minecraft.world.entity.animal.sheep.Sheep sheep && !sheep.isSheared()) return i;
         if (stack.is(net.minecraft.world.item.Items.BUCKET) && animal instanceof net.minecraft.world.entity.animal.cow.AbstractCow && !animal.isBaby() && now >= nextMilk) return i;
         if (animal.getAge() == 0 && !animal.isInLove() && animal.isFood(stack)) return i;
      }
      return -1;
   }

   @Override public void begin(BoryaEntity cat) {
      finished = false;failedRoutes=0;nextRoute=0;routedAnimal=null;
      deadline = cat.level().getGameTime() + FarmProgress.herdDeadline();
   }

   @Override public void tick(BoryaEntity cat) {
      if (!(cat.level() instanceof net.minecraft.server.level.ServerLevel world) || animal == null || !animal.isAlive()
         || first == null || second == null || !dimension.equals(dimension(world)) || !penArea().contains(animal.position())
         || !FarmProgress.open("herd") || net.donila.friend.meter.Tiredness.устал(cat) || cat.switched("ходить за мной") || cat.вОбмороке() || cat.isSleeping()
         || !world.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING)
         || world.getGameTime() >= deadline || !(world.getPlayerByUUID(workOwner(cat)) instanceof net.minecraft.server.level.ServerPlayer owner)
         || !world.mayInteract(owner, animal.blockPosition())) {
         if(animal!=null&&cat.level().getGameTime()>=deadline)deferAnimal(cat.level().getGameTime());
         finished = true;
         return;
      }
      if (cat.distanceToSqr(animal) > 7 || !cat.hasLineOfSight(animal)) {
         long now=world.getGameTime();
         boolean moved=routedAnimal==null||!routedAnimal.closerThan(animal.blockPosition(),2.0);
         boolean idle=cat.getRoute()==null&&!cat.ищетДорогу();
         if(now>=nextRoute&&(route<0||cat.trip()!=route||moved||idle)){
            nextRoute=now+20;routedAnimal=animal.blockPosition().immutable();
            var target=Spots.near(world,Spots.of(world),routedAnimal,1,2,1,1,cat.blockPosition(),cat.getBbHeight());
            if(target!=null&&cat.sendTo(target)){route=cat.trip();if(idle&&++failedRoutes>=4){deferAnimal(now);finished=true;}}
            else if(++failedRoutes>=3){deferAnimal(now);finished=true;}
         }
         return;
      }
      int slot = workSlot(cat, animal, world.getGameTime());
      if (slot >= 0) {
         var stack = cat.bag().getItem(slot);
         int xp;
         if (stack.is(net.minecraft.world.item.Items.SHEARS) && animal instanceof net.minecraft.world.entity.animal.sheep.Sheep sheep) {
            sheep.shear(world, net.minecraft.sounds.SoundSource.PLAYERS, stack);
            stack.hurtAndBreak(1, cat, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            xp = 5;
         } else if (stack.is(net.minecraft.world.item.Items.BUCKET) && animal instanceof net.minecraft.world.entity.animal.cow.AbstractCow) {
            stack.shrink(1);
            var milk = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MILK_BUCKET);
            var storage = chest(world);
            var inv = storage == null || !world.mayInteract(owner, storage) ? null : Box.at(world, storage);
            if (inv != null) {
               var temporary = new net.minecraft.world.SimpleContainer(milk);
               Box.move(temporary, inv, item -> true, 1);
               milk = temporary.getItem(0);
            }
            if (!milk.isEmpty()) {
               var rest = cat.stow(milk);
               if (!rest.isEmpty()) net.minecraft.world.level.block.Block.popResource(world, cat.blockPosition(), rest);
            }
            nextMilk = world.getGameTime() + FarmProgress.milkDelay();
            xp = 4;
         } else {
            stack.shrink(1);
            animal.setInLove(owner);
            xp = 6;
         }
         cat.bag().setChanged();
         cat.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
         BoryaProgress.опыт(world, 80);
         FarmProgress.award(cat, "herd", xp);
      }
      finished = true;
   }

   @Override public boolean done(BoryaEntity cat) { return finished; }
   @Override public void end(BoryaEntity cat) {
      if (route >= 0 && cat.trip() == route) cat.stop();
      route = -1;routedAnimal=null;
      animal = null;
      nextWork = cat.level().getGameTime() + FarmProgress.herdDelay();
   }

   private void deferAnimal(long now){if(animal!=null){if(retryAfter.size()>=128)retryAfter.clear();retryAfter.put(animal.getUUID(),now+200);}}

   private static boolean product(net.minecraft.world.item.ItemStack stack) {
      String id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
      return id.equals("minecraft:egg") || FarmProgress.has("herd","wool") && id.startsWith("minecraft:") && id.endsWith("_wool");
   }

   public void collectEggs(BoryaEntity cat, net.minecraft.server.level.ServerLevel world) {
      if (cat.tickCount % FarmProgress.herdScan() != 0 || workOwner(cat) == null || first == null || second == null
         || !dimension.equals(dimension(world)) || !OpenSkills.открыт("borya", "ферма")
         || cat.switched("ходить за мной") || cat.вОбмороке() || cat.isSleeping() || !cat.tasks().безДела() || !world.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING)
         || !(world.getPlayerByUUID(workOwner(cat)) instanceof net.minecraft.server.level.ServerPlayer owner)) return;
      var area = penArea();
      var storage = chest(world);
      var inventory = storage == null || !world.mayInteract(owner, storage) ? null : Box.at(world, storage);
      for (var egg : world.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, cat.getBoundingBox().inflate(FarmProgress.productReach()), item ->
         item.isAlive() && !item.hasPickUpDelay() && item.getOwner() == null && cat.distanceToSqr(item) <= Math.pow(FarmProgress.productReach(),2) && area.contains(item.position())
            && world.mayInteract(owner, item.blockPosition()) && cat.hasLineOfSight(item)
            && product(item.getItem()))) {
         var stack = egg.getItem().copy();
         int before = stack.getCount();
         if (inventory != null) {
            var temporary = new net.minecraft.world.SimpleContainer(stack);
            Box.move(temporary, inventory, item -> true, before);
            stack = temporary.getItem(0);
         }
         var rest = stack.isEmpty() ? stack : cat.stow(stack);
         int moved = before - rest.getCount();
         if (moved > 0) {
            egg.getItem().shrink(moved);
            if (egg.getItem().isEmpty()) egg.discard();
            // No XP for loose products: a player can repeatedly drop the same egg or wool.
            cat.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
            return;
         }
      }
   }

   public void aid(BoryaEntity cat, net.minecraft.server.level.ServerLevel world) {
      if (cat.tickCount % 20 == 0 && !cat.вОбмороке() && !cat.погиб() && !cat.isSleeping()) {
         drinkMilk(cat, world);
      }
      if (cat.companionOwner() == null || cat.tickCount % 20 != 0 || nextAid > world.getGameTime()
         || cat.relationship() < 5 || cat.вОбмороке() || cat.погиб() || cat.isSleeping()
         || !(world.getPlayerByUUID(cat.companionOwner()) instanceof net.minecraft.server.level.ServerPlayer owner)
         || owner.getHealth() > 6 || !owner.isAlive() || cat.distanceToSqr(owner) > 9 || !cat.hasLineOfSight(owner)) return;
      for (int i = 0; i < cat.bag().getContainerSize(); i++) {
         var stack = cat.bag().getItem(i);
         if (stack.isEmpty() || !stack.has(net.minecraft.core.component.DataComponents.FOOD)) continue;
         var gift = stack.copy();
         gift.setCount(1);
         if (!owner.getInventory().add(gift)) return;
         stack.shrink(1);
         cat.bag().setChanged();
         nextAid = world.getGameTime() + 2400;
         cat.bubble().сказать("Держи еду. Остальное подождёт.");
         return;
      }
   }

   private static void drinkMilk(BoryaEntity cat, net.minecraft.server.level.ServerLevel world) {
      boolean harmful = cat.getActiveEffects().stream().anyMatch(effect ->
         effect.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL
            && (effect.isInfiniteDuration() || effect.getDuration() >= 40));
      if (!harmful) return;
      var bag = cat.bag();
      for (int slot = 0; slot < bag.getContainerSize(); slot++) {
         if (!bag.getItem(slot).is(net.minecraft.world.item.Items.MILK_BUCKET)) continue;
         if (!cat.removeAllEffects()) return;
         bag.removeItem(slot, 1);
         var rest = cat.stow(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BUCKET));
         if (!rest.isEmpty()) net.minecraft.world.level.block.Block.popResource(world, cat.blockPosition(), rest);
         bag.setChanged();
         cat.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
         cat.bubble().сказать("Фух. Молоко выручило.");
         return;
      }
   }

   public void load(net.minecraft.nbt.CompoundTag tag) {
      var data = tag.getCompoundOrEmpty("McFriendCare");
      first = data.contains("first") ? net.minecraft.core.BlockPos.of(data.getLong("first").orElse(0L)) : null;
      second = data.contains("second") ? net.minecraft.core.BlockPos.of(data.getLong("second").orElse(0L)) : null;
      dimension = data.getString("dimension").orElse("");
      penOwner = data.read("penOwner", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).isPresent() ? data.read("penOwner", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).orElseThrow() : null;
      pinnedBed = data.contains("bed") ? net.minecraft.core.BlockPos.of(data.getLong("bed").orElse(0L)) : null;
      homeWorld = data.getString("homeWorld").orElse("");
      nextMilk = data.getLong("milk").orElse(0L);
      parallel.load(data.getCompoundOrEmpty("parallelFurnaces"));
      for (String station : STATIONS) {
         if (data.contains(station)) stations.put(station, data.getCompoundOrEmpty(station));
         else stations.remove(station);
      }
   }

   public void save(net.minecraft.nbt.CompoundTag tag) {
      var data = new net.minecraft.nbt.CompoundTag();
      if (first != null) data.putLong("first", first.asLong());
      if (second != null) data.putLong("second", second.asLong());
      if (!dimension.isEmpty()) data.putString("dimension", dimension);
      if (penOwner != null) data.store("penOwner", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC, penOwner);
      if (pinnedBed != null) {
         data.putLong("bed", pinnedBed.asLong());
         data.putString("homeWorld", homeWorld);
      }
      if (nextMilk > 0) data.putLong("milk", nextMilk);
      for (String station : STATIONS) if (stations.contains(station)) data.put(station, stations.getCompoundOrEmpty(station));
      data.put("parallelFurnaces",parallel.save());
      tag.put("McFriendCare", data);
   }
}
