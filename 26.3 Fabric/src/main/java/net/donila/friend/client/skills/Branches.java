package net.donila.friend.client.skills;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
final class Branches {
   static final Set<String> ЗАБАГОВАНЫ = Set.of("шахта", "добыча");
   static final String ЗАБАГОВАНО = "Пока очень забаговано";
   static final int ЗАБАГОВАНО_ЦВЕТ = 16733525;
   private static final String[] МАТЕРИАЛ = new String[]{"Деревянные", "Каменные и золотые", "Железные", "Алмазные", "Незеритовые"};
   private static final String[] ЧЕМ = new String[]{"деревянными", "каменными и золотыми", "железными", "алмазными", "незеритовыми"};
   private static final net.minecraft.world.item.Item[][] ИНСТРУМЕНТЫ = new net.minecraft.world.item.Item[][]{
      {net.minecraft.world.item.Items.WOODEN_AXE, net.minecraft.world.item.Items.WOODEN_SHOVEL, net.minecraft.world.item.Items.WOODEN_HOE},
      {net.minecraft.world.item.Items.STONE_AXE, net.minecraft.world.item.Items.STONE_SHOVEL, net.minecraft.world.item.Items.STONE_HOE},
      {net.minecraft.world.item.Items.IRON_AXE, net.minecraft.world.item.Items.IRON_SHOVEL, net.minecraft.world.item.Items.IRON_HOE},
      {net.minecraft.world.item.Items.DIAMOND_AXE, net.minecraft.world.item.Items.DIAMOND_SHOVEL, net.minecraft.world.item.Items.DIAMOND_HOE},
      {net.minecraft.world.item.Items.NETHERITE_AXE, net.minecraft.world.item.Items.NETHERITE_SHOVEL, net.minecraft.world.item.Items.NETHERITE_HOE}
   };
   static final Branches.Ветка БОРЯ;

   private Branches() {
   }

   static {
      List<Branches.Узел> узлы = new ArrayList<>();

      for (int i = 0; i < 5; i++) {
         net.minecraft.world.item.Item[] и = ИНСТРУМЕНТЫ[i];
         узлы.add(
            new Branches.Узел(
               "и" + (i + 1),
               0,
               i + 1,
               Branches.Вид.МОЖНО,
               new net.minecraft.world.item.ItemStack(и[0]),
               -1.0F,
               -2.0F,
               -11.0F,
               13.0F,
               List.of(new Branches.Веер(new net.minecraft.world.item.ItemStack(и[1]), -38.0F), new Branches.Веер(new net.minecraft.world.item.ItemStack(и[2]), 38.0F)),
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
            new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD),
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
            new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LANTERN),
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
            new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CRAFTING_TABLE),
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
         new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CHEST), -1.0F, -2.0F, -11.0F, 13.0F,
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
      var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(значок));
      return new Узел(id, ряд, ступень, Вид.МОЖНО, new net.minecraft.world.item.ItemStack(item),
         -1, -2, -11, 13, List.of(), true, Знак.НИЧЕГО, имя, описание);
   }

   @Environment(EnvType.CLIENT)
   record Веер(net.minecraft.world.item.ItemStack что, float угол) {
   }

   @Environment(EnvType.CLIENT)
   record Ветка(String id, String название, net.minecraft.resources.Identifier окно, List<Branches.Узел> узлы, List<String> ряды, Set<Integer> безСвязей) {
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
      net.minecraft.world.item.ItemStack значок,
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
