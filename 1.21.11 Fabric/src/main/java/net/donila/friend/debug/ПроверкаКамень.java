package net.donila.friend.debug;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.КопаетКамень;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1542;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_3218;
import net.minecraft.class_5218;
import net.minecraft.class_2902.class_2903;

final class ПроверкаКамень {
   static final class_2338 ДОМ = ПроверкаДерево.ДОМ;
   static final int R = 3;
   static final int ПОЛЕ_X = 4491;
   static final int ПОЛЕ_Z = -3002;
   private static final Map<class_2338, class_2680> ВЫКОПАЛ = new LinkedHashMap<>();
   private static final String[][] ВСЕ = new String[][]{
      {"borya", "добыча"},
      {"borya", "и1"},
      {"borya", "и2"},
      {"fight", "м1"},
      {"fight", "м2"},
      {"mine", "к1"},
      {"mine", "к2"},
      {"mine", "к3"},
      {"mine", "к4"},
      {"mine", "к5"}
   };
   static final List<Проверка.Пункт> ПУНКТЫ = List.of(
      new Проверка.Пункт(
         "Камень: из сундука",
         "Ты в домике у входа. Открой H. Все навыки на каменные открыты, у Бори все пять деревянных, в сундуке булыжник. Стой и смотри.",
         "В H «Берёт булыжник из сундука», потом у верстака делает каменные меч, кирку, топор, лопату, мотыгу, в H значок каменной вещи. «Сделал» говорит один раз. Деревянные остаются у него в инвентаре, в запасных ячейках.",
         с -> дома(
            основа(с, "добыча", "и1", "и2", "м1", "м2", "к1", "к2"),
            8,
            16,
            вещь(class_1802.field_8091),
            вещь(class_1802.field_8647),
            вещь(class_1802.field_8406),
            вещь(class_1802.field_8876),
            вещь(class_1802.field_8167)
         )
      ),
      new Проверка.Пункт(
         "Камень: инструменты есть, кирки и боя нет",
         "Ты в домике у входа, в руке 6 булыжников. Открой H. Открыты «Добыча» и каменные инструменты, кирки и боя нет. Когда Боря попросит булыжник, кинь ему все (Ctrl+Q).",
         "Делает деревянные топор, лопату и мотыгу. Кирку и меч не делает, в H их значков нет. Просит булыжник один раз. Ты кинул: говорит спасибо и делает каменные топор, лопату, мотыгу.",
         с -> дома(основа(с, "добыча", "и1", "и2"), 8, 0)
            .через(1, б -> с.ты.method_31548().method_5447(с.ты.method_31548().method_67532(), new class_1799(class_1802.field_20412, 6)))
      ),
      new Проверка.Пункт(
         "Камень: копает сам",
         "Ты в домике у входа. Открой H. У Бори деревянные кирка, топор, лопата, мотыга; в сундуке камня нет. Стой, потом выйди и смотри, куда он ушёл.",
         "Уходит, уже на бегу говорит, что идёт за камнем. В H «Идёт за камнем», потом «Копает себе камень»: на своём месте за домом копает лесенку вниз до камня, неглубоко. Возвращается и делает каменные топор, лопату, мотыгу.",
         с -> дома(
            основа(с, "добыча", "и1", "и2", "к1"),
            8,
            0,
            вещь(class_1802.field_8647),
            вещь(class_1802.field_8406),
            вещь(class_1802.field_8876),
            вещь(class_1802.field_8167)
         )
      ),
      new Проверка.Пункт(
         "Камень: без дома, рядом с тобой",
         "Дома нет, «Иди за мной» нажата. У Бори деревянные кирка, топор, лопата, мотыга и 8 брёвен. Стой рядом. Когда он начнёт копать, походи рядом с ямой и подойди к ней посмотреть. Потом отойди на 15 блоков и снова стой.",
         "Постоял ты: говорит, что накопает камня, копает рядом лесенку вниз. Ходишь рядом, подходишь к яме: копает дальше. Ты ушёл на 15: бросает, говорит своё и идёт за тобой, ямка остаётся. Ты встал: копает снова рядом, потом ставит верстак, делает каменные вещи и забирает верстак.",
         с -> {
            основа(с, "добыча", "и1", "и2", "к1");
            int y = земля(с.мир, 4491, -3002);
            с.наМесте(new class_2338(4491, y, -3002), 0.0F);
            с.заТобой();
            с.потом(
               б -> {
                  инвентарь(
                     б,
                     вещь(class_1802.field_8647),
                     вещь(class_1802.field_8406),
                     вещь(class_1802.field_8876),
                     вещь(class_1802.field_8167),
                     new class_1799(class_1802.field_8583, 8)
                  );
                  б.method_5859(4493.5, земля(с.мир, 4493, -3002), -3001.5);
               }
            );
         }
      ),
      new Проверка.Пункт(
         "Камень: кирка сломалась",
         "У Бори деревянная кирка, ей осталось 5 ударов, верстак и палки с собой, камня нет, навык «Шахта» открыт. Открой H, иди за ним и стой у его лесенки, пока он копает камень.",
         "Пятый камень ломает кирку. Ставит верстак рядом, говорит про кирку, делает новую каменную, верстак забирает и копает дальше. Ты стоишь у лесенки: он копает, к тебе туда-сюда не ходит. Потом дома делает каменные топор, лопату, мотыгу.",
         с -> {
            дома(
               основа(с, "добыча", "и1", "и2", "к1", "к2"),
               8,
               0,
               кирка(class_1802.field_8647, 5),
               вещь(class_1802.field_8406),
               вещь(class_1802.field_8876),
               вещь(class_1802.field_8167),
               вещь(class_1802.field_8465),
               new class_1799(class_1802.field_8600, 2)
            );
            открытьЕщё(с.мир, "borya", "шахта");
         }
      ),
      new Проверка.Пункт(
         "Камень: с нуля",
         "Ты в домике у входа. Открой H. Все навыки на каменные открыты, у Бори нет ни одной вещи, сундук пуст. Иди за ним и смотри.",
         "Уходит в рощу и рубит руками, топор там не делает. Дома делает одну деревянную кирку. Уходит за камнем, копает его и дома делает каменные меч, кирку, топор, лопату, мотыгу. Деревянных меча, топора, лопаты и мотыги не делает. Сделал каменную кирку: в H в ячейке кирки сразу она, не деревянная.",
         с -> {
            for (int[] д : ПроверкаДерево.РОЩА) {
               с.деревоНаЗемле(д[0], д[1]);
            }

            дома(основа(с, "добыча", "и1", "и2", "м1", "м2", "к1", "к2"), 0, 0);
         }
      )
   );

   private ПроверкаКамень() {
   }

   static void безСледов(class_3218 мир) {
      Path файл = файлНавыков(мир);
      if (Files.exists(файл)) {
         try {
            for (String строка : Files.readAllLines(файл)) {
               String[] вк = строка.strip().split(" ");
               if (вк.length == 2 && OpenSkills.открыт(вк[0], вк[1])) {
                  OpenSkills.переключить(вк[0], вк[1]);
               }
            }

            Files.delete(файл);
         } catch (IOException var7) {
            McFriend.LOGGER.warn("ПРОВЕРКА | камень: навыки не вернул", var7);
         }
      }

      КопаетКамень.копнул = null;
      List<Entry<class_2338, class_2680>> было = new ArrayList<>(ВЫКОПАЛ.entrySet());
      Collections.reverse(было);

      for (Entry<class_2338, class_2680> к : было) {
         мир.method_22350(к.getKey());
         мир.method_8652(к.getKey(), к.getValue(), 18);
      }

      for (class_2338 p : ВЫКОПАЛ.keySet()) {
         for (class_1542 e : мир.method_18467(class_1542.class, new class_238(p).method_1014(4.0))) {
            e.method_31472();
         }

         for (class_2338 в : class_2338.method_10097(p.method_10069(-3, -2, -3), p.method_10069(3, 3, 3))) {
            if (мир.method_8320(в).method_27852(class_2246.field_9980)) {
               мир.method_8652(в, class_2246.field_10124.method_9564(), 2);
            }
         }
      }

      if (!ВЫКОПАЛ.isEmpty()) {
         McFriend.LOGGER.info("ПРОВЕРКА | камень: засыпал {} клеток лесенки", ВЫКОПАЛ.size());
      }

      ВЫКОПАЛ.clear();
      int y = ПроверкаДерево.рельеф(мир, 4491, -3002);

      for (class_2338 p : class_2338.method_10094(4467, y - 4, -3026, 4515, y + 10, -2978)) {
         if (мир.method_8320(p).method_27852(class_2246.field_9980)) {
            мир.method_8652(p, class_2246.field_10124.method_9564(), 2);
         }
      }

      for (class_1542 e : мир.method_18467(class_1542.class, new class_238(4465.0, y - 8, -3028.0, 4517.0, y + 20, -2976.0))) {
         e.method_31472();
      }
   }

   private static Path файлНавыков(class_3218 мир) {
      return мир.method_8503().method_27050(class_5218.field_24188).resolve("камень-навыки.txt");
   }

   private static void открытьЕщё(class_3218 мир, String ветка, String узел) {
      if (!OpenSkills.открыт(ветка, узел)) {
         OpenSkills.открыть(ветка, узел);

         try {
            Files.write(файлНавыков(мир), List.of(ветка + " " + узел), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
         } catch (IOException var4) {
            McFriend.LOGGER.warn("ПРОВЕРКА | камень: навык {} не записал", узел, var4);
         }
      }
   }

   private static void навыки(class_3218 мир, String... ид) {
      List<String> открыл = new ArrayList<>();
      List<String> нужны = List.of(ид);

      for (String[] вк : ВСЕ) {
         boolean нужен = нужны.contains(вк[1]);
         if (нужен && !OpenSkills.открыт(вк[0], вк[1])) {
            OpenSkills.открыть(вк[0], вк[1]);
            открыл.add(вк[0] + " " + вк[1]);
         } else if (!нужен && OpenSkills.открыт(вк[0], вк[1])) {
            OpenSkills.переключить(вк[0], вк[1]);
         }
      }

      try {
         Files.write(файлНавыков(мир), открыл);
      } catch (IOException var9) {
         McFriend.LOGGER.warn("ПРОВЕРКА | камень: список навыков не записал", var9);
      }
   }

   private static int земля(class_3218 мир, int x, int z) {
      мир.method_8497(x >> 4, z >> 4);
      return мир.method_8624(class_2903.field_13203, x, z);
   }

   private static Проверка.Сцена основа(Проверка.Сцена с, String... навыки) {
      навыки(с.мир, навыки);
      КопаетКамень.копнул = (где, что) -> ВЫКОПАЛ.putIfAbsent(где, что);
      return с;
   }

   private static void инвентарь(BoryaEntity б, class_1799... вещи) {
      б.bag().method_5448();
      б.bag().method_5447(35, new class_1799(class_1802.field_8831, 64));
      б.bag().method_5447(36, new class_1799(class_1802.field_8831, 64));

      for (class_1799 s : вещи) {
         class_1799 остаток = б.stow(s);
         if (!остаток.method_7960()) {
            McFriend.LOGGER.warn("ПРОВЕРКА | камень: в инвентарь не влезло {}", остаток);
         }
      }

      б.method_6122(class_1268.field_5808, class_1799.field_8037);
      б.method_5673(class_1304.field_6171, class_1799.field_8037);
      б.flip("ходить за мной", false);
   }

   private static Проверка.Сцена дома(Проверка.Сцена с, int брёвен, int камня, class_1799... вещи) {
      class_3218 мир = с.мир;
      int x = ДОМ.method_10263();
      int z = ДОМ.method_10260();
      int y = ПроверкаДерево.рельеф(мир, x, z);
      class_2338 сундук = new class_2338(x + 2, y, z - 2);
      Placed.ставитНачал();

      try {
         с.домик(ДОМ, 3, true);
         мир.method_8652(new class_2338(x, y + 1, z + 3), class_2246.field_10033.method_9564(), 2);
         мир.method_8652(new class_2338(x, y, z + 3), class_2246.field_10161.method_9564(), 2);
         мир.method_8652(new class_2338(x - 3, y + 1, z), class_2246.field_10124.method_9564(), 2);
         мир.method_8652(new class_2338(x - 3, y, z), class_2246.field_10124.method_9564(), 2);
         class_2680 кровать = (class_2680)class_2246.field_10069.method_9564().method_11657(class_2244.field_11177, class_2350.field_11043);
         мир.method_8652(new class_2338(x - 2, y, z - 1), (class_2680)кровать.method_11657(class_2244.field_9967, class_2742.field_12557), 2);
         мир.method_8652(new class_2338(x - 2, y, z - 2), (class_2680)кровать.method_11657(class_2244.field_9967, class_2742.field_12560), 2);
         мир.method_8652(сундук, class_2246.field_10034.method_9564(), 2);
         мир.method_8652(new class_2338(x + 2, y, z + 2), class_2246.field_9980.method_9564(), 2);
      } finally {
         Placed.ставитКончил();
      }

      class_1263 ящик = Box.at(мир, сундук);
      if (ящик != null) {
         if (брёвен > 0) {
            ящик.method_5447(0, new class_1799(class_1802.field_8583, брёвен));
         }

         if (камня > 0) {
            ящик.method_5447(1, new class_1799(class_1802.field_20412, камня));
         }
      }

      с.наМесте(new class_2338(x - 1, y, z + 1), -135.0F);
      class_2338 кроватьБори = new class_2338(x - 2, y, z - 2);
      return с.потом(б -> {
         инвентарь(б, вещи);
         б.method_5859(x + 0.5, y, z + 0.5);
         б.кровать().назначить(б, кроватьБори);
      });
   }

   private static class_1799 вещь(class_1792 что) {
      return new class_1799(что);
   }

   private static class_1799 кирка(class_1792 какая, int ударов) {
      class_1799 к = new class_1799(какая);
      к.method_7974(к.method_7936() - ударов);
      return к;
   }
}
