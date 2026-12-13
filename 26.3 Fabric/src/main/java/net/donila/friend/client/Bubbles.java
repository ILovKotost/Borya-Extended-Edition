package net.donila.friend.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Sounds;
import net.donila.friend.talk.Speaks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.client.gui.Font.DisplayMode;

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

   record Display(float height, List<net.minecraft.util.FormattedCharSequence> lines) {}

   static Display capture(net.minecraft.world.entity.Entity who) {
      net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
      int id = who.getId();
      String privateReply = QuestionDisplay.head(id);
      boolean showHud = BubbleHud.storyOwnsSpeech(client) && client.player != null
         && who.distanceToSqr(client.player) < ДАЛЕКО * ДАЛЕКО;
      if (privateReply == null && (QuestionDisplay.owns(id) || showHud)) return null;
      if (!(who instanceof Speaks speaker) || who.isInvisible()
          || client.getEntityRenderDispatcher().distanceToSqr(who) > ДАЛЕКО * ДАЛЕКО) return null;

      String text = privateReply == null ? speaker.bubble().текст() : privateReply;
      if (!QuestionDisplay.prefs().rare()) text = net.donila.friend.talk.SpeechTone.filter(text, false);
      if (text == null || text.isEmpty()) return null;
      net.minecraft.client.gui.Font font = client.font;
      var message = QuestionDisplay.headWaiting(id) ? QuestionDisplay.thinkingText("") : net.minecraft.network.chat.Component.literal(text);
      List<net.minecraft.util.FormattedCharSequence> lines = font.split(message, ШИРИНА);
      if (lines.isEmpty()) return null;
      int from = 0;
      if (privateReply != null) {
         int total = font.split(net.minecraft.network.chat.Component.literal(QuestionDisplay.completeHead()), ШИРИНА).size();
         int pages = Math.max(1, (total + СТРОК - 1) / СТРОК);
         from = Math.min(lines.size() - 1, QuestionDisplay.headPage(pages) * СТРОК);
      }
      return new Display(who.getBbHeight() + ВЫШЕ, List.copyOf(lines.subList(from, Math.min(lines.size(), from + СТРОК))));
   }

   static void draw(Display bubble, com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.SubmitNodeCollector queue, net.minecraft.client.renderer.state.level.CameraRenderState camera) {
      net.minecraft.client.gui.Font font = net.minecraft.client.Minecraft.getInstance().font;
      pose.pushPose();
      try {
         pose.translate(0.0F, bubble.height(), 0.0F);
         pose.rotate(camera.orientation);
         pose.scale(0.025F, -0.025F, 0.025F);
         int height = bubble.lines().size() * 9;
         for (int i = 0; i < bubble.lines().size(); i++) {
            net.minecraft.util.FormattedCharSequence line = bubble.lines().get(i);
            float left = -font.width(line) / 2.0F;
            float top = i * 9 - height;
            queue.submitText(pose, left, top, line, false, net.minecraft.client.gui.Font.DisplayMode.NORMAL, ЯРКО, 0, ФОН, 0);
            queue.submitText(pose, left, top, line, true, net.minecraft.client.gui.Font.DisplayMode.NORMAL, ЯРКО, БЕЛЫЙ, 0, 0);
         }
      } finally {
         pose.popPose();
      }
   }

   public static void слушать(net.minecraft.client.Minecraft игра) {
      if (игра.player != null && игра.level != null) {
         for (net.minecraft.world.entity.Entity рядом : игра.level.entitiesForRendering()) {
            if (рядом instanceof Speaks говорит && !(рядом.distanceToSqr(игра.player) > 1024.0)) {
               Bubble облако = говорит.bubble();
               int номер = облако.номер();
               Integer было = СКАЗАННОЕ.put(рядом.getId(), номер);
               if (было != null && было != номер && (!облако.текст().isEmpty() || "мурчит".equals(облако.настроение()))) {
                  Sounds.мяу(рядом, облако.настроение());
               }
            }
         }
      }
   }
}
