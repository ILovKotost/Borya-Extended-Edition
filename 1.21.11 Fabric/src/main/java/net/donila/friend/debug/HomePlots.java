package net.donila.friend.debug;

import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2172;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_2399;
import net.minecraft.class_2561;
import net.minecraft.class_2595;
import net.minecraft.class_2625;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_2756;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3341;
import net.minecraft.class_3449;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2902.class_2903;

public final class HomePlots {
   public static final int ШАГ = 20;
   public static final int РЯД = 10;
   public static final int СЕРЕДИНА = 10;
   public static final int БЕТОН = 2;
   private static final int ЯКОРЕЙ = 15;
   static final int ТИХО = 18;
   private static final int ВЫСОТА = 12;
   private static final class_2248[][] МАТЕРИАЛЫ = new class_2248[][]{
      {class_2246.field_10566, class_2246.field_10566, class_2246.field_10253, class_2246.field_10515},
      {class_2246.field_10445, class_2246.field_10445, class_2246.field_10340, class_2246.field_10115, class_2246.field_29031, class_2246.field_9989},
      {class_2246.field_10161, class_2246.field_10161, class_2246.field_9975, class_2246.field_10148, class_2246.field_10431, class_2246.field_10037},
      {
            class_2246.field_10056,
            class_2246.field_10104,
            class_2246.field_10446,
            class_2246.field_10107,
            class_2246.field_10415,
            class_2246.field_10153,
            class_2246.field_10093,
            class_2246.field_9979,
            class_2246.field_28900,
            class_2246.field_37557
      }
   };
   private static final class_2248[] КРЫШИ = new class_2248[]{
      class_2246.field_10161,
      class_2246.field_9975,
      class_2246.field_10056,
      class_2246.field_10445,
      class_2246.field_10119,
      class_2246.field_10071,
      class_2246.field_10566
   };
   private static final class_2248[] КРОВАТИ = new class_2248[]{
      class_2246.field_10069, class_2246.field_10527, class_2246.field_10561, class_2246.field_10356, class_2246.field_10120, class_2246.field_10288
   };
   private static final class_2248[] КОВРЫ = new class_2248[]{
      class_2246.field_10536, class_2246.field_10043, class_2246.field_10338, class_2246.field_10512, class_2246.field_10466, class_2246.field_10473
   };
   private static final class_2248[] ГОРШКИ = new class_2248[]{class_2246.field_10151, class_2246.field_10354, class_2246.field_10128, class_2246.field_10468};
   private static final String[] ДОМА = new String[]{"поле.txt", "участки.tsv", "итог.tsv"};
   private static final String[] ПЕЩЕРЫ = new String[]{"пещеры.txt", "пещеры-участки.tsv", "итог-пещеры.tsv"};

   private HomePlots() {
   }

   public static void register() {
      if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
         CommandRegistrationCallback.EVENT
            .register(
               (CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register(class_2170.method_9247("borya").then(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                       "calibrate"
                                    )
                                    .requires(кто -> кто.method_75037().hasPermission(net.minecraft.class_12099.field_63210)))
                                 .then(
                                    ((LiteralArgumentBuilder)class_2170.method_9247("build").executes(c -> строить((class_2168)c.getSource(), 1L)))
                                       .then(
                                          class_2170.method_9244("seed", LongArgumentType.longArg())
                                             .executes(c -> строить((class_2168)c.getSource(), LongArgumentType.getLong(c, "seed")))
                                       )
                                 ))
                              .then(
                                 ((LiteralArgumentBuilder)class_2170.method_9247("caves").executes(c -> пещеры((class_2168)c.getSource(), 1L)))
                                    .then(
                                       class_2170.method_9244("seed", LongArgumentType.longArg())
                                          .executes(c -> пещеры((class_2168)c.getSource(), LongArgumentType.getLong(c, "seed")))
                                    )
                              ))
                           .then(class_2170.method_9247("summary").executes(c -> итог((class_2168)c.getSource()))))
                        .then(class_2170.method_9247("reset").executes(c -> сброс((class_2168)c.getSource()))))
                     .then(
                        class_2170.method_9247("structure")
                           .then(
                              class_2170.method_9244("name", StringArgumentType.word())
                                 .suggests((c, b) -> class_2172.method_9265(Structures.имена(), b))
                                 .executes(c -> постройка((class_2168)c.getSource(), StringArgumentType.getString(c, "name")))
                           )
                     )
               ))
            );
      }
   }

   private static int сброс(class_2168 кто) throws CommandSyntaxException {
      class_3222 игрок = кто.method_9207();
      List<BoryaEntity> бори = игрок.method_51469().method_18467(BoryaEntity.class, игрок.method_5829().method_1014(64.0));

      for (BoryaEntity боря : бори) {
         боря.событияДома().сбросить();
         боря.дом().забыть();
      }

      int сколько = бори.size();
      кто.method_9226(
         () -> class_2561.method_43470(
            сколько == 0 ? "[калибровка] Бори рядом нет — сбрасывать некому" : "[калибровка] события дома и Борин дом сброшены — можно проверять заново"
         ),
         false
      );
      return сколько;
   }

   private static int постройка(class_2168 кто, String имя) throws CommandSyntaxException {
      class_3222 игрок = кто.method_9207();
      class_2338 где = игрок.method_24515().method_10069(8, 0, 8);
      class_3449 начало = Structures.поставить(игрок.method_51469(), class_2960.method_60656(имя), где);
      if (начало == null) {
         кто.method_9213(class_2561.method_43470("[калибровка] не встала: " + имя));
         return 0;
      } else {
         class_3341 рамка = начало.method_14969();
         кто.method_9226(
            () -> class_2561.method_43470(
               String.format(
                  Locale.ROOT,
                  "[калибровка] %s: от %d %d %d до %d %d %d",
                  имя,
                  рамка.method_35415(),
                  рамка.method_35416(),
                  рамка.method_35417(),
                  рамка.method_35418(),
                  рамка.method_35419(),
                  рамка.method_35420()
               )
            ),
            false
         );
         return 1;
      }
   }

   private static int строить(class_2168 кто, long зерно) throws CommandSyntaxException {
      class_3222 игрок = кто.method_9207();
      class_3218 мир = игрок.method_51469();
      class_2338 начало = прежнее(мир, ДОМА[0]);
      if (начало == null) {
         int x = игрок.method_31477() + 3;
         int z = игрок.method_31479() + 3;
         начало = new class_2338(x, мир.method_8624(class_2903.field_13203, x, z), z);
      }

      int плохо = записать(кто, мир, ДОМА, начало, зерно, поле(мир, начало, 10, 10, зерно));
      class_2338 н = начало;
      кто.method_9226(
         () -> class_2561.method_43470(
            String.format(
               Locale.ROOT,
               "[калибровка] 100 участков от %d %d %d%s. На белый бетон у таблички — шерсть: зелёная — дом, красная — не дом, жёлтая — не знаю. F9 лучше выключить. Потом /калибровка итог",
               н.method_10263(),
               н.method_10264(),
               н.method_10260(),
               плохо == 0 ? "" : ", не встало блоков: " + плохо
            )
         ),
         false
      );
      return 1;
   }

   private static int пещеры(class_2168 кто, long зерно) throws CommandSyntaxException {
      class_3222 игрок = кто.method_9207();
      class_3218 мир = игрок.method_51469();
      class_2338 начало = прежнее(мир, ПЕЩЕРЫ[0]);
      class_2338 дома = прежнее(мир, ДОМА[0]);
      if (начало == null && дома != null) {
         начало = дома.method_10069(0, 0, -130);
      }

      if (начало == null) {
         int x = игрок.method_31477() + 3;
         int z = игрок.method_31479() + 3;
         начало = new class_2338(x, мир.method_8624(class_2903.field_13203, x, z), z);
      }

      int плохо = записать(кто, мир, ПЕЩЕРЫ, начало, зерно, поле(мир, начало, 6, 6, (угол, номер) -> CavePlots.построить(мир, угол, номер, зерно)));
      class_2338 н = начало;
      кто.method_9226(
         () -> class_2561.method_43470(
            String.format(
               Locale.ROOT,
               "[калибровка] %d пещерных участков от %d %d %d%s. Шерсть — так же. В этот раз можно заглядывать в сундуки. Потом /калибровка итог",
               36,
               н.method_10263(),
               н.method_10264(),
               н.method_10260(),
               плохо == 0 ? "" : ", не встало блоков: " + плохо
            )
         ),
         false
      );
      return 1;
   }

   private static int записать(class_2168 кто, class_3218 мир, String[] файлы, class_2338 начало, long зерно, List<HomePlots.Участок> участки) {
      int неВстало = 0;
      StringBuilder опись = new StringBuilder("номер\tописание\n");

      for (HomePlots.Участок у : участки) {
         неВстало += у.неВстало();
         опись.append(у.номер()).append('\t').append(у.описание()).append('\n');
      }

      try {
         Path папка = папка();
         Files.writeString(
            папка.resolve(файлы[0]),
            String.format(
               Locale.ROOT,
               "%s\n%d\n%d %d %d\n%d\n",
               мир.method_8503().method_27728().method_150(),
               мир.method_8412(),
               начало.method_10263(),
               начало.method_10264(),
               начало.method_10260(),
               зерно
            ),
            StandardCharsets.UTF_8
         );
         Files.writeString(папка.resolve(файлы[1]), опись.toString(), StandardCharsets.UTF_8);
      } catch (IOException var11) {
         кто.method_9213(class_2561.method_43470("[калибровка] не записать: " + var11.getMessage()));
      }

      return неВстало;
   }

   private static int итог(class_2168 кто) {
      class_3218 мир = кто.method_9225();
      class_2338 дома = прежнее(мир, ДОМА[0]);
      class_2338 пещеры = прежнее(мир, ПЕЩЕРЫ[0]);
      if (дома == null && пещеры == null) {
         кто.method_9213(class_2561.method_43470("[калибровка] полей в этом мире нет — сперва /калибровка строить"));
         return 0;
      } else {
         if (дома != null) {
            итог(кто, мир, ДОМА, дома, 10);
         }

         if (пещеры != null) {
            итог(кто, мир, ПЕЩЕРЫ, пещеры, 6);
         }

         return 1;
      }
   }

   private static void итог(class_2168 кто, class_3218 мир, String[] файлы, class_2338 начало, int ряд) {
      List<HomePlots.Строка> строки = итог(мир, начало, ряд, ряд);
      Map<Integer, String> описания = new HashMap<>();
      int да = 0;
      int нет = 0;
      int незнаю = 0;

      try {
         Path папка = папка();
         Path опись = папка.resolve(файлы[1]);
         if (Files.exists(опись)) {
            for (String s : Files.readAllLines(опись, StandardCharsets.UTF_8)) {
               String[] ч = s.split("\t", 2);
               if (ч.length == 2 && ч[0].matches("\\d+")) {
                  описания.put(Integer.parseInt(ч[0]), ч[1]);
               }
            }
         }

         StringBuilder sx = new StringBuilder(шапка()).append('\n');

         for (HomePlots.Строка с : строки) {
            sx.append(строка(с, описания.get(с.номер()))).append('\n');
            if (с.ответ() != null) {
               if (с.ответ() == 1.0) {
                  да++;
               } else if (с.ответ() == 0.0) {
                  нет++;
               } else {
                  незнаю++;
               }
            }
         }

         Files.writeString(папка.resolve(файлы[2]), sx.toString(), StandardCharsets.UTF_8);
      } catch (IOException var15) {
         кто.method_9213(class_2561.method_43470("[калибровка] не записать: " + var15.getMessage()));
         return;
      }

      int зелёных = да;
      int красных = нет;
      int жёлтых = незнаю;
      кто.method_9226(
         () -> class_2561.method_43470(
            String.format(
               Locale.ROOT,
               "[калибровка] %s: дом — %d, не дом — %d, не знаю — %d, без ответа — %d. Записано в run/mcfriend/калибровка/%s",
               файлы == ПЕЩЕРЫ ? "пещеры" : "дома",
               зелёных,
               красных,
               жёлтых,
               строки.size() - зелёных - красных - жёлтых,
               файлы[2]
            )
         ),
         false
      );
   }

   private static class_2338 прежнее(class_3218 мир, String имя) {
      try {
         Path файл = папка().resolve(имя);
         if (!Files.exists(файл)) {
            return null;
         } else {
            List<String> s = Files.readAllLines(файл, StandardCharsets.UTF_8);
            if (s.size() >= 3 && s.get(0).equals(мир.method_8503().method_27728().method_150()) && s.get(1).trim().equals(Long.toString(мир.method_8412()))) {
               String[] ч = s.get(2).trim().split(" ");
               return new class_2338(Integer.parseInt(ч[0]), Integer.parseInt(ч[1]), Integer.parseInt(ч[2]));
            } else {
               return null;
            }
         }
      } catch (RuntimeException | IOException var5) {
         return null;
      }
   }

   private static Path папка() throws IOException {
      Path папка = FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("калибровка");
      Files.createDirectories(папка);
      return папка;
   }

   public static List<HomePlots.Участок> поле(class_3218 мир, class_2338 начало, int столбцов, int строк, long зерно) {
      return поле(мир, начало, столбцов, строк, (угол, номер) -> построить(мир, угол, номер, проект(зерно, номер)));
   }

   public static List<HomePlots.Участок> поле(class_3218 мир, class_2338 начало, int столбцов, int строк, HomePlots.Строитель строитель) {
      int ширина = столбцов * 20;
      int глубина = строк * 20;
      очистить(мир, начало, ширина + 1, глубина + 1);
      List<class_2338> забор = new ArrayList<>();

      for (int x = 0; x <= ширина; x++) {
         for (int z = 0; z <= глубина; z++) {
            if (x % 20 == 0 || z % 20 == 0) {
               class_2338 p = начало.method_10069(x, 0, z);
               мир.method_8652(p, class_2246.field_10620.method_9564(), 18);
               забор.add(p);
            }
         }
      }

      сомкнуть(мир, забор);
      List<HomePlots.Участок> участки = new ArrayList<>();

      for (int j = 0; j < строк; j++) {
         for (int i = 0; i < столбцов; i++) {
            int номер = j * столбцов + i + 1;
            class_2338 угол = начало.method_10069(i * 20, 0, j * 20);
            подставка(мир, угол, номер);
            участки.add(строитель.построить(угол, номер));
         }
      }

      return участки;
   }

   public static List<HomePlots.Строка> итог(class_3218 мир, class_2338 начало, int столбцов, int строк) {
      Placed отметки = Placed.of(мир);
      List<HomePlots.Строка> строки = new ArrayList<>();

      for (int j = 0; j < строк; j++) {
         for (int i = 0; i < столбцов; i++) {
            int номер = j * столбцов + i + 1;
            class_2338 угол = начало.method_10069(i * 20, 0, j * 20);

            for (int cx = угол.method_10263() >> 4; cx <= угол.method_10263() + 20 >> 4; cx++) {
               for (int cz = угол.method_10260() >> 4; cz <= угол.method_10260() + 20 >> 4; cz++) {
                  мир.method_8497(cx, cz);
               }
            }

            class_2338 шерсть = угол.method_10069(2, 1, 2);
            class_2680 s = мир.method_8320(шерсть);
            Double ответ = !s.method_27852(class_2246.field_10170) && !s.method_27852(class_2246.field_10028)
               ? (s.method_27852(class_2246.field_10314) ? 0.0 : (s.method_27852(class_2246.field_10490) ? 0.5 : null))
               : 1.0;
            boolean отмечена = отметки.есть(шерсть);
            if (отмечена) {
               отметки.снять(шерсть);
            }

            class_2338 центр = угол.method_10069(10, 0, 10);
            List<HomeGuess.Оценка> все = HomeGuess.оценить(мир, центр, 9);
            if (отмечена) {
               отметки.отметить(шерсть);
            }

            HomeGuess.Оценка своя = все.isEmpty() ? null : все.get(0);

            for (HomeGuess.Оценка о : все) {
               if (HomeGuess.внутри(о.зона(), центр.method_10263() + 0.5, центр.method_10260() + 0.5)) {
                  своя = о;
                  break;
               }
            }

            строки.add(new HomePlots.Строка(номер, ответ, все.size(), своя));
         }
      }

      return строки;
   }

   public static String шапка() {
      StringBuilder s = new StringBuilder("номер\tответ\tзон\tвероятность");

      for (HomeGuess.Улика у : HomeGuess.Улика.values()) {
         if (у != HomeGuess.Улика.СТЕНЫ) {
            s.append('\t').append(у.name());
         }
      }

      for (HomeGuess.Материал м : HomeGuess.Материал.values()) {
         s.append('\t').append(м.name());
      }

      return s.append("\tПРИРОДНЫЕ\tплощадь\tописание").toString();
   }

   public static String строка(HomePlots.Строка с, String описание) {
      HomeGuess.Оценка о = с.оценка();
      StringBuilder s = new StringBuilder();
      s.append(с.номер())
         .append('\t')
         .append(с.ответ() == null ? "-" : (с.ответ() == 1.0 ? "1" : (с.ответ() == 0.0 ? "0" : "0.5")))
         .append('\t')
         .append(с.зон());
      s.append('\t').append(о == null ? "-" : String.format(Locale.ROOT, "%.3f", о.вероятность()));

      for (HomeGuess.Улика у : HomeGuess.Улика.values()) {
         if (у != HomeGuess.Улика.СТЕНЫ) {
            s.append('\t').append(о != null && о.есть(у) ? 1 : 0);
         }
      }

      for (HomeGuess.Материал м : HomeGuess.Материал.values()) {
         s.append('\t').append(о == null ? "0" : String.format(Locale.ROOT, "%.3f", о.признаки().доля(м)));
      }

      s.append('\t').append(о == null ? "0" : String.format(Locale.ROOT, "%.3f", о.признаки().природные()));
      s.append('\t').append(о == null ? 0 : о.признаки().площадь());
      return s.append('\t').append(описание == null ? "" : описание).toString();
   }

   public static void очистить(class_3218 мир, class_2338 начало, int ширина, int глубина) {
      class_2680 воздух = class_2246.field_10124.method_9564();
      class_2680 трава = class_2246.field_10219.method_9564();
      class_2339 p = new class_2339();

      for (int x = 0; x < ширина; x++) {
         for (int z = 0; z < глубина; z++) {
            p.method_10103(начало.method_10263() + x, начало.method_10264() - 1, начало.method_10260() + z);
            if (!мир.method_8320(p).method_27852(class_2246.field_10219)) {
               мир.method_8652(p, трава, 18);
            }

            for (int y = 0; y <= 12; y++) {
               p.method_33098(начало.method_10264() + y);
               if (!мир.method_8320(p).method_26215()) {
                  мир.method_8652(p, воздух, 18);
               }
            }
         }
      }
   }

   private static void подставка(class_3218 мир, class_2338 угол, int номер) {
      мир.method_8652(угол.method_10069(2, 0, 2), class_2246.field_10107.method_9564(), 18);
      class_2338 знак = угол.method_10069(2, 0, 3);
      мир.method_8652(знак, class_2246.field_10121.method_9564(), 18);
      if (мир.method_8321(знак) instanceof class_2625 табличка) {
         табличка.method_49840(
            табличка.method_49853()
               .method_49857(0, class_2561.method_43470("участок " + номер))
               .method_49857(1, class_2561.method_43470("зелёная — дом"))
               .method_49857(2, class_2561.method_43470("красная — нет"))
               .method_49857(3, class_2561.method_43470("жёлтая — не знаю")),
            true
         );
      }
   }

   static void сомкнуть(class_3218 мир, List<class_2338> где) {
      for (class_2338 p : где) {
         class_2680 было = мир.method_8320(p);
         class_2680 стало = class_2248.method_9510(было, мир, p);
         if (стало != было) {
            мир.method_8652(p, стало, 18);
         }
      }
   }

   public static HomePlots.Проект проект(long зерно, int номер) {
      if (номер <= 15) {
         return якорь(номер);
      } else {
         Random r = new Random(зерно * 1000003L + номер);
         HomePlots.Проект п = new HomePlots.Проект();
         п.цвет = r.nextInt(КОВРЫ.length);
         п.фонарь = r.nextBoolean();
         п.стена = материал(r, r.nextInt(МАТЕРИАЛЫ.length));
         double к = r.nextDouble();
         п.вид = к < 0.68
            ? HomePlots.Вид.ДОМ
            : (
               к < 0.74
                  ? HomePlots.Вид.НАВЕС
                  : (
                     к < 0.78
                        ? HomePlots.Вид.СТЕНА
                        : (
                           к < 0.81
                              ? HomePlots.Вид.УГОЛ
                              : (
                                 к < 0.84
                                    ? HomePlots.Вид.ЗАГОН
                                    : (
                                       к < 0.86
                                          ? HomePlots.Вид.СТОЛБ
                                          : (
                                             к < 0.91
                                                ? HomePlots.Вид.ПЛОЩАДКА
                                                : (к < 0.94 ? HomePlots.Вид.БАШНЯ : (к < 0.97 ? HomePlots.Вид.СУНДУКИ : HomePlots.Вид.КРОВАТЬ))
                                          )
                                    )
                              )
                        )
                  )
            );
         switch (п.вид) {
            case ДОМ: {
               double р = r.nextDouble();
               int[] размер = р < 0.07
                  ? new int[]{1, 2}
                  : (
                     р < 0.32
                        ? new int[]{3, 3}
                        : (
                           р < 0.4
                              ? new int[]{3, 5}
                              : (р < 0.47 ? new int[]{5, 3} : (р < 0.8 ? new int[]{5, 5} : (р < 0.92 ? new int[]{7, 5} : new int[]{7, 7})))
                        )
                  );
               п.ш = размер[0];
               п.г = размер[1];
               double h = r.nextDouble();
               п.в = h < 0.3 ? 2 : (h < 0.85 ? 3 : 4);
               if (r.nextDouble() < 0.25) {
                  if (r.nextBoolean()) {
                     п.углы = r.nextBoolean() ? class_2246.field_10431 : class_2246.field_10037;
                  } else {
                     п.низ = r.nextBoolean() ? class_2246.field_10445 : class_2246.field_10056;
                  }
               }

               double кр = r.nextDouble();
               п.крыша = кр < 0.2 ? null : (кр < 0.65 ? п.стена : (кр < 0.9 ? КРЫШИ[r.nextInt(КРЫШИ.length)] : class_2246.field_10033));
               double вх = r.nextDouble();
               п.вход = вх < 0.1 ? HomePlots.Вход.НЕТ : (вх < 0.4 ? HomePlots.Вход.ПРОЁМ : (вх < 0.9 ? HomePlots.Вход.ДВЕРЬ : HomePlots.Вход.ЖЕЛЕЗНАЯ));
               double ок = r.nextDouble();
               п.окна = ок < 0.5 ? HomePlots.Окна.НЕТ : (ок < 0.75 ? HomePlots.Окна.СТЕКЛО : HomePlots.Окна.ПАНЕЛИ);
               double пл = r.nextDouble();
               п.пол = пл < 0.6 ? null : (пл < 0.8 ? class_2246.field_10161 : (пл < 0.9 ? class_2246.field_10445 : class_2246.field_10056));
               п.кровать = r.nextDouble() < 0.5;
               double сн = r.nextDouble();
               п.сундук = сн < 0.45 ? -1 : (сн < 0.65 ? 0 : 1);
               п.верстак = r.nextDouble() < 0.35;
               п.печь = r.nextDouble() < 0.3;
               п.свет = r.nextDouble() < 0.55;
               п.ковры = r.nextDouble() < 0.25;
               п.горшки = r.nextDouble() < 0.2;
               п.полки = r.nextDouble() < 0.15;
               п.знамя = r.nextDouble() < 0.1;
               п.свечи = r.nextDouble() < 0.1;
               break;
            }
            case НАВЕС:
               п.ш = r.nextBoolean() ? 3 : 5;
               п.г = 3;
               п.в = 2 + r.nextInt(2);
               п.крыша = п.стена;
               п.кровать = r.nextDouble() < 0.5;
               п.сундук = r.nextDouble() < 0.5 ? r.nextInt(2) : -1;
               п.свет = r.nextDouble() < 0.4;
               break;
            case СТЕНА:
               п.ш = 5 + r.nextInt(5);
               п.в = 2 + r.nextInt(3);
               break;
            case УГОЛ:
               п.в = 2 + r.nextInt(2);
               п.кровать = r.nextDouble() < 0.4;
               п.сундук = r.nextDouble() < 0.4 ? 1 : -1;
               п.свет = r.nextDouble() < 0.3;
               break;
            case ЗАГОН:
               п.стена = class_2246.field_10620;
               break;
            case СТОЛБ:
               п.стена = материал(r, r.nextInt(2));
               п.в = 4 + r.nextInt(5);
               break;
            case ПЛОЩАДКА: {
               п.ш = 5;
               п.г = 5;
               double пл = r.nextDouble();
               п.пол = пл < 0.3 ? null : (пл < 0.65 ? class_2246.field_10161 : (пл < 0.85 ? class_2246.field_10445 : class_2246.field_10056));
               п.кровать = r.nextDouble() < 0.7;
               п.сундук = r.nextDouble() < 0.6 ? r.nextInt(2) : -1;
               п.верстак = r.nextDouble() < 0.5;
               п.печь = r.nextDouble() < 0.3;
               п.свет = r.nextDouble() < 0.5;
               break;
            }
            case БАШНЯ:
               п.ш = 3;
               п.г = 3;
               п.в = 6 + r.nextInt(3);
               п.крыша = п.стена;
               п.окна = r.nextDouble() < 0.6 ? HomePlots.Окна.СТЕКЛО : HomePlots.Окна.НЕТ;
               п.кровать = r.nextDouble() < 0.4;
               п.сундук = r.nextDouble() < 0.4 ? 1 : -1;
               п.свет = r.nextDouble() < 0.5;
               break;
            case СУНДУКИ:
               п.сундук = r.nextDouble() < 0.7 ? 1 : 0;
               break;
            case КРОВАТЬ:
               п.кровать = true;
               п.свет = r.nextBoolean();
         }

         return п;
      }
   }

   private static class_2248 материал(Random r, int группа) {
      class_2248[] ряд = МАТЕРИАЛЫ[группа];
      return ряд[r.nextInt(ряд.length)];
   }

   private static HomePlots.Проект якорь(int номер) {
      HomePlots.Проект п = new HomePlots.Проект();
      switch (номер) {
         case 1:
            п.вид = HomePlots.Вид.СТЕНА;
            п.ш = 7;
            break;
         case 2:
            коробка(п, 5, 5, 3, class_2246.field_10161, null, HomePlots.Вход.ПРОЁМ, HomePlots.Окна.НЕТ);
            п.сундук = 0;
            break;
         case 3:
            коробка(п, 5, 5, 3, class_2246.field_10161, class_2246.field_10161, HomePlots.Вход.ДВЕРЬ, HomePlots.Окна.СТЕКЛО);
            п.кровать = true;
            п.сундук = 1;
            п.верстак = true;
            п.печь = true;
            п.свет = true;
            п.ковры = true;
            п.горшки = true;
            break;
         case 4:
            коробка(п, 3, 3, 2, class_2246.field_10566, null, HomePlots.Вход.НЕТ, HomePlots.Окна.НЕТ);
            п.кровать = true;
            п.сундук = 1;
            break;
         case 5:
            коробка(п, 3, 3, 3, class_2246.field_10566, class_2246.field_10566, HomePlots.Вход.ДВЕРЬ, HomePlots.Окна.НЕТ);
            п.кровать = true;
            п.сундук = 1;
            п.верстак = true;
            п.свет = true;
            break;
         case 6:
            коробка(п, 3, 3, 3, class_2246.field_10445, class_2246.field_10445, HomePlots.Вход.ДВЕРЬ, HomePlots.Окна.НЕТ);
            п.кровать = true;
            break;
         case 7:
            коробка(п, 5, 5, 3, class_2246.field_10445, class_2246.field_10445, HomePlots.Вход.ДВЕРЬ, HomePlots.Окна.ПАНЕЛИ);
            п.кровать = true;
            п.сундук = 1;
            п.верстак = true;
            п.печь = true;
            п.свет = true;
            п.ковры = true;
            break;
         case 8:
            коробка(п, 5, 5, 3, class_2246.field_10056, class_2246.field_10056, HomePlots.Вход.ДВЕРЬ, HomePlots.Окна.СТЕКЛО);
            break;
         case 9:
            коробка(п, 3, 3, 3, class_2246.field_10033, class_2246.field_10033, HomePlots.Вход.ДВЕРЬ, HomePlots.Окна.НЕТ);
            п.кровать = true;
            break;
         case 10:
            коробка(п, 3, 3, 3, class_2246.field_10161, class_2246.field_10161, HomePlots.Вход.ДВЕРЬ, HomePlots.Окна.НЕТ);
            п.кровать = true;
            break;
         case 11:
            коробка(п, 1, 2, 2, class_2246.field_10566, class_2246.field_10566, HomePlots.Вход.НЕТ, HomePlots.Окна.НЕТ);
            п.кровать = true;
            break;
         case 12:
            коробка(п, 3, 3, 3, class_2246.field_10515, class_2246.field_10515, HomePlots.Вход.ПРОЁМ, HomePlots.Окна.НЕТ);
            п.кровать = true;
            п.сундук = 1;
            break;
         case 13:
            коробка(п, 5, 5, 3, class_2246.field_10431, class_2246.field_10161, HomePlots.Вход.ДВЕРЬ, HomePlots.Окна.СТЕКЛО);
            п.кровать = true;
            п.сундук = 1;
            break;
         case 14:
            коробка(п, 5, 5, 3, class_2246.field_10161, class_2246.field_10161, HomePlots.Вход.ДВЕРЬ, HomePlots.Окна.СТЕКЛО);
            п.сундук = 1;
            п.верстак = true;
            п.печь = true;
            п.свет = true;
            п.ковры = true;
            п.полки = true;
            break;
         default:
            п.вид = HomePlots.Вид.ПЛОЩАДКА;
            п.ш = 5;
            п.г = 5;
            п.кровать = true;
            п.сундук = 1;
            п.верстак = true;
            п.свет = true;
      }

      return п;
   }

   private static void коробка(HomePlots.Проект п, int ш, int г, int в, class_2248 стена, class_2248 крыша, HomePlots.Вход вход, HomePlots.Окна окна) {
      п.вид = HomePlots.Вид.ДОМ;
      п.ш = ш;
      п.г = г;
      п.в = в;
      п.стена = стена;
      п.крыша = крыша;
      п.вход = вход;
      п.окна = окна;
   }

   public static HomePlots.Участок построить(class_3218 мир, class_2338 угол, int номер, HomePlots.Проект п) {
      HomePlots.Стройка с = new HomePlots.Стройка(мир, угол);

      String что = switch (п.вид) {
         case ДОМ -> стены(с, п, false, false);
         case НАВЕС -> стены(с, п, true, false);
         case СТЕНА -> стена(с, п);
         case УГОЛ -> угол(с, п);
         case ЗАГОН -> загон(с);
         case СТОЛБ -> столб(с, п);
         case ПЛОЩАДКА -> площадка(с, п);
         case БАШНЯ -> стены(с, п, false, true);
         case СУНДУКИ -> сундуки(с, п);
         case КРОВАТЬ -> кровать(с, п);
      };
      сомкнуть(мир, с.свои);

      for (class_2338 p : с.свои) {
         if (мир.method_8320(p).method_26215()) {
            с.неВстало++;
         }
      }

      String обстановка = String.join(", ", с.обстановка);
      return new HomePlots.Участок(номер, с.свои.size(), с.неВстало, что + (обстановка.isEmpty() ? "" : "; " + обстановка));
   }

   private static String стены(HomePlots.Стройка с, HomePlots.Проект п, boolean безЮга, boolean лестница) {
      int ix0 = 10 - п.ш / 2;
      int iz0 = 10 - п.г / 2;
      int ix1 = ix0 + п.ш - 1;
      int iz1 = iz0 + п.г - 1;
      int дверьX = ix0 + п.ш / 2;
      boolean вход = !безЮга && п.вход != HomePlots.Вход.НЕТ;
      if (п.пол != null) {
         for (int x = ix0; x <= ix1; x++) {
            for (int z = iz0; z <= iz1; z++) {
               с.блок(x, -1, z, п.пол.method_9564());
            }
         }
      }

      for (int y = 0; y < п.в; y++) {
         for (int x = ix0 - 1; x <= ix1 + 1; x++) {
            for (int z = iz0 - 1; z <= iz1 + 1; z++) {
               boolean запад = x == ix0 - 1;
               boolean восток = x == ix1 + 1;
               boolean север = z == iz0 - 1;
               boolean юг = z == iz1 + 1;
               if (запад || восток || север || юг) {
                  boolean угол = (запад || восток) && (север || юг);
                  if (!юг || угол || !безЮга && (!вход || x != дверьX || y > 1)) {
                     boolean окно = п.окна != HomePlots.Окна.НЕТ
                        && !угол
                        && (y == 1 || y == 4 && п.в >= 6)
                        && (север && x == дверьX && п.ш >= 3 || (запад || восток) && z == iz0 + п.г / 2 && п.г >= 3);
                     class_2248 б = окно
                        ? (п.окна == HomePlots.Окна.СТЕКЛО ? class_2246.field_10033 : class_2246.field_10285)
                        : (угол && п.углы != null ? п.углы : (y == 0 && п.низ != null ? п.низ : п.стена));
                     с.блок(x, y, z, б.method_9564());
                  }
               }
            }
         }
      }

      if (вход && п.вход != HomePlots.Вход.ПРОЁМ) {
         дверь(с, дверьX, iz1 + 1, п.вход == HomePlots.Вход.ЖЕЛЕЗНАЯ ? class_2246.field_9973 : class_2246.field_10149);
      }

      if (п.крыша != null) {
         for (int x = ix0 - 1; x <= ix1 + 1; x++) {
            for (int zx = iz0 - 1; zx <= iz1 + 1; zx++) {
               с.блок(x, п.в, zx, п.крыша.method_9564());
            }
         }
      }

      if (лестница) {
         for (int y = 0; y < п.в; y++) {
            с.блок(ix0, y, iz0, (class_2680)class_2246.field_9983.method_9564().method_11657(class_2399.field_11253, class_2350.field_11035));
         }

         с.занять(ix0, iz0);
      }

      if (вход) {
         с.проход(дверьX, iz1);
      }

      обставить(с, п, ix0, iz0, ix1, iz1);
      String вид = безЮга ? "навес, юг открыт" : (лестница ? "башня" : "дом");
      StringBuilder s = new StringBuilder(String.format(Locale.ROOT, "%s %d×%d×%d; стены %s", вид, п.ш, п.г, п.в, имя(п.стена)));
      if (п.углы != null) {
         s.append(" + углы ").append(имя(п.углы));
      }

      if (п.низ != null) {
         s.append(" + низ ").append(имя(п.низ));
      }

      s.append("; крыша ").append(п.крыша == null ? "нет" : имя(п.крыша));
      if (!безЮга) {
         s.append("; вход ").append(switch (п.вход) {
            case НЕТ -> "нет";
            case ПРОЁМ -> "проём";
            case ДВЕРЬ -> "дверь";
            case ЖЕЛЕЗНАЯ -> "железная дверь";
         });
      }
      s.append("; окна ").append(switch (п.окна) {
         case НЕТ -> "нет";
         case СТЕКЛО -> "стекло";
         case ПАНЕЛИ -> "панели";
      });
      if (п.пол != null) {
         s.append("; пол ").append(имя(п.пол));
      }

      if (лестница) {
         s.append("; лестница");
      }

      return s.toString();
   }

   private static String стена(HomePlots.Стройка с, HomePlots.Проект п) {
      int x0 = 10 - п.ш / 2;

      for (int y = 0; y < п.в; y++) {
         for (int x = x0; x < x0 + п.ш; x++) {
            с.блок(x, y, 10, п.стена.method_9564());
         }
      }

      return String.format(Locale.ROOT, "стена %d в длину, %d в высоту; %s", п.ш, п.в, имя(п.стена));
   }

   private static String угол(HomePlots.Стройка с, HomePlots.Проект п) {
      for (int y = 0; y < п.в; y++) {
         for (int i = 7; i <= 13; i++) {
            с.блок(i, y, 7, п.стена.method_9564());
            if (i > 7) {
               с.блок(7, y, i, п.стена.method_9564());
            }
         }
      }

      обставить(с, п, 8, 8, 10, 10);
      return String.format(Locale.ROOT, "угол из двух стен по 7, высота %d; %s", п.в, имя(п.стена));
   }

   private static String загон(HomePlots.Стройка с) {
      for (int x = 7; x <= 13; x++) {
         for (int z = 7; z <= 13; z++) {
            boolean край = x == 7 || x == 13 || z == 7 || z == 13;
            if (край) {
               if (x == 10 && z == 13) {
                  с.блок(x, 0, z, (class_2680)class_2246.field_10188.method_9564().method_11657(class_2349.field_11177, class_2350.field_11035));
               } else {
                  с.блок(x, 0, z, class_2246.field_10620.method_9564());
               }
            }
         }
      }

      return "загон 7×7 из забора с калиткой";
   }

   private static String столб(HomePlots.Стройка с, HomePlots.Проект п) {
      for (int y = 0; y < п.в; y++) {
         с.блок(10, y, 10, п.стена.method_9564());
      }

      return String.format(Locale.ROOT, "столб высотой %d; %s", п.в, имя(п.стена));
   }

   private static String площадка(HomePlots.Стройка с, HomePlots.Проект п) {
      if (п.пол != null) {
         for (int x = 8; x <= 12; x++) {
            for (int z = 8; z <= 12; z++) {
               с.блок(x, -1, z, п.пол.method_9564());
            }
         }
      }

      int край = п.пол == null ? 1 : 2;
      обставить(с, п, 10 - край, 10 - край, 10 + край, 10 + край);
      return "под открытым небом, пол " + (п.пол == null ? "трава" : имя(п.пол));
   }

   private static String сундуки(HomePlots.Стройка с, HomePlots.Проект п) {
      for (int x = 7; x <= 11; x += 2) {
         сундук(с, x, 10, п.сундук > 0);
      }

      с.обстановка.clear();
      return п.сундук > 0 ? "три сундука с вещами в поле" : "три пустых сундука в поле";
   }

   private static String кровать(HomePlots.Стройка с, HomePlots.Проект п) {
      кровать(с, 10, 10, КРОВАТИ[п.цвет]);
      if (п.свет) {
         с.блок(12, 0, 10, class_2246.field_10336.method_9564());
      }

      return п.свет ? "кровать в поле, рядом факел" : "кровать в поле";
   }

   static void обставить(HomePlots.Стройка с, HomePlots.Проект п, int ix0, int iz0, int ix1, int iz1) {
      if (п.кровать && iz1 > iz0) {
         for (int x : new int[]{ix0, ix1}) {
            if (с.свободно(x, iz0) && с.свободно(x, iz0 + 1)) {
               кровать(с, x, iz0, КРОВАТИ[п.цвет]);
               с.обстановка.add("кровать");
               break;
            }
         }
      }

      if (п.сундук >= 0) {
         int[] к = с.место(ix0, iz0, ix1, iz1, ix1, iz0);
         if (к != null) {
            сундук(с, к[0], к[1], п.сундук > 0);
         }
      }

      мебель(с, п.верстак, class_2246.field_9980, "верстак", ix0, iz0, ix1, iz1, ix1, iz0 + 1);
      мебель(с, п.печь, class_2246.field_10181, "печь", ix0, iz0, ix1, iz1, ix1 - 1, iz0);
      if (п.полки) {
         мебель(с, true, class_2246.field_10504, "книжные полки", ix0, iz0, ix1, iz1, ix0 + 1, iz0);
         мебель(с, true, class_2246.field_10504, null, ix0, iz0, ix1, iz1, ix0 + 2, iz0);
      }

      мебель(с, п.свет, п.фонарь ? class_2246.field_16541 : class_2246.field_10336, п.фонарь ? "фонарь" : "факел", ix0, iz0, ix1, iz1, ix0, iz1);
      мебель(с, п.горшки, ГОРШКИ[п.цвет % ГОРШКИ.length], "горшок с цветком", ix0, iz0, ix1, iz1, ix1, iz1);
      мебель(с, п.знамя, class_2246.field_10154, "знамя", ix0, iz0, ix1, iz1, ix0 + 1, iz1);
      мебель(с, п.свечи, class_2246.field_27099, "свеча", ix0, iz0, ix1, iz1, ix1 - 1, iz1);
      if (п.ковры) {
         int ковров = 0;

         for (int xx = ix0; xx <= ix1; xx++) {
            for (int z = iz0; z <= iz1; z++) {
               if (!с.стоит(xx, z)) {
                  с.блок(xx, 0, z, КОВРЫ[п.цвет].method_9564());
                  с.занять(xx, z);
                  ковров++;
               }
            }
         }

         if (ковров > 0) {
            с.обстановка.add("ковры");
         }
      }
   }

   private static void мебель(HomePlots.Стройка с, boolean надо, class_2248 б, String слово, int ix0, int iz0, int ix1, int iz1, int x, int z) {
      if (надо) {
         int[] к = с.место(ix0, iz0, ix1, iz1, x, z);
         if (к != null) {
            с.блок(к[0], 0, к[1], б.method_9564());
            if (слово != null) {
               с.обстановка.add(слово);
            }
         }
      }
   }

   static void сундук(HomePlots.Стройка с, int x, int z, boolean вещи) {
      с.блок(x, 0, z, class_2246.field_10034.method_9564());
      с.занять(x, z);
      if (вещи && с.мир.method_8321(с.угол.method_10069(x, 0, z)) instanceof class_2595 ящик) {
         ящик.method_5447(0, new class_1799(class_1802.field_8229, 6));
         ящик.method_5447(1, new class_1799(class_1802.field_20412, 32));
      }

      с.обстановка.add(вещи ? "сундук с вещами" : "пустой сундук");
   }

   static void кровать(HomePlots.Стройка с, int x, int z, class_2248 кровать) {
      class_2680 голова = (class_2680)((class_2680)кровать.method_9564().method_11657(class_2244.field_11177, class_2350.field_11043))
         .method_11657(class_2244.field_9967, class_2742.field_12560);
      с.блок(x, 0, z, голова);
      с.блок(x, 0, z + 1, (class_2680)голова.method_11657(class_2244.field_9967, class_2742.field_12557));
      с.занять(x, z);
      с.занять(x, z + 1);
   }

   static void дверь(HomePlots.Стройка с, int x, int z, class_2248 дверь) {
      class_2680 низ = (class_2680)((class_2680)дверь.method_9564().method_11657(class_2323.field_10938, class_2350.field_11043))
         .method_11657(class_2323.field_10946, class_2756.field_12607);
      с.блок(x, 0, z, низ);
      с.блок(x, 1, z, (class_2680)низ.method_11657(class_2323.field_10946, class_2756.field_12609));
   }

   static String имя(class_2248 б) {
      return б.method_9518().getString();
   }

   public static enum Вид {
      ДОМ,
      НАВЕС,
      СТЕНА,
      УГОЛ,
      ЗАГОН,
      СТОЛБ,
      ПЛОЩАДКА,
      БАШНЯ,
      СУНДУКИ,
      КРОВАТЬ;
   }

   public static enum Вход {
      НЕТ,
      ПРОЁМ,
      ДВЕРЬ,
      ЖЕЛЕЗНАЯ;
   }

   public static enum Окна {
      НЕТ,
      СТЕКЛО,
      ПАНЕЛИ;
   }

   public static final class Проект {
      public HomePlots.Вид вид = HomePlots.Вид.ДОМ;
      public int ш = 3;
      public int г = 3;
      public int в = 3;
      public class_2248 стена = class_2246.field_10161;
      public class_2248 углы;
      public class_2248 низ;
      public class_2248 крыша;
      public class_2248 пол;
      public HomePlots.Вход вход = HomePlots.Вход.ДВЕРЬ;
      public HomePlots.Окна окна = HomePlots.Окна.НЕТ;
      public boolean кровать;
      public int сундук = -1;
      public boolean верстак;
      public boolean печь;
      public boolean свет;
      public boolean фонарь;
      public boolean ковры;
      public boolean горшки;
      public boolean полки;
      public boolean знамя;
      public boolean свечи;
      public int цвет;
   }

   public interface Строитель {
      HomePlots.Участок построить(class_2338 var1, int var2);
   }

   static final class Стройка {
      final class_3218 мир;
      final class_2338 угол;
      final Placed отметки;
      final List<class_2338> свои = new ArrayList<>();
      final List<String> обстановка = new ArrayList<>();
      private final Set<Integer> занято = new HashSet<>();
      private final Set<Integer> проход = new HashSet<>();
      int неВстало;

      Стройка(class_3218 мир, class_2338 угол) {
         this.мир = мир;
         this.угол = угол;
         this.отметки = Placed.of(мир);
      }

      void блок(int x, int y, int z, class_2680 state) {
         class_2338 p = this.угол.method_10069(x, y, z);
         this.мир.method_8652(p, state, 18);
         if (this.мир.method_8320(p).method_27852(state.method_26204())) {
            this.отметки.отметить(p);
            this.свои.add(p);
         } else {
            this.неВстало++;
         }
      }

      void занять(int x, int z) {
         this.занято.add(x * 64 + z);
      }

      void проход(int x, int z) {
         this.проход.add(x * 64 + z);
      }

      boolean стоит(int x, int z) {
         return this.занято.contains(x * 64 + z);
      }

      boolean свободно(int x, int z) {
         return !this.стоит(x, z) && !this.проход.contains(x * 64 + z);
      }

      int[] место(int ix0, int iz0, int ix1, int iz1, int x, int z) {
         if (x >= ix0 && x <= ix1 && z >= iz0 && z <= iz1 && this.свободно(x, z)) {
            this.занять(x, z);
            return new int[]{x, z};
         } else {
            for (int zz = iz0; zz <= iz1; zz++) {
               for (int xx = ix0; xx <= ix1; xx++) {
                  if (this.свободно(xx, zz)) {
                     this.занять(xx, zz);
                     return new int[]{xx, zz};
                  }
               }
            }

            return null;
         }
      }
   }

   public record Строка(int номер, Double ответ, int зон, HomeGuess.Оценка оценка) {
   }

   public record Участок(int номер, int блоков, int неВстало, String описание) {
   }
}
