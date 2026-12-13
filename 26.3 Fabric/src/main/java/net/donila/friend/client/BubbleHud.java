package net.donila.friend.client;

import java.util.List;
import net.donila.friend.client.mixin.GuiTexts;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Speaks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;

@Environment(EnvType.CLIENT)
public final class BubbleHud {
   private static BubbleHud.Где где = BubbleHud.Где.НАД_ИНВЕНТАРЁМ;
   private static final double ДАЛЕКО = 24.0;
   private static final double МИМО = 40.0;
   private static final int НАД_НИЗОМ = 62;
   private static final int ШИРИНА = 220;
   private static final int БЕЛЫЙ = -1;
   private static final int ФОН = Integer.MIN_VALUE;
   private static double поднята;
   private static long поднятаВ;

   private static String lastChat = "";

   private BubbleHud() {
   }

   public static BubbleHud.Где где() {
      return где;
   }

   public static void где(BubbleHud.Где выбор) {
      где = выбор;
   }

   public static boolean надГоловой() {
      return где != BubbleHud.Где.НАД_ИНВЕНТАРЁМ;
   }

   /** The legacy story dialogue overlay is disabled; speech uses chat or the compact HUD. */
   public static boolean storyOwnsSpeech(net.minecraft.client.Minecraft client) { return false; }

   public static void draw(net.minecraft.client.gui.GuiGraphicsExtractor холст) {
      net.minecraft.client.Minecraft игра = net.minecraft.client.Minecraft.getInstance();
      if(QuestionDisplay.active())return;
      if (игра.player != null && игра.level != null) {
         net.minecraft.world.entity.Entity говорящий = найти(игра.player);
         if (говорящий == null) { lastChat = ""; }
         if (говорящий != null) {
            String текст = ((Speaks)говорящий).bubble().текст();
            if(!QuestionDisplay.prefs().rare())текст=net.donila.friend.talk.SpeechTone.filter(текст,false);
            if (BoryaOptions.chatSpeech()) {
               if (!текст.isBlank() && !текст.equals(lastChat)) {
                  игра.gui.hud.getChat().addClientSystemMessage(net.minecraft.network.chat.Component.literal("Боря: " + текст));
                  lastChat = текст;
               }
               return;
            }
            if (игра.gui.screen() != null) return;
            net.minecraft.client.gui.Font шрифт = игра.font;
            List<net.minecraft.util.FormattedCharSequence> строки = шрифт.split(net.minecraft.network.chat.Component.literal(текст), 220);
            if (!строки.isEmpty()) {
               int середина = холст.guiWidth() / 2;
               int низ = холст.guiHeight() - 62 - (int)Math.round(подъём(игра, холст.guiHeight(), 9));

               for (int i = строки.size() - 1; i >= 0; i--) {
                  net.minecraft.util.FormattedCharSequence строка = строки.get(i);
                  int ширина = шрифт.width(строка);
                  int x = середина - ширина / 2;
                  int y = низ - (строки.size() - 1 - i) * (9 + 2);
                  холст.fill(x - 3, y - 2, x + ширина + 3, y + 9, Integer.MIN_VALUE);
                  холст.text(шрифт, строка, x, y, -1, true);
               }
            }
         }
      }
   }

   private static double подъём(net.minecraft.client.Minecraft игра, int высота, int строка) {
      double нужно = 0.0;
      int верх = высота - 62 - 2;
      int низПлашки = высота - 62 + строка;
      GuiTexts гуи = (GuiTexts)игра.gui.hud;
      if (гуи.mcfriend$таймерИмени() > 0 && !гуи.mcfriend$предметИмени().isEmpty()) {
         int имя = высота - 59 + (игра.gameMode != null && !игра.gameMode.canHurtPlayer() ? 14 : 0);
         if (низПлашки > имя - 3 && верх < имя + строка + 2) {
            нужно = Math.max(нужно, (double)(низПлашки - (имя - 3)));
         }
      }

      if (гуи.mcfriend$таймерСтроки() > 0) {
         int строкаДействия = высота - 68 - 4;
         if (низПлашки - нужно > строкаДействия - 4 && верх - нужно < строкаДействия + строка + 2) {
            нужно = низПлашки - (строкаДействия - 4);
         }
      }

      long сейчас = net.minecraft.util.Util.getMillis();
      double шаг = Math.min(1.0, (сейчас - поднятаВ) / 1000.0);
      поднятаВ = сейчас;
      поднята = поднята + (нужно - поднята) * (1.0 - Math.exp(-шаг / 0.08));
      if (Math.abs(нужно - поднята) < 0.3) {
         поднята = нужно;
      }

      return поднята;
   }

   private static net.minecraft.world.entity.Entity найти(net.minecraft.world.entity.player.Player игрок) {
      net.minecraft.world.entity.Entity лучший = null;
      double ближе = 576.0;

      for (net.minecraft.world.entity.Entity рядом : игрок.level().getEntities(игрок, игрок.getBoundingBox().inflate(24.0))) {
         if (рядом instanceof Speaks говорит && рядом instanceof net.minecraft.world.entity.LivingEntity) {
            Bubble облако = говорит.bubble();
            String текст = облако.текст();
            if (текст != null && !текст.isEmpty() && (storyOwnsSpeech(net.minecraft.client.Minecraft.getInstance()) || где != BubbleHud.Где.НАД_ГОЛОВОЙ || !смотрит(игрок, рядом))) {
               double даль = игрок.distanceToSqr(рядом);
               if (даль < ближе) {
                  ближе = даль;
                  лучший = рядом;
               }
            }
         }
      }

      return лучший;
   }

   private static boolean смотрит(net.minecraft.world.entity.player.Player игрок, net.minecraft.world.entity.Entity кто) {
      net.minecraft.world.phys.Vec3 куда = игрок.getViewVector(1.0F).normalize();
      net.minecraft.world.phys.Vec3 туда = кто.getEyePosition().subtract(игрок.getEyePosition());
      double длина = туда.length();
      if (длина < 1.0E-4) {
         return true;
      } else {
         double косинус = куда.dot(туда.scale(1.0 / длина));
         double угол = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, косинус))));
         return угол > 40.0 ? false : игрок.hasLineOfSight(кто);
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum Где {
      НАД_ГОЛОВОЙ,
      НАД_ИНВЕНТАРЁМ,
      И_ТАМ_И_ТАМ;
   }
}
