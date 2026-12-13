package net.donila.friend.client;

import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.class_1087;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_4722;
import net.minecraft.class_638;
import net.minecraft.class_761;
import net.minecraft.class_239.class_240;

@Environment(EnvType.CLIENT)
public final class ВерстакПризрак {
   private static final int АЛЬФА = 120;
   private static boolean ждёт;
   private static boolean печка;

   private ВерстакПризрак() {
   }

   public static void показ(boolean on, boolean печь) {
      ждёт = on;
      печка = печь;
   }

   public static void forget() {
      ждёт = false;
   }

   public static void render(WorldRenderContext context) {
      if (ждёт) {
         class_310 mc = class_310.method_1551();
         class_638 мир = net.minecraft.class_310.method_1551().field_1687;
         class_4597 буферы = context.consumers();
         if (мир != null
            && буферы != null
            && mc.field_1724 != null
            && mc.field_1765 instanceof class_3965 прицел
            && прицел.method_17783() == class_240.field_1332) {
            class_2338 клетка = мир.method_8320(прицел.method_17777()).method_45474()
               ? прицел.method_17777()
               : прицел.method_17777().method_10093(прицел.method_17780());
            class_2680 верстак = (печка ? class_2246.field_10181 : class_2246.field_9980).method_9564();
            class_1087 модель = mc.method_1541().method_3349(верстак);
            class_243 камера = context.worldState().field_63082.field_63078;
            class_4587 стопка = context.matrices();
            стопка.method_22903();
            стопка.method_22904(клетка.method_10263() - камера.field_1352, клетка.method_10264() - камера.field_1351, клетка.method_10260() - камера.field_1350);
            стопка.method_46416(0.5F, 0.5F, 0.5F);
            стопка.method_22905(0.996F, 0.996F, 0.996F);
            стопка.method_46416(-0.5F, -0.5F, -0.5F);
            class_4588 кисть = new ВерстакПризрак.Прозрачно(буферы.method_73477(net.minecraft.class_12249.method_75977()), можно(мир, клетка));
            mc.method_1541()
               .method_3350()
               .method_3367(стопка.method_23760(), кисть, модель, 1.0F, 1.0F, 1.0F, class_761.method_23794(мир, клетка), class_4608.field_21444);
            стопка.method_22909();
         }
      }
   }

   private static boolean можно(class_638 мир, class_2338 p) {
      class_2680 там = мир.method_8320(p);
      return там.method_45474()
            && там.method_26227().method_15769()
            && мир.method_8320(p.method_10074()).method_26206(мир, p.method_10074(), class_2350.field_11036)
         ? мир.method_8390(class_1309.class, new class_238(p), e -> e instanceof class_1657 || e instanceof BoryaEntity).isEmpty()
         : false;
   }

   @Environment(EnvType.CLIENT)
   private record Прозрачно(class_4588 кисть, boolean можно) implements class_4588 {
      private int цвет(int a, int r, int g, int b) {
         int альфа = a * 120 / 255;
         return this.можно ? альфа << 24 | r << 16 | g << 8 | b : альфа << 24 | r << 16 | g * 2 / 5 << 8 | b * 2 / 5;
      }

      public class_4588 method_22912(float x, float y, float z) {
         this.кисть.method_22912(x, y, z);
         return this;
      }

      public class_4588 method_1336(int r, int g, int b, int a) {
         int ц = this.цвет(a, r, g, b);
         this.кисть.method_1336(ц >> 16 & 0xFF, ц >> 8 & 0xFF, ц & 0xFF, ц >>> 24);
         return this;
      }

      public class_4588 method_39415(int argb) {
         this.кисть.method_39415(this.цвет(argb >>> 24, argb >> 16 & 255, argb >> 8 & 255, argb & 255));
         return this;
      }

      public class_4588 method_75298(float width) {
         this.кисть.method_75298(width);
         return this;
      }

      public class_4588 method_22913(float u, float v) {
         this.кисть.method_22913(u, v);
         return this;
      }

      public class_4588 method_60796(int u, int v) {
         this.кисть.method_60796(u, v);
         return this;
      }

      public class_4588 method_22921(int u, int v) {
         this.кисть.method_22921(u, v);
         return this;
      }

      public class_4588 method_22914(float x, float y, float z) {
         this.кисть.method_22914(x, y, z);
         return this;
      }

      public void method_23919(float x, float y, float z, int цвет, float u, float v, int overlay, int light, float nx, float ny, float nz) {
         this.кисть.method_23919(x, y, z, this.цвет(цвет >>> 24, цвет >> 16 & 0xFF, цвет >> 8 & 0xFF, цвет & 0xFF), u, v, overlay, light, nx, ny, nz);
      }
   }
}
