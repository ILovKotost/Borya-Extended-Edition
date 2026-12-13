package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1301;
import net.minecraft.class_1308;
import net.minecraft.class_1542;
import net.minecraft.class_1569;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_1959;
import net.minecraft.class_1972;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2520;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_3610;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_6880;
import net.minecraft.class_7923;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class ПодЗемлёй {
   public static volatile boolean намёкСейчас;
   static final double ДАЛЬ = 16.0;
   static final double ТЫ_ДАЛЬШЕ = 16.0;
   static final long ВИД_РАЗ_В = 2400L;
   static final long УГОЛЬ_РАЗ_В = 3600L;
   static final long МНОГО_РАЗ_В = 2400L;
   static final double ЖИЛА = 3.0;
   static final int ПОЛНО = 3;
   static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
   static final int ТЕМНО = 3;
   private final Map<ПодЗемлёй.Руда, Long> назвалВ = new EnumMap<>(ПодЗемлёй.Руда.class);
   private final Set<ПодЗемлёй.Руда> называл = EnumSet.noneOf(ПодЗемлёй.Руда.class);
   private final Set<class_2338> названные = new HashSet<>();
   private final Set<class_2338> тыЛомал = new HashSet<>();
   static final int ЖИЛА_ДАЛЬ = 8;
   static final int ЖИЛА_БЛОКОВ = 64;
   static final long ЛАВА_РАЗ_В = 1200L;
   private long лаваВ = -1200L;
   private long многоВ = -2400L;
   private ПодЗемлёй.Показ ждёт;
   public static volatile boolean последняяЛаваПод;
   static final double ОБРОНИЛ = 10.0;
   static final long ПОМНИТ_ВЫКОПАЛ = 6000L;
   static final long НАВЕРХУ = 40L;
   private final List<ПодЗемлёй.Выкопал> выкопал = new ArrayList<>();
   private class_1542 обронил;
   private final Set<UUID> недостал = new HashSet<>();
   private final Map<class_1792, Integer> твоя = new LinkedHashMap<>();
   private long тыНаверхуС = -1L;
   static final double ОТДАТЬ_ИЩЕТ = 64.0;
   private final Map<UUID, Long> слушал = new HashMap<>();
   static final long СЛУШАТЬ_РАЗ_В = 400L;
   private long слушалВ = -400L;
   static final double ЗА_СТЕНОЙ = 8.0;
   static final int МНОГО_ЗЛЫХ = 3;
   private class_1308 слышен;
   static final double НАЗВАТЬ = 0.6666666666666666;
   static final long ТЕМНОТА_РАЗ_В = 1800L;
   static final double ТЕМНОТА_БЛИЖЕ = 16.0;
   static final long ТЕМНОТА_ПОМНИТ = 6000L;
   private final Map<String, Long> темнотаВид = new HashMap<>();
   private final Map<UUID, Long> темнотаПро = new HashMap<>();
   private class_243 тыГде;
   private class_243 тыШёл = class_243.field_1353;
   static final double ИДЁШЬ = 0.4;
   static final double ЗВЕРЬ_ДАЛЬ = 12.0;
   static final long СПОКОЙНО = 100L;
   private ПодЗемлёй.Встреча встреча;
   private final Map<class_2960, String> вспомнить = new LinkedHashMap<>();
   private long злойЖдёмВ = -4611686018427387904L;
   static final long ПРИМЕТА_РАЗ_В = 2400L;
   static final long ГРАВИЙ_РАЗ_В = 1200L;
   static final int КАПЛИ_ДАЛЬ = 8;
   static final int ЛАВА_СЛЫШНО = 8;
   private final Map<String, Long> приметаВ = new HashMap<>();
   private final Set<class_2338> капалоГде = new HashSet<>();
   static final double НАВЕРХУ_С = 3.0;
   static final double ВНИЗУ_ДО = -2.0;
   static final double ПОД_НОГАМИ = 4.0;

   public static ПодЗемлёй.Руда руда(class_2680 state) {
      if (state.method_26164(class_3481.field_29193)) {
         return ПодЗемлёй.Руда.УГОЛЬ;
      } else if (state.method_26164(class_3481.field_28988)) {
         return ПодЗемлёй.Руда.ЖЕЛЕЗО;
      } else if (state.method_26164(class_3481.field_29195)) {
         return ПодЗемлёй.Руда.МЕДЬ;
      } else if (state.method_26164(class_3481.field_28990)) {
         return ПодЗемлёй.Руда.КРАСНАЯ;
      } else if (state.method_26164(class_3481.field_28991)) {
         return ПодЗемлёй.Руда.ЛАЗУРИТ;
      } else if (state.method_26164(class_3481.field_23062)) {
         return ПодЗемлёй.Руда.ЗОЛОТО;
      } else if (state.method_26164(class_3481.field_29194)) {
         return ПодЗемлёй.Руда.ИЗУМРУД;
      } else {
         return state.method_26164(class_3481.field_28989) ? ПодЗемлёй.Руда.АЛМАЗ : null;
      }
   }

   public ПодЗемлёй.Показ ждёт() {
      return this.ждёт;
   }

   public ПодЗемлёй.Показ взять() {
      ПодЗемлёй.Показ п = this.ждёт;
      this.ждёт = null;
      return п;
   }

   public boolean показГоден(BoryaEntity who, double отМеста) {
      ПодЗемлёй.Показ п = this.ждёт;
      if (п == null) {
         return false;
      } else {
         boolean много = п.нужно().contains("много");
         if (!много && руда(who.method_73183().method_8320(п.где())) == null) {
            McFriend.LOGGER.info("Боря: под землёй — руды {} уже нет, молчу про неё", п.где().method_23854());
            this.ждёт = null;
            return false;
         } else if (п.откуда() != null && who.method_73189().method_1022(п.откуда()) > отМеста) {
            McFriend.LOGGER.info("Боря: под землёй — ушёл от места, где заметил руду {}, дальше {} бл, молчу про неё", п.где().method_23854(), (int)отМеста);
            this.ждёт = null;
            return false;
         } else {
            return true;
         }
      }
   }

   public ПодЗемлёй.Показ взятьСейчас(BoryaEntity who) {
      ПодЗемлёй.Показ п = this.взять();
      if (п != null && !п.нужно().contains("много")) {
         class_1937 мир = who.method_73183();
         class_2338 блок = ближнийВЖиле(мир, who, п.где());
         Map<String, String> слова = new HashMap<>(п.слова());
         if (слова.containsKey("где")) {
            слова.put("где", где(who, блок));
         }

         return new ПодЗемлёй.Показ(блок, class_243.method_24953(блок), п.вид(), п.нужно(), Map.copyOf(слова), п.когда(), п.взгляд(), п.голос(), п.откуда());
      } else {
         return п;
      }
   }

   static class_2338 ближнийВЖиле(class_1937 мир, BoryaEntity who, class_2338 где) {
      ПодЗемлёй.Руда какая = руда(мир.method_8320(где));
      if (какая == null) {
         return где;
      } else {
         class_243 глаза = who.method_33571();
         class_2338 лучшая = где;
         double ближе = class_243.method_24953(где).method_1025(глаза);
         int r = (int)Math.ceil(3.0);
         class_2339 к = new class_2339();

         for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
               for (int dz = -r; dz <= r; dz++) {
                  к.method_10103(где.method_10263() + dx, где.method_10264() + dy, где.method_10260() + dz);
                  if (!(к.method_10262(где) > 9.0) && руда(мир.method_8320(к)) == какая) {
                     double д = class_243.method_24953(к).method_1025(глаза);
                     if (д < ближе && видит(мир, who, к)) {
                        ближе = д;
                        лучшая = к.method_10062();
                     }
                  }
               }
            }
         }

         return лучшая;
      }
   }

   public static void подключить() {
      AttackBlockCallback.EVENT.register((AttackBlockCallback)(ты, мир, рука, где, сторона) -> {
         if (мир instanceof class_3218 сервер && !ты.method_7325()) {
            if (мир.method_8320(где.method_10084()).method_27852(class_2246.field_10255)) {
               for (BoryaEntity боря : сервер.method_18467(BoryaEntity.class, ты.method_5829().method_1014(16.0))) {
                  боря.подЗемлёй().гравийНад(боря, где.method_10084());
               }
            }

            ПодЗемлёй.Руда какая = руда(мир.method_8320(где));
            if (какая != null) {
               Set<class_2338> жила = жила(мир, где, какая);

               for (BoryaEntity боря : сервер.method_18467(BoryaEntity.class, new class_238(где).method_1014(18.0))) {
                  боря.подЗемлёй().тыЛомаешь(боря, где, жила);
               }
            }
         }

         return class_1269.field_5811;
      });
      PlayerBlockBreakEvents.AFTER.register((After)(мир, ты, где, что, блок) -> {
         if (мир instanceof class_3218 сервер && !ты.method_7325()) {
            for (BoryaEntity боря : сервер.method_18467(BoryaEntity.class, ты.method_5829().method_1014(16.0))) {
               боря.подЗемлёй().тыСломал(боря, ты, где);
               боря.подЗемлёй().тыВыкопал(сервер, где, что);
            }
         }
      });
   }

   void тыЛомаешь(BoryaEntity who, class_2338 где, Set<class_2338> жила) {
      this.тыЛомал.addAll(жила);
      ПодЗемлёй.Показ п = this.ждёт;
      if (п != null && !п.нужно().contains("много") && жила.stream().anyMatch(б -> б.method_10262(п.где()) <= 9.0)) {
         this.ждёт = null;
         McFriend.LOGGER.info("Боря: под землёй — ты начал ломать руду {}, молчу про неё", где.method_23854());
      }
   }

   boolean лаваПоказ(class_3218 мир, BoryaEntity who, class_2338 где, Кирка.Решение какая) {
      long сейчас = мир.method_75260();
      ПодЗемлёй.Руда рл = руда(мир.method_8320(где));
      if (рл != null
         && this.ждёт == null
         && сейчас - this.лаваВ >= 1200L
         && !this.названные.stream().anyMatch(н -> н.method_10262(где) <= 9.0)
         && ты(who) != null) {
         this.ждёт = new ПодЗемлёй.Показ(
            где.method_10062(),
            class_243.method_24953(где),
            какая == Кирка.Решение.ЛАВА_У ? Lines.ШАХТА_ЛАВА_У : Lines.ШАХТА_ЛАВА_ЗА,
            лаваМетки(мир, какая, где),
            Map.of("где", где(who, где), "руда", рл.название),
            сейчас,
            null,
            null,
            who.method_73189()
         );
         this.назвал(сейчас, рл, где);
         this.лаваВ = сейчас;
         McFriend.LOGGER
            .info(
               "Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю, говорю сразу",
               new Object[]{рл.метка, где.method_23854(), какая == Кирка.Решение.ЛАВА_У ? "видна" : "за камнем"}
            );
         return true;
      } else {
         return false;
      }
   }

   static Set<String> лаваМетки(class_3218 мир, Кирка.Решение какая, class_2338 где) {
      boolean под = какая == Кирка.Решение.ЛАВА_У && Кирка.жилаНадЛавой(мир, где);
      последняяЛаваПод = под;
      McFriend.LOGGER.info("Боря: под землёй — лава у жилы {}: {}", где.method_23854(), под ? "под ней" : "сбоку");
      return под ? Set.of("под") : Set.of();
   }

   boolean тыЛомалЖилу(class_2338 где) {
      return this.тыЛомал.stream().anyMatch(н -> н.method_10262(где) <= 9.0);
   }

   static Set<class_2338> жила(class_1937 мир, class_2338 где, ПодЗемлёй.Руда какая) {
      Set<class_2338> жила = new HashSet<>();
      ArrayDeque<class_2338> очередь = new ArrayDeque<>();
      жила.add(где.method_10062());
      очередь.add(где.method_10062());
      int r = (int)Math.ceil(3.0);

      while (!очередь.isEmpty() && жила.size() < 64) {
         class_2338 б = очередь.poll();

         for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
               for (int dz = -r; dz <= r; dz++) {
                  class_2338 к = б.method_10069(dx, dy, dz);
                  if (!(к.method_10262(б) > 9.0) && !(к.method_10262(где) > 64.0) && !жила.contains(к) && руда(мир.method_8320(к)) == какая) {
                     жила.add(к);
                     очередь.add(к);
                  }
               }
            }
         }
      }

      return жила;
   }

   void тыСломал(BoryaEntity who, class_1657 ты, class_2338 где) {
      if (свободен(who) && Теснота.подЗемлёй(who.method_73183(), who.method_24515())) {
         class_1937 мир = who.method_73183();
         class_243 глаза = who.method_33571();
         class_2338 лучшая = null;
         ПодЗемлёй.Руда какая = null;

         for (class_2350 d : class_2350.values()) {
            class_2338 к = где.method_10093(d);
            ПодЗемлёй.Руда р = руда(мир.method_8320(к));
            if (р != null && (какая == null || какая.цена < р.цена) && !(class_243.method_24953(к).method_1022(глаза) > 16.0) && видит(мир, who, к)) {
               лучшая = к;
               какая = р;
            }
         }

         if (лучшая != null && !who.кирка().мояЖила(лучшая) && this.можноНазвать(мир.method_75260(), какая, лучшая)) {
            Set<String> нужно = Set.of(какая.метка);
            Set<String> есть = this.называл.contains(какая) ? Set.of(какая.метка, "снова") : Set.of(какая.метка);
            who.смотретьПокаГоворит(class_243.method_24953(лучшая), this);
            if (Remark.сказать(who, Lines.ШАХТА_ВСКРЫЛ, this, есть, нужно)) {
               this.назвал(мир.method_75260(), какая, лучшая);
               who.кирка().показал(who, лучшая, какая);
               McFriend.LOGGER.info("Боря: под землёй — ты вскрыл руду: {} в {}", какая.метка, лучшая.method_23854());
            }
         }
      }
   }

   public void tick(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир) {
         if (who.field_6012 % 10 == 0) {
            this.искатьОброненное(мир, who);
            this.следитьНаверху(мир, who);
         }

         if (who.field_6012 % 10 == 0) {
            this.следитьЗаТобой(who);
         }

         if (who.field_6012 % 20 == 0) {
            this.живое(мир, who);
            this.темнотаБлиже(who);
         }

         if (who.field_6012 % 40 == 0) {
            this.приметы(мир, who);
            if (this.ждёт != null && мир.method_75260() - this.ждёт.когда() > 600L) {
               this.ждёт = null;
            }

            this.названные.removeIf(к -> к.method_10262(who.method_24515()) > 4096.0);
            this.тыЛомал.removeIf(к -> к.method_10262(who.method_24515()) > 4096.0);
            if (this.ждёт == null && this.встреча == null && !who.постройки().естьВстреча() && свободен(who) && Теснота.подЗемлёй(мир, who.method_24515())) {
               class_1657 ты = мир.method_8604(
                  who.method_23317(), who.method_23318(), who.method_23321(), 16.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805()
               );
               if (ты != null) {
                  this.осмотреть(мир, who);
               }
            }
         }
      }
   }

   private void осмотреть(class_3218 мир, BoryaEntity who) {
      class_243 глаза = who.method_33571();
      class_2338 центр = class_2338.method_49638(глаза);
      int r = 16;
      List<class_2338> видно = new ArrayList<>();
      class_2339 к = new class_2339();

      for (int dx = -r; dx <= r; dx++) {
         for (int dy = -r; dy <= r; dy++) {
            for (int dz = -r; dz <= r; dz++) {
               if (dx * dx + dy * dy + dz * dz <= r * r) {
                  к.method_10103(центр.method_10263() + dx, центр.method_10264() + dy, центр.method_10260() + dz);
                  if (руда(мир.method_8320(к)) != null && видит(мир, who, к)) {
                     видно.add(к.method_10062());
                  }
               }
            }
         }
      }

      if (!видно.isEmpty()) {
         видно.sort(Comparator.comparingDouble(р -> class_243.method_24953(р).method_1025(глаза)));
         List<class_2338> жилы = new ArrayList<>();

         for (class_2338 р : видно) {
            if (жилы.stream().noneMatch(ж -> ж.method_10262(р) <= 9.0)) {
               жилы.add(р);
            }
         }

         жилы.removeIf(ж -> this.названные.stream().anyMatch(н -> н.method_10262(ж) <= 9.0));
         жилы.removeIf(ж -> this.тыЛомал.stream().anyMatch(н -> н.method_10262(ж) <= 9.0));
         class_1657 тыВШахте = Кирка.ты(мир, who, 64.0);
         Map<class_2338, Кирка.Решение> решено = new HashMap<>();
         жилы.removeIf(ж -> {
            Кирка.Решение рx = Кирка.вместоПоказа(мир, who, тыВШахте, ж);
            if (рx != null) {
               решено.put(ж, рx);
            }

            return рx == Кирка.Решение.ДОБУДЕТ || рx == Кирка.Решение.МОЛЧА;
         });
         if (!жилы.isEmpty()) {
            long сейчас = мир.method_75260();
            if (сейчас - this.лаваВ >= 1200L) {
               class_2338 уЛавы = null;
               Кирка.Решение какая = null;

               for (class_2338 ж : жилы) {
                  Кирка.Решение рx = решено.get(ж);
                  if ((рx == Кирка.Решение.ЛАВА_У || рx == Кирка.Решение.ЛАВА_ЗА)
                     && (уЛавы == null || class_243.method_24953(ж).method_1025(глаза) < class_243.method_24953(уЛавы).method_1025(глаза))) {
                     уЛавы = ж;
                     какая = рx;
                  }
               }

               ПодЗемлёй.Руда рл = уЛавы == null ? null : руда(мир.method_8320(уЛавы));
               if (рл != null) {
                  this.ждёт = new ПодЗемлёй.Показ(
                     уЛавы,
                     class_243.method_24953(уЛавы),
                     какая == Кирка.Решение.ЛАВА_У ? Lines.ШАХТА_ЛАВА_У : Lines.ШАХТА_ЛАВА_ЗА,
                     лаваМетки(мир, какая, уЛавы),
                     Map.of("где", где(who, уЛавы), "руда", рл.название),
                     сейчас,
                     null,
                     null,
                     who.method_73189()
                  );
                  this.назвал(сейчас, рл, уЛавы);
                  this.лаваВ = сейчас;
                  McFriend.LOGGER
                     .info(
                        "Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю",
                        new Object[]{рл.метка, уЛавы.method_23854(), какая == Кирка.Решение.ЛАВА_У ? "видна" : "за камнем"}
                     );
                  return;
               }
            }

            if (жилы.size() >= 3 && сейчас - this.многоВ >= 2400L) {
               class_2338 ближняя = ближняя(жилы, глаза);
               this.ждёт = new ПодЗемлёй.Показ(
                  ближняя, class_243.method_24953(ближняя), Lines.ШАХТА_ЗАМЕТИЛ, Set.of("много"), Map.of(), сейчас, null, null, who.method_73189()
               );
               this.многоВ = сейчас;
               this.названные.addAll(жилы);
            } else {
               class_2338 лучшая = null;
               ПодЗемлёй.Руда какая = null;

               for (class_2338 жx : жилы) {
                  ПодЗемлёй.Руда рx = руда(мир.method_8320(жx));
                  if (рx != null && (какая == null || какая.цена < рx.цена)) {
                     лучшая = жx;
                     какая = рx;
                  }
               }

               boolean другаяРядом = видно.stream().anyMatch(рx -> руда(мир.method_8320(рx)) != ПодЗемлёй.Руда.УГОЛЬ);
               if (какая != null
                  && (какая != ПодЗемлёй.Руда.УГОЛЬ || жилы.size() <= 1 && !другаяРядом)
                  && !who.кирка().мояЖила(лучшая)
                  && this.можноНазвать(сейчас, какая, лучшая)) {
                  Кирка.Решение решение = решено.get(лучшая);
                  if (решение != Кирка.Решение.ЛАВА_У && решение != Кирка.Решение.ЛАВА_ЗА) {
                     class_2680 какЕсть = мир.method_8320(лучшая);
                     if (!Кирка.былаБы(who, какЕсть) || !намёкСейчас && who.method_59922().method_43048(5) != 0) {
                        if (темно(мир, лучшая)) {
                           this.ждёт = new ПодЗемлёй.Показ(
                              лучшая,
                              class_243.method_24953(лучшая),
                              Lines.ШАХТА_ЗАМЕТИЛ,
                              Set.of("в темноте"),
                              Map.of("где", где(who, лучшая), "руда", какая.название),
                              сейчас,
                              какая.взгляд,
                              какая.голос,
                              who.method_73189()
                           );
                        } else {
                           this.ждёт = new ПодЗемлёй.Показ(
                              лучшая,
                              class_243.method_24953(лучшая),
                              Lines.ШАХТА_ЗАМЕТИЛ,
                              Set.of(какая.метка),
                              Map.of("где", где(who, лучшая)),
                              сейчас,
                              null,
                              null,
                              who.method_73189()
                           );
                        }

                        this.назвал(сейчас, какая, лучшая);
                        McFriend.LOGGER.info("Боря: под землёй — заметил руду: {} в {}, жил {}", new Object[]{какая.метка, лучшая.method_23854(), жилы.size()});
                     } else {
                        намёкСейчас = false;
                        this.ждёт = new ПодЗемлёй.Показ(
                           лучшая,
                           class_243.method_24953(лучшая),
                           Lines.ШАХТА_НЕ_ВЗЯТЬ,
                           Set.of(),
                           Map.of("где", где(who, лучшая), "руда", какая.название, "кирка", Кирка.какаяНужна(какЕсть)),
                           сейчас,
                           null,
                           null,
                           who.method_73189()
                        );
                        this.назвал(сейчас, какая, лучшая);
                        McFriend.LOGGER
                           .info("Боря: под землёй — {} в {}: была бы у меня {}", new Object[]{какая.метка, лучшая.method_23854(), Кирка.какаяНужна(какЕсть)});
                     }
                  } else {
                     this.ждёт = new ПодЗемлёй.Показ(
                        лучшая,
                        class_243.method_24953(лучшая),
                        решение == Кирка.Решение.ЛАВА_У ? Lines.ШАХТА_ЛАВА_У : Lines.ШАХТА_ЛАВА_ЗА,
                        лаваМетки(мир, решение, лучшая),
                        Map.of("где", где(who, лучшая), "руда", какая.название),
                        сейчас,
                        null,
                        null,
                        who.method_73189()
                     );
                     this.назвал(сейчас, какая, лучшая);
                     McFriend.LOGGER
                        .info(
                           "Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю",
                           new Object[]{какая.метка, лучшая.method_23854(), решение == Кирка.Решение.ЛАВА_У ? "видна" : "за камнем"}
                        );
                  }
               }
            }
         }
      }
   }

   private boolean можноНазвать(long сейчас, ПодЗемлёй.Руда какая, class_2338 где) {
      if (this.названные.stream().anyMatch(н -> н.method_10262(где) <= 9.0)) {
         return false;
      } else if (какая.всегда()) {
         return true;
      } else {
         Long было = this.назвалВ.get(какая);
         return было == null || сейчас - было >= (какая == ПодЗемлёй.Руда.УГОЛЬ ? 3600L : 2400L);
      }
   }

   private void назвал(long сейчас, ПодЗемлёй.Руда какая, class_2338 где) {
      this.назвалВ.put(какая, сейчас);
      this.называл.add(какая);
      this.названные.add(где);
   }

   void недостал(class_1542 e) {
      if (this.недостал.size() > 64) {
         this.недостал.clear();
      }

      this.недостал.add(e.method_5667());
   }

   static boolean рудное(class_1799 s) {
      return !s.method_31574(class_1802.field_8713)
            && !s.method_31574(class_1802.field_33400)
            && !s.method_31574(class_1802.field_33402)
            && !s.method_31574(class_1802.field_8725)
            && !s.method_31574(class_1802.field_8759)
            && !s.method_31574(class_1802.field_8687)
            && !s.method_31574(class_1802.field_8477)
         ? s.method_7909() instanceof class_1747 блок && руда(блок.method_7711().method_9564()) != null
         : true;
   }

   void тыВыкопал(class_3218 мир, class_2338 где, class_2680 что) {
      if (руда(что) != null) {
         this.выкопал.add(new ПодЗемлёй.Выкопал(где.method_10062(), мир.method_75260()));

         while (this.выкопал.size() > 64) {
            this.выкопал.remove(0);
         }
      }
   }

   public class_1542 обронил() {
      return this.обронил != null && this.обронил.method_5805() ? this.обронил : null;
   }

   private boolean изВыкопанного(class_1542 e) {
      for (ПодЗемлёй.Выкопал в : this.выкопал) {
         double dx = e.method_23317() - (в.где().method_10263() + 0.5);
         double dz = e.method_23321() - (в.где().method_10260() + 0.5);
         double dy = e.method_23318() - в.где().method_10264();
         if (dx * dx + dz * dz <= 6.25 && dy >= -3.0 && dy <= 1.5) {
            return true;
         }
      }

      return false;
   }

   private void искатьОброненное(class_3218 мир, BoryaEntity who) {
      long сейчас = мир.method_75260();
      this.выкопал.removeIf(в -> сейчас - в.когда() > 6000L);
      this.обронил = null;
      if (!this.выкопал.isEmpty() && свободен(who) && Теснота.подЗемлёй(мир, who.method_24515())) {
         class_1657 ты = мир.method_8604(
            who.method_23317(), who.method_23318(), who.method_23321(), 16.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805()
         );
         if (ты != null) {
            class_1542 лучшая = null;

            for (class_1542 e : мир.method_8390(
               class_1542.class, who.method_5829().method_1014(16.0), ex -> ex.method_5805() && ex.method_24921() == null && рудное(ex.method_6983())
            )) {
               if (!(e.method_5739(ты) < 10.0)
                  && !this.недостал.contains(e.method_5667())
                  && Pickup.лежит(e)
                  && this.изВыкопанного(e)
                  && видитВещь(мир, who, e)
                  && (лучшая == null || e.method_5858(who) < лучшая.method_5858(who))) {
                  лучшая = e;
               }
            }

            this.обронил = лучшая;
         }
      }
   }

   private static boolean видитВещь(class_1937 мир, BoryaEntity who, class_1542 e) {
      class_243 вещь = e.method_73189().method_1031(0.0, 0.2, 0.0);
      return мир.method_17742(new class_3959(who.method_33571(), вещь, class_3960.field_17558, class_242.field_1348, who)).method_17783()
         == class_240.field_1333;
   }

   public void подобрал(BoryaEntity who, Drops.Taken взял) {
      if (взял.from() == null && рудное(взял.what()) && who.tasks().current() instanceof ПодбираетРуду) {
         this.твоя.merge(взял.what().method_7909(), взял.what().method_7947(), Integer::sum);
         McFriend.LOGGER
            .info("Боря: под землёй — подобрал твою руду: {} ×{}, отдам на выходе", взял.what().method_7964().getString(), взял.what().method_7947());
      }
   }

   public int твоей(class_1792 что) {
      return this.твоя.getOrDefault(что, 0);
   }

   public boolean естьТвоя() {
      return !this.твоя.isEmpty();
   }

   static class_1657 тыДляРуды(BoryaEntity who) {
      return who.method_73183()
         .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 64.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
   }

   private void следитьНаверху(class_3218 мир, BoryaEntity who) {
      class_1657 ты = this.твоя.isEmpty() ? null : тыДляРуды(who);
      if (ты != null && !Теснота.подЗемлёй(мир, ты.method_24515()) && !Where.вШахте(мир, ты.method_24515())) {
         if (this.тыНаверхуС < 0L) {
            this.тыНаверхуС = мир.method_75260();
         }
      } else {
         this.тыНаверхуС = -1L;
      }
   }

   public boolean пораОтдать(BoryaEntity who) {
      return !this.твоя.isEmpty() && this.тыНаверхуС >= 0L && who.method_73183().method_75260() - this.тыНаверхуС >= 40L && тыДляРуды(who) != null;
   }

   int отдать(BoryaEntity who, class_1657 ты) {
      int бросил = 0;

      for (Entry<class_1792, Integer> е : this.твоя.entrySet()) {
         int осталось = е.getValue();

         while (осталось > 0) {
            class_1799 взял = Toss.take(who.bag(), new class_1799((class_1935)е.getKey()), Math.min(осталось, е.getKey().method_7882()));
            if (взял.method_7960()) {
               break;
            }

            осталось -= взял.method_7947();
            бросил += взял.method_7947();
            Toss.toss(who, взял, ты.method_73189());
         }
      }

      this.твоя.clear();
      this.тыНаверхуС = -1L;
      if (бросил > 0) {
         Remark.сказать(who, Lines.ШАХТА_ОТДАЮ, this);
         McFriend.LOGGER.info("Боря: вышли наверх — отдал тебе руду, что подобрал за тобой: {} шт.", бросил);
      }

      return бросил;
   }

   public void save(class_2487 tag) {
      class_2499 список = new class_2499();

      for (Entry<class_1792, Integer> е : this.твоя.entrySet()) {
         class_2487 т = new class_2487();
         т.method_10582("id", class_7923.field_41178.method_10221(е.getKey()).toString());
         т.method_10569("n", е.getValue());
         список.add(т);
      }

      tag.method_10566("ШахтаТвояРуда", список);
      class_2487 вспомнить = new class_2487();

      for (Entry<class_2960, String> е : this.вспомнить.entrySet()) {
         вспомнить.method_10582(е.getKey().toString(), е.getValue());
      }

      tag.method_10566("ШахтаВспомнить", вспомнить);
      class_2487 темнота = new class_2487();

      for (Entry<String, Long> е : this.темнотаВид.entrySet()) {
         темнота.method_10544(е.getKey(), е.getValue());
      }

      tag.method_10566("ШахтаТемнота", темнота);
   }

   public void load(class_2487 tag) {
      this.темнотаВид.clear();
      class_2487 темнота = tag.method_68568("ШахтаТемнота");

      for (String вид : темнота.method_10541()) {
         this.темнотаВид.put(вид, темнота.method_10537(вид).orElse(0L));
      }

      this.вспомнить.clear();
      class_2487 вспомнить = tag.method_68568("ШахтаВспомнить");

      for (String ключ : вспомнить.method_10541()) {
         class_2960 вид = class_2960.method_12829(ключ);
         if (вид != null) {
            this.вспомнить.put(вид, вспомнить.method_10558(ключ).orElse(""));
         }
      }

      this.твоя.clear();

      for (class_2520 т : tag.method_68569("ШахтаТвояРуда")) {
         class_2487 к = (class_2487)т;
         class_2960 id = class_2960.method_12829(к.method_10558("id").orElse(""));
         if (id != null && class_7923.field_41178.method_10250(id) && к.method_10550("n").orElse(0) > 0) {
            this.твоя.merge((class_1792)class_7923.field_41178.method_63535(id), к.method_10550("n").orElse(0), Integer::sum);
         }
      }
   }

   static class_1657 ты(BoryaEntity who) {
      return who.method_73183()
         .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 16.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
   }

   public static boolean слушаетСам(BoryaEntity who) {
      return Теснота.подЗемлёй(who.method_73183(), who.method_24515()) && ты(who) != null;
   }

   public class_1308 услышал(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир
         && мир.method_75260() - this.слушалВ >= 400L
         && свободен(who)
         && слушаетСам(who)
         && !who.bubble().говорит()) {
         long сейчас = мир.method_75260();
         this.слушал.values().removeIf(когда -> сейчас - когда > 600L);
         this.темнотаПро.values().removeIf(когда -> сейчас - когда > 6000L);
         this.слышен = who.враги().слышуНевидного(who, м -> !this.слушал.containsKey(м.method_5667()) && !this.темнотаПро.containsKey(м.method_5667()));
         return this.слышен;
      } else {
         return null;
      }
   }

   class_1308 взятьУслышанного() {
      class_1308 м = this.слышен;
      this.слышен = null;
      return м != null && м.method_5805() ? м : null;
   }

   void слушает(BoryaEntity who, class_1308 м) {
      long сейчас = who.method_73183().method_75260();
      this.слушал.put(м.method_5667(), сейчас);
      this.слушалВ = сейчас;
   }

   static boolean небоится(BoryaEntity who, class_1308 м) {
      boolean дерётся = (Fight.всегда || OpenSkills.бой()) && !who.method_5752().contains("mcfriend.без_драки");
      return дерётся && Уверенность.осилит(who, м);
   }

   static String ктоЭто(class_1308 м) {
      Set<String> про = Enemies.про(м);
      if (про.contains("утопленник")) {
         return "утопленник";
      } else {
         for (String к : List.of("зомби", "скелет", "паук")) {
            if (про.contains(к)) {
               return к;
            }
         }

         return null;
      }
   }

   static boolean сказатьПроЗлого(BoryaEntity who, class_1308 м, Object чья, boolean вТемноте, boolean небоится) {
      if (м.method_5864() == class_1299.field_38095) {
         return false;
      } else {
         Set<String> есть = new HashSet<>();
         Set<String> нужно = new HashSet<>();
         String кто = ктоЭто(м);
         есть.add("кто-то");
         if (вТемноте) {
            есть.add("в темноте");
            нужно.add("в темноте");
            if (who.подЗемлёй().тыИдёшьК(м)) {
               есть.add("туда");
            }
         } else {
            if (who.враги().слышноНевидных() >= 3) {
               есть.add("много");
               нужно.add("много");
            }

            if (м.method_5739(who) <= 8.0) {
               есть.add("за стеной");
            }
         }

         class_2960 вид = небоится ? Lines.ШАХТА_СЛЫШУ_НЕ_БОЮСЬ : Lines.ШАХТА_СЛЫШУ_БОЮСЬ;
         if (кто != null && who.method_59922().method_43058() < 0.6666666666666666) {
            Set<String> сНим = new HashSet<>(нужно);
            сНим.add(кто);
            if (Lines.сМетками(вид, сНим)) {
               есть.add(кто);
               нужно = сНим;
            }
         }

         who.смотретьПокаГоворит(м.method_33571(), чья);
         return Remark.сказать(who, вид, чья, есть, нужно);
      }
   }

   static boolean вТемноте(BoryaEntity who, class_1308 м) {
      return м != null && слушаетСам(who) && темноВ(who.method_73183(), class_2338.method_49638(м.method_33571()));
   }

   static boolean вТемнотеСказал(BoryaEntity who, class_1308 м, Object чья) {
      return вТемноте(who, м) && who.подЗемлёй().предупредить(who, м, чья);
   }

   public void сказалПро(class_1308 м) {
      this.темнотаПро.put(м.method_5667(), м.method_73183().method_75260());
   }

   boolean предупредить(BoryaEntity who, class_1308 м, Object чья) {
      long сейчас = who.method_73183().method_75260();
      this.темнотаПро.values().removeIf(когда -> сейчас - когда > 6000L);
      if (this.темнотаПро.containsKey(м.method_5667())) {
         return false;
      } else {
         double даль = доВас(who, м);
         String вид = видЗлого(м);
         if (даль > 16.0) {
            McFriend.LOGGER
               .info(
                  "Боря: под землёй вижу злого в темноте — {} в {} бл, дальше {}: молчу, подойдёт — скажу",
                  new Object[]{вид, String.format(Locale.ROOT, "%.1f", даль), 16}
               );
            return false;
         } else {
            Long было = this.темнотаВид.get(вид);
            if (было != null && сейчас - было < 1800L) {
               this.темнотаПро.put(м.method_5667(), сейчас);
               McFriend.LOGGER
                  .info(
                     "Боря: под землёй вижу злого в темноте — {} в {} бл: про {} говорил {} с назад, молчу",
                     new Object[]{вид, String.format(Locale.ROOT, "%.1f", даль), вид, (сейчас - было) / 20L}
                  );
               return false;
            } else {
               boolean небоится = небоится(who, м);
               if (!сказатьПроЗлого(who, м, чья, true, небоится)) {
                  return false;
               } else {
                  this.темнотаПро.put(м.method_5667(), сейчас);
                  this.темнотаВид.put(вид, сейчас);
                  McFriend.LOGGER
                     .info(
                        "Боря: под землёй вижу злого в темноте, тебе не видно — {} в {} бл, {}",
                        new Object[]{вид, String.format(Locale.ROOT, "%.1f", даль), небоится ? "не боюсь" : "тревожно"}
                     );
                  return true;
               }
            }
         }
      }
   }

   long проВидРано(BoryaEntity who, class_1308 м) {
      Long было = this.темнотаВид.get(видЗлого(м));
      long сейчас = who.method_73183().method_75260();
      return было != null && сейчас - было < 1800L ? (сейчас - было) / 20L : -1L;
   }

   void проВидСказал(BoryaEntity who, class_1308 м) {
      this.темнотаВид.put(видЗлого(м), who.method_73183().method_75260());
   }

   private static double доВас(BoryaEntity who, class_1308 м) {
      class_1657 ты = ты(who);
      return Math.min((double)м.method_5739(who), ты == null ? Double.MAX_VALUE : м.method_5739(ты));
   }

   static String видЗлого(class_1308 м) {
      String кто = ктоЭто(м);
      if (кто != null) {
         return кто;
      } else {
         String группа = Enemies.группа(м);
         return группа != null ? группа : class_7923.field_41177.method_10221(м.method_5864()).method_12832();
      }
   }

   private void темнотаБлиже(BoryaEntity who) {
      if (слушаетСам(who) && !who.bubble().говорит() && !who.method_6113() && !who.вОбмороке() && !who.погиб()) {
         Enemies враги = who.враги();

         for (class_1308 м : враги.злые()) {
            if (м.method_5805()
               && враги.замечен(м)
               && враги.видит(м)
               && !this.темнотаПро.containsKey(м.method_5667())
               && доВас(who, м) <= 16.0
               && вТемноте(who, м)
               && this.предупредить(who, м, this)) {
               return;
            }
         }
      }
   }

   private void следитьЗаТобой(BoryaEntity who) {
      class_1657 ты = ты(who);
      if (ты == null) {
         this.тыГде = null;
         this.тыШёл = class_243.field_1353;
      } else {
         class_243 где = ты.method_73189();
         this.тыШёл = this.тыГде == null
            ? class_243.field_1353
            : new class_243(где.field_1352 - this.тыГде.field_1352, 0.0, где.field_1350 - this.тыГде.field_1350);
         this.тыГде = где;
      }
   }

   boolean тыИдёшьК(class_1308 м) {
      if (this.тыГде != null && !(this.тыШёл.method_1033() < 0.4)) {
         class_243 к = new class_243(м.method_23317() - this.тыГде.field_1352, 0.0, м.method_23321() - this.тыГде.field_1350);
         return к.method_1033() > 0.01 && this.тыШёл.method_1026(к) / (this.тыШёл.method_1033() * к.method_1033()) >= 0.5;
      } else {
         return false;
      }
   }

   public static boolean первуюОставить(BoryaEntity who, class_1297 зверь) {
      return зверь != null && Теснота.подЗемлёй(who.method_73183(), who.method_24515()) && Lines.знаем(зверь) && who.met().встреч(Lines.имя(зверь)) == 0;
   }

   public ПодЗемлёй.Встреча встреча() {
      return this.встреча;
   }

   ПодЗемлёй.Встреча взятьВстречу() {
      ПодЗемлёй.Встреча в = this.встреча;
      this.встреча = null;
      return в;
   }

   void прервана(class_2960 вид, String метка) {
      this.вспомнить.put(вид, метка);
      McFriend.LOGGER.info("Боря: под землёй — первую встречу ({}) перебили, вспомню, когда будет спокойно", вид.method_12832());
   }

   void состоялась(class_2960 вид) {
      this.вспомнить.remove(вид);
   }

   static String меткаВспомнить(class_2960 вид) {
      String var1 = вид.method_12832();

      return switch (var1) {
         case "bat" -> "летучая мышь";
         case "glow_squid" -> "спрут";
         case "axolotl" -> "аксолотль";
         default -> "общее";
      };
   }

   static class_2960 пещера(class_1937 мир, class_2338 где) {
      class_6880<class_1959> биом = мир.method_23753(где);
      if (биом.method_40225(class_1972.field_29218)) {
         return Lines.ШАХТА_ПЫШНАЯ;
      } else {
         return биом.method_40225(class_1972.field_28107) ? Lines.ШАХТА_КАРСТОВАЯ : null;
      }
   }

   static class_1297 виденЗверь(class_3218 мир, BoryaEntity who) {
      class_1297 ближний = null;
      class_1297 ближнийНовый = null;
      double ближе = Double.MAX_VALUE;
      double ближеНовый = Double.MAX_VALUE;

      for (class_1308 м : мир.method_8390(
         class_1308.class, who.method_5829().method_1014(12.0), мx -> мx.method_5805() && !(мx instanceof class_1569) && Lines.знаем(мx)
      )) {
         double даль = м.method_5858(who);
         if (!(даль > 144.0) && (!(даль >= ближе) || !(даль >= ближеНовый)) && видноЕго(мир, who, м)) {
            if (who.met().встреч(Lines.имя(м)) == 0 && даль < ближеНовый) {
               ближеНовый = даль;
               ближнийНовый = м;
            }

            if (даль < ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближнийНовый != null ? ближнийНовый : ближний;
   }

   static boolean видноЕго(class_1937 мир, BoryaEntity who, class_1297 кто) {
      class_243 глаза = who.method_33571();
      class_238 коробка = кто.method_5829();
      class_243 середина = коробка.method_1005();

      for (class_243 точка : List.of(середина, new class_243(середина.field_1352, коробка.field_1325 - 0.05, середина.field_1350), кто.method_33571())) {
         if (мир.method_17742(new class_3959(глаза, точка, class_3960.field_17558, class_242.field_1348, who)).method_17783() == class_240.field_1333) {
            return true;
         }
      }

      return false;
   }

   private static boolean видноЕщё(class_3218 мир, BoryaEntity who, class_2960 вид) {
      if (!Lines.ШАХТА_ПЫШНАЯ.equals(вид) && !Lines.ШАХТА_КАРСТОВАЯ.equals(вид)) {
         for (class_1308 м : мир.method_8390(class_1308.class, who.method_5829().method_1014(16.0), мx -> мx.method_5805() && вид.equals(Lines.имя(мx)))) {
            if (видноЕго(мир, who, м)) {
               return true;
            }
         }

         return false;
      } else {
         return вид.equals(пещера(мир, who.method_24515()));
      }
   }

   private void живое(class_3218 мир, BoryaEntity who) {
      this.встреча = null;
      if (свободен(who) && Теснота.подЗемлёй(мир, who.method_24515()) && ты(who) != null) {
         class_1308 злой = who.враги().злойРядом(who, 16.0);
         if (злой != null) {
            if (мир.method_75260() - this.злойЖдёмВ >= 100L) {
               this.злойЖдёмВ = мир.method_75260();
               McFriend.LOGGER
                  .info(
                     "Боря: под землёй злой рядом — «впервые» подождёт ({} в {} бл)",
                     злой.method_5864().method_5897().getString(),
                     String.format(Locale.ROOT, "%.1f", злой.method_5739(who))
                  );
            }
         } else {
            long сейчас = мир.method_75260();
            class_2960 пещера = пещера(мир, who.method_24515());
            if (пещера != null && who.met().встреч(пещера) == 0 && !Разглядывает.целиВПещере(who, пещера).isEmpty()) {
               this.встреча = new ПодЗемлёй.Встреча(ПодЗемлёй.Как.ПЕРВАЯ, пещера, Lines.ШАХТА_ПЫШНАЯ.equals(пещера) ? "пышная" : "карстовая", null);
            } else {
               ПодЗемлёй.Встреча место = who.постройки().встреча(мир, who);
               if (место != null) {
                  this.встреча = место;
               } else {
                  class_1297 зверь = виденЗверь(мир, who);
                  if (зверь != null) {
                     class_2960 вид = Lines.имя(зверь);
                     if (who.met().встреч(вид) == 0) {
                        this.встреча = new ПодЗемлёй.Встреча(ПодЗемлёй.Как.ПЕРВАЯ, вид, меткаВспомнить(вид), зверь);
                        return;
                     }

                     if (who.said().можно(вид, сейчас) && !who.bubble().говорит()) {
                        if (Follow.наХоду(who)) {
                           this.сказатьНаХоду(who, зверь, вид);
                           return;
                        }

                        if (who.tasks().current() instanceof Follow) {
                           this.встреча = new ПодЗемлёй.Встреча(ПодЗемлёй.Как.СТОЯ, вид, меткаВспомнить(вид), зверь);
                           return;
                        }
                     }
                  }

                  if (!this.вспомнить.isEmpty() && who.враги().тихо() >= 100L && !who.bubble().говорит()) {
                     for (Entry<class_2960, String> е : this.вспомнить.entrySet()) {
                        if (!видноЕщё(мир, who, е.getKey())) {
                           this.встреча = new ПодЗемлёй.Встреча(ПодЗемлёй.Как.ВСПОМИНАЕТ, е.getKey(), е.getValue(), null);
                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void сказатьНаХоду(BoryaEntity who, class_1297 зверь, class_2960 вид) {
      Lines.Фраза фраза = Lines.про(зверь, who.met(), who.method_59922());
      if (!фраза.пусто()) {
         long сейчас = who.method_73183().method_75260();
         who.said().сказал(вид, сейчас);
         who.met().встретил(вид);
         who.eyes().глянуть(зверь.method_33571());
         who.bubble().сказатьСЛицом(фраза, who.tasks().current(), вид.method_12832());
         McFriend.LOGGER.info("Боря: под землёй на ходу — {}: «{}»", вид.method_12832(), фраза.текст());
      }
   }

   private void приметы(class_3218 мир, BoryaEntity who) {
      if (свободен(who) && !who.bubble().говорит() && Теснота.подЗемлёй(мир, who.method_24515()) && ты(who) != null) {
         long сейчас = мир.method_75260();
         this.капалоГде.removeIf(к -> к.method_10262(who.method_24515()) > 4096.0);

         for (boolean лава : new boolean[]{true, false}) {
            String метка = лава ? "лава сверху" : "вода сверху";
            if (сейчас - this.приметаВ.getOrDefault(метка, -2400L) >= 2400L && (!лава || !лаваТебеВидна(мир, who))) {
               class_2338 потолок = this.капли(мир, who, лава);
               if (потолок != null) {
                  this.капалоГде.add(потолок);
                  this.сказатьПримету(who, метка, new class_243(потолок.method_10263() + 0.5, потолок.method_10264() - 0.05, потолок.method_10260() + 0.5));
                  return;
               }
            }
         }

         if (сейчас - this.приметаВ.getOrDefault("лава звук", -2400L) >= 2400L && лаваЗаСтеной(мир, who) && !лаваТебеВидна(мир, who)) {
            who.eyes().оглянуться(who.method_33571().method_1019(who.method_5720().method_1021(-4.0)), 30);
            this.сказатьПримету(who, "лава звук", null);
         }
      }
   }

   private class_2338 капли(class_3218 мир, BoryaEntity who, boolean лава) {
      class_2338 я = who.method_24515();
      class_243 глаза = who.method_33571();
      class_2338 лучший = null;
      double ближе = Double.MAX_VALUE;

      for (int dx = -8; dx <= 8; dx++) {
         for (int dz = -8; dz <= 8; dz++) {
            for (int dy = 1; dy <= 8; dy++) {
               class_2338 потолок = я.method_10069(dx, dy, dz);
               if (!this.капалоГде.contains(потолок)) {
                  class_2680 что = мир.method_8320(потолок);
                  if (!что.method_26215() && что.method_26227().method_15769() && !что.method_26164(class_3481.field_15490) && что.method_26234(мир, потолок)) {
                     class_3610 жидкость = мир.method_8316(потолок.method_10084());
                     if (!жидкость.method_15769() && (лава ? жидкость.method_15767(class_3486.field_15518) : жидкость.method_15767(class_3486.field_15517))) {
                        class_2680 под = мир.method_8320(потолок.method_10074());
                        if (под.method_26227().method_15769() && !под.method_26234(мир, потолок.method_10074())) {
                           class_243 капля = new class_243(потолок.method_10263() + 0.5, потолок.method_10264() - 0.05, потолок.method_10260() + 0.5);
                           double даль = капля.method_1025(глаза);
                           if (!(даль >= ближе)
                              && мир.method_17742(new class_3959(глаза, капля, class_3960.field_17558, class_242.field_1348, who)).method_17783()
                                 == class_240.field_1333) {
                              ближе = даль;
                              лучший = потолок;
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

   private static boolean лаваЗаСтеной(class_3218 мир, BoryaEntity who) {
      class_2338 я = who.method_24515();
      class_243 глаза = who.method_33571();

      for (class_2338 к : class_2338.method_10097(я.method_10069(-8, -8, -8), я.method_10069(8, 8, 8))) {
         if (мир.method_8316(к).method_15767(class_3486.field_15518)
            && мир.method_8320(к.method_10084()).method_26215()
            && !(class_243.method_24953(к).method_1022(глаза) > 8.0)) {
            class_243 над = class_243.method_24953(к.method_10084());
            if (мир.method_17742(new class_3959(глаза, над, class_3960.field_17558, class_242.field_1348, who)).method_17783() != class_240.field_1333) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean лаваТебеВидна(class_3218 мир, BoryaEntity who) {
      class_1657 ты = ты(who);
      if (ты != null && ты.method_73183() == мир) {
         class_2338 я = who.method_24515();
         class_243 егоГлаза = who.method_33571();
         class_243 твоиГлаза = ты.method_33571();

         for (class_2338 к : class_2338.method_10097(я.method_10069(-8, -8, -8), я.method_10069(8, 8, 8))) {
            if (мир.method_8316(к).method_15767(class_3486.field_15518)
               && мир.method_8320(к.method_10084()).method_26215()
               && !(class_243.method_24953(к).method_1022(егоГлаза) > 8.0)) {
               class_243 верх = new class_243(к.method_10263() + 0.5, к.method_10264() + 0.95, к.method_10260() + 0.5);
               if (мир.method_17742(new class_3959(твоиГлаза, верх, class_3960.field_17558, class_242.field_1348, ты)).method_17783() == class_240.field_1333) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   void гравийНад(BoryaEntity who, class_2338 гравий) {
      long сейчас = who.method_73183().method_75260();
      if (сейчас - this.приметаВ.getOrDefault("гравий", -1200L) >= 1200L
         && свободен(who)
         && !who.bubble().говорит()
         && Теснота.подЗемлёй(who.method_73183(), who.method_24515())
         && ты(who) != null) {
         this.сказатьПримету(who, "гравий", class_243.method_24953(гравий));
      }
   }

   private void сказатьПримету(BoryaEntity who, String метка, class_243 куда) {
      if (куда != null) {
         who.смотретьПокаГоворит(куда, this);
      }

      if (Remark.сказать(who, Lines.ШАХТА_ПРИМЕТА, this, Set.of(метка), Set.of(метка))) {
         this.приметаВ.put(метка, who.method_73183().method_75260());
         McFriend.LOGGER.info("Боря: под землёй примета — {}", метка);
      }
   }

   public static boolean камень(class_1799 s) {
      return s.method_31574(class_1802.field_20412)
         || s.method_31574(class_1802.field_20391)
         || s.method_31574(class_1802.field_20401)
         || s.method_31574(class_1802.field_20407)
         || s.method_31574(class_1802.field_20394)
         || s.method_31574(class_1802.field_27021)
         || s.method_31574(class_1802.field_29025)
         || s.method_31574(class_1802.field_28866)
         || s.method_31574(class_1802.field_8110)
         || s.method_31574(class_1802.field_8831);
   }

   public static boolean судитьКамень(class_1542 e) {
      return камень(e.method_6983()) && Теснота.подЗемлёй(e.method_73183(), e.method_24515());
   }

   public static boolean лишнийКамень(BoryaEntity who, class_1542 e) {
      return судитьКамень(e) && ЗапасБлоков.всего(who) >= 128;
   }

   static boolean свободен(BoryaEntity who) {
      if (!who.method_6113() && !who.вОбмороке() && !who.ordered() && !who.неДоРазговоров()) {
         Task дело = who.tasks().current();
         return дело == null || дело instanceof NothingToDo || дело instanceof Follow || дело instanceof Блоки;
      } else {
         return false;
      }
   }

   static boolean видит(class_1937 мир, BoryaEntity who, class_2338 руда) {
      class_243 глаза = who.method_33571();

      for (class_2350 d : class_2350.values()) {
         class_2338 перед = руда.method_10093(d);
         class_2680 что = мир.method_8320(перед);
         if (что.method_26215() || что.method_26227().method_15767(class_3486.field_15517)) {
            class_243 грань = class_243.method_24953(руда).method_1031(d.method_10148() * 0.5, d.method_10164() * 0.5, d.method_10165() * 0.5);
            class_243 кГлазам = глаза.method_1020(грань);
            if (!(кГлазам.method_1026(new class_243(d.method_10148(), d.method_10164(), d.method_10165())) <= 0.0) && !(кГлазам.method_1033() > 16.0)) {
               class_243 чутьДо = грань.method_1019(new class_243(d.method_10148(), d.method_10164(), d.method_10165()).method_1021(0.05));
               class_3965 удар = мир.method_17742(new class_3959(глаза, чутьДо, class_3960.field_17558, class_242.field_1348, who));
               if (удар.method_17783() == class_240.field_1333 && !лаваНаЛуче(мир, глаза, чутьДо)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   static boolean лаваНаЛуче(class_1937 мир, class_243 от, class_243 до) {
      double длина = от.method_1022(до);
      int шагов = Math.max(1, (int)Math.ceil(длина / 0.2));
      class_2339 к = new class_2339();

      for (int i = 1; i <= шагов; i++) {
         class_243 т = от.method_35590(до, (double)i / шагов);
         к.method_10103(class_3532.method_15357(т.field_1352), class_3532.method_15357(т.field_1351), class_3532.method_15357(т.field_1350));
         if (мир.method_8316(к).method_15767(class_3486.field_15518)) {
            return true;
         }
      }

      return false;
   }

   static boolean темноВ(class_1937 мир, class_2338 где) {
      return Math.max(мир.method_8314(class_1944.field_9282, где), мир.method_8314(class_1944.field_9284, где)) <= 3;
   }

   static boolean темно(class_1937 мир, class_2338 руда) {
      int свет = 0;

      for (class_2350 d : class_2350.values()) {
         class_2338 перед = руда.method_10093(d);
         if (мир.method_8320(перед).method_26215()) {
            свет = Math.max(свет, Math.max(мир.method_8314(class_1944.field_9282, перед), мир.method_8314(class_1944.field_9284, перед)));
         }
      }

      return свет <= 3;
   }

   static String где(BoryaEntity who, class_2338 руда) {
      double выше = руда.method_10264() + 0.5 - who.method_23318();
      double вбок = Math.hypot(руда.method_10263() + 0.5 - who.method_23317(), руда.method_10260() + 0.5 - who.method_23321());
      if (выше >= 3.0) {
         return "наверху";
      } else if (выше <= -2.0) {
         return "внизу";
      } else if (выше <= -0.5 && верхОткрыт(who.method_73183(), руда)) {
         return вбок <= 4.0 ? "под ногами" : "на полу";
      } else {
         return "на стене";
      }
   }

   static boolean верхОткрыт(class_1937 мир, class_2338 руда) {
      class_2338 над = руда.method_10084();
      return мир.method_8320(над).method_26220(мир, над).method_1110();
   }

   private static class_2338 ближняя(List<class_2338> что, class_243 к) {
      class_2338 лучшая = что.get(0);

      for (class_2338 р : что) {
         if (class_243.method_24953(р).method_1025(к) < class_243.method_24953(лучшая).method_1025(к)) {
            лучшая = р;
         }
      }

      return лучшая;
   }

   public record Встреча(ПодЗемлёй.Как как, class_2960 вид, String метка, class_1297 моб, Set<String> есть, Set<String> нужно) {
      public Встреча(ПодЗемлёй.Как как, class_2960 вид, String метка, class_1297 моб) {
         this(как, вид, метка, моб, Set.of(), Set.of());
      }
   }

   private record Выкопал(class_2338 где, long когда) {
   }

   public static enum Как {
      ПЕРВАЯ,
      СТОЯ,
      ВСПОМИНАЕТ;
   }

   public record Показ(
      class_2338 где, class_243 точка, class_2960 вид, Set<String> нужно, Map<String, String> слова, long когда, String взгляд, String голос, class_243 откуда
   ) {
   }

   public static enum Руда {
      УГОЛЬ("уголь", 1, "уголь", "обычный", "спокойно"),
      ЖЕЛЕЗО("железо", 3, "железо", "радость", "радость"),
      КРАСНАЯ("красная пыль", 4, "красная руда", "обычный", "спокойно"),
      ЛАЗУРИТ("лазурит", 4, "лазурит", "обычный", "спокойно"),
      ЗОЛОТО("золото", 5, "золото", "радость", "радость"),
      ИЗУМРУД("изумруд", 8, "изумруд", "удивление", "радость"),
      АЛМАЗ("алмаз", 9, "алмазы", "удивление", "радость"),
      МЕДЬ("медь", 3, "медная руда", "обычный", "спокойно");

      public final String метка;
      final int цена;
      public final String название;
      public final String взгляд;
      public final String голос;

      private Руда(String метка, int цена, String название, String взгляд, String голос) {
         this.метка = метка;
         this.цена = цена;
         this.название = название;
         this.взгляд = взгляд;
         this.голос = голос;
      }

      boolean всегда() {
         return this == АЛМАЗ || this == ИЗУМРУД;
      }
   }
}
