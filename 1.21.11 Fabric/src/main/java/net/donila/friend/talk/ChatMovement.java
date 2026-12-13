package net.donila.friend.talk;

import java.util.regex.Pattern;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_3222;
import net.minecraft.class_3965;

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

   static String execute(class_3222 player, BoryaEntity cat, String text) {
      if (cat.companionOwner() != null && !cat.isCompanionOwner(player)) return "Я принимаю эту просьбу от своего друга.";
      if (STOP.matcher(text).matches()) {
         if (!cat.ordered() || !cat.orderedBy(player)) return "У меня сейчас нет маршрута по твоей просьбе.";
         cat.stop();
         return "Остановился.";
      }
      if (cat.злится()) return "Дай мне немного остыть. Пока никуда не хочу.";
      if (cat.вОбмороке() || cat.погиб() || cat.method_6113()) return "Мне сейчас надо отдохнуть.";
      if (cat.method_5854() != null) return "Я сейчас в транспорте. Сначала надо выйти.";

      class_2338 destination;
      var position = POSITION.matcher(text);
      if (position.matches()) {
         destination = new class_2338(Integer.parseInt(position.group(1)), Integer.parseInt(position.group(2)),
            Integer.parseInt(position.group(3)));
      } else if (LOOK.matcher(text).matches()
            && player.method_5745(MAX_DISTANCE, 1f, false) instanceof class_3965 hit
            && hit.method_17783() == class_239.class_240.field_1332) {
         destination = hit.method_17777().method_10093(hit.method_17780());
      } else {
         return "Покажи на блок или напиши три координаты, куда идти.";
      }

      var world = player.method_51469();
      if (cat.method_73183() != world || destination.method_19770(cat.method_73189()) > MAX_DISTANCE * MAX_DISTANCE
            || world.method_31606(destination)
            || !world.method_8393(destination.method_10263() >> 4, destination.method_10260() >> 4)) {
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
