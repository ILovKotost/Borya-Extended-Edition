package net.donila.friend.task;

import java.util.List;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.FarmProgress;
import net.donila.friend.wheel.Wheel;
import net.minecraft.*;

public final class CompanionCare implements Task {
   private static final List<String> STATIONS = List.of("chest", "furnace", "crafting");
   private class_2338 first;
   private class_2338 second;
   private java.util.UUID penOwner;
   private String dimension = "";
   private class_1429 animal;
   private int route = -1;
   private class_2338 routedAnimal;
   private long nextRoute;
   private int failedRoutes;
   private final java.util.Map<java.util.UUID,Long> retryAfter=new java.util.HashMap<>();
   private long deadline;
   private long nextWork;
   private long nextMilk;
   private boolean finished;
   private long nextAid;
   private class_2338 pinnedBed;
   private String homeWorld = "";
   private final class_2487 stations = new class_2487();
   final ParallelFurnaces parallel = new ParallelFurnaces(this);

   public static int mark(class_3222 player, String action) {
      var cat = Wheel.ближний(player);
      var world = player.method_51469();
      if (cat == null || cat.method_5858(player) > 256) return 0;
      var care = cat.care();
      boolean pen = action.equals("start") || action.equals("end");
      if (cat.companionOwner() != null) {
         if (!cat.isCompanionOwner(player)) return 0;
      } else {
         // The normal single-player companion is unowned. Only grant pen-related access,
         // not the unrelated personal-home or station controls.
         if (net.donila.friend.debug.PersonalCompanionCommand.hasPersonalCompanion(player)) return 0;
         boolean hostFurnace=action.startsWith("furnace")&&world.method_8503().method_19466(new net.minecraft.class_11560(player.method_7334()));
         if ((!pen && !hostFurnace && !(action.equals("chest") && player.method_5667().equals(care.penOwner)))
            || (care.penOwner != null && !care.penOwner.equals(player.method_5667()))) return 0;
      }
      if (action.equals("furnace_clear")) return say(player, care.parallel.clear() ? "Печи сняты с учёта. Их содержимое оставлено на месте." : "Не удалось снять печи с учёта.");
      if (action.equals("clear")) {
         care.pinnedBed = null;
         care.homeWorld = "";
         cat.дом().забыть();
         return say(player, "Боря снова сам ищет, где жить.");
      }
      if (action.equals("visit")) {
         var pos = Spots.near(world, Spots.of(world), player.method_24515(), 1, 3, 2, 2,
            cat.method_24515(), cat.method_17682());
         if (pos == null || !cat.sendTo(pos, player)) return say(player, "Боря сейчас не может прийти.");
         cat.bubble().сказать("Иду к тебе. Пойду обычной дорогой.");
         return 1;
      }
      var pos = Садовничество.взгляд(player);
      if (pos == null || !world.method_8505(player, pos)) return 0;
      if (action.equals("here")) return care.assignHome(cat, player, pos);
      if (action.equals("furnace_add")) {
         if (!care.assigned("furnace")) return say(player,"Сначала отметь основную печь: /borya station furnace");
         if (pos.equals(care.assignedPosition(world,"furnace")) || pos.equals(cat.запасЖелеза().плавит()) || pos.equals(cat.запасЖелеза().печка()) || Печка.тут(world,pos)==null) return say(player,"Выбери другую обычную печь.");
         return say(player,care.parallel.add(world,pos,player.method_5667())?"Дополнительная печь отмечена.":"Печь уже отмечена или достигнут лимит 8.");
      }
      if (action.equals("furnace") && care.parallel.contains(world,pos)) return say(player,"Эта печь уже дополнительная.");
      if (STATIONS.contains(action)) return care.station(player, action, pos);
      if (!OpenSkills.открыт("borya", "ферма")) return say(player, "Сначала открой животноводство.");
      String key = dimension(world);
      if ("start".equals(action)) {
         care.penOwner = player.method_5667();
         care.first = pos.method_10084().method_10062();
         care.second = null;
         care.dimension = key;
         return say(player, "Первый угол загона отмечен. Теперь отметь противоположный.");
      }
      if (care.first == null || (care.penOwner != null && !player.method_5667().equals(care.penOwner)) || !key.equals(care.dimension) || !care.first.method_19771(pos, 21.0)) {
         return say(player, "Сначала отметь первый угол загона на расстоянии до 20 блоков.");
      }
      care.penOwner = player.method_5667();
      care.second = pos.method_10084().method_10062();
      return say(player, "Загон отмечен. Оставь Боре корм, ножницы или пустые вёдра в мешке.");
   }

   int assignHome(BoryaEntity cat, class_3222 owner, class_2338 pos) {
      var world = owner.method_51469();
      var state = world.method_8320(pos);
      if (!(state.method_26204() instanceof class_2244)) return say(owner, "Наведи прицел на кровать Бори.");
      var bed = state.method_11654(class_2244.field_9967) == class_2742.field_12560
         ? pos : pos.method_10093((class_2350)state.method_11654(class_2244.field_11177));
      if (!world.method_8505(owner, bed) || !net.donila.friend.home.BoryaBed.изголовье(world, bed)) return 0;
      pinnedBed = bed.method_10062();
      homeWorld = dimension(world);
      float x = bed.method_10263() + .5F;
      float z = bed.method_10260() + .5F;
      cat.дом().поставить(new net.donila.friend.home.HomeMemory.Дом(x, z, bed.method_10264(), bed.method_10264() + 3,
         new float[]{x-2,x+2,x+2,x-2}, new float[]{z-2,z-2,z+2,z+2},
         net.donila.friend.home.HomeGuess.Ступень.ДОМ, 1.0, true, world.method_75260(), owner.method_5667()));
      cat.кровать().назначить(cat, bed);
      cat.bubble().сказать("Значит, это мой дом. Хорошо. Я запомню дорогу.");
      return 1;
   }

   public boolean holdsHome(class_3218 world) {
      if (pinnedBed == null) return false;
      if (!homeWorld.equals(dimension(world)) || !world.method_8477(pinnedBed)) return true;
      if (net.donila.friend.home.BoryaBed.изголовье(world, pinnedBed)) return true;
      pinnedBed = null;
      homeWorld = "";
      return false;
   }

   private int station(class_3222 player, String name, class_2338 pos) {
      var world = player.method_51469();
      var block = world.method_8320(pos).method_26204();
      boolean valid = switch (name) {
         case "chest" -> Садовничество.сундук(world, pos);
         case "furnace" -> world.method_8321(pos) instanceof class_2609;
         case "crafting" -> block instanceof class_2304;
         default -> false;
      };
      if (!valid) return say(player, "Наведи прицел на подходящий блок.");
      var tag = new class_2487();
      tag.method_10544("pos", pos.method_10063());
      tag.method_10582("world", dimension(world));
      stations.method_10566(name, tag);
      return say(player, "Место отмечено как личное для Бори.");
   }

   private static int say(class_3222 player, String words) {
      player.method_7353(class_2561.method_43470(words), true);
      return 1;
   }

   private static String dimension(class_3218 world) {
      return world.method_27983().method_29177().toString();
   }

   public boolean assigned(String station) { return stations.method_10545(station); }

   public class_2338 assignedPosition(class_3218 world, String station) {
      var tag = stations.method_68568(station);
      if (!dimension(world).equals(tag.method_10558("world").orElse(""))) return null;
      var pos = class_2338.method_10092(tag.method_10537("pos").orElse(0L));
      return world.method_8477(pos) ? pos : null;
   }

   private class_2338 chest(class_3218 world) {
      var tag = stations.method_68568("chest");
      if (!dimension(world).equals(tag.method_10558("world").orElse(""))) return null;
      var pos = class_2338.method_10092(tag.method_10537("pos").orElse(0L));
      return Садовничество.сундук(world, pos) ? pos : null;
   }

   private java.util.UUID workOwner(BoryaEntity cat) {
      return cat.companionOwner() == null ? penOwner : cat.companionOwner();
   }

   @Override public String name() { return "ухаживает за животными"; }
   @Override public int rank() { return 13; }

   @Override public boolean claims(BoryaEntity cat) {
      if (!(cat.method_73183() instanceof class_3218 world) || workOwner(cat) == null
         || cat.switched("ходить за мной") || net.donila.friend.meter.Tiredness.устал(cat)
         || first == null || second == null || cat.field_6012 % FarmProgress.herdScan() != 0 || nextWork > world.method_75260()
         || !OpenSkills.открыт("borya", "ферма") || !dimension.equals(dimension(world))
         || cat.method_73189().method_1022(first.method_46558()) > 576 || cat.method_6113() || cat.вОбмороке()
         || !world.method_64395().method_76185(class_1928.field_19388)
         || !(world.method_18470(workOwner(cat)) instanceof class_3222 owner)) return false;
      var area = penArea();
      retryAfter.values().removeIf(t->t<=world.method_75260());
      animal = world.method_8390(class_1429.class, area,
         a -> a.method_5805() && !a.method_6109() && !retryAfter.containsKey(a.method_5667()) && world.method_8477(a.method_24515()) && world.method_8505(owner, a.method_24515())
            && workSlot(cat, a, world.method_75260()) >= 0).stream()
         .min(java.util.Comparator.comparingDouble(cat::method_5858)).orElse(null);
      return animal != null;
   }

   private class_238 penArea() {
      return new class_238(class_243.method_24953(first), class_243.method_24953(second)).method_1014(0.5).method_1009(0,1,0);
   }

   private int workSlot(BoryaEntity cat, class_1429 animal, long now) {
      for (int i = 0; i < cat.bag().method_5439(); i++) {
         var stack = cat.bag().method_5438(i);
         if (stack.method_7960()) continue;
         if (stack.method_31574(class_1802.field_8868) && animal instanceof class_1472 sheep && !sheep.method_6629()) return i;
         if (stack.method_31574(class_1802.field_8550) && animal instanceof class_1430 && !animal.method_6109() && now >= nextMilk) return i;
         if (animal.method_5618() == 0 && !animal.method_6479() && animal.method_6481(stack)) return i;
      }
      return -1;
   }

   @Override public void begin(BoryaEntity cat) {
      finished = false;failedRoutes=0;nextRoute=0;routedAnimal=null;
      deadline = cat.method_73183().method_75260() + FarmProgress.herdDeadline();
   }

   @Override public void tick(BoryaEntity cat) {
      if (!(cat.method_73183() instanceof class_3218 world) || animal == null || !animal.method_5805()
         || first == null || second == null || !dimension.equals(dimension(world)) || !penArea().method_1006(animal.method_73189())
         || !FarmProgress.open("herd") || net.donila.friend.meter.Tiredness.устал(cat) || cat.switched("ходить за мной") || cat.вОбмороке() || cat.method_6113()
         || !world.method_64395().method_76185(class_1928.field_19388)
         || world.method_75260() >= deadline || !(world.method_18470(workOwner(cat)) instanceof class_3222 owner)
         || !world.method_8505(owner, animal.method_24515())) {
         if(animal!=null&&cat.method_73183().method_75260()>=deadline)deferAnimal(cat.method_73183().method_75260());
         finished = true;
         return;
      }
      if (cat.method_5858(animal) > 7 || !cat.method_6057(animal)) {
         long now=world.method_75260();
         boolean moved=routedAnimal==null||!routedAnimal.method_19771(animal.method_24515(),2.0);
         boolean idle=cat.getRoute()==null&&!cat.ищетДорогу();
         if(now>=nextRoute&&(route<0||cat.trip()!=route||moved||idle)){
            nextRoute=now+20;routedAnimal=animal.method_24515().method_10062();
            var target=Spots.near(world,Spots.of(world),routedAnimal,1,2,1,1,cat.method_24515(),cat.method_17682());
            if(target!=null&&cat.sendTo(target)){route=cat.trip();if(idle&&++failedRoutes>=4){deferAnimal(now);finished=true;}}
            else if(++failedRoutes>=3){deferAnimal(now);finished=true;}
         }
         return;
      }
      int slot = workSlot(cat, animal, world.method_75260());
      if (slot >= 0) {
         var stack = cat.bag().method_5438(slot);
         int xp;
         if (stack.method_31574(class_1802.field_8868) && animal instanceof class_1472 sheep) {
            sheep.method_6636(world, class_3419.field_15248, stack);
            stack.method_7970(1, cat, class_1304.field_6173);
            xp = 5;
         } else if (stack.method_31574(class_1802.field_8550) && animal instanceof class_1430) {
            stack.method_7934(1);
            var milk = new class_1799(class_1802.field_8103);
            var storage = chest(world);
            var inv = storage == null || !world.method_8505(owner, storage) ? null : Box.at(world, storage);
            if (inv != null) {
               var temporary = new class_1277(milk);
               Box.move(temporary, inv, item -> true, 1);
               milk = temporary.method_5438(0);
            }
            if (!milk.method_7960()) {
               var rest = cat.stow(milk);
               if (!rest.method_7960()) class_2248.method_9577(world, cat.method_24515(), rest);
            }
            nextMilk = world.method_75260() + FarmProgress.milkDelay();
            xp = 4;
         } else {
            stack.method_7934(1);
            animal.method_6480(owner);
            xp = 6;
         }
         cat.bag().method_5431();
         cat.method_6104(class_1268.field_5808);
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
      nextWork = cat.method_73183().method_75260() + FarmProgress.herdDelay();
   }

   private void deferAnimal(long now){if(animal!=null){if(retryAfter.size()>=128)retryAfter.clear();retryAfter.put(animal.method_5667(),now+200);}}

   private static boolean product(class_1799 stack) {
      String id=class_7923.field_41178.method_10221(stack.method_7909()).toString();
      return id.equals("minecraft:egg") || FarmProgress.has("herd","wool") && id.startsWith("minecraft:") && id.endsWith("_wool");
   }

   public void collectEggs(BoryaEntity cat, class_3218 world) {
      if (cat.field_6012 % FarmProgress.herdScan() != 0 || workOwner(cat) == null || first == null || second == null
         || !dimension.equals(dimension(world)) || !OpenSkills.открыт("borya", "ферма")
         || cat.switched("ходить за мной") || cat.вОбмороке() || cat.method_6113() || !cat.tasks().безДела() || !world.method_64395().method_76185(class_1928.field_19388)
         || !(world.method_18470(workOwner(cat)) instanceof class_3222 owner)) return;
      var area = penArea();
      var storage = chest(world);
      var inventory = storage == null || !world.method_8505(owner, storage) ? null : Box.at(world, storage);
      for (var egg : world.method_8390(class_1542.class, cat.method_5829().method_1014(FarmProgress.productReach()), item ->
         item.method_5805() && !item.method_6977() && item.method_24921() == null && cat.method_5858(item) <= Math.pow(FarmProgress.productReach(),2) && area.method_1006(item.method_73189())
            && world.method_8505(owner, item.method_24515()) && cat.method_6057(item)
            && product(item.method_6983()))) {
         var stack = egg.method_6983().method_7972();
         int before = stack.method_7947();
         if (inventory != null) {
            var temporary = new class_1277(stack);
            Box.move(temporary, inventory, item -> true, before);
            stack = temporary.method_5438(0);
         }
         var rest = stack.method_7960() ? stack : cat.stow(stack);
         int moved = before - rest.method_7947();
         if (moved > 0) {
            egg.method_6983().method_7934(moved);
            if (egg.method_6983().method_7960()) egg.method_31472();
            // No XP for loose products: a player can repeatedly drop the same egg or wool.
            cat.method_6104(class_1268.field_5808);
            return;
         }
      }
   }

   public void aid(BoryaEntity cat, class_3218 world) {
      if (cat.field_6012 % 20 == 0 && !cat.вОбмороке() && !cat.погиб() && !cat.method_6113()) {
         drinkMilk(cat, world);
      }
      if (cat.companionOwner() == null || cat.field_6012 % 20 != 0 || nextAid > world.method_75260()
         || cat.relationship() < 5 || cat.вОбмороке() || cat.погиб() || cat.method_6113()
         || !(world.method_18470(cat.companionOwner()) instanceof class_3222 owner)
         || owner.method_6032() > 6 || !owner.method_5805() || cat.method_5858(owner) > 9 || !cat.method_6057(owner)) return;
      for (int i = 0; i < cat.bag().method_5439(); i++) {
         var stack = cat.bag().method_5438(i);
         if (stack.method_7960() || !stack.method_57826(class_9334.field_50075)) continue;
         var gift = stack.method_7972();
         gift.method_7939(1);
         if (!owner.method_31548().method_7394(gift)) return;
         stack.method_7934(1);
         cat.bag().method_5431();
         nextAid = world.method_75260() + 2400;
         cat.bubble().сказать("Держи еду. Остальное подождёт.");
         return;
      }
   }

   private static void drinkMilk(BoryaEntity cat, class_3218 world) {
      boolean harmful = cat.method_6026().stream().anyMatch(effect ->
         effect.method_5579().comp_349().method_18792() == class_4081.field_18272
            && (effect.method_48559() || effect.method_5584() >= 40));
      if (!harmful) return;
      var bag = cat.bag();
      for (int slot = 0; slot < bag.method_5439(); slot++) {
         if (!bag.method_5438(slot).method_31574(class_1802.field_8103)) continue;
         if (!cat.method_6012()) return;
         bag.method_5434(slot, 1);
         var rest = cat.stow(new class_1799(class_1802.field_8550));
         if (!rest.method_7960()) class_2248.method_9577(world, cat.method_24515(), rest);
         bag.method_5431();
         cat.method_6104(class_1268.field_5808);
         cat.bubble().сказать("Фух. Молоко выручило.");
         return;
      }
   }

   public void load(class_2487 tag) {
      var data = tag.method_68568("McFriendCare");
      first = data.method_10545("first") ? class_2338.method_10092(data.method_10537("first").orElse(0L)) : null;
      second = data.method_10545("second") ? class_2338.method_10092(data.method_10537("second").orElse(0L)) : null;
      dimension = data.method_10558("dimension").orElse("");
      penOwner = data.method_67491("penOwner", net.minecraft.class_4844.field_40825).isPresent() ? data.method_67491("penOwner", net.minecraft.class_4844.field_40825).orElseThrow() : null;
      pinnedBed = data.method_10545("bed") ? class_2338.method_10092(data.method_10537("bed").orElse(0L)) : null;
      homeWorld = data.method_10558("homeWorld").orElse("");
      nextMilk = data.method_10537("milk").orElse(0L);
      parallel.load(data.method_68568("parallelFurnaces"));
      for (String station : STATIONS) {
         if (data.method_10545(station)) stations.method_10566(station, data.method_68568(station));
         else stations.method_10551(station);
      }
   }

   public void save(class_2487 tag) {
      var data = new class_2487();
      if (first != null) data.method_10544("first", first.method_10063());
      if (second != null) data.method_10544("second", second.method_10063());
      if (!dimension.isEmpty()) data.method_10582("dimension", dimension);
      if (penOwner != null) data.method_67494("penOwner", net.minecraft.class_4844.field_40825, penOwner);
      if (pinnedBed != null) {
         data.method_10544("bed", pinnedBed.method_10063());
         data.method_10582("homeWorld", homeWorld);
      }
      if (nextMilk > 0) data.method_10544("milk", nextMilk);
      for (String station : STATIONS) if (stations.method_10545(station)) data.method_10566(station, stations.method_68568(station));
      data.method_10566("parallelFurnaces",parallel.save());
      tag.method_10566("McFriendCare", data);
   }
}
