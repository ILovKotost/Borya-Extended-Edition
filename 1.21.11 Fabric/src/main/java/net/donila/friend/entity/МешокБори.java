package net.donila.friend.entity;

import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.item.Чары;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Снаряжение;
import net.donila.friend.wood.Axes;
import net.minecraft.class_1277;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1893;
import net.minecraft.class_2246;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3489;

public final class МешокБори extends class_1277 {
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

   public static class_2960 контур(int место) {
      if (главная(место) >= 0) {
         return контур(главная(место));
      } else {
         return switch (место) {
            case 27 -> class_2960.method_60656("container/slot/pickaxe");
            case 28 -> class_2960.method_60656("container/slot/axe");
            case 29 -> class_2960.method_60656("container/slot/shovel");
            case 30 -> class_2960.method_60656("container/slot/hoe");
            case 31 -> class_2960.method_60656("container/slot/sword");
            case 32 -> McFriend.id("container/slot/empty_slot_bow");
            case 33 -> McFriend.id("container/slot/empty_slot_arrows");
            case 34 -> class_2960.method_60656("container/slot/shield");
            case 35, 36 -> McFriend.id("container/slot/empty_slot_blocks");
            default -> null;
         };
      }
   }

   public static int своя(class_1799 s) {
      if (s.method_7960()) {
         return -1;
      } else if (s.method_31573(class_3489.field_42614)) {
         return 27;
      } else if (s.method_31573(class_3489.field_42612)) {
         return 28;
      } else if (s.method_31573(class_3489.field_42615)) {
         return лопатаНеПоСилам(s) ? -1 : 29;
      } else if (s.method_31573(class_3489.field_42613)) {
         return 30;
      } else if (s.method_31573(class_3489.field_42611)) {
         return 31;
      } else if (s.method_31574(class_1802.field_8102)) {
         return 32;
      } else if (s.method_31573(class_3489.field_18317)) {
         return 33;
      } else if (s.method_31574(class_1802.field_8255)) {
         return 34;
      } else {
         return блок(s) ? 35 : -1;
      }
   }

   public static boolean блок(class_1799 s) {
      return s.method_31574(class_1802.field_20412) || s.method_31574(class_1802.field_8831);
   }

   public static boolean лопатаНеПоСилам(class_1799 s) {
      return s.method_31573(class_3489.field_42615) && !поСилам(s);
   }

   public static boolean поСилам(class_1799 s) {
      if (s.method_31573(class_3489.field_42612) || s.method_31573(class_3489.field_42615) || s.method_31573(class_3489.field_42613)) {
         return ступень(s) <= OpenSkills.инструменты();
      } else {
         return s.method_31573(class_3489.field_42614) ? ступень(s) <= Кирка.ступеньКирки() : true;
      }
   }

   public static int весИнструмента(class_1799 s) {
      if (s.method_31573(class_3489.field_42615)) {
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

   public static boolean годится(int место, class_1799 s) {
      if (место >= ДОПОЛНИТЕЛЬНЫЕ) {
         return OpenSkills.открыт("borya", "мешок");
      }
      if (место >= 27 && !s.method_7960()) {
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

   public boolean method_5437(int место, class_1799 s) {
      return годится(место, s);
   }

   public void method_5447(int место, class_1799 s) {
      if (место >= 0 && место < 44 && !годится(место, s)) {
         this.method_54454().set(место, class_1799.field_8037);
         class_1799 некуда = this.разложить(s);
         if (!некуда.method_7960()) {
            this.method_54454().set(место, некуда);
         }

         this.method_5431();
      } else {
         super.method_5447(место, s);
      }
   }

   public class_1799 method_5491(class_1799 stack) {
      if (stack.method_7960()) {
         return class_1799.field_8037;
      } else {
         class_1799 остаток = this.разложить(stack.method_7972());
         this.method_5431();
         return остаток;
      }
   }

   public boolean method_27070(class_1799 s) {
      for (int i = 0; i < (OpenSkills.открыт("borya", "мешок") ? ВСЕГО : ДОПОЛНИТЕЛЬНЫЕ); i++) {
         class_1799 там = this.method_5438(i);
         if (там.method_7960() ? годится(i, s) : class_1799.method_31577(там, s) && там.method_7947() < там.method_7914()) {
            return true;
         }
      }

      return false;
   }

   private class_1799 разложить(class_1799 s) {
      int чья = своя(s);
      if (чья >= 0) {
         s = this.в(места(чья), s);
      }

      s = this.в(ОБЫЧНЫЕ, s);
      return OpenSkills.открыт("borya", "мешок") ? this.в(ДОП_МЕСТА, s) : s;
   }

   private class_1799 в(int[] места, class_1799 s) {
      for (int i : места) {
         if (s.method_7960()) {
            return class_1799.field_8037;
         }

         class_1799 там = (class_1799)this.method_54454().get(i);
         if (!там.method_7960() && class_1799.method_31577(там, s)) {
            int влезет = Math.min(там.method_7914(), this.method_5444()) - там.method_7947();
            if (влезет > 0) {
               int n = Math.min(влезет, s.method_7947());
               там.method_7933(n);
               s.method_7934(n);
            }
         }
      }

      for (int i : места) {
         if (s.method_7960()) {
            return class_1799.field_8037;
         }

         if (((class_1799)this.method_54454().get(i)).method_7960()) {
            int max = Math.min(s.method_7914(), this.method_5444());
            if (s.method_7947() <= max) {
               this.method_54454().set(i, s);
               return class_1799.field_8037;
            }

            this.method_54454().set(i, s.method_7971(max));
         }
      }

      return s.method_7960() ? class_1799.field_8037 : s;
   }

   public boolean прибрать() {
      return this.прибрать(Set.of());
   }

   public boolean прибрать(Set<Integer> вРуках) {
      boolean было = false;

      for (int i = 27; i < 44; i++) {
         class_1799 s = (class_1799)this.method_54454().get(i);
         if (!s.method_7960() && !годится(i, s)) {
            this.method_54454().set(i, class_1799.field_8037);
            class_1799 некуда = this.в(ОБЫЧНЫЕ, s);
            if (!некуда.method_7960()) {
               this.method_54454().set(i, некуда);
            }

            было = true;
         }
      }

      for (int к = 0; к < ОДНОЙ_ВЕЩИ.length; к++) {
         int ячейка = ОДНОЙ_ВЕЩИ[к];
         int запас = ЗАПАСНЫЕ[к];
         if (вРуках.contains(ячейка)) {
            class_1799 там = (class_1799)this.method_54454().get(ячейка);
            if (!там.method_7960()) {
               this.method_54454().set(ячейка, class_1799.field_8037);
               class_1799 некуда = ((class_1799)this.method_54454().get(запас)).method_7960() ? this.в(new int[]{запас}, там) : там;
               if (!некуда.method_7960()) {
                  некуда = this.в(ОБЫЧНЫЕ, некуда);
               }

               if (некуда.method_7960()) {
                  было = true;
               } else {
                  this.method_54454().set(ячейка, некуда);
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
         class_1799 s = (class_1799)this.method_54454().get(ix);
         if (своя(s) == 33) {
            int было_ = s.method_7947();
            class_1799 ост = this.в(new int[]{33}, s);
            this.method_54454().set(ix, ост);
            было |= ост.method_7947() != было_ || ост.method_7960();
         }
      }

      было |= this.добратьБлоки();
      if (было) {
         this.method_5431();
      }

      return было;
   }

   private boolean лучшееВ(int куда, int род, int[] откуда) {
      int лучшее = -1;
      int лучшийВес = вес(род, (class_1799)this.method_54454().get(куда));

      for (int i : откуда) {
         if (i != куда) {
            class_1799 s = (class_1799)this.method_54454().get(i);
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
         class_1799 было = (class_1799)this.method_54454().get(куда);
         this.method_54454().set(куда, (class_1799)this.method_54454().get(лучшее));
         this.method_54454().set(лучшее, было);
         return true;
      }
   }

   public boolean дополнитьБлоки() {
      if (((class_1799)this.method_54454().get(35)).method_7960() && ((class_1799)this.method_54454().get(36)).method_7960()) {
         boolean переложил = false;

         for (int i = 0; i < 27; i++) {
            class_1799 s = (class_1799)this.method_54454().get(i);
            if (блок(s)) {
               int было = s.method_7947();
               class_1799 ост = this.в(БЛОКИ, s);
               this.method_54454().set(i, ост);
               переложил |= ост.method_7960() || ост.method_7947() != было;
            }
         }

         if (переложил) {
            this.method_5431();
         }

         return переложил;
      } else {
         return false;
      }
   }

   public boolean добратьБлоки() {
      boolean переложил = false;

      for (class_1792 что : new class_1792[]{class_1802.field_8831, class_1802.field_20412}) {
         for (int я : БЛОКИ) {
            if (((class_1799)this.method_54454().get(я)).method_7960()) {
               for (int i = 0; i < 27; i++) {
                  class_1799 s = (class_1799)this.method_54454().get(i);
                  if (s.method_31574(что)) {
                     this.method_54454().set(я, s);
                     this.method_54454().set(i, class_1799.field_8037);
                     переложил = true;
                     break;
                  }
               }
            }
         }
      }

      for (int яx : БЛОКИ) {
         class_1799 там = (class_1799)this.method_54454().get(яx);
         if (блок(там)) {
            for (int ix = 0; ix < 27 && там.method_7947() < там.method_7914(); ix++) {
               class_1799 s = (class_1799)this.method_54454().get(ix);
               if (!s.method_7960() && class_1799.method_31577(там, s)) {
                  int n = Math.min(там.method_7914() - там.method_7947(), s.method_7947());
                  там.method_7933(n);
                  s.method_7934(n);
                  if (s.method_7960()) {
                     this.method_54454().set(ix, class_1799.field_8037);
                  }

                  переложил = true;
               }
            }
         }
      }

      if (переложил) {
         this.method_5431();
      }

      return переложил;
   }

   public int блоковВЯчейке() {
      int n = 0;

      for (int я : БЛОКИ) {
         class_1799 s = (class_1799)this.method_54454().get(я);
         if (блок(s)) {
            n += s.method_7947();
         }
      }

      return n;
   }

   public int блоковВМешке() {
      int n = 0;

      for (int i = 0; i < 27; i++) {
         class_1799 s = (class_1799)this.method_54454().get(i);
         if (блок(s)) {
            n += s.method_7947();
         }
      }

      return n;
   }

   static int вес(int ячейка, class_1799 s) {
      if (s.method_7960() || своя(s) != ячейка) {
         return 0;
      } else if (ячейка == 31) {
         int с = Снаряжение.ступеньМеча(s);
         boolean умеет = с > 0 && (Снаряжение.умеетНаСтенде >= с || OpenSkills.открыт("fight", "м" + с));
         return (умеет ? 1000 : 100) + Math.round(Снаряжение.силаМеча(s) * 10.0F);
      } else if (ячейка == 32) {
         return 100 + Чары.уровень(s, class_1893.field_9103);
      } else if (ячейка == 34) {
         return 100 + Math.max(0, s.method_7936() - s.method_7919()) / 1000;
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

            return с < 3 ? 100 + с : 1000 + быстрота(s, class_2246.field_10340.method_9564());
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

   static int ранг(class_1799 s, int ячейка) {
      class_2680 по = (ячейка == 29 ? class_2246.field_10566 : class_2246.field_10359).method_9564();
      boolean золотая = (net.donila.friend.port.ToolKinds.material(s) != net.donila.friend.port.ToolKinds.Material.NONE) && net.donila.friend.port.ToolKinds.material(s) == net.donila.friend.port.ToolKinds.Material.GOLD;
      return (золотая ? 1 : 500) + быстрота(s, по);
   }

   static int быстрота(class_1799 s, class_2680 по) {
      double скорость = s.method_7924(по);
      if (скорость > 1.0) {
         скорость += Чары.эффективность(s);
      }

      return (int)Math.min(499L, Math.round(скорость * 10.0));
   }

   static int ступень(class_1799 s) {
      return net.donila.friend.port.ToolKinds.material(s).tier();
   }

   static {
      int i = 0;

      while (i < 27) {
         ОБЫЧНЫЕ[i] = i++;
      }
   }
}
