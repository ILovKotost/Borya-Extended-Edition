package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1301;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1547;
import net.minecraft.class_1548;
import net.minecraft.class_1551;
import net.minecraft.class_1560;
import net.minecraft.class_1564;
import net.minecraft.class_1569;
import net.minecraft.class_1584;
import net.minecraft.class_1593;
import net.minecraft.class_1603;
import net.minecraft.class_1604;
import net.minecraft.class_1621;
import net.minecraft.class_1628;
import net.minecraft.class_1632;
import net.minecraft.class_1640;
import net.minecraft.class_1642;
import net.minecraft.class_1657;
import net.minecraft.class_1753;
import net.minecraft.class_1764;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_1811;
import net.minecraft.class_1835;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3763;
import net.minecraft.class_4051;
import net.minecraft.class_5134;
import net.minecraft.class_5354;

public final class Enemies {
   static final int КАЖДЫЕ = 5;
   public static final double ВИДНО = 32.0;
   static final double СЛЫШНО = 16.0;
   static final double ИЩЕТ = 48.0;
   static final int ПОМНИТ = 200;
   static final int ПОДХОДИТ_ЗА = 20;
   static final double ПОДХОДИТ_НА = 0.6;
   static final int ЗАБЫЛ = 600;
   static final int ОГЛЯДЫВАЕТСЯ_НЕ_ЧАЩЕ = 200;
   static final int СТОРОНИТСЯ_НЕ_ЧАЩЕ = 300;
   static final double ПРИСМАТРИВАЕТ = 16.0;
   static final double СЗАДИ_БЛИЖЕ = 6.0;
   static final double СЗАДИ_УГОЛ = 100.0;
   static final int ОБОРАЧИВАЕТСЯ_ЗА_ТЕБЯ = 30;
   static final int ДЕРЁШЬСЯ = 60;
   public static final int РЕАКЦИЯ = 4;
   static final int ВЗГЛЯД_ОПАЗДЫВАЕТ = 2;
   static final double СТЕРЕЧЬ = 32.0;
   static final double СТЕРЕЧЬ_ДРУГОГО = 3.0;
   static final int НЕ_ВИДНО_ТЕБЯ = 40;
   static final int ПОГЛЯДЫВАЕТ_НА = 20;
   static final int ПОГЛЯДЫВАЕТ_ПАУЗА = 80;
   static final double СПОКОЕН_ДАЛЬШЕ = 10.0;
   private final List<class_1308> злые = new ArrayList<>();
   private final Map<UUID, Long> видел = new HashMap<>();
   private final Map<UUID, Long> слышал = new HashMap<>();
   private final Map<UUID, Long> засчитан = new HashMap<>();
   private final Map<UUID, Long> заметил = new HashMap<>();
   private final Map<UUID, Long> оглядывался = new HashMap<>();
   private final Map<UUID, Long> сторонился = new HashMap<>();
   private final Map<UUID, Long> предупредил = new HashMap<>();
   private final Map<UUID, Long> увиделСзади = new HashMap<>();
   private final Map<UUID, Long> обернулсяЗаТебя = new HashMap<>();
   private final Map<UUID, Long> тыБил = new HashMap<>();
   private final Map<UUID, Long> заТебя = new HashMap<>();
   private final Set<UUID> испугалсяЗаТебя = new HashSet<>();
   private final Map<UUID, Long> впервые = new HashMap<>();
   private final Map<UUID, Long> шипитС = new HashMap<>();
   private final Map<UUID, Long> нацелилсяС = new HashMap<>();
   private final Map<UUID, class_243> гдеБыл = new HashMap<>();
   private final Map<UUID, Long> когдаБыл = new HashMap<>();
   private final Map<UUID, Long> подходил = new HashMap<>();
   private class_1308 стережёт;
   private long невидноС = -1L;
   private class_1308 поглядываетНа;
   private long поглядываетС;
   private boolean пауза;
   private long последнийРаз = -4611686018427387904L;
   private long убит = -4611686018427387904L;
   private long сейчас;
   static final double ЗАПАС = 1.0;
   public static final List<String> ПРИМЕТЫ = List.of("арбалет", "топор", "зелёный", "утопленник", "вызыватель", "трезубец");
   public static final List<String> ГРУППЫ = List.of("зомби", "скелет", "паук", "крипер", "ведьма", "разбойник", "слизень", "эндермен", "фантом", "зверь");
   static final double НОРА_НИЖЕ = 3.0;
   private class_243 стонГде;
   private long стонВ = Long.MIN_VALUE;
   private boolean тыДрался;
   static final double ДРАКА_РЯДОМ = 8.0;

   public void tick(BoryaEntity who) {
      if (!who.method_73183().method_8608() && who.method_5805()) {
         this.сейчас = who.method_73183().method_75260();

         for (class_1308 м : this.злые) {
            UUID кто = м.method_5667();
            if (м.method_5805() && шипит(м)) {
               this.шипитС.putIfAbsent(кто, this.сейчас);
            } else {
               this.шипитС.remove(кто);
            }

            if (м.method_5805() && Threat.наКого(м) == who) {
               this.нацелилсяС.putIfAbsent(кто, this.сейчас);
            } else {
               this.нацелилсяС.remove(кто);
            }
         }

         this.присмотр(who);
         this.стеречьГлазами(who);
         if (who.field_6012 % 5 == 0) {
            for (class_1308 м : this.злые) {
               if (м.method_29504()) {
                  this.убит = this.сейчас;
               }
            }

            this.злые.clear();
            if (!who.погиб() && !who.method_6113()) {
               for (class_1308 мx : who.method_73183()
                  .method_8390(class_1308.class, who.method_5829().method_1014(48.0), мxx -> злой(мxx) && мxx.method_5858(who) <= 2304.0)) {
                  this.злые.add(мx);
                  UUID ктоx = мx.method_5667();
                  double даль = мx.method_5739(who);
                  boolean знал = this.знаетСразу(ктоx);
                  if (даль <= 32.0 && !мx.method_5767() && Sights.видитЧастьСпереди(who, мx)) {
                     this.видел.put(ктоx, this.сейчас);
                     if (даль <= 16.0 || Threat.наКого(мx) != null) {
                        this.последнийРаз = this.сейчас;
                     }
                  }

                  if (даль <= 16.0 && шипит(мx)) {
                     this.слышал.put(ктоx, this.сейчас);
                     this.последнийРаз = this.сейчас;
                  }

                  if (даль <= 16.0 && мx instanceof Enemies.Голос голос) {
                     long звук = голос.mcfriend$звучал();
                     Long был = this.засчитан.get(ктоx);
                     if (звук > Long.MIN_VALUE && (был == null || звук > был) && this.сейчас - звук <= 10L) {
                        this.засчитан.put(ктоx, звук);
                        this.слышал.put(ктоx, this.сейчас);
                        this.последнийРаз = this.сейчас;
                        this.стонГде = мx.method_33571();
                        this.стонВ = this.сейчас;
                     }
                  }

                  this.узнал(ктоx, знал);
                  this.замеритьХод(who, мx, ктоx);
               }

               if (who.method_6065() instanceof class_1308 мx && злой(мx) && who.field_6012 - who.method_6117() <= 10) {
                  boolean зналx = this.знаетСразу(мx.method_5667());
                  this.видел.put(мx.method_5667(), this.сейчас);
                  this.последнийРаз = this.сейчас;
                  this.узнал(мx.method_5667(), зналx);
                  if (!this.злые.contains(мx)) {
                     this.злые.add(мx);
                  }
               }

               this.забыть();
               this.выбратьКогоСтеречь(who);
            } else {
               this.стережёт = null;
               this.невидноС = -1L;
            }
         }
      }
   }

   private void узнал(UUID кто, boolean знал) {
      if (!знал && this.знаетСразу(кто)) {
         this.впервые.put(кто, this.сейчас - 2L);
      }
   }

   private void забыть() {
      this.видел.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.слышал.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.засчитан.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.заметил.keySet().removeIf(кто -> !this.видел.containsKey(кто));
      this.оглядывался.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.сторонился.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.предупредил.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.увиделСзади.keySet().removeIf(кто -> !this.видел.containsKey(кто));
      this.обернулсяЗаТебя.values().removeIf(когда -> this.сейчас - когда > 200L);
      this.тыБил.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.заТебя.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.испугалсяЗаТебя.removeIf(кто -> !this.заТебя.containsKey(кто));
      this.впервые.keySet().removeIf(кто -> !this.видел.containsKey(кто) && !this.слышал.containsKey(кто));
      Set<UUID> рядом = new HashSet<>();

      for (class_1308 м : this.злые) {
         рядом.add(м.method_5667());
      }

      this.шипитС.keySet().retainAll(рядом);
      this.нацелилсяС.keySet().retainAll(рядом);
      this.гдеБыл.keySet().retainAll(рядом);
      this.когдаБыл.keySet().retainAll(рядом);
      this.подходил.keySet().retainAll(рядом);
   }

   private void замеритьХод(BoryaEntity who, class_1308 м, UUID кто) {
      Long когда = this.когдаБыл.get(кто);
      if (когда == null || this.сейчас - когда >= 20L) {
         class_243 был = this.гдеБыл.get(кто);
         if (когда != null && был != null && this.сейчас - когда <= 40L) {
            double кX = who.method_23317() - был.field_1352;
            double кZ = who.method_23321() - был.field_1350;
            double длина = Math.hypot(кX, кZ);
            double шагнул = длина < 0.01 ? 0.0 : ((м.method_23317() - был.field_1352) * кX + (м.method_23321() - был.field_1350) * кZ) / длина;
            if (шагнул >= 0.6) {
               this.подходил.put(кто, this.сейчас);
            } else {
               this.подходил.remove(кто);
            }
         }

         this.гдеБыл.put(кто, м.method_73189());
         this.когдаБыл.put(кто, this.сейчас);
      }
   }

   public boolean подходит(class_1308 м) {
      Long когда = this.подходил.get(м.method_5667());
      return когда != null && this.сейчас - когда <= 40L;
   }

   public class_1308 подходит(BoryaEntity who, double радиус) {
      class_1308 ближний = null;
      double ближе = радиус * радиус;

      for (class_1308 м : this.злые) {
         if (м.method_5805() && this.видит(м) && this.подходит(м)) {
            double даль = м.method_5858(who);
            if (даль <= ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public static boolean ближеДругой(class_1308 моб, class_1309 цель, class_4051 условия) {
      if (!(моб.method_73183() instanceof net.minecraft.class_3218 world)) return false;
      double x = моб.method_23317();
      double y = моб.method_23320();
      double z = моб.method_23321();
      class_1309 другой;
      if (цель instanceof BoryaEntity боря) {
         if (Foe.бежитКТебе(боря)) {
            return false;
         }

         другой = world.method_64389(условия, моб, x, y, z);
      } else {
         if (!(цель instanceof class_1657)) {
            return false;
         }

         double даль = моб.method_45325(class_5134.field_23717);
         List<BoryaEntity> бори = моб.method_73183()
            .method_8390(BoryaEntity.class, моб.method_5829().method_1009(даль, 4.0, даль), боряx -> Foe.прячетсяЗа(боряx) == null);
         другой = бори.isEmpty() ? null : world.method_64393(бори, условия, моб, x, y, z);
      }

      return другой != null && Math.sqrt(другой.method_5649(x, y, z)) < Math.sqrt(цель.method_5649(x, y, z)) - 1.0;
   }

   public static boolean злой(class_1308 м) {
      if (м.method_5805() && !м.method_31481()) {
         if (м.method_5752().contains("mcfriend_povtor")) {
            return false;
         } else if (Threat.угроза(м)) {
            return true;
         } else {
            return !(м instanceof class_1569) ? false : !(м instanceof class_5354 нейтральный && !нейтральный.method_29511());
         }
      } else {
         return false;
      }
   }

   static boolean невраждебенСейчас(class_1308 м) {
      return м instanceof class_1628 && Threat.наКого(м) == null && м.method_5718() >= 0.5F;
   }

   public boolean знает(class_1308 м) {
      return this.знаетСразу(м.method_5667()) && this.отозвался(this.впервые, м);
   }

   private boolean знаетСразу(UUID кто) {
      Long в = this.видел.get(кто);
      Long с = this.слышал.get(кто);
      return в != null && this.сейчас - в <= 200L || с != null && this.сейчас - с <= 200L;
   }

   private boolean отозвался(Map<UUID, Long> с, class_1308 м) {
      Long когда = с.get(м.method_5667());
      return когда == null || this.сейчас - когда >= 4L;
   }

   public boolean помнит(UUID кто) {
      return this.видел.containsKey(кто) || this.слышал.containsKey(кто);
   }

   public boolean видит(class_1308 м) {
      Long в = this.видел.get(м.method_5667());
      return в != null && this.сейчас - в <= 5L && this.отозвался(this.впервые, м);
   }

   public class_1308 нацелился(BoryaEntity who) {
      class_1308 ближний = null;
      double ближе = Double.MAX_VALUE;

      for (class_1308 м : this.злые) {
         if (м.method_5805() && Threat.наКого(м) == who && this.знает(м) && this.отозвался(this.нацелилсяС, м)) {
            double даль = м.method_5858(who);
            if (даль < ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public static String группа(class_1308 м) {
      if (м instanceof class_1642) {
         return "зомби";
      } else if (м instanceof class_1547) {
         return "скелет";
      } else if (м instanceof class_1628) {
         return "паук";
      } else if (м instanceof class_1548) {
         return "крипер";
      } else if (м instanceof class_1640) {
         return "ведьма";
      } else if (м instanceof class_3763 && !(м instanceof class_1584)) {
         return "разбойник";
      } else if (м instanceof class_1621) {
         return "слизень";
      } else if (м instanceof class_1560) {
         return "эндермен";
      } else if (м instanceof class_1593) {
         return "фантом";
      } else {
         return м instanceof class_1569 ? "" : "зверь";
      }
   }

   public static Set<String> про(class_1308 м) {
      String группа = м == null ? "" : группа(м);
      if (группа.isEmpty()) {
         return Set.of();
      } else {
         Set<String> метки = new HashSet<>();
         метки.add(группа);
         if (м instanceof class_1604) {
            метки.add("арбалет");
         } else if (м instanceof class_1632) {
            метки.add("топор");
         } else if (м.method_5864() == class_1299.field_6051 || м.method_5864() == class_1299.field_6054) {
            метки.add("зелёный");
         } else if (м instanceof class_1551) {
            метки.add("утопленник");
         } else if (м instanceof class_1564) {
            метки.add("вызыватель");
         }

         if (м.method_6047().method_31574(class_1802.field_8547)) {
            метки.add("трезубец");
         }

         return метки;
      }
   }

   public static boolean шипит(class_1308 м) {
      return м instanceof class_1548 крипер && крипер.method_5805() && (крипер.method_7007() > 0 || крипер.method_7000());
   }

   public class_1308 шипит(BoryaEntity who, double радиус) {
      class_1308 ближний = null;
      double ближе = радиус * радиус;

      for (class_1308 м : this.злые) {
         if (шипит(м) && this.знает(м) && this.отозвался(this.шипитС, м)) {
            double даль = м.method_5858(who);
            if (даль <= ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public static boolean стрелок(class_1308 м) {
      return !(м instanceof class_1603) ? false : м instanceof class_1640 || оружие(м.method_6047().method_7909()) || оружие(м.method_6079().method_7909());
   }

   private static boolean оружие(class_1792 что) {
      return что instanceof class_1811 || что instanceof class_1835;
   }

   static double бьётДо(class_1308 м) {
      class_1792 в = м.method_6047().method_7909();
      if (в instanceof class_1753) {
         return 15.0;
      } else {
         return в instanceof class_1764 ? 8.0 : 10.0;
      }
   }

   public class_1308 стрелок(BoryaEntity who) {
      class_1308 ближний = null;
      double ближе = Double.MAX_VALUE;

      for (class_1308 м : this.злые) {
         if (м.method_5805()
            && стрелок(м)
            && Threat.наКого(м) == who
            && this.знает(м)
            && this.отозвался(this.нацелилсяС, м)
            && м.method_6057(who)
            && !(м.method_5739(who) > бьётДо(м))) {
            double даль = м.method_5858(who);
            if (даль < ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public class_1308 ближний(BoryaEntity who, double радиус) {
      class_1308 ближний = null;
      double ближе = радиус * радиус;

      for (class_1308 м : this.злые) {
         if (м.method_5805() && this.видит(м)) {
            double даль = м.method_5858(who);
            if (даль <= ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   List<class_1308> уНоры(BoryaEntity who, class_1657 ты) {
      List<class_1308> кто = new ArrayList<>();

      for (class_1308 м : this.злые) {
         if (м.method_5805() && (Threat.наКого(м) == who || м.method_5739(who) <= 16.0 && м.method_23318() >= who.method_23318() - 3.0 && ты.method_6057(м))) {
            кто.add(м);
         }
      }

      return кто;
   }

   public class_1308 новый(BoryaEntity who) {
      class_1308 ближний = null;
      double ближе = Double.MAX_VALUE;

      for (class_1308 м : this.злые) {
         if (м.method_5805() && this.видит(м) && !this.заметил.containsKey(м.method_5667())) {
            double даль = м.method_5858(who);
            if (даль < ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public boolean замечен(class_1308 м) {
      return this.заметил.containsKey(м.method_5667());
   }

   public void заметил(class_1308 м) {
      this.заметил.put(м.method_5667(), this.сейчас);

      for (class_1308 другой : this.злые) {
         if (this.видит(другой)) {
            this.заметил.put(другой.method_5667(), this.сейчас);
         }
      }
   }

   public class_1308 услышан(BoryaEntity who) {
      class_1308 ближний = null;
      double ближе = Double.MAX_VALUE;

      for (class_1308 м : this.злые) {
         UUID кто = м.method_5667();
         Long с = this.слышал.get(кто);
         Long огл = this.оглядывался.get(кто);
         if (м.method_5805() && с != null && this.сейчас - с <= 10L && this.сейчас - с >= 2L && !this.видит(м) && (огл == null || this.сейчас - огл >= 200L)) {
            double даль = м.method_5858(who);
            if (даль < ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public void оглянулся(class_1308 м) {
      this.оглядывался.put(м.method_5667(), this.сейчас);
   }

   public class_1308 слышуНевидного(BoryaEntity who, Predicate<class_1308> годится) {
      class_1308 ближний = null;
      double ближе = Double.MAX_VALUE;

      for (class_1308 м : this.злые) {
         Long с = this.слышал.get(м.method_5667());
         if (м.method_5805() && с != null && this.сейчас - с <= 10L && !this.видит(м) && годится.test(м)) {
            double даль = м.method_5858(who);
            if (даль < ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public class_1308 злойРядом(class_1297 who, double даль) {
      for (class_1308 м : this.злые) {
         if (м.method_5805() && м.method_73183() == who.method_73183() && !(м.method_5739(who) > даль)) {
            Long с = this.слышал.get(м.method_5667());
            if (this.замечен(м) || this.видит(м) || с != null && this.сейчас - с <= 200L) {
               return м;
            }
         }
      }

      return null;
   }

   public int слышноНевидных() {
      int всего = 0;

      for (class_1308 м : this.злые) {
         Long с = this.слышал.get(м.method_5667());
         if (м.method_5805() && с != null && this.сейчас - с <= 200L && !this.видит(м)) {
            всего++;
         }
      }

      return всего;
   }

   public boolean сторонился(class_1308 м) {
      Long когда = this.сторонился.get(м.method_5667());
      return когда != null && this.сейчас - когда < 300L;
   }

   public void сторонится(class_1308 м) {
      this.сторонился.put(м.method_5667(), this.сейчас);
   }

   public long тихо() {
      return this.сейчас - this.последнийРаз;
   }

   public class_243 стонПосле(long после) {
      return this.стонВ > после ? this.стонГде : null;
   }

   public long стонВ() {
      return this.стонВ;
   }

   public boolean рядом(BoryaEntity who, double радиус) {
      for (class_1308 м : this.злые) {
         if (м.method_5805() && м.method_5858(who) < радиус * радиус) {
            return true;
         }
      }

      return false;
   }

   public boolean убилиПоследнего() {
      return this.убит > this.последнийРаз;
   }

   public class_1308 вДоме(BoryaEntity who, Set<class_2338> места) {
      for (class_1308 м : this.злые) {
         if (м.method_5805() && места.contains(м.method_24515()) && м.method_6057(who)) {
            return м;
         }
      }

      return null;
   }

   public class_1308 наТебя(class_1657 ты) {
      class_1308 ближний = null;
      double ближе = Double.MAX_VALUE;

      for (class_1308 м : this.злые) {
         if (м.method_5805() && Threat.наКого(м) == ты && this.знает(м)) {
            double даль = м.method_5858(ты);
            if (даль < ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public List<class_1308> злые() {
      return Collections.unmodifiableList(this.злые);
   }

   private void присмотр(BoryaEntity who) {
      if (!Faint.лежит(who) && !Foe.лежит(who) && !who.погиб() && !who.method_6113()) {
         class_1657 ты = who.method_73183()
            .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 16.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
         if (ты == null) {
            this.тыДрался = false;
         } else {
            int ударДавно = ты.field_6012 - ты.method_6083();
            if (ты.method_6052() instanceof class_1308 битый && ударДавно <= 600) {
               this.тыБил.merge(битый.method_5667(), this.сейчас - ударДавно, Math::max);
            }

            for (class_1308 м : this.злые) {
               if (м.method_5805() && Threat.наКого(м) == ты && this.знает(м)) {
                  UUID кто = м.method_5667();
                  if (!this.заТебя.containsKey(кто)) {
                     this.заТебя.put(кто, this.сейчас);
                  }

                  if (this.сейчас - this.заТебя.get(кто) >= 4L) {
                     if (м.method_5739(who) < 8.0 && !(who.tasks().current() instanceof Foe) && this.испугалсяЗаТебя.add(кто)) {
                        who.eyes().выходка(5, 1.0F);
                     }

                     if (!this.предупредил.containsKey(кто)
                        && !this.тыБил.containsKey(кто)
                        && м.method_5739(ты) <= 6.0
                        && сзади(ты, м)
                        && м.method_6057(ты)
                        && !Fight.бьёт(who, м)) {
                        this.сзадиТебя(who, м);
                     } else {
                        this.увиделСзади.remove(кто);
                     }
                  }
               }
            }

            if (ты.method_6052() instanceof class_1308 мx
               && злой(мx)
               && ты.field_6012 - ты.method_6083() <= 60
               && мx.method_5739(who) <= 16.0
               && (this.видит(мx) || Sights.видитЧастьСпереди(who, ты))) {
               boolean сам = who.дерётсяСейчас()
                  || (Fight.всегда || OpenSkills.бой()) && !who.method_5752().contains("mcfriend.без_драки") && Уверенность.осилит(who, мx);
               if (!сам) {
                  Remark.сказать(who, Lines.БОЙ_ДЕРЖИСЬ, null);
               }

               if (!this.тыДрался) {
                  McFriend.LOGGER.info("Боря: ты дерёшься рядом — {}", мx.method_5864().method_5897().getString());
               }

               this.тыДрался = true;
            }

            if (this.тыДрался && !this.злыеУ(ты) && !(who.tasks().current() instanceof Foe)) {
               this.тыДрался = false;
               McFriend.LOGGER.info("Боря: злые у тебя кончились — гляну на тебя");
               who.послеДраки(ты);
            }
         }
      }
   }

   private void сзадиТебя(BoryaEntity who, class_1308 м) {
      UUID кто = м.method_5667();
      if (Foe.повёрнут(who, м) && Sights.видноЧасть(who, м)) {
         this.увиделСзади.putIfAbsent(кто, this.сейчас);
         if (this.сейчас - this.увиделСзади.get(кто) >= 4L && Remark.сказать(who, Lines.БОЙ_СЗАДИ, null, про(м))) {
            this.предупредил.put(кто, this.сейчас);
            this.увиделСзади.remove(кто);
         }
      } else {
         this.увиделСзади.remove(кто);
         if (who.стеречьМожно() && !who.дерётсяСейчас()) {
            Long с = this.обернулсяЗаТебя.get(кто);
            if (с == null) {
               McFriend.LOGGER.info("Боря: злой у тебя за спиной, а я его не вижу — оборачиваюсь ({})", м.method_5864().method_5897().getString());
               this.обернулсяЗаТебя.put(кто, this.сейчас);
               с = this.сейчас;
            }

            if (this.сейчас - с < 30L) {
               who.eyes().вздрогнуть(м.method_33571(), 2);
            }
         }
      }
   }

   public void забытьДраку() {
      this.тыДрался = false;
   }

   boolean злыеУ(class_1657 ты) {
      for (class_1308 м : this.злые) {
         if (м.method_5805() && this.знает(м)) {
            class_1309 на = Threat.наКого(м);
            if (на == ты || на instanceof BoryaEntity || м.method_5739(ты) <= 8.0) {
               return true;
            }
         }
      }

      return false;
   }

   static boolean сзади(class_1657 ты, class_1308 м) {
      class_243 взгляд = ты.method_5828(1.0F);
      class_243 до = м.method_73189().method_1020(ты.method_73189());
      double в = Math.hypot(взгляд.field_1352, взгляд.field_1350);
      double д = Math.hypot(до.field_1352, до.field_1350);
      return !(в < 1.0E-4) && !(д < 1.0E-4)
         ? (взгляд.field_1352 * до.field_1352 + взгляд.field_1350 * до.field_1350) / (в * д) < Math.cos(Math.toRadians(100.0))
         : false;
   }

   private void стеречьГлазами(BoryaEntity who) {
      class_1308 кого = this.стережёт;
      boolean можно = who.стеречьМожно() && !Foe.лежит(who) && !Faint.лежит(who) && !Follow.наХоду(who);
      if (кого != null && (!кого.method_5805() || кого.method_31481() || !можно)) {
         кого = null;
      }

      this.пауза = false;
      if (кого != null && this.спокойный(who, кого)) {
         if (this.поглядываетНа != кого) {
            this.поглядываетНа = кого;
            this.поглядываетС = this.сейчас;
         }

         this.пауза = (this.сейчас - this.поглядываетС) % 100L >= 20L;
      } else {
         this.поглядываетНа = null;
      }

      class_1297 глазам = this.пауза ? null : кого;
      if (this.стережёт == null && можно && this.невидноС >= 0L && this.сейчас - this.невидноС >= 40L) {
         class_1657 ты = who.method_73183()
            .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 16.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
         if (ты != null && Sights.видноЧасть(who, ты)) {
            глазам = ты;
         }
      }

      who.eyes().стеречь(глазам);
   }

   private boolean спокойный(BoryaEntity who, class_1308 м) {
      class_1309 на = Threat.наКого(м);
      return !(на instanceof class_1657) && !(на instanceof BoryaEntity) && !шипит(м)
         ? Foe.сидитДома(who) || !this.подходит(м) && (м.method_5739(who) > 10.0 || this.сторонился(м))
         : false;
   }

   public class_1308 неспокойный(BoryaEntity who, double радиус) {
      class_1308 ближний = null;
      double ближе = радиус * радиус;

      for (class_1308 м : this.злые) {
         if (м.method_5805() && this.видит(м) && !this.спокойный(who, м)) {
            double даль = м.method_5858(who);
            if (даль <= ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   private boolean знаетКого(BoryaEntity who) {
      for (class_1308 м : this.злые) {
         if (м.method_5805() && !м.method_31481() && м.method_73183() == who.method_73183() && м.method_5739(who) <= 32.0 && this.знает(м)) {
            return true;
         }
      }

      return false;
   }

   public boolean настороже() {
      return this.стережёт != null || this.невидноС >= 0L;
   }

   public String почемуНеСтережёт(BoryaEntity who) {
      class_1308 ближний = null;
      double ближе = Double.MAX_VALUE;

      for (class_1308 м : this.злые) {
         if (м.method_5805() && !м.method_31481() && м.method_73183() == who.method_73183() && м.method_5739(who) < ближе) {
            ближе = м.method_5739(who);
            ближний = м;
         }
      }

      if (ближний == null) {
         return "";
      } else if (this.пауза && this.стережёт != null) {
         return this.стережёт.method_5477().getString() + ": спокойный — поглядывает";
      } else {
         String кто = ближний.method_5477().getString() + ": ";
         String нельзя = who.почемуНеСтеречь();
         if (!нельзя.isEmpty()) {
            return кто + "нельзя — " + нельзя;
         } else if (Foe.лежит(who) || Faint.лежит(who)) {
            return кто + "нельзя — лежит";
         } else if (ближний.method_5767()) {
            return кто + "невидимый";
         } else if (ближе > 32.0) {
            return кто + "дальше 32";
         } else if (!this.знает(ближний)) {
            return кто + "не знает — не видел и не слышал 10 с";
         } else {
            return Sights.видноЧасть(who, ближний) ? кто + "ещё не выбрал" : кто + "не видно";
         }
      }
   }

   private void выбратьКогоСтеречь(BoryaEntity who) {
      class_1308 лучший = this.стережёт != null && this.годенСтеречь(who, this.стережёт) ? this.стережёт : null;
      double ближе = лучший != null ? лучший.method_5739(who) - 3.0 : 32.0;

      for (class_1308 м : this.злые) {
         if (м != лучший && this.годенСтеречь(who, м)) {
            double даль = м.method_5739(who);
            if (даль < ближе) {
               ближе = даль;
               лучший = м;
            }
         }
      }

      this.стережёт = лучший;
      if (лучший != null) {
         this.невидноС = -1L;
      } else if (this.знаетКого(who)) {
         if (this.невидноС < 0L) {
            this.невидноС = this.сейчас;
         }
      } else {
         this.невидноС = -1L;
      }
   }

   private boolean годенСтеречь(BoryaEntity who, class_1308 м) {
      return м.method_5805()
         && !м.method_31481()
         && !м.method_5767()
         && м.method_73183() == who.method_73183()
         && м.method_5739(who) <= 32.0
         && this.знает(м)
         && Sights.видноЧасть(who, м);
   }

   public class_1308 стережёт() {
      return this.стережёт;
   }

   public void стеречь(class_1308 м) {
      this.стережёт = м;
   }

   public interface Голос {
      long mcfriend$звучал();
   }

   public interface Цель {
      boolean mcfriend$наИгрока();

      class_4051 mcfriend$условия();
   }
}
