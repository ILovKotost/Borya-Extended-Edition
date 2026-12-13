package net.donila.friend.client;

import net.donila.friend.entity.BoryaBag;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1661;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_465;

@Environment(EnvType.CLIENT)
public final class BoryaBagScreen extends class_465<BoryaBag> {
   private static final class_2960 СУНДУК = class_2960.method_60656("textures/gui/container/generic_54.png");
   private static final String ПОДПИСЬ = "в руке";
   private static final String БРОНЯ = "броня";
   private static final int ВЛЕВО = 12;
   private static final int ВВЕРХ = 18;
   private static final int ВПРАВО = 28;
   private static final int ВНИЗ = 107;

   public BoryaBagScreen(BoryaBag menu, class_1661 твой, class_2561 title) {
      super(menu, твой, title);
      this.field_2779 = 222;
      this.field_25270 = this.field_2779 - 94;
   }

   public void method_25394(class_332 g, int mouseX, int mouseY, float partialTick) {
      super.method_25394(g, mouseX, mouseY, partialTick);
      this.method_2380(g, mouseX, mouseY);
   }

   protected void method_2389(class_332 g, float partialTick, int mouseX, int mouseY) {
      int x = (this.field_22789 - this.field_2792) / 2;
      int y = (this.field_22790 - this.field_2779) / 2;
      int рядов = 6;
      g.method_25302(net.minecraft.class_10799.field_56883, СУНДУК, x, y, 0, 0, this.field_2792, рядов * 18 + 17, this.field_2792, рядов * 18 + 17, 256, 256);
      g.method_25302(net.minecraft.class_10799.field_56883, СУНДУК, x, y + рядов * 18 + 17, 0, 126, this.field_2792, 96, this.field_2792, 96, 256, 256);
      g.method_25294(x + 7 + 144, y + 17 + 54, x + 7 + 162, y + 17 + 72, -3750202);
      if (!((BoryaBag)this.field_2797).расширен()) {
         g.method_25294(x + 7, y + 107, x + 169, y + 125, -3750202);
         g.method_51433(this.field_22793, "Навык «Мешок» даёт 9 ячеек", x + 11, y + 112, -12566464, false);
      }
      int sx = x + -30;
      int sy = y + 18;
      int л = sx - 12;
      int в = sy - 18;
      int п = sx + 28;
      int н = sy + 107;
      g.method_25294(л, в, п, н, -16777216);
      g.method_25294(л + 1, в + 1, п - 1, н - 1, -3750202);
      g.method_25294(л + 1, в + 1, п - 2, в + 2, -1);
      g.method_25294(л + 1, в + 1, л + 2, н - 2, -1);
      g.method_25294(л + 2, н - 2, п - 1, н - 1, -11184811);
      g.method_25294(п - 2, в + 2, п - 1, н - 1, -11184811);
      g.method_25302(net.minecraft.class_10799.field_56883, СУНДУК, sx - 1, sy - 1, 7, 17, 18, 18, 18, 18, 256, 256);

      for (int i = 0; i < 4; i++) {
         g.method_25302(net.minecraft.class_10799.field_56883, СУНДУК, sx - 1, y + 48 + i * 18 - 1, 7, 17, 18, 18, 18, 18, 256, 256);
      }
   }

   protected void method_2388(class_332 g, int mouseX, int mouseY) {
      super.method_2388(g, mouseX, mouseY);
      int ширина = this.field_22793.method_1727("в руке");
      g.method_51433(this.field_22793, "в руке", -22 - ширина / 2, 7, -12566464, false);
      ширина = this.field_22793.method_1727("броня");
      g.method_51433(this.field_22793, "броня", -22 - ширина / 2, 38, -12566464, false);
   }

   protected boolean method_2381(double mouseX, double mouseY, int guiLeft, int guiTop) {
      int sx = guiLeft + -30;
      int sy = guiTop + 18;
      boolean наПлашке = mouseX >= sx - 12 && mouseX < sx + 28 && mouseY >= sy - 18 && mouseY < sy + 107;
      return !наПлашке && super.method_2381(mouseX, mouseY, guiLeft, guiTop);
   }
}
