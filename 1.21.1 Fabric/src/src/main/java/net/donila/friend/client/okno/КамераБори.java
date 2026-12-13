package net.donila.friend.client.okno;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.okno.ОкноБориСостояние;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1059;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_156;
import net.minecraft.class_1921;
import net.minecraft.class_1944;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_2343;
import net.minecraft.class_243;
import net.minecraft.class_2464;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2826;
import net.minecraft.class_284;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_291;
import net.minecraft.class_2960;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_3610;
import net.minecraft.class_4076;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_4696;
import net.minecraft.class_5819;
import net.minecraft.class_5944;
import net.minecraft.class_6367;
import net.minecraft.class_6854;
import net.minecraft.class_757;
import net.minecraft.class_761;
import net.minecraft.class_765;
import net.minecraft.class_776;
import net.minecraft.class_778;
import net.minecraft.class_824;
import net.minecraft.class_8251;
import net.minecraft.class_827;
import net.minecraft.class_898;
import net.minecraft.class_9799;
import net.minecraft.class_9801;
import net.minecraft.class_1959.class_1963;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_291.class_8555;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public final class КамераБори {
   static class_5944 шейдер;
   static final float ВПОЛОБОРОТА = 40.0F;
   static final float НАКЛОН = 15.0F;
   static final float НАКЛОН_МИН = -10.0F;
   static final float НАКЛОН_МАКС = 80.0F;
   static final float ДАЛЬ = 4.2F;
   static final float ОБЗОР = 50.0F;
   static final float ТУМАН_ОТ = 22.0F;
   static final float ТУМАН_ДО = 30.0F;
   static final float ВЫРЕЗ = 1.25F;
   static final float ВЫРЕЗ_НЕ_ДОХОДЯ = 0.45F;
   static final float ВЫРЕЗ_ВЫШЕ_НОГ = 1.05F;
   static final float[] ЗЕМЛЯ = new float[]{0.07F, 0.06F, 0.055F};
   static final float ПОДСВЕТКА = 0.25F;
   static final int СВЕТ_БОРИ = 11;
   static final int СВЕТ_ВЕЩЕЙ = 9;
   static final int СВЕТ_СУЩЕСТВ = 9;
   private static final class_2960 ДОЖДЬ = class_2960.method_60656("textures/environment/rain.png");
   private static final class_2960 СНЕГ = class_2960.method_60656("textures/environment/snow.png");
   static final int ОСАДКИ_ВОКРУГ = 10;
   private static final float[] СТРУЙКА_X = new float[1024];
   private static final float[] СТРУЙКА_Z = new float[1024];
   static final long СТРОИТЬ_НС = 5000000L;
   static final float МЫШЬ_ВБОК = 240.0F;
   static final float МЫШЬ_ВВЕРХ = 120.0F;
   private static final float ГРАД = (float) (Math.PI / 180.0);
   private static final Long2ObjectOpenHashMap<КамераБори.Сетка> СЕТКИ;
   private static class_9799[] буферы;
   private static class_6367 картинка;
   private static class_6367 маска;
   private static float база;
   private static float тянутоВбок;
   private static float тянутоВверх;
   private static boolean тянут;
   private static long было;
   private static class_243 smoothPosition;
   private static int smoothEntity = -1;
   private static float небо;
   private static float водаТиков;
   private static float водаОт;
   private static float водаДо;
   static final float ВОДА_ОТ = -8.0F;
   static final float ВОДА_ДО = 96.0F;
   private static final КамераБори.КамераЧастиц КАМЕРА_ЧАСТИЦ;

   private КамераБори() {
   }

   static boolean можно() {
      return шейдер != null;
   }

   static void взять() {
      тянут = true;
   }

   static void тянуть(double поШирине, double поВысоте) {
      тянутоВбок += (float)(поШирине * 240.0);
      тянутоВверх = class_3532.method_15363(тянутоВверх + (float)(поВысоте * 120.0), -25.0F, 65.0F);
   }

   static void отпустить() {
      тянут = false;
   }

   static void закрыть() {
      ObjectIterator var0 = СЕТКИ.values().iterator();

      while (var0.hasNext()) {
         КамераБори.Сетка с = (КамераБори.Сетка)var0.next();
         освободить(с);
      }

      СЕТКИ.clear();
      МирКопия.ОН.убранные.clear();
      if (буферы != null) {
         for (class_9799 б : буферы) {
            б.close();
         }

         буферы = null;
      }

      if (картинка != null) {
         картинка.method_1238();
         картинка = null;
      }

      if (маска != null) {
         маска.method_1238();
         маска = null;
      }

      база = Float.NaN;
      небо = Float.NaN;
      водаТиков = 0.0F;
      водаДо = 0.0F;
      водаОт = 0.0F;
      тянутоВбок = 0.0F;
      тянутоВверх = 0.0F;
      тянут = false;
      было = 0L;
      smoothPosition = null;
      smoothEntity = -1;
   }

   private static void освободить(КамераБори.Сетка с) {
      for (class_291 vb : с.слои()) {
         if (vb != null) {
            vb.close();
         }
      }
   }

   static void рисовать(class_332 g, class_1309 кого, int x1, int y1, int x2, int y2, float доля) {
      class_310 игра = class_310.method_1551();
      int w = x2 - x1;
      int h = y2 - y1;
      if (w > 0 && h > 0 && шейдер != null) {
         g.method_51452();
         long сейчас = class_156.method_658();
         float dt = было == 0L ? 0.0F : Math.min(0.1F, (float)(сейчас - было) / 1000.0F);
         было = сейчас;
         class_243 он = кого.method_30950(доля);
         float цель = class_3532.method_17821(доля, кого.field_6220, кого.field_6283) + 180.0F - 40.0F;
         база = Float.isNaN(база) ? цель : база + class_3532.method_15393(цель - база) * (1.0F - (float)Math.exp(-dt / 0.5F));
         if (!тянут) {
            float тает = (float)Math.exp(-dt / 0.25F);
            тянутоВбок *= тает;
            тянутоВверх *= тает;
         }

         float поворот = база + тянутоВбок;
         float наклон = class_3532.method_15363(15.0F + тянутоВверх, -10.0F, 80.0F);
         if (smoothPosition == null || smoothEntity != кого.method_5628() || smoothPosition.method_1022(он) > 8.0 || dt <= 0.0f) {
            smoothPosition = он;
            smoothEntity = кого.method_5628();
         } else {
            smoothPosition = smoothPosition.method_35590(он, 1.0 - Math.exp(-dt / 0.085));
         }
         class_243 середина = smoothPosition.method_1031(0.0, кого.method_17682() * 0.55F, 0.0);
         class_243 камера = середина.method_1020(class_243.method_1030(наклон, поворот).method_1021(4.2F));
         строить(камера);
         ОкноБориСостояние с = ОкноБориScreen.состояние;
         float солнце = с == null ? 0.0F : с.солнце();
         float дождь = с == null ? 0.0F : с.дождь();
         float гроза = с == null ? 0.0F : с.гроза();
         МирКопия мир = МирКопия.ОН;
         int надГоловой = мир.method_8314(class_1944.field_9284, class_2338.method_49637(он.field_1352, он.field_1351 + кого.method_5751(), он.field_1350));
         небо = Float.isNaN(небо) ? надГоловой : небо + (надГоловой - небо) * (1.0F - (float)Math.exp(-dt / 0.6F));
         float[] вода = вода(мир, камера, dt);
         float[] фон = вода != null ? вода : фон(мир, он, солнце, дождь, гроза, небо / 15.0F);
         if (картинка == null) {
            картинка = new class_6367(w, h, true, class_310.field_1703);
            маска = new class_6367(w, h, false, class_310.field_1703);
         } else if (картинка.field_1482 != w || картинка.field_1481 != h) {
            картинка.method_1234(w, h, class_310.field_1703);
            маска.method_1234(w, h, class_310.field_1703);
         }

         картинка.method_1236(фон[0], фон[1], фон[2], 1.0F);
         картинка.method_1230(class_310.field_1703);
         картинка.method_1235(true);
         Matrix4f проекция = new Matrix4f().perspective(0.87266463F, (float)w / h, 0.05F, 128.0F);
         Matrix4f вид = new Matrix4f().rotateX(наклон * (float) (Math.PI / 180.0)).rotateY((поворот + 180.0F) * (float) (Math.PI / 180.0));
         мир(игра, проекция, вид, камера, середина, он, фон, солнце, дождь, гроза, w, h);
         вещиИБоря(игра, кого, проекция, вид, камера, середина, он, доля, поворот, наклон, фон);
         прозрачное(игра, проекция, вид, камера);
         частицы(игра, проекция, вид, камера, поворот, наклон, доля, фон);
         игра.method_1522().method_1235(true);
         вставить(g, игра, x1, y1, x2, y2);
      }
   }

   private static float[] фон(МирКопия мир, class_243 он, float солнце, float дождь, float гроза, float открыто) {
      class_1959 место = мир.место(class_3532.method_15357(он.field_1352), class_3532.method_15357(он.field_1351), class_3532.method_15357(он.field_1350));
      int цвет = место != null ? место.method_8697() : 7907327;
      float яр = 0.18F + 0.82F * class_3532.method_15363(class_3532.method_15362(солнце * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F);
      float r = (цвет >> 16 & 0xFF) / 255.0F * яр;
      float g = (цвет >> 8 & 0xFF) / 255.0F * яр;
      float b = (цвет & 0xFF) / 255.0F * яр;
      if (дождь > 0.0F) {
         float серый = (r * 0.3F + g * 0.59F + b * 0.11F) * 0.6F;
         float k = 1.0F - дождь * 0.75F;
         r = r * k + серый * (1.0F - k);
         g = g * k + серый * (1.0F - k);
         b = b * k + серый * (1.0F - k);
      }

      if (гроза > 0.0F) {
         float серый = (r * 0.3F + g * 0.59F + b * 0.11F) * 0.2F;
         float k = 1.0F - гроза * 0.75F;
         r = r * k + серый * (1.0F - k);
         g = g * k + серый * (1.0F - k);
         b = b * k + серый * (1.0F - k);
      }

      float пещера = 0.035F;
      return new float[]{
         class_3532.method_16439(открыто, пещера, r), class_3532.method_16439(открыто, пещера, g), class_3532.method_16439(открыто, пещера * 1.25F, b)
      };
   }

   private static float[] вода(МирКопия мир, class_243 камера, float dt) {
      class_2338 где = class_2338.method_49638(камера);
      class_3610 в = мир.method_8316(где);
      boolean вВоде = в.method_15767(class_3486.field_15517) && камера.field_1351 < где.method_10264() + в.method_15763(мир, где);
      float тиков = dt * 20.0F;
      водаТиков = вВоде ? Math.min(600.0F, водаТиков + тиков) : Math.max(0.0F, водаТиков - 10.0F * тиков);
      if (!вВоде) {
         водаДо = 0.0F;
         водаОт = 0.0F;
         return null;
      } else {
         float зрение = водаТиков >= 600.0F
            ? 1.0F
            : class_3532.method_15363(водаТиков / 100.0F, 0.0F, 1.0F) * 0.6F
               + (водаТиков < 100.0F ? 0.0F : class_3532.method_15363((водаТиков - 100.0F) / 500.0F, 0.0F, 1.0F)) * 0.39999998F;
         водаОт = -8.0F;
         водаДо = 96.0F * Math.max(0.25F, зрение);
         class_1959 место = мир.место(где.method_10263(), где.method_10264(), где.method_10260());
         int цвет = место != null ? место.method_8713() : 329011;
         float r = (цвет >> 16 & 0xFF) / 255.0F;
         float g = (цвет >> 8 & 0xFF) / 255.0F;
         float b = (цвет & 0xFF) / 255.0F;
         if (r > 0.0F && g > 0.0F && b > 0.0F) {
            float w = Math.min(1.0F / r, Math.min(1.0F / g, 1.0F / b));
            r = r * (1.0F - зрение) + r * w * зрение;
            g = g * (1.0F - зрение) + g * w * зрение;
            b = b * (1.0F - зрение) + b * w * зрение;
         }

         return new float[]{r, g, b};
      }
   }

   private static float водаДоля(double отКамеры) {
      return водаДо > водаОт ? (float)зажать((отКамеры - водаОт) / (водаДо - водаОт), 0.0, 1.0) : 0.0F;
   }

   private static void строить(class_243 камера) {
      МирКопия мир = МирКопия.ОН;

      for (long где : мир.убранные.toLongArray()) {
         КамераБори.Сетка с = (КамераБори.Сетка)СЕТКИ.remove(где);
         if (с != null) {
            освободить(с);
         }
      }

      мир.убранные.clear();
      long начало = System.nanoTime();

      while (!мир.грязные.isEmpty() && System.nanoTime() - начало < 5000000L) {
         long гдеx = ближний(мир.грязные, камера);
         мир.грязные.remove(гдеx);
         КамераБори.Сетка старая = (КамераБори.Сетка)СЕТКИ.remove(гдеx);
         if (старая != null) {
            освободить(старая);
         }

         КамераБори.Сетка новая = построить(мир, гдеx, камера);
         if (новая != null) {
            СЕТКИ.put(гдеx, новая);
         }
      }
   }

   private static long ближний(LongOpenHashSet какие, class_243 камера) {
      long лучший = 0L;
      double ближе = Double.MAX_VALUE;
      LongIterator it = какие.iterator();

      while (it.hasNext()) {
         long где = it.nextLong();
         double dx = class_4076.method_18688(class_4076.method_18686(где)) + 8 - камера.field_1352;
         double dy = class_4076.method_18688(class_4076.method_18689(где)) + 8 - камера.field_1351;
         double dz = class_4076.method_18688(class_4076.method_18690(где)) + 8 - камера.field_1350;
         double d = dx * dx + dy * dy + dz * dz;
         if (d < ближе) {
            ближе = d;
            лучший = где;
         }
      }

      return лучший;
   }

   private static КамераБори.Сетка построить(МирКопия мир, long где, class_243 камера) {
      class_2826 секция = мир.секция(где);
      if (секция != null && !секция.method_38292()) {
         class_310 игра = class_310.method_1551();
         class_776 блоки = игра.method_1541();
         List<class_1921> слои = class_1921.method_22720();
         if (буферы == null) {
            буферы = new class_9799[слои.size()];

            for (int i = 0; i < слои.size(); i++) {
               буферы[i] = new class_9799(слои.get(i).method_22722());
            }
         }

         class_287[] строят = new class_287[слои.size()];
         class_4587 поза = new class_4587();
         class_5819 случай = class_5819.method_43047();
         int ox = class_4076.method_18688(class_4076.method_18686(где));
         int oy = class_4076.method_18688(class_4076.method_18689(где));
         int oz = class_4076.method_18688(class_4076.method_18690(где));
         class_2339 p = new class_2339();
         List<class_2586> вещи = new ArrayList<>();
         class_778.method_20544();

         try {
            for (int y = 0; y < 16; y++) {
               for (int z = 0; z < 16; z++) {
                  for (int x = 0; x < 16; x++) {
                     class_2680 блок = секция.method_12254(x, y, z);
                     if (!блок.method_26215()) {
                        p.method_10103(ox + x, oy + y, oz + z);
                        class_3610 вода = блок.method_26227();
                        if (!вода.method_15769()) {
                           int i = слой(слои, class_4696.method_23680(вода));
                           блоки.method_3352(p, мир, строитель(строят, i), блок, вода);
                        }

                        class_2464 форма = блок.method_26217();
                        if (форма == class_2464.field_11458) {
                           int i = слой(слои, class_4696.method_23679(блок));
                           поза.method_22903();
                           поза.method_46416(x, y, z);
                           блоки.method_3355(блок, p, мир, поза, строитель(строят, i), true, случай);
                           поза.method_22909();
                        } else if (форма == class_2464.field_11456 && блок.method_26204() instanceof class_2343 сущ) {
                           class_2586 вещь = сущ.method_10123(p.method_10062(), блок);
                           if (вещь != null) {
                              вещь.method_31662(игра.field_1687);
                              вещи.add(вещь);
                           }
                        }
                     }
                  }
               }
            }
         } finally {
            class_778.method_20545();
         }

         class_291[] var28 = new class_291[слои.size()];

         for (int var29 = 0; var29 < слои.size(); var29++) {
            class_9801 сетка = строят[var29] == null ? null : строят[var29].method_60794();
            if (сетка != null) {
               if (слои.get(var29) == class_1921.method_23583()) {
                  сетка.method_60819(
                     буферы[var29], class_8251.method_49906((float)(камера.field_1352 - ox), (float)(камера.field_1351 - oy), (float)(камера.field_1350 - oz))
                  );
               }

               class_291 vb = new class_291(class_8555.field_44793);
               vb.method_1353();
               vb.method_1352(сетка);
               var28[var29] = vb;
            }
         }

         class_291.method_1354();

         for (class_9799 б : буферы) {
            б.method_60809();
         }

         return new КамераБори.Сетка(var28, вещи);
      } else {
         return null;
      }
   }

   private static class_287 строитель(class_287[] строят, int i) {
      if (строят[i] == null) {
         строят[i] = new class_287(буферы[i], class_5596.field_27382, class_290.field_1590);
      }

      return строят[i];
   }

   private static int слой(List<class_1921> слои, class_1921 какой) {
      int i = слои.indexOf(какой);
      return i < 0 ? 0 : i;
   }

   private static void мир(
      class_310 игра,
      Matrix4f проекция,
      Matrix4f вид,
      class_243 камера,
      class_243 середина,
      class_243 он,
      float[] фон,
      float солнце,
      float дождь,
      float гроза,
      int w,
      int h
   ) {
      class_5944 sh = шейдер;
      List<class_1921> слои = class_1921.method_22720();
      float д = 1.0F - class_3532.method_15363(1.0F - (class_3532.method_15362(солнце * (float) (Math.PI * 2)) * 2.0F + 0.2F), 0.0F, 1.0F);
      д *= 1.0F - дождь * 5.0F / 16.0F;
      д *= 1.0F - гроза * 5.0F / 16.0F;
      float темнота = д * 0.8F + 0.2F;
      float оттенок = class_3532.method_16439(0.35F, темнота, 1.0F);
      class_243 к = середина.method_1020(камера);
      sh.method_35785("SkyFactor").method_1251(темнота * 0.95F + 0.05F);
      sh.method_35785("SkyTint").method_1249(оттенок, оттенок, 1.0F);
      sh.method_35785("Gamma").method_1251(1.0F);
      sh.method_35785("Lift").method_1251(0.25F);
      sh.method_35785("CutTo").method_1249((float)к.field_1352, (float)к.field_1351, (float)к.field_1350);
      sh.method_35785("CutRadius").method_1251(1.25F);
      sh.method_35785("CutEnd").method_1251(1.0F - 0.45F / (float)к.method_1033());
      sh.method_35785("CutFeet").method_1251((float)(он.field_1351 - камера.field_1351) + 1.05F);
      sh.method_35785("CapTint").method_1254(ЗЕМЛЯ[0], ЗЕМЛЯ[1], ЗЕМЛЯ[2], 1.0F);
      sh.method_35785("MaskSize").method_1255(w, h);
      sh.method_35785("FogCenter")
         .method_1249((float)(он.field_1352 - камера.field_1352), (float)(середина.field_1351 - камера.field_1351), (float)(он.field_1350 - камера.field_1350));
      sh.method_35785("FogFrom").method_1251(22.0F);
      sh.method_35785("FogTo").method_1251(30.0F);
      sh.method_35785("FogTint").method_1254(фон[0], фон[1], фон[2], 1.0F);
      sh.method_35785("WaterFrom").method_1251(водаОт);
      sh.method_35785("WaterTo").method_1251(водаДо);
      RenderSystem.setShaderTexture(0, class_1059.field_5275);
      int атлас = игра.method_1531().method_4619(class_1059.field_5275).method_4624();
      RenderSystem.enableCull();
      RenderSystem.disableBlend();
      маска.method_1236(0.0F, 0.0F, 0.0F, 0.0F);
      маска.method_1230(class_310.field_1703);
      маска.method_1235(true);
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);

      for (int i = 0; i < слои.size(); i++) {
         if (!сквозь(слои.get(i))) {
            нарисовать(игра, sh, слои, i, 1.0F, атлас, проекция, вид, камера);
         }
      }

      картинка.method_1235(true);
      RenderSystem.enableDepthTest();
      RenderSystem.depthFunc(515);
      RenderSystem.depthMask(true);
      GL11.glCullFace(1028);
      нарисовать(игра, sh, слои, слои.indexOf(class_1921.method_23577()), 2.0F, маска.method_30277(), проекция, вид, камера);
      GL11.glCullFace(1029);
      RenderSystem.disableBlend();

      for (int ix = 0; ix < слои.size(); ix++) {
         if (!сквозь(слои.get(ix))) {
            нарисовать(игра, sh, слои, ix, 0.0F, атлас, проекция, вид, камера);
         }
      }

      class_291.method_1354();
      RenderSystem.disableBlend();
      RenderSystem.defaultBlendFunc();
   }

   private static void частицы(class_310 игра, Matrix4f проекция, Matrix4f вид, class_243 камера, float поворот, float наклон, float доля, float[] фон) {
      if (игра.field_1687 != null) {
         картинка.method_1235(true);
         Matrix4f былаПроекция = new Matrix4f(RenderSystem.getProjectionMatrix());
         class_8251 былаСортировка = RenderSystem.getVertexSorting();
         float туманОт = RenderSystem.getShaderFogStart();
         float туманДо = RenderSystem.getShaderFogEnd();
         float[] туманЦвет = (float[])RenderSystem.getShaderFogColor().clone();
         class_6854 туманФорма = RenderSystem.getShaderFogShape();
         Matrix4fStack стек = RenderSystem.getModelViewStack();
         RenderSystem.setProjectionMatrix(проекция, class_8251.field_43360);
         стек.pushMatrix();
         стек.identity();
         стек.mul(вид);
         RenderSystem.applyModelViewMatrix();
         RenderSystem.setShaderFogStart(водаДо > водаОт ? водаОт : 26.2F);
         RenderSystem.setShaderFogEnd(водаДо > водаОт ? Math.min(водаДо, 34.2F) : 34.2F);
         RenderSystem.setShaderFogColor(фон[0], фон[1], фон[2], 1.0F);
         RenderSystem.setShaderFogShape(class_6854.field_36350);
         RenderSystem.enableDepthTest();
         КАМЕРА_ЧАСТИЦ.поставить(камера, поворот, наклон);

         try {
            игра.field_1713.method_3049(игра.field_1773.method_22974(), КАМЕРА_ЧАСТИЦ, доля);
         } finally {
            стек.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(былаПроекция, былаСортировка);
            RenderSystem.setShaderFogStart(туманОт);
            RenderSystem.setShaderFogEnd(туманДо);
            RenderSystem.setShaderFogColor(туманЦвет[0], туманЦвет[1], туманЦвет[2], туманЦвет[3]);
            RenderSystem.setShaderFogShape(туманФорма);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(true);
         }
      }
   }

   private static void прозрачное(class_310 игра, Matrix4f проекция, Matrix4f вид, class_243 камера) {
      class_5944 sh = шейдер;
      List<class_1921> слои = class_1921.method_22720();
      картинка.method_1235(true);
      RenderSystem.setShaderTexture(0, class_1059.field_5275);
      int атлас = игра.method_1531().method_4619(class_1059.field_5275).method_4624();
      RenderSystem.enableDepthTest();
      RenderSystem.depthFunc(515);
      RenderSystem.depthMask(true);
      RenderSystem.enableCull();
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 771);
      sh.method_35785("CutRadius").method_1251(0.0F);

      for (int i = 0; i < слои.size(); i++) {
         if (сквозь(слои.get(i))) {
            нарисовать(игра, sh, слои, i, 0.0F, атлас, проекция, вид, камера);
         }
      }

      sh.method_35785("CutRadius").method_1251(1.25F);
      class_291.method_1354();
      RenderSystem.disableBlend();
      RenderSystem.defaultBlendFunc();
   }

   private static boolean сквозь(class_1921 слой) {
      return слой == class_1921.method_23583() || слой == class_1921.method_29997();
   }

   private static void нарисовать(
      class_310 игра, class_5944 sh, List<class_1921> слои, int i, float режим, int вМаске, Matrix4f проекция, Matrix4f вид, class_243 камера
   ) {
      if (i >= 0) {
         class_1921 слой = слои.get(i);
         игра.method_1531().method_4619(class_1059.field_5275).method_4527(false, слой != class_1921.method_23581());
         sh.method_60897(class_5596.field_27382, вид, проекция, игра.method_22683());
         sh.method_35785("ColorModulator").method_1254(1.0F, 1.0F, 1.0F, 1.0F);
         sh.method_35785("AlphaCut")
            .method_1251(слой == class_1921.method_23579() ? 0.5F : (слой != class_1921.method_23581() && слой != class_1921.method_29997() ? 0.0F : 0.1F));
         sh.method_35785("Mode").method_1251(режим);
         sh.method_34583("MaskSampler", вМаске);
         sh.method_34586();
         class_284 сдвиг = sh.field_29482;
         ObjectIterator var11 = СЕТКИ.long2ObjectEntrySet().iterator();

         while (var11.hasNext()) {
            Entry<КамераБори.Сетка> е = (Entry<КамераБори.Сетка>)var11.next();
            class_291 vb = ((КамераБори.Сетка)е.getValue()).слои()[i];
            if (vb != null) {
               long где = е.getLongKey();
               if (сдвиг != null) {
                  сдвиг.method_1249(
                     (float)(class_4076.method_18688(class_4076.method_18686(где)) - камера.field_1352),
                     (float)(class_4076.method_18688(class_4076.method_18689(где)) - камера.field_1351),
                     (float)(class_4076.method_18688(class_4076.method_18690(где)) - камера.field_1350)
                  );
                  сдвиг.method_1300();
               }

               vb.method_1353();
               vb.method_35665();
            }
         }

         if (сдвиг != null) {
            сдвиг.method_1249(0.0F, 0.0F, 0.0F);
         }

         sh.method_34585();
      }
   }

   private static float дымка(class_243 т, class_243 камера, class_243 он, class_243 середина) {
      double dx = т.field_1352 - (он.field_1352 - камера.field_1352);
      double dy = т.field_1351 - (середина.field_1351 - камера.field_1351);
      double dz = т.field_1350 - (он.field_1350 - камера.field_1350);
      double d = Math.max(Math.sqrt(dx * dx + dz * dz), Math.abs(dy));
      double q = зажать((d - 22.0) / 8.0, 0.0, 1.0);
      return Math.max((float)(q * q * (3.0 - 2.0 * q)), водаДоля(т.method_1033()));
   }

   private static double зажать(double x, double a, double b) {
      return Math.max(a, Math.min(b, x));
   }

   private static void вДымке(class_4598 буфер, float доля, float[] фон, Runnable что) {
      if (доля <= 0.001F) {
         что.run();
         буфер.method_22993();
      } else {
         float былоОт = RenderSystem.getShaderFogStart();
         float былоДо = RenderSystem.getShaderFogEnd();
         float[] былЦвет = (float[])RenderSystem.getShaderFogColor().clone();
         RenderSystem.setShaderFogStart(-1.0F);
         RenderSystem.setShaderFogEnd(0.0F);
         RenderSystem.setShaderFogColor(фон[0], фон[1], фон[2], доля);
         что.run();
         буфер.method_22993();
         RenderSystem.setShaderFogStart(былоОт);
         RenderSystem.setShaderFogEnd(былоДо);
         RenderSystem.setShaderFogColor(былЦвет[0], былЦвет[1], былЦвет[2], былЦвет[3]);
      }
   }

   private static void вещиИБоря(
      class_310 игра,
      class_1309 кого,
      Matrix4f проекция,
      Matrix4f вид,
      class_243 камера,
      class_243 середина,
      class_243 он,
      float доля,
      float поворот,
      float наклон,
      float[] фон
   ) {
      Matrix4f былаПроекция = new Matrix4f(RenderSystem.getProjectionMatrix());
      class_8251 былаСортировка = RenderSystem.getVertexSorting();
      RenderSystem.setProjectionMatrix(проекция, class_8251.field_43360);
      Matrix4fStack стопка = RenderSystem.getModelViewStack();
      стопка.pushMatrix();
      стопка.set(вид);
      RenderSystem.applyModelViewMatrix();
      class_308.method_27869();
      class_4598 буфер = игра.method_22940().method_23000();
      class_4587 поза = new class_4587();
      МирКопия мир = МирКопия.ОН;
      class_243 к = середина.method_1020(камера);
      float ноги = (float)(он.field_1351 - камера.field_1351);
      class_824 рисуетВещи = игра.method_31975();
      ObjectIterator рисуетСуществ = СЕТКИ.values().iterator();

      while (рисуетСуществ.hasNext()) {
         КамераБори.Сетка с = (КамераБори.Сетка)рисуетСуществ.next();

         for (class_2586 вещь : с.вещи()) {
            class_827<class_2586> р = рисуетВещи.method_3550(вещь);
            class_2338 p = вещь.method_11016();
            float туман = дымка(p.method_46558().method_1020(камера), камера, он, середина);
            if (р != null && !(туман >= 0.999F) && !вырезано(p.method_46558().method_1020(камера), к, ноги)) {
               поза.method_22903();
               поза.method_22904(p.method_10263() - камера.field_1352, p.method_10264() - камера.field_1351, p.method_10260() - камера.field_1350);
               вДымке(буфер, туман, фон, () -> {
                  try {
                     р.method_3569(вещь, доля, поза, буфер, свет(мир, p, 9), class_4608.field_21444);
                  } catch (RuntimeException var8) {
                  }
               });
               поза.method_22909();
            }
         }
      }

      class_898 рисуетСуществx = игра.method_1561();
      рисуетСуществx.method_24196(
         new Quaternionf().rotationYXZ((float) Math.PI - поворот * (float) (Math.PI / 180.0), -наклон * (float) (Math.PI / 180.0), 0.0F)
      );
      рисуетСуществx.method_3948(false);

      for (class_1297 кто : СуществаВОкне.кого()) {
         class_243 где = кто.method_30950(доля);
         class_243 серединаКто = где.method_1031(0.0, кто.method_17682() * 0.5, 0.0).method_1020(камера);
         float туман = дымка(серединаКто, камера, он, середина);
         class_2338 ногиКто = class_2338.method_49637(где.field_1352, где.field_1351 + 0.1, где.field_1350);
         if (!(туман >= 0.999F) && !вырезано(серединаКто, к, ноги) && (!мир.есть(ногиКто) || !мир.method_8320(ногиКто).method_26216(мир, ногиКто))) {
            int светКто = свет(мир, class_2338.method_49637(где.field_1352, где.field_1351 + кто.method_5751(), где.field_1350), 9);
            вДымке(
               буфер,
               туман,
               фон,
               () -> {
                  try {
                     RenderSystem.runAsFancy(
                        () -> рисуетСуществx.method_3954(
                           кто,
                           где.field_1352 - камера.field_1352,
                           где.field_1351 - камера.field_1351,
                           где.field_1350 - камера.field_1350,
                           class_3532.method_16439(доля, кто.field_5982, кто.method_36454()),
                           доля,
                           поза,
                           буфер,
                           светКто
                        )
                     );
                  } catch (RuntimeException var9) {
                  }
               }
            );
         }
      }

      int свет = свет(мир, class_2338.method_49637(он.field_1352, он.field_1351 + кого.method_5751(), он.field_1350), 11);
      RenderSystem.runAsFancy(
         () -> рисуетСуществx.method_3954(
            кого,
            он.field_1352 - камера.field_1352,
            он.field_1351 - камера.field_1351,
            он.field_1350 - камера.field_1350,
            class_3532.method_16439(доля, кого.field_5982, кого.method_36454()),
            доля,
            поза,
            буфер,
            свет
         )
      );
      буфер.method_22993();
      рисуетСуществx.method_3948(true);
      осадки(игра, мир, камера, доля);
      class_308.method_24211();
      стопка.popMatrix();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setProjectionMatrix(былаПроекция, былаСортировка);
   }

   private static void осадки(class_310 игра, МирКопия мир, class_243 камера, float доля) {
      ОкноБориСостояние с = ОкноБориScreen.состояние;
      float сила = с == null ? 0.0F : с.дождь();
      if (!(сила <= 0.0F)) {
         игра.field_1773.method_22974().method_3316();
         int i = class_3532.method_15357(камера.field_1352);
         int j = class_3532.method_15357(камера.field_1351);
         int k = class_3532.method_15357(камера.field_1350);
         int l = 10;
         int m = -1;
         long тики = class_156.method_658() / 50L;
         float g = (float)тики + доля;
         class_289 т = class_289.method_1348();
         class_287 б = null;
         RenderSystem.disableCull();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.setShader(class_757::method_34546);
         class_2339 p = new class_2339();

         for (int n = k - l; n <= k + l; n++) {
            for (int o = i - l; o <= i + l; o++) {
               class_1959 место = мир.место(o, j, n);
               int q = мир.верх(o, n);
               if (место != null && место.method_48163() && q != Integer.MIN_VALUE) {
                  int по = (n - k + 16) * 32 + o - i + 16;
                  double d = СТРУЙКА_X[по] * 0.5;
                  double e = СТРУЙКА_Z[по] * 0.5;
                  int r = Math.max(j - l, q);
                  int s = Math.max(j + l, q);
                  int t = Math.max(q, j);
                  if (r != s) {
                     class_5819 случай = class_5819.method_43049(o * o * 3121 + o * 45238971 ^ n * n * 418711 + n * 13761);
                     p.method_10103(o, r, n);
                     class_1963 что = место.method_48162(p);
                     float x1 = (float)(o - камера.field_1352 - d + 0.5);
                     float z1 = (float)(n - камера.field_1350 - e + 0.5);
                     float x2 = (float)(o - камера.field_1352 + d + 0.5);
                     float z2 = (float)(n - камера.field_1350 + e + 0.5);
                     float верх = (float)(s - камера.field_1351);
                     float низ = (float)(r - камера.field_1351);
                     double dx = o + 0.5 - камера.field_1352;
                     double dz = n + 0.5 - камера.field_1350;
                     float даль = (float)Math.sqrt(dx * dx + dz * dz) / l;
                     p.method_10103(o, t, n);
                     int свет = class_761.method_23794(мир, p);
                     if (что == class_1963.field_9382) {
                        if (m != 0) {
                           if (m >= 0) {
                              class_286.method_43433(б.method_60800());
                           }

                           m = 0;
                           RenderSystem.setShaderTexture(0, ДОЖДЬ);
                           б = т.method_60827(class_5596.field_27382, class_290.field_1584);
                        }

                        int u = (int)(тики & 131071L);
                        int v = o * o * 3121 + o * 45238971 + n * n * 418711 + n * 13761 & 0xFF;
                        float h = 3.0F + случай.method_43057();
                        float сдвиг = -(u + v + доля) / 32.0F * h % 32.0F;
                        float а = ((1.0F - даль * даль) * 0.5F + 0.5F) * сила;
                        б.method_22912(x1, верх, z1).method_22913(0.0F, r * 0.25F + сдвиг).method_22915(1.0F, 1.0F, 1.0F, а).method_60803(свет);
                        б.method_22912(x2, верх, z2).method_22913(1.0F, r * 0.25F + сдвиг).method_22915(1.0F, 1.0F, 1.0F, а).method_60803(свет);
                        б.method_22912(x2, низ, z2).method_22913(1.0F, s * 0.25F + сдвиг).method_22915(1.0F, 1.0F, 1.0F, а).method_60803(свет);
                        б.method_22912(x1, низ, z1).method_22913(0.0F, s * 0.25F + сдвиг).method_22915(1.0F, 1.0F, 1.0F, а).method_60803(свет);
                     } else if (что == class_1963.field_9383) {
                        if (m != 1) {
                           if (m >= 0) {
                              class_286.method_43433(б.method_60800());
                           }

                           m = 1;
                           RenderSystem.setShaderTexture(0, СНЕГ);
                           б = т.method_60827(class_5596.field_27382, class_290.field_1584);
                        }

                        float падает = -((float)(тики & 511L) + доля) / 512.0F;
                        float вбок = (float)(случай.method_43058() + g * 0.01 * (float)случай.method_43059());
                        float вниз = (float)(случай.method_43058() + g * (float)случай.method_43059() * 0.001);
                        float а = ((1.0F - даль * даль) * 0.3F + 0.5F) * сила;
                        int небо = ((свет >> 16 & 65535) * 3 + 240) / 4;
                        int факел = ((свет & 65535) * 3 + 240) / 4;
                        б.method_22912(x1, верх, z1)
                           .method_22913(0.0F + вбок, r * 0.25F + падает + вниз)
                           .method_22915(1.0F, 1.0F, 1.0F, а)
                           .method_22921(факел, небо);
                        б.method_22912(x2, верх, z2)
                           .method_22913(1.0F + вбок, r * 0.25F + падает + вниз)
                           .method_22915(1.0F, 1.0F, 1.0F, а)
                           .method_22921(факел, небо);
                        б.method_22912(x2, низ, z2)
                           .method_22913(1.0F + вбок, s * 0.25F + падает + вниз)
                           .method_22915(1.0F, 1.0F, 1.0F, а)
                           .method_22921(факел, небо);
                        б.method_22912(x1, низ, z1)
                           .method_22913(0.0F + вбок, s * 0.25F + падает + вниз)
                           .method_22915(1.0F, 1.0F, 1.0F, а)
                           .method_22921(факел, небо);
                     }
                  }
               }
            }
         }

         if (m >= 0) {
            class_286.method_43433(б.method_60800());
         }

         RenderSystem.enableCull();
         RenderSystem.disableBlend();
         RenderSystem.depthMask(true);
         игра.field_1773.method_22974().method_3315();
      }
   }

   private static int свет(МирКопия мир, class_2338 p, int неТемнее) {
      return class_765.method_23687(Math.max(мир.method_8314(class_1944.field_9282, p), неТемнее), мир.method_8314(class_1944.field_9284, p));
   }

   private static boolean вырезано(class_243 т, class_243 к, float ноги) {
      double l2 = к.method_1027();
      if (!(l2 < 1.0E-4) && !(т.field_1351 <= ноги + 1.05F)) {
         double t = т.method_1026(к) / l2;
         return t > 0.0 && t < 1.0 - 0.45F / Math.sqrt(l2) && т.method_1022(к.method_1021(t)) < 1.25;
      } else {
         return false;
      }
   }

   private static void вставить(class_332 g, class_310 игра, int x1, int y1, int x2, int y2) {
      float gs = (float)игра.method_22683().method_4495();
      float ax = x1 / gs;
      float ay = y1 / gs;
      float bx = x2 / gs;
      float by = y2 / gs;
      Matrix4f m = g.method_51448().method_23760().method_23761();
      RenderSystem.disableDepthTest();
      RenderSystem.disableBlend();
      RenderSystem.setShader(class_757::method_34542);
      RenderSystem.setShaderTexture(0, картинка.method_30277());
      class_287 б = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1585);
      б.method_22918(m, ax, ay, 0.0F).method_22913(0.0F, 1.0F);
      б.method_22918(m, ax, by, 0.0F).method_22913(0.0F, 0.0F);
      б.method_22918(m, bx, by, 0.0F).method_22913(1.0F, 0.0F);
      б.method_22918(m, bx, ay, 0.0F).method_22913(1.0F, 1.0F);
      class_286.method_43433(б.method_60800());
      RenderSystem.enableDepthTest();
   }

   static {
      for (int i = 0; i < 32; i++) {
         for (int j = 0; j < 32; j++) {
            float f = j - 16;
            float g = i - 16;
            float h = class_3532.method_15355(f * f + g * g);
            СТРУЙКА_X[i << 5 | j] = -g / h;
            СТРУЙКА_Z[i << 5 | j] = f / h;
         }
      }

      СЕТКИ = new Long2ObjectOpenHashMap();
      база = Float.NaN;
      небо = Float.NaN;
      КАМЕРА_ЧАСТИЦ = new КамераБори.КамераЧастиц();
   }

   @Environment(EnvType.CLIENT)
   private static final class КамераЧастиц extends class_4184 {
      void поставить(class_243 где, float поворот, float наклон) {
         this.method_19322(где);
         this.method_19325(поворот, наклон);
      }
   }

   @Environment(EnvType.CLIENT)
   private record Сетка(class_291[] слои, List<class_2586> вещи) {
   }
}
