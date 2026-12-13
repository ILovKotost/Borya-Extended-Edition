package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.mind.Settings;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.wood.Request;
import net.minecraft.class_124;
import net.minecraft.class_1268;
import net.minecraft.class_1277;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3489;
import net.minecraft.class_7225.class_7874;

public final class Инструменты {
   public static final long ПЕРЕРЫВ = 1200L;
   static final int ВМЕСТЕ = 30;
   static final int СОБРАТЬ = 12;
   static final int ЖДЁТ_РУКИ = 60;
   static final double ПОЧТИ = 0.1;
   static final double ЗЛЫЕ_БЛИЖЕ = 16.0;
   private final List<Инструменты.Подарок> ждут = new ArrayList<>();
   private final List<class_1799> некуда = new ArrayList<>();
   private final List<class_1799> послеЗагрузки = new ArrayList<>();
   private class_2499 сырые;
   private final Map<Инструменты.Род, Long> фразаВ = new EnumMap<>(Инструменты.Род.class);
   private class_7874 реестры;
   static final int ЗАНЯТ_НЕДАВНО = 200;
   private long занятВ = -4611686018427387904L;
   public static volatile String последняяПодсказка;

   public static Инструменты.Род род(class_1799 s) {
      if (s.method_7960()) {
         return null;
      } else if (s.method_31573(class_3489.field_42614)) {
         return Инструменты.Род.КИРКА;
      } else if (s.method_31573(class_3489.field_42612)) {
         return Инструменты.Род.ТОПОР;
      } else if (s.method_31573(class_3489.field_42615)) {
         return Инструменты.Род.ЛОПАТА;
      } else if (s.method_31573(class_3489.field_42613)) {
         return Инструменты.Род.МОТЫГА;
      } else {
         return s.method_31574(class_1802.field_8378) ? Инструменты.Род.УДОЧКА : null;
      }
   }

   public static boolean судить(BoryaEntity who, class_1799 s) {
      Инструменты.Род р = род(s);
      return р != null && (р != Инструменты.Род.ТОПОР || !ждётТопор(who));
   }

   static boolean ждётТопор(BoryaEntity who) {
      Request р = who.дрова();
      return р != null && р.шаг == Request.Шаг.ТОПОР && "топор".equals(р.вопрос);
   }

   static boolean молча(BoryaEntity who) {
      return Цветы.беда(who) || who.враги().рядом(who, 16.0);
   }

   boolean свободен(BoryaEntity who) {
      return (Цветы.свободен(who) || Follow.самСтоит(who))
         && !(who.tasks().current() instanceof Блоки)
         && (!(who.tasks().current() instanceof Pickup) || who.method_73183().method_75260() - this.занятВ > 200L);
   }

   private void делоЗапомнить(BoryaEntity who) {
      Task дело = who.tasks().current();
      if (дело != null
         && (!Цветы.свободен(who) || дело instanceof Блоки)
         && !(дело instanceof Pickup)
         && !(дело instanceof Инструмент)
         && !(дело instanceof Получил)
         && !(дело instanceof Вернуть)
         && !(дело instanceof ДержитРыбу)
         && !(дело instanceof Follow)
         && !переждать(who)
         && !молча(who)) {
         this.занятВ = who.method_73183().method_75260();
      }
   }

   private static boolean наХоду(BoryaEntity who) {
      return who.tasks().current() instanceof Follow && !Follow.стоитСТобой(who);
   }

   private static boolean переждать(BoryaEntity who) {
      Task дело = who.tasks().current();
      return дело instanceof Grumble || дело instanceof Уступает;
   }

   private boolean наПерерыве(Инструменты.Род род, long сейчас) {
      Long было = this.фразаВ.get(род);
      return было != null && сейчас - было < 1200L;
   }

   public void безПерерыва() {
      this.фразаВ.clear();
   }

   public void подобрал(BoryaEntity who, Drops.Taken взято) {
      Инструменты.Род род = род(взято.what());
      if (род != null && взято.from() != null && !ждётТопор(who)) {
         long сейчас = who.method_73183().method_75260();
         this.ждут.add(new Инструменты.Подарок(взято.what().method_46651(1), род, взято.from(), сейчас - взято.возраст(), сейчас, false));
         McFriend.LOGGER.info("Боря: инструмент {} от тебя — поднял", взято.what().method_7909());
      }
   }

   public void тик(BoryaEntity who) {
      this.реестры = who.method_56673();
      if (this.сырые != null) {
         for (int i = 0; i < this.сырые.size(); i++) {
            net.donila.friend.port.LegacyStacks.decode(this.реестры, this.сырые.method_68582(i)).ifPresent(this.послеЗагрузки::add);
         }

         this.сырые = null;
      }

      if (!this.послеЗагрузки.isEmpty()) {
         class_1657 ты = who.method_73183().method_18460(who, 32.0);

         for (class_1799 s : this.послеЗагрузки) {
            Toss.подНоги(who, s, ты != null ? ты.method_73189() : who.method_73189());
         }

         McFriend.LOGGER.info("Боря: инструменты — вышел из игры, не кинув {} шт., кинул сейчас", this.послеЗагрузки.size());
         this.послеЗагрузки.clear();
      }

      this.делоЗапомнить(who);
      if (who.field_6012 % 10 == 5) {
         this.некудаИскать(who);
      }

      if (!this.ждут.isEmpty() && !(who.tasks().current() instanceof Инструмент)) {
         long сейчас = who.method_73183().method_75260();
         Инструменты.Подарок первый = this.ждут.get(0);
         if (молча(who)) {
            this.безРуки(who, Инструменты.Режим.МОЛЧА);
         } else if (this.всеНаПерерыве(сейчас)) {
            this.безРуки(who, Инструменты.Режим.БЕЗ_РУКИ);
         } else if (!this.свободен(who) && !переждать(who)) {
            if (сейчас - первый.взял() >= 12L) {
               this.безРуки(who, наХоду(who) ? Инструменты.Режим.НА_ХОДУ : Инструменты.Режим.ЗАНЯТ);
            }
         } else {
            if (сейчас - первый.взял() > 60L) {
               this.безРуки(who, Инструменты.Режим.БЕЗ_РУКИ);
            }
         }
      }
   }

   boolean ждётРуку(BoryaEntity who) {
      if (!this.ждут.isEmpty() && !молча(who) && !ждётТопор(who)) {
         long сейчас = who.method_73183().method_75260();
         return сейчас - this.ждут.get(0).взял() <= 60L && !this.всеНаПерерыве(сейчас);
      } else {
         return false;
      }
   }

   private boolean всеНаПерерыве(long сейчас) {
      for (Инструменты.Подарок п : this.пачка()) {
         if (!this.наПерерыве(п.род(), сейчас)) {
            return false;
         }
      }

      return true;
   }

   private List<Инструменты.Подарок> пачка() {
      Инструменты.Подарок первый = this.ждут.get(0);
      List<Инструменты.Подарок> пачка = new ArrayList<>();

      for (Инструменты.Подарок п : this.ждут) {
         if (Math.abs(п.брошен() - первый.брошен()) <= 30L) {
            пачка.add(п);
         }
      }

      return пачка;
   }

   void безРуки(BoryaEntity who, Инструменты.Режим режим) {
      Инструменты.Выбор выбор = this.выбрать(who, режим);
      if (выбор == null) {
         this.ждут.clear();
      } else {
         this.принять(who, выбор, режим);
         this.кинуть(who, выбор);
         if (выбор.вид() != null) {
            who.ответить(выбор.вид(), выбор.от(), выбор.метки());
         }
      }
   }

   private void некудаИскать(BoryaEntity who) {
      if (!ждётТопор(who) && !молча(who)) {
         long сейчас = who.method_73183().method_75260();
         double рука = Settings.get().pickupReach();

         for (class_1542 e : who.method_73183()
            .method_8390(
               class_1542.class,
               who.method_5829().method_1009(рука, 0.5, рука),
               в -> в.method_5805()
                  && Drops.ОТЛЕЖАВШЕЕСЯ.test(в)
                  && Drops.notFrom(who).test(в)
                  && в.method_24921() instanceof class_1657
                  && род(в.method_6983()) != null
                  && !who.цветокМусор(в)
            )) {
            class_1799 лежит = e.method_6983();
            Инструменты.Род род = род(лежит);
            boolean влезет = !(who.bag() instanceof class_1277 мешок && !мешок.method_27070(лежит));
            if (!влезет && !this.наПерерыве(род, сейчас) && e.method_24921() instanceof class_1657 от) {
               class_1799 взял = лежит.method_7972();
               who.method_6103(e, взял.method_7947());
               e.method_31472();
               this.некуда.add(взял);
               this.ждут.add(new Инструменты.Подарок(взял, род, от, сейчас - e.method_6985(), сейчас, true));
               McFriend.LOGGER.info("Боря: инструмент {} от тебя — класть некуда, мешок полон: подержу и верну", взял.method_7909());
            }
         }
      }
   }

   private static List<class_1799> есть(BoryaEntity who, Инструменты.Род род) {
      List<class_1799> все = new ArrayList<>();
      if (род(who.method_6047()) == род) {
         все.add(who.method_6047());
      }

      for (int i = 0; i < who.bag().method_5439(); i++) {
         class_1799 s = who.bag().method_5438(i);
         if (род(s) == род) {
            все.add(s);
         }
      }

      return все;
   }

   private static int вес(class_1799 s) {
      return МешокБори.весИнструмента(s);
   }

   static boolean почти(class_1799 s) {
      return s.method_7963() && s.method_7936() > 0 && s.method_7936() - s.method_7919() < 0.1 * s.method_7936();
   }

   Инструменты.Выбор выбрать(BoryaEntity who, Инструменты.Режим режим) {
      if (this.ждут.isEmpty()) {
         return null;
      } else {
         long сейчас = who.method_73183().method_75260();
         List<Инструменты.Подарок> пачка = this.пачка();
         Map<Инструменты.Род, List<class_1799>> было = new EnumMap<>(Инструменты.Род.class);
         Map<Инструменты.Подарок, class_1799> чьё = new IdentityHashMap<>();
         Set<class_1799> поднято = Collections.newSetFromMap(new IdentityHashMap<>());

         for (Инструменты.Подарок п : пачка) {
            if (п.некуда()) {
               for (class_1799 s : this.некуда) {
                  if (s == п.что()) {
                     чьё.put(п, s);
                  }
               }
            } else {
               for (class_1799 sx : было.computeIfAbsent(п.род(), р -> есть(who, р))) {
                  if (!поднято.contains(sx) && class_1799.method_31577(sx, п.что())) {
                     поднято.add(sx);
                     чьё.put(п, sx);
                     break;
                  }
               }
            }
         }

         for (List<class_1799> все : было.values()) {
            все.removeIf(поднято::contains);
         }

         Map<Инструменты.Подарок, Инструменты.Итог> итоги = new IdentityHashMap<>();
         List<Инструменты.Возврат> обратно = new ArrayList<>();
         List<class_1799> неПоСилам = new ArrayList<>();
         StringBuilder словами = new StringBuilder();

         for (Инструменты.Подарок пx : пачка) {
            class_1799 sxx = чьё.get(пx);
            if (sxx != null) {
               Инструменты.Итог итог;
               if (пx.род() == Инструменты.Род.УДОЧКА && !пx.некуда()) {
                  итог = Инструменты.Итог.УДОЧКА;
               } else if (!МешокБори.поСилам(sxx)) {
                  итог = Инструменты.Итог.НЕ_ПО_СИЛАМ;
                  неПоСилам.add(sxx);
               } else if (пx.некуда()) {
                  итог = Инструменты.Итог.НЕКУДА;
               } else {
                  List<class_1799> свои = было.get(пx.род());
                  свои.sort(Comparator.comparingInt(Инструменты::вес).reversed());
                  int n = свои.size();
                  int в = вес(sxx);
                  if (n == 0) {
                     итог = Инструменты.Итог.СПАСИБО;
                  } else if (в > вес(свои.get(0))) {
                     итог = Инструменты.Итог.ЛУЧШЕ_В_ДЕЛЕ;
                  } else if (n == 1) {
                     итог = Инструменты.Итог.ЗАПАС;
                  } else if (в > вес(свои.get(1))) {
                     итог = Инструменты.Итог.ЛУЧШЕ_ЗАПАСНОГО;
                  } else {
                     итог = Инструменты.Итог.ТРЕТИЙ;
                  }

                  if (итог == Инструменты.Итог.ТРЕТИЙ) {
                     обратно.add(new Инструменты.Возврат(sxx, false));
                  } else {
                     if (n >= 2) {
                        int худший = n - 1;

                        while (худший >= 0 && КиркаХозяйки.она(свои.get(худший))) {
                           худший--;
                        }

                        if (худший >= 0) {
                           обратно.add(new Инструменты.Возврат(свои.remove(худший), false));
                        }
                     }

                     свои.add(sxx);
                  }
               }

               if (итог == Инструменты.Итог.НЕ_ПО_СИЛАМ || итог == Инструменты.Итог.НЕКУДА) {
                  обратно.add(new Инструменты.Возврат(sxx, пx.некуда()));
               }

               итоги.put(пx, итог);
               словами.append(sxx.method_7909()).append(' ').append(итог).append(this.наПерерыве(пx.род(), сейчас) ? " (перерыв)" : "").append("; ");
            }
         }

         class_1657 от = пачка.get(0).от();
         if (режим == Инструменты.Режим.МОЛЧА) {
            обратно.removeIf(вx -> !вx.некуда());
            неПоСилам.clear();
            return new Инструменты.Выбор(null, Set.of(), class_1799.field_8037, false, false, обратно, пачка, Set.of(), от, неПоСилам, словами.toString());
         } else {
            List<Инструменты.Подарок> громкие = new ArrayList<>();

            for (Инструменты.Подарок пxx : пачка) {
               if (итоги.containsKey(пxx) && !this.наПерерыве(пxx.род(), сейчас)) {
                  громкие.add(пxx);
               }
            }

            if (громкие.isEmpty()) {
               return new Инструменты.Выбор(null, Set.of(), class_1799.field_8037, false, false, обратно, пачка, Set.of(), от, неПоСилам, словами.toString());
            } else {
               Set<Инструменты.Род> роды = new LinkedHashSet<>();
               boolean оставил = false;

               for (Инструменты.Подарок пxxx : громкие) {
                  роды.add(пxxx.род());
                  оставил |= итоги.get(пxxx).оставил();
               }

               Инструменты.Подарок г = громкие.get(0);
               class_1799 его = чьё.get(г);
               Инструменты.Итог итогx = итоги.get(г);
               if (громкие.size() >= 2 && оставил) {
                  return new Инструменты.Выбор(
                     режим == Инструменты.Режим.ЗАНЯТ ? Lines.ПОДАРОК_ЗАНЯТ : Lines.ПОДАРОК_МНОГО,
                     Set.of(),
                     его,
                     false,
                     false,
                     обратно,
                     пачка,
                     роды,
                     от,
                     неПоСилам,
                     словами.toString()
                  );
               } else if (режим == Инструменты.Режим.ЗАНЯТ && итогx.оставил()) {
                  return new Инструменты.Выбор(Lines.ПОДАРОК_ЗАНЯТ, Set.of(), его, false, false, обратно, пачка, роды, от, неПоСилам, словами.toString());
               } else if (итогx.оставил() && почти(его)) {
                  return new Инструменты.Выбор(Lines.ПОДАРОК_ПОЧТИ, Set.of(), его, false, false, обратно, пачка, роды, от, неПоСилам, словами.toString());
               } else {
                  boolean наВещь = итогx.держи() && итогx != Инструменты.Итог.ЛУЧШЕ_ЗАПАСНОГО;
                  return new Инструменты.Выбор(
                     вид(г.род(), итогx), метки(г.род(), итогx, его), его, наВещь, итогx.держи(), обратно, пачка, роды, от, неПоСилам, словами.toString()
                  );
               }
            }
         }
      }
   }

   private static class_2960 вид(Инструменты.Род род, Инструменты.Итог итог) {
      return switch (итог) {
         case СПАСИБО -> Lines.подарок(род.имя, "thanks");
         case ЗАПАС -> Lines.подарок(род.имя, "spare");
         case ТРЕТИЙ -> Lines.подарок(род.имя, "third");
         case ЛУЧШЕ_ЗАПАСНОГО -> Lines.подарок(род.имя, "better_spare");
         case ЛУЧШЕ_В_ДЕЛЕ -> Lines.подарок(род.имя, "better_main");
         case НЕ_ПО_СИЛАМ -> род == Инструменты.Род.ЛОПАТА ? Lines.ЛОПАТА_НЕ_УМЕЮ : Lines.подарок(род.имя, "too_good");
         case УДОЧКА -> Lines.ПОДАРОК_УДОЧКА;
         case НЕКУДА -> Lines.ПОДАРОК_НЕКУДА;
      };
   }

   private static Set<String> метки(Инструменты.Род род, Инструменты.Итог итог, class_1799 что) {
      if (итог == Инструменты.Итог.НЕ_ПО_СИЛАМ && (net.donila.friend.port.ToolKinds.material(что) != net.donila.friend.port.ToolKinds.Material.NONE)) {
         boolean он = род == Инструменты.Род.ТОПОР;
         String материал = net.donila.friend.port.ToolKinds.material(что) == net.donila.friend.port.ToolKinds.Material.WOOD
            ? (он ? "деревянный" : "деревянная")
            : (
               net.donila.friend.port.ToolKinds.material(что) == net.donila.friend.port.ToolKinds.Material.STONE
                  ? (он ? "каменный" : "каменная")
                  : (
                     net.donila.friend.port.ToolKinds.material(что) == net.donila.friend.port.ToolKinds.Material.IRON
                        ? (он ? "железный" : "железная")
                        : (
                           net.donila.friend.port.ToolKinds.material(что) == net.donila.friend.port.ToolKinds.Material.GOLD
                              ? (он ? "золотой" : "золотая")
                              : (net.donila.friend.port.ToolKinds.material(что) == net.donila.friend.port.ToolKinds.Material.DIAMOND ? (он ? "алмазный" : "алмазная") : (он ? "незеритовый" : "незеритовая"))
                        )
                  )
            );
         return род == Инструменты.Род.ЛОПАТА ? Set.of("лопата", материал) : Set.of(материал);
      } else {
         return Set.of();
      }
   }

   void принять(BoryaEntity who, Инструменты.Выбор выбор, Инструменты.Режим режим) {
      long сейчас = who.method_73183().method_75260();
      this.ждут.removeAll(выбор.пачка());

      for (Инструменты.Род р : выбор.роды()) {
         this.фразаВ.put(р, сейчас);
      }

      if (выбор.вид() == null && режим != Инструменты.Режим.МОЛЧА) {
         who.eyes().выходка(9, 1.5F);
      }

      for (class_1799 s : выбор.неПоСилам()) {
         Инструменты.Род р = род(s);
         String ключ = р == Инструменты.Род.ЛОПАТА
            ? "mcfriend.gear.no_shovel"
            : (
               р == Инструменты.Род.МОТЫГА
                  ? "mcfriend.gear.no_hoe"
                  : (
                     р == Инструменты.Род.КИРКА
                        ? (
                           !OpenSkills.шахта()
                              ? "mcfriend.gear.no_pickaxe_branch"
                              : (!Кирка.умеет() ? "mcfriend.gear.no_pickaxe_learn" : "mcfriend.gear.no_pickaxe")
                        )
                        : "mcfriend.gear.no_axe"
                  )
            );
         последняяПодсказка = ключ;
         выбор.от().method_7353(class_2561.method_43471(ключ).method_27692(class_124.field_1080), false);
      }

      McFriend.LOGGER
         .info(
            "Боря: инструменты, {} — {}фраза {}, обратно {} шт.",
            new Object[]{режим, выбор.словами(), выбор.вид() == null ? "молча" : выбор.вид().method_12832(), выбор.обратно().size()}
         );
   }

   void кинуть(BoryaEntity who, Инструменты.Выбор выбор) {
      for (Инструменты.Возврат в : выбор.обратно()) {
         this.кинуть(who, в, выбор.от());
      }
   }

   private void кинуть(BoryaEntity who, Инструменты.Возврат в, class_1657 от) {
      class_1799 s = в.что();
      class_243 куда = от != null ? от.method_73189() : who.method_73189();
      if (в.некуда()) {
         if (this.некуда.removeIf(x -> x == s)) {
            Toss.подНоги(who, s, куда);
         }
      } else {
         class_1799 взял = this.вынуть(who, s, true);
         if (взял.method_7960()) {
            взял = this.вынуть(who, s, false);
         }

         if (!взял.method_7960()) {
            Toss.подНоги(who, взял, куда);
         }
      }
   }

   private class_1799 вынуть(BoryaEntity who, class_1799 s, boolean та) {
      class_1799 вРуке = who.method_6047();
      if (та ? вРуке != s : !class_1799.method_31577(вРуке, s)) {
         for (int i = 0; i < who.bag().method_5439(); i++) {
            class_1799 там = who.bag().method_5438(i);
            if (!там.method_7960() && (та ? там == s : class_1799.method_31577(там, s))) {
               who.bag().method_5447(i, class_1799.field_8037);
               return там;
            }
         }

         return class_1799.field_8037;
      } else {
         who.method_6122(class_1268.field_5808, class_1799.field_8037);
         return вРуке;
      }
   }

   public void сохранить(class_2487 тег) {
      class_2487 и = new class_2487();
      class_2487 когда = new class_2487();

      for (Entry<Инструменты.Род, Long> одно : this.фразаВ.entrySet()) {
         когда.method_10544(одно.getKey().имя, одно.getValue());
      }

      и.method_10566("Фраза", когда);
      class_2499 вещи = this.сырые != null ? this.сырые.method_10612() : new class_2499();
      if (this.реестры != null) {
         for (class_1799 s : this.некуда) {
            if (!s.method_7960()) {
               вещи.add(net.donila.friend.port.LegacyStacks.encode(s, this.реестры, new class_2487()));
            }
         }

         for (class_1799 sx : this.послеЗагрузки) {
            if (!sx.method_7960()) {
               вещи.add(net.donila.friend.port.LegacyStacks.encode(sx, this.реестры, new class_2487()));
            }
         }
      }

      if (!вещи.isEmpty()) {
         и.method_10566("Некуда", вещи);
      }

      тег.method_10566("Инструменты", и);
   }

   public void прочитать(class_2487 тег) {
      class_2487 и = тег.method_68568("Инструменты");
      class_2487 когда = и.method_68568("Фраза");
      this.фразаВ.clear();

      for (Инструменты.Род р : Инструменты.Род.values()) {
         if (когда.method_10545(р.имя)) {
            this.фразаВ.put(р, когда.method_10537(р.имя).orElse(0L));
         }
      }

      this.ждут.clear();
      this.некуда.clear();
      this.послеЗагрузки.clear();
      this.сырые = и.method_10545("Некуда") ? и.method_68569("Некуда").method_10612() : null;
   }

   record Возврат(class_1799 что, boolean некуда) {
   }

   record Выбор(
      class_2960 вид,
      Set<String> метки,
      class_1799 вРуке,
      boolean смотретьНаВещь,
      boolean держи,
      List<Инструменты.Возврат> обратно,
      List<Инструменты.Подарок> пачка,
      Set<Инструменты.Род> роды,
      class_1657 от,
      List<class_1799> неПоСилам,
      String словами
   ) {
   }

   static enum Итог {
      СПАСИБО,
      ЗАПАС,
      ТРЕТИЙ,
      ЛУЧШЕ_ЗАПАСНОГО,
      ЛУЧШЕ_В_ДЕЛЕ,
      НЕ_ПО_СИЛАМ,
      УДОЧКА,
      НЕКУДА;

      boolean оставил() {
         return this == СПАСИБО || this == ЗАПАС || this == ЛУЧШЕ_ЗАПАСНОГО || this == ЛУЧШЕ_В_ДЕЛЕ || this == УДОЧКА;
      }

      boolean держи() {
         return this == ТРЕТИЙ || this == ЛУЧШЕ_ЗАПАСНОГО || this == НЕ_ПО_СИЛАМ || this == НЕКУДА;
      }
   }

   record Подарок(class_1799 что, Инструменты.Род род, class_1657 от, long брошен, long взял, boolean некуда) {
   }

   static enum Режим {
      РУКА,
      ЗАНЯТ,
      НА_ХОДУ,
      БЕЗ_РУКИ,
      МОЛЧА;
   }

   public static enum Род {
      КИРКА("pickaxe"),
      ТОПОР("axe"),
      ЛОПАТА("shovel"),
      МОТЫГА("hoe"),
      УДОЧКА("rod");

      final String имя;

      private Род(String имя) {
         this.имя = имя;
      }
   }
}
