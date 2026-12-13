package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.food.Food;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meter;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.mind.Settings;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.wood.Axes;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1291;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1428;
import net.minecraft.class_1429;
import net.minecraft.class_1430;
import net.minecraft.class_1452;
import net.minecraft.class_1472;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_4174;
import net.minecraft.class_9334;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_2902.class_2903;

public final class Поесть implements Task {
   static final int RANK = 11;
   public static final double ЕСТ_НИЖЕ = 7.0;
   public static final double ДОБЫВАЕТ_НИЖЕ = 5.0;
   static final double ЗАПАС = 10.0;
   static final int ДОМ_ДАЛЬ = 64;
   static final int ДОМ_ДАЛЬ_С_КНОПКОЙ = 32;
   static final int ЗВЕРЬ_ДАЛЬ = 64;
   static final int ЗВЕРЬ_ДАЛЬ_С_КНОПКОЙ = 16;
   static final double ТЫ_ДАЛЬ = 64.0;
   static final double КРИКНУТЬ_БЛИЖЕ = 10.0;
   static final int ЖДЁТ_ОТВЕТА = 30;
   static final double ЖДЁТ_ИДЯ = 3.0;
   static final int ЖДЁТ_ПЕРВЫЙ = 10;
   static final int МЯСО_БРОСИТЬ = 100;
   static final double ИЗ_ВОДЫ = 4.0;
   static final int ПЛАН_КАЖДЫЕ = 20;
   static final int ИДТИ_ДОЛЬШЕ = 1200;
   static final int ГНАТЬСЯ_ДОЛЬШЕ = 600;
   static final long НЕ_ДОСТАТЬ = 1200L;
   static final int ПОДБИРАТЬ = 400;
   static final double ДОБЫЧА_ДАЛЬ = 8.0;
   static final double ДОСТАТЬ = 2.6;
   static final int УДАР_КАЖДЫЕ = 12;
   static final int ЗАГОН_ДАЛЬ = 16;
   static final int ЗАГОН_КЛЕТОК = 400;
   static final int У_СУНДУКА = 10;
   static final String ХОЧУ = "голод: охота";
   private ДомЖителя.Сундук чужой;
   private long чужойС;
   private boolean сказалЧужой;
   private final Map<Long, Long> чужиеНедостать = new HashMap<>();
   static final long НАВЕРХ_СНОВА = 1200L;
   private long наверхНеДо;
   static final double ОБХОД_БЕЗ_ТЕБЯ = 64.0;
   static final double ОБХОД_С_ТОБОЙ = 48.0;
   static final int ОБХОД_ТОЧЕК = 8;
   static final int ОБХОД_ДО_ТОЧКИ = 600;
   public static final double ДОМОЙ_НИЖЕ = 3.0;
   static final int ДАЛЕКО_ДОЛЬШЕ = 6000;
   static final double ПРИШЁЛ = 48.0;
   private Поесть.План план = Поесть.План.НИЧЕГО;
   private long планДо;
   private Поесть.Шаг шаг = Поесть.Шаг.ЕСТ;
   private boolean кончил;
   private long шагС;
   private class_2338 сундук;
   private class_2338 открыт;
   private boolean взял;
   private long паузаДо;
   private class_1429 зверь;
   private class_243 гдеУбил;
   private boolean охотился;
   private boolean убратьТопор;
   private long готовВ;
   private int неДошёл;
   private long уБерегаС = -1L;
   static final int У_БЕРЕГА = 40;
   private class_2338 куда;
   private long послалВ;
   private class_3222 ты;
   private boolean спросил;
   private boolean рядомПросить;
   private double ближеВсего;
   private long ближеС = -1L;
   static final long НЕ_БЛИЖЕ_ТИКОВ = 300L;
   private long спросилВ;
   private long ждатьДо;
   private long взятоДо;
   private final List<BoryaEntity.Подобрал> разом = new ArrayList<>();
   private long разомС;
   static final long ЖДЁТ_РАЗОМ = 80L;
   private boolean напомнил;
   private boolean благодарить;
   private boolean своё;
   private final Object охотаЧья = new Object();
   private final Map<UUID, class_1542> добыча = new HashMap<>();
   private final Map<UUID, Map<class_1792, Integer>> былоУТебя = new HashMap<>();
   static final double ПОДОБРАЛ_ТЫ = 3.0;
   static final long ДУЕТСЯ = 1200L;
   private class_243 обходС;
   private class_3222 обходТы;
   private double обходУгол;
   private int обходТочка;
   private long точкаС;
   private class_2338 точкаКуда;
   private double точкаБыло;
   private long точкаПровер;
   private class_3222 кТебе;
   private Object взгляд;
   private int trip = -1;
   private class_2338 послан;
   private final Map<UUID, Long> недостать = new HashMap<>();
   private final Set<UUID> вВоде = new HashSet<>();
   private final Map<UUID, Поесть.Загон> загоны = new HashMap<>();
   private class_1799 еда = class_1799.field_8037;
   private class_1799 костюм = class_1799.field_8037;
   private boolean вРуке;
   private int пауза;
   private int ждал;
   private int жевал;
   private int жевать;
   private boolean кБрошеннойШёл;
   private long кБрошеннойПослал;
   private boolean уходилСКнопки;
   private long золотоВ;
   private long отдалСвоюВ;
   private long бурчитВ;
   static final int ЗАКАЗ_ДОЛЬШЕ = 12000;
   private long заказС = -1L;
   private Map<class_1792, Integer> едаДоЗаказа = Map.of();
   private int заказЦель;
   private int заказКругов;
   private boolean обходШире;
   private int отложено;
   private class_3222 отложеноКому;
   private long отложеноС;
   private static final Pattern СЛОВО_ОТДАТЬ = Pattern.compile("(^|[^а-яё])(держи|на|вот|бери|возьми|угощайся|забери)([^а-яё]|$)");
   private boolean елСам;
   private long отдатьС;
   private long кинутьВ;
   private boolean далеко;
   private boolean приВстрече;
   private long приВстречеДля;
   static final double ПРИ_ВСТРЕЧЕ_ДАЛЬ = 60.0;
   private class_243 заказГдеТы;
   private double ближеК = Double.MAX_VALUE;
   private long ближеВ;
   private class_2960 просьба;
   private long просьбаДо;
   private static final Set<class_1792> СЫРОЕ = Set.of(
      class_1802.field_8046,
      class_1802.field_8389,
      class_1802.field_8748,
      class_1802.field_8726,
      class_1802.field_8504,
      class_1802.field_8429,
      class_1802.field_8209
   );
   private class_1799 назад = class_1799.field_8037;
   private class_3222 кому;
   private long назадС;

   public boolean просит() {
      return this.шаг == Поесть.Шаг.ПРОСИТ;
   }

   private boolean неБлиже(BoryaEntity who, class_3222 ты, long сейчас) {
      double d = who.method_5739(ты);
      if (this.ближеС >= 0L && !(d < this.ближеВсего - 1.0)) {
         if (сейчас - this.ближеС >= 300L && (!(d <= 3.0) || !Sights.видитТебя(who, ты))) {
            if (!Теснота.подЗемлёй(who.method_73183(), who.method_24515()) && !Теснота.подЗемлёй(who.method_73183(), ты.method_24515())) {
               return false;
            } else {
               this.ближеС = сейчас;
               McFriend.LOGGER.info("Боря: голоден — {} с не ближе к тебе ({} бл), под землёй: переношусь к тебе", 15L, String.format(Locale.ROOT, "%.0f", d));
               return true;
            }
         } else {
            return false;
         }
      } else {
         this.ближеВсего = d;
         this.ближеС = сейчас;
         return false;
      }
   }

   @Override
   public String name() {
      return "Поесть";
   }

   @Override
   public int rank() {
      return 11;
   }

   @Override
   public String doing() {
      return switch (this.шаг) {
         case ЕСТ -> "ест";
         case К_СУНДУКУ, СУНДУК -> this.чужой != null ? "ворует еду в доме жителя" : "за едой в сундук";
         case ОХОТА -> "охотится";
         case ПОДБИРАЕТ -> "подбирает добычу";
         case ПРОСИТ -> "просит еду";
         case ОБХОДИТ -> "обходит округу, ищет зверя";
         case ДОМОЙ -> "идёт домой за едой";
         case К_ТЕБЕ -> "идёт к тебе за едой";
         case ОТДАЁТ -> "несёт тебе еду";
         case НАВЕРХ -> "выбирается наверх за едой";
      };
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир && !who.погиб() && !who.вОбмороке() && !who.method_6113()) {
         double сыт = сытость(who);
         this.отложенное(who);
         this.попутно(who, мир, сыт);
         if (who.голод().кусочекДали() != null) {
            return true;
         } else if (who.найдиЕды() != null && (сыт >= 7.0 || сыт >= 5.0 && выбрать(who, сыт).method_7960())) {
            return this.заказ(who, мир);
         } else if (сыт >= 7.0) {
            return false;
         } else if (!выбрать(who, сыт).method_7960()) {
            return true;
         } else if (сыт >= 5.0) {
            return false;
         } else if (Ягоды.голодКЯгодам(who, мир)) {
            return false;
         } else {
            long сейчас = мир.method_75260();
            if (сейчас >= this.планДо) {
               this.планДо = сейчас + 20L;
               this.план = this.спланировать(who, мир, сыт);
               who.голод().некуда(this.план == Поесть.План.НИЧЕГО && !who.вПутиДомой());
            }

            return this.план != Поесть.План.НИЧЕГО;
         }
      } else {
         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      class_3218 мир = (class_3218)who.method_73183();
      this.кончил = false;
      this.шагС = мир.method_75260();
      this.рядомПросить = false;
      this.ближеС = -1L;
      this.открыт = null;
      this.взял = false;
      this.гдеУбил = null;
      this.охотился = false;
      this.убратьТопор = false;
      this.куда = null;
      this.неДошёл = 0;
      this.уБерегаС = -1L;
      this.послалВ = -4611686018427387904L;
      this.спросил = false;
      this.взятоДо = who.подобрал() != null ? who.подобрал().когда() : Long.MIN_VALUE;
      this.разом.clear();
      this.напомнил = false;
      this.благодарить = false;
      this.своё = false;
      this.добыча.clear();
      this.былоУТебя.clear();
      this.trip = -1;
      this.послан = null;
      this.уходилСКнопки = false;
      double сыт = сытость(who);
      BoryaEntity.Подобрал кусочек = who.голод().взятьКусочек();
      if (кусочек != null) {
         class_1799 вМешке = вМешке(who, кусочек.что());
         if (!вМешке.method_7960()) {
            this.благодарить = true;
            this.начатьЕсть(who, вМешке);
            McFriend.LOGGER.info("Боря: ем, что ты дал на «дашь откусить?» — {}", вМешке.method_7964().getString());
         } else {
            Remark.сказать(who, Lines.ЕДА_СПАСИБО, null);
            this.кончил = true;
         }
      } else {
         class_1799 своё = выбрать(who, сыт);
         if (своё.method_7960() || who.найдиЕды() != null && !(сыт < 7.0)) {
            this.отдатьС = 0L;
            this.кинутьВ = 0L;
            switch (this.план) {
               case СУНДУК:
                  this.шаг = Поесть.Шаг.К_СУНДУКУ;
                  this.ухожу(who);
                  break;
               case ОХОТА:
                  this.шаг = Поесть.Шаг.ОХОТА;
                  this.ухожу(who);
                  this.взятьОружие(who);
                  if (!who.switched("ходить за мной")) {
                     Remark.сказать(who, Lines.ЕДА_ОХОТА, this.охотаЧья, Set.of("охота"));
                  }
                  break;
               case ПРОСИТЬ:
                  this.шаг = Поесть.Шаг.ПРОСИТ;
                  break;
               case ОБХОД:
                  this.шаг = Поесть.Шаг.ОБХОДИТ;
                  this.начатьОбход(who, мир);
                  break;
               case ДОМОЙ:
                  this.шаг = Поесть.Шаг.ДОМОЙ;
                  Remark.сказать(who, Lines.ЕДА_ДОМОЙ, null);
                  break;
               case К_ТЕБЕ:
                  this.шаг = Поесть.Шаг.К_ТЕБЕ;
                  this.просить(Lines.ЕДА_ПРИШЁЛ, мир.method_75260() + 6000L);
                  break;
               case ОТДАТЬ:
                  this.шаг = Поесть.Шаг.ОТДАЁТ;
                  break;
               case ДЕРЕВНЯ:
                  this.сундук = this.чужой.где();
                  this.шаг = Поесть.Шаг.К_СУНДУКУ;
                  this.чужойС = мир.method_75260();
                  this.сказалЧужой = false;
                  this.ухожу(who);
                  McFriend.LOGGER
                     .info(
                        "Боря: голоден, еды нигде нет — иду в дом жителя к сундуку {}{}",
                        this.сундук.method_23854(),
                        this.чужой.твой() ? " (сундук поставил игрок)" : ""
                     );
                  break;
               case НАВЕРХ:
                  this.шаг = Поесть.Шаг.НАВЕРХ;
                  break;
               default:
                  this.кончил = true;
            }

            McFriend.LOGGER.info("Боря: голоден, сытость {} — {}", String.format(Locale.ROOT, "%.1f", сыт), this.doing());
         } else {
            this.начатьЕсть(who, своё);
         }
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && who.method_73183() instanceof class_3218 мир) {
         long var5 = мир.method_75260();
         this.показ(who, var5);
         this.отложенное(who);
         if (this.шаг != Поесть.Шаг.ПРОСИТ && who.подобрал() != null) {
            this.взятоДо = Math.max(this.взятоДо, who.подобрал().когда());
         }

         if (!this.ищетСебе(who) || !this.кБрошенному(who, мир, var5)) {
            if (this.чужой == null || !this.изДеревни(who, мир, var5)) {
               if (who.найдиЕды() != null && who.найдиЕдыПозвал() && this.шаг != Поесть.Шаг.ОТДАЁТ && this.шаг != Поесть.Шаг.ЕСТ) {
                  McFriend.LOGGER.info("Боря: «Найди еды» — ты позвал, бросаю «{}», несу тебе, что добыл", this.doing());
                  if (this.trip >= 0 && who.trip() == this.trip) {
                     who.stop();
                  }

                  this.trip = -1;
                  this.шаг = Поесть.Шаг.ОТДАЁТ;
                  this.отдатьС = 0L;
                  this.кинутьВ = 0L;
               }

               switch (this.шаг) {
                  case ЕСТ:
                     this.есть(who);
                     break;
                  case К_СУНДУКУ:
                  case СУНДУК:
                     this.кСундуку(who, мир, var5);
                     break;
                  case ОХОТА:
                     this.охота(who, мир, var5);
                     break;
                  case ПОДБИРАЕТ:
                     this.подбирать(who, мир, var5);
                     break;
                  case ПРОСИТ:
                     this.просить(who, мир, var5);
                     break;
                  case ОБХОДИТ:
                     this.обходить(who, мир, var5);
                     break;
                  case ДОМОЙ:
                     this.домой(who, мир, var5);
                     break;
                  case К_ТЕБЕ:
                     this.кТебе(who, мир, var5);
                     break;
                  case ОТДАЁТ:
                     this.отдать(who, мир, var5);
                     break;
                  case НАВЕРХ:
                     this.наверх(who, мир, var5);
               }
            }
         }
      }
   }

   boolean ищетСебе(BoryaEntity who) {
      return (
            this.шаг == Поесть.Шаг.ОХОТА
               || this.шаг == Поесть.Шаг.ОБХОДИТ
               || this.шаг == Поесть.Шаг.К_СУНДУКУ
               || this.шаг == Поесть.Шаг.СУНДУК
               || this.шаг == Поесть.Шаг.ДОМОЙ
               || this.шаг == Поесть.Шаг.К_ТЕБЕ
               || this.шаг == Поесть.Шаг.НАВЕРХ
         )
         && (who.найдиЕды() == null || сытость(who) < 7.0);
   }

   private boolean кБрошенному(BoryaEntity who, class_3218 мир, long сейчас) {
      if (this.кБрошеннойШёл) {
         class_1799 своё = выбрать(who, сытость(who));
         if (!своё.method_7960()) {
            this.кБрошеннойШёл = false;
            McFriend.LOGGER.info("Боря: голоден, искал еду — поднял, что ты кинул: ем {}", своё.method_7964().getString());
            this.начатьЕсть(who, своё);
            return true;
         }
      }

      class_1542 вещь = null;

      for (class_1542 e : мир.method_8390(
         class_1542.class,
         who.method_5829().method_1014(8.0),
         ex -> ex.method_5805() && ex.method_24921() instanceof class_3222 && Pickup.лежит(ex) && !who.цветокМусор(ex) && можноИзРук(ex.method_6983())
      )) {
         if (вещь == null || e.method_5858(who) < вещь.method_5858(who)) {
            вещь = e;
         }
      }

      if (вещь == null) {
         if (this.кБрошеннойШёл) {
            this.кБрошеннойШёл = false;
            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
               this.trip = -1;
            }
         }

         return false;
      } else {
         if (!this.кБрошеннойШёл) {
            McFriend.LOGGER.info("Боря: голоден, ищу еду — ты кинул {}, беру", вещь.method_6983().method_7964().getString());
         }

         this.кБрошеннойШёл = true;
         this.смотреть(who, вещь);
         if (Pickup.достаёт(who, вещь)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
               this.trip = -1;
            }

            if (вещь.method_6977()) {
               вещь.method_6975();
            }

            who.притянуть(вещь);
            return true;
         } else {
            if (сейчас - this.кБрошеннойПослал >= 20L || who.цельХода() == null) {
               this.кБрошеннойПослал = сейчас;
               if (who.sendTo(вещь.method_24515())) {
                  this.trip = who.trip();
               }
            }

            return true;
         }
      }
   }

   private boolean изДеревни(BoryaEntity who, class_3218 мир, long сейчас) {
      if (!who.switched("ходить за мной")) {
         return false;
      } else if (сейчас - this.чужойС > 600L) {
         McFriend.LOGGER.info("Боря: в доме жителя уже 30 с — бросаю, к тебе");
         this.кончил = true;
         return true;
      } else if (ДомЖителя.злыеРядом(мир, who.method_73189())) {
         McFriend.LOGGER.info("Боря: в деревне злой — бросаю поход за едой, к тебе");
         ДомЖителя.кТебе(who);
         this.кончил = true;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.вРуке) {
         who.method_6021();
      }

      if (this.уходилСКнопки && who.switched("ходить за мной")) {
         who.заМнойОтсюда(null, 0L);
         McFriend.LOGGER.info("Боря: с «Иди за мной» ходил есть — полминуты стоянки считаю заново");
      }

      this.уходилСКнопки = false;
      this.чужой = null;
      this.снять(who);
      this.отдатьНазад(who);
      this.обходШире = false;
      who.голод().неЖдать();
      this.спросил = false;
      if (this.открыт != null && who.method_73183() instanceof class_3218 мир) {
         Box.close(мир, this.открыт);
      }

      this.открыт = null;
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      this.trip = -1;
      who.hurry(false);
      who.догоняет(false);
      who.вплавь(false);
      who.строить(false);
      who.неХочу("голод: охота");
      this.смотреть(who, null);
      if (this.убратьТопор) {
         class_1799 рука = who.method_6047();
         if (Axes.ступень(рука) > 0) {
            who.method_6122(class_1268.field_5808, who.stow(рука));
         }

         this.убратьТопор = false;
      }

      this.планДо = 0L;
      this.зверь = null;
      this.ты = null;
   }

   private Поесть.План спланировать(BoryaEntity who, class_3218 мир, double сыт) {
      Поесть.План п = this.выбратьПлан(who, мир, сыт);
      return this.сперваНаверх(who, мир, п) ? Поесть.План.НАВЕРХ : п;
   }

   private boolean сперваНаверх(BoryaEntity who, class_3218 мир, Поесть.План п) {
      return (п == Поесть.План.СУНДУК || п == Поесть.План.ДЕРЕВНЯ || п == Поесть.План.ОХОТА || п == Поесть.План.ОБХОД || п == Поесть.План.ДОМОЙ)
         && мир.method_75260() >= this.наверхНеДо
         && !WalkerEntity.выбрался(мир, who.method_24515())
         && !who.шахта().глубоко(who);
   }

   private Поесть.План выбратьПлан(BoryaEntity who, class_3218 мир, double сыт) {
      this.сундук = null;
      this.зверь = null;
      this.ты = null;
      this.чужой = null;
      if (!свободен(who, сыт)) {
         return Поесть.План.НИЧЕГО;
      } else if (who.шахта().глубоко(who)) {
         this.ты = кого(who, мир, мир.method_75260());
         return this.ты != null ? Поесть.План.ПРОСИТЬ : Поесть.План.НИЧЕГО;
      } else if (who.вПутиДомой()) {
         if (можноОхотиться(who, мир, сыт)) {
            this.зверь = this.найтиЗверя(who, мир, 16, мир.method_75260());
            if (this.зверь != null) {
               return Поесть.План.ОХОТА;
            }
         }

         return Поесть.План.НИЧЕГО;
      } else {
         boolean кнопка = who.switched("ходить за мной");
         long сейчас = мир.method_75260();
         this.сундук = сундукСЕдой(who, мир, кнопка ? 32 : 64);
         if (this.сундук != null) {
            return Поесть.План.СУНДУК;
         } else {
            class_3222 ты = кого(who, мир, сейчас);
            if (ты != null && who.погода().снаружиДождь() && (!who.погода().вУкрытии() || ты.method_5739(who) > 6.0)) {
               ты = null;
            }

            if (ты != null && who.голод().сразуПросит()) {
               this.ты = ты;
               this.просить(Lines.ЕДА_ЛЕНЬ, сейчас + 600L);
               return Поесть.План.ПРОСИТЬ;
            } else {
               boolean охота = можноОхотиться(who, мир, сыт);
               if (охота) {
                  this.зверь = this.найтиЗверя(who, мир, кнопка ? 16 : 64, сейчас);
                  if (this.зверь != null) {
                     return Поесть.План.ОХОТА;
                  }
               }

               if (кнопка) {
                  if (this.вДеревню(who, мир, true, сейчас)) {
                     return Поесть.План.ДЕРЕВНЯ;
                  } else {
                     this.ты = ты;
                     return ты != null ? Поесть.План.ПРОСИТЬ : Поесть.План.НИЧЕГО;
                  }
               } else {
                  class_3222 рядом = рядом(who, мир);
                  HomeMemory.Дом дом = who.дом().дом();
                  if (рядом == null && сыт < 3.0) {
                     if (this.вДеревню(who, мир, false, сейчас)) {
                        return Поесть.План.ДЕРЕВНЯ;
                     }

                     if (дом != null && вдалиОтДома(who)) {
                        return Поесть.План.ДОМОЙ;
                     }

                     if (дом == null) {
                        this.кТебе = ктоНибудь(who, мир);
                        if (this.кТебе != null) {
                           return Поесть.План.К_ТЕБЕ;
                        }
                     }
                  }

                  if (охота && !who.голод().обошёлНедавно(сейчас) && !who.method_5752().contains("голод_без_обхода")) {
                     return Поесть.План.ОБХОД;
                  } else if (this.вДеревню(who, мир, false, сейчас)) {
                     return Поесть.План.ДЕРЕВНЯ;
                  } else if (ты != null) {
                     this.ты = ты;
                     return Поесть.План.ПРОСИТЬ;
                  } else {
                     if (рядом == null && охота) {
                        this.кТебе = ктоНибудь(who, мир);
                        if (this.кТебе != null) {
                           return Поесть.План.К_ТЕБЕ;
                        }
                     }

                     return Поесть.План.НИЧЕГО;
                  }
               }
            }
         }
      }
   }

   private boolean вДеревню(BoryaEntity who, class_3218 мир, boolean кнопка, long сейчас) {
      this.чужой = ДомЖителя.найти(who, мир, кнопка, this.чужиеНедостать, сейчас);
      return this.чужой != null;
   }

   private static boolean вдалиОтДома(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом == null || Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z()) > 64.0;
   }

   static class_3222 рядом(BoryaEntity who, class_3218 мир) {
      if (who.шахта().тыНедоступен()) {
         return null;
      } else {
         class_3222 ближний = null;
         double ближе = 4096.0;

         for (class_3222 п : мир.method_18456()) {
            double d = п.method_5858(who);
            if (п.method_5805() && !п.method_7325() && d <= ближе) {
               ближний = п;
               ближе = d;
            }
         }

         return ближний;
      }
   }

   private static class_3222 ктоНибудь(BoryaEntity who, class_3218 мир) {
      if (who.шахта().тыНедоступен()) {
         return null;
      } else {
         class_3222 ближний = null;
         double ближе = Double.MAX_VALUE;

         for (class_3222 п : мир.method_18456()) {
            double d = п.method_5858(who);
            if (п.method_5805() && !п.method_7325() && d < ближе) {
               ближний = п;
               ближе = d;
            }
         }

         return ближний;
      }
   }

   private static boolean можноОхотиться(BoryaEntity who, class_3218 мир, double сыт) {
      return сыт < 2.0 || !who.погода().снаружиДождь() && !Sleep.ночь(мир) && !Tiredness.устал(who);
   }

   private static boolean свободен(BoryaEntity who, double сыт) {
      Task дело = who.tasks().current();
      if (дело instanceof Поесть) {
         return true;
      } else if (Sleep.пораСпать(who)) {
         return false;
      } else {
         return дело != null
               && !(дело instanceof NothingToDo)
               && !(дело instanceof HomeIdle)
               && !(дело instanceof УВхода)
               && !(дело instanceof Follow)
               && !(дело instanceof Hide)
               && !(дело instanceof Блоки)
            ? сыт < (вдалиОтДома(who) ? 3.0 : 2.0)
            : true;
      }
   }

   private static class_3222 кого(BoryaEntity who, class_3218 мир, long сейчас) {
      if (!who.злится() && who.голод().можноПросить(who, сейчас) && !who.шахта().тыНедоступен()) {
         class_3222 ближний = null;
         double ближе = 4096.0;

         for (class_3222 п : мир.method_18456()) {
            if (п.method_5805() && !п.method_7325()) {
               double d = п.method_5858(who);
               if (d <= ближе) {
                  ближний = п;
                  ближе = d;
               }
            }
         }

         return ближний;
      } else {
         return null;
      }
   }

   private void ухожу(BoryaEntity who) {
      if (who.switched("ходить за мной")) {
         this.уходилСКнопки = true;
         if (!who.голод().ушёлСКнопки()) {
            who.голод().ушёлСКнопки(true);
            Remark.сказать(who, Lines.ЕДА_СХОЖУ, null);
         }
      }
   }

   static double сытость(BoryaEntity who) {
      return who.meters().value("сытость");
   }

   static boolean плохая(class_1799 s) {
      return !s.method_31574(class_1802.field_8726) && net.donila.friend.port.FoodEffects.hasAdverseEffect(s);
   }

   static boolean особая(class_1799 s) {
      return s.method_31574(class_1802.field_8463)
         || s.method_31574(class_1802.field_8367)
         || s.method_31574(class_1802.field_8071)
         || s.method_31574(class_1802.field_8233)
         || s.method_31574(class_1802.field_8766);
   }

   public static boolean можноСамому(class_1799 s) {
      return Food.edible(s) && !плохая(s) && !особая(s);
   }

   static boolean можноИзРук(class_1799 s) {
      return можноСамому(s) || s.method_31574(class_1802.field_8071);
   }

   public static class_1799 выбрать(BoryaEntity who, double сыт) {
      Meter сытость = who.meters().get("сытость");
      double место = (сытость == null ? 10.0 : сытость.max()) - сыт;
      class_1799 лучшая = class_1799.field_8037;
      double меньше = Double.MAX_VALUE;
      class_1263 мешок = who.bag();

      for (int i = 0; i < мешок.method_5439(); i++) {
         class_1799 s = мешок.method_5438(i);
         if (можноСамому(s)) {
            double даёт = Food.restores(s);
            if (даёт <= место && даёт < меньше) {
               лучшая = s;
               меньше = даёт;
            }
         }
      }

      return лучшая;
   }

   static double запас(BoryaEntity who) {
      double всего = 0.0;
      class_1263 мешок = who.bag();

      for (int i = 0; i < мешок.method_5439(); i++) {
         class_1799 s = мешок.method_5438(i);
         if (можноСамому(s)) {
            всего += Food.restores(s) * s.method_7947();
         }
      }

      return всего;
   }

   private void начатьЕсть(BoryaEntity who, class_1799 что) {
      this.шаг = Поесть.Шаг.ЕСТ;
      this.еда = что;
      this.просьба = null;
      if (who.найдиЕды() != null) {
         this.елСам = true;
         Remark.сказать(who, Lines.НАЙДИ_СЪЕЛ, null, Set.of("охота"));
      } else if (СЫРОЕ.contains(что.method_7909()) && who.method_59922().method_43057() < 0.3F) {
         Remark.сказать(who, Lines.ЕДА_СЫРОЕ, null);
      }

      this.вРуке = false;
      this.костюм = class_1799.field_8037;
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
         this.trip = -1;
      }

      class_1799 держал = who.method_6047();
      class_1799 неВлезло = держал.method_7960() ? class_1799.field_8037 : who.stow(держал);
      if (неВлезло.method_7960()) {
         this.костюм = что.method_46651(1);
         who.method_6122(class_1268.field_5808, this.костюм);
         who.method_5946(class_1304.field_6173, 0.0F);
         this.вРуке = true;
      } else {
         who.method_6122(class_1268.field_5808, неВлезло);
      }

      this.пауза = Settings.get().eatPause();
      this.ждал = 0;
      this.жевал = 0;
      this.жевать = Math.max(1, Food.chewTicks(что) - 1);
   }

   private void есть(BoryaEntity who) {
      if (this.еда.method_7960()) {
         this.снять(who);
         this.поел(who);
      } else if (this.ждал < this.пауза) {
         this.ждал++;
         if (this.ждал == this.пауза && this.вРуке) {
            who.method_6019(class_1268.field_5808);
         }
      } else if (++this.жевал >= this.жевать) {
         if (this.вРуке && !who.method_6115()) {
            this.снять(who);
            this.поел(who);
         } else {
            if (this.вРуке) {
               who.method_6021();
            }

            String имя = this.еда.method_7964().getString();
            double даёт = Food.eat(who.bag(), this.еда);
            Meter сытость = who.meters().get("сытость");
            if (сытость != null) {
               сытость.add(даёт);
            }

            who.усталость().поел(who);
            who.method_73183()
               .method_43128(null, who.method_23317(), who.method_23318(), who.method_23321(), class_3417.field_19149, class_3419.field_15254, 0.4F, 1.0F);
            McFriend.LOGGER
               .info(
                  "Боря: съел {} — сытости прибыло {}, теперь {}",
                  new Object[]{имя, String.format(Locale.ROOT, "%.1f", даёт), String.format(Locale.ROOT, "%.1f", сытость(who))}
               );
            this.снять(who);
            this.поел(who);
         }
      }
   }

   private void поел(BoryaEntity who) {
      double сыт = сытость(who);
      if (this.благодарить) {
         this.благодарить = false;
         Remark.сказать(who, this.своё ? Lines.ЕДА_МОЁ_СПАСИБО : Lines.ЕДА_СПАСИБО, null);
      }

      if (сыт >= 5.0 && who.голод().ушёлСКнопки()) {
         who.голод().ушёлСКнопки(false);
         who.голод().поелСКнопки(who.switched("ходить за мной"));
      }

      class_1799 ещё = сыт < 7.0 ? выбрать(who, сыт) : class_1799.field_8037;
      if (!ещё.method_7960()) {
         this.начатьЕсть(who, ещё);
      } else if (!this.охотился || !(who.method_73183() instanceof class_3218 мир && this.охотаДальше(who, мир, мир.method_75260()))) {
         this.кончил = true;
      }
   }

   private void снять(BoryaEntity who) {
      this.еда = class_1799.field_8037;
      if (this.вРуке) {
         this.вРуке = false;
         if (who.method_6047() == this.костюм) {
            who.method_6122(class_1268.field_5808, class_1799.field_8037);
            who.method_5946(class_1304.field_6173, 2.0F);
         } else {
            class_1263 мешок = who.bag();

            for (int i = 0; i < мешок.method_5439(); i++) {
               if (мешок.method_5438(i) == this.костюм) {
                  мешок.method_5447(i, class_1799.field_8037);
                  break;
               }
            }
         }

         this.костюм = class_1799.field_8037;
      }
   }

   static class_2338 сундукСЕдой(BoryaEntity who, class_3218 мир, int даль) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && !(Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z()) > даль + 24)) {
         int cx = class_3532.method_15357(дом.x());
         int cz = class_3532.method_15357(дом.z());
         class_2338 лучший = null;
         double ближе = (double)даль * даль;

         for (class_2338 p : class_2338.method_10094(cx - 24, дом.низ() - 1, cz - 24, cx + 24, дом.верх() + 1, cz + 24)) {
            if (мир.method_8477(p) && мир.method_8320(p).method_26204() instanceof class_2281 && !Box.trapped(мир, p) && BoryaBed.вДоме(дом, p)) {
               double d = who.method_5707(class_243.method_24953(p));
               if (!(d > ближе)) {
                  class_1263 ящик = Box.at(мир, p);
                  if (ящик != null && Box.has(ящик, Поесть::можноСамому)) {
                     лучший = p.method_10062();
                     ближе = d;
                  }
               }
            }
         }

         return лучший;
      } else {
         return null;
      }
   }

   private void кСундуку(BoryaEntity who, class_3218 мир, long сейчас) {
      if (this.сундук == null) {
         this.кончил = true;
      } else if (this.шаг == Поесть.Шаг.К_СУНДУКУ) {
         if (this.подойти(who, this.сундук, 1.8)) {
            if (this.чужой != null && !this.чужой.твой() && !this.сказалЧужой) {
               this.сказалЧужой = true;
               Remark.сказать(who, Lines.ЕДА_ЖИТЕЛЬ, null);
            }

            who.stop();
            this.trip = -1;
            Box.open(мир, this.сундук);
            this.открыт = this.сундук;
            this.смотреть(who, class_243.method_24953(this.сундук));
            this.шаг = Поесть.Шаг.СУНДУК;
            this.паузаДо = сейчас + 10L;
         } else {
            if (this.чужой != null && сейчас - this.шагС > 300L) {
               McFriend.LOGGER.info("Боря: голоден — до сундука в доме жителя {} не дошёл за 15 с, 5 минут к нему не иду", this.сундук.method_23854());
               this.чужиеНедостать.put(this.сундук.method_10063(), сейчас + 6000L);
               this.кончил = true;
            } else if (сейчас - this.шагС > 1200L) {
               McFriend.LOGGER.info("Боря: голоден — до сундука {} не дошёл", this.сундук.method_23854());
               this.кончил = true;
            }
         }
      } else {
         this.смотреть(who, class_243.method_24953(this.сундук));
         if (сейчас >= this.паузаДо) {
            if (!this.взял) {
               this.взятьЕду(who, мир);
               who.method_6104(class_1268.field_5808);
               this.взял = true;
               this.паузаДо = сейчас + 10L;
            } else {
               Box.close(мир, this.сундук);
               this.открыт = null;
               this.смотреть(who, null);
               this.поел(who);
            }
         }
      }
   }

   private void взятьЕду(BoryaEntity who, class_3218 мир) {
      class_1263 ящик = Box.at(мир, this.сундук);
      if (ящик != null) {
         double есть = запас(who);
         List<Integer> места = new ArrayList<>();

         for (int i = 0; i < ящик.method_5439(); i++) {
            if (можноСамому(ящик.method_5438(i))) {
               места.add(i);
            }
         }

         места.sort(Comparator.comparingDouble(ix -> Food.restores(ящик.method_5438(ix))));
         int взял = 0;

         for (int ix : места) {
            class_1799 стопка;
            for (стопка = ящик.method_5438(ix); есть < 10.0 && !стопка.method_7960(); взял++) {
               class_1799 один = стопка.method_7971(1);
               if (!who.stow(один).method_7960()) {
                  стопка.method_7933(1);
                  есть = 10.0;
                  break;
               }

               есть += Food.restores(один);
            }

            ящик.method_5447(ix, стопка.method_7960() ? class_1799.field_8037 : стопка);
            if (есть >= 10.0) {
               break;
            }
         }

         ящик.method_5431();
         McFriend.LOGGER.info("Боря: голоден — взял из сундука {} шт. еды, в кармане на {} сытости", взял, String.format(Locale.ROOT, "%.1f", запас(who)));
      }
   }

   static boolean годится(class_1429 a) {
      class_1299<?> т = a.method_5864();
      return (т == class_1299.field_6085 || т == class_1299.field_6093 || т == class_1299.field_6132 || т == class_1299.field_6115)
         && a.method_5805()
         && !a.method_6109()
         && !a.method_16914()
         && !a.method_60953();
   }

   private class_1429 найтиЗверя(BoryaEntity who, class_3218 мир, int даль, long сейчас) {
      this.недостать.values().removeIf(до -> до < сейчас);
      this.загоны.values().removeIf(з -> з.до() < сейчас);
      class_1429 лучший = null;
      double ближе = (double)даль * даль;

      for (class_1429 a : мир.method_8390(class_1429.class, who.method_5829().method_1009(даль, 8.0, даль), Поесть::годится)) {
         double d = who.method_5858(a);
         if (this.вВоде.contains(a.method_5667())) {
            if (a.method_5799()) {
               continue;
            }

            this.вВоде.remove(a.method_5667());
         }

         if (!(d > ближе) && !this.недостать.containsKey(a.method_5667()) && !this.вЗагоне(мир, a, сейчас)) {
            лучший = a;
            ближе = d;
         }
      }

      return лучший;
   }

   private boolean вЗагоне(class_3218 мир, class_1429 a, long сейчас) {
      Поесть.Загон было = this.загоны.get(a.method_5667());
      if (было != null && было.где().method_19455(a.method_24515()) <= 2) {
         return было.да();
      } else {
         boolean да = загон(мир, a.method_24515());
         this.загоны.put(a.method_5667(), new Поесть.Загон(да, a.method_24515(), сейчас + 600L));
         McFriend.LOGGER
            .info(
               "Боря: голоден — {} {}: {}",
               new Object[]{a.method_5477().getString(), a.method_24515().method_23854(), да ? "в загоне, не трогаю" : "не в загоне"}
            );
         return да;
      }
   }

   static boolean загон(class_3218 мир, class_2338 старт) {
      ArrayDeque<class_2338> очередь = new ArrayDeque<>();
      Set<Long> были = new HashSet<>();
      очередь.add(старт);
      были.add(старт.method_10063());
      boolean забор = false;
      int клеток = 0;

      while (!очередь.isEmpty()) {
         class_2338 p = очередь.poll();
         if (Math.abs(p.method_10263() - старт.method_10263()) > 16 || Math.abs(p.method_10260() - старт.method_10260()) > 16 || ++клеток > 400) {
            return false;
         }

         for (class_2350 сторона : class_2353.field_11062) {
            class_2338 q = p.method_10093(сторона);
            if (были.add(q.method_10063())) {
               if (!мир.method_8477(q)) {
                  return true;
               }

               class_2680 ноги = мир.method_8320(q);
               if (заборный(ноги) || заборный(мир.method_8320(q.method_10084()))) {
                  забор = true;
               } else if (ноги.method_26220(мир, q).method_1110()) {
                  очередь.add(q);
               }
            }
         }
      }

      return забор;
   }

   private static boolean заборный(class_2680 s) {
      return s.method_26164(class_3481.field_16584) || s.method_26164(class_3481.field_15504) || s.method_26164(class_3481.field_25147);
   }

   private void взятьОружие(BoryaEntity who) {
      if (!Снаряжение.лучшийМеч(who).method_7960()) {
         who.снаряжение().достатьМеч(who, null);
      } else {
         class_1799 топор = Axes.лучший(who);
         if (!топор.method_7960() && топор != who.method_6047()) {
            class_1263 мешок = who.bag();

            for (int i = 0; i < мешок.method_5439(); i++) {
               if (мешок.method_5438(i) == топор) {
                  мешок.method_5447(i, who.method_6047());
                  who.method_6122(class_1268.field_5808, топор);
                  this.убратьТопор = true;
                  return;
               }
            }
         }
      }
   }

   private void охота(BoryaEntity who, class_3218 мир, long сейчас) {
      class_1429 з = this.зверь;
      if (з == null) {
         this.кончил = true;
      } else if (!з.method_5805()) {
         if (з.method_6065() == who) {
            McFriend.LOGGER.info("Боря: голоден — добыл {}", з.method_5477().getString());
            Remark.сказать(who, Lines.ЕДА_ДОБЫЛ, this.охотаЧья);
            this.ближеК = Double.MAX_VALUE;
            this.ближеВ = сейчас;
            this.гдеУбил = з.method_73189();
            this.шаг = Поесть.Шаг.ПОДБИРАЕТ;
            this.шагС = сейчас;
            class_243 там = this.гдеУбил;
            who.хочу("голод: охота", e -> e.method_73189().method_1025(там) < 64.0 && сОхоты(e.method_6983()), сейчас + 400L + 40L);
         } else {
            this.зверь = null;
            if (!this.охотаДальше(who, мир, сейчас)) {
               this.кончил = true;
            }
         }
      } else if (сейчас - this.шагС > 600L) {
         McFriend.LOGGER.info("Боря: голоден — {} не догнать, бросаю", з.method_5477().getString());
         Remark.сказать(who, Lines.ЕДА_УБЕЖАЛ, null);
         this.просить(Lines.ЕДА_ОХОТА_НЕ_ВЫШЛА, сейчас + 600L);
         this.недостать.put(з.method_5667(), сейчас + 1200L);
         this.кончил = true;
      } else {
         who.снаряжение().дерётся(who);
         this.смотреть(who, з);
         if (!(who.method_5739(з) > 2.6) && who.method_6057(з)) {
            this.неДошёл = 0;
            this.уБерегаС = -1L;
            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
               this.trip = -1;
            }

            if (сейчас >= this.готовВ) {
               this.ударить(who, з, сейчас);
            }
         } else {
            this.догнать(who, мир, з, сейчас);
         }
      }
   }

   private void догнать(BoryaEntity who, class_3218 мир, class_1429 з, long сейчас) {
      class_2338 там = з.method_24515();
      boolean ушёл = this.куда == null || там.method_10262(this.куда) > 2.25;
      boolean стоит = this.trip < 0 || who.trip() != this.trip;
      if (з.method_5799() && стоит && this.куда != null && !who.method_5799()) {
         this.trip = -1;
         if (this.уБерегаС < 0L) {
            this.уБерегаС = сейчас;
            McFriend.LOGGER
               .info("Боря: голоден — {} {} в воде, с берега не достаю, смотрю пару секунд", з.method_5477().getString(), з.method_24515().method_23854());
         }

         if (сейчас - this.уБерегаС >= 40L) {
            this.уБерегаС = -1L;
            McFriend.LOGGER
               .info(
                  "Боря: голоден — {} {} в воде, с берега не достать, бросаю, пока не выйдет на сушу",
                  з.method_5477().getString(),
                  з.method_24515().method_23854()
               );
            this.вВоде.add(з.method_5667());
            Remark.сказать(who, Lines.ЕДА_ЗВЕРЬ_В_ВОДЕ, null);
            if (!this.охотаДальше(who, мир, сейчас)) {
               this.кончил = true;
            }
         }
      } else {
         this.уБерегаС = -1L;
         if (this.trip >= 0 && who.trip() != this.trip) {
            this.trip = -1;
            if (з.method_5799()) {
               McFriend.LOGGER
                  .info(
                     "Боря: голоден — {} {} в воде, с берега не достать, бросаю, пока не выйдет на сушу",
                     з.method_5477().getString(),
                     з.method_24515().method_23854()
                  );
               this.вВоде.add(з.method_5667());
               Remark.сказать(who, Lines.ЕДА_ЗВЕРЬ_В_ВОДЕ, null);
               if (!this.охотаДальше(who, мир, сейчас)) {
                  this.кончил = true;
               }

               return;
            }

            if (!ушёл && ++this.неДошёл >= 2) {
               McFriend.LOGGER.info("Боря: голоден — до {} {} не дойти, бросаю", з.method_5477().getString(), там.method_23854());
               this.неДостать(who, з, сейчас);
               this.недостать.put(з.method_5667(), сейчас + 1200L);
               if (!this.охотаДальше(who, мир, сейчас)) {
                  this.кончил = true;
               }

               return;
            }

            ушёл = true;
         }

         if (ушёл && сейчас - this.послалВ >= 10L) {
            this.послалВ = сейчас;
            this.куда = там;
            who.hurry(true);
            who.вплавь(false);
            who.строить(з.method_23318() - who.method_23318() >= 1.0);
            who.догоняет(who.method_5739(з) > 6.0);
            if (who.sendTo(там)) {
               this.trip = who.trip();
            }
         }
      }
   }

   private class_3222 ктоЗабрал(class_3218 мир, List<class_1542> лежит) {
      class_3222 забрал = null;
      Set<UUID> есть = new HashSet<>();

      for (class_1542 e : лежит) {
         есть.add(e.method_5667());
      }

      Iterator<Entry<UUID, class_1542>> it = this.добыча.entrySet().iterator();

      while (it.hasNext()) {
         Entry<UUID, class_1542> было = it.next();
         if (!есть.contains(было.getKey())) {
            it.remove();
            class_1542 e = было.getValue();
            if (забрал == null) {
               class_1792 что = e.method_6983().method_7909();

               for (class_3222 ты : мир.method_18456()) {
                  Map<class_1792, Integer> было2 = this.былоУТебя.get(ты.method_5667());
                  if (!ты.method_7325()
                     && ты.method_73189().method_1022(e.method_73189()) <= 3.0
                     && было2 != null
                     && ты.method_31548().method_18861(что) > было2.getOrDefault(что, 0)) {
                     забрал = ты;
                     break;
                  }
               }
            }
         }
      }

      for (class_1542 e : лежит) {
         if (this.добыча.putIfAbsent(e.method_5667(), e) == null) {
            class_1792 что = e.method_6983().method_7909();

            for (class_3222 тыx : мир.method_18456()) {
               if (тыx.method_5739(e) <= 32.0) {
                  this.былоУТебя.computeIfAbsent(тыx.method_5667(), к -> new HashMap<>()).putIfAbsent(что, тыx.method_31548().method_18861(что));
               }
            }
         }
      }

      return забрал;
   }

   private void ударить(BoryaEntity who, class_1429 з, long сейчас) {
      this.готовВ = сейчас + 12L;
      who.method_6104(class_1268.field_5808);
      class_1799 рука = who.method_6047();
      boolean оружием = Снаряжение.ступеньМеча(рука) > 0 || Axes.ступень(рука) > 0;
      float сила = оружием ? Снаряжение.урон(рука, з) : 2.0F;
      if (з.method_64420(who.method_48923().method_48812(who), сила)) {
         who.method_6114(з);
         who.method_5783(оружием ? class_3417.field_14840 : class_3417.field_14625, 1.0F, 1.0F);
         if (оружием) {
            рука.method_7970(1, who, class_1304.field_6173);
         }
      }
   }

   static boolean сОхоты(class_1799 s) {
      return s.method_57826(class_9334.field_50075)
         || s.method_31574(class_1802.field_8745)
         || s.method_31574(class_1802.field_8153)
         || s.method_31573(class_3489.field_15544);
   }

   private void подбирать(BoryaEntity who, class_3218 мир, long сейчас) {
      List<class_1542> лежит = мир.method_8390(
         class_1542.class, new class_238(class_2338.method_49638(this.гдеУбил)).method_1014(8.0), ex -> ex.method_5805() && сОхоты(ex.method_6983())
      );
      class_3222 забрал = this.ктоЗабрал(мир, лежит);
      if (забрал != null) {
         McFriend.LOGGER.info("Боря: голоден — ты подобрал мою добычу, прошу назад");
         who.bubble().оборвать(this.охотаЧья);
         who.неХочу("голод: охота");
         this.смотреть(who, null);
         this.ты = забрал;
         this.своё = true;
         this.спросил = false;
         this.напомнил = false;
         this.шаг = Поесть.Шаг.ПРОСИТ;
         this.шагС = сейчас;
         this.добыча.clear();
         this.былоУТебя.clear();
      } else {
         boolean притянул = false;

         for (class_1542 e : лежит) {
            if (e.method_5805() && e.method_5799() && !Pickup.достаёт(who, e) && e.method_5739(who) <= 4.0 && who.method_6057(e) && who.притянуть(e)) {
               McFriend.LOGGER
                  .info(
                     "Боря: голоден — добыча {} на воде в {} бл: притянул к себе",
                     e.method_6983().method_7964().getString(),
                     String.format(Locale.ROOT, "%.1f", e.method_5739(who))
                  );
               притянул = true;
            }
         }

         if (притянул) {
            лежит = лежит.stream().filter(class_1297::method_5805).toList();
         }

         class_1542 ближайшее = лежит.stream().min(Comparator.comparingDouble(ex -> ex.method_5858(who))).orElse(null);
         if (ближайшее != null && !Pickup.достаёт(who, ближайшее)) {
            double д = ближайшее.method_5739(who);
            if (д < this.ближеК - 0.5) {
               this.ближеК = д;
               this.ближеВ = сейчас;
            } else if (сейчас - this.ближеВ > 100L) {
               McFriend.LOGGER
                  .info(
                     "Боря: голоден — к добыче {} не подойти 5 с, бросаю{}",
                     ближайшее.method_24515().method_23854(),
                     ближайшее.method_5799() ? " (в воде)" : ""
                  );
               if (ближайшее.method_5799()) {
                  Remark.сказать(who, Lines.ЕДА_МЯСО_В_ВОДЕ, null);
               }

               лежит = List.of();
            }
         }

         if (!лежит.isEmpty() && сейчас - this.шагС <= 400L) {
            class_1542 ближнее = лежит.get(0);

            for (class_1542 ex : лежит) {
               if (ex.method_5858(who) < ближнее.method_5858(who)) {
                  ближнее = ex;
               }
            }

            this.смотреть(who, ближнее);
            if (Pickup.достаёт(who, ближнее)) {
               if (this.trip >= 0 && who.trip() == this.trip) {
                  who.stop();
                  this.trip = -1;
               }
            } else {
               if (сейчас - this.послалВ >= 20L && (who.цельХода() == null || this.куда == null || ближнее.method_24515().method_10262(this.куда) > 2.25)) {
                  this.послалВ = сейчас;
                  this.куда = ближнее.method_24515();
                  if (who.sendTo(ближнее.method_24515())) {
                     this.trip = who.trip();
                  }
               }
            }
         } else {
            who.неХочу("голод: охота");
            this.смотреть(who, null);
            this.охотился = true;
            this.поел(who);
         }
      }
   }

   private boolean охотаДальше(BoryaEntity who, class_3218 мир, long сейчас) {
      if (!(запас(who) >= 10.0) && можноОхотиться(who, мир, сытость(who))) {
         class_1429 ещё = this.найтиЗверя(who, мир, who.switched("ходить за мной") ? 16 : 64, сейчас);
         if (ещё == null) {
            return false;
         } else {
            this.зверь = ещё;
            this.шаг = Поесть.Шаг.ОХОТА;
            this.шагС = сейчас;
            this.куда = null;
            this.неДошёл = 0;
            this.уБерегаС = -1L;
            this.trip = -1;
            this.взятьОружие(who);
            return true;
         }
      } else {
         return false;
      }
   }

   private void начатьОбход(BoryaEntity who, class_3218 мир) {
      this.обходТы = рядом(who, мир);
      this.обходС = this.обходТы != null ? this.обходТы.method_73189() : who.method_73189();
      class_243 к = who.method_73189().method_1020(this.обходС);
      this.обходУгол = к.method_37268() < 1.0 ? who.method_59922().method_43058() * Math.PI * 2.0 : Math.atan2(к.field_1350, к.field_1352);
      this.обходТочка = 0;
      this.trip = -1;
      McFriend.LOGGER.info("Боря: голоден — зверей в {} бл нет, обхожу округу {}", 64, this.обходТы != null ? "вокруг тебя" : "вокруг себя");
   }

   private void обходить(BoryaEntity who, class_3218 мир, long сейчас) {
      if (!this.зверьПоПути(who, мир, сейчас, false)) {
         if (this.обходТочка >= 8) {
            who.голод().обошёл(сейчас);
            McFriend.LOGGER.info("Боря: голоден — обошёл округу, зверей нет");
            this.просить(Lines.ЕДА_ОБОШЁЛ, сейчас + 600L);
            this.кончил = true;
         } else if (this.trip >= 0) {
            boolean идёт = who.trip() == this.trip;
            boolean далеко = this.обходТы != null
               && this.обходТы.method_5805()
               && this.обходТы.method_73183() == мир
               && who.method_5739(this.обходТы) > 64.0 * (this.обходШире ? 2.0 : 1.0);
            boolean стоит = false;
            if (идёт && сейчас - this.точкаПровер >= 60L) {
               double д = who.method_73189().method_1022(class_243.method_24955(this.точкаКуда));
               стоит = д > this.точкаБыло - 2.0;
               this.точкаБыло = д;
               this.точкаПровер = сейчас;
            }

            if (!идёт || далеко || стоит || сейчас - this.точкаС >= 600L) {
               if (идёт) {
                  who.stop();
               }

               if (далеко || стоит) {
                  McFriend.LOGGER
                     .info("Боря: голоден — обход: к точке {} {}, дальше", this.обходТочка + 1, далеко ? "ушёл бы от тебя дальше 64" : "не подойти");
               }

               this.trip = -1;
               this.обходТочка++;
            }
         } else {
            boolean вокругТебя = this.обходТы != null && this.обходТы.method_5805() && this.обходТы.method_73183() == мир;
            class_243 центр = вокругТебя ? this.обходТы.method_73189() : this.обходС;
            double радиус = (this.обходТы != null ? 48.0 : 64.0) * (this.обходШире ? 2.0 : 1.0);
            double угол = this.обходУгол + this.обходТочка * (Math.PI / 4);
            class_2338 куда = null;

            for (double r : new double[]{радиус, радиус - 12.0, радиус - 24.0, радиус + 12.0}) {
               куда = наЗемле(
                  мир, class_3532.method_15357(центр.field_1352 + Math.cos(угол) * r), class_3532.method_15357(центр.field_1350 + Math.sin(угол) * r)
               );
               if (куда != null) {
                  break;
               }
            }

            if (куда == null) {
               McFriend.LOGGER.info("Боря: голоден — обход: точка {} из {} в воде, в лаве или не загружена, дальше", this.обходТочка + 1, 8);
               this.обходТочка++;
            } else {
               McFriend.LOGGER.info("Боря: голоден — обход: точка {} из {}, {}", new Object[]{this.обходТочка + 1, 8, куда.method_23854()});
               who.hurry(false);
               who.вплавь(false);
               who.строить(false);
               if (who.sendTo(куда)) {
                  this.trip = who.trip();
                  this.точкаС = сейчас;
                  this.точкаКуда = куда;
                  this.точкаБыло = who.method_73189().method_1022(class_243.method_24955(куда));
                  this.точкаПровер = сейчас;
               } else {
                  this.обходТочка++;
               }
            }
         }
      }
   }

   private void домой(BoryaEntity who, class_3218 мир, long сейчас) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null || сейчас - this.шагС > 6000L || Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z()) <= 48.0) {
         this.кончил = true;
      } else if (!this.зверьПоПути(who, мир, сейчас, true)) {
         this.идтиДалеко(who, class_2338.method_49637(дом.x(), дом.низ() + 1, дом.z()), сейчас);
      }
   }

   private void кТебе(BoryaEntity who, class_3218 мир, long сейчас) {
      class_3222 ты = this.кТебе;
      if (ты == null
         || !ты.method_5805()
         || ты.method_73183() != мир
         || ты.method_7325()
         || сейчас - this.шагС > 6000L
         || who.method_5739(ты) <= 48.0
         || who.шахта().тыНедоступен()) {
         this.кончил = true;
      } else if (!this.зверьПоПути(who, мир, сейчас, true)) {
         this.идтиДалеко(who, ты.method_24515(), сейчас);
      }
   }

   private void идтиДалеко(BoryaEntity who, class_2338 куда, long сейчас) {
      boolean идёт = this.trip >= 0 && who.trip() == this.trip;
      if ((!идёт || this.куда != null && !(this.куда.method_10262(куда) < 64.0)) && сейчас - this.послалВ >= 40L) {
         this.послалВ = сейчас;
         this.куда = куда;
         who.hurry(true);
         who.вплавь(true);
         who.строить(false);
         if (who.sendTo(куда)) {
            this.trip = who.trip();
         }
      }
   }

   private boolean зверьПоПути(BoryaEntity who, class_3218 мир, long сейчас, boolean спешит) {
      if ((сейчас - this.шагС) % 20L == 0L && (можноОхотиться(who, мир, сытость(who)) || спешит && сытость(who) < 3.0)) {
         class_1429 з = this.найтиЗверя(who, мир, 64, сейчас);
         if (з == null) {
            return false;
         } else {
            McFriend.LOGGER.info("Боря: голоден — по пути нашёл {} {}, охочусь", з.method_5477().getString(), з.method_24515().method_23854());
            if (who.method_6057(з)) {
               Remark.сказать(who, Lines.ЕДА_ЗАМЕТИЛ, null);
            }

            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
            }

            this.зверь = з;
            this.шаг = Поесть.Шаг.ОХОТА;
            this.шагС = сейчас;
            this.куда = null;
            this.неДошёл = 0;
            this.trip = -1;
            this.ухожу(who);
            this.взятьОружие(who);
            return true;
         }
      } else {
         return false;
      }
   }

   private static class_2338 наЗемле(class_3218 мир, int x, int z) {
      class_2338 низ = new class_2338(x, мир.method_31607(), z);
      if (!мир.method_22340(низ)) {
         return null;
      } else {
         class_2338 ноги = new class_2338(x, мир.method_8624(class_2903.field_13203, x, z), z);
         return мир.method_8316(ноги).method_15769() && мир.method_8316(ноги.method_10074()).method_15769() && !Terrain.burning(мир, ноги.method_10074())
            ? ноги
            : null;
      }
   }

   private void просить(BoryaEntity who, class_3218 мир, long сейчас) {
      class_3222 ты = this.ты;
      if (ты == null || !ты.method_5805() || ты.method_73183() != мир || ты.method_7325()) {
         this.кончил = true;
      } else if (who.шахта().тыНедоступен()) {
         McFriend.LOGGER.info("Боря: голоден — ты в шахте, вниз просить не иду");
         who.голод().неЖдать();
         if (this.спросил) {
            who.голод().непросил();
         }

         this.кончил = true;
      } else {
         long до = this.взятоДо;

         for (BoryaEntity.Подобрал п : who.подобрано()) {
            if (п.когда() > this.взятоДо) {
               до = Math.max(до, п.когда());
               if (п.от() == ты) {
                  if (this.разом.isEmpty()) {
                     this.разомС = сейчас;
                  }

                  this.разом.add(п);
               }
            }
         }

         this.взятоДо = до;
         if (!this.разом.isEmpty()) {
            BoryaEntity.Подобрал ответ = ответ(this.разом);
            if (!можноИзРук(ответ.что()) && сейчас - this.разомС < 80L && едаВместе(who, мир, ты, this.разом, сейчас)) {
               this.ждать(who, мир, ты, сейчас);
               return;
            }

            if (this.разом.size() > 1) {
               McFriend.LOGGER
                  .info("Боря: голоден — ты кинул разом {} вещей: отвечаю на {}, прочее молча себе", this.разом.size(), ответ.что().method_7964().getString());
            }

            this.разом.clear();
            if (this.спросил
               || this.напомнил
               || можноИзРук(ответ.что())
               || ответ.что().method_31574(class_1802.field_8463)
               || ответ.что().method_31574(class_1802.field_8367)) {
               this.спросил = false;
               who.голод().неЖдать();
               this.дали(who, ты, ответ.что(), сейчас);
               return;
            }
         }

         if (!this.спросил) {
            double d = who.method_5739(ты);
            if (!(d > 80.0) && сейчас - this.шагС <= 1200L) {
               if (d <= 10.0) {
                  this.рядомПросить = true;
               } else if (d > 16.0) {
                  this.рядомПросить = false;
               }

               if (this.неБлиже(who, ты, сейчас) && Teleport.кТебеНетДороги(who, ты, "голоден, иду просить еду")) {
                  this.ближеС = -1L;
               } else if (!this.рядомПросить) {
                  this.подойти(who, ты.method_24515(), 3.0);
               } else if (!Sights.видитТебя(who, ты)) {
                  class_2338 откуда = Sights.откудаВидно(who, ты);
                  this.подойти(who, откуда != null ? откуда : ты.method_24515(), откуда != null ? 1.0 : 3.0);
               } else {
                  if (this.trip >= 0 && who.trip() == this.trip) {
                     who.stop();
                     this.trip = -1;
                  }

                  this.смотреть(who, ты);
                  if (!who.bubble().говорит() || сейчас - this.шагС >= 100L) {
                     class_2960 вид = this.своё ? Lines.ЕДА_МОЁ : (this.напомнил ? Lines.ЕДА_НАПОМНИТЬ : this.просьба(who, сейчас));
                     if (!Remark.сказать(who, вид, this)) {
                        who.bubble().сказать(фраза(who, вид), "спокойно", this);
                     }

                     this.спросил = true;
                     this.спросилВ = сейчас;
                     this.ждатьДо = сейчас + (this.напомнил ? 30 : 10) * 20L;
                     who.голод().ждать(ты.method_5667());
                     who.голод().попросил(сейчас);
                     McFriend.LOGGER.info("Боря: голоден — прошу у тебя еду ({}), жду ответа колесом", вид.method_12832());
                  }
               }
            } else {
               this.кончил = true;
            }
         } else if (who.погода().снаружиДождь() && !who.погода().вУкрытии()) {
            McFriend.LOGGER.info("Боря: голоден — пошёл дождь, ждать ответа не стал, прячусь");
            who.голод().неЖдать();
            who.голод().непросил();
            this.кончил = true;
         } else {
            boolean нет = who.голод().ответилНет();
            if (!нет && сейчас <= this.ждатьДо) {
               this.ждать(who, мир, ты, сейчас);
            } else if (!нет && !this.напомнил && !this.своё) {
               McFriend.LOGGER.info("Боря: голоден — ты промолчал, напоминаю");
               this.напомнил = true;
               this.спросил = false;
               this.шагС = сейчас - 100L;
            } else {
               McFriend.LOGGER.info("Боря: голоден — ты {}", нет ? "ответил «Нет»" : "промолчал");
               who.голод().неЖдать();
               if (this.своё) {
                  Remark.сказать(who, Lines.ЕДА_МОЁ_НЕТ, null);
                  who.дуться(ты, сейчас + 1200L);
                  who.обиделсяЗаДобычу(сейчас + 1200L);
               } else {
                  Remark.сказать(who, Lines.ЕДА_НУ_ЛАДНО, null);
               }

               this.кончил = true;
            }
         }
      }
   }

   static String фраза(BoryaEntity who, class_2960 вид) {
      Lines.Фраза ф = Lines.про(вид, who, who.met(), who.method_59922());
      if (!ф.пусто()) {
         return ф.текст();
      } else {
         return Lines.ЕДА_НАПОМНИТЬ.equals(вид) ? "дай пожалуйста еды чувак" : "есть что поесть?";
      }
   }

   private void ждать(BoryaEntity who, class_3218 мир, class_3222 ты, long сейчас) {
      class_1542 вещь = брошено(who, мир, ты);
      if (вещь == null) {
         this.смотреть(who, ты);
         if (who.switched("ходить за мной")) {
            if (this.подойти(who, ты.method_24515(), 3.0) && this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
               this.trip = -1;
            }
         } else {
            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
               this.trip = -1;
            }
         }
      } else {
         this.ждатьДо++;
         this.смотреть(who, вещь);
         if (Pickup.достаёт(who, вещь)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
               this.trip = -1;
            }
         } else {
            if (сейчас - this.послалВ >= 20L && (who.цельХода() == null || this.куда == null || вещь.method_24515().method_10262(this.куда) > 2.25)) {
               this.послалВ = сейчас;
               this.куда = вещь.method_24515();
               if (who.sendTo(вещь.method_24515())) {
                  this.trip = who.trip();
               }
            }
         }
      }
   }

   private static class_1542 брошено(BoryaEntity who, class_3218 мир, class_3222 ты) {
      class_1542 ближнее = null;

      for (class_1542 e : мир.method_8390(
         class_1542.class, who.method_5829().method_1014(8.0), ex -> ex.method_5805() && ex.method_24921() == ты && Pickup.лежит(ex) && !who.цветокМусор(ex)
      )) {
         if (ближнее == null || e.method_5858(who) < ближнее.method_5858(who)) {
            ближнее = e;
         }
      }

      return ближнее;
   }

   private static BoryaEntity.Подобрал ответ(List<BoryaEntity.Подобрал> разом) {
      for (BoryaEntity.Подобрал п : разом) {
         if (можноИзРук(п.что())) {
            return п;
         }
      }

      for (BoryaEntity.Подобрал пx : разом) {
         if (пx.что().method_31574(class_1802.field_8463) || пx.что().method_31574(class_1802.field_8367)) {
            return пx;
         }
      }

      return разом.get(0);
   }

   private static boolean едаВместе(BoryaEntity who, class_3218 мир, class_3222 ты, List<BoryaEntity.Подобрал> разом, long сейчас) {
      long с = Long.MAX_VALUE;
      long по = Long.MIN_VALUE;

      for (BoryaEntity.Подобрал п : разом) {
         с = Math.min(с, п.брошено());
         по = Math.max(по, п.брошено());
      }

      for (class_1542 e : мир.method_8390(
         class_1542.class, who.method_5829().method_1014(8.0), ex -> ex.method_5805() && ex.method_24921() == ты && можноИзРук(ex.method_6983())
      )) {
         long брошен = сейчас - e.method_6985();
         if (брошен >= с - 30L && брошен <= по + 30L) {
            return true;
         }
      }

      return false;
   }

   private void дали(BoryaEntity who, class_3222 ты, class_1799 дали, long сейчас) {
      McFriend.LOGGER.info("Боря: голоден — ты дал {}", дали.method_7964().getString());
      if (можноИзРук(дали)) {
         class_1799 вМешке = вМешке(who, дали);
         if (!вМешке.method_7960()) {
            this.благодарить = true;
            this.начатьЕсть(who, вМешке);
         } else {
            Remark.сказать(who, this.своё ? Lines.ЕДА_МОЁ_СПАСИБО : Lines.ЕДА_СПАСИБО, null);
            this.кончил = true;
         }
      } else if (!дали.method_31574(class_1802.field_8463) && !дали.method_31574(class_1802.field_8367)) {
         this.показать(who, Toss.take(who.bag(), дали, дали.method_7947()), ты, сейчас);
         Remark.сказать(who, Lines.ЕДА_НЕ_ЕДА, null);
         if (!this.напомнил) {
            this.напомнил = true;
            this.шагС = сейчас;
         } else {
            this.кончил = true;
         }
      } else {
         if (!Remark.сказать(who, Lines.ЕДА_ЗОЛОТО_ВМЕСТО, this)) {
            who.bubble().сказать(фраза(who, Lines.ЕДА_НАПОМНИТЬ), "спокойно", this);
         }

         this.напомнил = true;
         this.спросил = true;
         this.спросилВ = сейчас;
         this.ждатьДо = сейчас + 600L;
         who.голод().ждать(ты.method_5667());
         McFriend.LOGGER.info("Боря: голоден — ты дал яблоко вместо еды: сберегу, жду обычную еду");
      }
   }

   private static class_1799 вМешке(BoryaEntity who, class_1799 как) {
      class_1263 мешок = who.bag();

      for (int i = 0; i < мешок.method_5439(); i++) {
         class_1799 s = мешок.method_5438(i);
         if (!s.method_7960() && class_1799.method_31577(s, как)) {
            return s;
         }
      }

      return class_1799.field_8037;
   }

   private boolean подойти(BoryaEntity who, class_2338 куда, double близко) {
      double dx = who.method_23317() - (куда.method_10263() + 0.5);
      double dz = who.method_23321() - (куда.method_10260() + 0.5);
      if (Math.hypot(dx, dz) <= близко && Math.abs(who.method_23318() - куда.method_10264()) < 2.5) {
         return true;
      } else {
         boolean идёт = this.trip >= 0 && who.trip() == this.trip;
         boolean ушла = this.послан == null || this.послан.method_10262(куда) > 9.0;
         if (!идёт || ушла) {
            who.вплавь(true);
            who.строить(false);
            who.hurry(true);
            if (who.sendTo(куда)) {
               this.trip = who.trip();
               this.послан = куда.method_10062();
            }
         }

         return false;
      }
   }

   private void попутно(BoryaEntity who, class_3218 мир, double сыт) {
      if (who.field_6012 % 20 == 0) {
         long сейчас = мир.method_75260();
         if (who.method_6032() < who.method_6063() * 0.35F && сейчас >= this.золотоВ) {
            for (int i = 0; i < who.bag().method_5439(); i++) {
               class_1799 s = who.bag().method_5438(i);
               if (s.method_31574(class_1802.field_8463) || s.method_31574(class_1802.field_8367)) {
                  s.method_46651(1).method_7910(мир, who);
                  s.method_7934(1);
                  this.золотоВ = сейчас + 600L;
                  Remark.сказать(who, Lines.ЕДА_ЗОЛОТО_СЪЕЛ, null);
                  McFriend.LOGGER.info("Боря: съел золотое яблоко от беды, здоровье {}", who.method_6032());
                  return;
               }
            }
         }

         if (who.switched("ходить за мной") && сыт >= 5.0 && сыт < 7.0 && сейчас >= this.бурчитВ) {
            if (this.бурчитВ != 0L) {
               Remark.сказать(who, Lines.ЕДА_БУРЧИТ, null);
            }

            this.бурчитВ = сейчас + (this.бурчитВ == 0L ? 600 + who.method_59922().method_43048(600) : 2400 + who.method_59922().method_43048(1200));
         }

         if (мир.method_18460(who, 8.0) instanceof class_3222 ты && !ты.method_7325() && who.method_6057(ты)) {
            if (ты.method_7344().method_7586() <= 6 && сейчас >= this.отдалСвоюВ && !who.злится()) {
               for (int ix = 0; ix < who.bag().method_5439(); ix++) {
                  class_1799 s = who.bag().method_5438(ix);
                  if (s.method_57826(class_9334.field_50075) && !s.method_31574(class_1802.field_8463) && !s.method_31574(class_1802.field_8367)) {
                     this.отдалСвоюВ = сейчас + 6000L;
                     Remark.сказать(who, Lines.ЕДА_ОТДАЁТ_СВОЮ, null);
                     this.отложить(1, ты, сейчас);
                     McFriend.LOGGER.info("Боря: у тебя полоска еды почти пустая — отдал своё");
                     return;
                  }
               }
            }

            if (тыЕшь(ты) && просилБыКусочек(who, сыт) && who.голод().можноКусочек(сейчас) && Remark.сказать(who, Lines.ЕДА_ТЫ_ЕШЬ, null)) {
               who.голод().кусочек(ты.method_5667(), сейчас);
            }
         }
      }
   }

   static boolean тыЕшь(class_1657 ты) {
      return ты.method_6115() && ты.method_6030().method_57826(class_9334.field_50075);
   }

   static boolean просилБыКусочек(BoryaEntity who, double сыт) {
      return сыт < 7.0 && запас(who) <= 0.0 && !(who.tasks().current() instanceof Поесть п && п.шаг == Поесть.Шаг.ЕСТ);
   }

   private void отложить(int сколько, class_3222 кому, long сейчас) {
      this.отложено = сколько;
      this.отложеноКому = кому;
      this.отложеноС = сейчас;
   }

   private void отложенное(BoryaEntity who) {
      if (this.отложено != 0 && this.отложеноКому != null) {
         long сейчас = who.method_73183().method_75260();
         String текст = who.bubble().текст();
         boolean слово = текст != null && СЛОВО_ОТДАТЬ.matcher(текст.toLowerCase(Locale.ROOT)).find();
         if (сейчас - this.отложеноС >= 5L && (слово || !who.bubble().говорит() || сейчас - this.отложеноС >= 100L)) {
            for (int i = 0; i < who.bag().method_5439() && this.отложено != 0; i++) {
               class_1799 s = who.bag().method_5438(i);
               if (s.method_57826(class_9334.field_50075) && !s.method_31574(class_1802.field_8463) && !s.method_31574(class_1802.field_8367)) {
                  int сколько = this.отложено < 0 ? s.method_7947() : Math.min(this.отложено, s.method_7947());
                  Toss.подНоги(who, s.method_7971(сколько), this.отложеноКому.method_73189());
                  if (this.отложено > 0) {
                     this.отложено -= сколько;
                  }
               }
            }

            this.отложено = 0;
            this.отложеноКому = null;
         }
      }
   }

   private boolean заказ(BoryaEntity who, class_3218 мир) {
      long сейчас = мир.method_75260();
      class_3222 ты = мир.method_8503().method_3760().method_14602(who.найдиЕды());
      if (this.приВстрече && this.приВстречеДля != who.найдиЕдыС()) {
         this.приВстрече = false;
      }

      if (ты != null && (сейчас - who.найдиЕдыС() <= 12000L || this.приВстрече)) {
         if (this.заказС != who.найдиЕдыС()) {
            this.заказС = who.найдиЕдыС();
            this.заказГдеТы = ты.method_73189();
            this.заказЦель = 4 + who.method_59922().method_43048(4);
            this.заказКругов = 0;
            this.елСам = false;
            this.едаДоЗаказа = припасы(who);
            this.планДо = 0;
         }
         if (this.приВстрече) {
            if (ты.method_73183() == мир && !(who.method_5739(ты) > 60.0)) {
               this.приВстрече = false;
               this.ты = ты;
               this.план = Поесть.План.ОТДАТЬ;
               McFriend.LOGGER.info("Боря: «Найди еды» — ты ближе {} блоков, несу и отдаю", 60);
               return true;
            } else {
               return false;
            }
         } else if (who.найдиЕдыПозвал()) {
            this.ты = ты;
            this.план = Поесть.План.ОТДАТЬ;
            return true;
         } else if (who.погода().снаружиДождь()) {
            return false;
         } else if (сейчас < this.планДо) {
            return this.план != Поесть.План.НИЧЕГО;
         } else {
            this.планДо = сейчас + 20L;

            this.ты = ты;
            if (новаяЕда(who).values().stream().mapToInt(Integer::intValue).sum() >= this.заказЦель) {
               this.план = Поесть.План.ОТДАТЬ;
               return true;
            } else if (who.шахта().глубоко(who)) {
               this.план = Поесть.План.ОТДАТЬ;
               return true;
            } else {
               this.зверь = this.найтиЗверя(who, мир, 64, сейчас);
               Поесть.План п = this.зверь != null ? Поесть.План.ОХОТА : (this.заказКругов < 2 ? Поесть.План.ОБХОД : Поесть.План.ОТДАТЬ);
               if (this.сперваНаверх(who, мир, п)) {
                  this.план = Поесть.План.НАВЕРХ;
                  return true;
               } else {
                  if (п == Поесть.План.ОБХОД) {
                     this.обходШире = this.заказКругов == 1;
                     this.заказКругов++;
                  }

                  this.план = п;
                  return true;
               }
            }
         }
      } else {
         McFriend.LOGGER.info("Боря: «Найди еды» — тебя нет или ищу дольше 10 минут, бросаю");
         who.найдиЕды(null, 0L, false);
         this.приВстрече = false;
         return false;
      }
   }

   private void наверх(BoryaEntity who, class_3218 мир, long сейчас) {
      if (this.trip < 0 || who.trip() != this.trip) {
         if (WalkerEntity.выбрался(мир, who.method_24515())) {
            McFriend.LOGGER.info("Боря: голоден — выбрался наверх в {}, ищу еду отсюда", who.method_24515().method_23854());
            this.кончил = true;
         } else {
            if (this.trip < 0) {
               who.hurry(false);
               who.вплавь(true);
               who.строить(true);
               if (who.выбратьсяНаверх()) {
                  this.trip = who.trip();
                  McFriend.LOGGER.info("Боря: голоден — под землёй ({}), за едой сперва наверх", who.method_24515().method_23854());
                  return;
               }
            }

            this.наверхНеДо = сейчас + 1200L;
            this.кончил = true;
            McFriend.LOGGER.info("Боря: голоден — наверх не выбрался ({}), решаю, как было", who.method_24515().method_23854());
         }
      }
   }

   private static Map<class_1792, Integer> припасы(BoryaEntity who) {
      Map<class_1792, Integer> припасы = new HashMap<>();
      for (int i = 0; i < who.bag().method_5439(); i++) {
         class_1799 s = who.bag().method_5438(i);
         if (s.method_57826(class_9334.field_50075) && !s.method_31574(class_1802.field_8463) && !s.method_31574(class_1802.field_8367)) {
            припасы.merge(s.method_7909(), s.method_7947(), Integer::sum);
         }
      }
      return припасы;
   }

   private Map<class_1792, Integer> новаяЕда(BoryaEntity who) {
      Map<class_1792, Integer> новая = припасы(who);
      новая.replaceAll((тип, число) -> Math.max(0, число - this.едаДоЗаказа.getOrDefault(тип, 0)));
      return новая;
   }

   private void отдать(BoryaEntity who, class_3218 мир, long сейчас) {
      class_3222 ты = this.ты;
      if (ты != null && ты.method_5805() && ты.method_73183() == мир) {
         if (this.отдатьС == 0L) {
            this.отдатьС = сейчас;
            this.далеко = this.заказГдеТы != null && ты.method_73189().method_1022(this.заказГдеТы) > 24.0;
         }

         if (this.кинутьВ != 0L || !(who.method_5739(ты) > 3.5) && who.method_6057(ты)) {
            this.смотреть(who, ты);
            if (this.кинутьВ == 0L) {
               if (this.trip >= 0 && who.trip() == this.trip) {
                  who.stop();
                  this.trip = -1;
               }

               Map<class_1792, Integer> новая = новаяЕда(who);
               int есть = новая.values().stream().mapToInt(Integer::intValue).sum();
               class_2960 вид = who.найдиЕдыПозвал()
                  ? (есть == 0 ? Lines.НАЙДИ_ЗА_МНОЙ_ПУСТО : Lines.НАЙДИ_ЗА_МНОЙ_ДЕРЖИ)
                  : (
                     есть == 0
                        ? Lines.НАЙДИ_НИЧЕГО
                        : (this.далеко ? Lines.НАЙДИ_НАШЁЛ_ТЕБЯ : (ты.method_31548().method_7376() < 0 ? Lines.НАЙДИ_ПОЛНЫЙ : Lines.НАЙДИ_ДЕРЖИ))
                  );
               Set<String> метки = new HashSet<>();
               метки.add("охота");

               for (int i = 0; i < who.bag().method_5439(); i++) {
                  if (СЫРОЕ.contains(who.bag().method_5438(i).method_7909())) {
                     метки.add("сырое");
                  }
               }

               if (this.елСам) {
                  метки.add("ел сам");
               }

               Remark.сказать(who, вид, null, метки);
               McFriend.LOGGER.info("Боря: «Найди еды» — принёс тебе {} ({})", есть, вид.method_12832());
               if (есть > 0) {
                  for (int i = 0; i < who.bag().method_5439(); i++) {
                     class_1799 s = who.bag().method_5438(i);
                     class_1792 тип = s.method_7909();
                     int взять = Math.min(s.method_7947(), новая.getOrDefault(тип, 0));
                     if (взять > 0) {
                        Toss.подНоги(who, who.bag().method_5434(i, взять), ты.method_73189());
                        новая.put(тип, новая.get(тип) - взять);
                     }
                  }
               }

               this.кинутьВ = сейчас;
            }

            if (who.найдиЕдыЗаМной()) {
               who.flip("ходить за мной", true);
            }

            who.найдиЕды(null, 0L, false);
            this.кончил = true;
         } else if (who.method_5739(ты) > 60.0) {
            this.приВстрече = true;
            this.приВстречеДля = who.найдиЕдыС();
            this.кончил = true;
            McFriend.LOGGER.info("Боря: «Найди еды» — ты дальше {} блоков, ношу с собой, отдам при встрече", 60);
         } else if (this.неБлиже(who, ты, сейчас) && Teleport.кТебеНетДороги(who, ты, "«Найди еды», несу тебе")) {
            this.ближеС = -1L;
         } else if (сейчас - this.отдатьС > 6000L) {
            McFriend.LOGGER.info("Боря: «Найди еды» — до тебя не дойти, бросаю");
            who.найдиЕды(null, 0L, false);
            this.кончил = true;
         } else {
            if (сейчас % 10L == 0L || this.взгляд instanceof class_1429) {
               this.смотреть(who, Sights.видитТебя(who, ты) ? ты : null);
            }

            this.идтиДалеко(who, ты.method_24515(), сейчас);
         }
      } else {
         who.найдиЕды(null, 0L, false);
         this.кончил = true;
      }
   }

   private void просить(class_2960 вид, long до) {
      this.просьба = вид;
      this.просьбаДо = до;
   }

   private class_2960 просьба(BoryaEntity who, long сейчас) {
      class_2960 своя = this.просьба != null && сейчас <= this.просьбаДо ? this.просьба : null;
      this.просьба = null;
      if (Lines.ЕДА_ПРИШЁЛ.equals(своя)) {
         who.голод().дождался(who);
         return своя;
      } else if (!who.голод().ждалТебя() && !who.голод().ждалБы(who, сейчас)) {
         return своя != null ? своя : Lines.ЕДА_ПРОСИТ;
      } else {
         who.голод().дождался(who);
         return Lines.ЕДА_ЖДАЛ;
      }
   }

   private void неДостать(BoryaEntity who, class_1429 з, long сейчас) {
      class_2960 вид = з instanceof class_1430
         ? Lines.ЕДА_НЕ_ДОСТАТЬ_КОРОВУ
         : (
            з instanceof class_1452
               ? Lines.ЕДА_НЕ_ДОСТАТЬ_СВИНЬЮ
               : (з instanceof class_1472 ? Lines.ЕДА_НЕ_ДОСТАТЬ_ОВЦУ : (з instanceof class_1428 ? Lines.ЕДА_НЕ_ДОСТАТЬ_КУРИЦУ : null))
         );
      double выше = з.method_23318() - who.method_23318();
      String где = выше > 1.5 ? "выше" : (выше < -1.5 ? "ниже" : "за преградой");
      if (вид != null) {
         Remark.сказать(who, вид, null, Set.of(где));
      }

      this.просить(Lines.ЕДА_ОХОТА_НЕ_ВЫШЛА, сейчас + 600L);
   }

   private void показать(BoryaEntity who, class_1799 что, class_3222 ты, long сейчас) {
      this.отдатьНазад(who);
      if (!что.method_7960()) {
         if (!who.method_6079().method_7960()) {
            Toss.toss(who, что, ты.method_33571());
         } else {
            this.назад = что;
            this.кому = ты;
            this.назадС = сейчас;
            who.method_6122(class_1268.field_5810, что);
            who.показывать(true);
         }
      }
   }

   private void показ(BoryaEntity who, long сейчас) {
      if (!this.назад.method_7960()) {
         class_243 рука = who.method_73189().method_1031(0.0, 1.0, 0.0).method_1019(class_243.method_1030(0.0F, who.field_6283).method_1021(0.6));
         Gaze.глазами(who, рука);
         if (сейчас - this.назадС > 20L && !who.bubble().говорит() || сейчас - this.назадС > 80L) {
            this.отдатьНазад(who);
         }
      }
   }

   private void отдатьНазад(BoryaEntity who) {
      if (!this.назад.method_7960()) {
         class_1799 что = who.method_6079();
         who.method_6122(class_1268.field_5810, class_1799.field_8037);
         who.показывать(false);
         Gaze.отпустить(who, null);
         if (!что.method_7960()) {
            Toss.toss(who, что, this.кому != null ? this.кому.method_33571() : who.method_33571());
         }

         this.назад = class_1799.field_8037;
         this.кому = null;
      }
   }

   private void смотреть(BoryaEntity who, Object на) {
      if (this.взгляд != null && this.взгляд != на) {
         Gaze.отпустить(who, this.взгляд);
      }

      this.взгляд = на;
      if (на instanceof class_1297 кто) {
         Gaze.глазами(who, кто);
      } else if (на instanceof class_243 точка) {
         Gaze.глазами(who, точка);
      }
   }

   private record Загон(boolean да, class_2338 где, long до) {
   }

   private static enum План {
      НИЧЕГО,
      СУНДУК,
      ОХОТА,
      ПРОСИТЬ,
      ОБХОД,
      ДОМОЙ,
      К_ТЕБЕ,
      ОТДАТЬ,
      ДЕРЕВНЯ,
      НАВЕРХ;
   }

   private static enum Шаг {
      ЕСТ,
      К_СУНДУКУ,
      СУНДУК,
      ОХОТА,
      ПОДБИРАЕТ,
      ПРОСИТ,
      ОБХОДИТ,
      ДОМОЙ,
      К_ТЕБЕ,
      ОТДАЁТ,
      НАВЕРХ;
   }
}
