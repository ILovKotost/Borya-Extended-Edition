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
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2586;
import net.minecraft.class_2595;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_3218;
import net.minecraft.class_3419;
import net.minecraft.class_3489;
import net.minecraft.class_3955;
import net.minecraft.class_3956;
import net.minecraft.class_4076;
import net.minecraft.class_5712;
import net.minecraft.class_9694;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_5712.class_7397;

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
         class_1799 s = new class_1799(в.предмет(с));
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

   public static boolean годна(ДеревянныеВещи.Вещь в, class_1799 s) {
      if (в.этоОна(s) && !КиркаХозяйки.спрятана(s)) {
         return в == ДеревянныеВещи.Вещь.МЕЧ ? Снаряжение.умеетМечом(s) : МешокБори.поСилам(s);
      } else {
         return false;
      }
   }

   public static List<class_1799> мои(BoryaEntity who, ДеревянныеВещи.Вещь в) {
      List<class_1799> мои = new ArrayList<>();

      for (class_1799 s : new class_1799[]{who.method_6047(), who.method_6079()}) {
         if (годна(в, s)) {
            мои.add(s);
         }
      }

      class_1263 мешок = who.bag();

      for (int i = 0; i < мешок.method_5439(); i++) {
         class_1799 sx = мешок.method_5438(i);
         if (годна(в, sx)) {
            мои.add(sx);
         }
      }

      return мои;
   }

   static int вес(ДеревянныеВещи.Вещь в, class_1799 s) {
      return в == ДеревянныеВещи.Вещь.МЕЧ ? Снаряжение.ступеньМеча(s) : МешокБори.весИнструмента(s);
   }

   public static boolean хужеДеревянной(ДеревянныеВещи.Вещь в, List<class_1799> мои) {
      return хуже(в, мои, ДеревянныеВещи.Ступень.ДЕРЕВО);
   }

   public static boolean хуже(ДеревянныеВещи.Вещь в, List<class_1799> мои, ДеревянныеВещи.Ступень с) {
      class_1799 новая = new class_1799(в.предмет(с));
      if (в == ДеревянныеВещи.Вещь.МЕЧ) {
         int лучший = мои.stream().mapToInt(Снаряжение::ступеньМеча).max().orElse(Integer.MIN_VALUE);
         return лучший < Снаряжение.ступеньМеча(новая);
      } else {
         int лучшая = мои.stream().mapToInt(s -> вес(в, s)).max().orElse(Integer.MIN_VALUE);
         return лучшая < вес(в, новая);
      }
   }

   public static boolean почтиСломана(class_1799 s) {
      return s.method_7963() && s.method_7936() - s.method_7919() < 10;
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
         List<class_1799> мои = мои(who, в);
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

   public static boolean камень(class_1799 s) {
      return s.method_31573(class_3489.field_23802);
   }

   public static int камняУНего(BoryaEntity who) {
      class_1799 рука = who.method_6047();
      return Box.count(who.bag(), ДеревянныеВещи::камень) + (камень(рука) ? рука.method_7947() : 0);
   }

   public static int камняВСундуках(BoryaEntity who, class_3218 мир) {
      int всего = 0;

      for (class_2338 p : сундукиДома(who, мир)) {
         class_1263 ящик = Box.at(мир, p);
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

   public static boolean добудетСам(BoryaEntity who, class_3218 мир, ДеревянныеВещи.Ступень с) {
      return с != ДеревянныеВещи.Ступень.КАМЕНЬ || Кирка.ступеньКирки() >= 1 && !who.запасДерева().камняНет(мир);
   }

   public static ДеревянныеВещи.Заказ сейчас(BoryaEntity who, class_3218 мир, ДеревянныеВещи.Заказ цель, int камняЕсть) {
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

   public static List<ДеревянныеВещи.Заказ> сделаетИз(BoryaEntity who, class_3218 мир, List<ДеревянныеВещи.Заказ> нужны, int камняЕсть) {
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

   public static ДеревянныеВещи.Заказ топорСейчас(BoryaEntity who, class_3218 мир) {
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

   public static List<ДеревянныеВещи.Заказ> наДерево(BoryaEntity who, class_3218 мир) {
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
         class_1263 мешок = who.bag();
         int осталось = сколько;

         for (int i = 0; i < мешок.method_5439() && осталось > 0; i++) {
            class_1799 s = мешок.method_5438(i);
            if (камень(s)) {
               int взял = Math.min(осталось, s.method_7947());
               s.method_7934(взял);
               осталось -= взял;
               if (s.method_7960()) {
                  мешок.method_5447(i, class_1799.field_8037);
               }
            }
         }

         мешок.method_5431();
         class_1799 рука = who.method_6047();
         if (осталось > 0 && камень(рука)) {
            рука.method_7934(Math.min(осталось, рука.method_7947()));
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

   public static boolean собратьНабор(BoryaEntity who, class_3218 мир) {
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

   public static boolean бревно(class_1799 s) {
      return s.method_31573(class_3489.field_15539);
   }

   public static boolean доска(class_1799 s) {
      return s.method_31573(class_3489.field_15537);
   }

   public static boolean палка(class_1799 s) {
      return s.method_31574(class_1802.field_8600);
   }

   public static boolean дерево(class_1799 s) {
      return бревно(s) || доска(s) || палка(s);
   }

   public static boolean своёДерево(class_1799 s) {
      return дерево(s) || s.method_31574(class_1802.field_8465);
   }

   public static ДеревянныеВещи.Дерево вЯщике(class_1263 ящик) {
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

   public static ДеревянныеВещи.Дерево своё(BoryaEntity who, class_3218 мир, int неЕго) {
      ДеревянныеВещи.Дерево мешок = вМешке(who);
      ДеревянныеВещи.Дерево есть = new ДеревянныеВещи.Дерево(Math.max(0, мешок.брёвен() - неЕго), мешок.досок(), мешок.палок());
      return who.дом().дом() == null ? есть : есть.плюс(вСундуках(who, мир));
   }

   public static boolean верстакЕсть(BoryaEntity who, class_3218 мир) {
      HomeMemory.Дом дом = who.дом().дом();
      class_2338 где = дом == null ? who.method_24515() : class_2338.method_49637(дом.x(), дом.низ(), дом.z());
      return верстакРядом(мир, где) != null || верстакВМешке(who);
   }

   public static int брёвенСебе(BoryaEntity who, class_3218 мир, List<ДеревянныеВещи.Заказ> нужны, int неЕго) {
      ДеревянныеВещи.Дерево есть = своё(who, мир, неЕго);
      int нет = досокНа(нужны, !верстакЕсть(who, мир), есть.палок()) + досокНаНабор(who) + 32 - есть.вДосках();
      return нет <= 0 ? 0 : (нет + 4 - 1) / 4;
   }

   public static List<class_2338> сундукиДома(BoryaEntity who, class_3218 мир) {
      HomeMemory.Дом дом = who.дом().дом();
      List<class_2338> сундуки = new ArrayList<>();
      if (дом == null) {
         return сундуки;
      } else {
         int cx = (int)Math.floor(дом.x());
         int cz = (int)Math.floor(дом.z());

         for (int кx = class_4076.method_18675(cx - 24); кx <= class_4076.method_18675(cx + 24); кx++) {
            for (int кz = class_4076.method_18675(cz - 24); кz <= class_4076.method_18675(cz + 24); кz++) {
               class_2818 кусок = мир.method_14178().method_21730(кx, кz);
               if (кусок != null) {
                  for (class_2586 be : кусок.method_12214().values()) {
                     class_2338 p = be.method_11016();
                     if (be instanceof class_2595
                        && Math.abs(p.method_10263() - cx) <= 24
                        && Math.abs(p.method_10260() - cz) <= 24
                        && p.method_10264() >= дом.низ() - 1
                        && p.method_10264() <= дом.верх() + 1
                        && BoryaBed.вДоме(дом, p)
                        && !Box.trapped(мир, p)) {
                        сундуки.add(p.method_10062());
                     }
                  }
               }
            }
         }

         сундуки.sort(Comparator.comparingDouble(px -> px.method_19770(who.method_73189())));
         return сундуки;
      }
   }

   public static ДеревянныеВещи.Дерево вСундуках(BoryaEntity who, class_3218 мир) {
      ДеревянныеВещи.Дерево всего = new ДеревянныеВещи.Дерево(0, 0, 0);

      for (class_2338 p : сундукиДома(who, мир)) {
         class_1263 ящик = Box.at(мир, p);
         if (ящик != null) {
            всего = всего.плюс(вЯщике(ящик));
         }
      }

      return всего;
   }

   public static class_2338 сундукС(BoryaEntity who, class_3218 мир, Predicate<class_1799> что) {
      for (class_2338 p : сундукиДома(who, мир)) {
         class_1263 ящик = Box.at(мир, p);
         if (ящик != null && Box.has(ящик, что)) {
            return p;
         }
      }

      return null;
   }

   public static class_2338 сундукКуда(BoryaEntity who, class_3218 мир, Predicate<class_1799> что) {
      class_1263 мешок = who.bag();

      for (class_2338 p : сундукиДома(who, мир)) {
         class_1263 ящик = Box.at(мир, p);
         if (ящик != null) {
            for (int i = 0; i < мешок.method_5439(); i++) {
               class_1799 s = мешок.method_5438(i);
               if (что.test(s) && влезет(ящик, s)) {
                  return p;
               }
            }
         }
      }

      return null;
   }

   private static boolean влезет(class_1263 ящик, class_1799 s) {
      for (int i = 0; i < ящик.method_5439(); i++) {
         class_1799 там = ящик.method_5438(i);
         if (там.method_7960() && ящик.method_5437(i, s) || class_1799.method_31577(там, s) && там.method_7947() < там.method_7914()) {
            return true;
         }
      }

      return false;
   }

   public static class_1799 готоваяВ(class_1263 ящик, ДеревянныеВещи.Вещь в, List<class_1799> мои, ДеревянныеВещи.Ступень нужна) {
      class_1799 лучшая = готоваяВ(ящик, в, мои);
      if (нужна != null && !лучшая.method_7960()) {
         return хуже(в, List.of(лучшая), нужна) ? class_1799.field_8037 : лучшая;
      } else {
         return лучшая;
      }
   }

   public static class_1799 готоваяВ(class_1263 ящик, ДеревянныеВещи.Вещь в, List<class_1799> мои) {
      int лучшаяМоя = мои.stream().filter(sx -> !почтиСломана(sx)).mapToInt(sx -> вес(в, sx)).max().orElse(Integer.MIN_VALUE);
      class_1799 лучшая = class_1799.field_8037;

      for (int i = 0; i < ящик.method_5439(); i++) {
         class_1799 s = ящик.method_5438(i);
         if (годна(в, s) && !почтиСломана(s) && вес(в, s) > лучшаяМоя && (лучшая.method_7960() || вес(в, s) > вес(в, лучшая))) {
            лучшая = s;
         }
      }

      return лучшая;
   }

   public static class_2338 верстакРядом(class_3218 мир, class_2338 где) {
      class_2338 лучший = null;
      double ближе = 1024.0;
      int даль = 32;

      for (int кx = class_4076.method_18675(где.method_10263() - даль); кx <= class_4076.method_18675(где.method_10263() + даль); кx++) {
         for (int кz = class_4076.method_18675(где.method_10260() - даль); кz <= class_4076.method_18675(где.method_10260() + даль); кz++) {
            class_2818 кусок = мир.method_14178().method_21730(кx, кz);
            if (кусок != null) {
               class_2826[] части = кусок.method_12006();

               for (int ч = 0; ч < части.length; ч++) {
                  class_2826 часть = части[ч];
                  int низЧасти = class_4076.method_18688(кусок.method_32891() + ч);
                  if (часть != null
                     && !часть.method_38292()
                     && Math.abs(низЧасти + 8 - где.method_10264()) <= 24
                     && часть.method_19523(s -> s.method_27852(class_2246.field_9980))) {
                     for (int x = 0; x < 16; x++) {
                        for (int y = 0; y < 16; y++) {
                           for (int z = 0; z < 16; z++) {
                              if (часть.method_12254(x, y, z).method_27852(class_2246.field_9980)) {
                                 class_2338 p = new class_2338(class_4076.method_18688(кx) + x, низЧасти + y, class_4076.method_18688(кz) + z);
                                 double д = p.method_10262(где);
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
      return Box.has(who.bag(), s -> s.method_31574(class_1802.field_8465));
   }

   public static class_2338 гдеПоставить(class_3218 мир, BoryaEntity who, class_2338 около) {
      class_2338 лучшее = null;
      double лучше = Double.MAX_VALUE;

      for (int dy = -1; dy <= 1; dy++) {
         for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
               class_2338 p = около.method_10069(dx, dy, dz);
               double д = Math.abs(Math.hypot(dx, dz) - 1.5) + Math.abs(dy) * 0.7;
               if (!(д >= лучше) && можноПоставить(мир, who, p)) {
                  лучше = д;
                  лучшее = p.method_10062();
               }
            }
         }
      }

      return лучшее;
   }

   public static boolean можноПоставить(class_3218 мир, BoryaEntity who, class_2338 p) {
      class_2680 там = мир.method_8320(p);
      if (там.method_45474()
         && там.method_26227().method_15769()
         && мир.method_8320(p.method_10074()).method_26206(мир, p.method_10074(), class_2350.field_11036)) {
         class_238 клетка = new class_238(p);
         if (who.method_5829().method_994(клетка)) {
            return false;
         } else {
            for (class_1657 игрок : мир.method_18456()) {
               if (игрок.method_5829().method_994(клетка)) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public static class_2338 гдеВстать(class_3218 мир, BoryaEntity who, class_2338 верстак) {
      class_2338 лучшее = null;
      double лучше = Double.MAX_VALUE;

      for (class_2350 сторона : class_2353.field_11062) {
         for (int dy = -1; dy <= 1; dy++) {
            class_2338 p = верстак.method_10093(сторона).method_10086(dy);
            if (мир.method_8320(p).method_26220(мир, p).method_1110()
               && мир.method_8320(p.method_10084()).method_26220(мир, p.method_10084()).method_1110()
               && мир.method_8320(p).method_26227().method_15769()
               && мир.method_8320(p.method_10074()).method_26206(мир, p.method_10074(), class_2350.field_11036)) {
               double д = p.method_19770(who.method_73189());
               if (д < лучше) {
                  лучше = д;
                  лучшее = p.method_10062();
               }
            }
         }
      }

      return лучшее != null ? лучшее : верстак;
   }

   public static boolean поставитьВерстак(BoryaEntity who, class_3218 мир, class_2338 где) {
      if (можноПоставить(мир, who, где) && !Toss.take(who.bag(), new class_1799(class_1802.field_8465), 1).method_7960()) {
         if (!мир.method_8320(где).method_26215()) {
            мир.method_8651(где, false, who);
         }

         class_2680 s = class_2246.field_9980.method_9564();
         мир.method_8652(где, s, 3);
         мир.method_8396(null, где, s.method_26231().method_10598(), class_3419.field_15245, 1.0F, 0.8F);
         мир.method_43276(class_5712.field_28164, где, class_7397.method_43286(who, s));
         who.method_6104(class_1268.field_5808);
         return true;
      } else {
         return false;
      }
   }

   public static boolean забратьВерстак(BoryaEntity who, class_3218 мир, class_2338 где) {
      if (где != null && мир.method_8320(где).method_27852(class_2246.field_9980)) {
         who.method_6104(class_1268.field_5808);
         мир.method_8651(где, false, who);
         class_1799 остаток = who.stow(new class_1799(class_1802.field_8465));
         if (!остаток.method_7960()) {
            if (who.method_73183() instanceof net.minecraft.class_3218 dropWorld) who.method_5775(dropWorld, остаток);
         }

         return true;
      } else {
         return false;
      }
   }

   static class_1799 доскиИз(class_3218 мир, class_1799 бревно) {
      class_9694 вход = class_9694.method_59986(1, 1, List.of(бревно.method_46651(1)));
      return мир.method_64577()
         .method_8132(class_3956.field_17545, вход, мир)
         .map(р -> ((class_3955)р.comp_1933()).method_8116(вход, мир.method_30349()))
         .filter(ДеревянныеВещи::доска)
         .orElse(class_1799.field_8037);
   }

   static int вДоски(BoryaEntity who, class_3218 мир, int надо) {
      class_1263 мешок = who.bag();
      int ушло = 0;

      for (int i = 0; i < мешок.method_5439() && Box.count(мешок, ДеревянныеВещи::доска) < надо; i++) {
         for (class_1799 s = мешок.method_5438(i); бревно(s) && Box.count(мешок, ДеревянныеВещи::доска) < надо; ушло++) {
            class_1799 доски = доскиИз(мир, s);
            if (!доски.method_7960()) {
               s.method_7934(1);
               if (s.method_7960()) {
                  мешок.method_5447(i, class_1799.field_8037);
               }

               мешок.method_5431();
               class_1799 остаток = who.stow(доски);
               if (!остаток.method_7960()) {
                  if (who.method_73183() instanceof net.minecraft.class_3218 dropWorld) who.method_5775(dropWorld, остаток);
               }
               continue;
            }
         }
      }

      return ушло;
   }

   static boolean вынуть(BoryaEntity who, Predicate<class_1799> что, int сколько) {
      class_1263 мешок = who.bag();
      if (Box.count(мешок, что) < сколько) {
         return false;
      } else {
         int осталось = сколько;

         for (int i = 0; i < мешок.method_5439() && осталось > 0; i++) {
            class_1799 s = мешок.method_5438(i);
            if (что.test(s)) {
               int взял = Math.min(осталось, s.method_7947());
               s.method_7934(взял);
               осталось -= взял;
               if (s.method_7960()) {
                  мешок.method_5447(i, class_1799.field_8037);
               }
            }
         }

         мешок.method_5431();
         return true;
      }
   }

   static boolean вПалки(BoryaEntity who, class_3218 мир, int надо, int досокОставить) {
      while (Box.count(who.bag(), ДеревянныеВещи::палка) < надо) {
         вДоски(who, мир, досокОставить + 2);
         if (!вынуть(who, ДеревянныеВещи::доска, 2)) {
            return false;
         }

         class_1799 остаток = who.stow(new class_1799(class_1802.field_8600, 4));
         if (!остаток.method_7960()) {
            if (who.method_73183() instanceof net.minecraft.class_3218 dropWorld) who.method_5775(dropWorld, остаток);
         }
      }

      return true;
   }

   public static class_1799 сделать(BoryaEntity who, class_3218 мир, ДеревянныеВещи.Заказ з) {
      ДеревянныеВещи.Вещь в = з.вещь();
      if (!хватит(вМешке(who), List.of(з), false) || камняУНего(who) < з.камня()) {
         return class_1799.field_8037;
      } else if (!вПалки(who, мир, з.палок(), з.досок())) {
         return class_1799.field_8037;
      } else if (з.ступень() == ДеревянныеВещи.Ступень.ЖЕЛЕЗО) {
         if (ЖелезныеВещи.слитковУНего(who) < з.железа() || !вынуть(who, ДеревянныеВещи::палка, з.палок())) {
            return class_1799.field_8037;
         } else if (!ЖелезныеВещи.вынутьСлитки(who, з.железа())) {
            who.stow(new class_1799(class_1802.field_8600, з.палок()));
            return class_1799.field_8037;
         } else {
            return new class_1799(в.железная);
         }
      } else if (з.ступень() != ДеревянныеВещи.Ступень.КАМЕНЬ) {
         вДоски(who, мир, в.досок);
         if (!вынуть(who, ДеревянныеВещи::палка, в.палок)) {
            return class_1799.field_8037;
         } else if (!вынуть(who, ДеревянныеВещи::доска, в.досок)) {
            who.stow(new class_1799(class_1802.field_8600, в.палок));
            return class_1799.field_8037;
         } else {
            return new class_1799(в.деревянная);
         }
      } else if (!вынуть(who, ДеревянныеВещи::палка, з.палок())) {
         return class_1799.field_8037;
      } else if (!вынутьКамень(who, з.камня())) {
         who.stow(new class_1799(class_1802.field_8600, з.палок()));
         return class_1799.field_8037;
      } else {
         return new class_1799(в.каменная);
      }
   }

   public static boolean сделатьВерстак(BoryaEntity who, class_3218 мир) {
      вДоски(who, мир, 4);
      if (!вынуть(who, ДеревянныеВещи::доска, 4)) {
         return false;
      } else {
         class_1799 остаток = who.stow(new class_1799(class_1802.field_8465));
         if (!остаток.method_7960()) {
            if (who.method_73183() instanceof net.minecraft.class_3218 dropWorld) who.method_5775(dropWorld, остаток);
         }

         return true;
      }
   }

   public static int брёвенВМешке(BoryaEntity who) {
      return Box.count(who.bag(), ДеревянныеВещи::бревно);
   }

   public static class_1657 тыРядом(BoryaEntity who) {
      class_1657 ты = who.method_73183().method_18460(who, 16.0);
      return ты != null && !ты.method_7325() && ты.method_5805() ? ты : null;
   }

   public static enum Вещь {
      МЕЧ(class_1802.field_8091, class_1802.field_8528, class_1802.field_8371, 31, 2, 1, "деревянный меч", "каменный меч", "железный меч", "делает меч"),
      КИРКА(
         class_1802.field_8647, class_1802.field_8387, class_1802.field_8403, 27, 3, 2, "деревянная кирка", "каменная кирка", "железная кирка", "делает кирку"
      ),
      ТОПОР(
         class_1802.field_8406, class_1802.field_8062, class_1802.field_8475, 28, 3, 2, "деревянный топор", "каменный топор", "железный топор", "делает топор"
      ),
      ЛОПАТА(
         class_1802.field_8876,
         class_1802.field_8776,
         class_1802.field_8699,
         29,
         1,
         2,
         "деревянная лопата",
         "каменная лопата",
         "железная лопата",
         "делает лопату"
      ),
      МОТЫГА(
         class_1802.field_8167,
         class_1802.field_8431,
         class_1802.field_8609,
         30,
         2,
         2,
         "деревянная мотыга",
         "каменная мотыга",
         "железная мотыга",
         "делает мотыгу"
      );

      public final class_1792 деревянная;
      public final class_1792 каменная;
      public final class_1792 железная;
      public final int ячейка;
      public final int досок;
      public final int палок;
      public final String имя;
      public final String имяКаменной;
      public final String имяЖелезной;
      public final String дело;

      private Вещь(
         class_1792 деревянная,
         class_1792 каменная,
         class_1792 железная,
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

      public class_1792 предмет(ДеревянныеВещи.Ступень с) {
         return с == ДеревянныеВещи.Ступень.ЖЕЛЕЗО ? this.железная : (с == ДеревянныеВещи.Ступень.КАМЕНЬ ? this.каменная : this.деревянная);
      }

      public String имя(ДеревянныеВещи.Ступень с) {
         return с == ДеревянныеВещи.Ступень.ЖЕЛЕЗО ? this.имяЖелезной : (с == ДеревянныеВещи.Ступень.КАМЕНЬ ? this.имяКаменной : this.имя);
      }

      public int камня() {
         return this.досок;
      }

      public boolean этоОна(class_1799 s) {
         if (s.method_7960()) {
            return false;
         } else {
            return switch (this) {
               case МЕЧ -> s.method_31573(net.minecraft.class_3489.field_42611);
               case КИРКА -> s.method_31573(class_3489.field_42614);
               case ТОПОР -> s.method_31573(class_3489.field_42612);
               case ЛОПАТА -> s.method_31573(class_3489.field_42615);
               case МОТЫГА -> s.method_31573(class_3489.field_42613);
            };
         }
      }

      public int бит() {
         return 1 << this.ordinal();
      }

      public static ДеревянныеВещи.Вещь из(class_1799 s) {
         for (ДеревянныеВещи.Вещь в : values()) {
            if (s.method_31574(в.деревянная) || s.method_31574(в.каменная)) {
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
      public class_1792 предмет() {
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
      class_1792 предмет();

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
