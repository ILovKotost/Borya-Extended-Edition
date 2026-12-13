package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.food.Food;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.core.component.DataComponents;

public final class Лишнее {
   public static final int РЯД = 9;
   static final double ЕДЫ_СЕБЕ = 10.0;
   static final int ПРОСТОЕ = 0;
   static final int С_ЗВЕРЯ = 1;
   static final int ЗАПАСНОЕ = 2;
   static final int ПРОЧЕЕ = 3;
   static final int НИКОГДА = -1;

   private Лишнее() {
   }

   public static int[] своё(BoryaEntity who) {
      net.minecraft.world.Container мешок = who.bag();
      int[] своё = new int[27];
      List<Integer> еда = new ArrayList<>();

      for (int i = 0; i < 27; i++) {
         net.minecraft.world.item.ItemStack s = мешок.getItem(i);
         if (!s.isEmpty()) {
            if (твоёИлиНужное(who, s)) {
               своё[i] = s.getCount();
            } else if (Поесть.можноСамому(s)) {
               еда.add(i);
            }
         }
      }

      еда.sort((a, b) -> Double.compare(Food.restores(мешок.getItem(a)), Food.restores(мешок.getItem(b))));
      double набрано = 0.0;

      for (int ix : еда) {
         if (набрано >= 10.0) {
            break;
         }

         net.minecraft.world.item.ItemStack s = мешок.getItem(ix);
         double даёт = Math.max(0.1, Food.restores(s));
         int надо = Math.min(s.getCount(), (int)Math.ceil((10.0 - набрано) / даёт));
         своё[ix] = надо;
         набрано += надо * даёт;
      }

      return своё;
   }

   static boolean твоёИлиНужное(BoryaEntity who, net.minecraft.world.item.ItemStack s) {
      if (s.is(net.minecraft.tags.ItemTags.BEDS)) {
         return true;
      } else if (who.дрова() != null && s.is(net.minecraft.tags.ItemTags.LOGS)) {
         return true;
      } else {
         return !ДеревянныеВещи.добыча() || !ДеревянныеВещи.своёДерево(s) && !ЖелезныеВещи.своё(who, s)
            ? who.подЗемлёй().естьТвоя() && ПодЗемлёй.рудное(s)
            : true;
      }
   }

   public static int мест(BoryaEntity who) {
      int[] своё = своё(who);
      int n = 0;

      for (int i = 0; i < 27; i++) {
         if (who.bag().getItem(i).getCount() > своё[i]) {
            n++;
         }
      }

      return n;
   }

   public static boolean забит(BoryaEntity who) {
      for (int i = 0; i < 27; i++) {
         if (who.bag().getItem(i).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   static int ступень(net.minecraft.world.item.ItemStack s) {
      if (s.has(net.minecraft.core.component.DataComponents.FOOD) || Ценности.метка(s) != null || s.is(net.minecraft.tags.ItemTags.BEDS)) {
         return -1;
      } else if (s.is(net.minecraft.world.item.Items.GRAVEL)
         || s.is(net.minecraft.world.item.Items.SAND)
         || s.is(net.minecraft.world.item.Items.RED_SAND)
         || s.is(net.minecraft.world.item.Items.FLINT)
         || s.is(net.minecraft.tags.ItemTags.SAPLINGS)
         || s.is(net.minecraft.world.item.Items.STICK)
         || s.is(net.minecraft.tags.ItemTags.VILLAGER_PLANTABLE_SEEDS)
         || s.is(net.minecraft.world.item.Items.WHEAT_SEEDS)
         || МешокБори.блок(s)
         || s.is(net.minecraft.world.item.Items.COBBLED_DEEPSLATE)
         || s.is(net.minecraft.world.item.Items.ANDESITE)
         || s.is(net.minecraft.world.item.Items.DIORITE)
         || s.is(net.minecraft.world.item.Items.GRANITE)
         || s.is(net.minecraft.world.item.Items.TUFF)
         || s.is(net.minecraft.world.item.Items.NETHERRACK)
         || s.is(net.minecraft.world.item.Items.DEAD_BUSH)
         || s.is(net.minecraft.world.item.Items.SHORT_GRASS)
         || s.is(net.minecraft.world.item.Items.FERN)
         || s.is(net.minecraft.world.item.Items.CLAY_BALL)
         || s.is(net.minecraft.world.item.Items.STONE)) {
         return 0;
      } else if (s.is(net.minecraft.world.item.Items.LEATHER) || s.is(net.minecraft.world.item.Items.FEATHER) || s.is(net.minecraft.tags.ItemTags.WOOL)) {
         return 1;
      } else {
         return !(net.donila.friend.port.ArmorKinds.isArmor(s)) && МешокБори.своя(s) < 0 && !s.is(net.minecraft.tags.ItemTags.SHOVELS) ? 3 : 2;
      }
   }

   public static net.minecraft.world.item.ItemStack выкинуть(BoryaEntity who) {
      net.minecraft.world.Container мешок = who.bag();
      int[] своё = своё(who);
      int лучшее = -1;
      int ступеньЛучшего = Integer.MAX_VALUE;

      for (int i = 0; i < 27; i++) {
         net.minecraft.world.item.ItemStack s = мешок.getItem(i);
         if (!s.isEmpty() && своё[i] <= 0) {
            int с = ступень(s);
            if (с != -1 && (с < ступеньЛучшего || с == ступеньЛучшего && s.getCount() < мешок.getItem(лучшее).getCount())) {
               лучшее = i;
               ступеньЛучшего = с;
            }
         }
      }

      if (лучшее < 0) {
         return net.minecraft.world.item.ItemStack.EMPTY;
      } else {
         net.minecraft.world.item.ItemStack что = мешок.getItem(лучшее).copy();
         мешок.setItem(лучшее, net.minecraft.world.item.ItemStack.EMPTY);
         мешок.setChanged();
         net.minecraft.world.phys.Vec3 взгляд = who.getLookAngle();
         net.minecraft.world.phys.Vec3 вбок = new net.minecraft.world.phys.Vec3(-взгляд.z, 0.0, взгляд.x);
         net.minecraft.world.phys.Vec3 куда = вбок.lengthSqr() < 1.0E-4
            ? who.position().add(1.3, 0.0, 0.0)
            : who.position().add(вбок.normalize().scale(1.3));
         Toss.подНоги(who, что, куда);
         return что;
      }
   }

   public static net.minecraft.core.BlockPos сундук(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, double даль) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && !(Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z()) > даль + 24.0)) {
         List<net.minecraft.world.item.ItemStack> лишнее = лишнее(who);
         if (лишнее.isEmpty()) {
            return null;
         } else {
            int cx = net.minecraft.util.Mth.floor(дом.x());
            int cz = net.minecraft.util.Mth.floor(дом.z());
            net.minecraft.core.BlockPos лучший = null;
            double ближе = даль * даль;
            int лучшийРод = Integer.MAX_VALUE;
            // Gather only loaded, displayed item frames once per warehouse scan.
            var filters = frameFilters(мир, new net.minecraft.world.phys.AABB(cx-25,дом.низ()-2,cz-25,cx+26,дом.верх()+3,cz+26));

            for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(cx - 24, дом.низ() - 1, cz - 24, cx + 24, дом.верх() + 1, cz + 24)) {
               if (мир.isLoaded(p) && мир.getBlockState(p).getBlock() instanceof net.minecraft.world.level.block.ChestBlock && !Box.trapped(мир, p) && BoryaBed.вДоме(дом, p)) {
                  double d = who.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(p));
                  if (d <= даль * даль) {
                     net.minecraft.world.Container ящик = Box.at(мир, p);
                     if (ящик == null) continue;
                     var filter = filtersForChest(мир,p,filters);
                     List<net.minecraft.world.item.ItemStack> подходящие = подходящие(ящик, лишнее,filter);
                     if (!местоЕсть(ящик, подходящие)) continue;
                     int род = !filter.isEmpty() ? 0 : ящик.isEmpty() ? 2 : 1;
                     if (род < лучшийРод || род == лучшийРод && d < ближе) {
                        лучший = p.immutable();
                        лучшийРод = род;
                        ближе = d;
                     }
                  }
               }
            }

            return лучший;
         }
      } else {
         return null;
      }
   }

   private static java.util.Map<net.minecraft.core.BlockPos,java.util.Set<net.minecraft.world.item.Item>> frameFilters(net.minecraft.server.level.ServerLevel world,net.minecraft.world.phys.AABB area){
      var filters=new java.util.HashMap<net.minecraft.core.BlockPos,java.util.Set<net.minecraft.world.item.Item>>();
      for(var frame:world.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class,area,e->e.isAlive()&&!e.getItem().isEmpty())){
         var pos=frame.getPos().relative(frame.getDirection().getOpposite());
         if(world.isLoaded(pos)&&world.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.ChestBlock)
            filters.computeIfAbsent(pos,k->new java.util.HashSet<>()).add(frame.getItem().getItem());
      }
      return filters;
   }
   private static java.util.Set<net.minecraft.world.item.Item> filtersForChest(net.minecraft.server.level.ServerLevel world,net.minecraft.core.BlockPos pos,java.util.Map<net.minecraft.core.BlockPos,java.util.Set<net.minecraft.world.item.Item>> filters){
      var set=new java.util.HashSet<>(filters.getOrDefault(pos,java.util.Set.of()));var state=world.getBlockState(pos);
      if(state.getBlock() instanceof net.minecraft.world.level.block.ChestBlock && state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.CHEST_TYPE)!=net.minecraft.world.level.block.state.properties.ChestType.SINGLE){
         var other=pos.relative(net.minecraft.world.level.block.ChestBlock.getConnectedDirection(state));set.addAll(filters.getOrDefault(other,java.util.Set.of()));
      }return set;
   }
   static List<net.minecraft.world.item.ItemStack> подходящие(net.minecraft.world.Container сундук, List<net.minecraft.world.item.ItemStack> вещи) {return подходящие(сундук,вещи,java.util.Set.of());}
   static List<net.minecraft.world.item.ItemStack> подходящие(net.minecraft.world.Container сундук, List<net.minecraft.world.item.ItemStack> вещи,java.util.Set<net.minecraft.world.item.Item> filters) {
      if(!filters.isEmpty())return вещи.stream().filter(s->filters.contains(s.getItem())).toList();
      if (сундук.isEmpty()) return вещи;
      List<net.minecraft.world.item.ItemStack> совпали = new ArrayList<>();
      for (var вещь : вещи) {
         for (int i = 0; i < сундук.getContainerSize(); i++) {
            var там = сундук.getItem(i);
            if (!там.isEmpty() && net.minecraft.world.item.ItemStack.isSameItemSameComponents(там, вещь)) {
               совпали.add(вещь);
               break;
            }
         }
      }
      return совпали;
   }

   static List<net.minecraft.world.item.ItemStack> лишнее(BoryaEntity who) {
      net.minecraft.world.Container мешок = who.bag();
      int[] своё = своё(who);
      List<net.minecraft.world.item.ItemStack> всё = new ArrayList<>();

      for (int i = 0; i < 27; i++) {
         net.minecraft.world.item.ItemStack s = мешок.getItem(i);
         if (s.getCount() > своё[i]) {
            всё.add(s.copyWithCount(s.getCount() - своё[i]));
         }
      }

      return всё;
   }

   static boolean местоЕсть(net.minecraft.world.Container ящик, List<net.minecraft.world.item.ItemStack> что) {
      for (int i = 0; i < ящик.getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack там = ящик.getItem(i);

         for (net.minecraft.world.item.ItemStack s : что) {
            if (там.isEmpty() ? ящик.canPlaceItem(i, s) : net.minecraft.world.item.ItemStack.isSameItemSameComponents(там, s) && там.getCount() < там.getMaxStackSize() && ящик.canPlaceItem(i, s)
               )
             {
               return true;
            }
         }
      }

      return false;
   }

   public static int положить(BoryaEntity who, net.minecraft.world.Container ящик) {return положить(who,ящик,java.util.Set.of());}
   static int положить(BoryaEntity who,net.minecraft.world.Container ящик,net.minecraft.server.level.ServerLevel world,net.minecraft.core.BlockPos pos){
      var area=new net.minecraft.world.phys.AABB(pos).inflate(3);return положить(who,ящик,filtersForChest(world,pos,frameFilters(world,area)));
   }
   private static int положить(BoryaEntity who, net.minecraft.world.Container ящик,java.util.Set<net.minecraft.world.item.Item> filters) {
      net.minecraft.world.Container мешок = who.bag();
      int[] своё = своё(who);
      int положил = 0;

      for (int i = 0; i < 27; i++) {
         net.minecraft.world.item.ItemStack s = мешок.getItem(i);
         int лишнего = s.getCount() - своё[i];
         if (лишнего > 0 && !подходящие(ящик, List.of(s),filters).isEmpty()) {
            net.minecraft.world.item.ItemStack часть = s.copyWithCount(лишнего);
            int легло = лишнего - вЯщик(ящик, часть).getCount();
            if (легло > 0) {
               s.shrink(легло);
               положил += легло;
               if (s.isEmpty()) {
                  мешок.setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
               }
            }
         }
      }

      мешок.setChanged();
      ящик.setChanged();
      return положил;
   }

   static net.minecraft.world.item.ItemStack вЯщик(net.minecraft.world.Container ящик, net.minecraft.world.item.ItemStack s) {
      for (int i = 0; i < ящик.getContainerSize() && !s.isEmpty(); i++) {
         net.minecraft.world.item.ItemStack там = ящик.getItem(i);
         if (!там.isEmpty() && net.minecraft.world.item.ItemStack.isSameItemSameComponents(там, s) && там.getCount() < там.getMaxStackSize() && ящик.canPlaceItem(i, s)) {
            int n = Math.min(там.getMaxStackSize() - там.getCount(), s.getCount());
            там.grow(n);
            s.shrink(n);
         }
      }

      for (int ix = 0; ix < ящик.getContainerSize() && !s.isEmpty(); ix++) {
         if (ящик.getItem(ix).isEmpty() && ящик.canPlaceItem(ix, s)) {
            int n = Math.min(s.getCount(), Math.min(s.getMaxStackSize(), ящик.getMaxStackSize()));
            ящик.setItem(ix, s.copyWithCount(n));
            s.shrink(n);
         }
      }

      return s;
   }

   static boolean цел(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos p) {
      return p != null && мир.isLoaded(p) && мир.getBlockState(p).getBlock() instanceof net.minecraft.world.level.block.ChestBlock;
   }

   static boolean нужнаДелу(BoryaEntity who, net.minecraft.world.entity.item.ItemEntity e) {
      net.minecraft.world.item.ItemStack s = e.getItem();
      return s.has(net.minecraft.core.component.DataComponents.FOOD) || s.is(net.minecraft.tags.ItemTags.LOGS) || ПодЗемлёй.рудное(s) || e.getOwner() == who;
   }
}
