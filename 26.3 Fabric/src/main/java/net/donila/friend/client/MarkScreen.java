package net.donila.friend.client;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Отметка;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.client.gui.components.MultiLineEditBox;

@Environment(EnvType.CLIENT)
public final class MarkScreen extends net.minecraft.client.gui.screens.Screen {
   private static final int ШИРИНА = 360;
   private static final int ВЫСОТА = 80;
   private final int номер;
   private net.minecraft.client.gui.components.MultiLineEditBox поле;
   private String набрано = "";

   private MarkScreen(int номер) {
      super(net.minecraft.network.chat.Component.translatable("mcfriend.mark.title"));
      this.номер = номер;
   }

   public static void открыть(net.minecraft.client.Minecraft игра) {
      int номер = Отметка.следующая();
      McFriend.LOGGER.info("ОТМЕТКА {} | ==== нажал клавишу, {} ====", номер, игра.getLaunchedVersion());
      net.minecraft.client.server.IntegratedServer сервер = игра.getSingleplayerServer();
      if (сервер != null) {
         сервер.execute(() -> Отметка.снимок(сервер, номер));
      }

      игра.gui.setScreen(new MarkScreen(номер));
   }

   protected void init() {
      if (this.поле != null) {
         this.набрано = this.поле.getValue();
      }

      int ширина = Math.min(360, this.width - 40);
      int слева = (this.width - ширина) / 2;
      int сверху = this.height / 2 - 40;
      this.поле = net.minecraft.client.gui.components.MultiLineEditBox.builder().setX(слева).setY(сверху)
         .setPlaceholder(net.minecraft.network.chat.Component.empty()).build(this.font, ширина, 80, this.title);
      this.поле.setCharacterLimit(2000);
      this.поле.setValue(this.набрано);
      this.addRenderableWidget(this.поле);
      this.setInitialFocus(this.поле);
      this.addRenderableWidget(
         net.minecraft.client.gui.components.Button.builder(net.minecraft.network.chat.Component.translatable("mcfriend.mark.save"), кнопка -> this.onClose())
            .bounds(this.width / 2 - 60, сверху + 80 + 8, 120, 20)
            .build()
      );
   }

   public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
      int клавиша = event.key();
      int код = event.keycode();
      int моды = event.modifiers();

      if ((клавиша == com.mojang.blaze3d.platform.InputConstants.KEY_RETURN || клавиша == com.mojang.blaze3d.platform.InputConstants.KEY_NUMPADENTER) && !event.hasShiftDown()) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(event);
      }
   }

   public void onClose() {
      Отметка.текст(this.номер, this.поле.getValue());
      if (this.minecraft != null && this.minecraft.player != null) {
         this.minecraft.player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("mcfriend.mark.saved", new Object[]{this.номер}));
      }

      super.onClose();
   }

   public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor холст, int x, int y, float доля) {
      super.extractRenderState(холст, x, y, доля);
      int сверху = this.поле.getY();
      List<net.minecraft.util.FormattedCharSequence> строки = this.font.split(net.minecraft.network.chat.Component.translatable("mcfriend.mark.hint"), Math.min(360, this.width - 40));
      int где = сверху - 8 - строки.size() * (9 + 1);
      холст.centeredText(this.font, this.title, this.width / 2, где - 9 - 6, 16777215);

      for (net.minecraft.util.FormattedCharSequence строка : строки) {
         холст.centeredText(this.font, строка, this.width / 2, где, 12632256);
         где += 9 + 1;
      }
   }
}
