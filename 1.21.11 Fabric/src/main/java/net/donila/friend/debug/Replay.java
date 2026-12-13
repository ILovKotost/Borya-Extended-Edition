package net.donila.friend.debug;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.zip.GZIPInputStream;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Move;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Load;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopping;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1268;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1531;
import net.minecraft.class_1799;
import net.minecraft.class_1935;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2248;
import net.minecraft.class_2259;
import net.minecraft.class_2338;
import net.minecraft.class_2390;
import net.minecraft.class_2404;
import net.minecraft.class_243;
import net.minecraft.class_2498;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_7923;
import net.minecraft.class_8109;
import net.minecraft.class_7225.class_7226;
import net.minecraft.server.MinecraftServer;
import org.joml.Vector3f;

public final class Replay {
   public static final String МЕТКА = "mcfriend_povtor";
   static final Path ПАПКА = Path.of(System.getProperty("mcfriend.replays", net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("mcfriend-debug/replays").toString()));
   private static final int ДО_БЕДЫ = 400;
   private static final int ЧАСТИЦЫ_КАЖДЫЕ = 10;
   private static final int ФЛАГИ = 50;
   private static Replay.Показ идёт;
   private static final int КАНАЛ_ПОВТОРА = 3;

   private Replay() {
   }

   private static Replay.Запись прочитать(Path файл) throws IOException {
      Replay.Запись з = new Replay.Запись();
      class_7226<class_2248> реестр = class_7923.field_41175;

      for (String строка : Files.readAllLines(файл, StandardCharsets.UTF_8)) {
         if (!строка.isEmpty() && !строка.startsWith("#")) {
            String[] ч = строка.split(" ");

            try {
               String плохо = ч[0];
               int тик;
               switch (плохо) {
                  case "поход":
                     з.номер = Integer.parseInt(ч[1]);
                     continue;
                  case "сид":
                     з.сид = Long.parseLong(ч[1]);
                     continue;
                  case "цель":
                     з.цель = new class_2338(Integer.parseInt(ч[1]), Integer.parseInt(ч[2]), Integer.parseInt(ч[3]));
                     continue;
                  case "т":
                     тик = Integer.parseInt(ч[1]);
                     if (з.первый < 0) {
                        з.первый = тик;
                     }
                     break;
                  case "б":
                     з.блоки
                        .add(
                           new Replay.Блок(
                              Integer.parseInt(ч[1]),
                              new class_2338(Integer.parseInt(ч[2]), Integer.parseInt(ч[3]), Integer.parseInt(ч[4])),
                              class_2259.method_41957(реестр, ч[5], false).comp_622(),
                              class_2259.method_41957(реестр, ч[6], false).comp_622()
                           )
                        );
                     continue;
                  case "п":
                     List<class_2338> куда = new ArrayList<>();
                     List<String> виды = new ArrayList<>();
                     if (!"-".equals(ч[3])) {
                        for (String ход : ч[3].split(";")) {
                           String[] к = ход.split(",");
                           куда.add(new class_2338(Integer.parseInt(к[0]), Integer.parseInt(к[1]), Integer.parseInt(к[2])));
                           виды.add(к[3]);
                        }
                     }

                     з.пути.put(Integer.parseInt(ч[1]), new Replay.Путь(куда, виды));
                     continue;
                  case "р":
                     з.руки.put(Integer.parseInt(ч[1]), ч[2]);
                     continue;
                  case "м":
                     з.взмахи.add(Integer.parseInt(ч[1]));
                     continue;
                  case "у":
                     з.удары.put(Integer.parseInt(ч[1]), ч[2]);
                     continue;
                  case "мб":
                     з.злые
                        .computeIfAbsent(Integer.parseInt(ч[1]), т -> new ArrayList<>())
                        .add(
                           new Replay.Злой(
                              Integer.parseInt(ч[2]),
                              ч[3],
                              Double.parseDouble(ч[4]),
                              Double.parseDouble(ч[5]),
                              Double.parseDouble(ч[6]),
                              Float.parseFloat(ч[7]),
                              Float.parseFloat(ч[8]),
                              Float.parseFloat(ч[9]),
                              "1".equals(ч[10]),
                              ч[11]
                           )
                        );
                     continue;
                  case "ты":
                     з.ты
                        .put(
                           Integer.parseInt(ч[1]),
                           new Replay.Игрок(
                              Double.parseDouble(ч[2]), Double.parseDouble(ч[3]), Double.parseDouble(ч[4]), Float.parseFloat(ч[5]), "1".equals(ч[6])
                           )
                        );
                     continue;
                  case "д":
                     з.дела.put(Integer.parseInt(ч[1]), ч.length > 2 ? ч[2].replace('_', ' ') : "");
                     continue;
                  case "с":
                     з.слова.put(Integer.parseInt(ч[1]), ч.length > 2 ? ч[2].replace('_', ' ') : "");
                     continue;
                  case "итог":
                     з.итог = ч[1].replace('_', ' ');
                     з.почему = ч[2].replace('_', ' ');
                  default:
                     continue;
               }

               while (!з.кадры.isEmpty() && з.первый + з.кадры.size() < тик) {
                  з.кадры.add(з.кадры.get(з.кадры.size() - 1));
               }

               з.кадры
                  .add(
                     new Replay.Кадр(
                        Double.parseDouble(ч[2]),
                        Double.parseDouble(ч[3]),
                        Double.parseDouble(ч[4]),
                        Float.parseFloat(ч[5]),
                        Float.parseFloat(ч[6]),
                        Float.parseFloat(ч[7]),
                        Float.parseFloat(ч[8]),
                        Float.parseFloat(ч[9]),
                        Integer.parseInt(ч[10]),
                        ч[11],
                        Integer.parseInt(ч[12])
                     )
                  );
            } catch (CommandSyntaxException | RuntimeException var15) {
               з.плохих++;
            }
         }
      }

      return з;
   }

   public static String начать(class_3218 мир, int номер, class_3222 кто) {
      Path файл = ПАПКА.resolve("поход-" + номер + ".txt");
      if (!Files.exists(файл)) {
         return "Нет записи " + файл + ". Прогони походы на стенде.";
      } else {
         Replay.Запись з;
         try {
            з = прочитать(файл);
         } catch (IOException var11) {
            return "Запись не читается: " + var11.getMessage();
         }

         if (з.кадры.isEmpty()) {
            return "В записи нет ни одного кадра.";
         } else {
            стоп();
            идёт = new Replay.Показ(з, мир, кто == null ? null : кто.method_5667());
            StringBuilder ответ = new StringBuilder(
               String.format(
                  Locale.ROOT, "Повтор похода %d: %s%s, %.0f с.", з.номер, з.итог, "-".equals(з.почему) ? "" : " (" + з.почему + ")", з.кадры.size() / 20.0
               )
            );
            Path мирФайл = ПАПКА.resolve("поход-" + номер + ".мир");
            if (Files.exists(мирФайл)) {
               try {
                  int поменяли = 0;

                  for (Replay.Клетка к : вокруг(мирФайл)) {
                     class_2680 было = мир.method_8320(к.где());
                     if (было != к.как()) {
                        идёт.стояло.add(new Replay.Клетка(к.где(), было));
                        мир.method_8652(к.где(), к.как(), 50);
                        поменяли++;
                     }
                  }

                  ответ.append(" Мир вокруг пути — как на стенде: поправлено блоков ").append(поменяли).append('.');
               } catch (RuntimeException | CommandSyntaxException | IOException var12) {
                  ответ.append(" Мир вокруг пути не прочитался: ").append(var12.getMessage()).append('.');
               }
            } else {
               ответ.append(" Мира вокруг пути в записи нет — деревья и корни могут не совпасть.");
            }

            if (з.сид != Long.MIN_VALUE && мир.method_8412() != з.сид) {
               ответ.append(" ВНИМАНИЕ: у этого мира сид ").append(мир.method_8412()).append(", а у записи ").append(з.сид).append(" — рельеф не совпадёт.");
            }

            if (з.плохих > 0) {
               ответ.append(" Строк не прочитано: ").append(з.плохих).append('.');
            }

            if (кто != null) {
               Replay.Кадр кx = з.кадры.get(0);
               кто.method_48105(мир, кx.x() - 4.0, кx.y() + 3.0, кx.z(), java.util.Set.of(), -90.0F, 25.0F, false);
            }

            return ответ.toString();
         }
      }
   }

   public static void стоп() {
      Replay.Показ п = идёт;
      if (п != null) {
         идёт = null;
         применитьДо(п, Integer.MIN_VALUE, false);

         for (int i = п.стояло.size() - 1; i >= 0; i--) {
            Replay.Клетка к = п.стояло.get(i);
            п.мир.method_8652(к.где(), к.как(), 50);
         }

         if (п.актёр != null && !п.актёр.method_31481()) {
            п.актёр.method_31472();
         }

         п.куклы.values().forEach(class_1297::method_31472);
         п.куклы.clear();
         if (п.ты != null) {
            п.ты.method_31472();
         }
      }
   }

   private static List<Replay.Клетка> вокруг(Path файл) throws IOException, CommandSyntaxException {
      class_7226<class_2248> реестр = class_7923.field_41175;
      List<class_2680> палитра = new ArrayList<>();
      List<Replay.Клетка> клетки = new ArrayList<>();

      String строка;
      try (BufferedReader чтение = new BufferedReader(new InputStreamReader(new GZIPInputStream(Files.newInputStream(файл)), StandardCharsets.UTF_8))) {
         while ((строка = чтение.readLine()) != null) {
            String[] ч = строка.split(" ");
            if ("з".equals(ч[0])) {
               палитра.add(class_2259.method_41957(реестр, ч[2], false).comp_622());
            } else if ("в".equals(ч[0])) {
               клетки.add(
                  new Replay.Клетка(new class_2338(Integer.parseInt(ч[1]), Integer.parseInt(ч[2]), Integer.parseInt(ч[3])), палитра.get(Integer.parseInt(ч[4])))
               );
            }
         }
      }

      return клетки;
   }

   public static class_1297 актёр() {
      Replay.Показ п = идёт;
      return п == null ? null : п.актёр;
   }

   public static int тикПоказа() {
      Replay.Показ п = идёт;
      return п != null && п.актёр != null ? п.тик() : -1;
   }

   private static void тик(MinecraftServer сервер) {
      Replay.Показ п = идёт;
      if (п != null) {
         п.тики++;
         if (п.актёр == null || п.актёр.method_31481()) {
            п.актёр = null;
            Replay.Кадр к = п.кадр();
            if (!п.мир.method_37118(class_2338.method_49637(к.x(), к.y(), к.z()))) {
               return;
            }

            завестиАктёра(п);
            применитьДо(п, п.тик(), false);
            п.показан = п.тик();
         }

         if (!п.пауза) {
            п.позиция = Math.min((double)п.всего(), п.позиция + п.скорость);
         }

         int сейчас = п.тик();
         применитьДо(п, сейчас, true);

         for (int т = п.показан + 1; т <= сейчас; т++) {
            if (п.запись.взмахи.contains(т)) {
               п.актёр.method_6104(class_1268.field_5808);
            }

            String чем = п.запись.удары.get(т);
            if (чем != null) {
               п.мир.method_48760(п.актёр, удар(п.актёр, чем));
            }

            String сказал = п.запись.слова.get(т);
            if (сказал != null) {
               сказать(п, "Боря: «" + сказал + "»");
            }
         }

         п.показан = Math.max(п.показан, сейчас);
         рука(п, false);
         поставить(п);
         вокруг(п);
         boolean конец = п.позиция >= п.всего();
         if (конец && "погиб".equals(п.запись.итог) && !п.умер) {
            п.мир.method_8421(п.актёр, (byte)3);
            п.умер = true;
         }

         if (конец && !п.сказалКонец) {
            п.сказалКонец = true;
            сказать(
               п,
               "Конец записи: "
                  + п.запись.итог
                  + ("-".equals(п.запись.почему) ? "" : " (" + п.запись.почему + ")")
                  + ". Назад — /borya replay incident или /borya replay tick N, убрать — /borya replay stop."
            );
         }

         надписи(п);
      }
   }

   private static void завестиАктёра(Replay.Показ п) {
      WalkerEntity актёр = (WalkerEntity)ModEntities.WALKER.method_5883(п.мир, net.minecraft.class_3730.field_52444);
      if (актёр != null) {
         актёр.method_5780("mcfriend_povtor");
         актёр.method_5977(true);
         актёр.method_5875(true);
         актёр.method_5684(true);
         Replay.Кадр к = п.кадр();
         актёр.method_5808(к.x(), к.y(), к.z(), к.поворот(), к.наклон());
         актёр.method_5847(к.голова());
         актёр.method_5636(к.тело());
         п.актёр = актёр;
         п.умер = false;
         п.надпись = "";
         рука(п, true);
         п.мир.method_8649(актёр);
      }
   }

   private static void поставить(Replay.Показ п) {
      List<Replay.Кадр> кадры = п.запись.кадры;
      int i = class_3532.method_15340((int)Math.floor(п.позиция), 0, кадры.size() - 1);
      int j = Math.min(i + 1, кадры.size() - 1);
      float доля = (float)(п.позиция - Math.floor(п.позиция));
      Replay.Кадр а = кадры.get(i);
      Replay.Кадр б = кадры.get(j);
      п.актёр
         .method_5814(class_3532.method_16436(доля, а.x(), б.x()), class_3532.method_16436(доля, а.y(), б.y()), class_3532.method_16436(доля, а.z(), б.z()));
      п.актёр.method_36456(class_3532.method_17821(доля, а.поворот(), б.поворот()));
      п.актёр.method_5636(class_3532.method_17821(доля, а.тело(), б.тело()));
      п.актёр.method_5847(class_3532.method_17821(доля, а.голова(), б.голова()));
      п.актёр.method_36457(class_3532.method_16439(доля, а.наклон(), б.наклон()));
      п.актёр.method_18799(class_243.field_1353);
   }

   private static void вокруг(Replay.Показ п) {
      Set<Integer> есть = new HashSet<>();

      for (Replay.Злой з : п.запись.злые.getOrDefault(п.тик(), List.of())) {
         class_1308 кукла = п.куклы.get(з.id());
         if (кукла == null || кукла.method_31481()) {
            кукла = завестиКуклу(п, з);
         }

         if (кукла != null) {
            есть.add(з.id());
            кукла.method_5814(з.x(), з.y(), з.z());
            кукла.method_36456(з.поворот());
            кукла.method_5636(з.тело());
            кукла.method_5847(з.голова());
            кукла.method_18799(class_243.field_1353);
         }
      }

      п.куклы.entrySet().removeIf(е -> {
         if (есть.contains(е.getKey())) {
            return false;
         } else {
            е.getValue().method_31472();
            return true;
         }
      });
      Replay.Игрок ты = п.запись.ты.get(п.тик());
      if (ты != null) {
         if (п.ты == null || п.ты.method_31481()) {
            class_1531 стойка = (class_1531)class_1299.field_6131.method_5883(п.мир, net.minecraft.class_3730.field_52444);
            if (стойка == null) {
               return;
            }

            стойка.method_5780("mcfriend_povtor");
            стойка.method_5875(true);
            стойка.method_5684(true);
            стойка.method_5808(ты.x(), ты.y(), ты.z(), ты.поворот(), 0.0F);
            п.ты = стойка;
            п.мир.method_8649(стойка);
         }

         п.ты.method_5814(ты.x(), ты.y(), ты.z());
         п.ты.method_36456(ты.поворот());
         п.ты.method_5665(п.надписи ? class_2561.method_43470(ты.наблюдатель() ? "ТЫ (наблюдатель)" : "ТЫ") : null);
         п.ты.method_5880(п.надписи);
      }
   }

   private static class_1308 завестиКуклу(Replay.Показ п, Replay.Злой з) {
      if (class_1299.method_5898(з.тип()).map(т -> т.method_5883(п.мир, net.minecraft.class_3730.field_52444)).orElse(null) instanceof class_1308 кукла) {
         кукла.method_5780("mcfriend_povtor");
         кукла.method_5977(true);
         кукла.method_5875(true);
         кукла.method_5684(true);
         кукла.method_5803(true);
         кукла.method_7217(з.ребёнок());
         кукла.method_5673(class_1304.field_6173, new class_1799((class_1935)class_7923.field_41178.method_63535(class_2960.method_60654(з.рука()))));
         кукла.method_5808(з.x(), з.y(), з.z(), з.поворот(), 0.0F);
         п.куклы.put(з.id(), кукла);
         п.мир.method_8649(кукла);
         return кукла;
      } else {
         return null;
      }
   }

   private static void применитьДо(Replay.Показ п, int тик, boolean живьём) {
      List<Replay.Блок> блоки = п.запись.блоки;

      while (п.применено < блоки.size() && блоки.get(п.применено).тик() <= тик) {
         Replay.Блок б = блоки.get(п.применено++);
         п.мир.method_8652(б.где(), б.стало(), 50);
         if (живьём) {
            эффект(п.мир, б);
         }
      }

      while (п.применено > 0 && блоки.get(п.применено - 1).тик() > тик) {
         Replay.Блок б = блоки.get(--п.применено);
         п.мир.method_8652(б.где(), б.было(), 50);
      }
   }

   private static boolean пусто(class_2680 блок) {
      return блок.method_26215() || блок.method_26204() instanceof class_2404;
   }

   private static void эффект(class_3218 мир, Replay.Блок б) {
      if (!пусто(б.было()) && пусто(б.стало())) {
         мир.method_20290(2001, б.где(), class_2248.method_9507(б.было()));
      } else if (пусто(б.было()) && !пусто(б.стало())) {
         class_2498 звук = б.стало().method_26231();
         мир.method_8396(null, б.где(), звук.method_10598(), class_3419.field_15245, (звук.method_10597() + 1.0F) / 2.0F, звук.method_10599() * 0.8F);
      }
   }

   private static void рука(Replay.Показ п, boolean всегда) {
      Entry<Integer, String> было = п.запись.руки.floorEntry(п.тик());
      String надо = было == null ? "minecraft:air" : было.getValue();
      String сейчас = class_7923.field_41178.method_10221(п.актёр.method_6047().method_7909()).toString();
      if (всегда || !сейчас.equals(надо)) {
         п.актёр.method_6122(class_1268.field_5808, new class_1799((class_1935)class_7923.field_41178.method_63535(class_2960.method_60654(надо))));
      }
   }

   private static class_1282 удар(class_1297 кому, String чем) {
      class_8109 источники = кому.method_48923();

      return switch (чем) {
         case "drown" -> источники.method_48824();
         case "inWall" -> источники.method_48822();
         case "lava" -> источники.method_48817();
         case "inFire" -> источники.method_48794();
         case "onFire" -> источники.method_48813();
         case "fall" -> источники.method_48827();
         default -> источники.method_48830();
      };
   }

   private static void перейти(Replay.Показ п, int тик) {
      п.позиция = class_3532.method_15340(тик - п.запись.первый, 0, п.всего());
      п.сказалКонец = false;
      if (п.умер && п.актёр != null) {
         п.актёр.method_31472();
         п.актёр = null;
      }

      if (п.актёр != null) {
         применитьДо(п, п.тик(), false);
         рука(п, true);
         поставить(п);
      }

      п.показан = п.тик();
   }

   private static void надписи(Replay.Показ п) {
      Replay.Кадр к = п.кадр();
      int пузыри = class_3532.method_15340((int)Math.ceil(к.воздух() / 30.0), 0, 10);
      Entry<Integer, String> дело = п.запись.дела.floorEntry(п.тик());
      String надпись = (дело == null ? "" : дело.getValue() + " · ") + ход(п, к) + " · воздух " + пузыри + "/10 · хп " + Math.round(к.хп());
      if (п.надписи) {
         if (!надпись.equals(п.надпись)) {
            п.актёр.method_5665(class_2561.method_43470(надпись));
         }

         п.актёр.method_5880(true);
         п.надпись = надпись;
      } else if (!п.надпись.isEmpty()) {
         п.актёр.method_5665(null);
         п.актёр.method_5880(false);
         п.надпись = "";
      }

      class_3222 кто = игрок(п);
      if (кто != null) {
         if (п.тики % 4L == 0L) {
            кто.method_7353(
               class_2561.method_43470(
                  String.format(
                     Locale.ROOT,
                     "повтор %d · %.1f с из %.1f · ×%s%s · %s",
                     п.запись.номер,
                     п.позиция / 20.0,
                     п.всего() / 20.0,
                     скорость(п.скорость),
                     п.пауза ? " · пауза" : "",
                     надпись
                  )
               ),
               true
            );
         }

         if (п.тики % 10L == 0L) {
            линия(п, кто, к);
         }
      }
   }

   private static void линия(Replay.Показ п, class_3222 кто, Replay.Кадр к) {
      Entry<Integer, Replay.Путь> e = п.запись.пути.floorEntry(п.тик());
      List<class_2338> шаги = new ArrayList<>();
      List<Integer> виды = new ArrayList<>();
      int шаг = -1;
      if (п.надписи && e != null && !e.getValue().куда().isEmpty()) {
         Replay.Путь путь = e.getValue();
         шаги.add(п.актёр.method_24515());
         шаги.addAll(путь.куда());

         for (String вид : путь.виды()) {
            int номер = 0;

            try {
               номер = Move.Kind.valueOf(вид).ordinal();
            } catch (IllegalArgumentException var12) {
            }

            виды.add(номер);
         }

         шаг = Math.max(0, к.шаг());
      }

      ServerPlayNetworking.send(кто, new RouteReport(п.актёр.method_5628(), шаги, виды, шаг, п.надписи ? п.запись.цель : null, 3));
      if (п.надписи) {
         for (int h = 0; h < 4; h++) {
            п.мир
               .method_14166(кто, new class_2390(0x994CFF, 2.0F), true, false, п.запись.цель.method_10263() + 0.5, п.запись.цель.method_10264() + 0.5 + h, п.запись.цель.method_10260() + 0.5, 2, 0.1, 0.1, 0.1, 0.0);
         }
      }
   }

   private static String ход(Replay.Показ п, Replay.Кадр к) {
      Entry<Integer, Replay.Путь> путь = п.запись.пути.floorEntry(п.тик());
      String ход = путь != null && к.шаг() < путь.getValue().виды().size() ? словом(путь.getValue().виды().get(к.шаг())) : "стоит";
      return к.флаги().contains("d") ? ход + " · думает" : ход;
   }

   private static String словом(String вид) {
      return switch (вид) {
         case "WALK" -> "шаг";
         case "DIAGONAL" -> "наискось";
         case "ASCEND" -> "вверх";
         case "DESCEND" -> "вниз";
         case "JUMP" -> "прыжок";
         case "DROP" -> "сход";
         case "DIG" -> "копает";
         case "DOOR" -> "дверь";
         case "SWIM" -> "плывёт";
         case "LADDER" -> "лестница";
         case "BRIDGE" -> "мост";
         case "PILLAR" -> "столб";
         default -> вид;
      };
   }

   private static String скорость(double скорость) {
      return скорость == Math.rint(скорость) ? String.valueOf((int)скорость) : String.format(Locale.ROOT, "%.2f", скорость).replaceAll("0+$", "");
   }

   private static class_3222 игрок(Replay.Показ п) {
      return п.кто == null ? null : п.мир.method_8503().method_3760().method_14602(п.кто);
   }

   private static void сказать(Replay.Показ п, String текст) {
      class_3222 кто = игрок(п);
      if (кто != null) {
         кто.method_64398(class_2561.method_43470(текст));
      }
   }

   public static void register() {
      if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
         CommandRegistrationCallback.EVENT
            .register(
               (CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register(class_2170.method_9247("borya").then(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                                "replay"
                                             )
                                             .requires(кто -> кто.method_75037().hasPermission(net.minecraft.class_12099.field_63210)))
                                          .executes(c -> список((class_2168)c.getSource())))
                                       .then(
                                          class_2170.method_9244("number", IntegerArgumentType.integer(1))
                                             .executes(c -> пуск((class_2168)c.getSource(), IntegerArgumentType.getInteger(c, "number")))
                                       ))
                                    .then(class_2170.method_9247("pause").executes(c -> сПоказом((class_2168)c.getSource(), п -> {
                                       п.пауза = !п.пауза;
                                       return п.пауза ? "Пауза. Ещё раз /borya replay pause — дальше." : "Дальше.";
                                    }))))
                                 .then(
                                    class_2170.method_9247("speed")
                                       .then(
                                          class_2170.method_9244("factor", DoubleArgumentType.doubleArg(0.05, 4.0))
                                             .executes(c -> сПоказом((class_2168)c.getSource(), п -> {
                                                п.скорость = DoubleArgumentType.getDouble(c, "factor");
                                                return "Скорость ×" + скорость(п.скорость) + ".";
                                             }))
                                       )
                                 ))
                              .then(class_2170.method_9247("incident").executes(c -> сПоказом((class_2168)c.getSource(), п -> {
                                 перейти(п, п.запись.последний() - 400);
                                 п.пауза = false;
                                 return "За 20 секунд до конца записи.";
                              }))))
                           .then(
                              class_2170.method_9247("tick")
                                 .then(class_2170.method_9244("n", IntegerArgumentType.integer(0)).executes(c -> сПоказом((class_2168)c.getSource(), п -> {
                                    перейти(п, IntegerArgumentType.getInteger(c, "n"));
                                    return "Тик " + п.тик() + " из " + п.запись.последний() + ".";
                                 })))
                           ))
                        .then(class_2170.method_9247("labels").executes(c -> сПоказом((class_2168)c.getSource(), п -> {
                           п.надписи = !п.надписи;
                           return п.надписи ? "Надписи и путь включены." : "Надписи и путь выключены — можно снимать.";
                        }))))
                     .then(class_2170.method_9247("stop").executes(c -> {
                        boolean был = идёт != null;
                        стоп();
                        ((class_2168)c.getSource())
                           .method_9226(() -> class_2561.method_43470(был ? "Повтор убран, блоки вернул как было." : "Повтора нет."), false);
                        return 1;
                     }))
               ))
            );
         ServerTickEvents.END_SERVER_TICK.register(Replay::тик);
         ServerLifecycleEvents.SERVER_STOPPING.register((ServerStopping)сервер -> стоп());
         ServerEntityEvents.ENTITY_LOAD
            .register(
               (Load)(сущность, мир) -> {
                  Replay.Показ п = идёт;
                  if (сущность.method_5752().contains("mcfriend_povtor")
                     && (п == null || п.актёр != сущность && п.ты != сущность && !п.куклы.containsValue(сущность))) {
                     сущность.method_31472();
                  }
               }
            );
      }
   }

   private static int пуск(class_2168 кто, int номер) {
      String ответ = начать(кто.method_9211().method_30002(), номер, кто.method_44023());
      кто.method_9226(() -> class_2561.method_43470(ответ), false);
      return 1;
   }

   private static int сПоказом(class_2168 кто, Function<Replay.Показ, String> что) {
      Replay.Показ п = идёт;
      if (п == null) {
         кто.method_9213(class_2561.method_43470("Повтора нет. Начать: /borya replay <number>."));
         return 0;
      } else {
         String ответ = что.apply(п);
         кто.method_9226(() -> class_2561.method_43470(ответ), false);
         return 1;
      }
   }

   private static int список(class_2168 кто) {
      TreeMap<Integer, String> всё = new TreeMap<>();

      try (DirectoryStream<Path> файлы = Files.newDirectoryStream(ПАПКА, "поход-*.txt")) {
         for (Path файл : файлы) {
            String имя = файл.getFileName().toString();
            int номер = Integer.parseInt(имя.substring("поход-".length(), имя.length() - ".txt".length()));
            String итог = "не дописан";

            for (String строка : Files.readAllLines(файл, StandardCharsets.UTF_8)) {
               if (строка.startsWith("итог ")) {
                  String[] ч = строка.split(" ");
                  итог = ч[1].replace('_', ' ')
                     + ("-".equals(ч[2]) ? "" : " (" + ч[2].replace('_', ' ') + ")")
                     + String.format(Locale.ROOT, ", %.0f с", Integer.parseInt(ч[3]) / 20.0);
               }
            }

            всё.put(номер, итог);
         }
      } catch (RuntimeException | IOException var13) {
         кто.method_9213(class_2561.method_43470("Записи не читаются: " + ПАПКА + " — " + var13.getMessage()));
         return 0;
      }

      if (всё.isEmpty()) {
         кто.method_9213(class_2561.method_43470("Записей нет в " + ПАПКА + ". Прогони походы на стенде."));
         return 0;
      } else {
         StringBuilder текст = new StringBuilder("Записи походов:");

         for (Entry<Integer, String> одна : всё.entrySet()) {
            текст.append("\n  ").append(одна.getKey()).append(" — ").append(одна.getValue());
         }

         текст.append("\nПоказать: /borya replay <number>.");
         кто.method_9226(() -> class_2561.method_43470(текст.toString()), false);
         return 1;
      }
   }

   private record Блок(int тик, class_2338 где, class_2680 было, class_2680 стало) {
   }

   private static final class Запись {
      int номер;
      long сид = Long.MIN_VALUE;
      class_2338 цель = class_2338.field_10980;
      String итог = "?";
      String почему = "-";
      int первый = -1;
      int плохих;
      final List<Replay.Кадр> кадры = new ArrayList<>();
      final List<Replay.Блок> блоки = new ArrayList<>();
      final TreeMap<Integer, Replay.Путь> пути = new TreeMap<>();
      final TreeMap<Integer, String> руки = new TreeMap<>();
      final Set<Integer> взмахи = new HashSet<>();
      final TreeMap<Integer, String> удары = new TreeMap<>();
      final Map<Integer, List<Replay.Злой>> злые = new HashMap<>();
      final Map<Integer, Replay.Игрок> ты = new HashMap<>();
      final TreeMap<Integer, String> дела = new TreeMap<>();
      final Map<Integer, String> слова = new HashMap<>();

      int последний() {
         return this.первый + this.кадры.size() - 1;
      }
   }

   private record Злой(int id, String тип, double x, double y, double z, float поворот, float тело, float голова, boolean ребёнок, String рука) {
   }

   private record Игрок(double x, double y, double z, float поворот, boolean наблюдатель) {
   }

   private record Кадр(double x, double y, double z, float поворот, float тело, float голова, float наклон, float хп, int воздух, String флаги, int шаг) {
   }

   private record Клетка(class_2338 где, class_2680 как) {
   }

   private static final class Показ {
      final Replay.Запись запись;
      final class_3218 мир;
      final UUID кто;
      WalkerEntity актёр;
      final Map<Integer, class_1308> куклы = new HashMap<>();
      class_1531 ты;
      double позиция;
      int применено;
      final List<Replay.Клетка> стояло = new ArrayList<>();
      int показан;
      double скорость = 1.0;
      boolean пауза;
      boolean надписи = true;
      boolean умер;
      boolean сказалКонец;
      String надпись = "";
      long тики;

      Показ(Replay.Запись запись, class_3218 мир, UUID кто) {
         this.запись = запись;
         this.мир = мир;
         this.кто = кто;
         this.показан = запись.первый;
      }

      int тик() {
         return this.запись.первый + (int)Math.floor(this.позиция);
      }

      int всего() {
         return this.запись.кадры.size() - 1;
      }

      Replay.Кадр кадр() {
         return this.запись.кадры.get(class_3532.method_15340((int)Math.floor(this.позиция), 0, this.всего()));
      }
   }

   private record Путь(List<class_2338> куда, List<String> виды) {
   }
}
