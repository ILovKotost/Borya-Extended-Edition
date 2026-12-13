package net.donila.friend.client.skills;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;

@Environment(EnvType.CLIENT)
final class Branches {
   static final Set<String> ЗАБАГОВАНЫ = Set.of("шахта", "добыча");
   static final String ЗАБАГОВАНО = "Пока очень забаговано";
   static final int ЗАБАГОВАНО_ЦВЕТ = 16733525;
   private static final String[] МАТЕРИАЛ = new String[]{"Деревянные", "Каменные и золотые", "Железные", "Алмазные", "Незеритовые"};
   private static final String[] ЧЕМ = new String[]{"деревянными", "каменными и золотыми", "железными", "алмазными", "незеритовыми"};
   private static final class_1792[][] ИНСТРУМЕНТЫ = new class_1792[][]{
      {class_1802.field_8406, class_1802.field_8876, class_1802.field_8167},
      {class_1802.field_8062, class_1802.field_8776, class_1802.field_8431},
      {class_1802.field_8475, class_1802.field_8699, class_1802.field_8609},
      {class_1802.field_8556, class_1802.field_8250, class_1802.field_8527},
      {class_1802.field_22025, class_1802.field_22023, class_1802.field_22026}
   };
   static final Branches.Ветка БОРЯ;

   private Branches() {
   }

   static {
      List<Branches.Узел> узлы = new ArrayList<>();

      for (int i = 0; i < 5; i++) {
         class_1792[] и = ИНСТРУМЕНТЫ[i];
         узлы.add(
            new Branches.Узел(
               "и" + (i + 1),
               0,
               i + 1,
               Branches.Вид.МОЖНО,
               new class_1799(и[0]),
               -1.0F,
               -2.0F,
               -11.0F,
               13.0F,
               List.of(new Branches.Веер(new class_1799(и[1]), -38.0F), new Branches.Веер(new class_1799(и[2]), 38.0F)),
               true,
               Branches.Знак.НИЧЕГО,
               МАТЕРИАЛ[i] + " инструменты",
               "Работает " + ЧЕМ[i] + " инструментами."
            )
         );
      }

      узлы.add(
         new Branches.Узел(
            "бой",
            1,
            1,
            Branches.Вид.МОЖНО,
            new class_1799(class_1802.field_8371),
            -1.0F,
            -2.0F,
            -11.0F,
            13.0F,
            List.of(),
            true,
            Branches.Знак.НИЧЕГО,
            "Бой",
            "Учится драться. Открывает ветку боя."
         )
      );
      узлы.add(
         new Branches.Узел(
            "шахта",
            1,
            2,
            Branches.Вид.МОЖНО,
            new class_1799(class_1802.field_16539),
            -1.0F,
            -2.0F,
            -11.0F,
            13.0F,
            List.of(),
            true,
            Branches.Знак.НИЧЕГО,
            "Шахта",
            "Ходит с тобой в шахту."
         )
      );
      узлы.add(
         new Branches.Узел(
            "добыча",
            1,
            4,
            Branches.Вид.МОЖНО,
            new class_1799(class_1802.field_8465),
            -1.0F,
            -2.0F,
            -11.0F,
            13.0F,
            List.of(),
            true,
            Branches.Знак.НИЧЕГО,
            "Добыча",
            "Сам делает себе вещи."
         )
      );
      узлы.add(new Branches.Узел("мешок", 3, 2, Branches.Вид.МОЖНО,
         new class_1799(class_1802.field_8106), -1.0F, -2.0F, -11.0F, 13.0F,
         List.of(), true, Branches.Знак.НИЧЕГО, "Мешок", "Добавляет 9 обычных ячеек в мешок Бори."));
      узлы.add(навык("рыболов", 1, 5, "fishing_rod", "Рыбачий глаз",
         "На 25% короче ожидание клёва. Поплавок под присмотром. Почти."));
      узлы.add(навык("дыхание", 2, 1, "feather", "Второе дыхание",
         "На 10% меньше расход энергии. Боря освоил глубокое «фух»."));
      узлы.add(навык("передышка", 2, 3, "red_bed", "Мастер подушки",
         "Во сне энергия восстанавливается на 25% быстрее. Не будить, идёт тренировка."));
      узлы.add(навык("закалка", 2, 5, "golden_carrot", "Запас сил",
         "Расход энергии снижается до 75% от обычного. Лапы ещё не сдаются."));
      узлы.add(навык("карманы", 3, 3, "bundle", "Карманный пылесос",
         "Подбирает вещи на блок дальше. Это не мусор, это запасы."));
      узлы.add(навык("сборщик", 3, 5, "hopper", "Лапы быстрее",
         "Проверяет землю на выпавшие вещи вдвое чаще. Кто первый, того и палка."));

      БОРЯ = new Branches.Ветка(
         "borya",
         "Боря",
         McFriend.id("textures/gui/skills/branch_borya.png"),
         List.copyOf(узлы),
         List.of("Инструменты", "Ловкость", "Выносливость", "Мешок"),
         Set.of()
      );
   }

   private static Узел навык(String id, int ряд, int ступень, String значок, String имя, String описание) {
      var item = net.minecraft.class_7923.field_41178.method_63535(class_2960.method_60656(значок));
      return new Узел(id, ряд, ступень, Вид.МОЖНО, new class_1799(item),
         -1, -2, -11, 13, List.of(), true, Знак.НИЧЕГО, имя, описание);
   }

   @Environment(EnvType.CLIENT)
   record Веер(class_1799 что, float угол) {
   }

   @Environment(EnvType.CLIENT)
   record Ветка(String id, String название, class_2960 окно, List<Branches.Узел> узлы, List<String> ряды, Set<Integer> безСвязей) {
   }

   @Environment(EnvType.CLIENT)
   static enum Вид {
      ЕСТЬ,
      МОЖНО,
      ПУСТО;
   }

   @Environment(EnvType.CLIENT)
   static enum Знак {
      НИЧЕГО,
      КРИТ,
      ВЗМАХ;
   }

   @Environment(EnvType.CLIENT)
   record Узел(
      String id,
      int ряд,
      int ст,
      Branches.Вид вид,
      class_1799 значок,
      float sx,
      float sy,
      float рукX,
      float рукY,
      List<Branches.Веер> веер,
      boolean место,
      Branches.Знак знак,
      String имя,
      String что
   ) {
   }
}
