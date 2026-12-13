package net.donila.friend.debug;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReference;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Weather;
import net.donila.friend.task.RainTalk;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1538;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3532;
import net.minecraft.class_5268;
import net.minecraft.class_1959.class_1963;
import net.minecraft.class_2902.class_2903;
import net.minecraft.server.MinecraftServer;

public final class WeatherPanel {
   private static final int ДОЛГО = 72000;
   private static final int СЛЕПОК = 10;
   private static final long СТАРЫЙ = 3000L;
   private static boolean включено;
   private static String код = "";
   private static int порт;
   private static List<String> сети = List.of();
   private static final AtomicReference<String> КНОПКА = new AtomicReference<>();
   private static volatile String мир = "{}";
   private static final Map<Integer, Object[]> БОРИ = new ConcurrentHashMap<>();
   private static final int МОЛНИЯ_ДАЛЬШЕ_НЕТ = 48;

   private WeatherPanel() {
   }

   public static void register() {
      if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
         включено = true;
         код = завестиКод();
         ServerTickEvents.END_SERVER_TICK.register(WeatherPanel::тик);
      }
   }

   public static void routes(HttpServer server) {
      if (включено) {
         server.createContext("/pogoda", WeatherPanel::страница);
         server.createContext("/pogoda/data", WeatherPanel::данные);
         server.createContext("/pogoda/set", WeatherPanel::кнопка);
      }
   }

   public static void адреса(int port, List<String> сети) {
      if (включено) {
         порт = port;
         WeatherPanel.сети = List.copyOf(сети);
         StringBuilder файл = new StringBuilder("Окно погоды. Код: " + код + "\n\n");
         String здесь = "http://127.0.0.1:" + port + "/pogoda";
         McFriend.LOGGER.info("Погода, окно на этом компьютере: {}", здесь);
         файл.append("На этом компьютере: ").append(здесь).append('\n');

         for (String host : сети) {
            String там = "http://" + host + ":" + port + "/pogoda?k=" + код;
            McFriend.LOGGER.info("Погода, окно с телефона (тот же вайфай): {}", там);
            файл.append("С телефона (тот же вайфай): ").append(там).append('\n');
         }

         try {
            Path путь = FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("окно-погоды.txt");
            Files.createDirectories(путь.getParent());
            Files.writeString(путь, файл.toString(), StandardCharsets.UTF_8);
         } catch (IOException var7) {
            McFriend.LOGGER.warn("Погода: не записал окно-погоды.txt — {}", var7.getMessage());
         }
      }
   }

   private static String завестиКод() {
      try {
         Path путь = FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("окно-погоды.txt");
         if (Files.exists(путь)) {
            String первая = Files.readAllLines(путь, StandardCharsets.UTF_8).get(0);
            String был = первая.replaceAll("\\D", "");
            if (был.length() == 4) {
               return был;
            }
         }
      } catch (Exception var3) {
      }

      return String.format(Locale.ROOT, "%04d", ThreadLocalRandom.current().nextInt(10000));
   }

   public static String кодОкна() {
      return код;
   }

   public static int порт() {
      return порт;
   }

   public static List<String> сети() {
      return сети;
   }

   private static void тик(MinecraftServer сервер) {
      class_3218 верхний = сервер.method_30002();
      String кнопка = КНОПКА.getAndSet(null);
      if (кнопка != null) {
         нажать(верхний, кнопка);
      }

      if (верхний.method_75260() % 10L == 0L) {
         мир = слепокМира(верхний, (class_5268)верхний.method_8401());
      }
   }

   private static void нажать(class_3218 верхний, String кнопка) {
      if (кнопка.startsWith("bolt-")) {
         молния(верхний, Integer.parseInt(кнопка.substring(5)));
      } else {
         switch (кнопка) {
            case "clear":
               верхний.method_27910(72000, 0, false, false);
               Weather.навязано = null;
               break;
            case "rain":
               верхний.method_27910(0, 72000, true, false);
               Weather.навязано = class_1963.field_9382;
               break;
            case "thunder":
               верхний.method_27910(0, 72000, true, true);
               Weather.навязано = class_1963.field_9382;
               break;
            case "snow":
               верхний.method_27910(0, 72000, true, false);
               Weather.навязано = class_1963.field_9383;
               break;
            case "biome":
               Weather.навязано = null;
               break;
            default:
               return;
         }

         McFriend.LOGGER.info("Погода: из окна — {}", кнопка);
      }
   }

   private static void молния(class_3218 мир, int даль) {
      даль = class_3532.method_15340(даль, 2, 48);
      class_1657 ты = мир.method_18456().isEmpty() ? null : (class_1657)мир.method_18456().get(0);
      BoryaEntity боря = null;
      double лучше = Double.MAX_VALUE;

      for (class_1297 e : мир.method_27909()) {
         if (e instanceof BoryaEntity б && б.method_5805()) {
            double д = ты == null ? 0.0 : б.method_5858(ты);
            if (д < лучше) {
               лучше = д;
               боря = б;
            }
         }
      }

      if (боря == null) {
         McFriend.LOGGER.info("Погода: молния из окна — Бори в мире нет, не бью");
      } else {
         class_243 он = боря.method_73189();
         class_243 прочь = ты == null ? class_243.field_1353 : new class_243(он.field_1352 - ты.method_23317(), 0.0, он.field_1350 - ты.method_23321());
         class_243 куда = он.method_1019((прочь.method_1027() < 1.0 ? new class_243(1.0, 0.0, 0.0) : прочь.method_1029()).method_1021(даль));
         int x = class_3532.method_15357(куда.field_1352);
         int z = class_3532.method_15357(куда.field_1350);
         int y = мир.method_8624(class_2903.field_13197, x, z);
         class_1538 удар = (class_1538)class_1299.field_6112.method_5883(мир, net.minecraft.class_3730.field_16462);
         if (удар != null) {
            удар.method_24203(x + 0.5, y, z + 0.5);
            удар.method_29498(true);
            мир.method_8649(удар);
            McFriend.LOGGER.info("Погода: молния из окна — {} блоков от Бори, в {} {} {}", new Object[]{даль, x, y, z});
         }
      }
   }

   private static String слепокМира(class_3218 верхний, class_5268 данные) {
      class_1963 навязано = Weather.навязано;
      int ещё = данные.method_156() ? данные.method_190() : данные.method_155();
      return String.format(
         Locale.ROOT,
         "{\"дождь\":%b,\"гроза\":%b,\"сила\":%.2f,\"силаГрозы\":%.2f,\"навязано\":%s,\"минут\":%d}",
         данные.method_156(),
         данные.method_203(),
         верхний.method_8430(1.0F),
         верхний.method_8478(1.0F),
         Panel.quote(навязано == null ? "" : (навязано == class_1963.field_9383 ? "снег везде" : "дождь везде")),
         ещё / 1200
      );
   }

   public static void боря(BoryaEntity who) {
      if (включено && !who.method_73183().method_8608() && who.method_73183().method_75260() % 10L == 0L) {
         Weather.Сводка с = who.погода().сейчас();
         class_2338 ноги = who.method_24515();
         class_2338 голова = Weather.голова(who);
         boolean игра = who.method_73183().method_8520(ноги) || who.method_73183().method_8520(голова);
         String биом = who.method_73183().method_23753(ноги).method_40230().map(к -> к.method_29177().method_12832()).orElse("?");
         String json = String.format(
            Locale.ROOT,
            "{\"кто\":%d,\"словами\":%s,\"что\":%s,\"где\":%s,\"чем\":%s,\"даль\":%.0f,\"биом\":%s,\"игра\":%b,\"мокрый\":%b,\"уровень\":%d,\"укрытие\":%s,\"x\":%d,\"y\":%d,\"z\":%d}",
            who.method_5628(),
            Panel.quote(с.словами()),
            Panel.quote(с.что().слово),
            Panel.quote(с.где().слово),
            Panel.quote(с.чем().слово),
            с.даль(),
            Panel.quote(биом),
            игра,
            who.вода().мокрый(),
            who.вода().уровень(),
            Panel.quote(who.укрытие().словами()),
            ноги.method_10263(),
            ноги.method_10264(),
            ноги.method_10260()
         );
         БОРИ.put(who.method_5628(), new Object[]{System.currentTimeMillis(), json});
      }
   }

   private static boolean свой(HttpExchange обмен) {
      InetAddress откуда = обмен.getRemoteAddress().getAddress();
      if (откуда != null && откуда.isLoopbackAddress()) {
         return true;
      } else {
         String запрос = обмен.getRequestURI().getRawQuery();
         return запрос != null && запрос.matches("(.*&)?k=" + код + "(&.*)?");
      }
   }

   private static void страница(HttpExchange обмен) throws IOException {
      if (!"/pogoda".equals(обмен.getRequestURI().getPath()) && !"/pogoda/".equals(обмен.getRequestURI().getPath())) {
         отдать(обмен, 404, "text/plain; charset=utf-8", "нет такого".getBytes(StandardCharsets.UTF_8));
      } else if (!свой(обмен)) {
         отдать(обмен, 403, "text/plain; charset=utf-8", "нужен код: ?k=…".getBytes(StandardCharsets.UTF_8));
      } else {
         try (InputStream in = WeatherPanel.class.getClassLoader().getResourceAsStream("assets/mcfriend/weather.html")) {
            if (in == null) {
               отдать(обмен, 404, "text/plain; charset=utf-8", "weather.html не нашлась".getBytes(StandardCharsets.UTF_8));
               return;
            }

            отдать(обмен, 200, "text/html; charset=utf-8", in.readAllBytes());
         }
      }
   }

   private static void данные(HttpExchange обмен) throws IOException {
      if (!свой(обмен)) {
         отдать(обмен, 403, "text/plain; charset=utf-8", "нужен код".getBytes(StandardCharsets.UTF_8));
      } else {
         long сейчас = System.currentTimeMillis();
         StringBuilder json = new StringBuilder("{\"мир\":").append(мир).append(",\"бори\":[");
         boolean первый = true;

         for (Object[] слепок : БОРИ.values()) {
            if (сейчас - (Long)слепок[0] <= 3000L) {
               json.append(первый ? "" : ",").append((String)слепок[1]);
               первый = false;
            }
         }

         json.append("]}");
         отдать(обмен, 200, "application/json; charset=utf-8", json.toString().getBytes(StandardCharsets.UTF_8));
      }
   }

   private static void кнопка(HttpExchange обмен) throws IOException {
      if (!свой(обмен)) {
         отдать(обмен, 403, "text/plain; charset=utf-8", "нужен код".getBytes(StandardCharsets.UTF_8));
      } else {
         String запрос = обмен.getRequestURI().getRawQuery();
         String как = "";

         for (String пара : запрос == null ? new String[0] : запрос.split("&")) {
            if (пара.startsWith("how=")) {
               как = пара.substring(4);
            }
         }

         if ("reset".equals(как)) {
            RainTalk.сброс();
            отдать(обмен, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
         } else if (!как.matches("bolt-\\d{1,2}") && !List.of("clear", "rain", "thunder", "snow", "biome").contains(как)) {
            отдать(обмен, 400, "text/plain; charset=utf-8", "не понял кнопку".getBytes(StandardCharsets.UTF_8));
         } else {
            КНОПКА.set(как);
            отдать(обмен, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
         }
      }
   }

   private static void отдать(HttpExchange обмен, int статус, String тип, byte[] тело) throws IOException {
      обмен.getResponseHeaders().add("Content-Type", тип);
      обмен.getResponseHeaders().add("Cache-Control", "no-store");
      обмен.sendResponseHeaders(статус, тело.length);

      try (OutputStream out = обмен.getResponseBody()) {
         out.write(тело);
      }
   }
}
