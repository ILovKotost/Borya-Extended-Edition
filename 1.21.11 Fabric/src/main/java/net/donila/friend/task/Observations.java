package net.donila.friend.task;

import java.util.*;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.wheel.WheelShow;
import net.fabricmc.fabric.api.event.player.*;
import net.minecraft.*;

public final class Observations {
   private static final Map<class_3218, List<Runnable>> lessons = new WeakHashMap<>();
   private static final Map<BoryaEntity, Long> nextLesson = new WeakHashMap<>();
   private static final Map<BoryaEntity, Conversation> cats = new WeakHashMap<>();
   private static final Map<BoryaEntity, Long> nextRemark = new WeakHashMap<>();
   private static final Map<BoryaEntity, String> lastRemark = new WeakHashMap<>();
   private record Conversation(UUID player, long end, int stage) {}

   public static void register() {
      net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_WORLD_TICK.register(world -> {
         var actions = lessons.remove(world);
         if (actions != null) actions.forEach(Runnable::run);
      });
      PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
         if (world instanceof class_3218 server && state.method_26204() instanceof class_2302 crop && crop.method_9825(state))
            observe(server, player, pos, "Кажется, понял, как тут собирают урожай.");
      });
      UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
         if (world instanceof class_3218 server && player.method_5998(hand).method_7909() instanceof class_1794) {
            var pos = hit.method_17777();
            if (!(server.method_8320(pos).method_26204() instanceof class_2344)) {
               afterAction(server, () -> {
                  if (server.method_8320(pos).method_26204() instanceof class_2344)
                     observe(server, player, pos, "Земля, мотыга, грядка. Запомнил.");
               });
            }
         }
         if (world instanceof class_3218 server && player.method_5998(hand).method_7909() instanceof class_1747 item
               && item.method_7711() instanceof class_2302) {
            var pos = hit.method_17777().method_10093(hit.method_17780());
            if (server.method_8320(pos).method_26215()) {
               afterAction(server, () -> {
                  if (server.method_8320(pos).method_27852(item.method_7711()))
                     observe(server, player, pos, "А семена надо сажать вот так.");
               });
            }
         }
         return class_1269.field_5811;
      });
      UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
         if (world instanceof class_3218 server && entity instanceof class_1429 animal
               && !animal.method_5765() && !animal.method_6479() && animal.method_6481(player.method_5998(hand))) {
            afterAction(server, () -> {
               if (animal.method_6479()) observe(server, player, animal.method_24515(), "Так вот чем их кормят.");
            });
         }
         return class_1269.field_5811;
      });
   }

   private static void afterAction(class_3218 world, Runnable action) {
      var actions = lessons.computeIfAbsent(world, key -> new ArrayList<>());
      if (actions.size() < 512) actions.add(action);
   }

   private static void observe(class_3218 world, class_1657 player, class_2338 pos, String words) {
      if (player.method_7325() || player.method_73183() != world) return;
      long now = world.method_75260();
      for (var cat : world.method_8390(BoryaEntity.class, new class_238(pos).method_1014(8),
         b -> b.method_5805() && !b.вОбмороке() && !b.method_6113())) {
         if (!cat.allowsCompanionUse(player)) continue;
         if (nextLesson.getOrDefault(cat, Long.MIN_VALUE) > now ||
             !net.donila.friend.box.Box.visible(world, cat.method_33571(), pos)) continue;
         nextLesson.put(cat, now + 100);
         try (var progress = net.donila.friend.skills.WorldSkills.forCat(cat)) {
            BoryaProgress.опыт(world, 200);
         }
         Gaze.глазами(cat, pos.method_46558());
         if (!cat.bubble().говорит()) cat.bubble().сказать(words);
         return;
      }
   }

   private static final Map<BoryaEntity, class_2338> eerieMusic = new WeakHashMap<>();

   public static boolean dancing(BoryaEntity cat) { return danceStyle(cat) != DanceStyle.NONE; }

   public static DanceStyle danceStyle(BoryaEntity cat) {
      if (cat.method_6113() || cat.вОбмороке() || cat.погиб() || cat.method_5854() != null || net.donila.friend.talk.ConversationFocus.active(cat)) return DanceStyle.NONE;
      var world = cat.method_73183();
      var center = cat.method_24515();
      class_2338 eerie = null;
      DanceStyle style = DanceStyle.NONE;
      double nearest = Double.MAX_VALUE;
      for (var pos : class_2338.method_10097(center.method_10069(-4,-2,-4), center.method_10069(4,2,4))) {
         if (world.method_8477(pos) && world.method_8320(pos).method_27852(class_2246.field_10223)
            && world.method_8321(pos) instanceof class_2619 box && box.method_60784().method_60754()) {
            var disc = box.method_5438(0);
            String id = class_7923.field_41178.method_10221(disc.method_7909()).toString();
            double distance = pos.method_10262(center);
            if (distance >= nearest) continue;
            nearest = distance;
            style = DanceStyle.fromDisc(id);
            eerie = null;
            if (id.equals("minecraft:music_disc_11") || id.equals("minecraft:music_disc_13") || id.equals("minecraft:music_disc_5")) {
               eerie = pos.method_10062();
            }
         }
      }
      if (eerie != null) {
         var last = eerieMusic.put(cat, eerie);
         if (!eerie.equals(last) && !cat.bubble().говорит()) {
            Gaze.глазами(cat, eerie.method_46558());
            var lines = List.of("Это точно пластинка? Будто кто-то за стеной.", "Выключи это, пожалуйста. Мне не по себе.",
               "Мы одни здесь? Я слышал шаги.", "Если это музыка, то у меня к музыканту вопросы.");
            cat.bubble().сказать(lines.get(cat.method_59922().method_43048(lines.size())));
         }
         return style;
      }
      eerieMusic.remove(cat);
      return style;
   }

   public static void tick(BoryaEntity cat, class_3218 world) {
      if (cat.field_6012 % 40 != 0 || cat.вОбмороке() || cat.method_6113() || cat.bubble().говорит()) return;
      long now = world.method_75260();
      var conversation = cats.get(cat);
      if (conversation != null && conversation.stage != 0 && conversation.end > now) return;
      var player = cat.companionOwner() == null ? world.method_18460(cat, 8) : world.method_18470(cat.companionOwner());
      if (player == null || player.method_7325() || !player.method_5805() || cat.method_5858(player) > 64 || !cat.method_6057(player)) return;
      var black = world.method_8390(class_1451.class, cat.method_5829().method_1014(6), c ->
         c.method_47843().method_40225(net.minecraft.class_10686.field_56269) || c.method_47843().method_40225(net.minecraft.class_10686.field_56260));
      if (!black.isEmpty() && (conversation == null || conversation.end <= now)) {
         cats.put(cat, new Conversation(player.method_5667(), now + 600, 1));
         Gaze.глазами(cat, black.getFirst().method_73189());
         cat.bubble().сказать(cat.method_59922().method_43048(2) == 0 ?
            "О, он так на меня похож!" : "Ты такой же, как я... Только маленький.");
         return;
      }
      if (nextRemark.getOrDefault(cat, 0L) > now) return;
      boolean danger = player.method_5809() || player.method_6032() <= 6;
      if (danger || cat.method_59922().method_43048(16) == 0) {
         var current = cat.tasks().current();
         var lines = remarks(current);
         if (!danger && current == null && world.method_8520(cat.method_24515())) {
            lines = List.of("Дождь хорош для грядок. Для меня — спорно.", "У тебя зонтик есть? А для хвоста?",
               "Давай переждём под крышей. Я знаю, где сухо.", "Усы мокрые. Сегодня я официально недоволен.");
         }
         if (player.method_5809()) {
            lines = List.of("Ты горишь! В воду, быстро!", "Сначала потушись. Остальное подождёт.", "Эй, на тебе огонь! Отойди от лавы!");
         } else if (player.method_6032() <= 6) {
            lines = List.of("Отступи и поешь. Сейчас самое время.", "У тебя сил почти не осталось. Давай в укрытие.",
               "Постой, отдышись. Я рядом.", "Мы можем вернуться за вещами. Сначала надо выбраться.");
         }
         if (!danger && cat.costume() && cat.relationship() >= 7 && !cat.злится() && cat.method_59922().method_43048(3) == 0) {
            lines = List.of("С тобой даже обычная прогулка как свидание.",
               "Если будешь так смотреть, я решу, что тебе нравится мой наряд.",
               "У тебя сегодня улыбка красивая. Вот я и сказал.",
               "Пойдём посмотрим на звёзды? Место я знаю.");
         }
         String previous = lastRemark.get(cat);
         var choices = lines.stream().filter(line -> !line.equals(previous)).toList();
         if (choices.isEmpty()) return;
         String line = choices.get(cat.method_59922().method_43048(choices.size()));
         lastRemark.put(cat, line);
         nextRemark.put(cat, now + (danger ? 400 : 1000 + cat.method_59922().method_43048(600)));
         cat.bubble().сказать(line);
      }
   }

   // A missing task is normal while talking, between jobs or after cancellation.
   static List<String> remarks(Task current) {
      return switch (current) {
            case Wood wood -> List.of("Чур, щепки твои.", "Это последнее дерево. Наверное.", "Из этого бревна вышла бы славная скамейка.",
               "Слышишь, как топор звенит? Скоро менять.", "Не стой под ветками. Я тебя вижу.", "Этот дуб дольше меня тут живёт. Вот жил.");
            case Рыбалка fishing -> List.of("Тише, она почти поверила.", "Надеюсь, сегодня клюёт что-нибудь кроме сапог.",
               "Рыба там тоже ждёт, когда я уйду.", "Поплавок дёрнулся или мне показалось?", "Если поймаю лосося, ужин мой.", "Пожалуй, сегодня рыба ловит нас на терпение.");
            case Лодка boat -> List.of("Капитан, где наш берег?", "Можешь грести, я посмотрю по сторонам.", "Надо было взять что-нибудь перекусить.",
               "Я держусь. За лодку, если что.", "Не поворачивай резко, у меня хвост за бортом.", "Сушу вижу. Это моё любимое объявление.");
            case Садовничество garden -> List.of("Эта картошка явно выросла за ночь.", "Морковь на проверку оставь мне.", "Неплохо тут всё прижилось.",
               "Оставлю семена на следующий посев.", "Тут ещё рано собирать. Пусть растёт.", "Урожай в сундук. И я ничего не съел. Пока.");
            case СамВШахту mine -> List.of("Я запомнил дорогу. Кажется.", "Ещё одна жила — и домой.", "Хорошо, что я взял кирку.",
               "Если услышишь воду, скажи. Я обойду.", "Не всё блестящее — алмаз, я уже проверял.", "Поставь факел у поворота. Мы здесь второй раз.");
            case net.donila.friend.blueprint.Construction build -> List.of("Эта стена точно была на чертеже.", "Сюда бы ещё окно. Ладно, строю по плану.",
               "Один блок за раз, и будет дом.", "Проверь, оставили ли мы место для двери.", "Хорошо, что чертёж не намок. Я бы тут заблудился.");
            case РемонтДома repair -> List.of("Крипер мог бы и постучаться.", "Починю. А потом поговорим про забор.", "Этого блока как раз не хватало.",
               "Я помню, что тут было. Дай минуту.", "Заделаю дыру, а потом посмотрим, откуда он пришёл.");
            case null, default -> List.of("У нас сегодня дела или гуляем?", "Ты всегда так быстро ходишь?", "Я бы сейчас перекусил.",
               "Если что, я рядом. Почти.", "У тебя опять весь карман в булыжнике?", "Хорошее место. Тут бы посидеть.",
               "Если увидишь рыбу, скажи ей, что я ищу.", "Не спеши. Мы никуда не опаздываем. Наверное.",
               "Как думаешь, если поставить печку у кровати, появится отопление?", "Знаешь, мне нравится, когда ты просто сидишь рядом.",
               "Сегодня досчитал до трёх куриц, а потом они разошлись. Сговор.", "Захочешь отдохнуть — я здесь подожду.",
               "Я не потерялся. Я изучал альтернативный маршрут.", "А давай в следующий раз возьмём с собой больше еды?",
               "Здесь можно было бы посадить дерево. У меня уже есть любимый угол под ним.");
         };
   }

   public static void answers(class_3222 player, BoryaEntity cat, List<WheelShow.Ответ> answers) {
      var talk = cats.get(cat);
      if (talk == null || talk.end <= player.method_51469().method_75260() || !talk.player.equals(player.method_5667())
          || cat.method_5858(player) > 64) return;
      if (talk.stage == 1) answers.add(new WheelShow.Ответ("cat_son", "Это твой сын?", true, ""));
      if (talk.stage == 2) {
         answers.add(new WheelShow.Ответ("cat_why", "А в чём дело?", true, ""));
         answers.add(new WheelShow.Ответ("cat_joke", "Ладно, я пошутил", true, ""));
         answers.add(new WheelShow.Ответ("cat_twins", "Зато вы как близнецы", true, ""));
      }
   }

   public static boolean answer(class_3222 player, BoryaEntity cat, String choice) {
      var talk = cats.get(cat);
      if (talk == null || !talk.player.equals(player.method_5667()) || talk.end <= player.method_51469().method_75260()) return false;
      if (talk.stage == 1 && !choice.equals("cat_son") || talk.stage == 2 && choice.equals("cat_son") || talk.stage == 0) return false;
      cat.bubble().сказать(switch (choice) {
         case "cat_son" -> "Не смешно...";
         case "cat_why" -> "Я его не рожал!";
         case "cat_joke" -> "Вот и я ему так скажу, если спросит.";
         default -> "Тогда пусть он сегодня вместо меня дрова рубит.";
      });
      cats.put(cat, new Conversation(player.method_5667(), player.method_51469().method_75260() +
         (choice.equals("cat_son") ? 600 : 3600), choice.equals("cat_son") ? 2 : 0));
      return true;
   }
}
