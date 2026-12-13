package net.donila.friend.talk;

import java.util.regex.Pattern;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;

/** Resolves destinations from the player's message and view on the server. */
final class ChatMovement {
   private static final String PREFIX = "(?iu)^\\s*(?:(?:боря|борь|боречка|borya)[,!: ]+)?"
      + "(?:пожалуйста[, ]+)?(?:иди|пойди|сходи|подойди|отправляйся|можешь (?:пойти|сходить))"
      + "(?:\\s*,\\s*пожалуйста,?)?\\s+";
   private static final String END = "(?:[, ]+пожалуйста)?[.!?]*\\s*$";
   private static final Pattern LOOK = Pattern.compile(PREFIX
      + "(?:туда|вон туда|к блоку,? на который я смотрю|куда я смотрю)" + END);
   private static final String COORD = "(-?[0-9]{1,8})";
   private static final String SEP = "(?:\\s*[,;]\\s*|\\s+)";
   private static final Pattern POSITION = Pattern.compile(PREFIX + "(?:(?:к|на)\\s+)?(?:координат(?:ам|ы)\\s+)?"
      + COORD + SEP + COORD + SEP + COORD + END);
   private static final Pattern STOP = Pattern.compile("(?iu)^\\s*(?:(?:боря|борь|боречка|borya)[,!: ]+)?"
      + "(?:пожалуйста[, ]+)?(?:остановись|стой|отмени маршрут)" + END);
   private static final double MAX_DISTANCE = 64;

   private ChatMovement() {}

   static boolean matches(String text) {
      return LOOK.matcher(text).matches() || POSITION.matcher(text).matches() || STOP.matcher(text).matches();
   }

   static String execute(net.minecraft.server.level.ServerPlayer player, BoryaEntity cat, String text) {
      if (cat.companionOwner() != null && !cat.isCompanionOwner(player)) return "Я принимаю эту просьбу от своего друга.";
      if (STOP.matcher(text).matches()) {
         if (!cat.ordered() || !cat.orderedBy(player)) return "У меня сейчас нет маршрута по твоей просьбе.";
         cat.stop();
         return "Остановился.";
      }
      if (cat.злится()) return "Дай мне немного остыть. Пока никуда не хочу.";
      if (cat.вОбмороке() || cat.погиб() || cat.isSleeping()) return "Мне сейчас надо отдохнуть.";
      if (cat.getVehicle() != null) return "Я сейчас в транспорте. Сначала надо выйти.";

      net.minecraft.core.BlockPos destination;
      var position = POSITION.matcher(text);
      if (position.matches()) {
         destination = new net.minecraft.core.BlockPos(Integer.parseInt(position.group(1)), Integer.parseInt(position.group(2)),
            Integer.parseInt(position.group(3)));
      } else if (LOOK.matcher(text).matches()
            && player.pick(MAX_DISTANCE, 1f, false) instanceof net.minecraft.world.phys.BlockHitResult hit
            && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
         destination = hit.getBlockPos().relative(hit.getDirection());
      } else {
         return "Покажи на блок или напиши три координаты, куда идти.";
      }

      var world = player.level();
      if (cat.level() != world || destination.distToCenterSqr(cat.position()) > MAX_DISTANCE * MAX_DISTANCE
            || world.isOutsideBuildHeight(destination)
            || !world.hasChunk(destination.getX() >> 4, destination.getZ() >> 4)) {
         return "Туда сейчас далеко идти. Подойдём поближе?";
      }
      if (cat.ordered()) return "Я уже иду по твоей просьбе. Скажи, если надо остановиться.";
      int trip = cat.trip();
      if (cat.sendTo(destination, player)) return "Вижу, куда идти. Уже пошёл!";
      if (cat.trip() != trip) {
         cat.stop();
         return "Не нашёл дорогу. Покажи другое место?";
      }
      return "Сил пока маловато. Дай передохнуть.";
   }
}
