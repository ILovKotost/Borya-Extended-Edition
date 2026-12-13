package net.donila.friend.client.skills;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.OpenSkills;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1041;
import net.minecraft.class_310;
import net.minecraft.class_6367;
import net.donila.friend.client.BoryaOptions;
import net.minecraft.class_1109;
import net.minecraft.class_156;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import net.minecraft.class_8002;

@Environment(EnvType.CLIENT)
public class BranchScreen extends class_437 {
   private static final int ШИР = 370;
   private static final int ВЫС = 244;
   private static final int РАМКА = 9;
   private static final int ШАПКА = 40;
   private static final int КОЛ = 70;
   private static final int ШАГ = 46;
   private static final int КАРТ_Ш = 374;
   private static final int КАРТ_В = 253;
   private static final class_2960 КРИТ = class_2960.method_60656("textures/particle/critical_hit.png");
   private static final class_2960 ВЗМАХ = class_2960.method_60656("textures/particle/sweep_3.png");
   private static final class_2960 ОПЫТ_ФОН = class_2960.method_60656("hud/experience_bar_background");
   private static final class_2960 ОПЫТ = class_2960.method_60656("hud/experience_bar_progress");
   private final SkillsScreen родитель;
   private final long opened = class_156.method_658();
   private class_6367 sharp;
   private boolean returning;
   private final Branches.Ветка ветка;
   private static final int ВЫЕЗД = 160;
   private static final int ВОЗВРАТ = 120;
   private static final int ПОДСКАЗКА_МС = 160;
   private static final float РОСТ_ЗНАЧКА = 0.12F;
   private final Map<String, BranchScreen.Ход> ход = new HashMap<>();
   private Branches.Узел под;
   private long подсказкаС;

   public BranchScreen(SkillsScreen родитель, Branches.Ветка ветка) {
      super(class_2561.method_43470(ветка.название()));
      this.родитель = родитель;
      this.ветка = ветка;
   }

   public void method_25410(class_310 game, int width, int height) {
      this.родитель.method_25410(game, width, height);
      super.method_25410(game, width, height);
   }

   public void method_25432() {
      if (sharp != null) {
         sharp.method_1238();
         sharp = null;
      }
      if (!returning) this.родитель.отпустить();
   }

   public void method_25419() {
      returning = true;
      this.field_22787.method_1507(this.родитель);
   }

   public boolean method_25421() {
      return false;
   }

   private Branches.Вид вид(Branches.Узел n) {
      if (n.вид() == Branches.Вид.ПУСТО) {
         return Branches.Вид.ПУСТО;
      } else {
         return OpenSkills.открыт(this.ветка.id(), n.id()) ? Branches.Вид.ЕСТЬ : Branches.Вид.МОЖНО;
      }
   }

   public boolean method_25402(double mouseX, double mouseY, int кнопка) {
      if (кнопка == 0 && this.под != null && this.вид(this.под) == Branches.Вид.МОЖНО) {
         if (net.donila.friend.client.BoryaOptions.buy("borya", this.под.id())) {
            this.field_22787.method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, 1.0F));
            SkillSounds.звук(class_3417.field_14627, 0.22, 1.1);
            SkillSounds.звук(class_3417.field_26980, 0.5, 1.0);
         } else {
            SkillSounds.звук((class_3414)class_3417.field_14624.comp_349(), 0.35, 0.7);
         }

         return true;
      } else {
         return super.method_25402(mouseX, mouseY, кнопка);
      }
   }

   private static int цх(Branches.Узел n) {
      return 10 + n.ст() * 70 - 35;
   }

   private static int цу(Branches.Узел n) {
      return 72 + n.ряд() * 46;
   }

   private float масштаб() {
      class_1041 окно = this.field_22787.method_22683();
      return (float)(FightScreen.пикселейНаТочку(окно, 370, 244) / окно.method_4495());
   }

   private BranchScreen.Ход ход(Branches.Узел n) {
      return this.ход.computeIfAbsent(n.id(), id -> new BranchScreen.Ход());
   }

   private static double сПерелётом(double t) {
      double c1 = 1.70158;
      double c3 = c1 + 1.0;
      return 1.0 + c3 * Math.pow(t - 1.0, 3.0) + c1 * Math.pow(t - 1.0, 2.0);
   }

   private static double плавно(double t) {
      return t * t * (3.0 - 2.0 * t);
   }

   private static int рост(double v) {
      return v > 0.66 ? 2 : (v > 0.2 ? 1 : 0);
   }

   private void навести(Branches.Узел над, long now) {
      for (Branches.Узел n : this.ветка.узлы()) {
         BranchScreen.Ход х = this.ход(n);
         int цель = n == над ? 1 : 0;
         if (х.цель != цель) {
            х.цель = цель;
            х.от = х.v;
            х.t0 = now;
            х.идёт = true;
         }
      }
   }

   private void шаг(long now) {
      for (BranchScreen.Ход х : this.ход.values()) {
         if (х.идёт) {
            double t = Math.min(1.0, (double)(now - х.t0) / (х.цель == 1 ? 160 : 120));
            х.v = х.цель == 1 ? х.от + (1.0 - х.от) * сПерелётом(t) : х.от * (1.0 - плавно(t));
            х.идёт = t < 1.0;
         }
      }
   }

   private Branches.Узел найти(double x, double y) {
      if (this.под != null && Math.hypot(x + 0.5 - цх(this.под), y + 0.5 - цу(this.под)) <= 19.0) {
         return this.под;
      } else {
         for (Branches.Узел n : this.ветка.узлы()) {
            if (Math.hypot(x + 0.5 - цх(n), y + 0.5 - цу(n)) <= 16.0) {
               return n;
            }
         }

         return null;
      }
   }

   public void method_25394(class_332 g, int mouseX, int mouseY, float partialTick) {
      long now = class_156.method_658();
      double elapsed = BoryaOptions.motion() ? now - opened : Double.POSITIVE_INFINITY;
      sharp = MineScreen.фон(g, partialTick, MineScreen.плавно(Math.clamp(elapsed / 300, 0, 1)),
         родитель, field_22787, field_22789, field_22790, sharp);
      float k = this.масштаб();
      class_1041 окно = this.field_22787.method_22683();
      double gs = окно.method_4495();
      double p = k * gs;
      float x0 = (float)(Math.floor((окно.method_4489() - 370.0 * p) / 2.0) / gs);
      float y0 = (float)(Math.floor((окно.method_4506() - 244.0 * p) / 2.0 + 3.0 * p) / gs);
      Branches.Узел над = elapsed < 420 ? null : this.найти((mouseX - x0) / k, (mouseY - y0) / k);
      if (над != this.под) {
         this.под = над;
         this.навести(над, now);
         if (над != null) {
            SkillSounds.звук((class_3414)class_3417.field_15204.comp_349(), 0.15, 1.6 * (SkillSounds.разброс() * 0.05 + 1.0));
            this.подсказкаС = now;
         }
      }

      this.шаг(now);
      class_4587 pose = g.method_51448();
      pose.method_22903();
      pose.method_46416(x0, y0, 0.0F);
      pose.method_22905(k, k, 1.0F);
      RenderSystem.enableBlend();
      double[] half = MineScreen.размерОкна(elapsed);
      if (elapsed < 320) {
         double width = half[0] * (374.0 / 188);
         double height = half[1] * (253.0 / 125);
         double x = 185 - width / 2;
         double y = 119.5 - height / 2;
         FightScreen.картинка(g, this.ветка.окно(), x, y, width, height, 0, 0, 374, 253, 374, 253);
         MineScreen.drawCorners(g, x, y, width, height);
         pose.method_22909();
         RenderSystem.disableBlend();
         return;
      }
      RenderSystem.setShaderColor(1, 1, 1, 1);
      g.method_25290(this.ветка.окно(), -2, -7, 0.0F, 0.0F, 374, 253, 374, 253);
      this.связи(g);

      for (Branches.Узел n : this.ветка.узлы()) {
         this.кружок(g, n, рост(this.ход(n).v));
      }

      List<Branches.Узел> поПорядку = new ArrayList<>(this.ветка.узлы());
      поПорядку.sort((a, b) -> Double.compare(this.ход(a).v, this.ход(b).v));

      for (Branches.Узел n : поПорядку) {
         this.значок(g, n, this.ход(n).v);
      }

      this.опыт(g);
      if (this.под != null) {
         this.подсказка(g, this.под, now, (this.field_22789 - x0) / k);
      }

      pose.method_22909();
   }

   private void связи(class_332 g) {
      for (int r = 0; r < 4; r++) {
         if (!this.ветка.безСвязей().contains(r)) {
            Branches.Узел пред = null;

            for (int ст = 1; ст <= 5; ст++) {
               Branches.Узел n = this.узел(r, ст);
               if (n != null) {
                  if (пред != null) {
                     int x1 = цх(пред);
                     int x2 = цх(n);
                     int y = цу(n);
                     boolean вкл = this.вид(пред) == Branches.Вид.ЕСТЬ && this.вид(n) == Branches.Вид.ЕСТЬ;
                     g.method_25294(x1 - 1, y - 1, x2 + 2, y + 2, -956301312);
                     g.method_25294(x1, y, x2 + 1, y + 1, вкл ? -1 : -8224120);
                  }

                  пред = n;
               }
            }
         }
      }
   }

   private Branches.Узел узел(int ряд, int ст) {
      for (Branches.Узел n : this.ветка.узлы()) {
         if (n.ряд() == ряд && n.ст() == ст) {
            return n;
         }
      }

      return null;
   }

   private void кружок(class_332 g, Branches.Узел n, int рост) {
      int cx = цх(n);
      int cy = цу(n);
      g.method_51452();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      g.method_52706(McFriend.id("skills/branch_shadow"), cx - 26, cy - 24, 52, 52);
      Branches.Вид в = this.вид(n);
      if (в == Branches.Вид.ЕСТЬ) {
         g.method_52706(McFriend.id("skills/branch_gold_" + рост), cx - 24, cy - 24, 48, 48);
      }

      g.method_52706(McFriend.id(в == Branches.Вид.ПУСТО ? "skills/branch_empty_" + рост : "skills/borya_3_" + рост), cx - 24, cy - 24, 48, 48);
   }

   private void значок(class_332 g, Branches.Узел n, double f) {
      if (n.вид() == Branches.Вид.ПУСТО) {
         g.method_51433(this.field_22793, "?", цх(n) - 2, цу(n) - 4, 10132122, true);
      } else {
         float cx = цх(n) + n.sx();
         float cy = цу(n) + n.sy() - (float)Math.max(0.0, f);
         float к = 1.0F + 0.12F * (float)f;
         float кт = 1.0F + 0.04F * (float)f;
         float сдв = 2.0F + (float)Math.max(0.0, f);
         float ал = (float)Math.min(1.0, Math.max(0.0, f * 4.0));
         float тень = 0.6F - 0.1F * (float)Math.max(0.0, f);
         boolean веер = !n.веер().isEmpty() && f > 0.001;
         if (веер) {
            for (Branches.Веер в : n.веер()) {
               предмет(g, в.что(), cx + сдв, cy + сдв, кт, в.угол() * (float)f, n.рукX(), n.рукY(), 0.0F, 0.0F, 0.0F, 0.0F, ал * тень);
            }
         }

         предмет(g, n.значок(), cx + сдв, cy + сдв, кт, 0.0F, n.рукX(), n.рукY(), 1.0F, 0.0F, 0.0F, 0.0F, тень);
         if (веер) {
            for (Branches.Веер в : n.веер()) {
               предмет(g, в.что(), cx, cy, к, в.угол() * (float)f, n.рукX(), n.рукY(), 2.0F, 1.0F, 1.0F, 1.0F, ал);
            }
         }

         if (n.знак() == Branches.Знак.ВЗМАХ) {
            this.поверх(g, ВЗМАХ, cx, cy, к, 0, 0, 16, 32, 3.0F, 0.75F);
         }

         предмет(g, n.значок(), cx, cy, к, 0.0F, n.рукX(), n.рукY(), 4.0F, 1.0F, 1.0F, 1.0F, 1.0F);
         if (n.знак() == Branches.Знак.КРИТ) {
            this.поверх(g, КРИТ, cx, cy, к, 8, 0, 8, 8, 400.0F, 1.0F);
         }
      }
   }

   static void предмет(class_332 g, class_1799 s, float x, float y, float мас, float угол, float px, float py, float z, float r, float gg, float b, float a) {
      class_4587 pose = g.method_51448();
      pose.method_22903();
      pose.method_46416(x + px * мас, y + py * мас, z);
      if (угол != 0.0F) {
         pose.method_22907(class_7833.field_40718.rotationDegrees(угол));
      }

      pose.method_46416(-16.0F * мас - px * мас, -16.0F * мас - py * мас, 0.0F);
      pose.method_22905(2.0F * мас, 2.0F * мас, 1.0F);
      RenderSystem.setShaderColor(r, gg, b, a);
      g.method_51427(s, 0, 0);
      g.method_51452();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      pose.method_22909();
   }

   private void поверх(class_332 g, class_2960 tex, float x, float y, float мас, int u, int v, int размер, int текстура, float z, float a) {
      class_4587 pose = g.method_51448();
      pose.method_22903();
      pose.method_46416(x - 16.0F * мас, y - 16.0F * мас, z);
      pose.method_22905(2.0F * мас, 2.0F * мас, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, a);
      g.method_25293(tex, u, v, размер, размер, 0.0F, 0.0F, текстура, текстура, текстура, текстура);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      pose.method_22909();
   }

   private void опыт(class_332 g) {
      int ox = 185;
      int oy = 40;
      g.method_51452();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      g.method_52706(ОПЫТ_ФОН, ox - 91, oy, 182, 5);
      int пw = (int)Math.floor(182.0F * BoryaProgress.доля());
      if (пw > 0) {
         g.method_52708(ОПЫТ, 182, 5, 0, 0, ox - 91, oy, пw, 5);
      }

      String ур = String.valueOf(BoryaProgress.заработано());
      int ux = ox - this.field_22793.method_1727(ур) / 2 + 1;
      int uy = oy - 9;
      g.method_51433(this.field_22793, ур, ux + 1, uy, 0, false);
      g.method_51433(this.field_22793, ур, ux - 1, uy, 0, false);
      g.method_51433(this.field_22793, ур, ux, uy + 1, 0, false);
      g.method_51433(this.field_22793, ур, ux, uy - 1, 0, false);
      g.method_51433(this.field_22793, ур, ux, uy, 8453920, false);
   }

   private String предыдущий(Branches.Узел n) {
      String previous = BoryaProgress.предыдущийНавык(n.id());
      Branches.Узел пред = previous.isEmpty() ? this.узел(n.ряд(), n.ст() - 1)
         : this.ветка.узлы().stream().filter(node -> node.id().equals(previous)).findFirst().orElse(null);
      return пред == null ? "" : пред.имя().toLowerCase(Locale.ROOT);
   }

   private List<FightScreen.Строка> строки(Branches.Узел n) {
      if (n.вид() == Branches.Вид.ПУСТО) {
         return List.of(
            new FightScreen.Строка(this.ветка.ряды().get(n.ряд()) + " — ступень " + n.ст(), 16777215),
            new FightScreen.Строка("Откроется позже.", 11184810)
         );
      } else {
         FightScreen.Строка как;
         if (this.вид(n) == Branches.Вид.ЕСТЬ) {
            как = new FightScreen.Строка("Взято", 5635925);
         } else if (!net.donila.friend.skills.SkillNetwork.clientAccess().allowed()) {
            как = new FightScreen.Строка(net.donila.friend.skills.SkillNetwork.clientAccess().message(), 16755200);
         } else if (!BoryaProgress.доступен(n.id())) {
            как = new FightScreen.Строка("Сначала: " + this.предыдущий(n), 9079434);
         } else {
            как = new FightScreen.Строка("Можно взять — нужно очко", 16755200);
            как.хвост = "твое";
            как.хвост2 = ". Нагибайся";
         }

         List<FightScreen.Строка> стр = new ArrayList<>(List.of(new FightScreen.Строка(n.имя(), 16777215), new FightScreen.Строка(n.что(), 11184810)));
         if (Branches.ЗАБАГОВАНЫ.contains(n.id())) {
            стр.add(new FightScreen.Строка("Пока очень забаговано", 16733525));
         }

         if (!n.место()) {
            стр.add(new FightScreen.Строка("Место в древе — не решено", 9079434));
         }

         стр.add(как);
         return стр;
      }
   }

   private void подсказка(class_332 g, Branches.Узел n, long now, float справа) {
      List<FightScreen.Строка> строки = this.строки(n);
      double τ = now - this.подсказкаС - 6000.0;

      for (FightScreen.Строка s : строки) {
         if (s.хвост != null) {
            s.шире = FightScreen.зажать(τ / 300.0, 0.0, 1.0);
            s.хвостА = плавно(FightScreen.зажать((τ - 300.0) / 2500.0, 0.0, 1.0));
            double τ2 = τ - 7800.0;
            s.шире2 = FightScreen.зажать(τ2 / 300.0, 0.0, 1.0);
            s.хвост2А = плавно(FightScreen.зажать((τ2 - 300.0) / 2500.0, 0.0, 1.0));
         }
      }

      int w = 0;

      for (FightScreen.Строка sx : строки) {
         w = Math.max(w, this.ширина(sx));
      }

      int h = строки.size() == 1 ? 8 : строки.size() * 10;
      int cx = цх(n);
      int cy = цу(n);
      int ay = cy - 12;
      boolean вправо = cx + 12 + w + 8 <= справа;
      int ox = вправо ? cx + 12 : cx - 12;
      int x = вправо ? ox + 4 : ox - w - 4;
      int y = ay - h - 4;
      double p = Math.min(1.0, (now - this.подсказкаС) / 160.0);
      double м = Math.max(0.0, сПерелётом(p));
      if (!(м < 0.01)) {
         class_4587 pose = g.method_51448();
         pose.method_22903();
         pose.method_46416(ox, ay, 400.0F);
         pose.method_22905((float)м, (float)м, 1.0F);
         pose.method_46416(-ox, -ay, 0.0F);
         class_8002.method_47946(g, x, y, w, h, 0);
         int yy = y;

         for (int i = 0; i < строки.size(); i++) {
            FightScreen.Строка sx = строки.get(i);
            int c = 0xFF000000 | sx.c;
            g.method_51433(this.field_22793, sx.t, x, yy, c, true);
            if (sx.хвост != null) {
               this.текст(g, sx.хвост, x + this.field_22793.method_1727(sx.t) + 4, yy, FightScreen.сАльфой(c, sx.хвостА));
            }

            if (sx.хвост2 != null && sx.хвост2А > 0.0) {
               int x2 = x + this.field_22793.method_1727(sx.t) + 4 + this.field_22793.method_1727(sx.хвост);
               this.текст(g, sx.хвост2, x2, yy, FightScreen.сАльфой(c, sx.хвост2А));
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, (float)sx.хвост2А);
               FightScreen.картинка(
                  g, FightScreen.ТРОЛЛЬ, x2 + this.field_22793.method_1727(sx.хвост2) + 4, yy + 4 - 6.0, FightScreen.КАРТИНКА_Ш, 12.0, 0, 0, 68, 64, 68, 64
               );
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }

            yy += 10 + (i == 0 ? 2 : 0);
         }

         pose.method_22909();
      }
   }

   private int ширина(FightScreen.Строка s) {
      int w = this.field_22793.method_1727(s.t);
      if (s.хвост != null && s.шире > 0.0) {
         w += (int)Math.round((4 + this.field_22793.method_1727(s.хвост)) * s.шире);
      }

      if (s.хвост2 != null && s.шире2 > 0.0) {
         w += (int)Math.round((this.field_22793.method_1727(s.хвост2) + 4 + FightScreen.КАРТИНКА_Ш) * s.шире2);
      }

      return w;
   }

   private void текст(class_332 g, String s, int x, int y, int argb) {
      if (argb >>> 24 >= 4) {
         g.method_51433(this.field_22793, s, x, y, argb, true);
      }
   }

   @Environment(EnvType.CLIENT)
   private static final class Ход {
      int цель;
      double от;
      double v;
      long t0 = -1L;
      boolean идёт;
   }
}
