package net.donila.friend.okno;

import java.util.Map;
import java.util.function.Function;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.donila.friend.task.Мастерит;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ДелоСтрокой {
   public static final int БЕЗ = 0;
   public static final int СЕРДЦЕ = 1;
   public static final int МОЛНИЯ = 2;
   private static final Map<String, ДелоСтрокой.Как> ДЕЛА = Map.ofEntries(
      Map.entry("nothing to do", вещь("Ничего не делает", net.minecraft.world.item.Items.CLOCK)),
      Map.entry("дома", вещь("Дома", net.minecraft.world.item.Items.OAK_DOOR)),
      Map.entry("ходить за мной", вещь("Идёт за тобой", net.minecraft.world.item.Items.COMPASS)),
      Map.entry("добыть дерево", вещь("Рубит дерево для тебя", net.minecraft.world.item.Items.OAK_LOG)),
      Map.entry("Поесть", вещь("Ищет, что поесть", net.minecraft.world.item.Items.COOKED_BEEF)),
      Map.entry("спать", вещь("Спит", net.minecraft.world.item.Items.BED.red())),
      Map.entry("нести кровать", вещь("Несёт кровать", net.minecraft.world.item.Items.BED.red())),
      Map.entry("дерётся", вещь("Дерётся", net.minecraft.world.item.Items.IRON_SWORD)),
      Map.entry("враг атакует", вещь("Прячется от врага", net.minecraft.world.item.Items.SHIELD)),
      Map.entry("страх", вещь("Боится", net.minecraft.world.item.Items.RABBIT_FOOT)),
      Map.entry("грохот", вещь("Испугался грохота", net.minecraft.world.item.Items.GUNPOWDER)),
      Map.entry("укрыться", вещь("Прячется от дождя", net.minecraft.world.item.Items.WATER_BUCKET)),
      Map.entry("вылез из воды", вещь("Вылез из воды", net.minecraft.world.item.Items.LILY_PAD)),
      Map.entry("цветок", вЛевой("Рассматривает цветок")),
      Map.entry("получил", вЛевой("Рассматривает подарок")),
      Map.entry("рыба", вЛевой("Рассматривает рыбу")),
      Map.entry("отдаёт обратно", вЛевой("Отдаёт тебе вещь")),
      Map.entry("поднимает, что ты бросил", new ДелоСтрокой.Как("Подбирает, что ты бросил", ДелоСтрокой::брошено, 0)),
      Map.entry("замурован", вещь("Выбирается из ловушки", net.minecraft.world.item.Items.IRON_PICKAXE)),
      Map.entry("уступает", вещь("Уступает тебе место", net.minecraft.world.item.Items.OAK_PLANKS)),
      Map.entry("ворчит на тебя", вещь("Ворчит на тебя", net.minecraft.world.item.Items.GOAT_HORN)),
      Map.entry("сказать тебе", вещь("Хочет тебе что-то сказать", net.minecraft.world.item.Items.WRITABLE_BOOK)),
      Map.entry("издали", вещь("Смотрит издали", net.minecraft.world.item.Items.SPYGLASS)),
      Map.entry("разобрать стройку", вещь("Разбирает свою стройку", net.minecraft.world.item.Items.COBBLESTONE)),
      Map.entry("копает себе землю", вещь("Копает себе землю", net.minecraft.world.item.Items.DIRT)),
      Map.entry("рубит себе дерево", вещь("Рубит себе дерево", net.minecraft.world.item.Items.OAK_LOG)),
      Map.entry("делает топор", делает("Делает топор", net.minecraft.world.item.Items.WOODEN_AXE)),
      Map.entry("делает кирку", делает("Делает кирку", net.minecraft.world.item.Items.WOODEN_PICKAXE)),
      Map.entry("делает лопату", делает("Делает лопату", net.minecraft.world.item.Items.WOODEN_SHOVEL)),
      Map.entry("делает мотыгу", делает("Делает мотыгу", net.minecraft.world.item.Items.WOODEN_HOE)),
      Map.entry("делает меч", делает("Делает меч", net.minecraft.world.item.Items.WOODEN_SWORD)),
      Map.entry("идёт за камнем", вещь("Идёт за камнем", net.minecraft.world.item.Items.COBBLESTONE)),
      Map.entry("копает себе камень", вещь("Копает себе камень", net.minecraft.world.item.Items.COBBLESTONE)),
      Map.entry("просит булыжник", вещь("Просит булыжник", net.minecraft.world.item.Items.COBBLESTONE)),
      Map.entry("берёт булыжник из сундука", вещь("Берёт булыжник из сундука", net.minecraft.world.item.Items.CHEST)),
      Map.entry("берёт дерево из сундука", вещь("Берёт дерево из сундука", net.minecraft.world.item.Items.CHEST)),
      Map.entry("кладёт дерево в сундук", вещь("Кладёт дерево в сундук", net.minecraft.world.item.Items.CHEST)),
      Map.entry("берёт инструмент из сундука", вещь("Берёт инструмент из сундука", net.minecraft.world.item.Items.CHEST)),
      Map.entry("ставит верстак", вещь("Ставит верстак", net.minecraft.world.item.Items.CRAFTING_TABLE)),
      Map.entry("забирает свой верстак", вещь("Забирает свой верстак", net.minecraft.world.item.Items.CRAFTING_TABLE)),
      Map.entry("делает себе вещи", вещь("Делает себе вещи", net.minecraft.world.item.Items.CRAFTING_TABLE)),
      Map.entry("идёт за деревом", вещь("Идёт за деревом", net.minecraft.world.item.Items.OAK_LOG)),
      Map.entry("просит дерево", вещь("Просит дерево", net.minecraft.world.item.Items.OAK_LOG)),
      Map.entry("берёт железо из сундука", вещь("Берёт железо из сундука", net.minecraft.world.item.Items.CHEST)),
      Map.entry("берёт топливо из сундука", вещь("Берёт топливо из сундука", net.minecraft.world.item.Items.CHEST)),
      Map.entry("просит железо", вещь("Просит железо", net.minecraft.world.item.Items.IRON_INGOT)),
      Map.entry("ставит печку", вещь("Ставит печку", net.minecraft.world.item.Items.FURNACE)),
      Map.entry("плавит железо", вещь("Плавит железо", net.minecraft.world.item.Items.FURNACE)),
      Map.entry("просит вернуть", вещь("Просит вернуть своё", net.minecraft.world.item.Items.FURNACE)),
      Map.entry("подбирает своё у печки", вещь("Подбирает своё у печки", net.minecraft.world.item.Items.FURNACE)),
      Map.entry("забирает свою печку", вещь("Забирает свою печку", net.minecraft.world.item.Items.FURNACE)),
      Map.entry("делает нагрудник", делает("Делает нагрудник", net.minecraft.world.item.Items.IRON_CHESTPLATE)),
      Map.entry("делает поножи", делает("Делает поножи", net.minecraft.world.item.Items.IRON_LEGGINGS)),
      Map.entry("делает ботинки", делает("Делает ботинки", net.minecraft.world.item.Items.IRON_BOOTS)),
      Map.entry("делает шлем", делает("Делает шлем", net.minecraft.world.item.Items.IRON_HELMET)),
      Map.entry("делает щит", делает("Делает щит", net.minecraft.world.item.Items.SHIELD)),
      Map.entry("берёт блоки из сундука", вещь("Берёт блоки из сундука", net.minecraft.world.item.Items.CHEST)),
      Map.entry("кладёт лишние блоки в сундук", вещь("Кладёт лишние блоки в сундук", net.minecraft.world.item.Items.CHEST)),
      Map.entry("собирает саженцы", вещь("Собирает саженцы", net.minecraft.world.item.Items.OAK_SAPLING)),
      Map.entry("кладёт саженцы в сундук", вещь("Кладёт саженцы в сундук", net.minecraft.world.item.Items.CHEST)),
      Map.entry("берёт саженцы из сундука", вещь("Берёт саженцы из сундука", net.minecraft.world.item.Items.CHEST)),
      Map.entry("сажает рощу", вещь("Сажает рощу", net.minecraft.world.item.Items.OAK_SAPLING)),
      Map.entry("идёт домой", вещь("Идёт домой", net.minecraft.world.item.Items.OAK_DOOR)),
      Map.entry("ждёт у входа", вещь("Ждёт тебя у входа", net.minecraft.world.item.Items.TORCH)),
      Map.entry("в своей шахте", вещь("В своей шахте", net.minecraft.world.item.Items.IRON_PICKAXE)),
      Map.entry("обморок", new ДелоСтрокой.Как("В обмороке", б -> net.minecraft.world.item.ItemStack.EMPTY, 2)),
      Map.entry("без сознания", new ДелоСтрокой.Как("Без сознания", б -> net.minecraft.world.item.ItemStack.EMPTY, 1))
   );
   private static final ДелоСтрокой.Как ПРИКАЗ = вещь("Выполняет приказ", net.minecraft.world.item.Items.MAP);
   private static final ДелоСтрокой.Как НИЧЕГО = ДЕЛА.get("nothing to do");

   private ДелоСтрокой() {
   }

   private static ДелоСтрокой.Как вещь(String строка, net.minecraft.world.item.Item что) {
      return new ДелоСтрокой.Как(строка, б -> new net.minecraft.world.item.ItemStack(что), 0);
   }

   private static ДелоСтрокой.Как вЛевой(String строка) {
      return new ДелоСтрокой.Как(строка, б -> б.getOffhandItem().copyWithCount(1), 0);
   }

   private static ДелоСтрокой.Как делает(String строка, net.minecraft.world.item.Item обычно) {
      return new ДелоСтрокой.Как(строка, б -> {
         net.minecraft.world.item.ItemStack что = б.tasks().current() instanceof Мастерит м ? м.мастерит() : net.minecraft.world.item.ItemStack.EMPTY;
         return что.isEmpty() ? new net.minecraft.world.item.ItemStack(обычно) : что.copyWithCount(1);
      }, 0);
   }

   private static net.minecraft.world.item.ItemStack брошено(BoryaEntity б) {
      net.minecraft.world.entity.item.ItemEntity e = б.брошеноМне();
      return e != null && e.isAlive() ? e.getItem().copyWithCount(1) : б.getMainHandItem().copyWithCount(1);
   }

   public static ДелоСтрокой.Дело из(BoryaEntity б) {
      Task дело = б.tasks().current();
      ДелоСтрокой.Как как = б.ordered() ? ПРИКАЗ : (дело == null ? НИЧЕГО : ДЕЛА.get(дело.name()));
      if (как == null) {
         String имя = дело.name();
         return new ДелоСтрокой.Дело(имя.isEmpty() ? НИЧЕГО.строка() : Character.toUpperCase(имя.charAt(0)) + имя.substring(1), net.minecraft.world.item.ItemStack.EMPTY, 0);
      } else {
         return new ДелоСтрокой.Дело(как.строка(), как.значок().apply(б), как.особый());
      }
   }

   public record Дело(String строка, net.minecraft.world.item.ItemStack значок, int особый) {
   }

   private record Как(String строка, Function<BoryaEntity, net.minecraft.world.item.ItemStack> значок, int особый) {
   }
}
