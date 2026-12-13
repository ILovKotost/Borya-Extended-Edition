package net.donila.friend.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Sounds;
import net.donila.friend.talk.Speaks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_4587;
import net.minecraft.class_5481;
import net.minecraft.class_327.class_6415;

@Environment(EnvType.CLIENT)
public final class Bubbles {
   private static final float ВЫШЕ = 0.5F;
   private static final double ДАЛЕКО = 24.0;
   private static final double СЛЫШНО = 32.0;
   private static final int ШИРИНА = 140;
   private static final int СТРОК = 3;
   private static final int ФОН = Integer.MIN_VALUE;
   private static final int БЕЛЫЙ = -1;
   private static final int ПУСТО = 0;
   private static final int ЯРКО = 15728880;
   private static final Map<Integer, Integer> СКАЗАННОЕ = new HashMap<>();

   private Bubbles() {
   }

   record Display(float height, List<class_5481> lines) {}

   static Display capture(class_1297 who) {
      class_310 client = class_310.method_1551();
      int id = who.method_5628();
      String privateReply = QuestionDisplay.head(id);
      boolean showHud = BubbleHud.storyOwnsSpeech(client) && client.field_1724 != null
         && who.method_5858(client.field_1724) < ДАЛЕКО * ДАЛЕКО;
      if (privateReply == null && (QuestionDisplay.owns(id) || showHud)) return null;
      if (!(who instanceof Speaks speaker) || who.method_5767()
          || client.method_1561().method_23168(who) > ДАЛЕКО * ДАЛЕКО) return null;

      String text = privateReply == null ? speaker.bubble().текст() : privateReply;
      if (!QuestionDisplay.prefs().rare()) text = net.donila.friend.talk.SpeechTone.filter(text, false);
      if (text == null || text.isEmpty()) return null;
      class_327 font = client.field_1772;
      var message = QuestionDisplay.headWaiting(id) ? QuestionDisplay.thinkingText("") : class_2561.method_43470(text);
      List<class_5481> lines = font.method_1728(message, ШИРИНА);
      if (lines.isEmpty()) return null;
      int from = 0;
      if (privateReply != null) {
         int total = font.method_1728(class_2561.method_43470(QuestionDisplay.completeHead()), ШИРИНА).size();
         int pages = Math.max(1, (total + СТРОК - 1) / СТРОК);
         from = Math.min(lines.size() - 1, QuestionDisplay.headPage(pages) * СТРОК);
      }
      return new Display(who.method_17682() + ВЫШЕ, List.copyOf(lines.subList(from, Math.min(lines.size(), from + СТРОК))));
   }

   static void draw(Display bubble, class_4587 pose, net.minecraft.class_11659 queue, net.minecraft.class_12075 camera) {
      class_327 font = class_310.method_1551().field_1772;
      pose.method_22903();
      try {
         pose.method_46416(0.0F, bubble.height(), 0.0F);
         pose.method_22907(camera.field_63081);
         pose.method_22905(0.025F, -0.025F, 0.025F);
         int height = bubble.lines().size() * 9;
         for (int i = 0; i < bubble.lines().size(); i++) {
            class_5481 line = bubble.lines().get(i);
            float left = -font.method_30880(line) / 2.0F;
            float top = i * 9 - height;
            queue.method_73478(pose, left, top, line, false, class_6415.field_33993, ЯРКО, 0, ФОН, 0);
            queue.method_73478(pose, left, top, line, true, class_6415.field_33993, ЯРКО, БЕЛЫЙ, 0, 0);
         }
      } finally {
         pose.method_22909();
      }
   }

   public static void слушать(class_310 игра) {
      if (игра.field_1724 != null && игра.field_1687 != null) {
         for (class_1297 рядом : игра.field_1687.method_18112()) {
            if (рядом instanceof Speaks говорит && !(рядом.method_5858(игра.field_1724) > 1024.0)) {
               Bubble облако = говорит.bubble();
               int номер = облако.номер();
               Integer было = СКАЗАННОЕ.put(рядом.method_5628(), номер);
               if (было != null && было != номер && (!облако.текст().isEmpty() || "мурчит".equals(облако.настроение()))) {
                  Sounds.мяу(рядом, облако.настроение());
               }
            }
         }
      }
   }
}
