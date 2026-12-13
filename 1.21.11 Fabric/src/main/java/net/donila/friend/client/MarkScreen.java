package net.donila.friend.client;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Отметка;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1132;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5481;
import net.minecraft.class_7529;

@Environment(EnvType.CLIENT)
public final class MarkScreen extends class_437 {
   private static final int ШИРИНА = 360;
   private static final int ВЫСОТА = 80;
   private final int номер;
   private class_7529 поле;
   private String набрано = "";

   private MarkScreen(int номер) {
      super(class_2561.method_43471("mcfriend.mark.title"));
      this.номер = номер;
   }

   public static void открыть(class_310 игра) {
      int номер = Отметка.следующая();
      McFriend.LOGGER.info("ОТМЕТКА {} | ==== нажал клавишу, {} ====", номер, игра.method_1515());
      class_1132 сервер = игра.method_1576();
      if (сервер != null) {
         сервер.execute(() -> Отметка.снимок(сервер, номер));
      }

      игра.method_1507(new MarkScreen(номер));
   }

   protected void method_25426() {
      if (this.поле != null) {
         this.набрано = this.поле.method_44405();
      }

      int ширина = Math.min(360, this.field_22789 - 40);
      int слева = (this.field_22789 - ширина) / 2;
      int сверху = this.field_22790 / 2 - 40;
      this.поле = class_7529.method_71507().method_71508(слева).method_71512(сверху)
         .method_71510(class_2561.method_43473()).method_71509(this.field_22793, ширина, 80, this.field_22785);
      this.поле.method_44402(2000);
      this.поле.method_44400(this.набрано);
      this.method_37063(this.поле);
      this.method_48265(this.поле);
      this.method_37063(
         class_4185.method_46430(class_2561.method_43471("mcfriend.mark.save"), кнопка -> this.method_25419())
            .method_46434(this.field_22789 / 2 - 60, сверху + 80 + 8, 120, 20)
            .method_46431()
      );
   }

   public boolean method_25404(net.minecraft.class_11908 event) {
      int клавиша = event.comp_4795();
      int код = event.comp_4796();
      int моды = event.comp_4797();

      if ((клавиша == 257 || клавиша == 335) && !event.method_74239()) {
         this.method_25419();
         return true;
      } else {
         return super.method_25404(event);
      }
   }

   public void method_25419() {
      Отметка.текст(this.номер, this.поле.method_44405());
      if (this.field_22787 != null && this.field_22787.field_1724 != null) {
         this.field_22787.field_1724.method_7353(class_2561.method_43469("mcfriend.mark.saved", new Object[]{this.номер}), false);
      }

      super.method_25419();
   }

   public void method_25394(class_332 холст, int x, int y, float доля) {
      super.method_25394(холст, x, y, доля);
      int сверху = this.поле.method_46427();
      List<class_5481> строки = this.field_22793.method_1728(class_2561.method_43471("mcfriend.mark.hint"), Math.min(360, this.field_22789 - 40));
      int где = сверху - 8 - строки.size() * (9 + 1);
      холст.method_27534(this.field_22793, this.field_22785, this.field_22789 / 2, где - 9 - 6, 16777215);

      for (class_5481 строка : строки) {
         холст.method_35719(this.field_22793, строка, this.field_22789 / 2, где, 12632256);
         где += 9 + 1;
      }
   }
}
