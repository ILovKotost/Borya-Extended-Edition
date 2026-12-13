package net.donila.friend.task;

import java.util.UUID;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.FarmProgress;
public final class Садовничество implements Task {
   public static final net.minecraft.world.item.Item WAND = net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.ITEM,
      net.donila.friend.McFriend.id("garden_wand"), new net.minecraft.world.item.Item(new net.minecraft.world.item.Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.donila.friend.McFriend.id("garden_wand"))).stacksTo(1)));
   private record Corner(net.minecraft.server.level.ServerLevel world, net.minecraft.core.BlockPos first, UUID cat, long until) {}
   private static final java.util.Map<UUID, Corner> corners = new java.util.WeakHashMap<>();

   public static void register() {
      net.fabricmc.fabric.api.event.player.AttackBlockCallback.EVENT.register((player, world, hand, pos, face) -> {
         if (!player.getItemInHand(hand).is(WAND) || player.isSpectator()) return net.minecraft.world.InteractionResult.PASS;
         if (player instanceof net.minecraft.server.level.ServerPlayer owner) select(owner, pos, true);
         return net.minecraft.world.InteractionResult.SUCCESS;
      });
      net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
         if (!player.getItemInHand(hand).is(WAND) || player.isSpectator()) return net.minecraft.world.InteractionResult.PASS;
         if (player instanceof net.minecraft.server.level.ServerPlayer owner) select(owner, hit.getBlockPos(), false);
         return net.minecraft.world.InteractionResult.SUCCESS;
      });
   }

   public static boolean giveWand(net.minecraft.server.level.ServerPlayer owner) {
      if (!owner.getInventory().contains(stack -> stack.is(WAND))
          && !owner.getInventory().add(new net.minecraft.world.item.ItemStack(WAND))) return false;
      tell(owner, "ПКМ по двум углам — прямоугольник. ЛКМ — добавить или убрать клетку. Shift + ПКМ — сбросить первый угол. Назначь сундук через R.");
      return true;
   }

   private static void select(net.minecraft.server.level.ServerPlayer owner, net.minecraft.core.BlockPos hit, boolean single) {
      var id = owner.getUUID();
      var world = owner.level();
      if (!single && owner.isShiftKeyDown()) {
         corners.remove(id);
         tell(owner, "Разметка сброшена.");
         return;
      }
      var cat = net.donila.friend.wheel.Wheel.ближний(owner);
      try (var progress = net.donila.friend.skills.WorldSkills.forCat(cat)) {
         selectFor(owner, hit, single, id, world, cat);
      }
   }

   private static void selectFor(net.minecraft.server.level.ServerPlayer owner, net.minecraft.core.BlockPos hit, boolean single, UUID id, net.minecraft.server.level.ServerLevel world, BoryaEntity cat) {
      if (!открыт() || cat == null || cat.distanceToSqr(owner) > 576
          || cat.companionOwner() != null && !cat.isCompanionOwner(owner) || !cat.свояШахта().грядка().может(owner)) {
         tell(owner, "Для разметки нужен Боря рядом и открытое садовничество.");
         return;
      }
      var block = world.getBlockState(hit);
      var pos = block.getBlock() instanceof net.minecraft.world.level.block.FarmlandBlock || soil(block) ? hit.above() : hit;
      if(cane(world,pos)){for(int n=0;n<16&&cane(world,pos.below());n++)pos=pos.below();}
      if (!world.mayInteract(owner, pos) || !world.mayInteract(owner, pos.below()) || !world.isLoaded(pos) ||
          !грядка(world, pos) && !(world.getBlockState(pos.below()).getBlock() instanceof net.minecraft.world.level.block.FarmlandBlock)
             && !soil(world.getBlockState(pos.below())) && !cane(world,pos)) {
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
      if (first == null || first.world != world || first.until < world.getGameTime() || !first.cat.equals(cat.getUUID())) {
         corners.put(id, new Corner(world, pos, cat.getUUID(), world.getGameTime() + 1200));
         tell(owner, "Первый угол отмечен. Выбери второй.");
      } else if (cat.свояШахта().грядка().area(owner, first.first, pos)) {
         corners.remove(id);
         cat.свояШахта().грядка().outline(owner);
         tell(owner, "Грядка отмечена. Посмотри на сундук урожая и открой R.");
      } else {
         tell(owner, "Углы должны быть на одной высоте, размер — до 16×16.");
      }
   }

   public static int command(net.minecraft.server.level.ServerPlayer owner, String action) {
      var cat = net.donila.friend.wheel.Wheel.ближний(owner);
      try (var progress = net.donila.friend.skills.WorldSkills.forCat(cat)) {
         return commandFor(owner, action, cat);
      }
   }

   private static int commandFor(net.minecraft.server.level.ServerPlayer owner, String action, BoryaEntity cat) {
      if (!открыт() || cat == null || cat.distanceToSqr(owner) > 576) {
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

   private static void tell(net.minecraft.server.level.ServerPlayer owner, String message) {
      owner.sendOverlayMessage(net.minecraft.network.chat.Component.literal(message));
   }

   private net.minecraft.core.BlockPos цель;
   private final java.util.Map<net.minecraft.core.BlockPos, Long> retry = new java.util.HashMap<>();
   private int маршрут = -1;
   private long предел;
   private long снова;
   private boolean готово;
   private int batch;
   private long nextAction;

   public static boolean открыт() {
      return OpenSkills.открыт("borya", "сад");
   }

   public static net.minecraft.core.BlockPos взгляд(net.minecraft.server.level.ServerPlayer игрок) {
      if (игрок.pick(5.0, 1.0F, false) instanceof net.minecraft.world.phys.BlockHitResult блок
          && блок.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
         return блок.getBlockPos();
      }
      return null;
   }

   public static boolean грядка(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      return где != null && мир.isLoaded(где) && (семена(мир.getBlockState(где)) != null || cane(мир,где));
   }

   public static boolean сундук(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      return где != null && мир.isLoaded(где)
         && мир.getBlockState(где).getBlock() instanceof net.minecraft.world.level.block.ChestBlock
         && !Box.trapped(мир, где) && Box.at(мир, где) != null;
   }

   private static net.minecraft.world.item.Item семена(net.minecraft.world.level.block.state.BlockState s) {
      if (s.is(net.minecraft.world.level.block.Blocks.WHEAT)) return net.minecraft.world.item.Items.WHEAT_SEEDS;
      if (s.is(net.minecraft.world.level.block.Blocks.CARROTS)) return net.minecraft.world.item.Items.CARROT;
      if (s.is(net.minecraft.world.level.block.Blocks.POTATOES)) return net.minecraft.world.item.Items.POTATO;
      if (s.is(net.minecraft.world.level.block.Blocks.BEETROOTS)) return net.minecraft.world.item.Items.BEETROOT_SEEDS;
      return null;
   }

   public String name() { return "Садовничество"; }
   public int rank() { return 11; }

   public boolean claims(BoryaEntity боря) {
      if (!открыт() || боря.switched("ходить за мной") || net.donila.friend.meter.Tiredness.устал(боря) || боря.свояШахта().вПоходе()
          || !(боря.level() instanceof net.minecraft.server.level.ServerLevel мир)
          || !мир.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING)
          || боря.tickCount % FarmProgress.gardenScan() != 0 || мир.getGameTime() < снова) {
         return false;
      }
      Грядка план = боря.свояШахта().грядка();
      if (!план.готова(мир) || !боря.blockPosition().closerThan(план.центр, 24.0)) {
         return false;
      }
      this.цель = nextCrop(боря, мир, план);
      return this.цель != null;
   }

   private net.minecraft.core.BlockPos nextCrop(BoryaEntity боря, net.minecraft.server.level.ServerLevel мир, Грядка план) {
      if (!(мир.getPlayerByUUID(план.игрок) instanceof net.minecraft.server.level.ServerPlayer player) || !мир.mayInteract(player, план.сундук)) return null;
      long now = мир.getGameTime();
      retry.values().removeIf(until -> until <= now);
      net.minecraft.core.BlockPos nearest = null;
      double distance = Double.MAX_VALUE;
      for (var где : план.positions()) {
         double d = где.distToCenterSqr(боря.position());
         if (d < distance && !retry.containsKey(где) && мир.mayInteract(player, где) && мир.mayInteract(player, где.below())
             && можноРаботать(боря, мир, где, план.сундук) && (достаёт(боря, мир, где) || место(боря, мир, где) != null)) {
            nearest = где.immutable();
            distance = d;
         }
      }
      return nearest;
   }

   private static boolean достаёт(BoryaEntity боря, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      if(где.distToCenterSqr(боря.position())>6.25)return false;
      if(Box.visible(мир,боря.getEyePosition(),где))return true;
      // Raycast can hit the top of the exact crop before reaching its center.
      if(cane(мир,где))return Box.visible(мир,боря.getEyePosition(),где.above());
      return false;
   }

   private static boolean cane(net.minecraft.server.level.ServerLevel world,net.minecraft.core.BlockPos pos){return pos!=null&&world.isLoaded(pos)&&net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(world.getBlockState(pos).getBlock()).toString().equals("minecraft:sugar_cane");}
   private static boolean caneReady(net.minecraft.server.level.ServerLevel world,net.minecraft.core.BlockPos pos){return cane(world,pos)&&!cane(world,pos.below())&&cane(world,pos.above());}
   private static boolean зрелое(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      if(caneReady(мир,где))return true;
      if (!грядка(мир, где)) return false;
      net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(где);
      return s.getBlock() instanceof net.minecraft.world.level.block.CropBlock растение && растение.isMaxAge(s);
   }

   private static net.minecraft.core.BlockPos место(BoryaEntity боря, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      net.minecraft.core.BlockPos ближе = null;
      double даль = Double.MAX_VALUE;
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            if (dx * dx + dz * dz > 4) continue;
            var шаг = где.offset(dx, 0, dz);
            if (!мир.isLoaded(шаг) || Terrain.wet(мир, шаг)) continue;
            // Farmland is a partial-height floor. The route node is its own cell.
            if (мир.getBlockState(шаг.below()).getBlock() instanceof net.minecraft.world.level.block.FarmlandBlock) шаг = шаг.below();
            double до = шаг.distToCenterSqr(боря.position());
            if (до >= даль || !Terrain.standable(мир, шаг, боря.getBbHeight())) continue;
            var eyes = new net.minecraft.world.phys.Vec3(шаг.getX() + .5,
               Terrain.footHeight(мир, шаг) + боря.getEyeHeight(), шаг.getZ() + .5);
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
      предел = боря.level().getGameTime() + 300L;
   }

   public void tick(BoryaEntity боря) {
      if (!(боря.level() instanceof net.minecraft.server.level.ServerLevel мир)) {
         готово = true;
         return;
      }
      Грядка план = боря.свояШахта().грядка();
      if (мир.getGameTime() < nextAction) return;
      if (!открыт() || боря.switched("ходить за мной") || net.donila.friend.meter.Tiredness.устал(боря) || !мир.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING) || !план.готова(мир) || !план.внутри(цель) || !можноРаботать(боря, мир, цель, план.сундук) || мир.getGameTime() >= предел) {
         if (цель != null && мир.getGameTime() >= предел) retry.put(цель, мир.getGameTime() + FarmProgress.gardenRetry());
         снова = мир.getGameTime() + 40L;
         готово = true;
         return;
      }
      if (достаёт(боря, мир, цель)) {
         if (мир.getPlayerByUUID(план.игрок) instanceof net.minecraft.server.level.ServerPlayer игрок
             && мир.mayInteract(игрок, цель) && мир.mayInteract(игрок, план.сундук)) {
            if (caneReady(мир,цель)) harvestCane(боря,мир,цель,план.сундук,игрок);
            else if (зрелое(мир, цель)) собрать(боря, мир, цель, план.сундук);
            else if (грядка(мир, цель) && !cane(мир,цель)) fertilize(боря, мир, цель);
            else if (мир.mayInteract(игрок, цель.below())) {
               if (soil(мир.getBlockState(цель.below()))) till(боря, мир, цель);
               else посадить(боря, мир, цель, план.сундук);
            }
         }
         if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
         маршрут = -1;
         if (можноРаботать(боря, мир, цель, план.сундук)) retry.put(цель, мир.getGameTime() + FarmProgress.gardenRetry());
         if (++batch < FarmProgress.gardenBatch() && !net.donila.friend.meter.Tiredness.устал(боря) && (цель = nextCrop(боря, мир, план)) != null) {
            предел = мир.getGameTime() + 300L;
            nextAction = мир.getGameTime() + FarmProgress.gardenDelay();
            return;
         }
         снова = мир.getGameTime() + 20L;
         готово = true;
         return;
      }
      if (маршрут == -1 || боря.trip() != маршрут) {
         net.minecraft.core.BlockPos куда = место(боря, мир, цель);
         if (куда != null && боря.sendTo(куда)) {
            маршрут = боря.trip();
         } else {
            retry.put(цель, мир.getGameTime() + FarmProgress.gardenRetry());
            снова = мир.getGameTime() + 40L;
            готово = true;
         }
      }
   }

   private record Seed(net.minecraft.world.Container inventory, int slot, net.minecraft.world.level.block.CropBlock crop) {}

   private static Seed seedIn(net.minecraft.world.Container inventory) {
      if (inventory == null) return null;
      for (int i = 0; i < inventory.getContainerSize(); i++) {
         var stack = inventory.getItem(i);
         if (!stack.isEmpty() && stack.getItem() instanceof net.minecraft.world.item.BlockItem item
            && item.getBlock() instanceof net.minecraft.world.level.block.CropBlock crop && семена(crop.defaultBlockState()) == item) return new Seed(inventory, i, crop);
      }
      return null;
   }

   private static Seed seed(BoryaEntity cat, net.minecraft.server.level.ServerLevel world, net.minecraft.core.BlockPos chest) {
      // The harvest chest is an output. Only seeds handed to Borya are used for new cells.
      return seedIn(cat.bag());
   }

   private static boolean soil(net.minecraft.world.level.block.state.BlockState state) {
      return state.is(net.minecraft.world.level.block.Blocks.DIRT) || state.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
   }

   private static net.minecraft.world.item.ItemStack hoe(BoryaEntity cat) {
      if (cat.getMainHandItem().is(net.minecraft.tags.ItemTags.HOES)) return cat.getMainHandItem();
      for (int i = 0; i < cat.bag().getContainerSize(); i++) {
         var stack = cat.bag().getItem(i);
         if (!stack.isEmpty() && stack.is(net.minecraft.tags.ItemTags.HOES)) return stack;
      }
      return net.minecraft.world.item.ItemStack.EMPTY;
   }

   private static void till(BoryaEntity cat, net.minecraft.server.level.ServerLevel world, net.minecraft.core.BlockPos pos) {
      var tool = hoe(cat);
      if (tool.isEmpty() || !world.getBlockState(pos).isAir()) return;
      if (world.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState(), 3)) {
         tool.hurtAndBreak(1, cat, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
         cat.bag().setChanged();
         cat.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
         FarmProgress.award(cat, "garden", 1);
      }
   }

   private static net.minecraft.world.item.ItemStack meal(BoryaEntity cat) {
      if (!FarmProgress.has("garden", "fertilize")) return net.minecraft.world.item.ItemStack.EMPTY;
      for (int i=0;i<cat.bag().getContainerSize();i++) {
         var stack=cat.bag().getItem(i);
         if (stack.is(net.minecraft.world.item.Items.BONE_MEAL)) return stack;
      }
      return net.minecraft.world.item.ItemStack.EMPTY;
   }

   private static void fertilize(BoryaEntity cat, net.minecraft.server.level.ServerLevel world, net.minecraft.core.BlockPos pos) {
      var stack=meal(cat);
      if (!stack.isEmpty() && грядка(world,pos) && !зрелое(world,pos) && net.minecraft.world.item.BoneMealItem.growCrop(stack,world,pos)) {
         cat.bag().setChanged();
         cat.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
      }
   }

   private static boolean можноРаботать(BoryaEntity cat, net.minecraft.server.level.ServerLevel world, net.minecraft.core.BlockPos pos, net.minecraft.core.BlockPos chest) {
      return зрелое(world, pos) || грядка(world,pos) && !cane(world,pos) && !meal(cat).isEmpty() || world.isLoaded(pos) && world.getBlockState(pos).isAir()
         && (world.getBlockState(pos.below()).getBlock() instanceof net.minecraft.world.level.block.FarmlandBlock && seed(cat, world, chest) != null
            || soil(world.getBlockState(pos.below())) && !hoe(cat).isEmpty());
   }

   static boolean посадить(BoryaEntity cat, net.minecraft.server.level.ServerLevel world, net.minecraft.core.BlockPos pos, net.minecraft.core.BlockPos chest) {
      var seed = seed(cat, world, chest);
      if (seed == null || !world.getBlockState(pos).isAir()) return false;
      var state = seed.crop.getStateForAge(0);
      if (!state.canSurvive(world, pos) || !world.setBlock(pos, state, 3)) return false;
      seed.inventory.removeItem(seed.slot, 1);
      seed.inventory.setChanged();
      cat.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
      FarmProgress.award(cat, "garden", 1);
      return true;
   }

   private static boolean harvestCane(BoryaEntity cat,net.minecraft.server.level.ServerLevel world,net.minecraft.core.BlockPos base,net.minecraft.core.BlockPos chest,net.minecraft.server.level.ServerPlayer owner){
      if(!caneReady(world,base)||!сундук(world,chest))return false;
      // Only harvest normal 2-3 block tall canes, preserving the planted base.
      int top=cane(world,base.above(2))?2:1;
      if(cane(world,base.above(top+1)))return false;
      var box=Box.at(world,chest);if(box==null)return false;
      // Check every harvested block before making any change.
      for(int y=1;y<=top;y++)if(!world.mayInteract(owner,base.above(y)))return false;
      boolean harvested=false;
      for(int y=top;y>=1;y--){var pos=base.above(y);if(!cane(world,pos))continue;
         var loot=net.minecraft.world.level.block.Block.getDrops(world.getBlockState(pos),world,pos,null,cat,net.minecraft.world.item.ItemStack.EMPTY);
         if(!world.destroyBlock(pos,false,cat))continue;
         for(var stack:loot){var tmp=new net.minecraft.world.SimpleContainer(stack);Box.move(tmp,box,s->true,stack.getCount());if(!tmp.getItem(0).isEmpty())net.minecraft.world.level.block.Block.popResource(world,pos,tmp.getItem(0));}
         FarmProgress.award(cat,"garden",3);harvested=true;
      }if(harvested)cat.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);return harvested;
   }

   static boolean собрать(BoryaEntity боря, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где, net.minecraft.core.BlockPos сундук) {
      if (cane(мир,где)||!зрелое(мир, где) || !сундук(мир, сундук)) return false;
      net.minecraft.world.level.block.state.BlockState state = мир.getBlockState(где);
      net.minecraft.world.item.Item seed = семена(state);
      var loot = net.minecraft.world.level.block.Block.getDrops(state, мир, где, null, боря, net.minecraft.world.item.ItemStack.EMPTY);
      net.minecraft.world.item.ItemStack посадка = loot.stream().filter(s -> s.is(seed)).findFirst().orElse(null);
      if (!мир.setBlock(где, ((net.minecraft.world.level.block.CropBlock)state.getBlock()).getStateForAge(0), 3)) {
         return false;
      }
      if (посадка != null) посадка.shrink(1);
      net.minecraft.world.Container ящик = Box.at(мир, сундук);
      for (net.minecraft.world.item.ItemStack урожай : loot) {
         if (урожай.isEmpty()) continue;
         net.minecraft.world.SimpleContainer временный = new net.minecraft.world.SimpleContainer(урожай);
         if (FarmProgress.has("garden", "seeds") && урожай.is(seed)) {
            int held=0;
            for(int i=0;i<боря.bag().getContainerSize();i++) {
               var stack=боря.bag().getItem(i);
               if(stack.is(seed)) held+=stack.getCount();
            }
            var incoming=временный.getItem(0);
            int keep=Math.min(incoming.getCount(),Math.max(0,16-held));
            if(keep>0) {
               var rest=боря.stow(incoming.copyWithCount(keep));
               incoming.shrink(keep-rest.getCount());
            }
         }
         if (ящик != null) Box.move(временный, ящик, s -> true, временный.getItem(0).getCount());
         if (!временный.getItem(0).isEmpty()) net.minecraft.world.level.block.Block.popResource(мир, где, временный.getItem(0));
      }
      боря.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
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
      private final java.util.Set<net.minecraft.core.BlockPos> cells = new java.util.LinkedHashSet<>();
      private net.minecraft.core.BlockPos центр;
      private net.minecraft.core.BlockPos min;
      private net.minecraft.core.BlockPos max;
      private net.minecraft.core.BlockPos сундук;
      private String измерение = "";
      private UUID игрок;

      public boolean отметить(net.minecraft.server.level.ServerPlayer кто, net.minecraft.core.BlockPos где) {
         if (!грядка(кто.level(), где) || !может(кто) || !кто.level().mayInteract(кто, где)) return false;
         cells.clear();
         this.центр = где.immutable();
         this.min = this.max = null;
         this.сундук = null;
         this.игрок = кто.getUUID();
         this.измерение = измерение(кто.level());
         return true;
      }

      boolean area(net.minecraft.server.level.ServerPlayer owner, net.minecraft.core.BlockPos a, net.minecraft.core.BlockPos b) {
         if (!может(owner) || a.getY() != b.getY() ||
             Math.abs(a.getX() - b.getX()) >= 16 || Math.abs(a.getZ() - b.getZ()) >= 16) return false;
         var world = owner.level();
         for (var pos : net.minecraft.core.BlockPos.betweenClosed(a, b))
            if (!world.isLoaded(pos) || !world.mayInteract(owner, pos)) return false;
         cells.clear();
         min = new net.minecraft.core.BlockPos(Math.min(a.getX(), b.getX()), a.getY(), Math.min(a.getZ(), b.getZ()));
         max = new net.minecraft.core.BlockPos(Math.max(a.getX(), b.getX()), a.getY(), Math.max(a.getZ(), b.getZ()));
         центр = new net.minecraft.core.BlockPos((min.getX() + max.getX()) >> 1, a.getY(), (min.getZ() + max.getZ()) >> 1);
         игрок = owner.getUUID();
         измерение = измерение(world);
         сундук = null;
         return true;
      }

      private Iterable<net.minecraft.core.BlockPos> positions() {
         return cells.isEmpty() ? net.minecraft.core.BlockPos.betweenClosed(min(), max()) : cells;
      }

      private boolean toggle(net.minecraft.server.level.ServerPlayer owner, net.minecraft.core.BlockPos pos) {
         if (!может(owner)) return false;
         String dimension = измерение(owner.level());
         if (cells.isEmpty() || !dimension.equals(измерение)) {
            cells.clear();
            центр = pos.immutable();
            min = max = null;
            сундук = null;
         }
         if (!cells.remove(pos)) {
            if (cells.size() >= 256 || !центр.closerThan(pos, 17.0)) return false;
            cells.add(pos.immutable());
         }
         if (cells.isEmpty()) {
            центр = null;
            сундук = null;
         }
         игрок = owner.getUUID();
         измерение = dimension;
         return true;
      }

      private net.minecraft.core.BlockPos min() { return min == null ? центр.offset(-1,0,-1) : min; }
      private net.minecraft.core.BlockPos max() { return max == null ? центр.offset(1,0,1) : max; }

      boolean outline(net.minecraft.server.level.ServerPlayer owner) {
         var world = owner.level();
         if (центр == null || !может(owner) || !измерение.equals(измерение(world))) return false;
         for (var pos : positions()) {
               world.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, false, false, pos.getX() + .5, pos.getY() + .24, pos.getZ() + .5, 1, .0, .0, .0, 0);
         }
         return true;
      }

      public boolean склад(net.minecraft.server.level.ServerPlayer кто, net.minecraft.core.BlockPos где) {
         if (центр == null || !может(кто) || !измерение.equals(измерение(кто.level()))
             || !сундук(кто.level(), где) || !кто.level().mayInteract(кто, где) || !центр.closerThan(где, min == null && cells.isEmpty() ? 8.0 : 24.0)) return false;
         сундук = где.immutable();
         return true;
      }

      public boolean может(net.minecraft.server.level.ServerPlayer кто) {
         return игрок == null || игрок.equals(кто.getUUID());
      }

      net.minecraft.core.BlockPos видимая(BoryaEntity боря, net.minecraft.server.level.ServerLevel мир) {
         if (центр != null && измерение.equals(измерение(мир)) && грядка(мир, центр)
             && боря.blockPosition().closerThan(центр, 5.0) && Box.visible(мир, боря.getEyePosition(), центр)) {
            return центр;
         }
         return null;
      }

      private boolean готова(net.minecraft.server.level.ServerLevel мир) {
         return центр != null && измерение.equals(измерение(мир)) && сундук(мир, сундук);
      }

      private boolean внутри(net.minecraft.core.BlockPos где) {
         if (!cells.isEmpty()) return cells.contains(где);
         return где != null && центр != null && где.getY() == центр.getY()
            && где.getX() >= min().getX() && где.getX() <= max().getX()
            && где.getZ() >= min().getZ() && где.getZ() <= max().getZ();
      }

      private static String измерение(net.minecraft.server.level.ServerLevel мир) {
         return мир.dimension().identifier().toString();
      }

      void save(net.minecraft.nbt.CompoundTag tag) {
         if (центр == null || игрок == null) return;
         net.minecraft.nbt.CompoundTag nbt = new net.minecraft.nbt.CompoundTag();
         nbt.putLong("center", центр.asLong());
         if (min != null && max != null) {
            nbt.putLong("min", min.asLong());
            nbt.putLong("max", max.asLong());
         }
         if (!cells.isEmpty()) nbt.putLongArray("cells", cells.stream().mapToLong(net.minecraft.core.BlockPos::asLong).toArray());
         if (сундук != null) nbt.putLong("chest", сундук.asLong());
         nbt.putString("dimension", измерение);
         nbt.store("owner", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC, игрок);
         tag.put("McFriendGarden", nbt);
      }

      void load(net.minecraft.nbt.CompoundTag tag) {
         net.minecraft.nbt.CompoundTag nbt = tag.getCompoundOrEmpty("McFriendGarden");
         cells.clear();
         for (long pos : nbt.getLongArray("cells").orElse(new long[0])) {
            if (cells.size() >= 256) break;
            cells.add(net.minecraft.core.BlockPos.of(pos));
         }
         центр = nbt.contains("center") ? net.minecraft.core.BlockPos.of(nbt.getLong("center").orElse(0L)) : null;
         min = nbt.contains("min") ? net.minecraft.core.BlockPos.of(nbt.getLong("min").orElse(0L)) : null;
         max = nbt.contains("max") ? net.minecraft.core.BlockPos.of(nbt.getLong("max").orElse(0L)) : null;
         сундук = nbt.contains("chest") ? net.minecraft.core.BlockPos.of(nbt.getLong("chest").orElse(0L)) : null;
         измерение = nbt.getString("dimension").orElse("");
         игрок = nbt.read("owner", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).isPresent() ? nbt.read("owner", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).orElseThrow() : null;
      }
   }
}
