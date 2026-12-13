package net.donila.friend.task;

import java.util.*;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.wheel.WheelShow;
import net.fabricmc.fabric.api.event.player.*;
public final class Observations {
   private static final Map<net.minecraft.server.level.ServerLevel, List<Runnable>> lessons = new WeakHashMap<>();
   private static final Map<BoryaEntity, Long> nextLesson = new WeakHashMap<>();
   private static final Map<BoryaEntity, Conversation> cats = new WeakHashMap<>();
   private static final Map<BoryaEntity, Long> nextRemark = new WeakHashMap<>();
   private static final Map<BoryaEntity, String> lastRemark = new WeakHashMap<>();
   private record Conversation(UUID player, long end, int stage) {}

   public static void register() {
      net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_LEVEL_TICK.register(world -> {
         var actions = lessons.remove(world);
         if (actions != null) actions.forEach(Runnable::run);
      });
      PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
         if (world instanceof net.minecraft.server.level.ServerLevel server && state.getBlock() instanceof net.minecraft.world.level.block.CropBlock crop && crop.isMaxAge(state))
            observe(server, player, pos, "Кажется, понял, как тут собирают урожай.");
      });
      UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
         if (world instanceof net.minecraft.server.level.ServerLevel server && player.getItemInHand(hand).is(net.minecraft.tags.ItemTags.HOES)) {
            var pos = hit.getBlockPos();
            if (!(server.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.FarmlandBlock)) {
               afterAction(server, () -> {
                  if (server.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.FarmlandBlock)
                     observe(server, player, pos, "Земля, мотыга, грядка. Запомнил.");
               });
            }
         }
         if (world instanceof net.minecraft.server.level.ServerLevel server && player.getItemInHand(hand).getItem() instanceof net.minecraft.world.item.BlockItem item
               && item.getBlock() instanceof net.minecraft.world.level.block.CropBlock) {
            var pos = hit.getBlockPos().relative(hit.getDirection());
            if (server.getBlockState(pos).isAir()) {
               afterAction(server, () -> {
                  if (server.getBlockState(pos).is(item.getBlock()))
                     observe(server, player, pos, "А семена надо сажать вот так.");
               });
            }
         }
         return net.minecraft.world.InteractionResult.PASS;
      });
      UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
         if (world instanceof net.minecraft.server.level.ServerLevel server && entity instanceof net.minecraft.world.entity.animal.Animal animal
               && !animal.isPassenger() && !animal.isInLove() && animal.isFood(player.getItemInHand(hand))) {
            afterAction(server, () -> {
               if (animal.isInLove()) observe(server, player, animal.blockPosition(), "Так вот чем их кормят.");
            });
         }
         return net.minecraft.world.InteractionResult.PASS;
      });
   }

   private static void afterAction(net.minecraft.server.level.ServerLevel world, Runnable action) {
      var actions = lessons.computeIfAbsent(world, key -> new ArrayList<>());
      if (actions.size() < 512) actions.add(action);
   }

   private static void observe(net.minecraft.server.level.ServerLevel world, net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos pos, String words) {
      if (player.isSpectator() || player.level() != world) return;
      long now = world.getGameTime();
      for (var cat : world.getEntitiesOfClass(BoryaEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(8),
         b -> b.isAlive() && !b.вОбмороке() && !b.isSleeping())) {
         if (!cat.allowsCompanionUse(player)) continue;
         if (nextLesson.getOrDefault(cat, Long.MIN_VALUE) > now ||
             !net.donila.friend.box.Box.visible(world, cat.getEyePosition(), pos)) continue;
         nextLesson.put(cat, now + 100);
         try (var progress = net.donila.friend.skills.WorldSkills.forCat(cat)) {
            BoryaProgress.опыт(world, 200);
         }
         Gaze.глазами(cat, net.minecraft.world.phys.Vec3.atCenterOf(pos));
         if (!cat.bubble().говорит()) cat.bubble().сказать(words);
         return;
      }
   }

   private static final Map<BoryaEntity, net.minecraft.core.BlockPos> eerieMusic = new WeakHashMap<>();

   public static boolean dancing(BoryaEntity cat) { return danceStyle(cat) != DanceStyle.NONE; }

   public static DanceStyle danceStyle(BoryaEntity cat) {
      if (cat.isSleeping() || cat.вОбмороке() || cat.погиб() || cat.getVehicle() != null || net.donila.friend.talk.ConversationFocus.active(cat)) return DanceStyle.NONE;
      var world = cat.level();
      var center = cat.blockPosition();
      net.minecraft.core.BlockPos eerie = null;
      DanceStyle style = DanceStyle.NONE;
      double nearest = Double.MAX_VALUE;
      for (var pos : net.minecraft.core.BlockPos.betweenClosed(center.offset(-4,-2,-4), center.offset(4,2,4))) {
         if (world.isLoaded(pos) && world.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.JUKEBOX)
            && world.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.JukeboxBlockEntity box && box.getSongPlayer().isPlaying()) {
            var disc = box.getItem(0);
            String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(disc.getItem()).toString();
            double distance = pos.distSqr(center);
            if (distance >= nearest) continue;
            nearest = distance;
            style = DanceStyle.fromDisc(id);
            eerie = null;
            if (id.equals("minecraft:music_disc_11") || id.equals("minecraft:music_disc_13") || id.equals("minecraft:music_disc_5")) {
               eerie = pos.immutable();
            }
         }
      }
      if (eerie != null) {
         var last = eerieMusic.put(cat, eerie);
         if (!eerie.equals(last) && !cat.bubble().говорит()) {
            Gaze.глазами(cat, net.minecraft.world.phys.Vec3.atCenterOf(eerie));
            var lines = List.of("Это точно пластинка? Будто кто-то за стеной.", "Выключи это, пожалуйста. Мне не по себе.",
               "Мы одни здесь? Я слышал шаги.", "Если это музыка, то у меня к музыканту вопросы.");
            cat.bubble().сказать(lines.get(cat.getRandom().nextInt(lines.size())));
         }
         return style;
      }
      eerieMusic.remove(cat);
      return style;
   }

   public static void tick(BoryaEntity cat, net.minecraft.server.level.ServerLevel world) {
      if (cat.tickCount % 40 != 0 || cat.вОбмороке() || cat.isSleeping() || cat.bubble().говорит()) return;
      long now = world.getGameTime();
      var conversation = cats.get(cat);
      if (conversation != null && conversation.stage != 0 && conversation.end > now) return;
      var player = cat.companionOwner() == null ? world.getNearestPlayer(cat, 8) : world.getPlayerByUUID(cat.companionOwner());
      if (player == null || player.isSpectator() || !player.isAlive() || cat.distanceToSqr(player) > 64 || !cat.hasLineOfSight(player)) return;
      var black = world.getEntitiesOfClass(net.minecraft.world.entity.animal.feline.Cat.class, cat.getBoundingBox().inflate(6), c ->
         c.getVariant().is(net.minecraft.world.entity.animal.feline.CatVariants.ALL_BLACK) || c.getVariant().is(net.minecraft.world.entity.animal.feline.CatVariants.BLACK));
      if (!black.isEmpty() && (conversation == null || conversation.end <= now)) {
         cats.put(cat, new Conversation(player.getUUID(), now + 600, 1));
         Gaze.глазами(cat, black.getFirst().position());
         cat.bubble().сказать(cat.getRandom().nextInt(2) == 0 ?
            "О, он так на меня похож!" : "Ты такой же, как я... Только маленький.");
         return;
      }
      if (nextRemark.getOrDefault(cat, 0L) > now) return;
      boolean danger = player.isOnFire() || player.getHealth() <= 6;
      if (danger || cat.getRandom().nextInt(16) == 0) {
         var current = cat.tasks().current();
         var lines = remarks(current);
         if (!danger && current == null && world.isRainingAt(cat.blockPosition())) {
            lines = List.of("Дождь хорош для грядок. Для меня — спорно.", "У тебя зонтик есть? А для хвоста?",
               "Давай переждём под крышей. Я знаю, где сухо.", "Усы мокрые. Сегодня я официально недоволен.");
         }
         if (player.isOnFire()) {
            lines = List.of("Ты горишь! В воду, быстро!", "Сначала потушись. Остальное подождёт.", "Эй, на тебе огонь! Отойди от лавы!");
         } else if (player.getHealth() <= 6) {
            lines = List.of("Отступи и поешь. Сейчас самое время.", "У тебя сил почти не осталось. Давай в укрытие.",
               "Постой, отдышись. Я рядом.", "Мы можем вернуться за вещами. Сначала надо выбраться.");
         }
         if (!danger && cat.costume() && cat.relationship() >= 7 && !cat.злится() && cat.getRandom().nextInt(3) == 0) {
            lines = List.of("С тобой даже обычная прогулка как свидание.",
               "Если будешь так смотреть, я решу, что тебе нравится мой наряд.",
               "У тебя сегодня улыбка красивая. Вот я и сказал.",
               "Пойдём посмотрим на звёзды? Место я знаю.");
         }
         String previous = lastRemark.get(cat);
         var choices = lines.stream().filter(line -> !line.equals(previous)).toList();
         if (choices.isEmpty()) return;
         String line = choices.get(cat.getRandom().nextInt(choices.size()));
         lastRemark.put(cat, line);
         nextRemark.put(cat, now + (danger ? 400 : 1000 + cat.getRandom().nextInt(600)));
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

   public static void answers(net.minecraft.server.level.ServerPlayer player, BoryaEntity cat, List<WheelShow.Ответ> answers) {
      var talk = cats.get(cat);
      if (talk == null || talk.end <= player.level().getGameTime() || !talk.player.equals(player.getUUID())
          || cat.distanceToSqr(player) > 64) return;
      if (talk.stage == 1) answers.add(new WheelShow.Ответ("cat_son", "Это твой сын?", true, ""));
      if (talk.stage == 2) {
         answers.add(new WheelShow.Ответ("cat_why", "А в чём дело?", true, ""));
         answers.add(new WheelShow.Ответ("cat_joke", "Ладно, я пошутил", true, ""));
         answers.add(new WheelShow.Ответ("cat_twins", "Зато вы как близнецы", true, ""));
      }
   }

   public static boolean answer(net.minecraft.server.level.ServerPlayer player, BoryaEntity cat, String choice) {
      var talk = cats.get(cat);
      if (talk == null || !talk.player.equals(player.getUUID()) || talk.end <= player.level().getGameTime()) return false;
      if (talk.stage == 1 && !choice.equals("cat_son") || talk.stage == 2 && choice.equals("cat_son") || talk.stage == 0) return false;
      cat.bubble().сказать(switch (choice) {
         case "cat_son" -> "Не смешно...";
         case "cat_why" -> "Я его не рожал!";
         case "cat_joke" -> "Вот и я ему так скажу, если спросит.";
         default -> "Тогда пусть он сегодня вместо меня дрова рубит.";
      });
      cats.put(cat, new Conversation(player.getUUID(), player.level().getGameTime() +
         (choice.equals("cat_son") ? 600 : 3600), choice.equals("cat_son") ? 2 : 0));
      return true;
   }
}
