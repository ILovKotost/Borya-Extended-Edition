package net.donila.friend.client;

import net.donila.friend.entity.BoryaBag;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

@Environment(EnvType.CLIENT)
public final class BoryaBagScreen extends net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<BoryaBag> {
   private static final net.minecraft.resources.Identifier СУНДУК = net.minecraft.resources.Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
   private static final String ПОДПИСЬ = "в руке";
   private static final String БРОНЯ = "броня";
   private static final int ВЛЕВО = 12;
   private static final int ВВЕРХ = 18;
   private static final int ВПРАВО = 28;
   private static final int ВНИЗ = 107;

   public BoryaBagScreen(BoryaBag menu, net.minecraft.world.entity.player.Inventory твой, net.minecraft.network.chat.Component title) {
      super(menu, твой, title, 176, 222);
      this.inventoryLabelY = this.imageHeight - 94;
   }

   public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
      super.extractRenderState(g, mouseX, mouseY, partialTick);
      this.extractTooltip(g, mouseX, mouseY);
   }

   public void extractBackground(net.minecraft.client.gui.GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
      int x = (this.width - this.imageWidth) / 2;
      int y = (this.height - this.imageHeight) / 2;
      int рядов = 6;
      g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, СУНДУК, x, y, 0, 0, this.imageWidth, рядов * 18 + 17, this.imageWidth, рядов * 18 + 17, 256, 256);
      g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, СУНДУК, x, y + рядов * 18 + 17, 0, 126, this.imageWidth, 96, this.imageWidth, 96, 256, 256);
      g.fill(x + 7 + 144, y + 17 + 54, x + 7 + 162, y + 17 + 72, -3750202);
      if (!((BoryaBag)this.menu).расширен()) {
         g.fill(x + 7, y + 107, x + 169, y + 125, -3750202);
         g.text(this.font, "Навык «Мешок» даёт 9 ячеек", x + 11, y + 112, -12566464, false);
      }
      int sx = x + -30;
      int sy = y + 18;
      int л = sx - 12;
      int в = sy - 18;
      int п = sx + 28;
      int н = sy + 107;
      g.fill(л, в, п, н, -16777216);
      g.fill(л + 1, в + 1, п - 1, н - 1, -3750202);
      g.fill(л + 1, в + 1, п - 2, в + 2, -1);
      g.fill(л + 1, в + 1, л + 2, н - 2, -1);
      g.fill(л + 2, н - 2, п - 1, н - 1, -11184811);
      g.fill(п - 2, в + 2, п - 1, н - 1, -11184811);
      g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, СУНДУК, sx - 1, sy - 1, 7, 17, 18, 18, 18, 18, 256, 256);

      for (int i = 0; i < 4; i++) {
         g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, СУНДУК, sx - 1, y + 48 + i * 18 - 1, 7, 17, 18, 18, 18, 18, 256, 256);
      }
   }

   protected void extractLabels(net.minecraft.client.gui.GuiGraphicsExtractor g, int mouseX, int mouseY) {
      super.extractLabels(g, mouseX, mouseY);
      int ширина = this.font.width("в руке");
      g.text(this.font, "в руке", -22 - ширина / 2, 7, -12566464, false);
      ширина = this.font.width("броня");
      g.text(this.font, "броня", -22 - ширина / 2, 38, -12566464, false);
   }

   protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop) {
      int sx = guiLeft + -30;
      int sy = guiTop + 18;
      boolean наПлашке = mouseX >= sx - 12 && mouseX < sx + 28 && mouseY >= sy - 18 && mouseY < sy + 107;
      return !наПлашке && super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop);
   }
}
