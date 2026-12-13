package net.donila.friend.task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.debug.ActionLog;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AfterDamage;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AfterDeath;
import net.minecraft.class_124;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1439;
import net.minecraft.class_1548;
import net.minecraft.class_1569;
import net.minecraft.class_1657;
import net.minecraft.class_1665;
import net.minecraft.class_1675;
import net.minecraft.class_1764;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2616;
import net.minecraft.class_3218;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_5134;
import net.minecraft.class_5354;
import net.minecraft.class_1665.class_1666;
import net.minecraft.class_2902.class_2903;

public final class Fight implements Task {
   static final int RANK = 56;
   public static boolean всегда;
   public static final String БЕЗ_ДРАКИ = "mcfriend.без_драки";
   static final float КУЛАК = 2.0F;
   static final double ДОСТАТЬ = 2.6;
   static final int УДАР_КАЖДЫЕ = 12;
   static final int ОТХОД = 8;
   static final double НА_БОРЮ = 16.0;
   public static final double НА_ТЕБЯ = 32.0;
   static final double ДЕРЖИТ = 40.0;
   static final int НЕ_ДОСТАЛ = 200;
   static final int ПОСЛЕ_БРОСИЛ = 100;
   static final int ДЕРЖИТ_БЕЗ_ЦЕЛИ = 30;
   static final int СМЕНА_ЦЕЛИ = 20;
   private static final double ЛУК_БЛИЖЕ = 5.0;
   private static final double ЛУК_ДАЛЬШЕ = 16.0;
   private static final int ЛУК_НАТЯГ = 20;
   private static final int ЛУК_ПАУЗА = 10;
   private static final float ЛУК_РАЗБРОС = 2.0F;
   private static final float ЛУК_УРОН = 3.0F;
   private static final int ВБОК_С_ТИКА = 12;
   private static final int ВБОК_С_ТИКА_НА_СТУПЕНЬКУ = 4;
   private static final int ВБОК_ПОСЛЕ = 5;
   private static final double ВБОК_ПРЯМО = 5.0;
   private static final double ВБОК_ЗА_ТИК = 0.28;
   private static final double ХОД_ЗА_ТИК = 2.158;
   private static final double ЛУК_ВПЕРЁД = 0.5;
   private static final double ЛУК_НИЖЕ_ГЛАЗ = 0.2;
   private static final double ОТСКОК = 8.0;
   private static final int ОТСКОК_ТИКОВ = 30;
   private static final double КРИПЕР_ОПАСНО = 6.0;
   private static final double БЕГОМ_ЗА_ТИК = 0.28;
   private static final int РАЗБЕГ = 3;
   private static final int ЯМА_СМОТРИТ = 6;
   private static final int ЯМА_ВЫШЕ = 2;
   private static final double КРИПЕР_ОТБРОС = 0.5;
   private long отскокДо;
   private static final double ЩИТ_ВБЛИЗИ = 4.0;
   private static final int НЕ_К_ТЕБЕ_ПОСЛЕ = 40;
   static final int ЗАДЕВАЕТ_ОТ = 60;
   static final int ЗАДЕВАЕТ_РАЗБРОС = 40;
   static final int ФРАЗА_НЕ_ЧАЩЕ = 300;
   static final int ФРАЗА_ЧЕРЕЗ = 10;
   static final int ПЕРЕКЛЮЧЕНИЕ = 100;
   static final int ПЕРЕКЛЮЧЕНИЕ_ЗА_СПИНОЙ = 20;
   private static final Map<UUID, BoryaEntity> БОРЯ_БИЛ = new ConcurrentHashMap<>();
   private static final Map<UUID, Float> ТВОЙ_УРОН = new ConcurrentHashMap<>();
   private final Map<UUID, Float> мойУрон = new HashMap<>();
   private final Set<UUID> битые = new HashSet<>();
   private final Set<String> группыБитых = new HashSet<>();
   private UUID отскокСказанПро;
   private UUID щитСказанПро;
   private boolean криперРванул;
   private static final Map<UUID, Long> КРИПЕР_ДРАКИ = new ConcurrentHashMap<>();
   private final Map<UUID, class_1665> летятВБорю = new HashMap<>();
   public static final int ИЗРЕДКА = 3;
   private class_1308 цель;
   private boolean бил;
   private boolean кончилось;
   private long сбилиВ = -1L;
   private long натягиваетС;
   private long готовВ;
   private long послалВ = -4611686018427387904L;
   private class_2338 куда;
   private class_2338 отскокКуда;
   private long отскокВ = -4611686018427387904L;
   private long вбокДо = -4611686018427387904L;
   private int вбокСторона = 1;
   private int отходит;
   private long доставалС = -1L;
   private long неБратьсяДо = -4611686018427387904L;
   private long фразаВ = -4611686018427387904L;
   private long фразаДракиВ = -1L;
   private double труднее = Double.MAX_VALUE;
   private boolean изЗаСпины;
   private long бежитЗаСпинуС = -1L;
   private long безЦелиС = -1L;
   private long задетьВ = -1L;
   private class_1309 наКого;
   private long переключилВ = -4611686018427387904L;
   private long сменилЦельВ = -4611686018427387904L;
   private int ударов;
   private boolean доСмерти;
   static final double ОТБИВАЕТСЯ_БЛИЖЕ = 8.0;
   private static final double МИМО_РЯДОМ = 2.5;
   private static final double ТОЛПА_СЧИТАЕТ = 8.0;
   private static final double ТОЛПА_ДЕРЖИТ = 2.0;
   private static final double ТОЛПА_ДВИЖЕТСЯ = 0.02;
   private static final int ТОЛПА_ЖДЁТ = 60;
   private long толпаЖдётС = -1L;
   private static final double СПЕРЕДИ_УГОЛ = 70.0;
   private static final double СПЕРЕДИ_СЧИТАЕТ = 10.0;
   private static final double СПЕРЕДИ_ЗА_ЩИТОМ = 2.5;
   private static final int СПЕРЕДИ_ТИКОВ = 60;
   private long спередиС = -1L;
   private long спередиНеДо = -4611686018427387904L;
   private static final double ДОСТАТЬ_СВЕРХУ = 3.0;
   private static final double ПРЫЖОК_ЗАПАС = 0.15;
   private static final int ПРОМАХ_БЕЗ_ПРЫЖКА = 20;
   private static final float В_ПРЫЖКЕ = 1.5F;
   private static final int ПРЫЖОК_ТИКОВ = 16;
   private static final int ПРЫЖОК_ДО_СПУСКА = 6;
   private static final int ПРЫЖОК_ДО_ЗЕМЛИ = 12;
   private long прыгнулВ = -1L;
   private long безПрыжкаДо = -4611686018427387904L;
   private class_2338 прыгнулНа = class_2338.field_10980;
   static final int ОПЫТ_ГОЛЕМ = 5;

   private void побил(class_1308 м) {
      this.битые.add(м.method_5667());
      this.группыБитых.add(Enemies.группа(м));
   }

   private void забытьБитых() {
      this.битые.clear();
      this.группыБитых.clear();
   }

   public static boolean ждалВзрыва(class_1297 кто, long когда) {
      Long был = кто == null ? null : КРИПЕР_ДРАКИ.get(кто.method_5667());
      return был != null && когда - был <= 100L;
   }

   boolean доСмерти() {
      return this.доСмерти;
   }

   public static void register() {
      OwnerCombat.register();
      ServerLivingEntityEvents.AFTER_DAMAGE.register((AfterDamage)(кто, откуда, база, сколько, блок) -> {
         if (кто instanceof class_1308 && откуда.method_5529() instanceof class_1657) {
            if (ТВОЙ_УРОН.size() > 256) {
               ТВОЙ_УРОН.clear();
            }

            ТВОЙ_УРОН.merge(кто.method_5667(), сколько, Float::sum);
         }
      });
      ServerLivingEntityEvents.AFTER_DEATH.register((AfterDeath)(кто, откуда) -> {
         if (кто instanceof class_1308 м) {
            BoryaEntity боря = БОРЯ_БИЛ.remove(м.method_5667());
            if (откуда.method_5529() instanceof BoryaEntity helper && helper.tasks().current() instanceof OwnerCombat && м instanceof class_1569) боря=helper;
            ТВОЙ_УРОН.remove(м.method_5667());
            if (боря != null && боря.method_5805()) {
               try (var progress = net.donila.friend.skills.WorldSkills.forCat(боря)) {
                  опыт(боря, м);
               }
            }
         }
      });
   }

   private static void опыт(BoryaEntity who, class_1308 м) {
      int вес = м instanceof class_1439 ? 5 : (int)Math.min(Уверенность.вес(м, Снаряжение.незеритВесь(who)), 50.0);
      int уровень = FightProgress.добавитьОпыт(вес);
      McFriend.LOGGER
         .info(
            "Боря: опыт боя +{} за {}, теперь {}/{}, уровень {}",
            new Object[]{вес, м.method_5477().getString(), FightProgress.опыт(), FightProgress.нужноОпыта(), FightProgress.уровень()}
         );
      if (уровень > 0 && who.method_73183() instanceof class_3218 мир) {
         мир.method_14199(class_2398.field_11211, false, false, who.method_23317(), who.method_23318() + 1.0, who.method_23321(), 40, 0.5, 0.9, 0.5, 0.05);
         who.показалУровень();

         for (class_1657 игрок : мир.method_18456()) {
            if (игрок.method_5739(who) <= 32.0 && who.allowsCompanionUse(игрок)) {
               игрок.method_7353(class_2561.method_43469("mcfriend.fight.level", new Object[]{уровень}), true);
               net.donila.friend.port.PlayerSounds.play(игрок, class_3417.field_26980, class_3419.field_15248, 1.0F, 1.0F);
               net.donila.friend.port.PlayerSounds.play(игрок, (class_3414)class_3417.field_14793.comp_349(), class_3419.field_15248, 0.8F, 1.0F);
               игрок.method_7353(
                  class_2561.method_43469("mcfriend.fight.level_chat", new Object[]{уровень, class_2561.method_43472("key.mcfriend.skills")})
                     .method_27692(class_124.field_1060),
                  false
               );
            }
         }
      }
   }

   @Override
   public String name() {
      return "дерётся";
   }

   @Override
   public int rank() {
      return 56;
   }

   @Override
   public String doing() {
      return this.цель == null ? "" : this.цель.method_5477().getString();
   }

   private static boolean наНегоВПути(BoryaEntity who) {
      class_1308 м = who.враги().нацелился(who);
      return м == null || !(м.method_5739(who) <= 8.0) && who.field_6235 <= 0 ? who.field_6235 > 0 && who.method_6065() instanceof class_1569 : true;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (this.изЗаСпины && !(who.tasks().current() instanceof Fight) && злыхНет(who)) {
         this.изЗаСпины = false;
         this.бежитЗаСпинуС = -1L;
         this.труднее = Double.MAX_VALUE;
         this.забытьБитых();
      }

      if (!this.изЗаСпины && Foe.бежитКТебе(who)) {
         this.изЗаСпины = true;
         this.бежитЗаСпинуС = who.method_73183().method_75260();
      }

      this.считатьЗаСпиной(who);
      boolean загнан = Foe.загнан(who);
      if ((всегда || OpenSkills.бой())
         && !who.method_5752().contains("mcfriend.без_драки")
         && who.method_5805()
         && !who.погиб()
         && !who.method_6113()
         && !who.ordered()
         && (загнан || !Tiredness.устал(who) && who.method_73183().method_75260() >= this.неБратьсяДо && (!who.вПутиДомой() || наНегоВПути(who)))
         && who.нораОткрыть().isEmpty()) {
         if (who.tasks().current() instanceof Foe foe && foe.укрылся()) {
            return false;
         } else {
            class_1308 м = this.кого(who);
            if (м != null && загнан) {
               McFriend.LOGGER.info("Боря: ни убежать, ни зарыться — дерусь до конца");
               this.доСмерти = true;
               return true;
            } else {
               boolean берётся = м != null && Foe.можноВДраку(who, м) && Уверенность.осилит(who, м) && !раненНаТебе(who, м);
               if (!берётся && м != null && this.цель != null && who.method_73183().method_75260() - this.сбилиВ <= 1L) {
                  this.бросил(who, this.цель, true);
               }

               return берётся;
            }
         }
      } else {
         return false;
      }
   }

   private void считатьЗаСпиной(BoryaEntity who) {
      if (this.бежитЗаСпинуС >= 0L) {
         long сейчас = who.method_73183().method_75260();
         if (Foe.заСпиной(who)) {
            this.бежитЗаСпинуС = -1L;
            this.неБратьсяДо = сейчас + 100L;
         } else if (Foe.бежитКТебе(who)) {
            this.неБратьсяДо = сейчас + 100L;
         } else if (сейчас - this.бежитЗаСпинуС > 40L) {
            this.бежитЗаСпинуС = -1L;
         }
      }
   }

   static boolean возьмётся(BoryaEntity who, class_1308 м) {
      return (всегда || OpenSkills.бой())
         && !who.method_5752().contains("mcfriend.без_драки")
         && who.method_5805()
         && !who.погиб()
         && !who.method_6113()
         && !who.ordered()
         && !Tiredness.устал(who)
         && who.нораОткрыть().isEmpty()
         && Уверенность.осилит(who, м)
         && !раненНаТебе(who, м)
         && !who.вПутиДомой();
   }

   private static boolean раненНаТебе(BoryaEntity who, class_1308 м) {
      return who.ранен() && Threat.наКого(м) instanceof class_1657 && Уверенность.вплотную(м);
   }

   private class_1308 кого(BoryaEntity who) {
      Enemies враги = who.враги();
      if (this.цель != null && this.цель.method_5805() && this.цель.method_73183() == who.method_73183() && this.цель.method_5739(who) <= 40.0) {
         long сейчас = who.method_73183().method_75260();
         class_1308 ближе = this.ближеЦели(who, враги, сейчас);
         if (ближе != null) {
            return ближе;
         }

         if (this.бил || Threat.наКого(this.цель) != null) {
            this.безЦелиС = -1L;
            return this.цель;
         }

         if (this.безЦелиС < 0L) {
            this.безЦелиС = сейчас;
         }

         if (сейчас - this.безЦелиС <= 30L) {
            return this.цель;
         }
      }

      class_1308 наБорю = враги.нацелился(who);
      if (наБорю != null && наБорю.method_5739(who) <= 16.0 && (this.бил || враги.видит(наБорю) || наБорю.method_5739(who) < 4.0)) {
         return наБорю;
      } else if (who.вПутиДомой()
         && who.field_6235 > 0
         && who.method_6065() instanceof class_1308 ударил
         && Enemies.злой(ударил)
         && ударил.method_5739(who) <= 16.0) {
         return ударил;
      } else {
         class_1657 ты = who.method_73183().method_18460(who, 32.0);
         if (ты != null && !ты.method_7325()) {
            class_1308 наТебя = враги.наТебя(ты);
            if (наТебя == null || !this.бил && !враги.видит(наТебя)) {
               return ты.method_6052() instanceof class_1308 бьёшь
                     && бьёшь.method_5805()
                     && Enemies.злой(бьёшь)
                     && враги.видит(бьёшь)
                     && ты.field_6012 - ты.method_6083() <= 60
                  ? бьёшь
                  : null;
            } else {
               return наТебя;
            }
         } else {
            return null;
         }
      }
   }

   private class_1308 ближеЦели(BoryaEntity who, Enemies враги, long сейчас) {
      if (сейчас - this.сменилЦельВ < 20L) {
         return null;
      } else {
         class_1308 наБорю = враги.нацелился(who);
         if (наБорю != null && наБорю != this.цель && !(наБорю.method_5739(who) > 16.0) && (this.бил || враги.видит(наБорю) || наБорю.method_5739(who) < 4.0)) {
            return наБорю.method_5739(who) < this.цель.method_5739(who) ? наБорю : null;
         } else {
            return null;
         }
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.кончилось = false;
      this.отходит = 0;
      this.куда = null;
      this.доставалС = -1L;
      boolean свежая = !this.бил && !this.изЗаСпины;
      if (свежая) {
         this.труднее = Double.MAX_VALUE;
         this.забытьБитых();
      }

      who.дерётся(true);
      who.безЛопаты(true);
      class_1308 м = this.кого(who);
      if (м == null) {
         this.кончилось = true;
      } else {
         if (свежая) {
            who.снаряжение().достатьМеч(who, м);
         } else {
            who.снаряжение().вернутьМеч(who, м);
         }

         long сейчас = who.method_73183().method_75260();
         if (м != this.цель) {
            this.сНовым(who, м);
         }

         if (!this.изЗаСпины && сейчас - this.фразаВ >= 300L) {
            this.фразаДракиВ = сейчас + 10L;
         }
      }
   }

   private void передДракой(BoryaEntity who, class_1308 м, long сейчас) {
      if (this.фразаДракиВ >= 0L && сейчас >= this.фразаДракиВ) {
         this.фразаДракиВ = -1L;
         if (!this.бил) {
            this.фразаВ = сейчас;
            boolean наТебе = Threat.наКого(м) instanceof class_1657;
            McFriend.LOGGER
               .info(
                  "Боря: дерусь — {} в {} бл, {}, сумма {} из {}",
                  new Object[]{
                     м.method_5477().getString(),
                     String.format(Locale.ROOT, "%.1f", м.method_5739(who)),
                     наТебе ? "на тебе, помогаю" : "на мне",
                     String.format(Locale.ROOT, "%.1f", Уверенность.сумма(who, м)),
                     String.format(Locale.ROOT, "%.1f", Уверенность.запас(who))
                  }
               );
            if (наТебе) {
               this.помочь(who, м);
            } else {
               Remark.сказать(who, Lines.БОЙ_ДЕРУСЬ, this, Уверенность.метки(who, м));
            }
         }
      }
   }

   private void помочь(BoryaEntity who, class_1308 м) {
      Set<String> метки = Уверенность.метки(who, м);
      List<String> точнее = new ArrayList<>();
      if (метки.contains("много")) {
         точнее.add("много");
      }

      for (String примета : Enemies.ПРИМЕТЫ) {
         if (метки.contains(примета)) {
            точнее.add(примета);
         }
      }

      String группа = Enemies.группа(м);
      if (!группа.isEmpty()) {
         точнее.add(группа);
      }

      for (String метка : точнее) {
         if (Lines.сМеткой(Lines.БОЙ_ПОМОГАЮ, метка)) {
            Remark.сказать(who, Lines.БОЙ_ПОМОГАЮ, this, метки, Set.of(метка));
            return;
         }
      }

      Set<String> общие = new HashSet<>(метки);
      общие.removeAll(Enemies.ГРУППЫ);
      общие.removeAll(Enemies.ПРИМЕТЫ);
      общие.remove("много");
      Remark.сказать(who, Lines.БОЙ_ПОМОГАЮ, this, общие);
   }

   static float силаОхоты(BoryaEntity who, class_1308 м) {
      double сумма = Уверенность.сумма(who, м);
      return сумма <= 0.0 ? 1.0F : (float)class_3532.method_15350(Уверенность.запас(who, Уверенность.стрелкиВСчёте(who, м), м) / сумма - 1.0, 0.0, 1.0);
   }

   static boolean бьёт(BoryaEntity who, class_1308 м) {
      return who.tasks().current() instanceof Fight драка && драка.цель == м;
   }

   private void сНовым(BoryaEntity who, class_1308 м) {
      this.цель = м;
      this.сменилЦельВ = who.method_73183().method_75260();
      who.eyes().стеречь(м);
      this.безЦелиС = -1L;
      this.наКого = Threat.наКого(м);
      this.переключилВ = -4611686018427387904L;
      who.враги().заметил(м);
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончилось) {
         long тик = who.method_73183().method_75260();
         if (this.цель instanceof class_1548 крипер) {
            if (!крипер.method_5805() && крипер.method_6032() > 0.0F && !this.криперРванул) {
               this.рванул(who, крипер, тик);
            } else if (крипер.method_5805()) {
               КРИПЕР_ДРАКИ.put(крипер.method_5667(), тик);
            }
         }

         if (тик % 200L == 0L) {
            КРИПЕР_ДРАКИ.values().removeIf(когда -> тик - когда > 200L);
         }

         this.мимо(who);
         class_1308 м = this.кого(who);
         if (м == null) {
            this.победил(who);
         } else if (this.доСмерти || Уверенность.осилит(who, м) && !Tiredness.устал(who) && !раненНаТебе(who, м)) {
            if (м != this.цель) {
               this.сНовым(who, м);
            }

            long сейчас = who.method_73183().method_75260();
            if (this.прыгнулВ >= 0L && who.method_24828() && сейчас - this.прыгнулВ > 2L) {
               this.прыгнулВ = -1L;
               this.безПрыжкаДо = сейчас + 20L;
            }

            who.охотаСила(силаОхоты(who, м));
            who.eyes().бой(17);
            this.передДракой(who, м, сейчас);
            this.труднее = Math.min(this.труднее, Уверенность.сильнее(who, м));
            who.снаряжение().дерётся(who);
            this.вражда(who, м, сейчас);
            who.eyes().смотреть(м);
            who.враги().стеречь(м);
            Lines.Фраза фраза = who.bubble().фразаСейчас();
            if (фраза != null && фраза.пятится() && who.bubble().моя(this) && м instanceof class_1548 && Enemies.шипит(м) && who.method_5739(м) < 6.0) {
               McFriend.LOGGER.info("Боря: крипер зашипел — «{}» обрываю", фраза.текст());
               who.bubble().замолчать();
               фраза = null;
            }

            if (фраза != null && фраза.пятится() && who.bubble().моя(this)) {
               if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
                  who.stop();
               }

               Fear.шагНазад(who, м);
            } else {
               double даль = this.прыгнулВ >= 0L && !who.method_24828() ? поЗемле(who, м) : who.method_5739(м);
               if (!this.луком(who, м, даль, сейчас)) {
                  if (!(м instanceof class_1548 криперx && this.сКрипером(who, криперx, даль, сейчас))) {
                     if (!this.уклоняется(who, м, сейчас)) {
                        if (!this.держатьСпереди(who, м, сейчас)) {
                           if (!this.вТолпе(who, м, даль, сейчас)) {
                              if (!(даль > (this.прыгнулВ >= 0L && !who.method_24828() ? 3.0 : 2.6)) && who.method_6057(м)) {
                                 this.доставалС = -1L;
                                 if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
                                    who.stop();
                                 }

                                 this.куда = null;
                                 if (!this.задел(who, м, сейчас)) {
                                    if (арбалет(м)
                                       && (целится(м) || летит(who, м))
                                       && наБорю(who, м)
                                       && Снаряжение.умеетЩит(who)
                                       && who.снаряжение().достатьЩит(who)) {
                                       who.поднятьЩит();
                                    } else if (this.прыгнулВ < 0L || !this.вПрыжке(who, м, сейчас)) {
                                       if (сейчас < this.готовВ - 6L || !this.прыгнуть(who, м, сейчас)) {
                                          if (сейчас >= this.готовВ) {
                                             who.опуститьЩит();
                                             this.ударить(who, м, сейчас, падает(who));
                                          } else {
                                             if (Снаряжение.умеетЩит(who) && наБорю(who, м) && who.снаряжение().достатьЩит(who)) {
                                                who.поднятьЩит();
                                             } else {
                                                who.опуститьЩит();
                                             }

                                             if (this.отходит > 0) {
                                                this.отходит--;
                                                Fear.шагНазад(who, м);
                                             }
                                          }
                                       }
                                    }
                                 }
                              } else if (this.прыгнулВ >= 0L
                                 || м instanceof class_1548
                                 || сейчас < this.готовВ - 6L
                                 || !who.method_6057(м)
                                 || !this.прыгнуть(who, м, сейчас)) {
                                 this.подойти(who, м, сейчас);
                              }
                           }
                        }
                     }
                  }
               }
            }
         } else {
            this.бросил(who, м, false);
         }
      }
   }

   private boolean луком(BoryaEntity who, class_1308 м, double даль, long сейчас) {
      boolean рванёт = м instanceof class_1548 && Enemies.шипит(м) && даль < 6.0;
      if (!(даль < 5.0) && !(даль > 16.0) && !рванёт && Снаряжение.умеетЛук(who) && who.method_6057(м) && !наЛинии(who, м)) {
         who.снаряжение().достатьЛук(who);
         if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
            who.stop();
         }

         this.куда = null;
         this.доставалС = -1L;
         if ((целится(м) || летит(who, м)) && наБорю(who, м) && Снаряжение.умеетЩит(who) && who.снаряжение().достатьЩит(who)) {
            who.поднятьЩит();
            return true;
         } else {
            who.опуститьЩит();
            if (!who.method_6115()) {
               if (сейчас >= this.готовВ && !who.снаряжение().лукТолькоВзял(who)) {
                  who.method_6019(class_1268.field_5808);
                  this.натягиваетС = сейчас;
               }
            } else if (сейчас - this.натягиваетС >= 20L) {
               this.выстрел(who, м, сейчас);
            }

            return true;
         }
      } else {
         if (who.method_6115() && who.method_6030().method_31574(class_1802.field_8102)) {
            who.method_6021();
         }

         who.снаряжение().убратьЛук(who, м);
         return false;
      }
   }

   private boolean сКрипером(BoryaEntity who, class_1548 крипер, double даль, long сейчас) {
      if (даль <= 2.6 && сейчас >= this.готовВ && сейчас >= this.отскокДо && who.method_6057(крипер)) {
         who.опуститьЩит();
         return false;
      } else if (Enemies.шипит(крипер) && даль < 6.0) {
         if (!успеет(who, крипер) && Снаряжение.умеетЩит(who) && who.снаряжение().достатьЩит(who)) {
            if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
               who.stop();
            }

            Fear.телом(who, крипер);
            who.поднятьЩит();
            if (!крипер.method_5667().equals(this.щитСказанПро)) {
               this.щитСказанПро = крипер.method_5667();
               Remark.сказать(who, Lines.БОЙ_КРИПЕР_ЩИТ, this);
            }

            return true;
         } else {
            who.опуститьЩит();
            this.отскочить(who, крипер, сейчас);
            this.отскокСказать(who, крипер);
            return true;
         }
      } else if (сейчас < this.отскокДо) {
         who.опуститьЩит();
         this.отскочить(who, крипер, сейчас);
         if (Enemies.шипит(крипер)) {
            this.отскокСказать(who, крипер);
         }

         return true;
      } else {
         return false;
      }
   }

   private void отскокСказать(BoryaEntity who, class_1548 крипер) {
      if (!крипер.method_5667().equals(this.отскокСказанПро)) {
         this.отскокСказанПро = крипер.method_5667();
         Remark.сказать(who, Lines.БОЙ_КРИПЕР_ОТСКОК, this);
      }
   }

   private void рванул(BoryaEntity who, class_1548 крипер, long сейчас) {
      this.криперРванул = true;
      boolean задело = сейчас - who.взрывомВ() <= 5L;
      McFriend.LOGGER.info("Боря: крипер рванул, {}", задело ? "задело" : "цел");
      Remark.сказать(who, задело ? Lines.БОЙ_КРИПЕР_ЗАДЕЛО : Lines.БОЙ_КРИПЕР_ЦЕЛ, this);
   }

   public static void рванулЗадело(BoryaEntity who) {
      McFriend.LOGGER.info("Боря: крипер рванул, задело");
      Remark.сказать(who, Lines.БОЙ_КРИПЕР_ЗАДЕЛО, null);
   }

   private void мимо(BoryaEntity who) {
      class_243 грудь = who.method_73189().method_1031(0.0, who.method_17682() * 0.5, 0.0);

      for (class_1665 стрела : who.method_73183()
         .method_8390(
            class_1665.class, who.method_5829().method_1014(24.0), с -> с.method_5805() && с.method_24921() instanceof class_1308 м && Enemies.злой(м)
         )) {
         class_243 скорость = стрела.method_18798();
         if (скорость.method_1027() > 0.25 && скорость.method_1026(грудь.method_1020(стрела.method_73189())) > 0.0) {
            this.летятВБорю.putIfAbsent(стрела.method_5667(), стрела);
         }
      }

      Iterator<class_1665> и = this.летятВБорю.values().iterator();

      while (и.hasNext()) {
         class_1665 стрелаx = и.next();
         class_243 скорость = стрелаx.method_18798();
         boolean летит = стрелаx.method_5805() && скорость.method_1027() > 0.25 && скорость.method_1026(грудь.method_1020(стрелаx.method_73189())) > 0.0;
         if (!летит) {
            и.remove();
            if (стрелаx.method_5805()
               && стрелаx.method_73189().method_1022(грудь) <= 2.5
               && !who.стрелаПопала(стрелаx.method_5667())
               && who.method_59922().method_43048(3) == 0) {
               McFriend.LOGGER.info("Боря: стрела мимо");
               Remark.сказать(who, Lines.БОЙ_МИМО, this);
            }
         }
      }
   }

   private void отскочить(BoryaEntity who, class_1308 от, long сейчас) {
      class_2338 цель = who.цельХода();
      boolean бежитТуда = this.отскокКуда != null && this.отскокКуда.equals(цель) && (who.ищетДорогу() || !who.getRoute().isEmpty());
      if (!бежитТуда || !(цель.method_10262(от.method_24515()) > who.method_24515().method_10262(от.method_24515()))) {
         if (this.отскокКуда == null || сейчас - this.отскокВ >= 10L) {
            this.куда = Foe.прочьОт(who, от, 8.0, 0);
            if (this.куда == null) {
               double прочьX = who.method_23317() - от.method_23317();
               double прочьZ = who.method_23321() - от.method_23321();
               double даль = Math.max(0.01, Math.hypot(прочьX, прочьZ));
               int x = class_3532.method_15357(who.method_23317() + прочьX / даль * 8.0);
               int z = class_3532.method_15357(who.method_23321() + прочьZ / даль * 8.0);
               this.куда = new class_2338(x, who.method_73183().method_8624(class_2903.field_13203, x, z), z);
            }

            this.послалВ = сейчас;
            this.отскокВ = сейчас;
            who.hurry(true);
            who.sendTo(this.куда);
            this.отскокКуда = who.цельХода();
            ActionLog.отскок(who, от, this.куда);
         }
      }
   }

   private static boolean целится(class_1308 м) {
      if (!Enemies.стрелок(м)) {
         return false;
      } else {
         return арбалет(м) ? заряжен(м) : м.method_6115() && м.method_6048() >= 6;
      }
   }

   static boolean арбалет(class_1308 м) {
      return м.method_6047().method_7909() instanceof class_1764 || м.method_6079().method_7909() instanceof class_1764;
   }

   static boolean заряжен(class_1308 м) {
      return class_1764.method_7781(м.method_6047()) || class_1764.method_7781(м.method_6079());
   }

   private static boolean наБорю(BoryaEntity who, class_1308 м) {
      return Threat.наКого(м) == who;
   }

   private static boolean летит(BoryaEntity who, class_1308 стрелок) {
      class_243 грудь = who.method_73189().method_1031(0.0, who.method_17682() * 0.5, 0.0);

      for (class_1665 стрела : who.method_73183()
         .method_8390(class_1665.class, who.method_5829().method_1014(24.0), с -> с.method_5805() && с.method_24921() == стрелок)) {
         class_243 скорость = стрела.method_18798();
         if (скорость.method_1027() > 0.25 && скорость.method_1026(грудь.method_1020(стрела.method_73189())) > 0.0) {
            return true;
         }
      }

      return false;
   }

   static boolean успеет(BoryaEntity who, class_1548 крипер) {
      return успеет(who, крипер, 0);
   }

   private static boolean успеет(BoryaEntity who, class_1548 крипер, int позже) {
      if (вЯме(who, крипер)) {
         return false;
      } else {
         double надо = 6.0 - who.method_5739(крипер);
         if (надо <= 0.0) {
            return true;
         } else {
            double осталось = 30.0 - крипер.method_7003(1.0F) * 28.0;
            return позже + 3 + надо / 0.28 < осталось;
         }
      }
   }

   static boolean вЯме(BoryaEntity who, class_1308 от) {
      double dx = who.method_23317() - от.method_23317();
      double dz = who.method_23321() - от.method_23321();
      double даль = Math.max(0.01, Math.hypot(dx, dz));
      int ноги = who.method_31478();

      for (int шаг = 1; шаг <= 6; шаг++) {
         int x = class_3532.method_15357(who.method_23317() + dx / даль * шаг);
         int z = class_3532.method_15357(who.method_23321() + dz / даль * шаг);
         class_2338 земля = Spots.ground(who.method_73183(), x, z, ноги, 3, 4, who.method_17682());
         if (земля == null || земля.method_10264() - ноги >= 2) {
            return true;
         }
      }

      return false;
   }

   private boolean уклоняется(BoryaEntity who, class_1308 м, long сейчас) {
      if (Enemies.стрелок(м) && !Снаряжение.умеетЩит(who) && наБорю(who, м)) {
         double кX = м.method_23317() - who.method_23317();
         double кZ = м.method_23321() - who.method_23321();
         double даль = Math.max(0.01, Math.hypot(кX, кZ));
         float лицом = (float)(class_3532.method_15349(кZ, кX) * 180.0F / (float)Math.PI) - 90.0F;
         float вперёд = (float)class_3532.method_15350((даль - 5.0) / 4.0, -0.5, 1.0);
         boolean арбалетЗаряжен = арбалет(м) && заряжен(м);
         if (арбалетЗаряжен || м.method_6115() && м.method_6030().method_31574(class_1802.field_8102) && м.method_6048() >= 4) {
            boolean начат = сейчас <= this.вбокДо;
            if (!начат) {
               int сторона = -this.вбокСторона;
               Fight.Бок туда = боком(who, лицом, вперёд, сторона);
               Fight.Бок обратно = боком(who, лицом, вперёд, -сторона);
               if (туда == Fight.Бок.НЕЛЬЗЯ || туда == Fight.Бок.СТУПЕНЬКА && обратно == Fight.Бок.РОВНО) {
                  сторона = -сторона;
               }

               Fight.Бок бок = боком(who, лицом, вперёд, сторона);
               if (бок == Fight.Бок.СТУПЕНЬКА || арбалетЗаряжен || м.method_6048() >= 12) {
                  начат = true;
                  this.вбокСторона = сторона;
                  ActionLog.вбок(
                     who,
                     м,
                     м.method_6048(),
                     бок == Fight.Бок.НЕЛЬЗЯ
                        ? "некуда: по бокам стена, яма или вода"
                        : (сторона > 0 ? "боком влево" : "боком вправо") + (бок == Fight.Бок.СТУПЕНЬКА ? ", на ступеньку" : "")
                  );
               }
            }

            if (начат) {
               this.вбокДо = сейчас + 5L;
            }
         }

         if (сейчас > this.вбокДо) {
            return false;
         } else {
            if (боком(who, лицом, вперёд, this.вбокСторона) == Fight.Бок.НЕЛЬЗЯ) {
               if (боком(who, лицом, вперёд, -this.вбокСторона) == Fight.Бок.НЕЛЬЗЯ) {
                  return false;
               }

               this.вбокСторона = -this.вбокСторона;
            }

            if (who.method_24828() && ступенькаВпереди(who, лицом, вперёд, this.вбокСторона)) {
               who.method_5728(false);
               who.method_5993().method_6233();
            }

            if (who.цельХода() != null || who.ищетДорогу()) {
               who.stop();
            }

            this.куда = null;
            who.method_36456(лицом);
            who.method_5636(лицом);
            who.ходом(вперёд, this.вбокСторона, 0.28 / (2.158 * who.method_45325(class_5134.field_23719)));
            who.опуститьЩит();
            if (даль <= 2.6 && сейчас >= this.готовВ && who.method_6057(м)) {
               this.ударить(who, м, сейчас, падает(who));
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private boolean держатьСпереди(BoryaEntity who, class_1308 м, long сейчас) {
      if (Снаряжение.умеетЩит(who) && сейчас >= this.спередиНеДо) {
         List<class_1308> злые = new ArrayList<>();
         class_1308 ближний = null;

         for (class_1308 з : who.враги().злые()) {
            if (!Enemies.стрелок(з) || !арбалет(з)) {
               double даль = з.method_5739(who);
               if (з.method_5805() && даль <= 10.0 && (наБорю(who, з) || даль <= 4.0)) {
                  злые.add(з);
                  ближний = ближний != null && !(даль < ближний.method_5739(who)) ? ближний : з;
               }
            }
         }

         if (злые.size() < 2) {
            this.спередиС = -1L;
            return false;
         } else {
            double гx = м.method_23317() - who.method_23317();
            double гz = м.method_23321() - who.method_23321();
            double гд = Math.max(0.01, Math.hypot(гx, гz));
            double порог = Math.cos(Math.toRadians(70.0));
            boolean всеСпереди = true;

            for (class_1308 зx : злые) {
               double x = зx.method_23317() - who.method_23317();
               double z = зx.method_23321() - who.method_23321();
               double д = Math.max(0.01, Math.hypot(x, z));
               всеСпереди &= (x * гx + z * гz) / (д * гд) >= порог;
            }

            if (всеСпереди) {
               this.спередиС = -1L;
               return false;
            } else {
               if (this.спередиС < 0L) {
                  this.спередиС = сейчас;
               } else if (сейчас - this.спередиС > 60L) {
                  this.спередиС = -1L;
                  this.спередиНеДо = сейчас + 60L;
                  return false;
               }

               double cx = 0.0;
               double cz = 0.0;

               for (class_1308 зx : злые) {
                  cx += зx.method_23317() / злые.size();
                  cz += зx.method_23321() / злые.size();
               }

               double ux = who.method_23317() - cx;
               double uz = who.method_23321() - cz;
               if (Math.hypot(ux, uz) < 0.5) {
                  ux = who.method_23317() - ближний.method_23317();
                  uz = who.method_23321() - ближний.method_23321();
               }

               double ud = Math.max(0.01, Math.hypot(ux, uz));
               ux /= ud;
               uz /= ud;
               double надо = 0.0;

               for (class_1308 зx : злые) {
                  double вдоль = (зx.method_23317() - cx) * ux + (зx.method_23321() - cz) * uz;
                  double поперёк = Math.abs((зx.method_23317() - cx) * -uz + (зx.method_23321() - cz) * ux);
                  надо = Math.max(надо, вдоль + поперёк / Math.tan(Math.toRadians(60.0)));
               }

               class_2338 туда = class_2338.method_49637(cx + ux * (надо + 1.0), who.method_23318(), cz + uz * (надо + 1.0));
               if (ближний.method_5739(who) <= 2.5 && who.снаряжение().достатьЩит(who)) {
                  who.поднятьЩит();
               } else {
                  who.опуститьЩит();
               }

               if (who.цельХода() != null || who.ищетДорогу()) {
                  who.stop();
               }

               this.куда = null;
               if (!Fear.лицомК(who, м, туда)) {
                  this.спередиС = -1L;
                  this.спередиНеДо = сейчас + 60L;
                  return false;
               } else {
                  if (who.method_5739(м) <= 2.6 && сейчас >= this.готовВ && who.method_6057(м)) {
                     who.опуститьЩит();
                     this.ударить(who, м, сейчас, падает(who));
                  }

                  return true;
               }
            }
         }
      } else {
         return false;
      }
   }

   private boolean вТолпе(BoryaEntity who, class_1308 м, double даль, long сейчас) {
      if (м instanceof class_1548) {
         this.толпаЖдётС = -1L;
         return false;
      } else {
         List<class_1308> злые = new ArrayList<>();
         class_1308 ближний = null;

         for (class_1308 з : who.враги().злые()) {
            if (з.method_5805() && !(з instanceof class_1548) && наБорю(who, з) && з.method_5739(who) <= 8.0) {
               злые.add(з);
               ближний = ближний != null && !(з.method_5739(who) < ближний.method_5739(who)) ? ближний : з;
            }
         }

         if (злые.size() < 2) {
            this.толпаЖдётС = -1L;
            return false;
         } else if (ближний.method_5739(who) < 2.0 && this.отТолпы(who, м, злые, ближний)) {
            if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
               who.stop();
            }

            this.куда = null;
            this.толпаЖдётС = -1L;
            if (даль <= 2.6 && сейчас >= this.готовВ && who.method_6057(м)) {
               who.опуститьЩит();
               this.ударить(who, м, сейчас, падает(who));
            }

            return true;
         } else if (даль <= 2.6) {
            this.толпаЖдётС = -1L;
            return false;
         } else {
            boolean движутся = false;

            for (class_1308 зx : злые) {
               движутся |= !зx.method_5987() && Math.hypot(зx.method_23317() - зx.field_6014, зx.method_23321() - зx.field_5969) > 0.02;
            }

            if (!движутся) {
               this.толпаЖдётС = -1L;
               return false;
            } else {
               if (this.толпаЖдётС < 0L) {
                  this.толпаЖдётС = сейчас;
               }

               if (сейчас - this.толпаЖдётС > 60L) {
                  return false;
               } else {
                  if (who.цельХода() != null || who.ищетДорогу()) {
                     who.stop();
                  }

                  this.куда = null;
                  return true;
               }
            }
         }
      }
   }

   private boolean отТолпы(BoryaEntity who, class_1308 м, List<class_1308> злые, class_1308 ближний) {
      double cx = 0.0;
      double cz = 0.0;

      for (class_1308 з : злые) {
         cx += з.method_23317() / злые.size();
         cz += з.method_23321() / злые.size();
      }

      double ux = who.method_23317() - cx;
      double uz = who.method_23321() - cz;
      if (Math.hypot(ux, uz) < 0.5) {
         ux = who.method_23317() - ближний.method_23317();
         uz = who.method_23321() - ближний.method_23321();
      }

      double ud = Math.max(0.01, Math.hypot(ux, uz));
      class_2338 туда = class_2338.method_49637(who.method_23317() + ux / ud * 2.0, who.method_23318(), who.method_23321() + uz / ud * 2.0);
      return Fear.лицомК(who, м, туда);
   }

   private static Fight.Бок боком(BoryaEntity who, float лицом, float вперёд, int сторона) {
      Fight.Бок итог = Fight.Бок.РОВНО;

      for (int шаг = 1; шаг <= 2; шаг++) {
         class_2338 земля = землёйПоХоду(who, лицом, вперёд, сторона, 0.8 * шаг);
         if (земля == null) {
            return Fight.Бок.НЕЛЬЗЯ;
         }

         if (земля.method_10264() > who.method_31478()) {
            class_2338 над = who.method_24515().method_10086(2);
            if (!Terrain.passable(who.method_73183(), над) || !Terrain.passable(who.method_73183(), над.method_10084())) {
               return Fight.Бок.НЕЛЬЗЯ;
            }

            итог = Fight.Бок.СТУПЕНЬКА;
         }
      }

      return итог;
   }

   private static boolean ступенькаВпереди(BoryaEntity who, float лицом, float вперёд, int сторона) {
      class_2338 земля = землёйПоХоду(who, лицом, вперёд, сторона, 1.4);
      return земля != null && земля.method_10264() == who.method_31478() + 1;
   }

   private static class_2338 землёйПоХоду(BoryaEntity who, float лицом, float вперёд, int сторона, double даль) {
      double sin = class_3532.method_15374(лицом * (float) (Math.PI / 180.0));
      double cos = class_3532.method_15362(лицом * (float) (Math.PI / 180.0));
      double x = сторона * cos - вперёд * sin;
      double z = вперёд * cos + сторона * sin;
      double длина = Math.max(0.01, Math.hypot(x, z));
      class_2338 земля = Spots.ground(
         who.method_73183(),
         class_3532.method_15357(who.method_23317() + x / длина * даль),
         class_3532.method_15357(who.method_23321() + z / длина * даль),
         who.method_31478(),
         2,
         1,
         who.method_17682()
      );
      return земля != null && !Terrain.burning(who.method_73183(), земля) && !Terrain.burning(who.method_73183(), земля.method_10074()) ? земля : null;
   }

   private static boolean наЛинии(BoryaEntity who, class_1308 м) {
      class_243 от = who.method_33571();
      class_243 до = м.method_33571();

      for (class_1657 ты : who.method_73183().method_18456()) {
         if (!ты.method_7325() && мешает(ты, от, до)) {
            return true;
         }
      }

      for (class_1309 кто : who.method_73183()
         .method_8390(
            class_1309.class,
            new class_238(от, до).method_1014(1.0),
            к -> к != who && к != м && к.method_5805() && !(к instanceof class_1657) && !(к instanceof class_1308 моб && Enemies.злой(моб))
         )) {
         if (мешает(кто, от, до)) {
            return true;
         }
      }

      return false;
   }

   private static boolean мешает(class_1309 кто, class_243 от, class_243 до) {
      class_238 кругом = кто.method_5829().method_1014(0.5);
      return кругом.method_1006(от) || кругом.method_992(от, до).isPresent();
   }

   private void выстрел(BoryaEntity who, class_1308 м, long сейчас) {
      who.method_6021();
      this.готовВ = сейчас + 10L;
      class_1799 лук = who.method_6047();
      class_1665 стрела = class_1675.method_18813(who, new class_1799(class_1802.field_8107), 1.0F, лук);
      стрела.field_7572 = Снаряжение.бесконечный(лук) ? class_1666.field_7594 : class_1666.field_7593;
      double кудаX = м.method_23317() - who.method_23317();
      double кудаZ = м.method_23321() - who.method_23321();
      double вдаль = Math.max(0.01, Math.hypot(кудаX, кудаZ));
      стрела.method_24203(who.method_23317() + кудаX / вдаль * 0.5, who.method_23320() - 0.2, who.method_23321() + кудаZ / вдаль * 0.5);
      кудаX = м.method_23317() - стрела.method_23317();
      кудаZ = м.method_23321() - стрела.method_23321();
      стрела.method_7485(кудаX, м.method_23323(0.3333) - стрела.method_23318() + Math.hypot(кудаX, кудаZ) * 0.2, кудаZ, 1.6F, 2.0F);
      who.method_5783(class_3417.field_14600, 1.0F, 1.0F / (who.method_59922().method_43057() * 0.4F + 0.8F));
      who.method_73183().method_8649(стрела);
      Снаряжение.минусСтрела(who, лук);
      лук.method_7970(1, who, class_1304.field_6173);
      if (who.method_6047().method_7960()) {
         McFriend.LOGGER.info("Боря: лук сломался");
         Remark.сказать(who, Lines.БОЙ_СЛОМАЛОСЬ, this, Set.of("лук"));
      } else if (!Снаряжение.естьСтрелы(who)) {
         McFriend.LOGGER.info("Боря: стрелы кончились");
         Remark.сказать(who, Lines.БОЙ_СТРЕЛ_НЕТ, this);
      }

      БОРЯ_БИЛ.put(м.method_5667(), who);
      this.побил(м);
      this.мойУрон.merge(м.method_5667(), 3.0F, Float::sum);
      this.бил = true;
      this.ударов++;
   }

   private void подойти(BoryaEntity who, class_1308 м, long сейчас) {
      if (this.доставалС < 0L) {
         this.доставалС = сейчас;
      }

      if (сейчас - this.доставалС > 200L) {
         McFriend.LOGGER.info("Боря: драка — {} не достать, бросаю", м.method_5477().getString());
         this.неБратьсяДо = сейчас + 100L;
         this.кончилось = true;
      } else {
         class_2338 там = м.method_24515();
         boolean стрелок = Enemies.стрелок(м);
         boolean наНего = наБорю(who, м);
         boolean щит = стрелок && Снаряжение.умеетЩит(who);
         if (щит && наНего && (целится(м) || летит(who, м)) && who.снаряжение().достатьЩит(who)) {
            who.поднятьЩит();
         } else if (!стрелок && наНего && who.method_5739(м) <= 4.0 && Снаряжение.умеетЩит(who) && who.снаряжение().достатьЩит(who)) {
            who.поднятьЩит();
         } else {
            who.опуститьЩит();
         }

         boolean уехал = this.куда == null || там.method_10262(this.куда) > 2.25;
         if (уехал && сейчас - this.послалВ >= 10L) {
            this.послалВ = сейчас;
            this.куда = там;
            who.hurry(true);
            who.догоняет(who.method_5739(м) > 6.0);
            who.sendTo(там);
         }
      }
   }

   private boolean прыгнуть(BoryaEntity who, class_1308 м, long сейчас) {
      if (Снаряжение.умеетПрыжок(who) && сейчас >= this.безПрыжкаДо && who.method_24828() && !who.method_5799() && !who.method_5771() && !who.method_6101()) {
         if (м instanceof class_1548 крипер && Enemies.шипит(крипер) && !успеет(who, крипер, 12)) {
            return false;
         } else {
            double шёл = шёлКБоре(who, м);
            if (!(поЗемле(who, м) - шёл * 6.0 > 2.6) && !достанет(who, м, шагКБоре(who, м, шёл))) {
               for (class_1308 з : who.враги().злые()) {
                  if (з != м && з.method_5805() && наБорю(who, з) && достанет(who, з, шагКБоре(who, з, шёлКБоре(who, з)))) {
                     return false;
                  }
               }

               class_2338 над = who.method_24515().method_10086(2);
               if (Terrain.passable(who.method_73183(), над) && Terrain.passable(who.method_73183(), над.method_10084())) {
                  who.method_5728(false);
                  who.method_18800(0.0, who.method_18798().field_1351, 0.0);
                  this.отходит = 0;
                  who.method_5993().method_6233();
                  this.прыгнулВ = сейчас;
                  this.прыгнулНа = who.method_24515();
                  return true;
               } else {
                  return false;
               }
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private static boolean падает(BoryaEntity who) {
      return Снаряжение.умеетПрыжок(who) && !who.method_24828() && who.method_18798().field_1351 < 0.0 && !who.method_5799() && !who.method_6101();
   }

   private boolean вПрыжке(BoryaEntity who, class_1308 м, long сейчас) {
      if (who.method_24828()) {
         return сейчас - this.прыгнулВ <= 2L;
      } else if (сейчас - this.прыгнулВ > 16L) {
         this.прыгнулВ = -1L;
         return false;
      } else {
         if (сейчас >= this.готовВ && who.method_18798().field_1351 < 0.0 && поЗемле(who, м) <= 3.0 && who.method_6057(м)) {
            who.опуститьЩит();
            this.прыгнулВ = -1L;
            this.ударить(who, м, сейчас, true);
            Fear.назадВПрыжке(who, м, this.прыгнулНа);
         }

         return true;
      }
   }

   private static double шёлКБоре(BoryaEntity who, class_1308 м) {
      double dx = who.method_23317() - м.method_23317();
      double dz = who.method_23321() - м.method_23321();
      double даль = Math.max(0.01, Math.hypot(dx, dz));
      return ((м.method_23317() - м.field_6014) * dx + (м.method_23321() - м.field_5969) * dz) / даль;
   }

   private static double шагКБоре(BoryaEntity who, class_1308 м, double шёл) {
      if (!м.method_5987() && Threat.наКого(м) == who) {
         double скорость = м.method_45325(class_5134.field_23719);
         return Math.max(шёл, 2.158 * скорость * скорость);
      } else {
         return шёл;
      }
   }

   private static boolean достанет(BoryaEntity who, class_1308 м, double шаг) {
      double dx = who.method_23317() - м.method_23317();
      double dz = who.method_23321() - м.method_23321();
      double даль = Math.max(0.01, Math.hypot(dx, dz));
      double сдвиг = Math.max(0.0, Math.min(даль, шаг * 6.0));
      double вбок = Math.sqrt(2.04) - 0.6 + 0.15;
      return м.method_5829().method_989(dx / даль * сдвиг, 0.0, dz / даль * сдвиг).method_1009(вбок, 0.0, вбок).method_994(who.method_5829());
   }

   private static double поЗемле(class_1309 кто, class_1309 до) {
      return Math.hypot(до.method_23317() - кто.method_23317(), до.method_23321() - кто.method_23321());
   }

   private void ударить(BoryaEntity who, class_1308 м, long сейчас, boolean вПрыжке) {
      if (сейчас < this.готовВ) return;
      this.готовВ = сейчас + 12L;
      this.отходит = 8;
      who.method_6104(class_1268.field_5808);
      float было = м.method_6032();
      class_1799 меч = who.method_6047();
      boolean мечом = Снаряжение.ступеньМеча(меч) > 0;
      float сила = мечом ? Снаряжение.урон(меч, м) : 2.0F;
      boolean размах = !вПрыжке && мечом && Снаряжение.умеетРазмах(who);
      БОРЯ_БИЛ.put(м.method_5667(), who);
      boolean крипер = м instanceof class_1548;
      if (крипер) {
         this.отскокДо = сейчас + 30L;
      }

      class_1657 былНа = Threat.наКого(м) instanceof class_1657 на ? на : null;
      boolean попал = м.method_64420(who.method_48923().method_48812(who), вПрыжке ? сила * 1.5F : сила);
      ActionLog.бьёт(who, м, попал, было, м.method_6032(), вПрыжке);
      if (попал) {
         големНаТебе(м, былНа);
      }

      if (попал) {
         if (крипер) {
            м.method_6005(0.5, who.method_23317() - м.method_23317(), who.method_23321() - м.method_23321());
         }

         who.method_6114(м);
         if (вПрыжке && who.method_73183() instanceof class_3218 мир) {
            мир.method_14178().method_18754(who, new class_2616(м, 4));
            who.method_5783(class_3417.field_15016, 1.0F, 1.0F);
         } else {
            who.method_5783(мечом ? class_3417.field_14840 : class_3417.field_14625, 1.0F, 1.0F);
         }

         this.мойУрон.merge(м.method_5667(), Math.max(0.0F, было - м.method_6032()), Float::sum);
         this.побил(м);
         this.бил = true;
         this.ударов++;
         if (размах) {
            this.размах(who, м, сила);
         }

         if (мечом) {
            меч.method_7970(1, who, class_1304.field_6173);
            if (who.method_6047().method_7960()) {
               McFriend.LOGGER.info("Боря: меч сломался");
               Remark.сказать(who, Lines.БОЙ_СЛОМАЛОСЬ, this, Set.of("меч"));
               who.снаряжение().достатьМеч(who, м);
            }
         }
      }
   }

   private void размах(BoryaEntity who, class_1308 м, float сила) {
      boolean задел = false;

      for (class_1308 другой : who.method_73183()
         .method_8390(class_1308.class, м.method_5829().method_1009(1.0, 0.25, 1.0), д -> д != м && д.method_5805() && Enemies.злой(д))) {
         class_1309 на = Threat.наКого(другой);
         if ((на == who || на instanceof class_1657) && !(who.method_5858(другой) > 9.0)) {
            float было = другой.method_6032();
            БОРЯ_БИЛ.put(другой.method_5667(), who);
            class_1657 другойНа = Threat.наКого(другой) instanceof class_1657 тот ? тот : null;
            if (другой.method_64420(who.method_48923().method_48812(who), сила / 2.0F)) {
               големНаТебе(другой, другойНа);
               другой.method_6005(0.4, who.method_23317() - другой.method_23317(), who.method_23321() - другой.method_23321());
               this.мойУрон.merge(другой.method_5667(), Math.max(0.0F, было - другой.method_6032()), Float::sum);
               this.побил(другой);
               задел = true;
            }
         }
      }

      if (задел && who.method_73183() instanceof class_3218 мир) {
         double кудаX = м.method_23317() - who.method_23317();
         double кудаZ = м.method_23321() - who.method_23321();
         double даль = Math.max(0.01, Math.hypot(кудаX, кудаZ));
         who.method_5783(class_3417.field_14706, 1.0F, 1.0F);
         мир.method_14199(class_2398.field_11227, false, false, who.method_23317() + кудаX / даль, who.method_23323(0.5), who.method_23321() + кудаZ / даль, 0, кудаX / даль, 0.0, кудаZ / даль, 0.0);
      }
   }

   private boolean задел(BoryaEntity who, class_1308 м, long сейчас) {
      if (this.бил && Threat.наКого(м) instanceof class_1657 && Уверенность.вплотную(м) && м.method_5996(class_5134.field_23721) != null && !големЦел(м)) {
         if (this.задетьВ < 0L) {
            this.задетьВ = сейчас + 60L + who.method_59922().method_43048(41);
         }

         if (сейчас < this.задетьВ) {
            return false;
         } else {
            this.задетьВ = сейчас + 60L + who.method_59922().method_43048(41);
            float угол = (float)(Math.atan2(who.method_23321() - м.method_23321(), who.method_23317() - м.method_23317()) * 180.0 / Math.PI) - 90.0F;
            м.method_36456(угол);
            м.method_5847(угол);
            м.method_5636(угол);
            м.method_6104(class_1268.field_5808);
            boolean попал = м.method_73183() instanceof class_3218 world && м.method_6121(world, who);
            McFriend.LOGGER
               .info(
                  "Боря: {} на тебе задел меня, попал {}, здоровье {}",
                  new Object[]{м.method_5477().getString(), попал, String.format(Locale.ROOT, "%.1f", who.method_6032())}
               );
            return попал;
         }
      } else {
         return false;
      }
   }

   static boolean големЦел(class_1308 м) {
      return м instanceof class_1439 && м.method_6032() > м.method_6063() / 2.0F;
   }

   private static void големНаТебе(class_1308 м, class_1657 былНа) {
      if (былНа != null && былНа.method_5805() && големЦел(м)) {
         м.method_6015(былНа);
         if (м instanceof class_5354 злится) {
            злится.method_29513(net.minecraft.class_10583.<class_1309>method_73299(былНа));
         }

         м.method_5980(былНа);
      }
   }

   private void вражда(BoryaEntity who, class_1308 м, long сейчас) {
      class_1657 ты = who.method_73183().method_18460(who, 32.0);
      float мой = this.мойУрон.getOrDefault(м.method_5667(), 0.0F);
      float твой = ты == null ? 0.0F : ТВОЙ_УРОН.getOrDefault(м.method_5667(), 0.0F);
      boolean заТобой = this.изЗаСпины && ты != null && ты.method_33190();
      if (мой <= 0.0F && твой <= 0.0F && !заТобой) {
         this.наКого = Threat.наКого(м);
      } else {
         class_1309 должен = (class_1309)(!(твой > мой) && !заТобой ? who : ты);
         if (должен == who && ты != null && големЦел(м)) {
            должен = ты;
         }

         if (заТобой) {
            for (class_1308 другой : who.враги().злые()) {
               if (другой != м && другой.method_5805() && другой.method_5968() == who && Уверенность.вплотную(другой)) {
                  другой.method_5980(ты);
               }
            }
         }

         if (должен != this.наКого) {
            boolean заСпиной = ты != null && who.method_5739(ты) < 3.0;
            if (this.наКого == null || !this.наКого.method_5805() || сейчас - this.переключилВ >= (заСпиной ? 20 : 100)) {
               this.наКого = должен;
               this.переключилВ = сейчас;
            }
         }

         if (this.наКого != null && this.наКого.method_5805() && м.method_5968() != this.наКого) {
            м.method_5980(this.наКого);
         }
      }
   }

   private void победил(BoryaEntity who) {
      this.кончилось = true;
      boolean ещё = this.изЗаСпины && !злыхНет(who);
      double былоТруднее = this.труднее;
      if (this.бил && !this.криперРванул) {
         boolean вместе = this.цель != null && ТВОЙ_УРОН.containsKey(this.цель.method_5667());
         McFriend.LOGGER
            .info(
               "Боря: драка кончилась, ударов {}, злых {}, здоровье {}{}",
               new Object[]{this.ударов, this.битые.size(), String.format(Locale.ROOT, "%.1f", who.method_6032()), вместе ? ", вместе с тобой" : ""}
            );
         Set<String> метки = new HashSet<>();
         метки.add(Уверенность.тон(this.труднее));
         метки.add(this.битые.size() > 1 ? "много злых" : "один злой");
         if (вместе) {
            метки.add("вместе");
         }

         if (this.группыБитых.size() == 1
            && (this.группыБитых.contains("крипер") || this.группыБитых.contains("скелет") || this.группыБитых.contains("ведьма"))) {
            метки.addAll(this.группыБитых);
         }

         if (this.группыБитых.size() == 1 && this.группыБитых.contains("ведьма")) {
            Remark.сказать(who, Lines.БОЙ_ПОБЕДИЛ, this, метки, Set.of("ведьма"));
         } else {
            Remark.сказать(who, Lines.БОЙ_ПОБЕДИЛ, this, метки);
         }
      }

      this.забыть();
      this.изЗаСпины = ещё;
      if (ещё) {
         this.труднее = былоТруднее;
      } else {
         this.забытьБитых();
      }
   }

   private static boolean злыхНет(BoryaEntity who) {
      return who.враги().злые().stream().noneMatch(м -> м.method_5805() && м.method_5739(who) <= 40.0);
   }

   private void бросил(BoryaEntity who, class_1308 м, boolean отУдара) {
      this.кончилось = true;
      long сейчас = who.method_73183().method_75260();
      this.неБратьсяДо = сейчас + 100L;
      this.бежитЗаСпинуС = сейчас;
      Set<String> метки = new HashSet<>(Enemies.про(м));
      метки.add(!отУдара && !(who.method_6032() < who.method_6063() * 0.6F) ? "ещё" : "ранен");
      boolean помогал = this.бил && ТВОЙ_УРОН.containsKey(м.method_5667());
      McFriend.LOGGER
         .info(
            "Боря: бросаю драку — сумма {} из {}, здоровье {}",
            new Object[]{
               String.format(Locale.ROOT, "%.1f", Уверенность.сумма(who, м)),
               String.format(Locale.ROOT, "%.1f", Уверенность.запас(who)),
               String.format(Locale.ROOT, "%.1f", who.method_6032())
            }
         );
      Remark.сказать(who, помогал ? Lines.БОЙ_ИЗВИНИ : Lines.БОЙ_БРОСАЮ, this, метки);
      double былоТруднее = Math.min(this.труднее, Уверенность.сильнее(who, м));
      this.забыть();
      this.труднее = былоТруднее;
      this.изЗаСпины = true;
   }

   private void забыть() {
      this.цель = null;
      this.бил = false;
      this.криперРванул = false;
      this.отскокСказанПро = null;
      this.щитСказанПро = null;
      this.летятВБорю.clear();
      this.труднее = Double.MAX_VALUE;
      this.ударов = 0;
      this.наКого = null;
      this.мойУрон.clear();
      this.задетьВ = -1L;
      this.фразаДракиВ = -1L;
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончилось;
   }

   @Override
   public void end(BoryaEntity who) {
      this.сбилиВ = !this.кончилось && who.tasks().вытесняет() == null ? who.method_73183().method_75260() : -1L;
      this.доСмерти = false;
      if (who.method_6115()) {
         who.method_6021();
      }

      who.дерётся(false);
      who.безЛопаты(false);
      who.hurry(false);
      who.догоняет(false);
      who.eyes().отпустить();
      if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
         who.stop();
      }
   }

   private static enum Бок {
      НЕЛЬЗЯ,
      РОВНО,
      СТУПЕНЬКА;
   }
}
