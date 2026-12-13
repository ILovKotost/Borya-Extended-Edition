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
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.HolderLookup.Provider;

public final class Инструменты {
   public static final long ПЕРЕРЫВ = 1200L;
   static final int ВМЕСТЕ = 30;
   static final int СОБРАТЬ = 12;
   static final int ЖДЁТ_РУКИ = 60;
   static final double ПОЧТИ = 0.1;
   static final double ЗЛЫЕ_БЛИЖЕ = 16.0;
   private final List<Инструменты.Подарок> ждут = new ArrayList<>();
   private final List<net.minecraft.world.item.ItemStack> некуда = new ArrayList<>();
   private final List<net.minecraft.world.item.ItemStack> послеЗагрузки = new ArrayList<>();
   private net.minecraft.nbt.ListTag сырые;
   private final Map<Инструменты.Род, Long> фразаВ = new EnumMap<>(Инструменты.Род.class);
   private net.minecraft.core.HolderLookup.Provider реестры;
   static final int ЗАНЯТ_НЕДАВНО = 200;
   private long занятВ = -4611686018427387904L;
   public static volatile String последняяПодсказка;

   public static Инструменты.Род род(net.minecraft.world.item.ItemStack s) {
      if (s.isEmpty()) {
         return null;
      } else if (s.is(net.minecraft.tags.ItemTags.PICKAXES)) {
         return Инструменты.Род.КИРКА;
      } else if (s.is(net.minecraft.tags.ItemTags.AXES)) {
         return Инструменты.Род.ТОПОР;
      } else if (s.is(net.minecraft.tags.ItemTags.SHOVELS)) {
         return Инструменты.Род.ЛОПАТА;
      } else if (s.is(net.minecraft.tags.ItemTags.HOES)) {
         return Инструменты.Род.МОТЫГА;
      } else {
         return s.is(net.minecraft.world.item.Items.FISHING_ROD) ? Инструменты.Род.УДОЧКА : null;
      }
   }

   public static boolean судить(BoryaEntity who, net.minecraft.world.item.ItemStack s) {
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
         && (!(who.tasks().current() instanceof Pickup) || who.level().getGameTime() - this.занятВ > 200L);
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
         this.занятВ = who.level().getGameTime();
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
         long сейчас = who.level().getGameTime();
         this.ждут.add(new Инструменты.Подарок(взято.what().copyWithCount(1), род, взято.from(), сейчас - взято.возраст(), сейчас, false));
         McFriend.LOGGER.info("Боря: инструмент {} от тебя — поднял", взято.what().getItem());
      }
   }

   public void тик(BoryaEntity who) {
      this.реестры = who.registryAccess();
      if (this.сырые != null) {
         for (int i = 0; i < this.сырые.size(); i++) {
            net.donila.friend.port.LegacyStacks.decode(this.реестры, this.сырые.getCompoundOrEmpty(i)).ifPresent(this.послеЗагрузки::add);
         }

         this.сырые = null;
      }

      if (!this.послеЗагрузки.isEmpty()) {
         net.minecraft.world.entity.player.Player ты = who.level().getNearestPlayer(who, 32.0);

         for (net.minecraft.world.item.ItemStack s : this.послеЗагрузки) {
            Toss.подНоги(who, s, ты != null ? ты.position() : who.position());
         }

         McFriend.LOGGER.info("Боря: инструменты — вышел из игры, не кинув {} шт., кинул сейчас", this.послеЗагрузки.size());
         this.послеЗагрузки.clear();
      }

      this.делоЗапомнить(who);
      if (who.tickCount % 10 == 5) {
         this.некудаИскать(who);
      }

      if (!this.ждут.isEmpty() && !(who.tasks().current() instanceof Инструмент)) {
         long сейчас = who.level().getGameTime();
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
         long сейчас = who.level().getGameTime();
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
         long сейчас = who.level().getGameTime();
         double рука = Settings.get().pickupReach();

         for (net.minecraft.world.entity.item.ItemEntity e : who.level()
            .getEntitiesOfClass(
               net.minecraft.world.entity.item.ItemEntity.class,
               who.getBoundingBox().inflate(рука, 0.5, рука),
               в -> в.isAlive()
                  && Drops.ОТЛЕЖАВШЕЕСЯ.test(в)
                  && Drops.notFrom(who).test(в)
                  && в.getOwner() instanceof net.minecraft.world.entity.player.Player
                  && род(в.getItem()) != null
                  && !who.цветокМусор(в)
            )) {
            net.minecraft.world.item.ItemStack лежит = e.getItem();
            Инструменты.Род род = род(лежит);
            boolean влезет = !(who.bag() instanceof net.minecraft.world.SimpleContainer мешок && !мешок.canAddItem(лежит));
            if (!влезет && !this.наПерерыве(род, сейчас) && e.getOwner() instanceof net.minecraft.world.entity.player.Player от) {
               net.minecraft.world.item.ItemStack взял = лежит.copy();
               who.take(e, взял.getCount());
               e.discard();
               this.некуда.add(взял);
               this.ждут.add(new Инструменты.Подарок(взял, род, от, сейчас - e.getAge(), сейчас, true));
               McFriend.LOGGER.info("Боря: инструмент {} от тебя — класть некуда, мешок полон: подержу и верну", взял.getItem());
            }
         }
      }
   }

   private static List<net.minecraft.world.item.ItemStack> есть(BoryaEntity who, Инструменты.Род род) {
      List<net.minecraft.world.item.ItemStack> все = new ArrayList<>();
      if (род(who.getMainHandItem()) == род) {
         все.add(who.getMainHandItem());
      }

      for (int i = 0; i < who.bag().getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack s = who.bag().getItem(i);
         if (род(s) == род) {
            все.add(s);
         }
      }

      return все;
   }

   private static int вес(net.minecraft.world.item.ItemStack s) {
      return МешокБори.весИнструмента(s);
   }

   static boolean почти(net.minecraft.world.item.ItemStack s) {
      return s.isDamageableItem() && s.getMaxDamage() > 0 && s.getMaxDamage() - s.getDamageValue() < 0.1 * s.getMaxDamage();
   }

   Инструменты.Выбор выбрать(BoryaEntity who, Инструменты.Режим режим) {
      if (this.ждут.isEmpty()) {
         return null;
      } else {
         long сейчас = who.level().getGameTime();
         List<Инструменты.Подарок> пачка = this.пачка();
         Map<Инструменты.Род, List<net.minecraft.world.item.ItemStack>> было = new EnumMap<>(Инструменты.Род.class);
         Map<Инструменты.Подарок, net.minecraft.world.item.ItemStack> чьё = new IdentityHashMap<>();
         Set<net.minecraft.world.item.ItemStack> поднято = Collections.newSetFromMap(new IdentityHashMap<>());

         for (Инструменты.Подарок п : пачка) {
            if (п.некуда()) {
               for (net.minecraft.world.item.ItemStack s : this.некуда) {
                  if (s == п.что()) {
                     чьё.put(п, s);
                  }
               }
            } else {
               for (net.minecraft.world.item.ItemStack sx : было.computeIfAbsent(п.род(), р -> есть(who, р))) {
                  if (!поднято.contains(sx) && net.minecraft.world.item.ItemStack.isSameItemSameComponents(sx, п.что())) {
                     поднято.add(sx);
                     чьё.put(п, sx);
                     break;
                  }
               }
            }
         }

         for (List<net.minecraft.world.item.ItemStack> все : было.values()) {
            все.removeIf(поднято::contains);
         }

         Map<Инструменты.Подарок, Инструменты.Итог> итоги = new IdentityHashMap<>();
         List<Инструменты.Возврат> обратно = new ArrayList<>();
         List<net.minecraft.world.item.ItemStack> неПоСилам = new ArrayList<>();
         StringBuilder словами = new StringBuilder();

         for (Инструменты.Подарок пx : пачка) {
            net.minecraft.world.item.ItemStack sxx = чьё.get(пx);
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
                  List<net.minecraft.world.item.ItemStack> свои = было.get(пx.род());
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
               словами.append(sxx.getItem()).append(' ').append(итог).append(this.наПерерыве(пx.род(), сейчас) ? " (перерыв)" : "").append("; ");
            }
         }

         net.minecraft.world.entity.player.Player от = пачка.get(0).от();
         if (режим == Инструменты.Режим.МОЛЧА) {
            обратно.removeIf(вx -> !вx.некуда());
            неПоСилам.clear();
            return new Инструменты.Выбор(null, Set.of(), net.minecraft.world.item.ItemStack.EMPTY, false, false, обратно, пачка, Set.of(), от, неПоСилам, словами.toString());
         } else {
            List<Инструменты.Подарок> громкие = new ArrayList<>();

            for (Инструменты.Подарок пxx : пачка) {
               if (итоги.containsKey(пxx) && !this.наПерерыве(пxx.род(), сейчас)) {
                  громкие.add(пxx);
               }
            }

            if (громкие.isEmpty()) {
               return new Инструменты.Выбор(null, Set.of(), net.minecraft.world.item.ItemStack.EMPTY, false, false, обратно, пачка, Set.of(), от, неПоСилам, словами.toString());
            } else {
               Set<Инструменты.Род> роды = new LinkedHashSet<>();
               boolean оставил = false;

               for (Инструменты.Подарок пxxx : громкие) {
                  роды.add(пxxx.род());
                  оставил |= итоги.get(пxxx).оставил();
               }

               Инструменты.Подарок г = громкие.get(0);
               net.minecraft.world.item.ItemStack его = чьё.get(г);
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

   private static net.minecraft.resources.Identifier вид(Инструменты.Род род, Инструменты.Итог итог) {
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

   private static Set<String> метки(Инструменты.Род род, Инструменты.Итог итог, net.minecraft.world.item.ItemStack что) {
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
      long сейчас = who.level().getGameTime();
      this.ждут.removeAll(выбор.пачка());

      for (Инструменты.Род р : выбор.роды()) {
         this.фразаВ.put(р, сейчас);
      }

      if (выбор.вид() == null && режим != Инструменты.Режим.МОЛЧА) {
         who.eyes().выходка(9, 1.5F);
      }

      for (net.minecraft.world.item.ItemStack s : выбор.неПоСилам()) {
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
         выбор.от().sendSystemMessage(net.minecraft.network.chat.Component.translatable(ключ).withStyle(net.minecraft.ChatFormatting.GRAY));
      }

      McFriend.LOGGER
         .info(
            "Боря: инструменты, {} — {}фраза {}, обратно {} шт.",
            new Object[]{режим, выбор.словами(), выбор.вид() == null ? "молча" : выбор.вид().getPath(), выбор.обратно().size()}
         );
   }

   void кинуть(BoryaEntity who, Инструменты.Выбор выбор) {
      for (Инструменты.Возврат в : выбор.обратно()) {
         this.кинуть(who, в, выбор.от());
      }
   }

   private void кинуть(BoryaEntity who, Инструменты.Возврат в, net.minecraft.world.entity.player.Player от) {
      net.minecraft.world.item.ItemStack s = в.что();
      net.minecraft.world.phys.Vec3 куда = от != null ? от.position() : who.position();
      if (в.некуда()) {
         if (this.некуда.removeIf(x -> x == s)) {
            Toss.подНоги(who, s, куда);
         }
      } else {
         net.minecraft.world.item.ItemStack взял = this.вынуть(who, s, true);
         if (взял.isEmpty()) {
            взял = this.вынуть(who, s, false);
         }

         if (!взял.isEmpty()) {
            Toss.подНоги(who, взял, куда);
         }
      }
   }

   private net.minecraft.world.item.ItemStack вынуть(BoryaEntity who, net.minecraft.world.item.ItemStack s, boolean та) {
      net.minecraft.world.item.ItemStack вРуке = who.getMainHandItem();
      if (та ? вРуке != s : !net.minecraft.world.item.ItemStack.isSameItemSameComponents(вРуке, s)) {
         for (int i = 0; i < who.bag().getContainerSize(); i++) {
            net.minecraft.world.item.ItemStack там = who.bag().getItem(i);
            if (!там.isEmpty() && (та ? там == s : net.minecraft.world.item.ItemStack.isSameItemSameComponents(там, s))) {
               who.bag().setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
               return там;
            }
         }

         return net.minecraft.world.item.ItemStack.EMPTY;
      } else {
         who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
         return вРуке;
      }
   }

   public void сохранить(net.minecraft.nbt.CompoundTag тег) {
      net.minecraft.nbt.CompoundTag и = new net.minecraft.nbt.CompoundTag();
      net.minecraft.nbt.CompoundTag когда = new net.minecraft.nbt.CompoundTag();

      for (Entry<Инструменты.Род, Long> одно : this.фразаВ.entrySet()) {
         когда.putLong(одно.getKey().имя, одно.getValue());
      }

      и.put("Фраза", когда);
      net.minecraft.nbt.ListTag вещи = this.сырые != null ? this.сырые.copy() : new net.minecraft.nbt.ListTag();
      if (this.реестры != null) {
         for (net.minecraft.world.item.ItemStack s : this.некуда) {
            if (!s.isEmpty()) {
               вещи.add(net.donila.friend.port.LegacyStacks.encode(s, this.реестры, new net.minecraft.nbt.CompoundTag()));
            }
         }

         for (net.minecraft.world.item.ItemStack sx : this.послеЗагрузки) {
            if (!sx.isEmpty()) {
               вещи.add(net.donila.friend.port.LegacyStacks.encode(sx, this.реестры, new net.minecraft.nbt.CompoundTag()));
            }
         }
      }

      if (!вещи.isEmpty()) {
         и.put("Некуда", вещи);
      }

      тег.put("Инструменты", и);
   }

   public void прочитать(net.minecraft.nbt.CompoundTag тег) {
      net.minecraft.nbt.CompoundTag и = тег.getCompoundOrEmpty("Инструменты");
      net.minecraft.nbt.CompoundTag когда = и.getCompoundOrEmpty("Фраза");
      this.фразаВ.clear();

      for (Инструменты.Род р : Инструменты.Род.values()) {
         if (когда.contains(р.имя)) {
            this.фразаВ.put(р, когда.getLong(р.имя).orElse(0L));
         }
      }

      this.ждут.clear();
      this.некуда.clear();
      this.послеЗагрузки.clear();
      this.сырые = и.contains("Некуда") ? и.getListOrEmpty("Некуда").copy() : null;
   }

   record Возврат(net.minecraft.world.item.ItemStack что, boolean некуда) {
   }

   record Выбор(
      net.minecraft.resources.Identifier вид,
      Set<String> метки,
      net.minecraft.world.item.ItemStack вРуке,
      boolean смотретьНаВещь,
      boolean держи,
      List<Инструменты.Возврат> обратно,
      List<Инструменты.Подарок> пачка,
      Set<Инструменты.Род> роды,
      net.minecraft.world.entity.player.Player от,
      List<net.minecraft.world.item.ItemStack> неПоСилам,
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

   record Подарок(net.minecraft.world.item.ItemStack что, Инструменты.Род род, net.minecraft.world.entity.player.Player от, long брошен, long взял, boolean некуда) {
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
