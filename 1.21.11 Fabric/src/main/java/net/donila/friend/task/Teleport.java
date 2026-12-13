package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Появление;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Terrain;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3532;
import net.minecraft.class_5819;
import net.minecraft.class_2902.class_2903;

public final class Teleport {
   public static final double ДАЛЬ = 60.0;
   public static final double ДАЛЬ_НА_БЕГУ = 20.0;
   public static volatile boolean НА_БЕГУ_ТОЛЬКО_РЯДОМ = true;
   static final double БЕЖИШЬ_ОТ = 4.0;
   static final double БЕЖИШЬ_ДО = 12.0;
   static final double БЕЖИШЬ_ЗА_3С = 15.0;
   static final long НА_БЕГУ_НЕ_ЧАЩЕ = 60L;
   public static final double ДОМОЙ_ДАЛЬ = 120.0;
   private static final int ДОМОЙ_ВОКРУГ = 6;
   static final double БЛИЖЕ = 10.0;
   static final double ДАЛЬШЕ = 16.0;
   static final int ПЕРЕПАД = 4;
   static final double ОБЗОР = 80.0;
   static final int ПРОВЕРЯТЬ = 20;
   private static final int ПОПЫТОК = 32;
   private static final Map<UUID, String> ОТКАЗ = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> ОТКАЗ_В = new ConcurrentHashMap<>();
   static final long ОТКАЗ_РАЗ_В = 200L;
   private static final Map<UUID, ArrayDeque<Teleport.Был>> ТЫ_БЫЛ = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> НА_БЕГУ_В = new ConcurrentHashMap<>();
   static final double ЗА_СПИНУ_НЕ_БЛИЖЕ = 1.5;
   private static final int ЗА_СПИНУ_ОБХОД = 300;
   static final int ВЫБРАТЬСЯ_ОТ = 16;
   static final int ВЫБРАТЬСЯ_ДО = 64;
   static final double ЭКРАН = 40.0;
   public static volatile boolean НЕ_НА_ГЛАЗАХ = true;
   private static final int ОБХОД = 2000;
   private static final int[] ТУДА_И_ОБРАТНО = new int[]{0, 1, -1};
   static final double ВНИЗУ_БЛИЖЕ = 3.0;
   static final double ВНИЗУ_ДАЛЬШЕ = 7.5;

   static boolean держитсяРядом(BoryaEntity who) {
      return !НА_БЕГУ_ТОЛЬКО_РЯДОМ || who.switched("ходить за мной") || Появление.первыеДни(who.method_73183()) || who.шахта().сам().тренировочнаяНочь(who);
   }

   private Teleport() {
   }

   public static void tick(BoryaEntity who) {
      if (who.field_6012 % 20 == 0
         && who.method_73183() instanceof class_3218 мир
         && !who.ordered()
         && !who.method_6113()
         && !who.кровать().несёт()
         && !окноОткрыто(who)) {
         if (Sleep.ночь(мир)) {
            who.кровать().проверить(who);
         }

         if (!Sleep.пораСпать(who)) {
            Task дело = who.tasks().current();
            class_1657 ты = мир.method_8604(
               who.method_23317(), who.method_23318(), who.method_23321(), -1.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805()
            );
            boolean неДойти = дело instanceof Follow следом && следом.неДойти(who);
            boolean бежишь = ты != null && тыБежишь(who, мир, ты);
            boolean наБегу = бежишь
               && !неДойти
               && держитсяРядом(who)
               && who.method_5739(ты) > 20.0
               && who.method_5739(ты) <= 60.0
               && наБегуМожно(who, мир, ты, дело instanceof Follow);
            if (ты != null && (!(who.method_5739(ты) <= 60.0) || неДойти || наБегу)) {
               if (дело != null && !(дело instanceof NothingToDo) && !(дело instanceof Follow)) {
                  отказ(who, мир, "занят делом «" + дело.name() + "»");
               } else if (who.уДома()) {
                  отказ(who, мир, "живёт у дома без тебя");
               } else if (who.свояШахта().вПоходе()) {
                  отказ(who, мир, "в походе в свою шахту");
               } else if (who.шахта().нельзяЗаТобой()) {
                  отказ(who, мир, "ты в шахте, ему туда нельзя — ждёт, пока выйдешь");
               } else if (who.пешкомПослеСмерти()) {
                  if (неДойти && !who.естьКирка() && Where.подЗемлёй(мир, who.method_24515())) {
                     int x = who.method_31477();
                     int z = who.method_31479();
                     мир.method_8497(x >> 4, z >> 4);
                     class_2338 над = new class_2338(x, мир.method_8624(class_2903.field_13203, x, z), z);
                     if (наверх(who, над)) {
                        who.tasks().прервать(who, "наверх после твоей смерти");
                        McFriend.LOGGER.info("Боря: после твоей смерти под землёй дороги нет, кирки нет — наверх над собой, дальше пешком");
                     } else {
                        отказ(who, мир, "после смерти под землёй без кирки — наверху над ним места не нашлось");
                     }
                  } else {
                     отказ(who, мир, "после твоей смерти — пешком, пока не ближе 60");
                  }
               } else if (who.погода().вУкрытии()) {
                  отказ(who, мир, "в укрытии от дождя");
               } else if (!who.былРядом() && !who.шахта().можноПрыгнуть(who)) {
                  отказ(who, мир, "рядом с тобой не был — сперва дойдёт сам");
               } else if (видишь(ты, who.method_73189(), who.method_17682())) {
                  отказ(who, мир, "ты смотришь в его сторону");
               } else {
                  boolean тыПодЗемлёй = Теснота.подЗемлёй(мир, ты.method_24515());
                  if (тыПодЗемлёй && !OpenSkills.шахта()) {
                     отказ(who, мир, "ты под землёй, а навыка «Шахта» нет");
                  } else {
                     class_2338 куда = неДойти ? кТебе(мир, who, ты) : куда(мир, who, ты);
                     if (куда == null && !неДойти && тыПодЗемлёй) {
                        куда = кТебе(мир, who, ты);
                     }

                     if (куда == null) {
                        отказ(who, мир, "места рядом с тобой, где ты не видишь, не нашлось");
                     } else {
                        double было = who.method_5739(ты);
                        who.tasks().прервать(who, "телепорт к тебе");
                        who.stop();
                        who.method_5859(куда.method_10263() + 0.5, Terrain.footHeight(мир, куда), куда.method_10260() + 0.5);
                        who.method_18799(class_243.field_1353);
                        who.method_38785();
                        if (наБегу) {
                           НА_БЕГУ_В.put(who.method_5667(), мир.method_75260());
                        }

                        McFriend.LOGGER
                           .info(
                              "Боря: {} — был в {} бл, стал в {} бл, {}",
                              new Object[]{
                                 неДойти ? "дороги нет, телепорт к тебе" : (наБегу ? "ты бежишь, телепорт к тебе" : "телепорт к тебе"),
                                 String.format("%.0f", было),
                                 String.format("%.1f", who.method_5739(ты)),
                                 куда.method_23854()
                              }
                           );
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean поближе(BoryaEntity who, class_1657 ты) {
      if (who.method_73183() instanceof class_3218 мир
         && ты != null
         && ты.method_73183() == мир
         && !видишь(ты, who.method_73189(), who.method_17682())
         && !who.шахта().нельзяЗаТобой()
         && !who.пешкомПослеСмерти()
         && !окноОткрыто(who)) {
         class_2338 куда = куда(мир, who, ты);
         if (куда == null && Теснота.подЗемлёй(мир, ты.method_24515())) {
            if (!OpenSkills.шахта()) {
               отказ(who, мир, "поближе: ты под землёй, а навыка «Шахта» нет");
               return false;
            }

            куда = кТебе(мир, who, ты);
         }

         if (куда == null) {
            отказ(who, мир, "поближе: места рядом с тобой, где ты не видишь, не нашлось");
            return false;
         } else {
            double было = who.method_5739(ты);
            who.stop();
            who.method_5859(куда.method_10263() + 0.5, Terrain.footHeight(мир, куда), куда.method_10260() + 0.5);
            who.method_18799(class_243.field_1353);
            who.method_38785();
            McFriend.LOGGER
               .info(
                  "Боря: поближе к тебе по делу — был в {} бл, стал в {} бл, {}",
                  new Object[]{String.format("%.0f", было), String.format("%.1f", who.method_5739(ты)), куда.method_23854()}
               );
            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean заСпину(BoryaEntity who, class_1657 ты, double радиус) {
      if (who.method_73183() instanceof class_3218 мир
         && ты != null
         && !видишь(ты, who.method_73189(), who.method_17682())
         && !who.пешкомПослеСмерти()
         && !окноОткрыто(who)) {
         double рост = who.method_17682();
         class_2338 от = Terrain.footing(мир, ты.method_24515(), рост);
         if (!Terrain.standable(мир, от, рост)) {
            return false;
         } else {
            class_243 взгляд = ты.method_5828(1.0F);
            double вперёдX = взгляд.field_1352;
            double вперёдZ = взгляд.field_1350;
            double длина = Math.hypot(вперёдX, вперёдZ);
            class_5819 жребий = who.method_59922();
            List<Teleport.Место> места = new ArrayList<>();
            Heat жар = Heat.of(мир);
            Дорога.обойти(
               мир,
               от,
               рост,
               ТУДА_И_ОБРАТНО,
               300,
               false,
               клетка -> Math.hypot(клетка.method_10263() + 0.5 - ты.method_23317(), клетка.method_10260() + 0.5 - ты.method_23321()) <= радиус,
               туда -> {
                  double dx = туда.method_10263() + 0.5 - ты.method_23317();
                  double dz = туда.method_10260() + 0.5 - ты.method_23321();
                  double даль = Math.hypot(dx, dz);
                  if (даль >= 1.5 && !Terrain.climbable(мир, туда) && !Terrain.door(мир, туда) && безопасно(мир, туда, жар)) {
                     double сзади = длина < 0.01 ? 0.0 : -(вперёдX * dx + вперёдZ * dz) / (длина * даль);
                     места.add(new Teleport.Место(туда, сзади + жребий.method_43058() * 0.1));
                  }

                  return false;
               }
            );
            места.sort(Comparator.comparingDouble(Teleport.Место::цена).reversed());

            for (Teleport.Место место : места) {
               class_2338 где = место.где();
               if (!видишь(ты, new class_243(где.method_10263() + 0.5, Terrain.footHeight(мир, где), где.method_10260() + 0.5), рост)) {
                  double было = who.method_5739(ты);
                  who.stop();
                  who.method_5859(где.method_10263() + 0.5, Terrain.footHeight(мир, где), где.method_10260() + 0.5);
                  who.method_18799(class_243.field_1353);
                  who.method_38785();
                  McFriend.LOGGER
                     .info(
                        "Боря: к тебе за спину — был в {} бл, стал в {} бл, {}",
                        new Object[]{String.format("%.0f", было), String.format("%.1f", who.method_5739(ты)), где.method_23854()}
                     );
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean кТебеНетДороги(BoryaEntity who, class_1657 ты, String почему) {
      if (!(who.method_73183() instanceof class_3218 мир && ты != null && ты.method_73183() == мир && !окноОткрыто(who))) {
         return false;
      } else if (who.пешкомПослеСмерти()) {
         отказ(who, мир, почему + ": после твоей смерти — пешком");
         return false;
      } else if (видишь(ты, who.method_73189(), who.method_17682())) {
         отказ(who, мир, почему + ": ты смотришь в его сторону");
         return false;
      } else if (Теснота.подЗемлёй(мир, ты.method_24515()) && !OpenSkills.шахта()) {
         отказ(who, мир, почему + ": ты под землёй, а навыка «Шахта» нет");
         return false;
      } else {
         class_2338 куда = кТебе(мир, who, ты);
         if (куда == null) {
            отказ(who, мир, почему + ": места рядом с тобой, где ты не видишь, не нашлось");
            return false;
         } else {
            double было = who.method_5739(ты);
            who.stop();
            who.method_5859(куда.method_10263() + 0.5, Terrain.footHeight(мир, куда), куда.method_10260() + 0.5);
            who.method_18799(class_243.field_1353);
            who.method_38785();
            McFriend.LOGGER
               .info(
                  "Боря: {} — дороги нет, перенёсся к тебе: был в {} бл, стал в {} бл, {}",
                  new Object[]{почему, String.format("%.0f", было), String.format("%.1f", who.method_5739(ты)), куда.method_23854()}
               );
            return true;
         }
      }
   }

   private static boolean тыБежишь(BoryaEntity who, class_3218 мир, class_1657 ты) {
      long сейчас = мир.method_75260();
      ArrayDeque<Teleport.Был> было = ТЫ_БЫЛ.computeIfAbsent(who.method_5667(), кто -> new ArrayDeque<>());
      if (!было.isEmpty() && (!было.peekLast().кто().equals(ты.method_5667()) || сейчас - было.peekLast().когда() > 25L)) {
         было.clear();
      }

      было.addLast(new Teleport.Был(сейчас, ты.method_5667(), ты.method_73189()));

      while (было.size() > 4) {
         было.removeFirst();
      }

      if (было.size() < 4) {
         return false;
      } else {
         class_243 прошлая = null;

         for (Teleport.Был точка : было) {
            if (прошлая != null) {
               double шаг = Math.hypot(точка.где().field_1352 - прошлая.field_1352, точка.где().field_1350 - прошлая.field_1350);
               if (шаг < 4.0 || шаг > 12.0) {
                  return false;
               }
            }

            прошлая = точка.где();
         }

         class_243 первая = было.peekFirst().где();
         class_243 последняя = было.peekLast().где();
         return Math.hypot(последняя.field_1352 - первая.field_1352, последняя.field_1350 - первая.field_1350) >= 15.0;
      }
   }

   private static boolean наБегуМожно(BoryaEntity who, class_3218 мир, class_1657 ты, boolean бежитСам) {
      Long был = НА_БЕГУ_В.get(who.method_5667());
      return бежитСам && был != null && мир.method_75260() - был < 60L
         ? false
         : !Where.подЗемлёй(мир, ты.method_24515()) && !Where.подЗемлёй(мир, who.method_24515());
   }

   static void отказ(BoryaEntity who, class_3218 мир, String почему) {
      long сейчас = мир.method_75260();
      String было = ОТКАЗ.get(who.method_5667());
      Long когда = ОТКАЗ_В.get(who.method_5667());
      if (!почему.equals(было) || когда == null || сейчас - когда >= 200L) {
         ОТКАЗ.put(who.method_5667(), почему);
         ОТКАЗ_В.put(who.method_5667(), сейчас);
         McFriend.LOGGER.info("Боря: перенос к тебе не вышел — {}", почему);
      }
   }

   public static boolean домой(BoryaEntity who, HomeMemory.Дом дом) {
      if (who.method_73183() instanceof class_3218 мир && !who.пешкомПослеСмерти()) {
         class_1657 ты = ближний(мир, who);
         return ты != null && !(who.method_5739(ты) <= 120.0)
            ? перенести(мир, who, ты, class_2338.method_49637(дом.x(), дом.низ(), дом.z()), "ты далеко, сразу домой")
            : false;
      } else {
         return false;
      }
   }

   public static boolean вМир(BoryaEntity who, class_2338 около, String почему) {
      if (!(who.method_73183() instanceof class_3218 мир)) {
         return false;
      } else if (перенести(мир, who, null, около, почему)) {
         return true;
      } else {
         Heat жар = Heat.of(мир);

         for (int r = 8; r <= 48; r += 8) {
            for (int шаг = 0; шаг < 16; шаг++) {
               double угол = шаг * Math.PI / 8.0;
               int x = около.method_10263() + (int)Math.round(Math.cos(угол) * r);
               int z = около.method_10260() + (int)Math.round(Math.sin(угол) * r);
               мир.method_8497(x >> 4, z >> 4);
               class_2338 ноги = new class_2338(x, мир.method_8624(class_2903.field_13203, x, z), z);
               if (Terrain.standable(мир, ноги, who.method_17682())
                  && мир.method_8316(ноги).method_15769()
                  && мир.method_8316(ноги.method_10074()).method_15769()
                  && безопасно(мир, ноги, жар)) {
                  who.stop();
                  who.method_5859(ноги.method_10263() + 0.5, Terrain.footHeight(мир, ноги), ноги.method_10260() + 0.5);
                  who.method_18799(class_243.field_1353);
                  who.method_38785();
                  McFriend.LOGGER.info("Боря: {}, {} (в {} бл от места: ближе встать негде)", new Object[]{почему, ноги.method_23854(), r});
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static boolean наверх(BoryaEntity who, class_2338 куда) {
      return who.method_73183() instanceof class_3218 мир && !окноОткрыто(who)
         ? перенести(мир, who, ближний(мир, who), куда, "застрял внизу, сам наверх")
         : false;
   }

   public static boolean окноОткрыто(BoryaEntity who) {
      if ((who.method_73183() instanceof net.minecraft.class_3218 serverWorld ? serverWorld.method_8503() : null) == null) {
         return false;
      } else {
         for (class_3222 п : (who.method_73183() instanceof net.minecraft.class_3218 serverWorld ? serverWorld.method_8503() : null).method_3760().method_14571()) {
            if (п.field_7512 instanceof ОкноБори окно && окно.чей() == who) {
               return true;
            }
         }

         return false;
      }
   }

   public static boolean выбраться(BoryaEntity who, HomeMemory.Дом дом) {
      if (who.method_73183() instanceof class_3218 мир && дом != null && !окноОткрыто(who)) {
         class_1657 ты = ближний(мир, who);
         if (ты != null && видишь(ты, who.method_73189(), who.method_17682())) {
            return false;
         } else {
            int x = who.method_31477();
            int z = who.method_31479();
            if (Where.подЗемлёй(мир, who.method_24515())) {
               мир.method_8497(x >> 4, z >> 4);
               return перенести(
                  мир, who, ты, new class_2338(x, мир.method_8624(class_2903.field_13203, x, z), z), "застрял под землёй по дороге домой, сам наверх"
               );
            } else {
               double dx = дом.x() - who.method_23317();
               double dz = дом.z() - who.method_23321();
               double до = Math.hypot(dx, dz);
               Heat жар = Heat.of(мир);
               if (до < 1.0) {
                  return false;
               } else {
                  for (int r = 16; r <= Math.min(64.0, до); r += 8) {
                     for (double угол : new double[]{0.0, 0.35, -0.35, 0.7, -0.7}) {
                        double c = Math.cos(угол);
                        double s = Math.sin(угол);
                        int tx = class_3532.method_15357(who.method_23317() + (dx * c - dz * s) / до * r);
                        int tz = class_3532.method_15357(who.method_23321() + (dx * s + dz * c) / до * r);
                        мир.method_8497(tx >> 4, tz >> 4);
                        class_2338 ноги = new class_2338(tx, мир.method_8624(class_2903.field_13203, tx, tz), tz);
                        if (Terrain.standable(мир, ноги, who.method_17682())
                           && мир.method_8316(ноги).method_15769()
                           && мир.method_8316(ноги.method_10074()).method_15769()
                           && безопасно(мир, ноги, жар)
                           && (ты == null || !видишь(ты, class_243.method_24955(ноги), who.method_17682()))) {
                           who.stop();
                           who.method_5859(ноги.method_10263() + 0.5, Terrain.footHeight(мир, ноги), ноги.method_10260() + 0.5);
                           who.method_18799(class_243.field_1353);
                           who.method_38785();
                           McFriend.LOGGER.info("Боря: застрял по дороге домой — выбрался в сторону дома на {} бл, {}", r, ноги.method_23854());
                           return true;
                        }
                     }
                  }

                  return false;
               }
            }
         }
      } else {
         return false;
      }
   }

   public static boolean наЭкране(class_1657 ты, BoryaEntity who) {
      class_243 ноги = who.method_73189();
      double рост = who.method_17682();
      return вКонусе(ты, ноги.method_1031(0.0, 0.2, 0.0))
         || вКонусе(ты, ноги.method_1031(0.0, рост / 2.0, 0.0))
         || вКонусе(ты, ноги.method_1031(0.0, рост - 0.1, 0.0));
   }

   private static boolean вКонусе(class_1657 ты, class_243 точка) {
      class_243 глаза = ты.method_33571();
      class_243 до = точка.method_1020(глаза);
      double длина = до.method_1033();
      if (длина < 0.01) {
         return true;
      } else {
         return ты.method_5828(1.0F).method_1026(до) / длина < Math.cos(Math.toRadians(40.0)) ? false : Sights.видноТочку(ты, глаза, точка);
      }
   }

   private static class_1657 ближний(class_3218 мир, BoryaEntity who) {
      return мир.method_8604(who.method_23317(), who.method_23318(), who.method_23321(), -1.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
   }

   private static boolean перенести(class_3218 мир, BoryaEntity who, class_1657 ты, class_2338 около, String почему) {
      if (ты != null && видишь(ты, who.method_73189(), who.method_17682())) {
         return false;
      } else {
         for (int dx = -6; dx <= 6; dx += 6) {
            for (int dz = -6; dz <= 6; dz += 6) {
               мир.method_22350(около.method_10069(dx, 0, dz));
            }
         }

         Heat жар = Heat.of(мир);
         double рост = who.method_17682();
         class_2338 куда = Spots.near(
            мир,
            Spots.of(мир),
            около,
            0,
            6,
            3,
            3,
            около,
            рост,
            место -> безопасно(мир, место, жар)
               && (
                  ты == null
                     || !НЕ_НА_ГЛАЗАХ
                     || !видишь(ты, new class_243(место.method_10263() + 0.5, Terrain.footHeight(мир, место), место.method_10260() + 0.5), рост)
               )
         );
         if (куда == null) {
            return false;
         } else {
            who.stop();
            who.method_5859(куда.method_10263() + 0.5, Terrain.footHeight(мир, куда), куда.method_10260() + 0.5);
            who.method_18799(class_243.field_1353);
            who.method_38785();
            McFriend.LOGGER.info("Боря: {}, {}", почему, куда.method_23854());
            return true;
         }
      }
   }

   private static class_2338 куда(class_3218 мир, BoryaEntity who, class_1657 ты) {
      class_5819 жребий = who.method_59922();
      Heat жар = Heat.of(мир);
      double кБоре = Math.atan2(who.method_23321() - ты.method_23321(), who.method_23317() - ты.method_23317());

      for (int попытка = 0; попытка < 32; попытка++) {
         double угол = кБоре + (жребий.method_43058() - 0.5) * Math.PI;
         double даль = 10.0 + жребий.method_43058() * 6.0;
         int x = class_3532.method_15357(ты.method_23317() + Math.cos(угол) * даль);
         int z = class_3532.method_15357(ты.method_23321() + Math.sin(угол) * даль);
         if (мир.method_22340(new class_2338(x, ты.method_31478(), z))) {
            int поверх = мир.method_8624(class_2903.field_13203, x, z);
            if (Math.abs(поверх - ты.method_31478()) <= 4) {
               class_2338 ноги = Spots.ground(мир, x, z, поверх, 0, 0, who.method_17682());
               if (ноги != null && безопасно(мир, ноги, жар) && !видишь(ты, new class_243(x + 0.5, Terrain.footHeight(мир, ноги), z + 0.5), who.method_17682())
                  )
                {
                  return ноги;
               }
            }
         }
      }

      return null;
   }

   private static class_2338 кТебе(class_3218 мир, BoryaEntity who, class_1657 ты) {
      double рост = who.method_17682();
      boolean низ = Теснота.подЗемлёй(мир, ты.method_24515());
      class_2338 от = Terrain.footing(мир, ты.method_24515(), рост);
      if (!Terrain.standable(мир, от, рост)) {
         return null;
      } else {
         class_5819 жребий = who.method_59922();
         List<Teleport.Место> места = new ArrayList<>();
         Heat жар = Heat.of(мир);
         Дорога.обойти(
            мир,
            от,
            рост,
            ТУДА_И_ОБРАТНО,
            2000,
            false,
            клетка -> Math.hypot(клетка.method_10263() + 0.5 - ты.method_23317(), клетка.method_10260() + 0.5 - ты.method_23321()) <= 16.0,
            туда -> {
               if (!Terrain.climbable(мир, туда) && !Terrain.door(мир, туда) && безопасно(мир, туда, жар)) {
                  места.add(new Teleport.Место(туда, низ ? ценаВнизу(who, ты, туда, жребий) : цена(who, ты, туда, жребий)));
               }

               return false;
            }
         );
         места.sort(Comparator.comparingDouble(Teleport.Место::цена).reversed());

         for (Teleport.Место место : места) {
            class_2338 где = место.где();
            if (!видишь(ты, new class_243(где.method_10263() + 0.5, Terrain.footHeight(мир, где), где.method_10260() + 0.5), рост)) {
               return где;
            }
         }

         return null;
      }
   }

   private static double цена(BoryaEntity who, class_1657 ты, class_2338 где, class_5819 жребий) {
      double dx = где.method_10263() + 0.5 - ты.method_23317();
      double dz = где.method_10260() + 0.5 - ты.method_23321();
      double даль = Math.hypot(dx, dz);
      if (даль < 10.0) {
         return даль;
      } else {
         boolean своя = dx * (who.method_23317() - ты.method_23317()) + dz * (who.method_23321() - ты.method_23321()) > 0.0;
         return (своя ? 200.0 : 100.0) + жребий.method_43058();
      }
   }

   private static double ценаВнизу(BoryaEntity who, class_1657 ты, class_2338 где, class_5819 жребий) {
      double dx = где.method_10263() + 0.5 - ты.method_23317();
      double dz = где.method_10260() + 0.5 - ты.method_23321();
      double даль = Math.hypot(dx, dz);
      if (даль < 3.0) {
         return даль;
      } else if (даль > 7.5) {
         return 50.0 - даль;
      } else {
         boolean своя = dx * (who.method_23317() - ты.method_23317()) + dz * (who.method_23321() - ты.method_23321()) > 0.0;
         return (своя ? 200.0 : 100.0) + жребий.method_43058();
      }
   }

   private static boolean безопасно(class_3218 мир, class_2338 ноги, Heat жар) {
      class_2680 под = мир.method_8320(ноги.method_10074());
      class_2680 тут = мир.method_8320(ноги);
      return !Terrain.burning(мир, ноги)
         && !Terrain.burning(мир, ноги.method_10074())
         && !под.method_27852(class_2246.field_10092)
         && !под.method_27852(class_2246.field_17350)
         && !под.method_27852(class_2246.field_23860)
         && !под.method_27852(class_2246.field_10029)
         && !тут.method_27852(class_2246.field_10036)
         && !тут.method_27852(class_2246.field_22089)
         && !тут.method_27852(class_2246.field_27879)
         && !тут.method_27852(class_2246.field_16999)
         && !тут.method_27852(class_2246.field_10343)
         && жар.body(ноги) >= 3;
   }

   private static boolean видишь(class_1657 ты, class_243 ноги, double рост) {
      return видишь(ты, ноги.method_1031(0.0, 0.2, 0.0))
         || видишь(ты, ноги.method_1031(0.0, рост / 2.0, 0.0))
         || видишь(ты, ноги.method_1031(0.0, рост - 0.1, 0.0));
   }

   private static boolean видишь(class_1657 ты, class_243 точка) {
      class_243 глаза = ты.method_33571();
      class_243 до = точка.method_1020(глаза);
      double длина = до.method_1033();
      if (длина < 0.01) {
         return true;
      } else {
         return ты.method_5828(1.0F).method_1026(до) / длина < Math.cos(Math.toRadians(80.0)) ? false : Sights.видноТочку(ты, глаза, точка);
      }
   }

   private record Был(long когда, UUID кто, class_243 где) {
   }

   private record Место(class_2338 где, double цена) {
   }
}
