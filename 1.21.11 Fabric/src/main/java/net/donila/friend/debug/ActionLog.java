package net.donila.friend.debug;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.face.Eyes;
import net.donila.friend.face.Trick;
import net.donila.friend.move.Move;
import net.donila.friend.move.Route;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1548;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3532;

public final class ActionLog {
   private static final int ХРАНИТЬ = 10;
   private static final int ПУЛЬС = 100;
   private static final float ДРОЖЬ = 0.3F;
   private static final double ШАГ = 0.02;
   private static final int НА_ХОДУ = 10;
   private static final boolean ПОДРОБНО = true;
   private static final DateTimeFormatter ЧАСЫ = DateTimeFormatter.ofPattern("HH:mm:ss");
   private static final DateTimeFormatter ИМЯ = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
   private static final boolean ВЫКЛЮЧЕН = System.getProperty("fabric-api.gametest") != null && System.getProperty("mcfriend.actionlog") == null;
   private static BufferedWriter писатель;
   private static boolean сломался;
   private static final Map<Integer, ActionLog.Было> БЫЛО = new HashMap<>();
   private static final int ДОЛГО_ИЩЕТ = 10;
   private static BufferedWriter писательКлиента;
   private static boolean сломалсяКлиент;
   private static int строкКлиента;
   private static final Map<Integer, float[]> БЫЛО_КЛИЕНТ = new HashMap<>();
   private static final Map<Integer, class_243> ГДЕ_КЛИЕНТ = new HashMap<>();
   private static final DateTimeFormatter ЧАСЫ_МС = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

   private ActionLog() {
   }

   public static boolean пишет() {
      return !ВЫКЛЮЧЕН && !сломался;
   }

   private static String откуда(String где) {
      return где != null && !где.isEmpty() ? "   ← " + где : "";
   }

   public static void тик(BoryaEntity who) {
      if (!ВЫКЛЮЧЕН && !сломался && !who.method_73183().method_8608() && !who.method_5752().contains("mcfriend_povtor")) {
         ActionLog.Было было = БЫЛО.computeIfAbsent(who.method_5628(), id -> new ActionLog.Было());
         long сейчас = who.method_73183().method_75260();
         if (было.тик0 < 0L) {
            было.тик0 = сейчас;
            было.где = who.method_73189();
            было.поворот = who.method_5791();
            было.тело = who.field_6283;
            было.наклон = who.method_36455();
            было.пульс = сейчас;
            писать(who, было, сейчас, "НАЧАЛО", "Боря в " + где(who));
         }

         String дело = who.tasks().now();
         if (!дело.equals(было.дело)) {
            было.дело = дело;
            писать(who, было, сейчас, "ДЕЛО", дело + откуда(who.tasks().откуда()));
         }

         Object цель = who.eyes().кто() != null ? who.eyes().кто() : who.eyes().точка();
         boolean глазами = who.eyes().глазами();
         if (цель != было.цель || глазами != было.глазами) {
            было.цель = цель;
            было.глазами = глазами;
            писать(who, было, сейчас, "ВЗГЛЯД", взгляд(who, цель, глазами) + откуда(who.eyes().откудаВзгляда()));
         }

         class_1297 стережёт = who.eyes().стережёт();
         String почему = стережёт != null ? "" : who.враги().почемуНеСтережёт(who);
         if (стережёт != было.стережёт || !почему.equals(было.почему)) {
            было.стережёт = стережёт;
            было.почему = почему;
            писать(who, было, сейчас, "СЛЕДИТ", стережёт != null ? следит(who, стережёт) : "никого" + (почему.isEmpty() ? "" : " — " + почему));
         }

         boolean голова = who.eyes().ведётГолову();
         if (голова != было.голова) {
            было.голова = голова;
            писать(who, было, сейчас, "ГОЛОВА", голова ? "пошла" : "встала");
         }

         int лицо = Math.abs(who.eyes().face().trick());
         if (лицо != было.лицо) {
            было.лицо = лицо;
            писать(who, было, сейчас, "ЛИЦО", имяЛица(лицо) + (лицо == 0 ? "" : откуда(who.eyes().откудаЛица())));
         }

         Lines.Фраза фраза = who.bubble().фразаСейчас();
         if (фраза != null && фраза != было.фраза) {
            писать(who, было, сейчас, "ГОВОРИТ", "«" + фраза.текст() + "»" + откуда(who.bubble().откуда()));
         }

         было.фраза = фраза;
         было.говорит = who.bubble().говорит();
         class_243 где = who.method_73189();
         boolean идёт = где.method_1025(было.где) > 4.0E-4;
         было.где = где;
         if (идёт != было.идёт) {
            было.идёт = идёт;
            писать(who, было, сейчас, идёт ? "ИДЁТ" : "СТОИТ", "");
         }

         boolean щит = who.щитПоднят();
         boolean держит = who.method_6039();
         if (щит != было.щит) {
            было.щит = щит;
            if (щит) {
               было.щитС = сейчас;
               писать(who, было, сейчас, "ЩИТ", "поднял" + откуда(who.щитГде()));
            } else {
               было.щитОпущенВ = сейчас;
               писать(who, было, сейчас, "ЩИТ", "опустил, был поднят " + (сейчас - было.щитС) + " тиков" + откуда(who.щитГде()));
            }
         }

         if (держит != было.держит) {
            было.держит = держит;
            if (держит) {
               писать(who, было, сейчас, "ЩИТ", "держит: поднят " + (сейчас - было.щитС) + " тиков");
            }
         }

         boolean ищет = who.ищетДорогу();
         if (ищет && !было.ищет) {
            было.ищет = true;
            было.ищетС = сейчас;
            было.долго = false;
         } else if (ищет && !было.долго && сейчас - было.ищетС >= 10L) {
            было.долго = true;
            писать(who, было, сейчас, "ДОРОГА", "ищет уже " + (сейчас - было.ищетС) + " тиков, стоит" + до(who.цельХода()));
         } else if (!ищет && было.ищет) {
            было.ищет = false;
            if (было.долго && !who.getRoute().isEmpty()) {
               писать(who, было, сейчас, "ДОРОГА", "нашёл за " + (сейчас - было.ищетС) + " тиков" + до(who.цельХода()));
            }
         }

         Weather.Сводка погода = who.погода().сейчас();
         if (было.погода == null || !погода.тоЖе(было.погода)) {
            было.погода = погода;
            писать(who, было, сейчас, "ПОГОДА", погода.словами());
         }

         float поворот = who.method_5791();
         float тело = who.field_6283;
         float наклон = who.method_36455();
         float дПоворот = class_3532.method_15393(поворот - было.поворот);
         float дТело = class_3532.method_15393(тело - было.тело);
         float дНаклон = наклон - было.наклон;
         boolean двигались = Math.abs(дПоворот) > 0.3F || Math.abs(дТело) > 0.3F || Math.abs(дНаклон) > 0.3F;
         if (двигались || идёт) {
            писать(who, было, сейчас, "ТИК", тик(who, поворот, дПоворот, тело, дТело, наклон, дНаклон, где, было.гдеТик));
         } else if (двигались && (!идёт || (сейчас - было.тик0) % 10L == 0L)) {
            писать(
               who,
               было,
               сейчас,
               "ПОВОРОТ",
               String.format(Locale.ROOT, "голова %.1f (%+.1f) тело %.1f (%+.1f) наклон %.1f (%+.1f)", поворот, дПоворот, тело, дТело, наклон, дНаклон)
            );
         }

         было.гдеТик = где;
         было.поворот = поворот;
         было.тело = тело;
         было.наклон = наклон;
         if (сейчас - было.пульс >= 100L) {
            было.пульс = сейчас;
            писать(who, было, сейчас, "ПУЛЬС", String.format(Locale.ROOT, "голова %.1f тело %.1f наклон %.1f · %s", поворот, тело, наклон, где(who)));
         }

         if ((сейчас - было.тик0) % 20L == 0L) {
            сбросить();
         }
      }
   }

   private static String тик(BoryaEntity who, float голова, float дГолова, float тело, float дТело, float наклон, float дНаклон, class_243 где, class_243 был) {
      StringBuilder с = new StringBuilder(
         String.format(
            Locale.ROOT,
            "голова %.1f (%+.1f) наклон %.1f (%+.1f) тело %.1f (%+.1f) ход %.1f",
            class_3532.method_15393(голова),
            дГолова,
            наклон,
            дНаклон,
            class_3532.method_15393(тело),
            дТело,
            class_3532.method_15393(who.method_36454())
         )
      );
      if (был != null) {
         double dx = где.field_1352 - был.field_1352;
         double dz = где.field_1350 - был.field_1350;
         double d = Math.sqrt(dx * dx + dz * dz);
         с.append(
            d > 0.005
               ? String.format(
                  Locale.ROOT,
                  " | сдвиг %.0f° %.3f бл, вверх %+.2f",
                  class_3532.method_15393((float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0)),
                  d,
                  где.field_1351 - был.field_1351
               )
               : " | на месте"
         );
      }

      с.append(who.method_24828() ? ", земля" : ", воздух");
      class_243 цель = who.eyes().итогЦель();
      if (цель != null) {
         class_243 глаза = who.method_33571();
         double dx = цель.field_1352 - глаза.field_1352;
         double dy = цель.field_1351 - глаза.field_1351;
         double dz = цель.field_1350 - глаза.field_1350;
         double гор = Math.sqrt(dx * dx + dz * dz);
         float вбок = class_3532.method_15393((float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0) - голова);
         float вниз = (float)(-Math.toDegrees(Math.atan2(dy, гор))) - наклон;
         String мимо = who.eyes().итогМимо();
         с.append(
            String.format(
               Locale.ROOT,
               " | глаза: %s%s, %.1f бл, от головы вбок %+.0f°, %s %.0f°",
               who.eyes().итогЧей(),
               мимо.isEmpty() ? "" : " (" + мимо + ")",
               Math.sqrt(dx * dx + dy * dy + dz * dz),
               вбок,
               вниз >= 0.0F ? "вниз" : "вверх",
               Math.abs(вниз)
            )
         );
      } else {
         с.append(" | глаза: никуда");
      }

      Route маршрут = who.getRoute();
      if (!маршрут.isEmpty()) {
         int ход = who.ходМаршрута();
         с.append(String.format(Locale.ROOT, " | маршрут %d/%d", ход, маршрут.size()));
         if (ход >= 0 && ход < маршрут.size()) {
            Move м = маршрут.move(ход);
            с.append(' ').append(м.kind()).append(" → ").append(м.to().method_23854());
         }
      }

      if (who.вПрыжке()) {
         с.append(" | прыжок, в воздухе ").append(who.тиковВВоздухе()).append(" т");
      }

      if (who.бегом()) {
         с.append(" | бегом");
      }

      return с.toString();
   }

   public static void поНему(BoryaEntity who, class_1282 откуда, float было, boolean щит, int щитТиков, boolean держит, boolean вЩит, double толчок) {
      ActionLog.Было б = !ВЫКЛЮЧЕН && !сломался ? БЫЛО.get(who.method_5628()) : null;
      if (б != null) {
         long сейчас = who.method_73183().method_75260();
         class_1297 кто = откуда.method_5529();
         class_1297 чем = откуда.method_5526();
         String имя = чем != null && чем != кто
            ? чем.method_5477().getString() + (кто != null ? " от " + кто.method_5477().getString() : "")
            : кто.method_5477().getString();
         String удар = вЩит
            ? "в щит, урона нет"
            : String.format(Locale.ROOT, "урон %.1f, здоровье %.1f → %.1f", было - who.method_6032(), было, who.method_6032());
         String щитом;
         if (щит) {
            щитом = "щит поднят " + щитТиков + " тиков, " + (держит ? "держит" : "ещё не держит");
         } else if (б.щитОпущенВ >= 0L && сейчас - б.щитОпущенВ <= 40L) {
            щитом = "щит опущен " + (сейчас - б.щитОпущенВ) + " тиков назад" + откуда(who.щитГде());
         } else {
            щитом = who.method_6079().method_31574(class_1802.field_8255) ? "щит в руке, опущен" : "щита в руке нет";
         }

         class_243 точка = откуда.method_5510();
         String сторона = "";
         if (точка != null) {
            float туда = (float)Math.toDegrees(Math.atan2(точка.field_1350 - who.method_23321(), точка.field_1352 - who.method_23317())) - 90.0F;
            float вбок = class_3532.method_15393(туда - who.method_5791());
            сторона = String.format(
               Locale.ROOT,
               " · %s, вбок %+.0f° от головы%s",
               Math.abs(вбок) < 90.0F ? "спереди" : (Math.abs(вбок) < 135.0F ? "сбоку" : "сзади"),
               вбок,
               кто != null ? String.format(Locale.ROOT, ", %s в %.1f бл", кто.method_5477().getString(), кто.method_5739(who)) : ""
            );
         }

         писать(who, б, сейчас, "ПО НЕМУ", имя + " · " + удар + String.format(Locale.ROOT, ", толчок %.2f", толчок) + " · " + щитом + сторона);
      }
   }

   public static void дорогиНет(BoryaEntity who, class_2338 куда) {
      ActionLog.Было б = !ВЫКЛЮЧЕН && !сломался ? БЫЛО.get(who.method_5628()) : null;
      if (б != null) {
         long сейчас = who.method_73183().method_75260();
         писать(who, б, сейчас, "ДОРОГА", "нет" + до(куда) + (б.ищет ? ", искал " + (сейчас - б.ищетС) + " тиков" : ""));
      }
   }

   public static void отскок(BoryaEntity who, class_1297 от, class_2338 куда) {
      ActionLog.Было б = !ВЫКЛЮЧЕН && !сломался ? БЫЛО.get(who.method_5628()) : null;
      if (б != null) {
         String раздут = от instanceof class_1548 крипер
            ? String.format(Locale.ROOT, ", раздут %.2f%s", крипер.method_7003(1.0F), крипер.method_7007() <= 0 && !крипер.method_7000() ? "" : ", шипит")
            : "";
         писать(
            who,
            б,
            who.method_73183().method_75260(),
            "ОТСКОК",
            String.format(Locale.ROOT, "от %s в %.1f бл%s: бегом%s", от.method_5477().getString(), от.method_5739(who), раздут, до(куда))
         );
      }
   }

   public static void вбок(BoryaEntity who, class_1297 стрелок, int натягивал, String куда) {
      ActionLog.Было б = !ВЫКЛЮЧЕН && !сломался ? БЫЛО.get(who.method_5628()) : null;
      if (б != null) {
         писать(
            who,
            б,
            who.method_73183().method_75260(),
            "ВБОК",
            String.format(Locale.ROOT, "от %s в %.1f бл, натягивает %d тиков: %s", стрелок.method_5477().getString(), стрелок.method_5739(who), натягивал, куда)
         );
      }
   }

   private static String до(class_2338 куда) {
      return куда == null ? "" : " до " + куда.method_10263() + " " + куда.method_10264() + " " + куда.method_10260();
   }

   public static void бьёт(BoryaEntity who, class_1297 кого, boolean попал, float было, float стало, boolean вПрыжке) {
      ActionLog.Было б = !ВЫКЛЮЧЕН && !сломался ? БЫЛО.get(who.method_5628()) : null;
      if (б != null) {
         String чем = who.method_6047().method_7960() ? "кулаком" : who.method_6047().method_7964().getString();
         писать(
            who,
            б,
            who.method_73183().method_75260(),
            "БЬЁТ",
            кого.method_5477().getString()
               + " · "
               + чем
               + (вПрыжке ? " · в прыжке" : "")
               + " · "
               + (попал ? String.format(Locale.ROOT, "здоровье %.1f → %.1f", было, стало) : "не прошёл")
         );
      }
   }

   private static String взгляд(BoryaEntity who, Object цель, boolean глазами) {
      if (цель == null) {
         return "никуда — прямо перед собой";
      } else {
         class_243 точка = цель instanceof class_1297 кто ? кто.method_33571() : (class_243)цель;
         class_243 глаза = who.method_33571();
         double dx = точка.field_1352 - глаза.field_1352;
         double dy = точка.field_1351 - глаза.field_1351;
         double dz = точка.field_1350 - глаза.field_1350;
         double вбокДаль = Math.sqrt(dx * dx + dz * dz);
         float туда = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
         float вбок = class_3532.method_15393(туда - who.method_5791());
         float вверх = (float)Math.toDegrees(Math.atan2(dy, вбокДаль)) + who.method_36455();
         String что = цель instanceof class_1297 ктоx
            ? "на " + ктоx.method_5477().getString()
            : String.format(Locale.ROOT, "в точку %.1f %.1f %.1f", точка.field_1352, точка.field_1351, точка.field_1350);
         return String.format(
            Locale.ROOT,
            "%s — вбок %+.0f°, %s %.0f°, %.1f бл · %s",
            что,
            вбок,
            вверх >= 0.0F ? "вверх" : "вниз",
            Math.abs(вверх),
            Math.sqrt(вбокДаль * вбокДаль + dy * dy),
            глазами ? "одними глазами" : "с головой"
         );
      }
   }

   private static String следит(BoryaEntity who, class_1297 кого) {
      String взгляд = взгляд(who, кого, false);
      return взгляд.substring(0, взгляд.lastIndexOf(" · "));
   }

   private static String имяЛица(int лицо) {
      return Trick.имя(лицо);
   }

   private static String где(BoryaEntity who) {
      return String.format(Locale.ROOT, "%.1f %.1f %.1f", who.method_23317(), who.method_23318(), who.method_23321());
   }

   public static void тикКлиента(BoryaEntity who) {
      if (!ВЫКЛЮЧЕН && !сломалсяКлиент && who.method_73183().method_8608()) {
         float голова = who.method_5791();
         float тело = who.field_6283;
         float наклон = who.method_36455();
         float[] было = БЫЛО_КЛИЕНТ.put(who.method_5628(), new float[]{голова, тело, наклон});
         class_243 где = who.method_73189();
         class_243 был = ГДЕ_КЛИЕНТ.put(who.method_5628(), где);
         if (было != null && был != null) {
            float дГ = class_3532.method_15393(голова - было[0]);
            float дТ = class_3532.method_15393(тело - было[1]);
            float дН = наклон - было[2];
            double dx = где.field_1352 - был.field_1352;
            double dz = где.field_1350 - был.field_1350;
            double d = Math.sqrt(dx * dx + dz * dz);
            if (!(Math.abs(дГ) <= 0.3F) || !(Math.abs(дТ) <= 0.3F) || !(Math.abs(дН) <= 0.3F) || !(d <= 0.02)) {
               BufferedWriter куда = писательКлиента();
               if (куда != null) {
                  Eyes глаза = who.eyes();

                  try {
                     куда.write(
                        String.format(
                           Locale.ROOT,
                           "%s т=%-7d КЛИЕНТ голова %.1f (%+.1f) наклон %.1f (%+.1f) тело %.1f (%+.1f) | %s | зрачки Л %+.2f %+.2f П %+.2f %+.2f%n",
                           LocalTime.now().format(ЧАСЫ_МС),
                           who.field_6012,
                           class_3532.method_15393(голова),
                           дГ,
                           наклон,
                           дН,
                           class_3532.method_15393(тело),
                           дТ,
                           d > 0.005
                              ? String.format(
                                 Locale.ROOT, "сдвиг %.0f° %.3f бл", class_3532.method_15393((float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0)), d
                              )
                              : "на месте",
                           глаза.зрачокХ(true),
                           глаза.зрачокУ(true),
                           глаза.зрачокХ(false),
                           глаза.зрачокУ(false)
                        )
                     );
                     if (++строкКлиента % 20 == 0) {
                        куда.flush();
                     }
                  } catch (IOException var19) {
                     сломалсяКлиент = true;
                     McFriend.LOGGER.warn("Логи действий Бори (клиент) выключены: {}", var19.toString());
                  }
               }
            }
         }
      }
   }

   private static BufferedWriter писательКлиента() {
      if (писательКлиента == null && !сломалсяКлиент) {
         try {
            Path папка = FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("действия").resolve("клиент");
            Files.createDirectories(папка);

            try (Stream<Path> файлы = Files.list(папка)) {
               List<Path> старые = файлы.filter(ф -> ф.getFileName().toString().endsWith(".txt")).sorted().toList();

               for (int i = 0; i + 10 - 1 < старые.size(); i++) {
                  Files.deleteIfExists(старые.get(i));
               }
            }

            Path файл = папка.resolve(LocalDateTime.now().format(ИМЯ) + ".txt");
            писательКлиента = Files.newBufferedWriter(файл, StandardCharsets.UTF_8);
            McFriend.LOGGER.info("Логи действий Бори, клиент: {}", файл);
         } catch (IOException var6) {
            сломалсяКлиент = true;
            McFriend.LOGGER.warn("Логи действий Бори (клиент) выключены: {}", var6.toString());
         }

         return писательКлиента;
      } else {
         return писательКлиента;
      }
   }

   private static void писать(BoryaEntity who, ActionLog.Было было, long сейчас, String что, String подробно) {
      BufferedWriter куда = писатель();
      if (куда != null) {
         try {
            куда.write(
               String.format(
                  Locale.ROOT,
                  "%s т=%-7d %s%-8s %s%n",
                  LocalTime.now().format(ЧАСЫ),
                  сейчас - было.тик0,
                  БЫЛО.size() > 1 ? "#" + who.method_5628() + " " : "",
                  что,
                  подробно
               )
            );
         } catch (IOException var8) {
            сломаться(var8);
         }
      }
   }

   private static void сбросить() {
      if (писатель != null) {
         try {
            писатель.flush();
         } catch (IOException var1) {
            сломаться(var1);
         }
      }
   }

   private static BufferedWriter писатель() {
      if (писатель == null && !сломался) {
         try {
            Path папка = FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("действия");
            Files.createDirectories(папка);

            try (Stream<Path> файлы = Files.list(папка)) {
               List<Path> старые = файлы.filter(ф -> ф.getFileName().toString().endsWith(".txt")).sorted().toList();

               for (int i = 0; i + 10 - 1 < старые.size(); i++) {
                  Files.deleteIfExists(старые.get(i));
               }
            }

            Path файл = папка.resolve(LocalDateTime.now().format(ИМЯ) + ".txt");
            писатель = Files.newBufferedWriter(файл, StandardCharsets.UTF_8);
            McFriend.LOGGER.info("Логи действий Бори: {}", файл);
         } catch (IOException var6) {
            сломаться(var6);
         }

         return писатель;
      } else {
         return писатель;
      }
   }

   private static void сломаться(IOException беда) {
      сломался = true;
      McFriend.LOGGER.warn("Логи действий Бори выключены: {}", беда.toString());
   }

   private static final class Было {
      long тик0 = -1L;
      String дело = "";
      Object цель;
      boolean глазами;
      class_1297 стережёт;
      String почему = "";
      boolean голова;
      int лицо;
      boolean говорит;
      Lines.Фраза фраза;
      boolean идёт;
      float поворот;
      float тело;
      float наклон;
      class_243 где;
      long пульс;
      Weather.Сводка погода;
      boolean щит;
      boolean держит;
      long щитС = -1L;
      long щитОпущенВ = -1L;
      boolean ищет;
      long ищетС;
      boolean долго;
      class_243 гдеТик;
   }
}
