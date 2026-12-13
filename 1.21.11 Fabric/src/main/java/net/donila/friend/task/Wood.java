package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.LongListIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.food.Food;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Moves;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.wood.Axes;
import net.donila.friend.wood.Chops;
import net.donila.friend.wood.Request;
import net.donila.friend.wood.Trees;
import net.minecraft.class_124;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1542;
import net.minecraft.class_1628;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1959;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_2388;
import net.minecraft.class_2397;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2498;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3419;
import net.minecraft.class_3489;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_5712;
import net.minecraft.class_6880;
import net.minecraft.class_6908;
import net.minecraft.class_1959.class_1963;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import net.minecraft.class_5712.class_7397;

public final class Wood implements Task {
   static final int RANK = 2;
   static final double РУКА = 4.5;
   static final double ПОДОЙТИ = 2.5;
   static final int ЖДАТЬ_ТОПОР = 600;
   static final int ЖДАТЬ_ОТВЕТ = 1200;
   static final int РАДИУС = 128;
   public static int радиус = 128;
   static final int ДАЛЬШЕ = 256;
   static final double ТЫ_ДАЛЕКО = 60.0;
   static final double ПОДОШЁЛ = 60.0;
   static final double ДОЖДЬ_ТЫ_РЯДОМ = 16.0;
   static final double ДОМ_ДАЛЕКО = 100.0;
   static final double К_УКРЫТИЮ = 6.0;
   static final int СТОЛБ_МАКС = 32;
   private static final int ВЗМАХ = 5;
   static final double ПЕРЕПОСЛАТЬ_ДАЛЬШЕ = 3.0;
   private Trees.Поиск поиск;
   private int trip = -1;
   private int наверхТрип = -1;
   private long наверхНеДо;
   static final long НАВЕРХ_СНОВА = 1200L;
   private class_2338 послан;
   private long идтиДо;
   private class_2338 стоять;
   private Trees.Дерево дерево;
   private class_2338 рублю;
   private class_2338 бьёт;
   private double сделано;
   private int взмах;
   private class_2338 прыгнулС;
   private boolean сидит;
   private long прыгнулВ;
   private int неНаЗемле;
   private long паузаДо;
   private class_243 шагОт;
   private class_243 шагКуда;
   private int шагТик;
   private int шагТиков;
   private final List<class_1542> брошено = new ArrayList<>();
   private long бросилВ = -1L;
   private long подбираюДо = -1L;
   private boolean отдатьСнова;
   private int снова;
   private BoryaEntity.Подобрал виделПодобранное;
   private boolean кончил;
   private boolean уступил;
   private Request просьба;
   static final double ДОСТАЁТ_ВЫСОТА = 2.0;
   static final double ДОСТАЁТ_РЯДОМ = 3.0;
   static final double ДОСТАЁТ_ПАУК = 4.0;
   public static int кубикСтенда = 0;
   private Мастерская мастерская;
   private class_2338 свойВерстак;
   private boolean крафтИдёт;
   private int брёвенДоКрафта;
   private int палокДоКрафта;
   private Request.Шаг послеКрафта;
   private long крафтНеРаньше;
   private int крафтНеВышло;
   static final int КРАФТ_ПОПЫТОК = 2;
   static final double ИДУ_ОТОШЁЛ = 1.5;
   static final double СЕБЕ_ТЫ_ДАЛЕКО = 48.0;
   static final int СЕБЕ_БЕЗ_ДОМА = 32;
   private Request переменДля;
   private int виделПеремен;
   private final LongOpenHashSet плохиеМеста = new LongOpenHashSet();
   private int неДошёл;
   private static final class_243[] МИМО = new class_243[]{
      new class_243(0.35, 0.0, 0.0),
      new class_243(-0.35, 0.0, 0.0),
      new class_243(0.0, 0.0, 0.35),
      new class_243(0.0, 0.0, -0.35),
      new class_243(0.0, 0.35, 0.0),
      new class_243(0.0, -0.35, 0.0)
   };
   private final Set<class_2338> недостать = new HashSet<>();
   private class_2338 недостатьОткуда;
   public static final String ЗА_МНОЙ = "за мной";
   static final int ПОМОЩЬ_БЕЗ_СЧЁТА = 100000;
   static final int РЯДОМ_С_ТОБОЙ = 16;
   static final double ВИДИТ_РУБКУ = 24.0;
   static final long РУБИШЬ_СЕЙЧАС = 100L;
   static final double УХОДИТ_ДАЛЕКО = 20.0;
   static final int ПОСЛЕ_ЗАГРУЗКИ = 200;
   static final int ДАЛЬШЕ_ОТ_ТЕБЯ = 64;
   private long отказалВСерии = -1L;
   static final double ЖДАТЬ_РЯДОМ = 3.0;
   static final int ПОИСКАТЬ_СНОВА = 40;
   private boolean поискДальше;
   private boolean подождуСказал;
   private long ждуИскатьВ;
   private final List<class_2338> твоёБрёвна = new ArrayList<>();
   static final int ТВОЁ_ВБОК = 2;
   static final int ТВОЁ_ВВЕРХ = 14;
   static final double ШАГ_СКОРОСТЬ = 0.216;
   static final int МОСТ_МАКС = 4;
   private long остатокДо = -1L;
   private class_2338 уОстатка;
   private Object взгляд;
   private Request.Шаг взглядШаг;
   static final double ГЛЯДИТ_НА_ПОДХОДЕ = 32.0;
   static final double СМОТРЕТЬ_НА_ДЕРЕВО = 5.0;
   static final double ДЕРЕВО_ВПЕРЕДИ = 60.0;
   static final int ЗАРАНЕЕ_ОСТАЛОСЬ = 3;
   static final double ВЫШЕ = 1.0;
   static final long ЖДАТЬ_СПУСКА = 1200L;
   static final long ПОПРОБОВАТЬ_СНОВА = 400L;
   private boolean вверхБросал;
   private boolean сказалОтдаю;
   private class_243 тыГдеБросил;
   static final double ТЫ_НЕ_УБЕЖАЛ = 3.0;
   static final long БРОСИТЬ_НЕ_РАНЬШЕ = 20L;
   static final long БРОСИТЬ_НЕ_ПОЗЖЕ = 40L;
   private long броситьНеРаньше;
   private long броситьНеПозже;
   private long дойтиВ;
   static final double БРОСИТЬ_ОТСЮДА = 5.0;
   private long рядомС = -1L;
   static final int БРОСИТЬ_ЧЕРЕЗ = 20;
   static final int БРОСИТЬ_НА_ХОДУ = 100;
   static final int КТЕБЕ_МАКС = 16;
   static final int КТЕБЕ_ИСКАТЬ = 6;
   static final int ДАЛЕКО_СТОИТ = 40;
   static final int КВЕРХУ_ЖДАТЬ = 600;
   private class_2338 кТебеНиз;
   private int кТебеВерх;
   private long кВерхуС = -1L;
   private long стоитС = -1L;
   private class_243 стоитГде;
   private long стоитТик = -1L;
   private boolean издали;
   private boolean мешокПолон;
   static final double МЕСТО_РЯДОМ = 16.0;
   private class_2338 сундукКуда;
   private int сундукШаг;
   private boolean домойНекуда;
   private int домойТрип = -1;
   private long домойНеРаньше;
   private int домойПослал;
   static final double ДОМА = 4.0;
   static final double ДОМА_У_СТЕНЫ = 16.0;
   static final int ДОМОЙ_ПОПЫТОК = 5;
   private int лежалоПриВопросе = -1;
   private int заглянуть;
   private static final int ЗАГЛЯНУТЬ_ИДЁТ = 1;
   private static final int ЗАГЛЯНУТЬ_СМОТРИТ = 2;
   private static final int ПУСТО_К_ТЕБЕ = 3;
   private static final double У_СУНДУКА = 5.0;
   private static final long ПУСТО_ИДТИ_ДОЛЬШЕ = 400L;
   private long пустоИдётС = -1L;
   private class_2338 укрытие;

   @Override
   public String name() {
      Request р = this.просьба;
      if (р != null && р.шаг == Request.Шаг.КРАФТ) {
         return "делает топор";
      } else {
         return р == null || !р.себе && (р.тебе < 0 || !топорВДеле(р.шаг)) ? "добыть дерево" : "рубит себе дерево";
      }
   }

   @Override
   public int rank() {
      return 2;
   }

   @Override
   public String doing() {
      Request р = this.просьба;
      if (р == null) {
         return "";
      } else {
         return switch (р.шаг) {
            case ТОПОР -> р.просилТопор ? "ждёт топор" : "идёт просить топор";
            case ИСКАТЬ -> р.далеко ? "ищет лес" : "ищет дерево";
            case СПРОСИТЬ -> "спрашивает про твоё дерево";
            case ИДТИ -> "идёт к дереву";
            case РУБИТЬ -> (р.помощь ? "помогает, " + р.нарублено : "рубит " + р.нарублено + "/" + р.сколько)
               + (р.столб.isEmpty() ? "" : ", на столбе " + р.столб.size());
            case СПУСК -> "слезает";
            case ОТДАТЬ -> "несёт тебе";
            case СУНДУК -> "несёт в сундук";
            case ПРЯТАТЬСЯ -> "прячется от дождя";
            case ДОЛОЖИТЬ -> "говорит про сундук";
            case ПРИ_ВСТРЕЧЕ -> "отдаёт при встрече";
            case МЕСТО -> "ждёт, когда у тебя будет место";
            case ЖДАТЬ -> "ждёт тебя";
            case КРАФТ -> "делает топор";
         };
      }
   }

   @Override
   public boolean claims(BoryaEntity who) {
      Request р = who.дрова();
      if (!(who.method_73183() instanceof class_3218 мир && !who.method_6113() && !who.вОбмороке())) {
         return false;
      } else if (р == null) {
         return помочь(who, мир);
      } else if (Tiredness.отдыхает(who)) {
         return false;
      } else if (р.идёт()) {
         return !Sleep.тыЛёг(мир, who) || наВысоте(р);
      } else {
         class_3222 ты = кому(who, мир, р);
         return р.шаг == Request.Шаг.МЕСТО
            ? ты != null && ты.method_5739(who) <= 16.0 && мир.method_75260() >= р.ждётДо && влезетЧтоНесёт(who, ты)
            : ты != null && ты.method_5739(who) <= 60.0 && мир.method_75260() >= р.неРаньше;
      }
   }

   static boolean отдастСейчас(BoryaEntity who) {
      Request р = who.дрова();
      if (р != null && !р.идёт() && who.method_73183() instanceof class_3218 мир && !who.method_6113() && !who.вОбмороке() && !Tiredness.отдыхает(who)) {
         class_3222 ты = кому(who, мир, р);
         return р.шаг == Request.Шаг.МЕСТО
            ? ты != null && ты.method_5739(who) <= 16.0 && мир.method_75260() >= р.ждётДо && влезетЧтоНесёт(who, ты)
            : р.шаг == Request.Шаг.ПРИ_ВСТРЕЧЕ && ты != null && ты.method_5739(who) <= 60.0 && мир.method_75260() >= р.неРаньше;
      } else {
         return false;
      }
   }

   static boolean наВысоте(Request р) {
      return !р.столб.isEmpty() || !р.мост.isEmpty();
   }

   @Override
   public void begin(BoryaEntity who) {
      boolean таЖе = this.просьба != null && this.просьба == who.дрова();
      this.просьба = who.дрова();
      this.поиск = null;
      this.trip = -1;
      this.наверхТрип = -1;
      this.стоять = null;
      this.дерево = null;
      this.рублю = null;
      this.прыгнулС = null;
      this.шагКуда = null;
      this.сидит = false;
      this.паузаДо = 0L;
      this.брошено.clear();
      this.бросилВ = -1L;
      this.подбираюДо = -1L;
      this.отдатьСнова = false;
      this.снова = 0;
      this.рядомС = -1L;
      this.издали = false;
      this.мешокПолон = false;
      this.остатокДо = -1L;
      this.уОстатка = null;
      this.лежалоПриВопросе = -1;
      this.заглянуть = 0;
      this.пустоИдётС = -1L;
      this.взгляд = null;
      this.взглядШаг = null;
      this.недостать.clear();
      this.недостатьОткуда = null;
      this.поискДальше = false;
      this.подождуСказал = false;
      this.ждуИскатьВ = 0L;
      this.твоёБрёвна.clear();
      this.домойТрип = -1;
      this.стоитТик = -1L;
      this.кВерхуС = -1L;
      this.броситьНеПозже = 0L;
      if (!таЖе) {
         this.сказалОтдаю = false;
         this.виделПодобранное = who.подобрал();
         this.домойНекуда = false;
         this.домойПослал = 0;
         this.кТебеНиз = null;
         this.крафтИдёт = false;
         this.крафтНеВышло = 0;
         this.крафтНеРаньше = 0L;
         this.послеКрафта = null;
      }

      this.кончил = false;
      this.уступил = false;
      Request р = this.просьба;
      if (р != null && (р.шаг == Request.Шаг.МЕСТО || р.шаг == Request.Шаг.ПРИ_ВСТРЕЧЕ)) {
         this.сказалОтдаю = false;
      }

      if (р != null && р.спал && р.идёт()) {
         р.спал = false;
         Remark.сказать(who, Lines.ДРОВА_ДОРУБЛЮ, this);
      }

      if (р != null && (р.шаг == Request.Шаг.ИДТИ || р.шаг == Request.Шаг.РУБИТЬ) && !наВысоте(р)) {
         р.шаг = Request.Шаг.ИДТИ;
      }

      McFriend.LOGGER.info("Боря: дрова — {} ({}/{})", new Object[]{р == null ? "?" : р.шаг, р == null ? 0 : р.нарублено, р == null ? 0 : р.сколько});
   }

   @Override
   public void end(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир && this.рублю != null) {
         мир.method_8517(who.method_5628(), this.рублю, -1);
      }

      if (who.method_73183() instanceof class_3218 мир2) {
         this.бросьКрафт(who, мир2);
      }

      this.рублю = null;
      this.прыгнулС = null;
      this.шагКуда = null;
      this.сидит = false;
      if (this.trip >= 0 && who.trip() == this.trip || this.наверхТрип >= 0 && who.trip() == this.наверхТрип) {
         who.stop();
      }

      who.вплавь(false);
      who.hurry(false);
      who.строить(false);
      this.trip = -1;
      this.наверхТрип = -1;
      this.послан = null;
      this.отпуститьВзгляд(who);
      this.взглядШаг = null;
      убратьТопор(who);
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил || this.уступил || who.дрова() == null;
   }

   @Override
   public boolean держит(BoryaEntity who) {
      Request р = who.дрова();
      if (р != null && наВысоте(р)) {
         class_2338 под = who.method_24515().method_10074();
         boolean наСтолбе = this.прыгнулС != null || р.столб.contains(под) || р.мост.contains(под);
         return наСтолбе && (this.прыгнулС != null || достаёт(who) == null);
      } else {
         return false;
      }
   }

   static class_1308 достаёт(BoryaEntity who) {
      Enemies враги = who.враги();
      class_1308 крипер = враги.шипит(who, 8.0);
      if (крипер != null) {
         return крипер;
      } else {
         class_1308 стрелок = враги.стрелок(who);
         if (стрелок != null) {
            return стрелок;
         } else {
            class_1308 м = враги.нацелился(who);
            if (м == null) {
               return null;
            } else {
               double поЗемле = Math.hypot(who.method_23317() - м.method_23317(), who.method_23321() - м.method_23321());
               if (м instanceof class_1628 && поЗемле <= 4.0) {
                  return м;
               } else {
                  double рост = м.method_17682() > 0.0F ? м.method_17682() : 2.0;
                  return !(who.method_23318() - м.method_23318() >= рост) && !(поЗемле > 3.0) ? м : null;
               }
            }
         }
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      Request р = who.дрова();
      if (р != null && who.method_73183() instanceof class_3218 мир) {
         this.просьба = р;
         if (who.field_6012 >= 200 || (р.себе ? !мир.method_18456().isEmpty() : игрок(мир, р) != null)) {
            this.подобранное(who, р);
            if (!this.шагает(who)) {
               if (this.держит(who) && this.прыгнулС == null) {
                  class_1308 внизу = who.враги().нацелился(who);
                  if (внизу != null) {
                     if (!this.сидит) {
                        this.сидит = true;
                        McFriend.LOGGER.info("Боря: на столбе, внизу {} — сижу", внизу.method_5864().method_5897().getString());
                        Remark.сказать(who, Lines.БОЙ_НА_СТОЛБЕ, this, Enemies.про(внизу));
                     }

                     Gaze.глазами(who, внизу);
                     return;
                  }

                  if (this.сидит) {
                     this.сидит = false;
                     who.eyes().отпустить();
                  }
               }

               if (мир.method_75260() >= this.паузаДо) {
                  if (р.идёт()) {
                     this.бросить(who, мир, р);
                     if (this.уступил) {
                        return;
                     }
                  }

                  if (!р.себе && р.тебе < 0 && !р.сменилась || !this.себе(who, мир, р)) {
                     this.идуСказать(who, р);
                     if (р.шаг != Request.Шаг.КРАФТ && (this.мастерская != null || this.свойВерстак != null)) {
                        this.бросьКрафт(who, мир);
                     }

                     if (р.шаг != this.взглядШаг) {
                        this.отпуститьВзгляд(who);
                        this.взглядШаг = р.шаг;
                     }

                     if (!топорВДеле(р.шаг)) {
                        убратьТопор(who);
                     }

                     switch (р.шаг) {
                        case ТОПОР:
                           this.топор(who, мир, р);
                           break;
                        case ИСКАТЬ:
                           this.искать(who, мир, р);
                           break;
                        case СПРОСИТЬ:
                           this.спросить(who, мир, р);
                           break;
                        case ИДТИ:
                           this.идти(who, мир, р);
                           break;
                        case РУБИТЬ:
                           this.рубить(who, мир, р);
                           break;
                        case СПУСК:
                           this.спуск(who, мир, р);
                           break;
                        case ОТДАТЬ:
                        case ПРИ_ВСТРЕЧЕ:
                        case МЕСТО:
                           this.отдать(who, мир, р);
                           break;
                        case СУНДУК:
                           this.вСундук(who, мир, р);
                           break;
                        case ПРЯТАТЬСЯ:
                           this.прятаться(who, мир, р);
                           break;
                        case ДОЛОЖИТЬ:
                           this.доложить(who, мир, р);
                           break;
                        case ЖДАТЬ:
                           this.ждать(who, мир, р);
                           break;
                        case КРАФТ:
                           this.крафт(who, мир, р);
                     }
                  }
               }
            }
         }
      } else {
         this.кончил = true;
      }
   }

   private void бросить(BoryaEntity who, class_3218 мир, Request р) {
      if (р.шаг != Request.Шаг.ОТДАТЬ && р.шаг != Request.Шаг.СУНДУК && р.шаг != Request.Шаг.ПРЯТАТЬСЯ) {
         if (Sleep.тыЛёг(мир, who)) {
            if (наВысоте(р)) {
               р.шаг = Request.Шаг.СПУСК;
            } else {
               р.спал = true;
               this.уступил = true;
               McFriend.LOGGER.info("Боря: дрова — ты лёг, иду спать; утром дорублю ({}/{})", р.нарублено, р.сколько);
            }
         } else {
            if (р.помощь && р.заМной && р.бросил.isEmpty() && ушёлОтРубки(мир, р)) {
               р.бросил = "за мной";
               р.ушёл = р.взялсяРядом;
               McFriend.LOGGER.info("Боря: дрова — кнопка нажата, ты ушёл: бросаю и догоняю ({})", р.нарублено);
            }

            String почему = "";
            if ("хватит".equals(р.бросил) || "не надо".equals(р.бросил) || "за мной".equals(р.бросил)) {
               почему = р.бросил;
            } else if (дождь(мир, who)) {
               почему = "дождь";
            } else if (Tiredness.устал(who)) {
               почему = "устал";
            }

            if (!почему.isEmpty() && (!почему.equals(р.бросил) || р.шаг != Request.Шаг.СПУСК)) {
               if (!почему.equals(р.бросил)) {
                  р.бросил = почему;
                  McFriend.LOGGER.info("Боря: дрова — бросаю: {} ({}/{})", new Object[]{почему, р.нарублено, р.сколько});
                  if ("дождь".equals(почему)) {
                     Remark.сказать(who, Lines.ДРОВА_ДОЖДЬ_ПОШЁЛ, this);
                  }
               }

               this.отпуститьРубку(who, мир);
               р.шаг = наВысоте(р) ? Request.Шаг.СПУСК : this.кудаНести(who, мир, р);
            }
         }
      }
   }

   private int вернутьНеУмею(BoryaEntity who, class_3222 ты) {
      class_1263 мешок = who.bag();
      int вернул = 0;

      for (int i = 0; i < мешок.method_5439(); i++) {
         class_1799 s = мешок.method_5438(i);
         if (Axes.ступень(s) > 0 && !Axes.годится(s)) {
            мешок.method_5447(i, class_1799.field_8037);
            Toss.подНоги(who, s, ты.method_73189());
            вернул++;
         }
      }

      class_1799 вРуке = who.method_6047();
      if (Axes.ступень(вРуке) > 0 && !Axes.годится(вРуке)) {
         who.method_6122(class_1268.field_5808, class_1799.field_8037);
         Toss.подНоги(who, вРуке, ты.method_73189());
         вернул++;
      }

      return вернул;
   }

   private static boolean топорВДеле(Request.Шаг шаг) {
      return шаг == Request.Шаг.ТОПОР
         || шаг == Request.Шаг.ИСКАТЬ
         || шаг == Request.Шаг.СПРОСИТЬ
         || шаг == Request.Шаг.ИДТИ
         || шаг == Request.Шаг.РУБИТЬ
         || шаг == Request.Шаг.СПУСК;
   }

   private static void убратьТопор(BoryaEntity who) {
      class_1799 вРуке = who.method_6047();
      if (Axes.ступень(вРуке) > 0) {
         who.method_6122(class_1268.field_5808, class_1799.field_8037);
         var остаток = who.stow(вРуке);
         if (!остаток.method_7960() && who.method_6047().method_7960()) {
            who.method_6122(class_1268.field_5808, остаток);
         } else if (!остаток.method_7960()) {
            class_2248.method_9577(who.method_73183(), who.method_24515(), остаток);
         }
      }
   }

   private void отпуститьРубку(BoryaEntity who, class_3218 мир) {
      if (this.рублю != null) {
         мир.method_8517(who.method_5628(), this.рублю, -1);
         this.рублю = null;
      }
   }

   public static boolean дождь(class_3218 мир, BoryaEntity who) {
      class_2338 где = who.method_24515().method_10084();
      return мир.method_8419() && ((class_1959)мир.method_23753(где).comp_349()).method_48162(где, мир.method_8615()) == class_1963.field_9382;
   }

   public static boolean будетПроситьТопор(BoryaEntity who) {
      if (Axes.лучший(who).method_7960() && Axes.умеет() > 0) {
         Request р = who.дрова();
         if (добычаТопор(who, р)) {
            бросьКубик(who, р);
            return р.кубик == 1;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   static boolean добычаТопор(BoryaEntity who, Request р) {
      return р != null && !р.помощь && Axes.лучший(who).method_7960() && Axes.умеет() > 0 && ДеревянныеВещи.добыча();
   }

   static void бросьКубик(BoryaEntity who, Request р) {
      if (р.кубик == 0) {
         if (р.себе || !(who.method_73183() instanceof class_3218 мир && игрок(мир, р) != null)) {
            р.кубик = 2;
         } else if (кубикСтенда != 1 && кубикСтенда != 2) {
            р.кубик = who.method_59922().method_43048(6) == 0 ? 1 : 2;
         } else {
            р.кубик = кубикСтенда;
         }

         McFriend.LOGGER.info("Боря: дрова — топора нет, «Добыча»: {}", р.кубик == 1 ? "попрошу (1 из 6)" : "сделаю сам в лесу");
      }
   }

   public static boolean отдастКогдаВылезешь(BoryaEntity who) {
      return who.дрова() != null && who.дом().дом() == null;
   }

   private void топор(BoryaEntity who, class_3218 мир, Request р) {
      if (р.помощь && Axes.лучший(who).method_7960()) {
         р.руками = true;
      }

      if (!р.руками && !р.делаетТопор && добычаТопор(who, р)) {
         бросьКубик(who, р);
         if (р.кубик == 2) {
            if (ДеревянныеВещи.топорСейчас(who, мир) != null) {
               р.делаетТопор = true;
               McFriend.LOGGER.info("Боря: дрова — топора нет: сделаю сам в лесу");
            } else {
               р.руками = true;
               McFriend.LOGGER.info("Боря: дрова — топора нет, а лучший здесь не сделать (камня при мне нет): рублю руками, топор потом сразу каменный");
            }
         }
      }

      if (Axes.лучший(who).method_7960() && !р.руками && !р.делаетТопор && Axes.умеет() > 0) {
         class_3222 ты = игрок(мир, р);
         if (ты == null) {
            р.руками = true;
         } else if (!р.просилТопор) {
            if (this.подойти(who, ты.method_24515(), 4.0) && this.видитТебя(who, ты)) {
               р.просилТопор = true;
               р.вопрос = "топор";
               р.ждётДо = мир.method_75260() + 600L;
               int вернул = this.вернутьНеУмею(who, ты);
               Remark.сказать(who, вернул > 0 ? Lines.ДРОВА_НЕ_УМЕЮ : Lines.ДРОВА_НЕТ_ТОПОРА, this);
               McFriend.LOGGER.info("Боря: дрова — топора нет{}, прошу", вернул > 0 ? " (таким не умею, вернул " + вернул + ")" : "");
            }
         } else {
            this.смотреть(who, ты.method_33571());
            if ("руками".equals(р.ответ) || мир.method_75260() > р.ждётДо) {
               р.ответ = "";
               р.вопрос = "";
               if (добычаТопор(who, р) && ДеревянныеВещи.топорСейчас(who, мир) != null) {
                  р.делаетТопор = true;
                  Remark.сказать(who, Lines.ИНСТР_САМ_ТОПОР, this);
                  McFriend.LOGGER.info("Боря: дрова — топора не дали: сделаю сам в лесу");
                  return;
               }

               р.руками = true;
               Remark.сказать(who, Lines.ДРОВА_РУКАМИ, this);
               McFriend.LOGGER.info("Боря: дрова — топора не дали, руками");
            }
         }
      } else {
         this.решитьСколько(who, р);
         this.своиВМешке(who, р);
         р.шаг = Request.Шаг.ИСКАТЬ;
         this.кКрафту(who, мир, р, Request.Шаг.ИСКАТЬ);
      }
   }

   private static boolean полезное(class_1799 s) {
      return (net.donila.friend.port.ToolKinds.material(s) != net.donila.friend.port.ToolKinds.Material.NONE) || Food.edible(s);
   }

   private void решитьСколько(BoryaEntity who, Request р) {
      if (!р.себе) {
         int ступень = р.руками ? 0 : Axes.ступеньУ(who);
         р.сколько = р.помощь ? 100000 : Axes.сколько(ступень, р.выбрано);
      }

      р.вопрос = "";
   }

   private void своиВМешке(BoryaEntity who, Request р) {
      boolean добыча = ДеревянныеВещи.добыча();
      р.своих = добыча ? ДеревянныеВещи.брёвенВМешке(who) : 0;
      р.своихПалок = добыча ? Box.count(who.bag(), ДеревянныеВещи::палка) : 0;
      if (р.своих > 0 || р.своихПалок > 0) {
         McFriend.LOGGER.info("Боря: дрова — своих в мешке: брёвен {}, палок {} (их не отдам)", р.своих, р.своихПалок);
      }
   }

   private boolean кКрафту(BoryaEntity who, class_3218 мир, Request р, Request.Шаг после) {
      if (р.делаетТопор
         && Axes.лучший(who).method_7960()
         && !наВысоте(р)
         && this.прыгнулС == null
         && мир.method_75260() >= this.крафтНеРаньше
         && ДеревянныеВещи.добыча()) {
         ДеревянныеВещи.Заказ какой = ДеревянныеВещи.топорСейчас(who, мир);
         if (какой == null) {
            return false;
         } else {
            List<ДеревянныеВещи.Заказ> топор = List.of(какой);
            ДеревянныеВещи.Дерево есть = ДеревянныеВещи.вМешке(who);
            if (ДеревянныеВещи.хватит(есть, топор, false)
               && (
                  ДеревянныеВещи.хватит(есть, топор, true) || ДеревянныеВещи.верстакРядом(мир, who.method_24515()) != null || ДеревянныеВещи.верстакВМешке(who)
               )) {
               this.отпуститьРубку(who, мир);
               if (this.trip >= 0 && who.trip() == this.trip) {
                  who.stop();
               }

               this.trip = -1;
               this.послеКрафта = после;
               р.шаг = Request.Шаг.КРАФТ;
               McFriend.LOGGER.info("Боря: дрова — дерева на топор хватает ({}): делаю топор", есть);
               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private void крафт(BoryaEntity who, class_3218 мир, Request р) {
      if (this.мастерская == null) {
         if (!Axes.лучший(who).method_7960()) {
            McFriend.LOGGER.info("Боря: дрова — топор уже есть");
            this.учестьКрафт(who, р);
            р.делаетТопор = false;
            this.послеКрафта(р);
            return;
         }

         ДеревянныеВещи.Заказ какой = ДеревянныеВещи.топорСейчас(who, мир);
         if (какой == null) {
            McFriend.LOGGER.info("Боря: дрова — лучший топор здесь уже не сделать: рублю руками");
            this.учестьКрафт(who, р);
            р.делаетТопор = false;
            р.руками = true;
            this.послеКрафта(р);
            return;
         }

         if (!this.крафтИдёт) {
            this.крафтИдёт = true;
            this.брёвенДоКрафта = ДеревянныеВещи.брёвенВМешке(who);
            this.палокДоКрафта = Box.count(who.bag(), ДеревянныеВещи::палка);
         }

         class_2338 верстак = ДеревянныеВещи.верстакРядом(мир, who.method_24515());
         if (верстак == null) {
            if (!ДеревянныеВещи.верстакВМешке(who) && !ДеревянныеВещи.сделатьВерстак(who, мир)) {
               this.крафтНеВышел(who, мир, р, "на верстак не хватило досок");
               return;
            }

            верстак = ДеревянныеВещи.гдеПоставить(мир, who, who.method_24515());
            if (верстак == null || !ДеревянныеВещи.поставитьВерстак(who, мир, верстак)) {
               this.крафтНеВышел(who, мир, р, "верстак поставить негде");
               return;
            }

            this.свойВерстак = верстак;
         }

         this.мастерская = new Мастерская(верстак, List.of(какой));
         this.мастерская.безФразы = true;
         if (ДеревянныеВещи.тыРядом(who) != null) {
            Remark.сказать(who, Lines.ИНСТР_ТОПОР_В_ЛЕСУ, this);
         }

         McFriend.LOGGER.info("Боря: дрова — делаю топор у верстака {}{}", верстак.method_23854(), this.свойВерстак != null ? " (свой, поставил)" : "");
      }

      if (this.мастерская.тик(who, мир, this)) {
         boolean сделал = !this.мастерская.сделал.isEmpty();
         String почему = this.мастерская.почему;
         this.мастерская = null;
         this.забратьСвойВерстак(who, мир);
         if (сделал && !Axes.лучший(who).method_7960()) {
            this.учестьКрафт(who, р);
            р.делаетТопор = false;
            McFriend.LOGGER.info("Боря: дрова — сделал топор в лесу ({}/{})", р.нарублено, р.сколько);
            this.послеКрафта(р);
         } else {
            this.крафтНеВышел(who, мир, р, почему.isEmpty() ? "топора нет" : почему);
         }
      }
   }

   private void учестьКрафт(BoryaEntity who, Request р) {
      if (this.крафтИдёт) {
         this.крафтИдёт = false;
         int ушло = Math.max(0, this.брёвенДоКрафта - ДеревянныеВещи.брёвенВМешке(who));
         if (!р.себе) {
            int изСвоих = Math.min(р.своих, ушло);
            р.своих -= изСвоих;
            р.нарублено = Math.max(0, р.нарублено - (ушло - изСвоих));
         }

         р.своихПалок = Math.max(0, р.своихПалок + Box.count(who.bag(), ДеревянныеВещи::палка) - this.палокДоКрафта);
         McFriend.LOGGER.info("Боря: дрова — на топор и верстак ушло брёвен {}", ушло);
      }
   }

   private void крафтНеВышел(BoryaEntity who, class_3218 мир, Request р, String почему) {
      this.забратьСвойВерстак(who, мир);
      this.учестьКрафт(who, р);
      this.крафтНеВышло++;
      this.крафтНеРаньше = мир.method_75260() + 400L;
      if (this.крафтНеВышло >= 2) {
         р.делаетТопор = false;
         р.руками = true;
      }

      McFriend.LOGGER.info("Боря: дрова — топор в лесу не вышел ({}){}", почему, р.руками ? ": рублю руками" : ": попробую у другого дерева");
      this.послеКрафта(р);
   }

   private void послеКрафта(Request р) {
      р.шаг = this.послеКрафта != null ? this.послеКрафта : Request.Шаг.ИДТИ;
      this.послеКрафта = null;
      this.дерево = null;
      this.стоять = null;
   }

   private void забратьСвойВерстак(BoryaEntity who, class_3218 мир) {
      class_2338 где = this.свойВерстак;
      this.свойВерстак = null;
      if (где != null && мир.method_8320(где).method_27852(class_2246.field_9980)) {
         if (где.method_19770(who.method_73189()) <= 36.0 && ДеревянныеВещи.забратьВерстак(who, мир, где)) {
            McFriend.LOGGER.info("Боря: дрова — забрал свой верстак {}", где.method_23854());
         } else {
            who.запасДерева().уличныйВерстак(где);
            McFriend.LOGGER.info("Боря: дрова — свой верстак {} остался, заберу потом", где.method_23854());
         }
      }
   }

   private void бросьКрафт(BoryaEntity who, class_3218 мир) {
      if (this.мастерская != null) {
         this.мастерская.бросить(who);
         this.мастерская = null;
      }

      this.забратьСвойВерстак(who, мир);
   }

   private void идуСказать(BoryaEntity who, Request р) {
      if (р.идуОткуда != null) {
         if (р.себе && !бросил(р) && р.шаг != Request.Шаг.РУБИТЬ && топорВДеле(р.шаг)) {
            if (р.шаг == Request.Шаг.ИДТИ && !(Math.hypot(who.method_23317() - р.идуОткуда.field_1352, who.method_23321() - р.идуОткуда.field_1350) < 1.5)) {
               р.идуОткуда = null;
               if (ДеревянныеВещи.тыРядом(who) != null) {
                  class_243 куда = this.дерево != null
                     ? class_243.method_24953(this.дерево.низ()).method_1031(0.0, 1.0, 0.0)
                     : who.method_33571().method_1019(class_243.method_1030(0.0F, who.method_36454()).method_1021(8.0));
                  Object знак = new Object();
                  who.смотретьПокаГоворит(куда, знак);
                  Remark.сказать(who, Lines.ИНСТР_ИДУ, знак);
               }
            }
         } else {
            р.идуОткуда = null;
         }
      }
   }

   private boolean себе(BoryaEntity who, class_3218 мир, Request р) {
      if (р.сменилась) {
         р.сменилась = false;
         this.поиск = null;
         this.переменДля = null;
         return false;
      } else {
         if (р.себе
            && (
               р.шаг == Request.Шаг.ОТДАТЬ
                  || р.шаг == Request.Шаг.ПРИ_ВСТРЕЧЕ
                  || р.шаг == Request.Шаг.МЕСТО
                  || р.шаг == Request.Шаг.ДОЛОЖИТЬ
                  || р.шаг == Request.Шаг.ЖДАТЬ
            )) {
            р.шаг = Request.Шаг.СУНДУК;
         }

         if (р.себе && "за мной".equals(р.бросил) && !наВысоте(р)) {
            McFriend.LOGGER.info("Боря: дрова себе — «Иди за мной»: бросил ({}/{}), брёвна при мне", р.нарублено, р.сколько);
            this.готово(who, р, true);
            return true;
         } else if (!топорВДеле(р.шаг) || бросил(р)) {
            return false;
         } else if (р.себе && who.дом().дом() == null && мир.method_18460(who, 48.0) == null) {
            McFriend.LOGGER.info("Боря: дрова себе — дома нет, а ты ушёл: бросаю ({}/{})", р.нарублено, р.сколько);
            р.бросил = "хватит";
            return false;
         } else {
            int перемен = who.запасДерева().перемен();
            if (this.переменДля != р) {
               this.переменДля = р;
               this.виделПеремен = р.переменБыло >= 0 ? р.переменБыло : перемен;
            }

            if (перемен == this.виделПеремен) {
               return false;
            } else {
               this.виделПеремен = перемен;
               List<ДеревянныеВещи.Заказ> нужны = ДеревянныеВещи.наДерево(who, мир);
               if (р.себе
                  && р.нарублено == 0
                  && !наВысоте(р)
                  && ДеревянныеВещи.хватит(ДеревянныеВещи.своё(who, мир, 0), нужны, !ДеревянныеВещи.верстакЕсть(who, мир))) {
                  McFriend.LOGGER.info("Боря: дрова себе — пересчёт в голове: на вещи уже хватает, а я ещё не рубил — в лес не иду");
                  this.готово(who, р, true);
                  return true;
               } else {
                  int ещё = ДеревянныеВещи.брёвенСебе(who, мир, нужны, р.себе ? 0 : Math.max(0, р.тебе));
                  if (ещё == 0) {
                     McFriend.LOGGER
                        .info(
                           "Боря: дрова себе — пересчёт в голове: запаса хватает ({}/{}){}",
                           new Object[]{р.нарублено, р.сколько, р.себе ? ", бросаю" : ", дорублю это дерево и несу тебе"}
                        );
                     if (р.себе) {
                        р.бросил = "хватит";
                     } else {
                        р.сколько = р.нарублено;
                     }

                     return false;
                  } else {
                     int сколько = р.нарублено + ещё;
                     if (сколько != р.сколько) {
                        McFriend.LOGGER
                           .info(
                              "Боря: дрова себе — пересчёт в голове: {} → {} брёвен ({} нарублено), иду дальше", new Object[]{р.сколько, сколько, р.нарублено}
                           );
                        р.сколько = сколько;
                        р.себеНадо = ещё;
                     }

                     return false;
                  }
               }
            }
         }
      }
   }

   private void себеПослеТвоих(BoryaEntity who, class_3218 мир, Request р) {
      if (!р.себе && !р.помощь && р.тебе < 0 && ДеревянныеВещи.добыча() && ЗапасБлоков.днём(мир)) {
         List<ДеревянныеВещи.Заказ> нужны = ДеревянныеВещи.наДерево(who, мир);
         if (!нужны.isEmpty()) {
            int себе = ДеревянныеВещи.брёвенСебе(who, мир, нужны, р.нарублено);
            if (себе > 0) {
               р.тебе = р.нарублено;
               р.себеНадо = себе;
               р.сколько = р.нарублено + себе;
               р.переменБыло = who.запасДерева().перемен();
               McFriend.LOGGER.info("Боря: дрова — твоих {} набрал; рублю себе ещё {} (нужно {})", new Object[]{р.тебе, себе, нужны});
            }
         }
      }
   }

   private void рубитьДальше(BoryaEntity who, class_3218 мир, Request р) {
      if (р.нарублено >= р.сколько && !бросил(р)) {
         this.себеПослеТвоих(who, мир, р);
      }

      if (р.нарублено < р.сколько && !бросил(р)) {
         if (!this.кКрафту(who, мир, р, Request.Шаг.ИСКАТЬ)) {
            р.шаг = Request.Шаг.ИСКАТЬ;
         }
      } else {
         р.шаг = this.кудаНести(who, мир, р);
      }
   }

   public static void себеВТвою(BoryaEntity who, Request р, class_3222 ты, int выбрано) {
      boolean добыча = ДеревянныеВещи.добыча();
      р.себе = false;
      р.сменилась = true;
      р.чей = ты.method_5667();
      р.откуда = ты.method_24515();
      р.выбрано = выбрано;
      р.нарублено = 0;
      р.тебе = -1;
      р.себеНадо = 0;
      р.бросил = "";
      р.далеко = false;
      р.ужеГоворил = false;
      р.своих = добыча ? ДеревянныеВещи.брёвенВМешке(who) : 0;
      р.своихПалок = добыча ? Box.count(who.bag(), ДеревянныеВещи::палка) : 0;
      р.сколько = Axes.сколько(р.руками ? 0 : Axes.ступеньУ(who), выбрано);
      if (!топорВДеле(р.шаг) && р.шаг != Request.Шаг.КРАФТ) {
         р.шаг = наВысоте(р) ? Request.Шаг.СПУСК : Request.Шаг.ИСКАТЬ;
      }

      McFriend.LOGGER.info("Боря: дрова — рубил себе, ты попросил: теперь рублю тебе {} (своих брёвен {}, шаг {})", new Object[]{р.сколько, р.своих, р.шаг});
   }

   public static void себеБросить(BoryaEntity who) {
      Request р = who.дрова();
      if (р != null && р.себе) {
         if (!наВысоте(р)) {
            who.дрова(null);
            McFriend.LOGGER.info("Боря: дрова себе — «Иди за мной»: бросил ({}/{}), брёвна при мне", р.нарублено, р.сколько);
         } else {
            р.бросил = "за мной";
            р.заМной = false;
            McFriend.LOGGER.info("Боря: дрова себе — «Иди за мной»: слезу со столба и брошу");
         }
      }
   }

   private void домойСебе(BoryaEntity who, class_3218 мир, Request р) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null || this.дошёлДомой(who, мир, дом) || this.домойПослал > 5) {
         McFriend.LOGGER.info("Боря: дрова себе — {}: брёвен в мешке {}", дом == null ? "дома нет, ношу с собой" : "дома", ДеревянныеВещи.брёвенВМешке(who));
         this.готово(who, р, true);
      }
   }

   static int своихБрёвен(Request р) {
      return р != null && ДеревянныеВещи.добыча() ? Math.max(0, р.своих) + (р.тебе >= 0 ? Math.max(0, р.нарублено - р.тебе) : 0) : 0;
   }

   static int своихПалок(Request р) {
      return р != null && ДеревянныеВещи.добыча() ? Math.max(0, р.своихПалок) : 0;
   }

   private static List<class_1799> отложитьСвои(BoryaEntity who, Request р) {
      List<class_1799> отложено = new ArrayList<>();
      отложить(who.bag(), ДеревянныеВещи::бревно, своихБрёвен(р), отложено);
      отложить(who.bag(), ДеревянныеВещи::палка, своихПалок(р), отложено);
      return отложено;
   }

   private static void отложить(class_1263 мешок, Predicate<class_1799> что, int сколько, List<class_1799> куда) {
      int осталось = сколько;

      for (int i = мешок.method_5439() - 1; i >= 0 && осталось > 0; i--) {
         class_1799 s = мешок.method_5438(i);
         if (!s.method_7960() && что.test(s)) {
            int взять = Math.min(осталось, s.method_7947());
            куда.add(s.method_7971(взять));
            осталось -= взять;
         }
      }

      мешок.method_5431();
   }

   private static void вернутьСвои(BoryaEntity who, List<class_1799> отложено) {
      for (class_1799 s : отложено) {
         class_1799 остаток = who.stow(s);
         if (!остаток.method_7960()) {
            if (who.method_73183() instanceof net.minecraft.class_3218 dropWorld) who.method_5775(dropWorld, остаток);
         }
      }
   }

   static int несётТвоего(BoryaEntity who, Request р) {
      int брёвен = 0;
      int палок = 0;
      int прочего = 0;
      class_1263 мешок = who.bag();

      for (int i = 0; i < мешок.method_5439(); i++) {
         class_1799 s = мешок.method_5438(i);
         if (!s.method_7960() && упавшееСДерева(s)) {
            if (ДеревянныеВещи.бревно(s)) {
               брёвен += s.method_7947();
            } else if (ДеревянныеВещи.палка(s)) {
               палок += s.method_7947();
            } else {
               прочего += s.method_7947();
            }
         }
      }

      return Math.max(0, брёвен - своихБрёвен(р)) + Math.max(0, палок - своихПалок(р)) + прочего;
   }

   private void подобранное(BoryaEntity who, Request р) {
      BoryaEntity.Подобрал п = who.подобрал();
      if (п != null && п != this.виделПодобранное) {
         this.виделПодобранное = п;
         if (п.что().method_31574(class_1802.field_8279)) {
            Remark.сказать(who, Lines.ДРОВА_ЯБЛОКО, this);
         } else if (р.шаг == Request.Шаг.ТОПОР && "топор".equals(р.вопрос) && п.от() != null) {
            if (Axes.годится(п.что())) {
               if (!who.снаряжение().показать(who, п.что(), п.от(), Lines.ДРОВА_ВЗЯЛ_ТОПОР, Set.of())) {
                  Remark.сказать(who, Lines.ДРОВА_ВЗЯЛ_ТОПОР, this);
               }

               McFriend.LOGGER.info("Боря: дрова — ты дал топор: {}", п.что().method_7909());
            } else if (Axes.ступень(п.что()) > 0) {
               boolean подержит = false;
               if (who.method_73183() instanceof class_3218 мир) {
                  class_3222 var8 = игрок(мир, р);
                  if (var8 instanceof class_3222) {
                     подержит = who.снаряжение().подержатьИВернуть(who, п.что(), var8);
                     if (!подержит) {
                        this.вернутьНеУмею(who, var8);
                     }

                     var8.method_7353(class_2561.method_43471("mcfriend.gear.no_axe").method_27692(class_124.field_1080), false);
                  }
               }

               р.ждётДо = who.method_73183().method_75260() + 600L;
               if (!подержит) {
                  Remark.сказать(who, Lines.ДРОВА_НЕ_УМЕЮ, this);
               }

               McFriend.LOGGER.info("Боря: дрова — ты дал топор {}, таким не умею — {}", п.что().method_7909(), подержит ? "подержу, скажу и верну" : "вернул");
            } else if (полезное(п.что())) {
               р.ждётДо = who.method_73183().method_75260() + 600L;
               Remark.сказать(who, Lines.ДРОВА_СПАСИБО_А_ТОПОР, this);
            }
         }
      }
   }

   private void искать(BoryaEntity who, class_3218 мир, Request р) {
      if (this.поиск != null || !this.наверх(who, мир, р)) {
         if (р.помощь && this.поиск == null) {
            if (this.сессияКончилась(who, мир, р)) {
               р.шаг = Request.Шаг.ОТДАТЬ;
               return;
            }

            Chops.Рубка ты = Chops.последняя(р.чей);
            this.твоёСейчас(мир, р, ты.где());
            this.поиск = new Trees.Поиск(ты.где(), this.поискДальше ? 64 : 16);
         }

         if (р.помощь && this.подождуСказал) {
            class_3222 var5 = игрок(мир, р);
            if (var5 instanceof class_3222) {
               this.смотретьНа(who, var5);
            }
         }

         if (this.поиск == null) {
            class_2338 где = р.далеко ? who.method_24515() : р.откуда;
            this.поиск = new Trees.Поиск(где, радиусПоиска(who, р));
         }

         if (this.поиск.шаг(мир)) {
            Trees.Дерево д = this.выбрать(who, мир, р, this.поиск.найдено());
            McFriend.LOGGER
               .info(
                  "Боря: дрова — найдено деревьев {}, негодных {} — выбрал {}",
                  new Object[]{
                     this.поиск.найдено().size(),
                     this.поиск.негодные(),
                     д == null ? "никакое" : д.порода() + " у " + д.низ().method_23854() + (д.гигант() ? " (гигант)" : "") + (д.твоё() ? " (твоё)" : "")
                  }
               );
            this.поиск = null;
            if (д != null || !р.помощь) {
               this.поискДальше = false;
               this.подождуСказал = false;
               if (д == null) {
                  this.нетДеревьев(who, мир, р);
               } else {
                  р.дерево = д.низ();
                  this.дерево = д;
                  this.запомнить(р, д);
                  if (р.помощь) {
                     this.сказатьПроДерево(who, мир, р, д);
                  }

                  if (д.твоё() && !р.можноТвоё) {
                     р.шаг = Request.Шаг.СПРОСИТЬ;
                  } else {
                     р.шаг = Request.Шаг.ИДТИ;
                  }
               }
            } else if (!this.поискДальше) {
               this.поискДальше = true;
            } else {
               this.поискДальше = false;
               if (!this.сессияКончилась(who, мир, р) && this.твоёСтоит(мир)) {
                  р.шаг = Request.Шаг.ЖДАТЬ;
                  this.ждуИскатьВ = мир.method_75260() + 40L;
               } else {
                  р.шаг = Request.Шаг.ОТДАТЬ;
               }
            }
         }
      }
   }

   private boolean наверх(BoryaEntity who, class_3218 мир, Request р) {
      if (this.наверхТрип >= 0 && who.trip() == this.наверхТрип) {
         return true;
      } else {
         class_2338 ноги = who.method_24515();
         if (WalkerEntity.выбрался(мир, ноги)) {
            if (this.наверхТрип >= 0) {
               who.строить(false);
               this.наверхТрип = -1;
               р.откуда = who.method_24515();
               McFriend.LOGGER.info("Боря: дрова — выбрался наверх в {}, ищу дерево отсюда", р.откуда.method_23854());
            }

            return false;
         } else if (this.наверхТрип >= 0) {
            who.строить(false);
            this.наверхТрип = -1;
            this.наверхНеДо = мир.method_75260() + 1200L;
            McFriend.LOGGER.info("Боря: дрова — наверх не выбрался ({}), ищу дерево, как было", who.method_24515().method_23854());
            return false;
         } else if (мир.method_75260() < this.наверхНеДо) {
            return false;
         } else {
            who.вплавь(true);
            who.hurry(true);
            who.строить(true);
            if (!who.выбратьсяНаверх()) {
               who.строить(false);
               this.наверхНеДо = мир.method_75260() + 1200L;
               return false;
            } else {
               this.наверхТрип = who.trip();
               McFriend.LOGGER.info("Боря: дрова — под землёй ({}), сперва наверх", who.method_24515().method_23854());
               return true;
            }
         }
      }
   }

   private Trees.Дерево выбрать(BoryaEntity who, class_3218 мир, Request р, List<Trees.Дерево> найдено) {
      List<Trees.Дерево> годные = new ArrayList<>();

      for (Trees.Дерево д : найдено) {
         if (!р.нельзя.contains(д.низ().method_10063()) && д.брёвна().stream().noneMatch(б -> р.нельзя.contains(б.method_10063()))) {
            годные.add(д);
         }
      }

      Роща роща = who.роща();
      if (!р.помощь && Роща.уДома(who)) {
         List<Trees.Дерево> изРощи = годные.stream().filter(роща::своё).toList();
         if (!изРощи.isEmpty()) {
            годные = new ArrayList<>(изРощи);
         }
      }

      List<Trees.Дерево> обычные = годные.stream().filter(дx -> !роща.гигант(дx)).toList();
      List<Trees.Дерево> выбор = обычные.isEmpty() ? годные : обычные;
      if (выбор.isEmpty()) {
         return null;
      } else {
         Set<class_2248> твоя = Chops.породы(мир, р.чей);
         List<Trees.Дерево> твоейПороды = выбор.stream().filter(дx -> твоя.contains(дx.порода())).toList();
         if (!твоейПороды.isEmpty()) {
            выбор = твоейПороды;
         } else if (!твоя.isEmpty() && !р.другаяСказал) {
            р.другаяСказал = true;
            Remark.сказать(who, Lines.ДРОВА_ДРУГАЯ_ПОРОДА, this);
         }

         return выбор.stream().min(Comparator.comparingDouble(дx -> дx.низ().method_10262(who.method_24515()))).orElse(null);
      }
   }

   private static int радиусПоиска(BoryaEntity who, Request р) {
      if (р.далеко) {
         return 64;
      } else {
         return р.себе && who.дом().дом() == null ? Math.min(радиус, 32) : радиус;
      }
   }

   private void нетДеревьев(BoryaEntity who, class_3218 мир, Request р) {
      boolean себеБезДома = р.себе && who.дом().дом() == null;
      if (!р.далеко && !себеБезДома) {
         class_2338 лес = лесПоКарте(мир, р.откуда);
         if (лес != null) {
            р.далеко = true;
            Remark.сказать(who, Lines.ДРОВА_ИЩУ_ДАЛЬШЕ, this);
            McFriend.LOGGER.info("Боря: дрова — рядом нет, иду к лесу у {}", лес.method_23854());
            if (this.послать(who, лес)) {
               this.идтиДо = мир.method_75260() + 2400L;
            }

            return;
         }
      }

      if (р.далеко && this.trip >= 0 && who.trip() == this.trip && мир.method_75260() < this.идтиДо) {
         this.паузаДо = мир.method_75260() + 40L;
      } else {
         McFriend.LOGGER.info("Боря: дрова — деревьев нет и в {} блоках", себеБезДома ? 32 : 256);
         р.бросил = "нет деревьев";
         if (р.себе) {
            who.запасДерева().нетДеревьев(мир);
            р.шаг = Request.Шаг.СУНДУК;
         } else {
            р.шаг = Request.Шаг.ОТДАТЬ;
         }
      }
   }

   static class_2338 лесПоКарте(class_3218 мир, class_2338 откуда) {
      class_2338 лучший = null;
      double ближе = Double.MAX_VALUE;

      for (int dx = -256; dx <= 256; dx += 16) {
         for (int dz = -256; dz <= 256; dz += 16) {
            double d = Math.hypot(dx, dz);
            if (!(d > 256.0) && !(d < 32.0) && !(d >= ближе)) {
               class_2338 где = new class_2338(откуда.method_10263() + dx, откуда.method_10264(), откуда.method_10260() + dz);
               class_6880<class_1959> местность = мир.method_23753(где);
               if (местность.method_40220(class_6908.field_36517)
                  || местность.method_40220(class_6908.field_36515)
                  || местность.method_40220(class_6908.field_36516)
                  || местность.method_40220(class_6908.field_37392)) {
                  лучший = где;
                  ближе = d;
               }
            }
         }
      }

      return лучший;
   }

   private void спросить(BoryaEntity who, class_3218 мир, Request р) {
      class_3222 ты = игрок(мир, р);
      if (ты == null) {
         this.нельзяЭто(р);
      } else if (!"твоё".equals(р.вопрос)) {
         if (this.подойти(who, ты.method_24515(), 4.0) && this.видитТебя(who, ты)) {
            р.вопрос = "твоё";
            р.ответ = "";
            р.ждётДо = мир.method_75260() + 1200L;
            Remark.сказать(who, Lines.ДРОВА_МОЖНО_ТВОЁ, this);
            McFriend.LOGGER.info("Боря: дрова — спрашиваю про твоё дерево у {}", р.дерево == null ? "?" : р.дерево.method_23854());
         }
      } else {
         this.смотреть(who, ты.method_33571());
         if ("можно".equals(р.ответ)) {
            р.можноТвоё = true;
            р.вопрос = "";
            р.ответ = "";
            Remark.сказать(who, Lines.ДРОВА_МОЖНО, this);
            р.шаг = Request.Шаг.ИДТИ;
         } else {
            if ("нельзя".equals(р.ответ) || мир.method_75260() > р.ждётДо) {
               Remark.сказать(who, Lines.ДРОВА_НЕЛЬЗЯ, this);
               this.нельзяЭто(р);
            }
         }
      }
   }

   private void нельзяЭто(Request р) {
      if (р.дерево != null) {
         р.нельзя.add(р.дерево.method_10063());
      }

      р.дерево = null;
      р.брёвнаДерева.clear();
      р.вопрос = "";
      р.ответ = "";
      this.дерево = null;
      р.шаг = Request.Шаг.ИСКАТЬ;
   }

   private void идти(BoryaEntity who, class_3218 мир, Request р) {
      if (this.дерево == null) {
         this.дерево = this.изПамяти(мир, р);
         if (this.дерево == null || this.дерево.осталось(мир) == 0) {
            this.нельзяЭто(р);
            return;
         }
      }

      if (this.стоять != null) {
         double доМеста = Math.hypot(who.method_23317() - (this.стоять.method_10263() + 0.5), who.method_23321() - (this.стоять.method_10260() + 0.5));
         boolean идёт = this.trip >= 0 && who.trip() == this.trip;
         boolean дошёл = доМеста < 0.6 && Math.abs(who.method_23318() - this.стоять.method_10264()) < 1.0
            || !идёт && доМеста < 1.6 && who.method_24828() && this.следующееБревно(who, мир) != null;
         if (дошёл) {
            who.stop();
            this.trip = -1;
            who.вплавь(false);
            р.шаг = Request.Шаг.РУБИТЬ;
            this.хочуУпавшее(who, мир);
         } else if (this.trip >= 0 && who.trip() == this.trip && мир.method_75260() < this.идтиДо) {
            class_243 ствол = class_243.method_24953(this.дерево.низ()).method_1031(0.0, 1.0, 0.0);
            if (доМеста < 5.0 && Gaze.вбокДо(who, ствол) < 60.0) {
               this.смотреть(who, ствол);
            } else {
               this.отпуститьВзгляд(who);
            }
         } else {
            who.stop();
            this.trip = -1;
            this.плохиеМеста.add(this.стоять.method_10063());
            this.стоять = null;
            if (++this.неДошёл >= 2) {
               McFriend.LOGGER.info("Боря: дрова — до дерева {} не дошёл", this.дерево.низ().method_23854());
               this.неДошёл = 0;
               this.плохиеМеста.clear();
               this.нельзяЭто(р);
            }
         }
      } else if (!who.отвечает()) {
         this.стоять = гдеСтоять(мир, this.дерево, who, this.плохиеМеста);
         if (this.стоять == null) {
            McFriend.LOGGER.info("Боря: дрова — встать у дерева {} негде", this.дерево.низ().method_23854());
            this.нельзяЭто(р);
         } else {
            this.отпуститьВзгляд(who);
            if (!this.послать(who, this.стоять)) {
               this.нельзяЭто(р);
            } else {
               this.идтиДо = мир.method_75260() + 400L + (long)(Math.sqrt(this.стоять.method_10262(who.method_24515())) * 10.0);
            }
         }
      }
   }

   static class_2338 гдеСтоять(class_3218 мир, Trees.Дерево д, BoryaEntity who, LongOpenHashSet плохие) {
      class_2338 низ = д.низ();

      while (низ.method_10264() > мир.method_31607() && мир.method_8320(низ.method_10074()).method_26220(мир, низ.method_10074()).method_1110()) {
         низ = низ.method_10074();
      }

      List<class_2338> ствол = new ArrayList<>();
      ствол.add(низ);
      if (д.гигант()) {
         ствол.add(низ.method_10078());
         ствол.add(низ.method_10072());
         ствол.add(низ.method_10078().method_10072());
      }

      int рост = (int)Math.ceil(who.method_17682());
      class_2338 лучшее = null;
      double лучше = Double.MAX_VALUE;

      for (class_2338 б : ствол) {
         for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
               for (int dy = -1; dy <= 1; dy++) {
                  class_2338 ноги = б.method_10069(dx, dy, dz);
                  if (!ствол.contains(ноги.method_33096(б.method_10264())) && !плохие.contains(ноги.method_10063()) && можноСтоять(мир, ноги, рост)) {
                     double доСтвола = Double.MAX_VALUE;

                     for (class_2338 с : ствол) {
                        доСтвола = Math.min(доСтвола, Math.hypot(ноги.method_10263() - с.method_10263(), ноги.method_10260() - с.method_10260()));
                     }

                     double оценка = доСтвола * 100.0 + Math.sqrt(ноги.method_10262(who.method_24515()));
                     if (оценка < лучше) {
                        лучшее = ноги;
                        лучше = оценка;
                     }
                  }
               }
            }
         }
      }

      if (лучшее != null && лучше >= 150.0) {
         McFriend.LOGGER
            .info(
               "Боря: дрова — встать вплотную нельзя ({}), встану в {} от ствола",
               почемуНеВплотную(мир, ствол, рост),
               String.format("%.1f", Math.floor(лучше / 100.0 * 10.0) / 10.0)
            );
      }

      return лучшее;
   }

   static String почемуНеВплотную(class_3218 мир, List<class_2338> ствол, int рост) {
      class_2338 б = ствол.get(0);

      for (class_2350 к : class_2353.field_11062) {
         class_2338 ноги = б.method_10093(к);
         if (!ствол.contains(ноги)) {
            return к
               + ": под ногами "
               + мир.method_8320(ноги.method_10074()).method_26204()
               + ", в ногах "
               + мир.method_8320(ноги).method_26204()
               + ", выше "
               + мир.method_8320(ноги.method_10084()).method_26204()
               + ", рост "
               + рост;
         }
      }

      return "?";
   }

   static boolean можноСтоять(class_3218 мир, class_2338 ноги, int рост) {
      if (!мир.method_8320(ноги.method_10074()).method_26206(мир, ноги.method_10074(), class_2350.field_11036)) {
         return false;
      } else {
         for (int i = 0; i < рост; i++) {
            class_2680 s = мир.method_8320(ноги.method_10086(i));
            if (!s.method_26220(мир, ноги.method_10086(i)).method_1110() || !s.method_26227().method_15769()) {
               return false;
            }
         }

         return true;
      }
   }

   private void хочуУпавшее(BoryaEntity who, class_3218 мир) {
      if (this.дерево != null) {
         class_238 рамка = this.дерево.рамка();
         who.хочу("дерево", лежит -> рамка.method_1006(лежит.method_73189()) && упавшееСДерева(лежит.method_6983()), мир.method_75260() + 6000L);
      }
   }

   static boolean упавшееСДерева(class_1799 s) {
      return s.method_31573(class_3489.field_15539)
         || s.method_31573(class_3489.field_15528)
         || s.method_31574(class_1802.field_8279)
         || s.method_31574(class_1802.field_8600);
   }

   private void рубить(BoryaEntity who, class_3218 мир, Request р) {
      if (who.field_6012 % 200 == 0 && this.дерево != null) {
         McFriend.LOGGER
            .info(
               "Боря: дрова — рублю {}/{}: бревно {}, прыжок {}, на земле {}, столб {}, осталось {}, выше есть {}",
               new Object[]{
                  р.нарублено,
                  р.сколько,
                  this.рублю == null ? "—" : this.рублю.method_23854(),
                  this.прыгнулС != null,
                  who.method_24828(),
                  р.столб.size(),
                  this.дерево.осталось(мир),
                  this.вышеЕсть(who, мир)
               }
            );
      }

      if (this.дерево == null) {
         this.дерево = this.изПамяти(мир, р);
         if (this.дерево == null) {
            р.шаг = наВысоте(р) ? Request.Шаг.СПУСК : Request.Шаг.ИСКАТЬ;
            return;
         }
      }

      this.искатьЗаранее(who, мир, р);
      if (this.прыгнулС != null) {
         this.прыжок(who, мир, р);
      } else if (!р.делаетТопор || who.field_6012 % 10 != 0 || !this.кКрафту(who, мир, р, Request.Шаг.ИДТИ)) {
         if (!who.отвечает()) {
            if (who.роща().гигант(this.дерево) && р.нарублено >= р.сколько) {
               this.деревоКончилось(who, мир, р);
            } else {
               if (this.рублю == null) {
                  this.рублю = this.следующееБревно(who, мир);
               }

               if (this.рублю == null) {
                  if (!р.мост.isEmpty() || !this.вышеЕсть(who, мир) || р.столб.size() >= 32 || !this.начатьПрыжок(who, мир, р)) {
                     if (р.столб.isEmpty() || !this.мостик(who, мир, р)) {
                        if (!this.наСвоём(who, р) && this.дерево.осталось(мир) > 0 && this.неДошёл < 2) {
                           this.неДошёл++;
                           this.плохиеМеста.add(who.method_24515().method_10063());
                           this.стоять = null;
                           р.шаг = Request.Шаг.ИДТИ;
                        } else {
                           this.неДошёл = 0;
                           this.плохиеМеста.clear();
                           this.деревоКончилось(who, мир, р);
                        }
                     }
                  }
               } else {
                  class_2680 s = мир.method_8320(this.рублю);
                  if (!s.method_27852(this.дерево.порода())) {
                     мир.method_8517(who.method_5628(), this.рублю, -1);
                     this.рублю = null;
                  } else {
                     class_2338 мешает = this.наПути(who, мир, this.рублю);
                     if (мешает != null) {
                        class_2680 м = мир.method_8320(мешает);
                        if (мягкое(мир, мешает, м)) {
                           this.удар(who, мир, мешает, м);
                        } else {
                           мир.method_8517(who.method_5628(), this.рублю, -1);
                           if (м.method_27852(this.дерево.порода()) && this.дерево.брёвна().contains(мешает) && !this.недостать.contains(мешает)) {
                              this.рублю = мешает;
                           } else {
                              this.недостать.add(this.рублю);
                              this.рублю = null;
                           }
                        }
                     } else {
                        this.взятьТопор(who);
                        if (this.удар(who, мир, this.рублю, s)) {
                           this.срубил(who, мир, р);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private class_2338 следующееБревно(BoryaEntity who, class_3218 мир) {
      class_243 глаза = who.method_33571();
      class_2338 лучшее = null;
      double лучше = Double.MAX_VALUE;
      if (!who.method_24515().equals(this.недостатьОткуда)) {
         this.недостать.clear();
         this.недостатьОткуда = who.method_24515().method_10062();
      }

      for (class_2338 б : this.дерево.брёвна()) {
         if (мир.method_8320(б).method_27852(this.дерево.порода()) && !this.недостать.contains(б)) {
            double d = глаза.method_1022(class_243.method_24953(б));
            double оценка = б.method_10264() * 100.0 + d;
            if (d <= 4.5 && оценка < лучше && this.можноДостать(who, мир, б)) {
               лучшее = б;
               лучше = оценка;
            }
         }
      }

      return лучшее;
   }

   private class_2338 наПути(BoryaEntity who, class_3218 мир, class_2338 цель) {
      class_2338 мешает = this.луч(who, мир, цель, class_243.method_24953(цель));
      if (мешает == null) {
         return null;
      } else {
         class_2680 м = мир.method_8320(мешает);
         boolean своё = this.дерево != null && м.method_27852(this.дерево.порода()) && this.дерево.брёвна().contains(мешает);
         if (!мягкое(мир, мешает, м) && !своё) {
            for (class_243 сдвиг : МИМО) {
               if (this.луч(who, мир, цель, class_243.method_24953(цель).method_1019(сдвиг)) == null) {
                  return null;
               }
            }
         }

         return мешает;
      }
   }

   private class_2338 луч(BoryaEntity who, class_3218 мир, class_2338 цель, class_243 куда) {
      class_3965 луч = мир.method_17742(new class_3959(who.method_33571(), куда, class_3960.field_17559, class_242.field_1348, who));
      return луч.method_17783() != class_240.field_1333 && !луч.method_17777().equals(цель) ? луч.method_17777().method_10062() : null;
   }

   private boolean можноДостать(BoryaEntity who, class_3218 мир, class_2338 бревно) {
      class_2338 мешает = this.наПути(who, мир, бревно);
      if (мешает == null) {
         return true;
      } else {
         class_2680 s = мир.method_8320(мешает);
         return мягкое(мир, мешает, s) || s.method_27852(this.дерево.порода()) && this.дерево.брёвна().contains(мешает);
      }
   }

   static boolean мягкое(class_3218 мир, class_2338 где, class_2680 s) {
      return Placed.of(мир).есть(где)
         ? false
         : s.method_26204() instanceof class_2397
            || s.method_45474()
            || s.method_27852(class_2246.field_10302)
            || s.method_27852(class_2246.field_37544)
            || s.method_27852(class_2246.field_37546)
            || s.method_27852(class_2246.field_37547)
            || s.method_27852(class_2246.field_28680)
            || s.method_27852(class_2246.field_10477);
   }

   private void запомнить(Request р, Trees.Дерево д) {
      р.брёвнаДерева.clear();

      for (class_2338 б : д.брёвна()) {
         р.брёвнаДерева.add(б.method_10063());
      }

      р.деревоГигант = д.гигант();
      р.деревоТвоё = д.твоё();
   }

   private Trees.Дерево изПамяти(class_3218 мир, Request р) {
      if (р.брёвнаДерева.isEmpty()) {
         Trees.Дерево д = р.дерево == null ? null : Trees.разглядеть(мир, р.дерево, null, р.нарублено > 0);
         if (д != null) {
            this.запомнить(р, д);
         }

         return д;
      } else {
         List<class_2338> стоят = new ArrayList<>();
         class_2248 порода = null;
         LongListIterator var5 = р.брёвнаДерева.iterator();

         while (var5.hasNext()) {
            long к = (Long)var5.next();
            class_2338 б = class_2338.method_10092(к);
            class_2680 s = мир.method_8320(б);
            if (Trees.бревно(s) && (порода == null || s.method_27852(порода))) {
               порода = s.method_26204();
               стоят.add(б);
            }
         }

         if (стоят.isEmpty()) {
            return null;
         } else {
            стоят.sort(
               Comparator.<class_2338>comparingInt(бx -> бx.method_10264()).thenComparingInt(бx -> бx.method_10263()).thenComparingInt(бx -> бx.method_10260())
            );
            return new Trees.Дерево(стоят.get(0), порода, List.copyOf(стоят), р.деревоГигант, р.деревоТвоё);
         }
      }
   }

   private boolean вышеЕсть(BoryaEntity who, class_3218 мир) {
      double голова = who.method_23320();

      for (class_2338 б : this.дерево.брёвна()) {
         if (мир.method_8320(б).method_27852(this.дерево.порода())
            && б.method_10264() + 0.5 > голова
            && Math.hypot(б.method_10263() + 0.5 - who.method_23317(), б.method_10260() + 0.5 - who.method_23321()) <= 4.5) {
            return true;
         }
      }

      return false;
   }

   private void взятьТопор(BoryaEntity who) {
      class_1799 held = who.method_6047();
      class_1799 best = Axes.лучший(who);
      if (held == best) return;
      class_1263 bag = who.bag();
      for (int slot = 0; slot < bag.method_5439(); slot++) {
         if (best.method_7960() || bag.method_5438(slot) != best) continue;
         class_1799 axe = bag.method_5441(slot);
         who.method_6122(class_1268.field_5808, axe);
         if (!held.method_7960()) {
            if (bag.method_5438(slot).method_7960() && bag.method_5437(slot, held)) {
               bag.method_5447(slot, held);
            } else {
               var remainder = who.stow(held);
               if (!remainder.method_7960()) class_2248.method_9577(who.method_73183(), who.method_24515(), remainder);
            }
         }
         return;
      }
      if (Axes.ступень(held) > 0 && !Axes.годится(held)) убратьТопор(who);
   }

   private class_1799 strikingTool;
   private boolean удар(BoryaEntity who, class_3218 мир, class_2338 где, class_2680 s) {
      var tool = who.method_6047();
      if (tool.method_7960()) tool = class_1799.field_8037;
      if (!где.equals(this.бьёт) || this.strikingTool != tool) {
         this.strikingTool = tool;
         this.бьёт = где.method_10062();
         this.сделано = 0.0;
         this.взмах = 0;
      }

      class_243 середина = class_243.method_24953(где);
      class_243 куда = середина;
      if (Math.hypot(середина.field_1352 - who.method_23317(), середина.field_1350 - who.method_23321()) < 0.3) {
         double поворот = Math.toRadians(who.method_5791());
         куда = new class_243(середина.field_1352 - Math.sin(поворот) * 0.35, где.method_10264() + 1.0, середина.field_1350 + Math.cos(поворот) * 0.35);
      }

      this.смотреть(who, куда);
      who.eyes().ноги(куда, true);
      if (this.взмах++ % 5 == 0) {
         who.method_6104(class_1268.field_5808);
         class_2498 звук = s.method_26231();
         мир.method_8396(null, где, звук.method_10596(), class_3419.field_15245, (звук.method_10597() + 1.0F) / 8.0F, звук.method_10599() * 0.5F);
         мир.method_14199(new class_2388(class_2398.field_11217, s), false, false, середина.field_1352, середина.field_1351, середина.field_1350, 6, 0.3, 0.3, 0.3, 0.02);
      }

      double тиков = Math.max(1.0, Breaking.ticks(мир, где, s, who));
      this.сделано += 1.0 / тиков;
      мир.method_8517(who.method_5628(), где, Math.min(9, (int)(this.сделано * 10.0)));
      if (this.сделано < 1.0) {
         return false;
      } else {
         мир.method_8517(who.method_5628(), где, -1);
         мир.method_8651(где, true, who);
         who.подобрать(где);
         this.бьёт = null;
         return true;
      }
   }

   private void срубил(BoryaEntity who, class_3218 мир, Request р) {
      this.рублю = null;
      р.нарублено++;

      for (class_2338 б : this.дерево.брёвна()) {
         if (мир.method_8320(б).method_27852(this.дерево.порода())) {
            р.дерево = б;
            break;
         }
      }

      class_1799 топор = who.method_6047();
      if (Axes.ступень(топор) > 0) {
         топор.method_7970(1, who, class_1304.field_6173);
         if (who.method_6047().method_7960() && Axes.лучший(who).method_7960()) {
            р.сколько = Math.min(р.сколько, 16);
            р.бросил = "топор";
            McFriend.LOGGER.info("Боря: дрова — топор сломался, запасного нет ({}/{})", р.нарублено, р.сколько);
         }
      }
   }

   private void деревоКончилось(BoryaEntity who, class_3218 мир, Request р) {
      McFriend.LOGGER
         .info(
            "Боря: дрова — дерево у {} всё ({}/{}), осталось брёвен {}{}",
            new Object[]{
               this.дерево.низ().method_23854(),
               р.нарублено,
               р.сколько,
               this.дерево.осталось(мир),
               this.дерево.осталось(мир) == 0
                  ? ""
                  : " "
                     + this.дерево
                        .брёвна()
                        .stream()
                        .filter(б -> мир.method_8320(б).method_27852(this.дерево.порода()))
                        .limit(4L)
                        .map(class_2382::method_23854)
                        .toList()
                     + ", стою "
                     + who.method_24515().method_23854()
            }
         );
      who.роща().срубил(мир, this.дерево);
      р.нельзя.add(this.дерево.низ().method_10063());
      LongListIterator var4 = р.брёвнаДерева.iterator();

      while (var4.hasNext()) {
         long к = (Long)var4.next();
         р.нельзя.add(к);
      }

      р.брёвнаДерева.clear();
      this.дерево = null;
      this.стоять = null;
      р.дерево = null;
      if (наВысоте(р)) {
         р.шаг = Request.Шаг.СПУСК;
      } else if (!р.помощь) {
         this.рубитьДальше(who, мир, р);
      } else {
         р.шаг = !this.сессияКончилась(who, мир, р) && !бросил(р) ? Request.Шаг.ИСКАТЬ : this.кудаНести(who, мир, р);
      }
   }

   private static boolean бросил(Request р) {
      return !р.бросил.isEmpty() && !"топор".equals(р.бросил);
   }

   private static boolean помочь(BoryaEntity who, class_3218 мир) {
      if (who.field_6012 % 20 != 0) {
         return false;
      } else {
         Task сейчас = who.tasks().current();
         if ((сейчас == null || сейчас instanceof NothingToDo || сейчас instanceof Follow)
            && !who.злится()
            && !Tiredness.устал(who)
            && !дождь(мир, who)
            && !who.ordered()) {
            for (class_3222 ты : мир.method_18456()) {
               Chops.Рубка р = Chops.последняя(ты.method_5667());
               if (р != null
                  && мир.method_75260() - р.когда() <= 100L
                  && р.топор() <= 2
                  && !(who.method_5707(class_243.method_24953(р.где())) > 576.0)
                  && Chops.серия(ты.method_5667()) != who.помощьНеНадо()) {
                  Request помощь = new Request(ты.method_5667(), р.где());
                  помощь.помощь = true;
                  помощь.сколько = 100000;
                  помощь.заМной = who.switched("ходить за мной");
                  if (помощь.заМной) {
                     who.flip("ходить за мной", false);
                  }

                  who.дрова(помощь);
                  McFriend.LOGGER.info("Боря: дрова — ты рубишь {} {}, ищу дерево рядом", р.порода(), р.топор() == 0 ? "руками" : "топором " + р.топор());
                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      }
   }

   public static boolean помочьПоКнопке(BoryaEntity who) {
      return who.method_73183() instanceof class_3218 мир && who.дрова() == null && !who.шахта().заперта() && помочь(who, мир);
   }

   private void сказатьПроДерево(BoryaEntity who, class_3218 мир, Request р, Trees.Дерево д) {
      class_3222 ты = игрок(мир, р);
      boolean далеко = ты != null && Math.hypot(ты.method_23317() - д.низ().method_10263(), ты.method_23321() - д.низ().method_10260()) > 20.0;
      if (далеко && !р.далекоСказал) {
         р.далекоСказал = true;
         р.взялсяРядом = true;
         who.ответить(Lines.ДРОВА_ДАЛЕКО, ты);
         McFriend.LOGGER.info("Боря: дрова — дерево вдали, говорю и иду");
      } else if (!р.взялсяРядом) {
         р.взялсяРядом = true;
         if (ты != null) {
            who.ответить(Lines.ДРОВА_ПОМОГУ, ты);
         }
      }
   }

   private boolean твоёСтоит(class_3218 мир) {
      for (class_2338 б : this.твоёБрёвна) {
         if (Trees.бревно(мир.method_8320(б))) {
            return true;
         }
      }

      return false;
   }

   private void ждать(BoryaEntity who, class_3218 мир, Request р) {
      class_3222 ты = игрок(мир, р);
      if (ты != null && !this.сессияКончилась(who, мир, р) && this.твоёСтоит(мир)) {
         if (!this.подождуСказал) {
            this.подождуСказал = true;
            long серия = Chops.серия(р.чей);
            if (р.нарублено > 0) {
               Remark.сказать(who, Lines.ДРОВА_ПОДОЖДУ, this);
            } else if (серия != this.отказалВСерии) {
               this.отказалВСерии = серия;
               Remark.сказать(who, Lines.ДРОВА_ДЕРЕВЬЕВ_НЕТ, this);
            }

            McFriend.LOGGER.info("Боря: дрова — помогаю, а деревьев и в {} блоках нет; жду тебя", 64);
         }

         this.смотретьНа(who, ты);
         if (мир.method_75260() >= this.ждуИскатьВ) {
            this.ждуИскатьВ = мир.method_75260() + 40L;
            р.шаг = Request.Шаг.ИСКАТЬ;
         } else {
            if (this.подойти(who, ты.method_24515(), 3.0) && this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
               this.trip = -1;
            }
         }
      } else {
         р.шаг = this.кудаНести(who, мир, р);
      }
   }

   private boolean сессияКончилась(BoryaEntity who, class_3218 мир, Request р) {
      Chops.Рубка ты = Chops.последняя(р.чей);
      class_3222 игрок = игрок(мир, р);
      return ты == null || игрок == null || мир.method_75260() - ты.когда() > 600L || игрок.method_5707(class_243.method_24953(ты.где())) > 1024.0;
   }

   private static boolean ушёлОтРубки(class_3218 мир, Request р) {
      Chops.Рубка рубка = Chops.последняя(р.чей);
      class_3222 игрок = игрок(мир, р);
      return рубка != null && игрок != null && игрок.method_5707(class_243.method_24953(рубка.где())) > 1024.0;
   }

   private void твоёСейчас(class_3218 мир, Request р, class_2338 гдеРубишь) {
      this.твоёБрёвна.clear();

      for (class_2338 p : class_2338.method_10097(гдеРубишь.method_10069(-2, -2, -2), гдеРубишь.method_10069(2, 14, 2))) {
         if (Trees.бревно(мир.method_8320(p)) && !this.твоёБрёвна.contains(p)) {
            Trees.Дерево твоё = Trees.разглядеть(мир, p.method_10062(), null, true);
            if (твоё == null) {
               р.нельзя.add(p.method_10063());
            } else {
               this.твоёБрёвна.addAll(твоё.брёвна());
               р.нельзя.add(твоё.низ().method_10063());

               for (class_2338 б : твоё.брёвна()) {
                  р.нельзя.add(б.method_10063());
               }
            }
         }
      }
   }

   private boolean начатьПрыжок(BoryaEntity who, class_3218 мир, Request р) {
      if (!who.method_24828() && this.неНаЗемле++ < 20) {
         return true;
      } else {
         this.неНаЗемле = 0;
         class_2338 ноги = who.method_24515();
         int рост = (int)Math.ceil(who.method_17682());

         for (int i = 1; i <= рост; i++) {
            class_2338 над = ноги.method_10086(i);
            class_2680 s = мир.method_8320(над);
            if (s.method_26204() instanceof class_2397) {
               this.удар(who, мир, над, s);
               return true;
            }

            if (!s.method_26220(мир, над).method_1110()) {
               return false;
            }
         }

         if (чемСтавить(who, !р.столбКТебе).method_7960()) {
            McFriend.LOGGER.info("Боря: дрова — столб ставить нечем");
            return false;
         } else {
            who.stop();
            class_243 середина = new class_243(ноги.method_10263() + 0.5, who.method_23318(), ноги.method_10260() + 0.5);
            if (who.method_73189().method_1022(середина) > 0.05) {
               this.шагнуть(who, мир, середина, false);
               return true;
            } else {
               who.method_5808(середина.field_1352, середина.field_1351, середина.field_1350, who.method_36454(), who.method_36455());
               who.method_5993().method_6233();
               this.прыгнулС = ноги.method_10062();
               this.прыгнулВ = мир.method_75260();
               return true;
            }
         }
      }
   }

   private void прыжок(BoryaEntity who, class_3218 мир, Request р) {
      class_2338 клетка = this.прыгнулС;
      class_243 v = who.method_18798();
      who.method_18800(0.0, v.field_1351, 0.0);
      who.method_5808(клетка.method_10263() + 0.5, who.method_23318(), клетка.method_10260() + 0.5, who.method_36454(), who.method_36455());
      boolean выше = who.method_23318() >= клетка.method_10264() + 1.0;
      boolean долго = мир.method_75260() - this.прыгнулВ > 12L;
      if (выше || долго) {
         class_2680 вНогах = мир.method_8320(клетка);
         if (!вНогах.method_26215() && вНогах.method_45474()) {
            мир.method_8651(клетка, false, who);
         }

         if (мир.method_8320(клетка).method_26215() && this.поставить(who, мир, клетка, р.столб)) {
            McFriend.LOGGER
               .info(
                  "Боря: дрова — столб: блок {} в {} ({}, тиков {})",
                  new Object[]{р.столб.size(), клетка.method_23854(), выше ? "в прыжке" : "подставил", мир.method_75260() - this.прыгнулВ}
               );
            if (!выше) {
               who.method_5808(клетка.method_10263() + 0.5, клетка.method_10264() + 1.0, клетка.method_10260() + 0.5, who.method_36454(), who.method_36455());
            }

            this.прыгнулС = null;
            this.паузаДо = мир.method_75260() + 4L;
         } else {
            McFriend.LOGGER
               .info(
                  "Боря: дрова — столб: не поставил в {} ({}), выше {}, тиков {}",
                  new Object[]{клетка.method_23854(), мир.method_8320(клетка).method_26204(), выше, мир.method_75260() - this.прыгнулВ}
               );
            this.прыгнулС = null;
         }
      }
   }

   static class_1799 чемСтавить(BoryaEntity who) {
      return чемСтавить(who, true);
   }

   static class_1799 чемСтавить(BoryaEntity who, boolean брёвна) {
      class_1263 мешок = who.bag();
      if (брёвна) {
         for (int i = 0; i < мешок.method_5439(); i++) {
            if (мешок.method_5438(i).method_31573(class_3489.field_15539)) {
               return мешок.method_5438(i);
            }
         }
      }

      for (int ix = 0; ix < мешок.method_5439(); ix++) {
         class_1799 s = мешок.method_5438(ix);
         if (Moves.canLayWith(s) && (брёвна || !s.method_31573(class_3489.field_15539))) {
            return s;
         }
      }

      return class_1799.field_8037;
   }

   static int сколькоНеБрёвен(BoryaEntity who) {
      class_1263 мешок = who.bag();
      int n = 0;

      for (int i = 0; i < мешок.method_5439(); i++) {
         class_1799 s = мешок.method_5438(i);
         if (Moves.canLayWith(s) && !s.method_31573(class_3489.field_15539)) {
            n += s.method_7947();
         }
      }

      return n;
   }

   private boolean безБрёвен() {
      return this.просьба != null && this.просьба.столбКТебе;
   }

   private boolean наСвоём(BoryaEntity who, Request р) {
      class_2338 под = who.method_24515().method_10074();
      return р.столб.contains(под) || р.мост.contains(под);
   }

   private void неДерево(Request р, class_2338 где) {
      if (this.дерево != null && this.дерево.брёвна().contains(где)) {
         List<class_2338> без = new ArrayList<>(this.дерево.брёвна());
         без.remove(где);
         this.дерево = new Trees.Дерево(this.дерево.низ(), this.дерево.порода(), List.copyOf(без), this.дерево.гигант(), this.дерево.твоё());
      }

      р.брёвнаДерева.rem(где.method_10063());
   }

   private boolean поставить(BoryaEntity who, class_3218 мир, class_2338 где, List<class_2338> куда) {
      class_1799 чем = чемСтавить(who, !this.безБрёвен());
      if (!чем.method_7960() && чем.method_7909() instanceof class_1747 блок) {
         class_2680 var8 = блок.method_7711().method_9564();
         мир.method_8652(где, var8, 3);
         мир.method_8396(null, где, var8.method_26231().method_10598(), class_3419.field_15245, 1.0F, 0.8F);
         мир.method_43276(class_5712.field_28164, где, class_7397.method_43286(who, var8));
         who.method_6104(class_1268.field_5808);
         чем.method_7934(1);
         куда.add(где.method_10062());
         if (this.просьба != null) {
            this.неДерево(this.просьба, где);
         }

         return true;
      } else {
         return false;
      }
   }

   private void спуск(BoryaEntity who, class_3218 мир, Request р) {
      if (this.поиск != null && !this.поиск.готов()) {
         this.поиск.шаг(мир);
      }

      if (!р.мост.isEmpty()) {
         this.назадПоМосту(who, мир, р);
      } else if (р.столб.isEmpty()) {
         this.слез(who, мир, р);
      } else if (who.method_24828()) {
         class_2338 под = who.method_24515().method_10074();
         int i = р.столб.indexOf(под);
         if (i < 0 && р.столбКТебе) {
            class_2338 наВерх = р.столб.get(р.столб.size() - 1).method_10084();
            if (this.кВерхуС < 0L) {
               this.кВерхуС = мир.method_75260();
            }

            if (Math.hypot(who.method_23317() - наВерх.method_10263() - 0.5, who.method_23321() - наВерх.method_10260() - 0.5) <= 1.5
               && Math.abs(who.method_23318() - наВерх.method_10264()) < 0.6) {
               this.шагнуть(who, мир, new class_243(наВерх.method_10263() + 0.5, наВерх.method_10264(), наВерх.method_10260() + 0.5), true);
               return;
            }

            if (мир.method_75260() - this.кВерхуС < 600L) {
               this.подойти(who, наВерх, 0.45);
               return;
            }

            if (мир.method_75260() - this.кВерхуС == 600L) {
               McFriend.LOGGER.info("Боря: дрова — к верху столба не вернуться: разбираю, что достану");
            }
         } else if (i >= 0) {
            this.кВерхуС = -1L;
         }

         if (i < 0) {
            if (this.разобратьСЗемли(who, мир, р)) {
               this.слез(who, мир, р);
            }
         } else {
            if (this.рублю == null || !this.рублю.equals(под)) {
               this.рублю = под;
            }

            class_2680 s = мир.method_8320(под);
            if (s.method_26215() || this.удар(who, мир, под, s)) {
               р.столб.remove(i);
               this.рублю = null;
            }
         }
      }
   }

   private void шагнуть(BoryaEntity who, class_3218 мир, class_243 куда, boolean лицом) {
      who.stop();
      this.trip = -1;
      class_243 от = who.method_73189();
      double вбок = Math.hypot(куда.field_1352 - от.field_1352, куда.field_1350 - от.field_1350);
      double даль = вбок + Math.abs(куда.field_1351 - от.field_1351);
      this.шагОт = от;
      this.шагКуда = куда;
      this.шагТик = 0;
      this.шагТиков = Math.max(2, (int)Math.ceil(даль / 0.144));
      this.паузаДо = мир.method_75260() + this.шагТиков + 2L;
      if (лицом && вбок > 0.3) {
         float угол = (float)(Math.atan2(куда.field_1350 - от.field_1350, куда.field_1352 - от.field_1352) * (180.0 / Math.PI)) - 90.0F;
         who.method_36456(угол);
         who.method_5636(угол);
         who.method_5847(угол);
      }
   }

   private boolean шагает(BoryaEntity who) {
      if (this.шагКуда == null) {
         return false;
      } else {
         this.шагТик++;
         double t = Math.min(1.0, (double)this.шагТик / this.шагТиков);
         double вбок = плавно(t);
         double вверх = this.шагКуда.field_1351 >= this.шагОт.field_1351 ? плавно(Math.min(1.0, 2.0 * t)) : плавно(Math.max(0.0, 2.0 * t - 1.0));
         double x = this.шагОт.field_1352 + (this.шагКуда.field_1352 - this.шагОт.field_1352) * вбок;
         double y = this.шагОт.field_1351 + (this.шагКуда.field_1351 - this.шагОт.field_1351) * вверх;
         double z = this.шагОт.field_1350 + (this.шагКуда.field_1350 - this.шагОт.field_1350) * вбок;
         who.method_18799(class_243.field_1353);
         who.method_5814(x, y, z);
         if (t < 1.0) {
            return true;
         } else {
            this.шагКуда = null;
            this.шагОт = null;
            return false;
         }
      }
   }

   private static double плавно(double t) {
      return t * t * (3.0 - 2.0 * t);
   }

   private boolean мостик(BoryaEntity who, class_3218 мир, Request р) {
      if (р.мост.size() >= 4 || this.дерево == null) {
         return false;
      } else if (!who.method_24828()) {
         if (this.неНаЗемле >= 20) {
            McFriend.LOGGER.info("Боря: дрова — мостик: секунду не на земле, стою в {}", who.method_73189());
         }

         return this.неНаЗемле++ < 20;
      } else {
         this.неНаЗемле = 0;
         class_2338 ноги = who.method_24515();
         class_2338 цель = null;
         double ближе = Double.MAX_VALUE;

         for (class_2338 б : this.дерево.брёвна()) {
            if (мир.method_8320(б).method_27852(this.дерево.порода()) && Math.abs(б.method_10264() - ноги.method_10264()) <= 3) {
               double d = Math.hypot(б.method_10263() - ноги.method_10263(), б.method_10260() - ноги.method_10260());
               if (d < ближе) {
                  цель = б;
                  ближе = d;
               }
            }
         }

         if (цель != null && !(ближе < 1.5)) {
            int dx = цель.method_10263() - ноги.method_10263();
            int dz = цель.method_10260() - ноги.method_10260();
            class_2350 к = Math.abs(dx) >= Math.abs(dz)
               ? (dx > 0 ? class_2350.field_11034 : class_2350.field_11039)
               : (dz > 0 ? class_2350.field_11035 : class_2350.field_11043);
            class_2338 куда = ноги.method_10093(к);
            int рост = (int)Math.ceil(who.method_17682());

            for (int k = 0; k < рост; k++) {
               class_2338 c = куда.method_10086(k);
               class_2680 s = мир.method_8320(c);
               if (s.method_26204() instanceof class_2397) {
                  this.удар(who, мир, c, s);
                  return true;
               }

               if (!s.method_26220(мир, c).method_1110()) {
                  McFriend.LOGGER.info("Боря: дрова — мостик: дальше {} ({})", c.method_23854(), s.method_26204());
                  return false;
               }
            }

            class_2338 опора = куда.method_10074();
            class_2680 под = мир.method_8320(опора);
            if (под.method_26204() instanceof class_2397) {
               this.удар(who, мир, опора, под);
               return true;
            } else {
               if (!под.method_26215() && !под.method_45474()) {
                  if (!под.method_26206(мир, опора, class_2350.field_11036)) {
                     McFriend.LOGGER.info("Боря: дрова — мостик: не на что встать у {} ({})", опора.method_23854(), под.method_26204());
                     return false;
                  }
               } else {
                  if (!под.method_26215()) {
                     мир.method_8651(опора, false, who);
                  }

                  if (!this.поставить(who, мир, опора, р.мост)) {
                     return false;
                  }
               }

               this.шагнуть(who, мир, new class_243(куда.method_10263() + 0.5, куда.method_10264(), куда.method_10260() + 0.5), true);
               McFriend.LOGGER
                  .info("Боря: дрова — мостик: блок {} к ветке у {}, шагаю {} тиков", new Object[]{р.мост.size(), цель.method_23854(), this.шагТиков});
               return true;
            }
         } else {
            if (цель == null && this.дерево.осталось(мир) > 0) {
               McFriend.LOGGER.info("Боря: дрова — мостик: веток на высоте ног ±3 нет (ноги {})", ноги.method_23854());
            } else if (цель != null) {
               McFriend.LOGGER.info("Боря: дрова — мостик: ветка у {} рядом, а не достать", цель.method_23854());
            }

            return false;
         }
      }
   }

   private void назадПоМосту(BoryaEntity who, class_3218 мир, Request р) {
      if (who.method_24828()) {
         class_2338 под = who.method_24515().method_10074();
         class_2338 последний = р.мост.get(р.мост.size() - 1);
         if (!р.мост.contains(под) && !р.столб.contains(под)) {
            р.столб.addAll(р.мост);
            р.мост.clear();
         } else if (под.equals(последний)) {
            class_2338 назад = р.мост.size() >= 2 ? р.мост.get(р.мост.size() - 2) : (р.столб.isEmpty() ? null : р.столб.get(р.столб.size() - 1));
            if (назад == null) {
               р.столб.addAll(р.мост);
               р.мост.clear();
            } else {
               this.шагнуть(who, мир, new class_243(назад.method_10263() + 0.5, назад.method_10264() + 1.0, назад.method_10260() + 0.5), true);
            }
         } else {
            class_2680 s = мир.method_8320(последний);
            if (s.method_26215() || this.удар(who, мир, последний, s)) {
               р.мост.remove(р.мост.size() - 1);
               this.рублю = null;
            }
         }
      }
   }

   private boolean разобратьСЗемли(BoryaEntity who, class_3218 мир, Request р) {
      р.столб.removeIf(б -> мир.method_8320(б).method_26215());
      if (р.столб.isEmpty()) {
         this.остатокДо = -1L;
         this.уОстатка = null;
         return true;
      } else {
         if (this.остатокДо < 0L) {
            this.остатокДо = мир.method_75260() + 400L;
            McFriend.LOGGER.info("Боря: дрова — сбили со столба, разберу остаток с земли ({} бл)", р.столб.size());
         }

         class_2338 цель = this.достать(who, р.столб);
         if (цель != null) {
            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
               this.trip = -1;
            }

            class_2680 s = мир.method_8320(цель);
            if (this.удар(who, мир, цель, s)) {
               р.столб.remove(цель);
            }

            return false;
         } else {
            if (this.уОстатка == null) {
               class_2338 низ = р.столб.stream().min(Comparator.comparingInt(class_2382::method_10264)).orElseThrow();
               this.уОстатка = рядомСНизом(мир, низ, who);
            }

            boolean дошёл = this.уОстатка != null && this.подойти(who, this.уОстатка, 0.6);
            if (this.уОстатка != null && мир.method_75260() <= this.остатокДо && !дошёл) {
               return false;
            } else {
               McFriend.LOGGER.info("Боря: дрова — остаток столба не достать, оставляю {} бл", р.столб.size());
               р.столб.clear();
               this.остатокДо = -1L;
               this.уОстатка = null;
               return true;
            }
         }
      }
   }

   private class_2338 достать(BoryaEntity who, List<class_2338> что) {
      class_243 глаза = who.method_33571();
      return что.stream().filter(б -> глаза.method_1022(class_243.method_24953(б)) <= 4.5).min(Comparator.comparingInt(class_2382::method_10264)).orElse(null);
   }

   private static class_2338 рядомСНизом(class_3218 мир, class_2338 низ, BoryaEntity who) {
      int рост = (int)Math.ceil(who.method_17682());
      class_2338 лучшее = null;
      double ближе = Double.MAX_VALUE;

      for (class_2350 к : class_2353.field_11062) {
         for (int dy = -1; dy <= 1; dy++) {
            class_2338 ноги = низ.method_10093(к).method_10086(dy);
            if (можноСтоять(мир, ноги, рост)) {
               double d = ноги.method_10262(who.method_24515());
               if (d < ближе) {
                  лучшее = ноги.method_10062();
                  ближе = d;
               }
            }
         }
      }

      return лучшее;
   }

   private void смотреть(BoryaEntity who, class_243 куда) {
      Gaze.глазами(who, куда);
      this.взгляд = куда;
   }

   private void смотретьНа(BoryaEntity who, class_1297 кто) {
      Gaze.глазами(who, кто);
      this.взгляд = кто;
   }

   private void отпуститьВзгляд(BoryaEntity who) {
      if (this.взгляд != null) {
         Gaze.отпустить(who, this.взгляд);
         this.взгляд = null;
      }
   }

   private void глядетьНаПодходе(BoryaEntity who, class_3222 ты) {
      if (ты.method_5739(who) <= 32.0 && who.method_6057(ты) && Gaze.вбокДо(who, ты.method_33571()) < 60.0) {
         this.смотретьНа(who, ты);
      } else {
         this.отпуститьВзгляд(who);
      }
   }

   private void искатьЗаранее(BoryaEntity who, class_3218 мир, Request р) {
      if (!р.помощь && this.дерево != null && !who.роща().гигант(this.дерево)) {
         if (this.поиск == null) {
            int осталось = this.дерево.осталось(мир);
            if (осталось > 3 || р.нарублено + осталось >= р.сколько || !р.бросил.isEmpty() && !"топор".equals(р.бросил)) {
               return;
            }

            class_2338 где = р.далеко ? who.method_24515() : р.откуда;
            this.поиск = new Trees.Поиск(где, радиусПоиска(who, р));
         }

         if (!this.поиск.готов()) {
            this.поиск.шаг(мир);
         }
      }
   }

   private void слез(BoryaEntity who, class_3218 мир, Request р) {
      if (р.столбКТебе) {
         р.столбКТебе = false;
         this.кВерхуС = -1L;
         if (!this.несётДрова(who)) {
            McFriend.LOGGER.info("Боря: дрова — столб к тебе разобрал, всё");
            this.готово(who, р, true);
         } else {
            McFriend.LOGGER.info("Боря: дрова — столб к тебе разобрал, брёвна при мне: {}", who.дом().дом() != null ? "несу в сундук" : "ношу с собой");
            р.мимоТебя = true;
            this.вСундукИлиССобой(who, мир, р);
         }
      } else if (Sleep.тыЛёг(мир, who)) {
         р.спал = true;
         р.шаг = Request.Шаг.ИДТИ;
         this.уступил = true;
      } else {
         this.рубитьДальше(who, мир, р);
      }
   }

   private Request.Шаг кудаНести(BoryaEntity who, class_3218 мир, Request р) {
      class_3222 ты = кому(who, мир, р);
      HomeMemory.Дом дом = who.дом().дом();
      if (р.себе) {
         return "дождь".equals(р.бросил) && дом != null && Math.hypot(дом.x() - who.method_23317(), дом.z() - who.method_23321()) > 100.0
            ? Request.Шаг.ПРЯТАТЬСЯ
            : Request.Шаг.СУНДУК;
      } else if ("дождь".equals(р.бросил)) {
         if (ты != null && ты.method_5739(who) <= 16.0) {
            return Request.Шаг.ОТДАТЬ;
         } else if (дом != null && Math.hypot(дом.x() - who.method_23317(), дом.z() - who.method_23321()) <= 100.0) {
            return ты != null && BoryaBed.вДоме(дом, ты.method_24515()) ? Request.Шаг.ОТДАТЬ : Request.Шаг.СУНДУК;
         } else {
            return Request.Шаг.ПРЯТАТЬСЯ;
         }
      } else if (ты == null || !р.помощь && !(ты.method_5739(who) <= 60.0)) {
         return дом != null ? Request.Шаг.СУНДУК : Request.Шаг.ПРИ_ВСТРЕЧЕ;
      } else {
         return Request.Шаг.ОТДАТЬ;
      }
   }

   private void отдать(BoryaEntity who, class_3218 мир, Request р) {
      class_3222 ты = кому(who, мир, р);
      if (р.шаг == Request.Шаг.ОТДАТЬ && who.method_5799() && !Tiredness.устал(who)) {
         who.вплавьДо(мир.method_75260() + 40L);
      }

      if (this.бросилВ >= 0L) {
         if (мир.method_75260() - this.бросилВ < 60L) {
            if (ты != null) {
               this.смотреть(who, ты.method_33571());
            }
         } else {
            if (this.подбираюДо < 0L) {
               McFriend.LOGGER
                  .info(
                     "Боря: дрова — брошено {}: {}",
                     this.брошено.size(),
                     this.брошено.stream().map(e -> e.method_6983() + (e.method_5805() ? " лежит у " + e.method_24515().method_23854() : " поднято")).toList()
                  );
            }

            this.брошено.removeIf(e -> !e.method_5805());
            boolean подбирал = this.подбираюДо >= 0L;
            if (!this.брошено.isEmpty() && (!подбирал || мир.method_75260() < this.подбираюДо)) {
               if (!подбирал) {
                  List<class_1542> лежат = new ArrayList<>(this.брошено);
                  who.хочу("обратно", лежит -> лежат.contains(лежит), мир.method_75260() + 600L);
                  this.подбираюДо = мир.method_75260() + 200L;
                  this.отдатьСнова = ты != null && this.снова < 2 && лежат.stream().anyMatch(e -> влезет(ты, e.method_6983()));
                  this.мешокПолон = ты != null && лежат.stream().noneMatch(e -> влезет(ты, e.method_6983()));
                  if (this.вверхБросал && ты != null) {
                     this.отдатьСнова = false;
                     this.мешокПолон = false;
                     this.спускайся(who, мир, р, ты);
                  } else if (this.отдатьСнова) {
                     this.снова++;
                     if (this.тыГдеБросил == null || ты.method_73189().method_1022(this.тыГдеБросил) < 3.0) {
                        Remark.сказать(who, Lines.ДРОВА_ОТДАМ_СНОВА, this);
                     }

                     McFriend.LOGGER.info("Боря: дрова — не дотянулся до {} — подберу и отдам ещё раз", лежат.size());
                  } else {
                     Remark.сказать(who, Lines.ДРОВА_НЕ_ПОДНЯЛ, this);
                     McFriend.LOGGER.info("Боря: дрова — ты не поднял {} — подберу", лежат.size());
                  }
               }

               this.подойти(who, this.брошено.get(0).method_24515(), 0.6);
            } else {
               boolean снова = this.отдатьСнова;
               this.брошено.clear();
               this.бросилВ = -1L;
               this.подбираюДо = -1L;
               this.отдатьСнова = false;
               this.вверхБросал = false;
               if (р.ждуСпускаДо < 0L) {
                  if (!снова) {
                     if (р.столбКТебе && !р.столб.isEmpty()) {
                        this.мешокПолон = false;
                        р.шаг = Request.Шаг.СПУСК;
                     } else if (подбирал && this.мешокПолон && this.несётДрова(who)) {
                        if (р.заМной) {
                           who.flip("ходить за мной", true);
                           р.заМной = false;
                        }

                        this.мешокПолон = false;
                        р.шаг = Request.Шаг.МЕСТО;
                        р.ждётДо = мир.method_75260() + 200L;
                        this.кончил = true;
                        McFriend.LOGGER.info("Боря: дрова — держу у себя, отдам, когда у тебя будет место");
                     } else {
                        this.готово(who, р, !подбирал);
                     }
                  }
               }
            }
         }
      } else if (р.шаг != Request.Шаг.МЕСТО || ты != null && !(ты.method_5739(who) > 16.0) && влезетЧтоНесёт(who, ты)) {
         if (р.шаг != Request.Шаг.ПРИ_ВСТРЕЧЕ || ты != null && !(ты.method_5739(who) > 60.0)) {
            if (р.помощь && ты != null && р.шаг == Request.Шаг.ОТДАТЬ && ты.method_5739(who) > 60.0 && who.field_6012 % 20 == 0 && Teleport.поближе(who, ты)) {
               this.trip = -1;
               this.послан = null;
               р.убежал = true;
            }

            if (ты != null && (р.помощь || !(ты.method_5739(who) > 60.0) || р.шаг != Request.Шаг.ОТДАТЬ)) {
               if (this.кТебеНиз == null || this.столбКТебе(who, мир, р, ты)) {
                  if (р.ждуСпускаДо >= 0L) {
                     if (мир.method_75260() > р.ждуСпускаДо) {
                        р.ждуСпускаДо = -1L;
                        р.шаг = who.дом().дом() != null ? Request.Шаг.СУНДУК : Request.Шаг.ПРИ_ВСТРЕЧЕ;
                        this.отпуститьВзгляд(who);
                        McFriend.LOGGER
                           .info(
                              "Боря: дрова — не спустился за минуту: {}",
                              р.шаг == Request.Шаг.СУНДУК ? "несу в сундук" : "ношу с собой, отдам, когда до тебя можно будет дойти"
                           );
                        return;
                     }

                     this.смотретьНа(who, ты);
                     if (!this.подойтиРаз(who, мир, ты.method_24515(), 2.5)) {
                        return;
                     }

                     р.ждуСпускаДо = -1L;
                  } else if (!this.подойти(who, ты.method_24515(), 2.5)) {
                     this.глядетьНаПодходе(who, ты);
                     if (р.ждалСпуска) {
                        if (this.неПодойти(who, мир, ты)) {
                           this.рядомС = -1L;
                           р.шаг = Request.Шаг.ПРИ_ВСТРЕЧЕ;
                           р.неРаньше = мир.method_75260() + 400L;
                           this.кончил = true;
                           McFriend.LOGGER.info("Боря: дрова — до тебя не дойти, ношу с собой, попробую позже");
                        }

                        return;
                     }

                     if (!this.неПодойти(who, мир, ты)) {
                        if (Math.hypot(ты.method_23317() - who.method_23317(), ты.method_23321() - who.method_23321()) > 5.0
                           && this.стоитНаМесте(who, мир, 40)
                           && тупик(who)) {
                           this.кТебеИлиСундук(who, мир, р, ты);
                        }

                        return;
                     }

                     this.издали = true;
                  }

                  this.рядомС = -1L;
                  if (this.trip >= 0) {
                     who.stop();
                     this.trip = -1;
                  }

                  this.смотреть(who, ты.method_33571());
                  long сейчас = мир.method_75260();
                  if (this.броситьНеПозже > 0L) {
                     if (сейчас < this.броситьНеРаньше || сейчас < this.броситьНеПозже && who.bubble().говорит()) {
                        return;
                     }

                     this.броситьНеПозже = 0L;
                  } else if (who.bubble().говорит()) {
                     return;
                  }

                  boolean вверх = ты.method_23318() - who.method_23318() > 1.0;
                  if (вверх && this.несётДрова(who) && !Toss.можноВверх(who, ты.method_73189())) {
                     this.издали = false;
                     this.спускайся(who, мир, р, ты);
                  } else {
                     if (!this.сказалОтдаю) {
                        this.сказалОтдаю = true;
                        class_2960 что = this.чтоСказать(who, р, вверх);
                        this.издали = false;
                        if (что != null && Remark.сказать(who, что, this)) {
                           this.броситьНеРаньше = сейчас + 20L;
                           this.броситьНеПозже = сейчас + 40L;
                           return;
                        }
                     }

                     List<class_1799> свои = отложитьСвои(who, р);
                     int бросил = вверх ? this.бросьВверх(who, ты) : this.бросьТебе(who, ты);
                     вернутьСвои(who, свои);
                     if (вверх && бросил == 0 && this.несётДрова(who)) {
                        this.спускайся(who, мир, р, ты);
                     } else {
                        this.вверхБросал = вверх && бросил > 0;
                        McFriend.LOGGER
                           .info(
                              "Боря: дрова — отдал тебе {} шт. ({}/{}, {})",
                              new Object[]{бросил, р.нарублено, р.сколько, р.бросил.isEmpty() ? "всё" : р.бросил}
                           );
                        if (бросил != 0) {
                           this.бросилВ = мир.method_75260();
                           this.тыГдеБросил = ты.method_73189();
                        } else if (р.столбКТебе && !р.столб.isEmpty()) {
                           р.шаг = Request.Шаг.СПУСК;
                        } else {
                           this.готово(who, р, true);
                        }
                     }
                  }
               }
            } else {
               this.кТебеНиз = null;
               if (р.столбКТебе && !р.столб.isEmpty()) {
                  р.шаг = Request.Шаг.СПУСК;
               } else {
                  р.столбКТебе = false;
                  р.шаг = who.дом().дом() != null ? Request.Шаг.СУНДУК : Request.Шаг.ПРИ_ВСТРЕЧЕ;
                  р.ждуСпускаДо = -1L;
               }
            }
         } else {
            this.кончил = true;
         }
      } else {
         this.кончил = true;
      }
   }

   private class_2960 чтоСказать(BoryaEntity who, Request р, boolean тыВыше) {
      if (р.шаг == Request.Шаг.МЕСТО) {
         return Lines.ДРОВА_МЕСТО_ЕСТЬ;
      } else if (р.ушёл) {
         р.ушёл = false;
         return this.несётДрова(who) ? Lines.ДРОВА_ТЫ_УШЁЛ : (р.нарублено == 0 ? Lines.ДРОВА_НЕ_УСПЕЛ : null);
      } else if (р.убежал && this.несётДрова(who)) {
         р.убежал = false;
         return Lines.ДРОВА_ТЫ_УБЕЖАЛ;
      } else if (р.помощь && !this.несётДрова(who)) {
         return null;
      } else if ("топор".equals(р.бросил)) {
         return Lines.ДРОВА_ТОПОР_СЛОМАЛСЯ;
      } else if (this.издали) {
         return тыВыше ? Lines.ДРОВА_БРОСАЮ_СНИЗУ : Lines.ДРОВА_БРОСАЮ_ОТСЮДА;
      } else if ("нет деревьев".equals(р.бросил) && р.нарублено == 0) {
         return Lines.ДРОВА_НЕ_НАШЁЛ;
      } else if (р.шаг == Request.Шаг.ПРИ_ВСТРЕЧЕ) {
         return Lines.ДРОВА_ПРИ_ВСТРЕЧЕ;
      } else if ("за мной".equals(р.бросил)) {
         return this.несётДрова(who) ? Lines.ДРОВА_ДЕРЖИ : null;
      } else if ("нет деревьев".equals(р.бросил)) {
         return Lines.ДРОВА_БОЛЬШЕ_НЕТ;
      } else {
         String var4 = р.бросил;

         return switch (var4) {
            case "хватит", "не надо" -> Lines.ДРОВА_ХВАТИТ;
            case "устал" -> Tiredness.устал(who) ? Lines.ДРОВА_УСТАЛ : Lines.ДРОВА_ВЫСПАЛСЯ;
            case "дождь" -> Lines.ДРОВА_ДОЖДЬ_ДЕРЖИ;
            case "укрытие" -> Lines.ДРОВА_УКРЫТИЕ_ДЕРЖИ;
            case "из сундука" -> Lines.ДРОВА_ИЗ_СУНДУКА;
            default -> р.помощь ? Lines.ДРОВА_ПОМОГ_ДЕРЖИ : Lines.ДРОВА_ДЕРЖИ;
         };
      }
   }

   private int бросьВверх(BoryaEntity who, class_3222 ты) {
      class_1263 мешок = who.bag();
      int всего = 0;

      for (int i = 0; i < мешок.method_5439(); i++) {
         class_1799 s = мешок.method_5438(i);
         if (!s.method_7960() && упавшееСДерева(s)) {
            class_1542 e = Toss.вверх(who, s, ты.method_73189());
            if (e == null) {
               break;
            }

            мешок.method_5447(i, class_1799.field_8037);
            всего += s.method_7947();
            this.брошено.add(e);
         }
      }

      return всего;
   }

   private void спускайся(BoryaEntity who, class_3218 мир, Request р, class_3222 ты) {
      р.ждалСпуска = true;
      р.ждуСпускаДо = мир.method_75260() + 1200L;
      this.дойтиВ = мир.method_75260() + 40L;
      this.смотретьНа(who, ты);
      Remark.сказать(who, Lines.ДРОВА_СПУСКАЙСЯ, this);
      McFriend.LOGGER.info("Боря: дрова — тебе наверх не докинуть: «спускайся», жду минуту");
   }

   private boolean подойтиРаз(BoryaEntity who, class_3218 мир, class_2338 куда, double близко) {
      double dx = who.method_23317() - (куда.method_10263() + 0.5);
      double dz = who.method_23321() - (куда.method_10260() + 0.5);
      if (Math.hypot(dx, dz) <= близко && Math.abs(who.method_23318() - куда.method_10264()) < 2.5) {
         return true;
      } else {
         boolean идёт = this.trip >= 0 && who.trip() == this.trip;
         if (!идёт && мир.method_75260() >= this.дойтиВ) {
            this.дойтиВ = мир.method_75260() + 40L;
            this.послать(who, куда);
         }

         return false;
      }
   }

   private boolean неПодойти(BoryaEntity who, class_3218 мир, class_3222 ты) {
      double даль = Math.hypot(ты.method_23317() - who.method_23317(), ты.method_23321() - who.method_23321());
      if (!(даль > 5.0) && who.method_24828() && !who.вода().мнётся() && "НЕТ".equals(who.вода().наБерегу())) {
         if (this.рядомС < 0L) {
            this.рядомС = мир.method_75260();
         }

         long рядом = мир.method_75260() - this.рядомС;
         boolean стоит = this.стоитНаМесте(who, мир, 20);
         if (рядом >= 20L && (стоит || рядом >= 100L)) {
            McFriend.LOGGER.info("Боря: дрова — ближе к тебе не подойти, бросаю отсюда ({} бл)", String.format("%.1f", даль));
            return true;
         } else {
            return false;
         }
      } else {
         this.рядомС = -1L;
         return false;
      }
   }

   private boolean стоитНаМесте(BoryaEntity who, class_3218 мир, int тиков) {
      long сейчас = мир.method_75260();
      boolean подряд = this.стоитТик == сейчас - 1L;
      this.стоитТик = сейчас;
      if (!who.вода().мнётся() && подряд && who.method_24828() && this.стоитГде != null && !(who.method_73189().method_1022(this.стоитГде) > 0.5)) {
         return сейчас - this.стоитС >= тиков;
      } else {
         this.стоитС = сейчас;
         this.стоитГде = who.method_73189();
         return false;
      }
   }

   private static boolean тупик(BoryaEntity who) {
      return true;
   }

   private void кТебеИлиСундук(BoryaEntity who, class_3218 мир, Request р, class_3222 ты) {
      this.стоитТик = -1L;
      if (р.мимоТебя) {
         McFriend.LOGGER.info("Боря: дрова — до тебя всё ещё не дойти: ношу с собой, попробую позже");
         this.ношуССобой(мир, р);
      } else if (р.столбКТебе) {
         this.неВышлоСтолбом(who, мир, р, "с крыши к тебе не дойти");
      } else {
         class_2338 низ = местоДляСтолба(мир, who, ты);
         int высота = низ == null ? 0 : ты.method_24515().method_10264() - низ.method_10264();
         int блоков = сколькоНеБрёвен(who);
         if (низ != null && блоков >= высота) {
            McFriend.LOGGER
               .info(
                  "Боря: дрова — до тебя не дойти ({} бл): ставлю столб к тебе у {}, высота {}, блоков {}",
                  new Object[]{Math.round(ты.method_5739(who)), низ.method_23854(), высота, блоков}
               );
            р.столбКТебе = true;
            this.кТебеНиз = низ;
            this.кТебеВерх = ты.method_24515().method_10264();
         } else {
            McFriend.LOGGER
               .info(
                  "Боря: дрова — до тебя не дойти ({} бл), столб не поставить ({}): {}",
                  new Object[]{
                     Math.round(ты.method_5739(who)),
                     низ == null ? "негде" : "блоков " + блоков + " из " + высота,
                     who.дом().дом() != null ? "несу в сундук" : "ношу с собой"
                  }
               );
            р.мимоТебя = true;
            this.вСундукИлиССобой(who, мир, р);
         }
      }
   }

   private boolean столбКТебе(BoryaEntity who, class_3218 мир, Request р, class_3222 ты) {
      if (ты.method_24515().method_10264() < this.кТебеВерх) {
         McFriend.LOGGER.info("Боря: дрова — ты спустился: столб к тебе не нужен");
         this.кТебеНиз = null;
         if (р.столб.isEmpty()) {
            р.столбКТебе = false;
         } else {
            р.шаг = Request.Шаг.СПУСК;
         }

         return false;
      } else if (this.прыгнулС != null) {
         this.прыжок(who, мир, р);
         return false;
      } else {
         class_2338 ноги = who.method_24515();
         boolean наСтолбе = р.столб.contains(ноги.method_10074());
         if (наСтолбе && ноги.method_10264() >= this.кТебеВерх) {
            McFriend.LOGGER.info("Боря: дрова — столб к тебе: поднялся ({} бл), иду к тебе", р.столб.size());
            this.кТебеНиз = null;
            this.стоитТик = -1L;
            return true;
         } else if (наСтолбе || ноги.method_10263() == this.кТебеНиз.method_10263() && ноги.method_10260() == this.кТебеНиз.method_10260()) {
            who.stop();
            this.trip = -1;
            if (!this.начатьПрыжок(who, мир, р)) {
               this.неВышлоСтолбом(who, мир, р, чемСтавить(who, false).method_7960() ? "блоки кончились" : "выше не подняться");
            }

            return false;
         } else if (this.стоитНаМесте(who, мир, 80) && тупик(who)) {
            this.неВышлоСтолбом(who, мир, р, "до подножия не дойти");
            return false;
         } else {
            this.подойти(who, this.кТебеНиз, 0.3);
            return false;
         }
      }
   }

   private void неВышлоСтолбом(BoryaEntity who, class_3218 мир, Request р, String почему) {
      McFriend.LOGGER
         .info(
            "Боря: дрова — столб к тебе не вышел ({}): {}",
            почему,
            р.столб.isEmpty() ? (who.дом().дом() != null ? "несу в сундук" : "ношу с собой") : "разбираю"
         );
      this.кТебеНиз = null;
      р.мимоТебя = true;
      if (!р.столб.isEmpty()) {
         р.шаг = Request.Шаг.СПУСК;
      } else {
         р.столбКТебе = false;
         this.вСундукИлиССобой(who, мир, р);
      }
   }

   private void вСундукИлиССобой(BoryaEntity who, class_3218 мир, Request р) {
      if (who.дом().дом() != null) {
         р.шаг = Request.Шаг.СУНДУК;
      } else {
         this.ношуССобой(мир, р);
      }
   }

   private void ношуССобой(class_3218 мир, Request р) {
      р.шаг = Request.Шаг.ПРИ_ВСТРЕЧЕ;
      р.неРаньше = мир.method_75260() + 400L;
      this.кончил = true;
   }

   static class_2338 местоДляСтолба(class_3218 мир, BoryaEntity who, class_3222 ты) {
      class_2338 б = who.method_24515();
      int верх = ты.method_24515().method_10264();
      class_2338 лучшее = null;
      double дешевле = Double.MAX_VALUE;

      for (int dx = -6; dx <= 6; dx++) {
         for (int dz = -6; dz <= 6; dz++) {
            for (int dy = 2; dy >= -2; dy--) {
               class_2338 низ = б.method_10069(dx, dy, dz);
               if (встать(мир, низ)) {
                  int высота = верх - низ.method_10264();
                  if (высота >= 1 && высота <= 16 && пусто(мир, низ, верх + 1) && естьКрыша(мир, низ.method_33096(верх))) {
                     double цена = высота * 2.0
                        + Math.hypot(dx, dz)
                        + 0.5 * Math.hypot(ты.method_23317() - низ.method_10263() - 0.5, ты.method_23321() - низ.method_10260() - 0.5);
                     if (цена < дешевле) {
                        дешевле = цена;
                        лучшее = низ.method_10062();
                     }
                  }
                  break;
               }
            }
         }
      }

      return лучшее;
   }

   private static boolean встать(class_3218 мир, class_2338 ноги) {
      class_2338 под = ноги.method_10074();
      return мир.method_8320(под).method_26206(мир, под, class_2350.field_11036) && проходимо(мир, ноги) && проходимо(мир, ноги.method_10084());
   }

   private static boolean проходимо(class_3218 мир, class_2338 p) {
      class_2680 s = мир.method_8320(p);
      return s.method_26220(мир, p).method_1110() && s.method_26227().method_15769();
   }

   private static boolean пусто(class_3218 мир, class_2338 низ, int доY) {
      for (int y = низ.method_10264(); y <= доY; y++) {
         if (!проходимо(мир, низ.method_33096(y))) {
            return false;
         }
      }

      return true;
   }

   private static boolean естьКрыша(class_3218 мир, class_2338 верх) {
      for (class_2350 к : class_2353.field_11062) {
         if (встать(мир, верх.method_10093(к))) {
            return true;
         }
      }

      return false;
   }

   private boolean несётДрова(BoryaEntity who) {
      return несётТвоего(who, who.дрова()) > 0;
   }

   private static boolean влезетЧтоНесёт(BoryaEntity who, class_3222 ты) {
      if (несётТвоего(who, who.дрова()) <= 0) {
         return false;
      } else {
         for (int i = 0; i < who.bag().method_5439(); i++) {
            class_1799 s = who.bag().method_5438(i);
            if (!s.method_7960() && упавшееСДерева(s) && влезет(ты, s)) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean влезет(class_3222 ты, class_1799 s) {
      return ты.method_31548().method_7376() >= 0 || ты.method_31548().method_7390(s) >= 0;
   }

   private int бросьТебе(BoryaEntity who, class_3222 ты) {
      class_1263 мешок = who.bag();
      int всего = 0;

      for (int i = 0; i < мешок.method_5439(); i++) {
         class_1799 s = мешок.method_5438(i);
         if (!s.method_7960() && упавшееСДерева(s)) {
            class_1799 вРуку = s.method_7972();
            мешок.method_5447(i, class_1799.field_8037);
            всего += вРуку.method_7947();
            class_1542 e = Toss.подНоги(who, вРуку, ты.method_73189());
            if (e != null) {
               this.брошено.add(e);
            }
         }
      }

      return всего;
   }

   private void готово(BoryaEntity who, Request р, boolean чисто) {
      if (р.заМной) {
         who.flip("ходить за мной", true);
      }

      who.дрова(null);
      this.кончил = true;
      McFriend.LOGGER.info("Боря: дрова — просьба кончилась{}", чисто ? "" : " (не всё ты поднял)");
   }

   private boolean дошёлДомой(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом) {
      double отДома = Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z());
      if (!(отДома <= 4.0) && !BoryaBed.вДоме(дом, who.method_24515())) {
         if (this.домойТрип >= 0 && who.trip() == this.домойТрип) {
            return false;
         } else if (this.домойТрип >= 0 && отДома <= 16.0) {
            this.домойТрип = -1;
            return true;
         } else {
            if (мир.method_75260() >= this.домойНеРаньше) {
               this.домойПослал++;
               this.домойНеРаньше = мир.method_75260() + 40L;
               this.домойТрип = this.послать(who, class_2338.method_49637(дом.x(), дом.низ(), дом.z())) ? who.trip() : -1;
            }

            return false;
         }
      } else {
         this.домойТрип = -1;
         return true;
      }
   }

   private void вСундук(BoryaEntity who, class_3218 мир, Request р) {
      HomeMemory.Дом дом = who.дом().дом();
      if (р.себе) {
         this.домойСебе(who, мир, р);
      } else if (дом == null) {
         р.шаг = Request.Шаг.ПРИ_ВСТРЕЧЕ;
      } else {
         class_3222 ты = кому(who, мир, р);
         if (!р.мимоТебя && !"дождь".equals(р.бросил) && (this.сундукКуда == null || this.сундукШаг == 0) && ты != null && ты.method_5739(who) <= 60.0) {
            McFriend.LOGGER.info("Боря: дрова — нёс в сундук, а ты в {} бл: несу тебе", Math.round(ты.method_5739(who)));
            this.сундукКуда = null;
            р.шаг = Request.Шаг.ОТДАТЬ;
         } else if (!р.мимоТебя && ты != null && BoryaBed.вДоме(дом, ты.method_24515()) && ты.method_5739(who) <= 60.0) {
            р.шаг = Request.Шаг.ОТДАТЬ;
         } else {
            if (this.сундукКуда == null) {
               if (this.домойНекуда) {
                  if (this.домойПослал > 5) {
                     McFriend.LOGGER.info("Боря: дрова — домой не дойти: ношу с собой");
                     this.домойНекуда = false;
                     this.домойПослал = 0;
                     р.шаг = Request.Шаг.ПРИ_ВСТРЕЧЕ;
                     return;
                  }

                  if (!this.дошёлДомой(who, мир, дом)) {
                     return;
                  }

                  this.домойНекуда = false;
                  this.домойПослал = 0;
               }

               this.сундукКуда = сундукВДоме(мир, дом, who);
               if (this.сундукКуда == null) {
                  if (!this.дошёлДомой(who, мир, дом)) {
                     this.домойНекуда = true;
                     McFriend.LOGGER.info("Боря: дрова — в доме нет сундука с местом: несу домой, там решу");
                     return;
                  }

                  McFriend.LOGGER.info("Боря: дрова — дома, сундука с местом нет, тебя нет: ношу с собой, жду у дома");
                  р.шаг = Request.Шаг.ПРИ_ВСТРЕЧЕ;
                  return;
               }

               this.сундукШаг = 0;
            }

            if (this.сундукШаг == 0) {
               if (!this.подойти(who, this.сундукКуда, 1.8)) {
                  if (this.стоитНаМесте(who, мир, 80) && тупик(who)) {
                     McFriend.LOGGER.info("Боря: дрова — до сундука у {} не дойти: ношу с собой", this.сундукКуда.method_23854());
                     this.сундукКуда = null;
                     this.ношуССобой(мир, р);
                  }
               } else {
                  who.stop();
                  this.смотреть(who, class_243.method_24953(this.сундукКуда));
                  Box.open(мир, this.сундукКуда);
                  this.сундукШаг = 1;
                  this.паузаДо = мир.method_75260() + 10L;
               }
            } else if (this.сундукШаг == 1) {
               class_1263 ящик = Box.at(мир, this.сундукКуда);
               List<class_1799> свои = отложитьСвои(who, р);
               int брёвен = ящик == null ? 0 : Box.move(who.bag(), ящик, s -> s.method_31573(class_3489.field_15539), Integer.MAX_VALUE);
               if (ящик != null) {
                  Box.move(who.bag(), ящик, Wood::упавшееСДерева, Integer.MAX_VALUE);
               }

               вернутьСвои(who, свои);
               who.method_6104(class_1268.field_5808);
               р.сундук = this.сундукКуда;
               р.вСундуке += брёвен;
               this.сундукШаг = 2;
               this.паузаДо = мир.method_75260() + 10L;
               McFriend.LOGGER.info("Боря: дрова — положил в сундук {} брёвен у {}", брёвен, this.сундукКуда.method_23854());
            } else {
               Box.close(мир, this.сундукКуда);
               this.сундукКуда = null;
               if (р.заМной) {
                  who.flip("ходить за мной", true);
                  р.заМной = false;
               }

               р.шаг = р.вСундуке > 0 ? Request.Шаг.ДОЛОЖИТЬ : Request.Шаг.ПРИ_ВСТРЕЧЕ;
               р.вопрос = "";
               this.кончил = true;
            }
         }
      }
   }

   static class_2338 сундукВДоме(class_3218 мир, HomeMemory.Дом дом, BoryaEntity who) {
      class_2338 лучший = null;
      double ближе = Double.MAX_VALUE;
      int cx = (int)Math.floor(дом.x());
      int cz = (int)Math.floor(дом.z());
      int видел = 0;
      int вне = 0;

      for (class_2338 p : class_2338.method_10094(cx - 24, дом.низ() - 1, cz - 24, cx + 24, дом.верх() + 1, cz + 24)) {
         class_2680 s = мир.method_8320(p);
         if (s.method_26204() instanceof class_2281 && !Box.trapped(мир, p)) {
            видел++;
            if (!BoryaBed.вДоме(дом, p)) {
               вне++;
            } else {
               class_1263 ящик = Box.at(мир, p);
               if (ящик != null && естьМесто(ящик, who.bag())) {
                  double d = p.method_10262(who.method_24515());
                  if (d < ближе) {
                     лучший = p.method_10062();
                     ближе = d;
                  }
               }
            }
         }
      }

      if (лучший == null) {
         McFriend.LOGGER
            .info(
               "Боря: дрова — сундуков у дома {}, вне дома {}; дом {}–{} по высоте, середина {}, {}",
               new Object[]{видел, вне, дом.низ(), дом.верх(), String.format("%.1f", дом.x()), String.format("%.1f", дом.z())}
            );
      }

      return лучший;
   }

   static boolean естьМесто(class_1263 ящик, class_1263 мешок) {
      for (int j = 0; j < мешок.method_5439(); j++) {
         class_1799 бревно = мешок.method_5438(j);
         if (!бревно.method_7960() && бревно.method_31573(class_3489.field_15539)) {
            for (int i = 0; i < ящик.method_5439(); i++) {
               class_1799 s = ящик.method_5438(i);
               if (s.method_7960() || class_1799.method_31577(s, бревно) && s.method_7947() < s.method_7914()) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private void доложить(BoryaEntity who, class_3218 мир, Request р) {
      class_3222 ты = кому(who, мир, р);
      if (ты == null) {
         this.кончил = true;
      } else if ("отдай".equals(р.ответ)) {
         this.изСундука(who, мир, р);
      } else if ("пусть".equals(р.ответ)) {
         if (this.заглянуть == 2 && р.сундук != null) {
            Box.close(мир, р.сундук);
         }

         McFriend.LOGGER.info("Боря: дрова — пусть лежит в сундуке");
         who.дрова(null);
         this.кончил = true;
      } else if (!"сундук".equals(р.вопрос)) {
         if (ты.method_5739(who) > 60.0) {
            this.кончил = true;
         } else if (!this.подойти(who, ты.method_24515(), 3.5)) {
            if (this.стоитНаМесте(who, мир, 40) && тупик(who)) {
               McFriend.LOGGER.info("Боря: дрова — сказать про сундук: до тебя не дойти, скажу позже");
               р.неРаньше = мир.method_75260() + 400L;
               this.кончил = true;
            }
         } else if (this.видитТебя(who, ты)) {
            who.stop();
            this.лежалоПриВопросе = брёвенВСундуке(мир, р);
            р.вопрос = "сундук";
            р.ждётДо = мир.method_75260() + 1200L;
            Remark.сказать(who, Lines.ДРОВА_В_СУНДУКЕ, this);
         }
      } else if (this.заглянуть != 0) {
         this.заглянуть(who, мир, р, ты);
      } else {
         this.смотреть(who, ты.method_33571());
         if (мир.method_75260() % 10L == 0L && this.тыБрал(мир, р, ты)) {
            McFriend.LOGGER.info("Боря: дрова — ты брал из сундука, пока я спрашивал: загляну");
            this.отпуститьВзгляд(who);
            this.заглянуть = 1;
         } else {
            if (мир.method_75260() > р.ждётДо) {
               who.дрова(null);
               this.кончил = true;
            }
         }
      }
   }

   private static int брёвенВСундуке(class_3218 мир, Request р) {
      class_1263 ящик = р.сундук == null ? null : Box.at(мир, р.сундук);
      if (ящик == null) {
         return -1;
      } else {
         int всего = 0;

         for (int i = 0; i < ящик.method_5439(); i++) {
            if (ящик.method_5438(i).method_31573(class_3489.field_15539)) {
               всего += ящик.method_5438(i).method_7947();
            }
         }

         return всего;
      }
   }

   private boolean тыБрал(class_3218 мир, Request р, class_3222 ты) {
      if (р.сундук != null && this.лежалоПриВопросе >= 0 && !(ты.method_5707(class_243.method_24953(р.сундук)) > 25.0)) {
         int сейчас = брёвенВСундуке(мир, р);
         return сейчас >= 0 && сейчас < this.лежалоПриВопросе;
      } else {
         return false;
      }
   }

   private void заглянуть(BoryaEntity who, class_3218 мир, Request р, class_3222 ты) {
      switch (this.заглянуть) {
         case 1:
            if (р.сундук == null || Box.at(мир, р.сундук) == null) {
               this.заглянуть = 0;
               return;
            }

            if (!this.подойти(who, р.сундук, 1.8)) {
               return;
            }

            who.stop();
            Box.open(мир, р.сундук);
            this.смотреть(who, class_243.method_24953(р.сундук));
            this.заглянуть = 2;
            this.паузаДо = мир.method_75260() + 10L;
            break;
         case 2:
            Box.close(мир, р.сундук);
            int осталось = брёвенВСундуке(мир, р);
            if (осталось == 0) {
               McFriend.LOGGER.info("Боря: дрова — заглянул в сундук: пусто, ты уже забрал");
               this.заглянуть = 3;
               return;
            }

            McFriend.LOGGER.info("Боря: дрова — заглянул в сундук: осталось {}", осталось);
            р.вСундуке = Math.min(р.вСундуке, Math.max(осталось, 0));
            this.лежалоПриВопросе = осталось;
            this.заглянуть = 0;
            break;
         case 3:
            this.пустоКТебе(who, мир, ты);
            break;
         default:
            this.заглянуть = 0;
      }
   }

   private void пустоКТебе(BoryaEntity who, class_3218 мир, class_3222 ты) {
      long сейчас = мир.method_75260();
      if (this.пустоИдётС < 0L) {
         this.пустоИдётС = сейчас;
      }

      if (ты == null || !(ты.method_5739(who) > 3.5) || сейчас - this.пустоИдётС >= 400L || this.подойти(who, ты.method_24515(), 3.5)) {
         who.stop();
         if (ты != null) {
            this.смотреть(who, ты.method_33571());
         }

         McFriend.LOGGER.info("Боря: дрова — сундук пуст, сказал тебе");
         Remark.сказать(who, Lines.ДРОВА_ТЫ_ЗАБРАЛ, this);
         who.дрова(null);
         this.кончил = true;
         this.пустоИдётС = -1L;
         this.заглянуть = 0;
      }
   }

   private void изСундука(BoryaEntity who, class_3218 мир, Request р) {
      if (this.сундукШаг == 13) {
         this.пустоКТебе(who, мир, кому(who, мир, р));
         if (this.кончил) {
            this.сундукШаг = 0;
         }
      } else if (р.сундук == null) {
         р.шаг = Request.Шаг.ОТДАТЬ;
      } else {
         if (this.сундукШаг < 10) {
            this.сундукШаг = 10;
            this.отпуститьВзгляд(who);
         }

         if (this.сундукШаг == 10) {
            if (this.подойти(who, р.сундук, 1.8)) {
               who.stop();
               Box.open(мир, р.сундук);
               this.смотреть(who, class_243.method_24953(р.сундук));
               this.сундукШаг = 11;
               this.паузаДо = мир.method_75260() + 10L;
            }
         } else if (this.сундукШаг == 11) {
            class_1263 ящик = Box.at(мир, р.сундук);
            int взял = ящик == null ? 0 : Box.move(ящик, who.bag(), s -> s.method_31573(class_3489.field_15539), р.вСундуке);
            who.method_6104(class_1268.field_5808);
            McFriend.LOGGER.info("Боря: дрова — взял из сундука {} брёвен", взял);
            if (взял == 0) {
               Box.close(мир, р.сундук);
               this.сундукШаг = 13;
               this.пустоИдётС = -1L;
               McFriend.LOGGER.info("Боря: дрова — пришёл к сундуку, а там пусто: иду сказать тебе");
            } else {
               this.сундукШаг = 12;
               this.паузаДо = мир.method_75260() + 10L;
            }
         } else {
            Box.close(мир, р.сундук);
            р.сундук = null;
            р.вСундуке = 0;
            р.ответ = "";
            р.вопрос = "";
            р.бросил = "из сундука";
            р.шаг = Request.Шаг.ОТДАТЬ;
            this.сундукШаг = 0;
         }
      }
   }

   private void прятаться(BoryaEntity who, class_3218 мир, Request р) {
      class_3222 ты = кому(who, мир, р);
      if (ты != null && ты.method_5739(who) <= 6.0) {
         р.бросил = "укрытие";
         р.шаг = Request.Шаг.ОТДАТЬ;
      } else if (!дождь(мир, who) && !мир.method_8419()) {
         р.бросил = "дождь";
         р.шаг = this.кудаНести(who, мир, р) == Request.Шаг.ПРЯТАТЬСЯ ? Request.Шаг.ОТДАТЬ : this.кудаНести(who, мир, р);
         this.укрытие = null;
      } else {
         if (this.укрытие == null) {
            this.укрытие = гдеСухо(мир, who);
            if (this.укрытие == null) {
               return;
            }

            Remark.сказать(who, Lines.ДРОВА_ПРЯЧУСЬ, this);
         }

         this.подойти(who, this.укрытие, 0.8);
      }
   }

   static class_2338 гдеСухо(class_3218 мир, BoryaEntity who) {
      class_2338 лучший = null;
      double ближе = Double.MAX_VALUE;
      int рост = (int)Math.ceil(who.method_17682());

      for (class_2338 p : class_2338.method_10097(who.method_24515().method_10069(-12, -3, -12), who.method_24515().method_10069(12, 3, 12))) {
         if (!мир.method_8520(p.method_10086(рост)) && !мир.method_8311(p.method_10086(рост)) && можноСтоять(мир, p, рост)) {
            double d = p.method_10262(who.method_24515());
            if (d < ближе) {
               лучший = p.method_10062();
               ближе = d;
            }
         }
      }

      return лучший;
   }

   private boolean видитТебя(BoryaEntity who, class_1657 ты) {
      if (Sights.видитТебя(who, ты)) {
         return true;
      } else {
         class_2338 откуда = Sights.откудаВидно(who, ты);
         if (откуда != null) {
            this.подойти(who, откуда, 1.0);
         }

         return false;
      }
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
            this.послать(who, куда);
         }

         return false;
      }
   }

   private boolean послать(BoryaEntity who, class_2338 куда) {
      who.вплавь(true);
      who.hurry(true);
      if (!who.sendTo(куда)) {
         return false;
      } else {
         this.trip = who.trip();
         this.послан = куда.method_10062();
         return true;
      }
   }

   static class_3222 игрок(class_3218 мир, Request р) {
      return р.чей != null && мир.method_18470(р.чей) instanceof class_3222 п && п.method_5805() ? п : null;
   }

   private static class_3222 кому(BoryaEntity who, class_3218 мир, Request р) {
      return who.шахта().тыНедоступен() ? null : игрок(мир, р);
   }
}
