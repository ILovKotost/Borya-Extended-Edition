package net.donila.friend.client.skills;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1011;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_757;
import net.minecraft.class_1011.class_1012;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;

@Environment(EnvType.CLIENT)
final class SkillArt implements AutoCloseable {
   private final List<Integer> мои = new ArrayList<>();
   private final Map<String, SkillArt.Текстура> текстуры = new HashMap<>();
   private final Map<String, SkillArt.Картинка> картинки = new HashMap<>();
   private static final double КОС = Math.cos(0.17453292);
   private static final double СИН = Math.sin(0.17453292);

   SkillArt.Картинка картинка(class_2960 где) {
      String ключ = где.toString();
      if (this.картинки.containsKey(ключ)) {
         return this.картинки.get(ключ);
      } else {
         SkillArt.Картинка к = null;
         Optional<class_3298> r = class_310.method_1551().method_1478().method_14486(где);
         if (r.isPresent()) {
            try (InputStream in = r.get().method_14482()) {
               class_1011 im = class_1011.method_4310(class_1012.field_4997, in);

               try {
                  int w = im.method_4307();
                  int h = im.method_4323();
                  int[] p = new int[w * h];

                  for (int y = 0; y < h; y++) {
                     for (int x = 0; x < w; x++) {
                        int c = im.method_4315(x, y);
                        p[y * w + x] = c & -16711936 | (c & 0xFF) << 16 | c >>> 16 & 0xFF;
                     }
                  }

                  к = new SkillArt.Картинка(w, h, p);
               } catch (Throwable var15) {
                  if (im != null) {
                     try {
                        im.close();
                     } catch (Throwable var14) {
                        var15.addSuppressed(var14);
                     }
                  }

                  throw var15;
               }

               if (im != null) {
                  im.close();
               }
            } catch (IOException var17) {
               к = null;
            }
         }

         this.картинки.put(ключ, к);
         return к;
      }
   }

   SkillArt.Текстура текстура(String ключ, SkillArt.Картинка к, int крупно, int поле, boolean гладко) {
      SkillArt.Текстура т = this.текстуры.get(ключ);
      if (т == null && к != null) {
         т = this.новая(к, крупно, поле, гладко);
         this.текстуры.put(ключ, т);
      }

      return т;
   }

   SkillArt.Текстура новая(SkillArt.Картинка к, int крупно, int поле, boolean гладко) {
      int id = TextureUtil.generateTextureId();
      this.мои.add(id);
      int w = к.w() * крупно + 2 * поле;
      int h = к.h() * крупно + 2 * поле;
      TextureUtil.prepareImage(id, гладко ? уровней(Math.min(w, h)) : 0, w, h);
      this.залить(id, к, крупно, поле, гладко);
      return new SkillArt.Текстура(id, (float)поле / (к.w() * крупно));
   }

   private static int уровней(int n) {
      int k = 0;

      while (n >> k + 1 > 0) {
         k++;
      }

      return k;
   }

   void залить(SkillArt.Текстура т, SkillArt.Картинка к, int крупно, int поле, boolean гладко) {
      GlStateManager._bindTexture(т.id());
      this.залить(т.id(), к, крупно, поле, гладко);
   }

   private void залить(int id, SkillArt.Картинка к, int крупно, int поле, boolean гладко) {
      int w = к.w() * крупно + 2 * поле;
      int h = к.h() * крупно + 2 * поле;
      class_1011 im = new class_1011(w, h, true);

      try {
         for (int y = 0; y < к.h(); y++) {
            for (int x = 0; x < к.w(); x++) {
               int c = к.p()[y * к.w() + x];
               int a = c >>> 24;
               if (a != 0) {
                  int r = (c >> 16 & 0xFF) * a / 255;
                  int g = (c >> 8 & 0xFF) * a / 255;
                  int b = (c & 0xFF) * a / 255;
                  int abgr = a << 24 | b << 16 | g << 8 | r;

                  for (int j = 0; j < крупно; j++) {
                     for (int i = 0; i < крупно; i++) {
                        im.method_4305(поле + x * крупно + i, поле + y * крупно + j, abgr);
                     }
                  }
               }
            }
         }

         im.method_22619(0, 0, 0, 0, 0, w, h, гладко, true, гладко, false);
      } catch (Throwable var20) {
         try {
            im.close();
         } catch (Throwable var19) {
            var20.addSuppressed(var19);
         }

         throw var20;
      }

      im.close();
      if (гладко) {
         GL30.glGenerateMipmap(3553);
      }
   }

   static void квад(Matrix4f м, SkillArt.Текстура т, float x0, float y0, float x1, float y1, float r, float g, float b, float a, boolean сложить) {
      квад(м, т, x0, y0, x1, y1, r, g, b, a, сложить ? 1 : 0);
   }

   static void квадУмножить(Matrix4f м, SkillArt.Текстура т, float x0, float y0, float x1, float y1) {
      квад(м, т, x0, y0, x1, y1, 1.0F, 1.0F, 1.0F, 1.0F, 2);
   }

   private static void квад(Matrix4f м, SkillArt.Текстура т, float x0, float y0, float x1, float y1, float r, float g, float b, float a, int смесь) {
      float пx = (x1 - x0) * т.поле();
      float пy = (y1 - y0) * т.поле();
      x0 -= пx;
      x1 += пx;
      y0 -= пy;
      y1 += пy;
      RenderSystem.setShader(class_757::method_34543);
      RenderSystem.setShaderTexture(0, т.id());
      RenderSystem.enableBlend();
      if (смесь == 1) {
         RenderSystem.blendFunc(class_4535.ONE, class_4534.ONE);
      } else if (смесь == 2) {
         RenderSystem.blendFuncSeparate(class_4535.DST_COLOR, class_4534.ONE_MINUS_SRC_ALPHA, class_4535.ZERO, class_4534.ONE);
      } else {
         RenderSystem.blendFunc(class_4535.ONE, class_4534.ONE_MINUS_SRC_ALPHA);
      }

      class_287 bb = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      bb.method_22918(м, x0, y0, 0.0F).method_22913(0.0F, 0.0F).method_22915(r, g, b, a);
      bb.method_22918(м, x0, y1, 0.0F).method_22913(0.0F, 1.0F).method_22915(r, g, b, a);
      bb.method_22918(м, x1, y1, 0.0F).method_22913(1.0F, 1.0F).method_22915(r, g, b, a);
      bb.method_22918(м, x1, y0, 0.0F).method_22913(1.0F, 0.0F).method_22915(r, g, b, a);
      class_286.method_43433(bb.method_60800());
      RenderSystem.defaultBlendFunc();
   }

   static SkillArt.Картинка тусклее(SkillArt.Картинка к, double k, double серость) {
      int[] p = new int[к.p().length];

      for (int i = 0; i < p.length; i++) {
         int c = к.p()[i];
         int r = c >> 16 & 0xFF;
         int g = c >> 8 & 0xFF;
         int b = c & 0xFF;
         double m = (r + g + b) / 3.0;
         p[i] = c & 0xFF000000 | (int)((r + (m - r) * серость) * k) << 16 | (int)((g + (m - g) * серость) * k) << 8 | (int)((b + (m - b) * серость) * k);
      }

      return new SkillArt.Картинка(к.w(), к.h(), p);
   }

   static SkillArt.Картинка белая(SkillArt.Картинка к) {
      int[] p = new int[к.p().length];

      for (int i = 0; i < p.length; i++) {
         p[i] = к.p()[i] & 0xFF000000 | 16777215;
      }

      return new SkillArt.Картинка(к.w(), к.h(), p);
   }

   @Override
   public void close() {
      for (int id : this.мои) {
         TextureUtil.releaseTextureId(id);
      }

      this.мои.clear();
      this.текстуры.clear();
      this.картинки.clear();
   }

   static int[] подготовитьБлеск(SkillArt.Картинка т) {
      int[] out = new int[т.w() * т.h()];

      for (int i = 0; i < out.length; i++) {
         int c = т.p()[i];
         int r = (int)(Math.pow((c >> 16 & 0xFF) * 0.75, 2.0) / 255.0);
         int g = (int)(Math.pow((c >> 8 & 0xFF) * 0.75, 2.0) / 255.0);
         int b = (int)(Math.pow((c & 0xFF) * 0.75, 2.0) / 255.0);
         out[i] = 0xFF000000 | r << 16 | g << 8 | b;
      }

      return out;
   }

   static void блеск(int[] текстура, int T, boolean[] маска, float[] цвет, long now, int[] out) {
      long l = now * 4L;
      double ox = -T * (l % 110000L / 110000.0);
      double oy = T * (l % 30000L / 30000.0);
      int j = 0;

      for (int i = 0; j < 32; j++) {
         for (int k = 0; k < 32; i++) {
            if (!маска[i]) {
               out[i] = 0;
            } else {
               double px = (k + 0.5) / 2.0;
               double py = (j + 0.5) / 2.0;
               double u = КОС * px - СИН * py + ox - 0.5;
               double v = СИН * px + КОС * py + oy - 0.5;
               int u0 = (int)Math.floor(u);
               int v0 = (int)Math.floor(v);
               double fu = u - u0;
               double fv = v - v0;
               int x0 = Math.floorMod(u0, T);
               int y0 = Math.floorMod(v0, T);
               int x1 = (x0 + 1) % T;
               int y1 = (y0 + 1) % T;
               int[] к = new int[3];
               int c = 0;

               for (int сдв = 16; c < 3; сдв -= 8) {
                  double a = текстура[y0 * T + x0] >> сдв & 0xFF;
                  double b1 = текстура[y0 * T + x1] >> сдв & 0xFF;
                  double c1 = текстура[y1 * T + x0] >> сдв & 0xFF;
                  double d1 = текстура[y1 * T + x1] >> сдв & 0xFF;
                  к[c] = байт((a * (1.0 - fu) + b1 * fu) * (1.0 - fv) + (c1 * (1.0 - fu) + d1 * fu) * fv);
                  c++;
               }

               if (цвет != null) {
                  double y = (к[0] + к[1] + к[2]) / 3.0;

                  for (int cx = 0; cx < 3; cx++) {
                     к[cx] = байт(y * цвет[cx]);
                  }
               }

               out[i] = 0xFF000000 | к[0] << 16 | к[1] << 8 | к[2];
            }

            k++;
         }
      }
   }

   private static int байт(double v) {
      return (int)Math.max(0.0, Math.min(255.0, Math.rint(v)));
   }

   static SkillArt.Картинка трещины(SkillArt.Картинка значок, SkillArt.Картинка стадия) {
      int w = значок.w();
      int h = значок.h();
      int[] p = new int[w * h];

      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            int c = значок.p()[y * w + x];
            int a = c >>> 24;
            if (a != 0) {
               int t = стадия.p()[y * стадия.h() / h * стадия.w() + x * стадия.w() / w];
               double ta = (t >>> 24) / 255.0 * 0.9;
               int r = (int)Math.round((t >> 16 & 0xFF) * ta + (c >> 16 & 0xFF) * (1.0 - ta));
               int g = (int)Math.round((t >> 8 & 0xFF) * ta + (c >> 8 & 0xFF) * (1.0 - ta));
               int b = (int)Math.round((t & 0xFF) * ta + (c & 0xFF) * (1.0 - ta));
               p[y * w + x] = a << 24 | r << 16 | g << 8 | b;
            }
         }
      }

      return new SkillArt.Картинка(w, h, p);
   }

   static SkillArt.Картинка трещиныКруга(SkillArt.Картинка стадия, SkillArt.Картинка медальон) {
      int w = медальон.w();
      int h = медальон.h();
      int[] p = new int[w * h];

      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            int t = стадия.p()[y % стадия.h() * стадия.w() + x % стадия.w()];
            int a = (t >>> 24) * (медальон.p()[y * w + x] >>> 24) / 255;
            if (a != 0) {
               int r = Math.min(255, 2 * (t >> 16 & 0xFF));
               int g = Math.min(255, 2 * (t >> 8 & 0xFF));
               int b = Math.min(255, 2 * (t & 0xFF));
               p[y * w + x] = a << 24 | r << 16 | g << 8 | b;
            }
         }
      }

      return new SkillArt.Картинка(w, h, p);
   }

   static SkillArt.Картинка круг(int n) {
      int[] p = new int[n * n];
      double r = n / 2.0;

      for (int y = 0; y < n; y++) {
         for (int x = 0; x < n; x++) {
            double d = Math.hypot(x + 0.5 - r, y + 0.5 - r);
            double a = Math.max(0.0, Math.min(1.0, r - d + 0.5));
            p[y * n + x] = (int)Math.round(a * 255.0) << 24 | 16777215;
         }
      }

      return new SkillArt.Картинка(n, n, p);
   }

   static boolean[] маска32(SkillArt.Картинка к) {
      boolean[] м = new boolean[1024];

      for (int j = 0; j < 32; j++) {
         for (int k = 0; k < 32; k++) {
            м[j * 32 + k] = к.p()[j * к.h() / 32 * к.w() + k * к.w() / 32] >>> 24 > 127;
         }
      }

      return м;
   }

   @Environment(EnvType.CLIENT)
   record Картинка(int w, int h, int[] p) {
   }

   @Environment(EnvType.CLIENT)
   record Текстура(int id, float поле) {
   }
}
