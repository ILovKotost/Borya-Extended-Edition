package net.donila.friend.client;

import java.util.List;
import net.donila.friend.client.mixin.GuiTexts;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Speaks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_156;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5481;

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
   public static boolean storyOwnsSpeech(class_310 client) { return false; }

   public static void draw(class_332 холст) {
      class_310 игра = class_310.method_1551();
      if(QuestionDisplay.active())return;
      if (игра.field_1724 != null && игра.field_1687 != null && !игра.field_1690.field_1842) {
         class_1297 говорящий = найти(игра.field_1724);
         if (говорящий == null) { lastChat = ""; }
         if (говорящий != null) {
            String текст = ((Speaks)говорящий).bubble().текст();
            if(!QuestionDisplay.prefs().rare())текст=net.donila.friend.talk.SpeechTone.filter(текст,false);
            if (BoryaOptions.chatSpeech()) {
               if (!текст.isBlank() && !текст.equals(lastChat)) {
                  игра.field_1705.method_1743().method_1812(class_2561.method_43470("Боря: " + текст));
                  lastChat = текст;
               }
               return;
            }
            if (игра.field_1755 != null) return;
            class_327 шрифт = игра.field_1772;
            List<class_5481> строки = шрифт.method_1728(class_2561.method_43470(текст), 220);
            if (!строки.isEmpty()) {
               int середина = холст.method_51421() / 2;
               int низ = холст.method_51443() - 62 - (int)Math.round(подъём(игра, холст.method_51443(), 9));

               for (int i = строки.size() - 1; i >= 0; i--) {
                  class_5481 строка = строки.get(i);
                  int ширина = шрифт.method_30880(строка);
                  int x = середина - ширина / 2;
                  int y = низ - (строки.size() - 1 - i) * (9 + 2);
                  холст.method_25294(x - 3, y - 2, x + ширина + 3, y + 9, Integer.MIN_VALUE);
                  холст.method_51430(шрифт, строка, x, y, -1, true);
               }
            }
         }
      }
   }

   private static double подъём(class_310 игра, int высота, int строка) {
      double нужно = 0.0;
      int верх = высота - 62 - 2;
      int низПлашки = высота - 62 + строка;
      GuiTexts гуи = (GuiTexts)игра.field_1705;
      if (гуи.mcfriend$таймерИмени() > 0 && !гуи.mcfriend$предметИмени().method_7960()) {
         int имя = высота - 59 + (игра.field_1761 != null && !игра.field_1761.method_2908() ? 14 : 0);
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

      long сейчас = class_156.method_658();
      double шаг = Math.min(1.0, (сейчас - поднятаВ) / 1000.0);
      поднятаВ = сейчас;
      поднята = поднята + (нужно - поднята) * (1.0 - Math.exp(-шаг / 0.08));
      if (Math.abs(нужно - поднята) < 0.3) {
         поднята = нужно;
      }

      return поднята;
   }

   private static class_1297 найти(class_1657 игрок) {
      class_1297 лучший = null;
      double ближе = 576.0;

      for (class_1297 рядом : игрок.method_73183().method_8335(игрок, игрок.method_5829().method_1014(24.0))) {
         if (рядом instanceof Speaks говорит && рядом instanceof class_1309) {
            Bubble облако = говорит.bubble();
            String текст = облако.текст();
            if (текст != null && !текст.isEmpty() && (storyOwnsSpeech(class_310.method_1551()) || где != BubbleHud.Где.НАД_ГОЛОВОЙ || !смотрит(игрок, рядом))) {
               double даль = игрок.method_5858(рядом);
               if (даль < ближе) {
                  ближе = даль;
                  лучший = рядом;
               }
            }
         }
      }

      return лучший;
   }

   private static boolean смотрит(class_1657 игрок, class_1297 кто) {
      class_243 куда = игрок.method_5828(1.0F).method_1029();
      class_243 туда = кто.method_33571().method_1020(игрок.method_33571());
      double длина = туда.method_1033();
      if (длина < 1.0E-4) {
         return true;
      } else {
         double косинус = куда.method_1026(туда.method_1021(1.0 / длина));
         double угол = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, косинус))));
         return угол > 40.0 ? false : игрок.method_6057(кто);
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum Где {
      НАД_ГОЛОВОЙ,
      НАД_ИНВЕНТАРЁМ,
      И_ТАМ_И_ТАМ;
   }
}
