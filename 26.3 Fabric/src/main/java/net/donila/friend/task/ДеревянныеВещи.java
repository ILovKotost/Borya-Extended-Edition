package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.level.gameevent.GameEvent.Context;

public final class ДеревянныеВещи {
   public static final int ВЕРСТАК_ДАЛЬ = 32;
   public static final int ПОЧТИ = 10;
   public static final int ЗАПАС = 8;
   public static final int ДОСОК_В_БРЕВНЕ = 4;
   public static final int ДОСОК_НА_ВЕРСТАК = 4;
   public static boolean добычаНаСтенде;
   public static boolean каменьНаСтенде;
   private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
   public static boolean железоНаСтенде;
   public static final int НАБОР_ПАЛОК = 2;
   public static final int НАБОР_ДОСОК = 3;
   public static final double ТЫ_РЯДОМ = 16.0;

   private ДеревянныеВещи() {
   }

   public static List<ДеревянныеВещи.Заказ> деревянные(List<ДеревянныеВещи.Вещь> вещи) {
      return вещи.stream().map(ДеревянныеВещи.Заказ::дерево).toList();
   }

   public static boolean добыча() {
      return добычаНаСтенде || OpenSkills.добыча();
   }

   public static boolean умеет(ДеревянныеВещи.Вещь в) {
      return умеет(в, ДеревянныеВещи.Ступень.ДЕРЕВО);
   }

   public static boolean умеет(ДеревянныеВещи.Вещь в, ДеревянныеВещи.Ступень с) {
      if ((с != ДеревянныеВещи.Ступень.КАМЕНЬ || каменьКакВИгре()) && (с != ДеревянныеВещи.Ступень.ЖЕЛЕЗО || железоКакВИгре())) {
         net.minecraft.world.item.ItemStack s = new net.minecraft.world.item.ItemStack(в.предмет(с));
         return в == ДеревянныеВещи.Вещь.МЕЧ ? Снаряжение.умеетМечом(s) : МешокБори.поСилам(s);
      } else {
         return false;
      }
   }

   public static boolean каменьКакВИгре() {
      return !СТЕНД || каменьНаСтенде;
   }

   public static boolean железоКакВИгре() {
      return !СТЕНД || железоНаСтенде;
   }

   public static ДеревянныеВещи.Ступень лучшая(ДеревянныеВещи.Вещь в) {
      if (умеет(в, ДеревянныеВещи.Ступень.КАМЕНЬ)) {
         return ДеревянныеВещи.Ступень.КАМЕНЬ;
      } else {
         return умеет(в, ДеревянныеВещи.Ступень.ДЕРЕВО) ? ДеревянныеВещи.Ступень.ДЕРЕВО : null;
      }
   }

   public static boolean годна(ДеревянныеВещи.Вещь в, net.minecraft.world.item.ItemStack s) {
      if (в.этоОна(s) && !КиркаХозяйки.спрятана(s)) {
         return в == ДеревянныеВещи.Вещь.МЕЧ ? Снаряжение.умеетМечом(s) : МешокБори.поСилам(s);
      } else {
         return false;
      }
   }

   public static List<net.minecraft.world.item.ItemStack> мои(BoryaEntity who, ДеревянныеВещи.Вещь в) {
      List<net.minecraft.world.item.ItemStack> мои = new ArrayList<>();

      for (net.minecraft.world.item.ItemStack s : new net.minecraft.world.item.ItemStack[]{who.getMainHandItem(), who.getOffhandItem()}) {
         if (годна(в, s)) {
            мои.add(s);
         }
      }

      net.minecraft.world.Container мешок = who.bag();

      for (int i = 0; i < мешок.getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack sx = мешок.getItem(i);
         if (годна(в, sx)) {
            мои.add(sx);
         }
      }

      return мои;
   }

   static int вес(ДеревянныеВещи.Вещь в, net.minecraft.world.item.ItemStack s) {
      return в == ДеревянныеВещи.Вещь.МЕЧ ? Снаряжение.ступеньМеча(s) : МешокБори.весИнструмента(s);
   }

   public static boolean хужеДеревянной(ДеревянныеВещи.Вещь в, List<net.minecraft.world.item.ItemStack> мои) {
      return хуже(в, мои, ДеревянныеВещи.Ступень.ДЕРЕВО);
   }

   public static boolean хуже(ДеревянныеВещи.Вещь в, List<net.minecraft.world.item.ItemStack> мои, ДеревянныеВещи.Ступень с) {
      net.minecraft.world.item.ItemStack новая = new net.minecraft.world.item.ItemStack(в.предмет(с));
      if (в == ДеревянныеВещи.Вещь.МЕЧ) {
         int лучший = мои.stream().mapToInt(Снаряжение::ступеньМеча).max().orElse(Integer.MIN_VALUE);
         return лучший < Снаряжение.ступеньМеча(новая);
      } else {
         int лучшая = мои.stream().mapToInt(s -> вес(в, s)).max().orElse(Integer.MIN_VALUE);
         return лучшая < вес(в, новая);
      }
   }

   public static boolean почтиСломана(net.minecraft.world.item.ItemStack s) {
      return s.isDamageableItem() && s.getMaxDamage() - s.getDamageValue() < 10;
   }

   public static boolean нужна(BoryaEntity who, ДеревянныеВещи.Вещь в) {
      return какаяНужна(who, в) != null;
   }

   public static ДеревянныеВещи.Ступень какаяНужна(BoryaEntity who, ДеревянныеВещи.Вещь в) {
      ДеревянныеВещи.Ступень лучшая = лучшая(в);
      if (ЖелезныеВещи.нужнаЖелезная(who, в) && ЖелезныеВещи.цель(who, в)) {
         return ДеревянныеВещи.Ступень.ЖЕЛЕЗО;
      } else if (лучшая == null) {
         return null;
      } else {
         List<net.minecraft.world.item.ItemStack> мои = мои(who, в);
         if (мои.isEmpty()) {
            return лучшая;
         } else {
            return !хуже(в, мои, лучшая) && !мои.stream().allMatch(ДеревянныеВещи::почтиСломана) ? null : лучшая;
         }
      }
   }

   public static List<ДеревянныеВещи.Заказ> нужны(BoryaEntity who) {
      return (List<ДеревянныеВещи.Заказ>)(добыча() ? нужныВсегда(who) : new ArrayList<>());
   }

   public static List<ДеревянныеВещи.Заказ> нужныВсегда(BoryaEntity who) {
      List<ДеревянныеВещи.Заказ> список = new ArrayList<>();

      for (ДеревянныеВещи.Вещь в : ДеревянныеВещи.Вещь.values()) {
         ДеревянныеВещи.Ступень с = какаяНужна(who, в);
         if (с != null) {
            список.add(new ДеревянныеВещи.Заказ(в, с));
         }
      }

      return список;
   }

   public static boolean камень(net.minecraft.world.item.ItemStack s) {
      return s.is(net.minecraft.tags.ItemTags.STONE_TOOL_MATERIALS);
   }

   public static int камняУНего(BoryaEntity who) {
      net.minecraft.world.item.ItemStack рука = who.getMainHandItem();
      return Box.count(who.bag(), ДеревянныеВещи::камень) + (камень(рука) ? рука.getCount() : 0);
   }

   public static int камняВСундуках(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      int всего = 0;

      for (net.minecraft.core.BlockPos p : сундукиДома(who, мир)) {
         net.minecraft.world.Container ящик = Box.at(мир, p);
         if (ящик != null) {
            всего += Box.count(ящик, ДеревянныеВещи::камень);
         }
      }

      return всего;
   }

   public static int камняНа(List<ДеревянныеВещи.Заказ> заказы) {
      return заказы.stream().mapToInt(ДеревянныеВещи.Заказ::камня).sum();
   }

   public static List<ДеревянныеВещи.Заказ> каменные(List<ДеревянныеВещи.Заказ> заказы) {
      return заказы.stream().filter(з -> з.ступень() == ДеревянныеВещи.Ступень.КАМЕНЬ).toList();
   }

   public static boolean добудетСам(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, ДеревянныеВещи.Ступень с) {
      return с != ДеревянныеВещи.Ступень.КАМЕНЬ || Кирка.ступеньКирки() >= 1 && !who.запасДерева().камняНет(мир);
   }

   public static ДеревянныеВещи.Заказ сейчас(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, ДеревянныеВещи.Заказ цель, int камняЕсть) {
      if (цель.ступень() == ДеревянныеВещи.Ступень.ЖЕЛЕЗО) {
         return ЖелезныеВещи.сейчас(who, мир, цель.вещь()) ? цель : null;
      } else if (цель.ступень() != ДеревянныеВещи.Ступень.ДЕРЕВО && камняЕсть < цель.камня()) {
         if (мои(who, цель.вещь()).isEmpty() && умеет(цель.вещь(), ДеревянныеВещи.Ступень.ДЕРЕВО)) {
            boolean средство = цель.вещь() == цель.ступень().средство;
            return !средство && добудетСам(who, мир, цель.ступень()) ? null : ДеревянныеВещи.Заказ.дерево(цель.вещь());
         } else {
            return null;
         }
      } else {
         return цель;
      }
   }

   public static List<ДеревянныеВещи.Заказ> сделаетИз(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, List<ДеревянныеВещи.Заказ> нужны, int камняЕсть) {
      List<ДеревянныеВещи.Заказ> сделает = new ArrayList<>();
      int камня = камняЕсть;

      for (ДеревянныеВещи.Заказ з : нужны) {
         ДеревянныеВещи.Заказ с = сейчас(who, мир, з, камня);
         if (с != null) {
            камня -= с.камня();
            сделает.add(с);
         }
      }

      return сделает;
   }

   public static ДеревянныеВещи.Заказ топорСейчас(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      ДеревянныеВещи.Ступень с = лучшая(ДеревянныеВещи.Вещь.ТОПОР);
      return с == null ? null : сейчас(who, мир, new ДеревянныеВещи.Заказ(ДеревянныеВещи.Вещь.ТОПОР, с), камняУНего(who));
   }

   public static List<ДеревянныеВещи.Заказ> ждутКамня(List<ДеревянныеВещи.Заказ> нужны, int камняЕсть) {
      List<ДеревянныеВещи.Заказ> ждут = new ArrayList<>();
      int камня = камняЕсть;

      for (ДеревянныеВещи.Заказ з : нужны) {
         if (з.ступень() == ДеревянныеВещи.Ступень.КАМЕНЬ) {
            if (камня >= з.камня()) {
               камня -= з.камня();
            } else {
               ждут.add(з);
            }
         }
      }

      return ждут;
   }

   public static List<ДеревянныеВещи.Заказ> наДерево(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      List<ДеревянныеВещи.Заказ> нужны = нужны(who);
      if (каменные(нужны).isEmpty()) {
         return нужны;
      } else {
         int камня = камняУНего(who) + (who.дом().дом() == null ? 0 : камняВСундуках(who, мир));
         List<ДеревянныеВещи.Заказ> всё = new ArrayList<>(сделаетИз(who, мир, нужны, камня));

         for (ДеревянныеВещи.Заказ з : ждутКамня(нужны, камня)) {
            if (!всё.contains(з)) {
               всё.add(з);
            }
         }

         return всё;
      }
   }

   static boolean вынутьКамень(BoryaEntity who, int сколько) {
      if (камняУНего(who) < сколько) {
         return false;
      } else {
         net.minecraft.world.Container мешок = who.bag();
         int осталось = сколько;

         for (int i = 0; i < мешок.getContainerSize() && осталось > 0; i++) {
            net.minecraft.world.item.ItemStack s = мешок.getItem(i);
            if (камень(s)) {
               int взял = Math.min(осталось, s.getCount());
               s.shrink(взял);
               осталось -= взял;
               if (s.isEmpty()) {
                  мешок.setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
               }
            }
         }

         мешок.setChanged();
         net.minecraft.world.item.ItemStack рука = who.getMainHandItem();
         if (осталось > 0 && камень(рука)) {
            рука.shrink(Math.min(осталось, рука.getCount()));
         }

         return true;
      }
   }

   public static boolean наборНужен() {
      return добыча() && каменьКакВИгре() && Кирка.ступеньКирки() >= 1;
   }

   public static boolean наборСДосками() {
      return наборНужен() && Кирка.ступеньКирки() < 2;
   }

   public static boolean наборПолон(BoryaEntity who) {
      return !наборНужен()
         || верстакВМешке(who) && Box.count(who.bag(), ДеревянныеВещи::палка) >= 2 && (!наборСДосками() || Box.count(who.bag(), ДеревянныеВещи::доска) >= 3);
   }

   public static int досокНаНабор(BoryaEntity who) {
      if (!наборНужен()) {
         return 0;
      } else {
         int досок = верстакВМешке(who) ? 0 : 4;
         if (Box.count(who.bag(), ДеревянныеВещи::палка) < 2) {
            досок += 2;
         }

         if (наборСДосками()) {
            досок += Math.max(0, 3 - Box.count(who.bag(), ДеревянныеВещи::доска));
         }

         return досок;
      }
   }

   public static boolean собратьНабор(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (!наборНужен()) {
         return true;
      } else if (!верстакВМешке(who) && !сделатьВерстак(who, мир)) {
         return false;
      } else if (!вПалки(who, мир, 2, наборСДосками() ? 3 : 0)) {
         return false;
      } else {
         if (наборСДосками()) {
            вДоски(who, мир, 3);
         }

         return наборПолон(who);
      }
   }

   public static boolean бревно(net.minecraft.world.item.ItemStack s) {
      return s.is(net.minecraft.tags.ItemTags.LOGS);
   }

   public static boolean доска(net.minecraft.world.item.ItemStack s) {
      return s.is(net.minecraft.tags.ItemTags.PLANKS);
   }

   public static boolean палка(net.minecraft.world.item.ItemStack s) {
      return s.is(net.minecraft.world.item.Items.STICK);
   }

   public static boolean дерево(net.minecraft.world.item.ItemStack s) {
      return бревно(s) || доска(s) || палка(s);
   }

   public static boolean своёДерево(net.minecraft.world.item.ItemStack s) {
      return дерево(s) || s.is(net.minecraft.world.item.Items.CRAFTING_TABLE);
   }

   public static ДеревянныеВещи.Дерево вЯщике(net.minecraft.world.Container ящик) {
      return new ДеревянныеВещи.Дерево(Box.count(ящик, ДеревянныеВещи::бревно), Box.count(ящик, ДеревянныеВещи::доска), Box.count(ящик, ДеревянныеВещи::палка));
   }

   public static ДеревянныеВещи.Дерево вМешке(BoryaEntity who) {
      return вЯщике(who.bag());
   }

   public static int досокНа(List<ДеревянныеВещи.Заказ> вещи, boolean верстак, int палокЕсть) {
      int досок = 0;
      int палок = 0;

      for (ДеревянныеВещи.Заказ з : вещи) {
         досок += з.досок();
         палок += з.палок();
      }

      int палокДелать = Math.max(0, палок - палокЕсть);
      досок += 2 * ((палокДелать + 3) / 4);
      return досок + (верстак ? 4 : 0);
   }

   public static boolean хватит(ДеревянныеВещи.Дерево есть, List<ДеревянныеВещи.Заказ> вещи, boolean верстак) {
      return есть.вДосках() >= досокНа(вещи, верстак, есть.палок());
   }

   public static int брёвенНеХватает(ДеревянныеВещи.Дерево есть, List<ДеревянныеВещи.Заказ> вещи, boolean верстак) {
      int нет = досокНа(вещи, верстак, есть.палок()) - есть.вДосках();
      return нет <= 0 ? 0 : (нет + 4 - 1) / 4;
   }

   public static ДеревянныеВещи.Дерево своё(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, int неЕго) {
      ДеревянныеВещи.Дерево мешок = вМешке(who);
      ДеревянныеВещи.Дерево есть = new ДеревянныеВещи.Дерево(Math.max(0, мешок.брёвен() - неЕго), мешок.досок(), мешок.палок());
      return who.дом().дом() == null ? есть : есть.плюс(вСундуках(who, мир));
   }

   public static boolean верстакЕсть(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      HomeMemory.Дом дом = who.дом().дом();
      net.minecraft.core.BlockPos где = дом == null ? who.blockPosition() : net.minecraft.core.BlockPos.containing(дом.x(), дом.низ(), дом.z());
      return верстакРядом(мир, где) != null || верстакВМешке(who);
   }

   public static int брёвенСебе(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, List<ДеревянныеВещи.Заказ> нужны, int неЕго) {
      ДеревянныеВещи.Дерево есть = своё(who, мир, неЕго);
      int нет = досокНа(нужны, !верстакЕсть(who, мир), есть.палок()) + досокНаНабор(who) + 32 - есть.вДосках();
      return нет <= 0 ? 0 : (нет + 4 - 1) / 4;
   }

   public static List<net.minecraft.core.BlockPos> сундукиДома(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      HomeMemory.Дом дом = who.дом().дом();
      List<net.minecraft.core.BlockPos> сундуки = new ArrayList<>();
      if (дом == null) {
         return сундуки;
      } else {
         int cx = (int)Math.floor(дом.x());
         int cz = (int)Math.floor(дом.z());

         for (int кx = net.minecraft.core.SectionPos.blockToSectionCoord(cx - 24); кx <= net.minecraft.core.SectionPos.blockToSectionCoord(cx + 24); кx++) {
            for (int кz = net.minecraft.core.SectionPos.blockToSectionCoord(cz - 24); кz <= net.minecraft.core.SectionPos.blockToSectionCoord(cz + 24); кz++) {
               net.minecraft.world.level.chunk.LevelChunk кусок = мир.getChunkSource().getChunkNow(кx, кz);
               if (кусок != null) {
                  for (net.minecraft.world.level.block.entity.BlockEntity be : кусок.getBlockEntities().values()) {
                     net.minecraft.core.BlockPos p = be.getBlockPos();
                     if (be instanceof net.minecraft.world.level.block.entity.ChestBlockEntity
                        && Math.abs(p.getX() - cx) <= 24
                        && Math.abs(p.getZ() - cz) <= 24
                        && p.getY() >= дом.низ() - 1
                        && p.getY() <= дом.верх() + 1
                        && BoryaBed.вДоме(дом, p)
                        && !Box.trapped(мир, p)) {
                        сундуки.add(p.immutable());
                     }
                  }
               }
            }
         }

         сундуки.sort(Comparator.comparingDouble(px -> px.distToCenterSqr(who.position())));
         return сундуки;
      }
   }

   public static ДеревянныеВещи.Дерево вСундуках(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      ДеревянныеВещи.Дерево всего = new ДеревянныеВещи.Дерево(0, 0, 0);

      for (net.minecraft.core.BlockPos p : сундукиДома(who, мир)) {
         net.minecraft.world.Container ящик = Box.at(мир, p);
         if (ящик != null) {
            всего = всего.плюс(вЯщике(ящик));
         }
      }

      return всего;
   }

   public static net.minecraft.core.BlockPos сундукС(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, Predicate<net.minecraft.world.item.ItemStack> что) {
      for (net.minecraft.core.BlockPos p : сундукиДома(who, мир)) {
         net.minecraft.world.Container ящик = Box.at(мир, p);
         if (ящик != null && Box.has(ящик, что)) {
            return p;
         }
      }

      return null;
   }

   public static net.minecraft.core.BlockPos сундукКуда(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, Predicate<net.minecraft.world.item.ItemStack> что) {
      net.minecraft.world.Container мешок = who.bag();

      for (net.minecraft.core.BlockPos p : сундукиДома(who, мир)) {
         net.minecraft.world.Container ящик = Box.at(мир, p);
         if (ящик != null) {
            for (int i = 0; i < мешок.getContainerSize(); i++) {
               net.minecraft.world.item.ItemStack s = мешок.getItem(i);
               if (что.test(s) && влезет(ящик, s)) {
                  return p;
               }
            }
         }
      }

      return null;
   }

   private static boolean влезет(net.minecraft.world.Container ящик, net.minecraft.world.item.ItemStack s) {
      for (int i = 0; i < ящик.getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack там = ящик.getItem(i);
         if (там.isEmpty() && ящик.canPlaceItem(i, s) || net.minecraft.world.item.ItemStack.isSameItemSameComponents(там, s) && там.getCount() < там.getMaxStackSize()) {
            return true;
         }
      }

      return false;
   }

   public static net.minecraft.world.item.ItemStack готоваяВ(net.minecraft.world.Container ящик, ДеревянныеВещи.Вещь в, List<net.minecraft.world.item.ItemStack> мои, ДеревянныеВещи.Ступень нужна) {
      net.minecraft.world.item.ItemStack лучшая = готоваяВ(ящик, в, мои);
      if (нужна != null && !лучшая.isEmpty()) {
         return хуже(в, List.of(лучшая), нужна) ? net.minecraft.world.item.ItemStack.EMPTY : лучшая;
      } else {
         return лучшая;
      }
   }

   public static net.minecraft.world.item.ItemStack готоваяВ(net.minecraft.world.Container ящик, ДеревянныеВещи.Вещь в, List<net.minecraft.world.item.ItemStack> мои) {
      int лучшаяМоя = мои.stream().filter(sx -> !почтиСломана(sx)).mapToInt(sx -> вес(в, sx)).max().orElse(Integer.MIN_VALUE);
      net.minecraft.world.item.ItemStack лучшая = net.minecraft.world.item.ItemStack.EMPTY;

      for (int i = 0; i < ящик.getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack s = ящик.getItem(i);
         if (годна(в, s) && !почтиСломана(s) && вес(в, s) > лучшаяМоя && (лучшая.isEmpty() || вес(в, s) > вес(в, лучшая))) {
            лучшая = s;
         }
      }

      return лучшая;
   }

   public static net.minecraft.core.BlockPos верстакРядом(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      net.minecraft.core.BlockPos лучший = null;
      double ближе = 1024.0;
      int даль = 32;

      for (int кx = net.minecraft.core.SectionPos.blockToSectionCoord(где.getX() - даль); кx <= net.minecraft.core.SectionPos.blockToSectionCoord(где.getX() + даль); кx++) {
         for (int кz = net.minecraft.core.SectionPos.blockToSectionCoord(где.getZ() - даль); кz <= net.minecraft.core.SectionPos.blockToSectionCoord(где.getZ() + даль); кz++) {
            net.minecraft.world.level.chunk.LevelChunk кусок = мир.getChunkSource().getChunkNow(кx, кz);
            if (кусок != null) {
               net.minecraft.world.level.chunk.LevelChunkSection[] части = кусок.getSections();

               for (int ч = 0; ч < части.length; ч++) {
                  net.minecraft.world.level.chunk.LevelChunkSection часть = части[ч];
                  int низЧасти = net.minecraft.core.SectionPos.sectionToBlockCoord(кусок.getMinSectionY() + ч);
                  if (часть != null
                     && !часть.hasOnlyAir()
                     && Math.abs(низЧасти + 8 - где.getY()) <= 24
                     && часть.maybeHas(s -> s.is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE))) {
                     for (int x = 0; x < 16; x++) {
                        for (int y = 0; y < 16; y++) {
                           for (int z = 0; z < 16; z++) {
                              if (часть.getBlockState(x, y, z).is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE)) {
                                 net.minecraft.core.BlockPos p = new net.minecraft.core.BlockPos(net.minecraft.core.SectionPos.sectionToBlockCoord(кx) + x, низЧасти + y, net.minecraft.core.SectionPos.sectionToBlockCoord(кz) + z);
                                 double д = p.distSqr(где);
                                 if (д <= ближе) {
                                    ближе = д;
                                    лучший = p;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return лучший;
   }

   public static boolean верстакВМешке(BoryaEntity who) {
      return Box.has(who.bag(), s -> s.is(net.minecraft.world.item.Items.CRAFTING_TABLE));
   }

   public static net.minecraft.core.BlockPos гдеПоставить(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos около) {
      net.minecraft.core.BlockPos лучшее = null;
      double лучше = Double.MAX_VALUE;

      for (int dy = -1; dy <= 1; dy++) {
         for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
               net.minecraft.core.BlockPos p = около.offset(dx, dy, dz);
               double д = Math.abs(Math.hypot(dx, dz) - 1.5) + Math.abs(dy) * 0.7;
               if (!(д >= лучше) && можноПоставить(мир, who, p)) {
                  лучше = д;
                  лучшее = p.immutable();
               }
            }
         }
      }

      return лучшее;
   }

   public static boolean можноПоставить(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos p) {
      net.minecraft.world.level.block.state.BlockState там = мир.getBlockState(p);
      if (там.canBeReplaced()
         && там.getFluidState().isEmpty()
         && мир.getBlockState(p.below()).isFaceSturdy(мир, p.below(), net.minecraft.core.Direction.UP)) {
         net.minecraft.world.phys.AABB клетка = new net.minecraft.world.phys.AABB(p);
         if (who.getBoundingBox().intersects(клетка)) {
            return false;
         } else {
            for (net.minecraft.world.entity.player.Player игрок : мир.players()) {
               if (игрок.getBoundingBox().intersects(клетка)) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public static net.minecraft.core.BlockPos гдеВстать(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos верстак) {
      net.minecraft.core.BlockPos лучшее = null;
      double лучше = Double.MAX_VALUE;

      for (net.minecraft.core.Direction сторона : net.minecraft.core.Direction.Plane.HORIZONTAL) {
         for (int dy = -1; dy <= 1; dy++) {
            net.minecraft.core.BlockPos p = верстак.relative(сторона).above(dy);
            if (мир.getBlockState(p).getCollisionShape(мир, p).isEmpty()
               && мир.getBlockState(p.above()).getCollisionShape(мир, p.above()).isEmpty()
               && мир.getBlockState(p).getFluidState().isEmpty()
               && мир.getBlockState(p.below()).isFaceSturdy(мир, p.below(), net.minecraft.core.Direction.UP)) {
               double д = p.distToCenterSqr(who.position());
               if (д < лучше) {
                  лучше = д;
                  лучшее = p.immutable();
               }
            }
         }
      }

      return лучшее != null ? лучшее : верстак;
   }

   public static boolean поставитьВерстак(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      if (можноПоставить(мир, who, где) && !Toss.take(who.bag(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CRAFTING_TABLE), 1).isEmpty()) {
         if (!мир.getBlockState(где).isAir()) {
            мир.destroyBlock(где, false, who);
         }

         net.minecraft.world.level.block.state.BlockState s = net.minecraft.world.level.block.Blocks.CRAFTING_TABLE.defaultBlockState();
         мир.setBlock(где, s, 3);
         мир.playSound(null, где, s.getSoundType().getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.8F);
         мир.gameEvent(net.minecraft.world.level.gameevent.GameEvent.BLOCK_PLACE, где, net.minecraft.world.level.gameevent.GameEvent.Context.of(who, s));
         who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
         return true;
      } else {
         return false;
      }
   }

   public static boolean забратьВерстак(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      if (где != null && мир.getBlockState(где).is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE)) {
         who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
         мир.destroyBlock(где, false, who);
         net.minecraft.world.item.ItemStack остаток = who.stow(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CRAFTING_TABLE));
         if (!остаток.isEmpty()) {
            if (who.level() instanceof net.minecraft.server.level.ServerLevel dropWorld) who.spawnAtLocation(dropWorld, остаток);
         }

         return true;
      } else {
         return false;
      }
   }

   static net.minecraft.world.item.ItemStack доскиИз(net.minecraft.server.level.ServerLevel мир, net.minecraft.world.item.ItemStack бревно) {
      net.minecraft.world.item.crafting.CraftingInput вход = net.minecraft.world.item.crafting.CraftingInput.of(1, 1, List.of(бревно.copyWithCount(1)));
      return мир.recipeAccess()
         .getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, вход, мир)
         .map(р -> ((net.minecraft.world.item.crafting.CraftingRecipe)р.value()).assemble(вход))
         .filter(ДеревянныеВещи::доска)
         .orElse(net.minecraft.world.item.ItemStack.EMPTY);
   }

   static int вДоски(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, int надо) {
      net.minecraft.world.Container мешок = who.bag();
      int ушло = 0;

      for (int i = 0; i < мешок.getContainerSize() && Box.count(мешок, ДеревянныеВещи::доска) < надо; i++) {
         for (net.minecraft.world.item.ItemStack s = мешок.getItem(i); бревно(s) && Box.count(мешок, ДеревянныеВещи::доска) < надо; ушло++) {
            net.minecraft.world.item.ItemStack доски = доскиИз(мир, s);
            if (!доски.isEmpty()) {
               s.shrink(1);
               if (s.isEmpty()) {
                  мешок.setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
               }

               мешок.setChanged();
               net.minecraft.world.item.ItemStack остаток = who.stow(доски);
               if (!остаток.isEmpty()) {
                  if (who.level() instanceof net.minecraft.server.level.ServerLevel dropWorld) who.spawnAtLocation(dropWorld, остаток);
               }
               continue;
            }
         }
      }

      return ушло;
   }

   static boolean вынуть(BoryaEntity who, Predicate<net.minecraft.world.item.ItemStack> что, int сколько) {
      net.minecraft.world.Container мешок = who.bag();
      if (Box.count(мешок, что) < сколько) {
         return false;
      } else {
         int осталось = сколько;

         for (int i = 0; i < мешок.getContainerSize() && осталось > 0; i++) {
            net.minecraft.world.item.ItemStack s = мешок.getItem(i);
            if (что.test(s)) {
               int взял = Math.min(осталось, s.getCount());
               s.shrink(взял);
               осталось -= взял;
               if (s.isEmpty()) {
                  мешок.setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
               }
            }
         }

         мешок.setChanged();
         return true;
      }
   }

   static boolean вПалки(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, int надо, int досокОставить) {
      while (Box.count(who.bag(), ДеревянныеВещи::палка) < надо) {
         вДоски(who, мир, досокОставить + 2);
         if (!вынуть(who, ДеревянныеВещи::доска, 2)) {
            return false;
         }

         net.minecraft.world.item.ItemStack остаток = who.stow(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK, 4));
         if (!остаток.isEmpty()) {
            if (who.level() instanceof net.minecraft.server.level.ServerLevel dropWorld) who.spawnAtLocation(dropWorld, остаток);
         }
      }

      return true;
   }

   public static net.minecraft.world.item.ItemStack сделать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, ДеревянныеВещи.Заказ з) {
      ДеревянныеВещи.Вещь в = з.вещь();
      if (!хватит(вМешке(who), List.of(з), false) || камняУНего(who) < з.камня()) {
         return net.minecraft.world.item.ItemStack.EMPTY;
      } else if (!вПалки(who, мир, з.палок(), з.досок())) {
         return net.minecraft.world.item.ItemStack.EMPTY;
      } else if (з.ступень() == ДеревянныеВещи.Ступень.ЖЕЛЕЗО) {
         if (ЖелезныеВещи.слитковУНего(who) < з.железа() || !вынуть(who, ДеревянныеВещи::палка, з.палок())) {
            return net.minecraft.world.item.ItemStack.EMPTY;
         } else if (!ЖелезныеВещи.вынутьСлитки(who, з.железа())) {
            who.stow(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK, з.палок()));
            return net.minecraft.world.item.ItemStack.EMPTY;
         } else {
            return new net.minecraft.world.item.ItemStack(в.железная);
         }
      } else if (з.ступень() != ДеревянныеВещи.Ступень.КАМЕНЬ) {
         вДоски(who, мир, в.досок);
         if (!вынуть(who, ДеревянныеВещи::палка, в.палок)) {
            return net.minecraft.world.item.ItemStack.EMPTY;
         } else if (!вынуть(who, ДеревянныеВещи::доска, в.досок)) {
            who.stow(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK, в.палок));
            return net.minecraft.world.item.ItemStack.EMPTY;
         } else {
            return new net.minecraft.world.item.ItemStack(в.деревянная);
         }
      } else if (!вынуть(who, ДеревянныеВещи::палка, з.палок())) {
         return net.minecraft.world.item.ItemStack.EMPTY;
      } else if (!вынутьКамень(who, з.камня())) {
         who.stow(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK, з.палок()));
         return net.minecraft.world.item.ItemStack.EMPTY;
      } else {
         return new net.minecraft.world.item.ItemStack(в.каменная);
      }
   }

   public static boolean сделатьВерстак(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      вДоски(who, мир, 4);
      if (!вынуть(who, ДеревянныеВещи::доска, 4)) {
         return false;
      } else {
         net.minecraft.world.item.ItemStack остаток = who.stow(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CRAFTING_TABLE));
         if (!остаток.isEmpty()) {
            if (who.level() instanceof net.minecraft.server.level.ServerLevel dropWorld) who.spawnAtLocation(dropWorld, остаток);
         }

         return true;
      }
   }

   public static int брёвенВМешке(BoryaEntity who) {
      return Box.count(who.bag(), ДеревянныеВещи::бревно);
   }

   public static net.minecraft.world.entity.player.Player тыРядом(BoryaEntity who) {
      net.minecraft.world.entity.player.Player ты = who.level().getNearestPlayer(who, 16.0);
      return ты != null && !ты.isSpectator() && ты.isAlive() ? ты : null;
   }

   public static enum Вещь {
      МЕЧ(net.minecraft.world.item.Items.WOODEN_SWORD, net.minecraft.world.item.Items.STONE_SWORD, net.minecraft.world.item.Items.IRON_SWORD, 31, 2, 1, "деревянный меч", "каменный меч", "железный меч", "делает меч"),
      КИРКА(
         net.minecraft.world.item.Items.WOODEN_PICKAXE, net.minecraft.world.item.Items.STONE_PICKAXE, net.minecraft.world.item.Items.IRON_PICKAXE, 27, 3, 2, "деревянная кирка", "каменная кирка", "железная кирка", "делает кирку"
      ),
      ТОПОР(
         net.minecraft.world.item.Items.WOODEN_AXE, net.minecraft.world.item.Items.STONE_AXE, net.minecraft.world.item.Items.IRON_AXE, 28, 3, 2, "деревянный топор", "каменный топор", "железный топор", "делает топор"
      ),
      ЛОПАТА(
         net.minecraft.world.item.Items.WOODEN_SHOVEL,
         net.minecraft.world.item.Items.STONE_SHOVEL,
         net.minecraft.world.item.Items.IRON_SHOVEL,
         29,
         1,
         2,
         "деревянная лопата",
         "каменная лопата",
         "железная лопата",
         "делает лопату"
      ),
      МОТЫГА(
         net.minecraft.world.item.Items.WOODEN_HOE,
         net.minecraft.world.item.Items.STONE_HOE,
         net.minecraft.world.item.Items.IRON_HOE,
         30,
         2,
         2,
         "деревянная мотыга",
         "каменная мотыга",
         "железная мотыга",
         "делает мотыгу"
      );

      public final net.minecraft.world.item.Item деревянная;
      public final net.minecraft.world.item.Item каменная;
      public final net.minecraft.world.item.Item железная;
      public final int ячейка;
      public final int досок;
      public final int палок;
      public final String имя;
      public final String имяКаменной;
      public final String имяЖелезной;
      public final String дело;

      private Вещь(
         net.minecraft.world.item.Item деревянная,
         net.minecraft.world.item.Item каменная,
         net.minecraft.world.item.Item железная,
         int ячейка,
         int досок,
         int палок,
         String имя,
         String имяКаменной,
         String имяЖелезной,
         String дело
      ) {
         this.деревянная = деревянная;
         this.каменная = каменная;
         this.железная = железная;
         this.имяЖелезной = имяЖелезной;
         this.ячейка = ячейка;
         this.досок = досок;
         this.палок = палок;
         this.имя = имя;
         this.имяКаменной = имяКаменной;
         this.дело = дело;
      }

      public net.minecraft.world.item.Item предмет(ДеревянныеВещи.Ступень с) {
         return с == ДеревянныеВещи.Ступень.ЖЕЛЕЗО ? this.железная : (с == ДеревянныеВещи.Ступень.КАМЕНЬ ? this.каменная : this.деревянная);
      }

      public String имя(ДеревянныеВещи.Ступень с) {
         return с == ДеревянныеВещи.Ступень.ЖЕЛЕЗО ? this.имяЖелезной : (с == ДеревянныеВещи.Ступень.КАМЕНЬ ? this.имяКаменной : this.имя);
      }

      public int камня() {
         return this.досок;
      }

      public boolean этоОна(net.minecraft.world.item.ItemStack s) {
         if (s.isEmpty()) {
            return false;
         } else {
            return switch (this) {
               case МЕЧ -> s.is(net.minecraft.tags.ItemTags.SWORDS);
               case КИРКА -> s.is(net.minecraft.tags.ItemTags.PICKAXES);
               case ТОПОР -> s.is(net.minecraft.tags.ItemTags.AXES);
               case ЛОПАТА -> s.is(net.minecraft.tags.ItemTags.SHOVELS);
               case МОТЫГА -> s.is(net.minecraft.tags.ItemTags.HOES);
            };
         }
      }

      public int бит() {
         return 1 << this.ordinal();
      }

      public static ДеревянныеВещи.Вещь из(net.minecraft.world.item.ItemStack s) {
         for (ДеревянныеВещи.Вещь в : values()) {
            if (s.is(в.деревянная) || s.is(в.каменная)) {
               return в;
            }
         }

         return null;
      }
   }

   public record Дерево(int брёвен, int досок, int палок) {
      public int вДосках() {
         return this.брёвен * 4 + this.досок;
      }

      ДеревянныеВещи.Дерево плюс(ДеревянныеВещи.Дерево д) {
         return new ДеревянныеВещи.Дерево(this.брёвен + д.брёвен, this.досок + д.досок, this.палок + д.палок);
      }
   }

   public record Заказ(ДеревянныеВещи.Вещь вещь, ДеревянныеВещи.Ступень ступень) implements ДеревянныеВещи.Изделие {
      public static ДеревянныеВещи.Заказ дерево(ДеревянныеВещи.Вещь в) {
         return new ДеревянныеВещи.Заказ(в, ДеревянныеВещи.Ступень.ДЕРЕВО);
      }

      @Override
      public net.minecraft.world.item.Item предмет() {
         return this.вещь.предмет(this.ступень);
      }

      @Override
      public String имя() {
         return this.вещь.имя(this.ступень);
      }

      @Override
      public String дело() {
         return this.вещь.дело;
      }

      @Override
      public int железа() {
         return this.ступень == ДеревянныеВещи.Ступень.ЖЕЛЕЗО ? this.вещь.досок : 0;
      }

      @Override
      public int досокСверх() {
         return 0;
      }

      public int досок() {
         return this.ступень == ДеревянныеВещи.Ступень.ДЕРЕВО ? this.вещь.досок : 0;
      }

      public int палок() {
         return this.вещь.палок;
      }

      public int камня() {
         return this.ступень == ДеревянныеВещи.Ступень.КАМЕНЬ ? this.вещь.камня() : 0;
      }

      public int бит() {
         return 1 << this.вещь.ordinal() + this.ступень.ordinal() * ДеревянныеВещи.Вещь.values().length;
      }

      @Override
      public String toString() {
         return this.имя();
      }
   }

   public interface Изделие {
      net.minecraft.world.item.Item предмет();

      String имя();

      String дело();

      ДеревянныеВещи.Ступень ступень();

      int железа();

      int досокСверх();
   }

   public static enum Ступень {
      ДЕРЕВО(null),
      КАМЕНЬ(ДеревянныеВещи.Вещь.КИРКА),
      ЖЕЛЕЗО(ДеревянныеВещи.Вещь.КИРКА);

      public final ДеревянныеВещи.Вещь средство;

      private Ступень(ДеревянныеВещи.Вещь средство) {
         this.средство = средство;
      }
   }
}
