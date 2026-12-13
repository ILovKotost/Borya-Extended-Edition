package net.donila.friend.okno;

import java.util.Map;
import java.util.function.Function;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.donila.friend.task.Мастерит;
import net.minecraft.class_1542;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;

public final class ДелоСтрокой {
   public static final int БЕЗ = 0;
   public static final int СЕРДЦЕ = 1;
   public static final int МОЛНИЯ = 2;
   private static final Map<String, ДелоСтрокой.Как> ДЕЛА = Map.ofEntries(
      Map.entry("nothing to do", вещь("Ничего не делает", class_1802.field_8557)),
      Map.entry("дома", вещь("Дома", class_1802.field_8691)),
      Map.entry("ходить за мной", вещь("Идёт за тобой", class_1802.field_8251)),
      Map.entry("добыть дерево", вещь("Рубит дерево для тебя", class_1802.field_8583)),
      Map.entry("Поесть", вещь("Ищет, что поесть", class_1802.field_8176)),
      Map.entry("спать", вещь("Спит", class_1802.field_8789)),
      Map.entry("нести кровать", вещь("Несёт кровать", class_1802.field_8789)),
      Map.entry("дерётся", вещь("Дерётся", class_1802.field_8371)),
      Map.entry("враг атакует", вещь("Прячется от врага", class_1802.field_8255)),
      Map.entry("страх", вещь("Боится", class_1802.field_8073)),
      Map.entry("грохот", вещь("Испугался грохота", class_1802.field_8054)),
      Map.entry("укрыться", вещь("Прячется от дождя", class_1802.field_8705)),
      Map.entry("вылез из воды", вещь("Вылез из воды", class_1802.field_17524)),
      Map.entry("цветок", вЛевой("Рассматривает цветок")),
      Map.entry("получил", вЛевой("Рассматривает подарок")),
      Map.entry("рыба", вЛевой("Рассматривает рыбу")),
      Map.entry("отдаёт обратно", вЛевой("Отдаёт тебе вещь")),
      Map.entry("поднимает, что ты бросил", new ДелоСтрокой.Как("Подбирает, что ты бросил", ДелоСтрокой::брошено, 0)),
      Map.entry("замурован", вещь("Выбирается из ловушки", class_1802.field_8403)),
      Map.entry("уступает", вещь("Уступает тебе место", class_1802.field_8118)),
      Map.entry("ворчит на тебя", вещь("Ворчит на тебя", class_1802.field_39057)),
      Map.entry("сказать тебе", вещь("Хочет тебе что-то сказать", class_1802.field_8674)),
      Map.entry("издали", вещь("Смотрит издали", class_1802.field_27070)),
      Map.entry("разобрать стройку", вещь("Разбирает свою стройку", class_1802.field_20412)),
      Map.entry("копает себе землю", вещь("Копает себе землю", class_1802.field_8831)),
      Map.entry("рубит себе дерево", вещь("Рубит себе дерево", class_1802.field_8583)),
      Map.entry("делает топор", делает("Делает топор", class_1802.field_8406)),
      Map.entry("делает кирку", делает("Делает кирку", class_1802.field_8647)),
      Map.entry("делает лопату", делает("Делает лопату", class_1802.field_8876)),
      Map.entry("делает мотыгу", делает("Делает мотыгу", class_1802.field_8167)),
      Map.entry("делает меч", делает("Делает меч", class_1802.field_8091)),
      Map.entry("идёт за камнем", вещь("Идёт за камнем", class_1802.field_20412)),
      Map.entry("копает себе камень", вещь("Копает себе камень", class_1802.field_20412)),
      Map.entry("просит булыжник", вещь("Просит булыжник", class_1802.field_20412)),
      Map.entry("берёт булыжник из сундука", вещь("Берёт булыжник из сундука", class_1802.field_8106)),
      Map.entry("берёт дерево из сундука", вещь("Берёт дерево из сундука", class_1802.field_8106)),
      Map.entry("кладёт дерево в сундук", вещь("Кладёт дерево в сундук", class_1802.field_8106)),
      Map.entry("берёт инструмент из сундука", вещь("Берёт инструмент из сундука", class_1802.field_8106)),
      Map.entry("ставит верстак", вещь("Ставит верстак", class_1802.field_8465)),
      Map.entry("забирает свой верстак", вещь("Забирает свой верстак", class_1802.field_8465)),
      Map.entry("делает себе вещи", вещь("Делает себе вещи", class_1802.field_8465)),
      Map.entry("идёт за деревом", вещь("Идёт за деревом", class_1802.field_8583)),
      Map.entry("просит дерево", вещь("Просит дерево", class_1802.field_8583)),
      Map.entry("берёт железо из сундука", вещь("Берёт железо из сундука", class_1802.field_8106)),
      Map.entry("берёт топливо из сундука", вещь("Берёт топливо из сундука", class_1802.field_8106)),
      Map.entry("просит железо", вещь("Просит железо", class_1802.field_8620)),
      Map.entry("ставит печку", вещь("Ставит печку", class_1802.field_8732)),
      Map.entry("плавит железо", вещь("Плавит железо", class_1802.field_8732)),
      Map.entry("просит вернуть", вещь("Просит вернуть своё", class_1802.field_8732)),
      Map.entry("подбирает своё у печки", вещь("Подбирает своё у печки", class_1802.field_8732)),
      Map.entry("забирает свою печку", вещь("Забирает свою печку", class_1802.field_8732)),
      Map.entry("делает нагрудник", делает("Делает нагрудник", class_1802.field_8523)),
      Map.entry("делает поножи", делает("Делает поножи", class_1802.field_8396)),
      Map.entry("делает ботинки", делает("Делает ботинки", class_1802.field_8660)),
      Map.entry("делает шлем", делает("Делает шлем", class_1802.field_8743)),
      Map.entry("делает щит", делает("Делает щит", class_1802.field_8255)),
      Map.entry("берёт блоки из сундука", вещь("Берёт блоки из сундука", class_1802.field_8106)),
      Map.entry("кладёт лишние блоки в сундук", вещь("Кладёт лишние блоки в сундук", class_1802.field_8106)),
      Map.entry("собирает саженцы", вещь("Собирает саженцы", class_1802.field_17535)),
      Map.entry("кладёт саженцы в сундук", вещь("Кладёт саженцы в сундук", class_1802.field_8106)),
      Map.entry("берёт саженцы из сундука", вещь("Берёт саженцы из сундука", class_1802.field_8106)),
      Map.entry("сажает рощу", вещь("Сажает рощу", class_1802.field_17535)),
      Map.entry("идёт домой", вещь("Идёт домой", class_1802.field_8691)),
      Map.entry("ждёт у входа", вещь("Ждёт тебя у входа", class_1802.field_8810)),
      Map.entry("в своей шахте", вещь("В своей шахте", class_1802.field_8403)),
      Map.entry("обморок", new ДелоСтрокой.Как("В обмороке", б -> class_1799.field_8037, 2)),
      Map.entry("без сознания", new ДелоСтрокой.Как("Без сознания", б -> class_1799.field_8037, 1))
   );
   private static final ДелоСтрокой.Как ПРИКАЗ = вещь("Выполняет приказ", class_1802.field_8895);
   private static final ДелоСтрокой.Как НИЧЕГО = ДЕЛА.get("nothing to do");

   private ДелоСтрокой() {
   }

   private static ДелоСтрокой.Как вещь(String строка, class_1792 что) {
      return new ДелоСтрокой.Как(строка, б -> new class_1799(что), 0);
   }

   private static ДелоСтрокой.Как вЛевой(String строка) {
      return new ДелоСтрокой.Как(строка, б -> б.method_6079().method_46651(1), 0);
   }

   private static ДелоСтрокой.Как делает(String строка, class_1792 обычно) {
      return new ДелоСтрокой.Как(строка, б -> {
         class_1799 что = б.tasks().current() instanceof Мастерит м ? м.мастерит() : class_1799.field_8037;
         return что.method_7960() ? new class_1799(обычно) : что.method_46651(1);
      }, 0);
   }

   private static class_1799 брошено(BoryaEntity б) {
      class_1542 e = б.брошеноМне();
      return e != null && e.method_5805() ? e.method_6983().method_46651(1) : б.method_6047().method_46651(1);
   }

   public static ДелоСтрокой.Дело из(BoryaEntity б) {
      Task дело = б.tasks().current();
      ДелоСтрокой.Как как = б.ordered() ? ПРИКАЗ : (дело == null ? НИЧЕГО : ДЕЛА.get(дело.name()));
      if (как == null) {
         String имя = дело.name();
         return new ДелоСтрокой.Дело(имя.isEmpty() ? НИЧЕГО.строка() : Character.toUpperCase(имя.charAt(0)) + имя.substring(1), class_1799.field_8037, 0);
      } else {
         return new ДелоСтрокой.Дело(как.строка(), как.значок().apply(б), как.особый());
      }
   }

   public record Дело(String строка, class_1799 значок, int особый) {
   }

   private record Как(String строка, Function<BoryaEntity, class_1799> значок, int особый) {
   }
}
