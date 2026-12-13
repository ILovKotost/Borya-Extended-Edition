package net.donila.friend.entity;

import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.item.Чары;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Снаряжение;
import net.donila.friend.wood.Axes;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;

public final class МешокБори extends net.minecraft.world.SimpleContainer {
   public static final int ОБЫЧНЫХ = 27;
   public static final int КИРКА = 27;
   public static final int ТОПОР = 28;
   public static final int ЛОПАТА = 29;
   public static final int МОТЫГА = 30;
   public static final int МЕЧ = 31;
   public static final int ЛУК = 32;
   public static final int СТРЕЛЫ = 33;
   public static final int ЩИТ = 34;
   public static final int БЛОКИ_1 = 35;
   public static final int БЛОКИ_2 = 36;
   public static final int ЗАПАС_КИРКА = 37;
   public static final int ЗАПАС_ТОПОР = 38;
   public static final int ЗАПАС_ЛОПАТА = 39;
   public static final int ЗАПАС_МОТЫГА = 40;
   public static final int ЗАПАС_МЕЧ = 41;
   public static final int ЗАПАС_ЛУК = 42;
   public static final int ЗАПАС_ЩИТ = 43;
   public static final int ДОПОЛНИТЕЛЬНЫЕ = 44;
   public static final int ВСЕГО = 53;
   public static final int[] В_ОКНЕ = new int[]{27, 28, 29, 30, 31, 32, 33, 34};
   public static final int[] БЛОКИ = new int[]{35, 36};
   private static final int[] ОДНОЙ_ВЕЩИ = new int[]{27, 28, 29, 30, 31, 32, 34};
   public static final int[] ЗАПАСНЫЕ = new int[]{37, 38, 39, 40, 41, 42, 43};
   private static final int[] ОБЫЧНЫЕ = new int[27];
   private static final int[] ДОП_МЕСТА = {44, 45, 46, 47, 48, 49, 50, 51, 52};

   public static int запасная(int ячейка) {
      for (int к = 0; к < ОДНОЙ_ВЕЩИ.length; к++) {
         if (ОДНОЙ_ВЕЩИ[к] == ячейка) {
            return ЗАПАСНЫЕ[к];
         }
      }

      return -1;
   }

   public static int главная(int место) {
      for (int к = 0; к < ЗАПАСНЫЕ.length; к++) {
         if (ЗАПАСНЫЕ[к] == место) {
            return ОДНОЙ_ВЕЩИ[к];
         }
      }

      return -1;
   }

   public МешокБори() {
      super(ВСЕГО);
   }

   public static net.minecraft.resources.Identifier контур(int место) {
      if (главная(место) >= 0) {
         return контур(главная(место));
      } else {
         return switch (место) {
            case 27 -> net.minecraft.resources.Identifier.withDefaultNamespace("container/slot/pickaxe");
            case 28 -> net.minecraft.resources.Identifier.withDefaultNamespace("container/slot/axe");
            case 29 -> net.minecraft.resources.Identifier.withDefaultNamespace("container/slot/shovel");
            case 30 -> net.minecraft.resources.Identifier.withDefaultNamespace("container/slot/hoe");
            case 31 -> net.minecraft.resources.Identifier.withDefaultNamespace("container/slot/sword");
            case 32 -> McFriend.id("container/slot/empty_slot_bow");
            case 33 -> McFriend.id("container/slot/empty_slot_arrows");
            case 34 -> net.minecraft.resources.Identifier.withDefaultNamespace("container/slot/shield");
            case 35, 36 -> McFriend.id("container/slot/empty_slot_blocks");
            default -> null;
         };
      }
   }

   public static int своя(net.minecraft.world.item.ItemStack s) {
      if (s.isEmpty()) {
         return -1;
      } else if (s.is(net.minecraft.tags.ItemTags.PICKAXES)) {
         return 27;
      } else if (s.is(net.minecraft.tags.ItemTags.AXES)) {
         return 28;
      } else if (s.is(net.minecraft.tags.ItemTags.SHOVELS)) {
         return лопатаНеПоСилам(s) ? -1 : 29;
      } else if (s.is(net.minecraft.tags.ItemTags.HOES)) {
         return 30;
      } else if (s.is(net.minecraft.tags.ItemTags.SWORDS)) {
         return 31;
      } else if (s.is(net.minecraft.world.item.Items.BOW)) {
         return 32;
      } else if (s.is(net.minecraft.tags.ItemTags.ARROWS)) {
         return 33;
      } else if (s.is(net.minecraft.world.item.Items.SHIELD)) {
         return 34;
      } else {
         return блок(s) ? 35 : -1;
      }
   }

   public static boolean блок(net.minecraft.world.item.ItemStack s) {
      return s.is(net.minecraft.world.item.Items.COBBLESTONE) || s.is(net.minecraft.world.item.Items.DIRT);
   }

   public static boolean лопатаНеПоСилам(net.minecraft.world.item.ItemStack s) {
      return s.is(net.minecraft.tags.ItemTags.SHOVELS) && !поСилам(s);
   }

   public static boolean поСилам(net.minecraft.world.item.ItemStack s) {
      if (s.is(net.minecraft.tags.ItemTags.AXES) || s.is(net.minecraft.tags.ItemTags.SHOVELS) || s.is(net.minecraft.tags.ItemTags.HOES)) {
         return ступень(s) <= OpenSkills.инструменты();
      } else {
         return s.is(net.minecraft.tags.ItemTags.PICKAXES) ? ступень(s) <= Кирка.ступеньКирки() : true;
      }
   }

   public static int весИнструмента(net.minecraft.world.item.ItemStack s) {
      if (s.is(net.minecraft.tags.ItemTags.SHOVELS)) {
         int с = ступень(s);
         return (с > 0 && с <= OpenSkills.инструменты() ? 10000 : 1000) + ранг(s, 29);
      } else {
         int ячейка = своя(s);
         return ячейка != 27 && ячейка != 28 && ячейка != 30 ? 0 : вес(ячейка, s);
      }
   }

   private static int[] места(int своя) {
      if (своя == 35) {
         return БЛОКИ;
      } else {
         int запас = запасная(своя);
         return запас >= 0 ? new int[]{своя, запас} : new int[]{своя};
      }
   }

   public static boolean годится(int место, net.minecraft.world.item.ItemStack s) {
      if (место >= ДОПОЛНИТЕЛЬНЫЕ) {
         return OpenSkills.открыт("borya", "мешок");
      }
      if (место >= 27 && !s.isEmpty()) {
         int чья = своя(s);
         if (место != 35 && место != 36) {
            int род = главная(место);
            return чья == (род >= 0 ? род : место);
         } else {
            return чья == 35;
         }
      } else {
         return true;
      }
   }

   public boolean canPlaceItem(int место, net.minecraft.world.item.ItemStack s) {
      return годится(место, s);
   }

   public void setItem(int место, net.minecraft.world.item.ItemStack s) {
      if (место >= 0 && место < 44 && !годится(место, s)) {
         this.getItems().set(место, net.minecraft.world.item.ItemStack.EMPTY);
         net.minecraft.world.item.ItemStack некуда = this.разложить(s);
         if (!некуда.isEmpty()) {
            this.getItems().set(место, некуда);
         }

         this.setChanged();
      } else {
         super.setItem(место, s);
      }
   }

   public net.minecraft.world.item.ItemStack addItem(net.minecraft.world.item.ItemStack stack) {
      if (stack.isEmpty()) {
         return net.minecraft.world.item.ItemStack.EMPTY;
      } else {
         net.minecraft.world.item.ItemStack остаток = this.разложить(stack.copy());
         this.setChanged();
         return остаток;
      }
   }

   public boolean canAddItem(net.minecraft.world.item.ItemStack s) {
      for (int i = 0; i < (OpenSkills.открыт("borya", "мешок") ? ВСЕГО : ДОПОЛНИТЕЛЬНЫЕ); i++) {
         net.minecraft.world.item.ItemStack там = this.getItem(i);
         if (там.isEmpty() ? годится(i, s) : net.minecraft.world.item.ItemStack.isSameItemSameComponents(там, s) && там.getCount() < там.getMaxStackSize()) {
            return true;
         }
      }

      return false;
   }

   private net.minecraft.world.item.ItemStack разложить(net.minecraft.world.item.ItemStack s) {
      int чья = своя(s);
      if (чья >= 0) {
         s = this.в(места(чья), s);
      }

      s = this.в(ОБЫЧНЫЕ, s);
      return OpenSkills.открыт("borya", "мешок") ? this.в(ДОП_МЕСТА, s) : s;
   }

   private net.minecraft.world.item.ItemStack в(int[] места, net.minecraft.world.item.ItemStack s) {
      for (int i : места) {
         if (s.isEmpty()) {
            return net.minecraft.world.item.ItemStack.EMPTY;
         }

         net.minecraft.world.item.ItemStack там = (net.minecraft.world.item.ItemStack)this.getItems().get(i);
         if (!там.isEmpty() && net.minecraft.world.item.ItemStack.isSameItemSameComponents(там, s)) {
            int влезет = Math.min(там.getMaxStackSize(), this.getMaxStackSize()) - там.getCount();
            if (влезет > 0) {
               int n = Math.min(влезет, s.getCount());
               там.grow(n);
               s.shrink(n);
            }
         }
      }

      for (int i : места) {
         if (s.isEmpty()) {
            return net.minecraft.world.item.ItemStack.EMPTY;
         }

         if (((net.minecraft.world.item.ItemStack)this.getItems().get(i)).isEmpty()) {
            int max = Math.min(s.getMaxStackSize(), this.getMaxStackSize());
            if (s.getCount() <= max) {
               this.getItems().set(i, s);
               return net.minecraft.world.item.ItemStack.EMPTY;
            }

            this.getItems().set(i, s.split(max));
         }
      }

      return s.isEmpty() ? net.minecraft.world.item.ItemStack.EMPTY : s;
   }

   public boolean прибрать() {
      return this.прибрать(Set.of());
   }

   public boolean прибрать(Set<Integer> вРуках) {
      boolean было = false;

      for (int i = 27; i < 44; i++) {
         net.minecraft.world.item.ItemStack s = (net.minecraft.world.item.ItemStack)this.getItems().get(i);
         if (!s.isEmpty() && !годится(i, s)) {
            this.getItems().set(i, net.minecraft.world.item.ItemStack.EMPTY);
            net.minecraft.world.item.ItemStack некуда = this.в(ОБЫЧНЫЕ, s);
            if (!некуда.isEmpty()) {
               this.getItems().set(i, некуда);
            }

            было = true;
         }
      }

      for (int к = 0; к < ОДНОЙ_ВЕЩИ.length; к++) {
         int ячейка = ОДНОЙ_ВЕЩИ[к];
         int запас = ЗАПАСНЫЕ[к];
         if (вРуках.contains(ячейка)) {
            net.minecraft.world.item.ItemStack там = (net.minecraft.world.item.ItemStack)this.getItems().get(ячейка);
            if (!там.isEmpty()) {
               this.getItems().set(ячейка, net.minecraft.world.item.ItemStack.EMPTY);
               net.minecraft.world.item.ItemStack некуда = ((net.minecraft.world.item.ItemStack)this.getItems().get(запас)).isEmpty() ? this.в(new int[]{запас}, там) : там;
               if (!некуда.isEmpty()) {
                  некуда = this.в(ОБЫЧНЫЕ, некуда);
               }

               if (некуда.isEmpty()) {
                  было = true;
               } else {
                  this.getItems().set(ячейка, некуда);
               }
            }

            было |= this.лучшееВ(запас, ячейка, ОБЫЧНЫЕ);
         } else {
            было |= this.лучшееВ(ячейка, ячейка, new int[]{запас});
            было |= this.лучшееВ(ячейка, ячейка, ОБЫЧНЫЕ);
            было |= this.лучшееВ(запас, ячейка, ОБЫЧНЫЕ);
         }
      }

      for (int ix = 0; ix < 27; ix++) {
         net.minecraft.world.item.ItemStack s = (net.minecraft.world.item.ItemStack)this.getItems().get(ix);
         if (своя(s) == 33) {
            int было_ = s.getCount();
            net.minecraft.world.item.ItemStack ост = this.в(new int[]{33}, s);
            this.getItems().set(ix, ост);
            было |= ост.getCount() != было_ || ост.isEmpty();
         }
      }

      было |= this.добратьБлоки();
      if (было) {
         this.setChanged();
      }

      return было;
   }

   private boolean лучшееВ(int куда, int род, int[] откуда) {
      int лучшее = -1;
      int лучшийВес = вес(род, (net.minecraft.world.item.ItemStack)this.getItems().get(куда));

      for (int i : откуда) {
         if (i != куда) {
            net.minecraft.world.item.ItemStack s = (net.minecraft.world.item.ItemStack)this.getItems().get(i);
            if (своя(s) == род) {
               int в = вес(род, s);
               if (в > лучшийВес) {
                  лучшее = i;
                  лучшийВес = в;
               }
            }
         }
      }

      if (лучшее < 0) {
         return false;
      } else {
         net.minecraft.world.item.ItemStack было = (net.minecraft.world.item.ItemStack)this.getItems().get(куда);
         this.getItems().set(куда, (net.minecraft.world.item.ItemStack)this.getItems().get(лучшее));
         this.getItems().set(лучшее, было);
         return true;
      }
   }

   public boolean дополнитьБлоки() {
      if (((net.minecraft.world.item.ItemStack)this.getItems().get(35)).isEmpty() && ((net.minecraft.world.item.ItemStack)this.getItems().get(36)).isEmpty()) {
         boolean переложил = false;

         for (int i = 0; i < 27; i++) {
            net.minecraft.world.item.ItemStack s = (net.minecraft.world.item.ItemStack)this.getItems().get(i);
            if (блок(s)) {
               int было = s.getCount();
               net.minecraft.world.item.ItemStack ост = this.в(БЛОКИ, s);
               this.getItems().set(i, ост);
               переложил |= ост.isEmpty() || ост.getCount() != было;
            }
         }

         if (переложил) {
            this.setChanged();
         }

         return переложил;
      } else {
         return false;
      }
   }

   public boolean добратьБлоки() {
      boolean переложил = false;

      for (net.minecraft.world.item.Item что : new net.minecraft.world.item.Item[]{net.minecraft.world.item.Items.DIRT, net.minecraft.world.item.Items.COBBLESTONE}) {
         for (int я : БЛОКИ) {
            if (((net.minecraft.world.item.ItemStack)this.getItems().get(я)).isEmpty()) {
               for (int i = 0; i < 27; i++) {
                  net.minecraft.world.item.ItemStack s = (net.minecraft.world.item.ItemStack)this.getItems().get(i);
                  if (s.is(что)) {
                     this.getItems().set(я, s);
                     this.getItems().set(i, net.minecraft.world.item.ItemStack.EMPTY);
                     переложил = true;
                     break;
                  }
               }
            }
         }
      }

      for (int яx : БЛОКИ) {
         net.minecraft.world.item.ItemStack там = (net.minecraft.world.item.ItemStack)this.getItems().get(яx);
         if (блок(там)) {
            for (int ix = 0; ix < 27 && там.getCount() < там.getMaxStackSize(); ix++) {
               net.minecraft.world.item.ItemStack s = (net.minecraft.world.item.ItemStack)this.getItems().get(ix);
               if (!s.isEmpty() && net.minecraft.world.item.ItemStack.isSameItemSameComponents(там, s)) {
                  int n = Math.min(там.getMaxStackSize() - там.getCount(), s.getCount());
                  там.grow(n);
                  s.shrink(n);
                  if (s.isEmpty()) {
                     this.getItems().set(ix, net.minecraft.world.item.ItemStack.EMPTY);
                  }

                  переложил = true;
               }
            }
         }
      }

      if (переложил) {
         this.setChanged();
      }

      return переложил;
   }

   public int блоковВЯчейке() {
      int n = 0;

      for (int я : БЛОКИ) {
         net.minecraft.world.item.ItemStack s = (net.minecraft.world.item.ItemStack)this.getItems().get(я);
         if (блок(s)) {
            n += s.getCount();
         }
      }

      return n;
   }

   public int блоковВМешке() {
      int n = 0;

      for (int i = 0; i < 27; i++) {
         net.minecraft.world.item.ItemStack s = (net.minecraft.world.item.ItemStack)this.getItems().get(i);
         if (блок(s)) {
            n += s.getCount();
         }
      }

      return n;
   }

   static int вес(int ячейка, net.minecraft.world.item.ItemStack s) {
      if (s.isEmpty() || своя(s) != ячейка) {
         return 0;
      } else if (ячейка == 31) {
         int с = Снаряжение.ступеньМеча(s);
         boolean умеет = с > 0 && (Снаряжение.умеетНаСтенде >= с || OpenSkills.открыт("fight", "м" + с));
         return (умеет ? 1000 : 100) + Math.round(Снаряжение.силаМеча(s) * 10.0F);
      } else if (ячейка == 32) {
         return 100 + Чары.уровень(s, net.minecraft.world.item.enchantment.Enchantments.POWER);
      } else if (ячейка == 34) {
         return 100 + Math.max(0, s.getMaxDamage() - s.getDamageValue()) / 1000;
      } else {
         int с = ступень(s);
         if (ячейка == 27) {
            if (Кирка.какВИгре()) {
               if (!поСилам(s)) {
                  return 10 + с;
               }

               if (КиркаХозяйки.она(s)) {
                  return 100000;
               }
            }

            return с < 3 ? 100 + с : 1000 + быстрота(s, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
         } else {
            boolean умеет = с > 0 && с <= OpenSkills.инструменты();
            if (ячейка == 28) {
               return (умеет ? 10000 : 1000) + Axes.ранг(s);
            } else {
               return ячейка != 29 && ячейка != 30 ? (умеет ? 100 : 10) + с : (умеет ? 10000 : 1000) + ранг(s, ячейка);
            }
         }
      }
   }

   static int ранг(net.minecraft.world.item.ItemStack s, int ячейка) {
      net.minecraft.world.level.block.state.BlockState по = (ячейка == 29 ? net.minecraft.world.level.block.Blocks.DIRT : net.minecraft.world.level.block.Blocks.HAY_BLOCK).defaultBlockState();
      boolean золотая = (net.donila.friend.port.ToolKinds.material(s) != net.donila.friend.port.ToolKinds.Material.NONE) && net.donila.friend.port.ToolKinds.material(s) == net.donila.friend.port.ToolKinds.Material.GOLD;
      return (золотая ? 1 : 500) + быстрота(s, по);
   }

   static int быстрота(net.minecraft.world.item.ItemStack s, net.minecraft.world.level.block.state.BlockState по) {
      double скорость = s.getDestroySpeed(по);
      if (скорость > 1.0) {
         скорость += Чары.эффективность(s);
      }

      return (int)Math.min(499L, Math.round(скорость * 10.0));
   }

   static int ступень(net.minecraft.world.item.ItemStack s) {
      return net.donila.friend.port.ToolKinds.material(s).tier();
   }

   static {
      int i = 0;

      while (i < 27) {
         ОБЫЧНЫЕ[i] = i++;
      }
   }
}
