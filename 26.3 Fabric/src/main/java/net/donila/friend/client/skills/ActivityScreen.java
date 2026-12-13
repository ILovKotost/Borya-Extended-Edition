package net.donila.friend.client.skills;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.client.BoryaOptions;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.FarmRules;
import net.donila.friend.skills.FarmProgress;
import net.donila.friend.skills.SkillNetwork;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
@Environment(EnvType.CLIENT)
final class ActivityScreen extends net.minecraft.client.gui.screens.Screen {
   private static final int WIDTH = 374;
   private static final int HEIGHT = 253;
   private static final int INK = 0xFFF6ECD8;
   private static final int MUTED = 0xFFBFB4A5;
   private static final net.minecraft.resources.Identifier PLAQUE = MineScreen.ТАБЛ;
   private static final net.minecraft.resources.Identifier XP_TRACK = net.minecraft.resources.Identifier.withDefaultNamespace("hud/experience_bar_background");
   private static final net.minecraft.resources.Identifier XP_FILL = net.minecraft.resources.Identifier.withDefaultNamespace("hud/experience_bar_progress");
   private static final int[] NODE_X = {48, 117, 187, 257, 326, 187, 48, 117, 257};
   private static final int[] NODE_Y = {123, 123, 78, 78, 78, 170, 170, 170, 170};
   private static final int[] COLUMN = {1, 2, 3, 4, 5, 3, 1, 2, 4};
   private static final List<List<int[]>> LINKS = List.of(
      path(48,123,117,123),
      path(117,123,144,123,149,118,149,83,154,78,187,78),
      path(187,78,257,78), path(257,78,326,78),
      path(117,123,144,123,149,128,149,165,154,170,187,170),
      path(48,123,48,170), path(117,123,117,170), path(187,170,257,170));
   private static List<int[]> path(int... coordinates) {
      int[][] points = new int[coordinates.length / 2][2];
      for (int i = 0; i < points.length; i++) {
         points[i][0] = coordinates[2 * i];
         points[i][1] = coordinates[2 * i + 1];
      }
      return MineScreen.точкиПути(points);
   }
   private final SkillsScreen parent;
   private boolean returning;
   private int openingCue;
   private final Branch branch;
   private static final List<String> DECORATION_CORNERS = List.of("tl", "tr", "bl", "br");
   private final List<net.minecraft.world.item.ItemStack> icons;
   private final List<net.minecraft.resources.Identifier> decorations;
   private final List<net.minecraft.world.item.ItemStack> hoeFan;
   private final long opened = net.minecraft.util.Util.getMillis();
   private long changed = opened;
   private boolean keyboardInspection;
   private int mouseX;
   private int mouseY;
   private final double[] lift = new double[NODE_X.length];
   private final double[] liftFrom = new double[NODE_X.length];
   private long requested = -1;
   private int selected;
   private int hovered = -1;
   private long hoveredAt;
   private long learnedAt = -1;
   private boolean waitingForGarden;
   private float relationship;

   ActivityScreen(SkillsScreen parent, String id) {
      this(parent, switch (id) {
         case "garden" -> Branch.GARDEN;
         case "herd" -> Branch.HERD;
         case "friend" -> Branch.FRIEND;
         default -> throw new IllegalArgumentException(id);
      });
   }

   private ActivityScreen(SkillsScreen parent, Branch branch) {
      super(net.minecraft.network.chat.Component.literal(branch.title));
      this.parent = parent;
      this.branch = branch;
      String texturePrefix = "textures/gui/skills/activity/" + branch.name().toLowerCase(Locale.ROOT) + "_";
      this.decorations = DECORATION_CORNERS.stream().map(corner -> McFriend.id(texturePrefix + corner + ".png")).toList();
      this.hoeFan = branch == Branch.GARDEN ? List.of(item("stone_hoe"), item("golden_hoe")) : List.of();
      this.icons = branch.cards.stream()
         .map(card -> item(card.icon()))
         .toList();
   }

   private static net.minecraft.world.item.ItemStack item(String name) {
      return new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(name)));
   }

   @Override
   public void resize(int width, int height) {
      net.minecraft.client.Minecraft game = this.minecraft;

      parent.resize(width, height);
      super.resize(width, height);
   }

   @Override
   public void removed() {
      if (!returning) parent.отпустить();
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void onClose() {
      returning = true;
      minecraft.gui.setScreen(parent);
   }

   private float scale() {
      var window = minecraft.getWindow();
      return (float)(FightScreen.пикселейНаТочку(window,WIDTH,HEIGHT)/(double) window.getGuiScale());
   }

   private float left(float scale) {
      return (width - WIDTH * scale) / 2;
   }

   private float top(float scale) {
      return (height - HEIGHT * scale) / 2;
   }

   private int cardAt(double x, double y, long now) {
      for (int i = 0; i < branch.cards.size(); i++) {
         if (nodeReveal(i, now) > 0.5 && Math.hypot(x - NODE_X[i], y - NODE_Y[i]) <= 22) return i;
      }
      return -1;
   }

   private double nodeReveal(int index, long now) {
      if (!BoryaOptions.motion()) return 1;
      double t = Math.clamp((now - opened - MineScreen.началоКружка(COLUMN[index], index == 5 ? 1 : 0)) / 600.0, 0, 1);
      return t == 0 || t == 1 ? t : MineScreen.упруго(t, 1.25, 0.8);
   }

   private boolean showBuy() {
      return branch != Branch.FRIEND && !OpenSkills.открыт("borya", branch == Branch.GARDEN ? "сад" : "ферма");
   }

   private boolean pending(long now) {
      return requested >= 0 && now - requested < 3000;
   }

   private String farmId() { return branch == Branch.GARDEN ? "garden" : "herd"; }

   private void buy(long now) {
      if (!showBuy() || BoryaProgress.очки() < 1 || pending(now) || !SkillNetwork.clientAccess().allowed()) return;
      if (BoryaOptions.buy("borya", branch == Branch.GARDEN ? "сад" : "ферма")) {
         requested = now;
         waitingForGarden = true;
      }
   }

   private void buyNode(int index, long now) {
      if (branch == Branch.FRIEND) return;
      if (!SkillNetwork.clientAccess().allowed()) { SkillNetwork.localNotice(SkillNetwork.clientAccess().message()); return; }
      if (showBuy()) { if(index==0) buy(now); return; }
      var upgrade=FarmRules.upgrades(farmId()).get(index);
      if (FarmProgress.canBuy(farmId(),upgrade.id()) && !pending(now) && BoryaOptions.buy(farmId(),upgrade.id())) requested=now;
   }

   private void select(int index, long now) {
      if (!keyboardInspection || selected != index) {
         keyboardInspection = true;
         selected = index;
         changed = now;
      }
   }

   @Override
   public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean repeatedClick) {
      double mx = event.x();
      double my = event.y();
      int button = net.donila.friend.client.BoryaMouseButtons.screenButton(event);

      if (button != 0) return super.mouseClicked(event, repeatedClick);
      long now = net.minecraft.util.Util.getMillis();
      float scale = scale();
      double x = (mx - left(scale)) / scale;
      double y = (my - top(scale)) / scale;
      int card = cardAt(x, y, now);
      if (card >= 0) {
         keyboardInspection = false;
         selected = card;
         buyNode(card,now);
      }
      else return super.mouseClicked(event, repeatedClick);
      return true;
   }

   @Override
   public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
      int key = event.key();
      int scan = event.keycode();
      int modifiers = event.modifiers();

      long now = net.minecraft.util.Util.getMillis();
      if (SkillsScreen.клавиша != null && SkillsScreen.клавиша.matches(event)) {
         onClose();
         return true;
      }
      if (key == com.mojang.blaze3d.platform.InputConstants.KEY_LEFT || key == com.mojang.blaze3d.platform.InputConstants.KEY_RIGHT || key == com.mojang.blaze3d.platform.InputConstants.KEY_TAB) {
         boolean backwards = key == com.mojang.blaze3d.platform.InputConstants.KEY_LEFT || (key == com.mojang.blaze3d.platform.InputConstants.KEY_TAB && event.hasShiftDown());
         select(Math.floorMod(selected + (backwards ? -1 : 1), branch.cards.size()), now);
         return true;
      }
      if (key == com.mojang.blaze3d.platform.InputConstants.KEY_RETURN || key == com.mojang.blaze3d.platform.InputConstants.KEY_NUMPADENTER) {
         buyNode(selected,now);
         return true;
      }
      return super.keyPressed(event);
   }

   @Override
   public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor g, int mx, int my, float dt) {
      long now = net.minecraft.util.Util.getMillis();
      double t = BoryaOptions.motion() ? now - opened : Double.POSITIVE_INFINITY;
      MineScreen.фон(g, dt, MineScreen.плавно(Math.clamp(t / 300.0, 0, 1)),
         parent, width, height);
      openingSounds(t);
      float scale = scale();
      float x0 = left(scale);
      float y0 = top(scale);
      double x = (mx - x0) / scale;
      double y = (my - y0) / scale;
      int card = cardAt(x, y, now);
      updateTooltipPointer(mx, my);
      if (card != hovered) {
         System.arraycopy(lift, 0, liftFrom, 0, lift.length);
         hovered = card;
         hoveredAt = now;
         if (card >= 0) SkillSounds.звук((net.minecraft.sounds.SoundEvent)net.minecraft.sounds.SoundEvents.NOTE_BLOCK_HAT.value(), 0.15, 1.6);
      }

      if (waitingForGarden && !showBuy()) {
         waitingForGarden = false;
         learnedAt = now;
         SkillSounds.звук(SkillSounds.АМЕТИСТ, 0.25, 1.15);
      }
      for (int i = 0; i < lift.length; i++) {
         boolean active = hovered == i;
         double progress = Math.clamp((now - hoveredAt) / (active ? 160.0 : 120.0), 0, 1);
         lift[i] = MineScreen.hoverAmount(liftFrom[i], active, progress);
      }

      var pose = g.pose();
      pose.pushMatrix();
      pose.translate(x0, y0);
      pose.scale(scale, scale);
      
      
      double[] half = MineScreen.размерОкна(t);
      if (t < 320) {
         drawFrame(g, half);
         pose.popMatrix();
         
         return;
      }
      paintInterior(g, t);
      drawDecorations(g, t);
      drawFrame(g, half);
      int titleWidth = Math.max(96, font.width(branch.title) + 26);
      FightScreen.картинка(g, PLAQUE, (WIDTH-titleWidth)/2.0, 0, titleWidth, 26, 0, 0, 144, 26, 144, 26);
      center(g, branch.title, WIDTH / 2, 9, INK);
      relationship = branch == Branch.FRIEND ? nearbyRelationship(minecraft) : -1;
      String meter = branch == Branch.FRIEND ? headerValue(branch,relationship) : showBuy() ? "Нажми первый узел · 1 очко Бори" :
         Integer.toString(FarmProgress.level(farmId()));
      if (branch != Branch.FRIEND && showBuy() && !SkillNetwork.clientAccess().allowed()) meter = SkillNetwork.clientAccess().message();
      center(g, meter, WIDTH / 2, 32, 0xFF80FF20);
      drawMeter(g);
      if (branch != Branch.FRIEND && !showBuy() && FarmProgress.points(farmId()) > 0) {
         String points = "Очки: " + FarmProgress.points(farmId());
         g.text(font,points,355-font.width(points),41,0xFF80FF20,true);
      }

      drawLinks(g, now);
      for (int i = 0; i < branch.cards.size(); i++) drawNode(g, i, now);
      g.nextStratum();

      if (branch != Branch.FRIEND) {
         String notice = SkillNetwork.clientNotice();
         if (!notice.isEmpty()) center(g, notice, WIDTH / 2, HEIGHT - 13, 0xFFFFDA7E);
      }
      int tooltip = tooltipNode();
      if (tooltip >= 0) drawDetails(g, tooltip, now);
      pose.popMatrix();
      
   }

   private void drawMeter(net.minecraft.client.gui.GuiGraphicsExtractor g) {
      g.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, XP_TRACK, 96, 43, 182, 5);
      double progress = switch (branch) {
         case GARDEN -> FarmProgress.fraction("garden");
         case HERD -> FarmProgress.fraction("herd");
         case FRIEND -> relationship / 10.0;
      };
      int filled = (int)Math.round(182 * Math.clamp(progress, 0, 1));
      if (filled > 0) g.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, XP_FILL, 182, 5, 0, 0, 96, 43, filled, 5);
   }

   private void openingSounds(double elapsed) {
      if (openingCue == 0) {
         SkillSounds.звук(net.minecraft.sounds.SoundEvents.VAULT_OPEN_SHUTTER, 0.25, 1.0);
         openingCue++;
      }
      if (openingCue == 1 && elapsed >= 250) {
         SkillSounds.звук(net.minecraft.sounds.SoundEvents.ITEM_PICKUP, 0.15, 0.8);
         openingCue = Double.isInfinite(elapsed) ? 7 : 2;
      }
      while (openingCue >= 2 && openingCue < 7 && elapsed >= 420 + (openingCue - 2) * 80) {
         SkillSounds.звук(net.minecraft.sounds.SoundEvents.ITEM_PICKUP, 0.05, 1.0 + (openingCue - 2) * 0.1);
         openingCue++;
      }
   }

   private void drawFrame(net.minecraft.client.gui.GuiGraphicsExtractor g, double[] half) {
      double x = WIDTH / 2.0 - half[0] + 2;
      double y = HEIGHT / 2.0 - half[1];
      double w = half[0] * 2 - 4;
      double h = half[1] * 2;
      if (half[1] != 125 || half[0] != 188) {
         g.fill((int)x + 3, (int)y + 3, (int)(x + w) - 3, (int)(y + h) - 3, 0xFF111417);
      }
      int[] u = {0, 13, 367, 380};
      int[] v = {0, 13, 241, 254};
      double[] dx = {x, x + 13, x + w - 13, x + w};
      double[] dy = {y, y + 13, y + h - 13, y + h};
      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 3; col++) {
            if (row == 1 && col == 1) continue;
            MineScreen.картинка(g, MineScreen.РАМКА, dx[col], dy[row], dx[col + 1] - dx[col], dy[row + 1] - dy[row],
               u[col], v[row], u[col + 1] - u[col], v[row + 1] - v[row], 380, 254);
         }
      }
      MineScreen.drawCorners(g, x, y, w, h);
   }

   private void paintInterior(net.minecraft.client.gui.GuiGraphicsExtractor g, double elapsed) {
      g.fill(10, 12, 364, 242, 0xFF111417);
      MineScreen.картинка(g, MineScreen.ШАПКА, 10, 12, 354, 40, 127, 0, 354, 40, 608, 40);
      for (int i = 0; i < branch.fabric.length; i++) {
         double alpha = MineScreen.плавно(Math.clamp((elapsed - 330 - i * 70) / 180, 0, 1));
         MineScreen.цвет(0.86, 0.86, 0.86, alpha);
         int u = branch.fabric[i] * 280;
         MineScreen.картинка(g, MineScreen.СТУПЕНИ, 12 + i * 70, 52, 70, 120, u, 0, 280, 480, 1408, 744);
         MineScreen.картинка(g, MineScreen.СТУПЕНИ, 12 + i * 70, 172, 70, 67, u, 192, 280, 268, 1408, 744);
      }
      MineScreen.сброситьЦвет();
   }

   private void drawDecorations(net.minecraft.client.gui.GuiGraphicsExtractor g, double elapsed) {
      for (int i = 0; i < decorations.size(); i++) {
         boolean top = i < 2;
         int width = top ? 48 : 56;
         int height = top ? 24 : 48;
         int inset = top ? 29 : 24;
         int x = i % 2 == 0 ? inset : WIDTH - inset - width;
         int y = top ? 16 : 187;
         double alpha = MineScreen.плавно(Math.clamp((elapsed - (top ? 330 : 570)) / 180, 0, 1));
         MineScreen.цвет(1, 1, 1, alpha);
         MineScreen.картинка(g, decorations.get(i), x, y, width, height, 0, 0, width, height, width, height);
      }
      MineScreen.сброситьЦвет();
   }

   private void drawLinks(net.minecraft.client.gui.GuiGraphicsExtractor g, long now) {
      g.nextStratum();
      {
         for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < branch.cards.size() - 1; i++) {
               var points = LINKS.get(i);
               int count = (int)Math.ceil(Math.clamp(nodeReveal(i + 1, now), 0, 1) * points.size());
               for (int j = 0; j < count; j++) {
                  int[] point = points.get(j);
                  int x = point[0], y = point[1];
                  if (pass == 0) g.fill(x - 1, y - 1, x + 2, y + 2, 0xC7000000);
                  else g.fill(x, y, x + 1, y + 1, hovered == i + 1 ? branch.accent : 0xFFF1E4CD);
               }
            }
         }
      }
      g.nextStratum();
   }

   static float nearbyRelationship(net.minecraft.client.Minecraft client) {
      var player = client.player;
      if (player == null) return -1;
      return player.level().getEntitiesOfClass(BoryaEntity.class, player.getBoundingBox().inflate(24),
            borya -> borya.isAlive() && borya.distanceToSqr(player) <= 576)
         .stream().min(Comparator.comparingDouble(borya -> borya.distanceToSqr(player)))
         .map(BoryaEntity::relationship).orElse(-1F);
   }

   static String branchValue(String id, net.minecraft.client.Minecraft client) {
      return switch (id) {
         case "garden" -> headerValue(Branch.GARDEN, -1);
         case "herd" -> headerValue(Branch.HERD, -1);
         case "friend" -> headerValue(Branch.FRIEND, nearbyRelationship(client));
         default -> throw new IllegalArgumentException(id);
      };
   }

   private static String headerValue(Branch branch, float relationship) {
      return switch (branch) {
         case GARDEN -> Integer.toString(FarmProgress.level("garden"));
         case HERD -> Integer.toString(FarmProgress.level("herd"));
         case FRIEND -> relationship < 0 ? "—" : String.format(Locale.ROOT, "%.1f", relationship).replaceFirst("\\.0$", "");
      };
   }

   private void drawNode(net.minecraft.client.gui.GuiGraphicsExtractor g, int index, long now) {
      double reveal = nodeReveal(index, now);
      if (reveal <= 0.01) return;
      float f = BoryaOptions.motion() ? (float)lift[index] : 0;
      boolean focused = index == tooltipNode();
      int frame = MineScreen.рост(f);
      int x = NODE_X[index];
      int y = NODE_Y[index];
      var pose = g.pose();
      pose.pushMatrix();
      pose.translate(x, y + (float)(12 * (1 - reveal)) - 2 * f);
      double unlock = index == 0 && learnedAt >= 0 && BoryaOptions.motion() ? (now - learnedAt) / 440.0 : 1;
      float bounce = unlock >= 0 && unlock < 1 ? (float)(Math.sin(Math.PI * unlock) * 0.22) : 0;
      float size = (float)reveal + bounce;
      pose.scale(size, size);
      String ring = "skills/fight/ring_" + COLUMN[index] + "_" + frame;
      boolean purchased=branch!=Branch.FRIEND && FarmProgress.has(farmId(),FarmRules.upgrades(farmId()).get(index).id());
      boolean available=branch!=Branch.FRIEND && SkillNetwork.clientAccess().allowed() && (showBuy() ? index==0&&BoryaProgress.очки()>0 : FarmProgress.canBuy(farmId(),FarmRules.upgrades(farmId()).get(index).id()));
      boolean locked = branch == Branch.FRIEND ? nearbyRelationship(minecraft) < trustRequired(index) : !purchased&&!available;
      MineScreen.спрайт(g, McFriend.id(ring + (locked ? "_dark" : "")), -24, -24, 48, 48);
      if (focused) {
         MineScreen.цвет(1, 1, 1, 0.16);
         MineScreen.спрайт(g, McFriend.id(ring + "_white"), -24, -24, 48, 48);
         MineScreen.сброситьЦвет();
      }
      g.nextStratum();
      float iconScale = 0.84F * (1.0F + 0.12F * f);
      float iconY = -2 - Math.max(0, f);
      if (branch == Branch.GARDEN && index == 1 && f > 0.001F) {
         float alpha = Math.clamp(f * 4.0F, 0, 1);
         for (int i = 0; i < hoeFan.size(); i++) {
            float angle = (i == 0 ? -38 : 38) * f;
            BranchScreen.предмет(g, hoeFan.get(i), 0, iconY, iconScale, angle, -11, 13, 0, 1, 1, 1, alpha);
         }
      }
      BranchScreen.предмет(g, icons.get(index), 0, iconY, iconScale, 0, -11, 13, 4, 1, 1, 1, 1);
      pose.popMatrix();
   }

   private void updateTooltipPointer(int x, int y) {
      if (x != mouseX || y != mouseY) keyboardInspection = false;
      mouseX = x;
      mouseY = y;
   }

   private int tooltipNode() {
      return keyboardInspection ? selected : hovered;
   }

   private static int trustRequired(int index) { return switch (index) { case 0, 1 -> 6; case 2, 3 -> 7; case 4 -> 8; default -> 9; }; }

   private void drawDetails(net.minecraft.client.gui.GuiGraphicsExtractor g, int index, long now) {
      double elapsed = now - (keyboardInspection ? changed : hoveredAt);
      double progress = BoryaOptions.motion() ? MineScreen.сПерелётом(Math.clamp(elapsed / 160, 0, 1)) : 1;
      if (progress < 0.04) return;
      Card card = branch.cards.get(index);
      String state;
      if(branch==Branch.FRIEND) state=nearbyRelationship(minecraft)>=trustRequired(index)?"Открыто":"Доверие: "+trustRequired(index);
      else if(showBuy()) {
         if(index==0) {
            card=new Card("Открыть "+(branch==Branch.GARDEN?"садоводство":"животноводство"),card.icon(),branch==Branch.GARDEN?
               "Отметь грядку палкой из меню R и назначь сундук. Дай мотыгу и семена. Отключи следование. Опыт: урожай +3, посадка и вспашка +1.":
               "Отметь Боре загон: /borya pen start и /borya pen end. Дай корм, вёдра или ножницы. Опыт: корм +6, стрижка +5, дойка +4.");
            state=BoryaProgress.очки()>0?"Изучить за 1 очко Бори":"Нужно 1 очко Бори";
         } else state="Сначала открой ветку";
      } else {
         var u=FarmRules.upgrades(farmId()).get(index);
         state=FarmProgress.has(farmId(),u.id())?"Изучено":FarmProgress.level(farmId())<u.level()?"Нужен уровень "+u.level():FarmProgress.points(farmId())<1?"Нужно 1 очко ветки":"ЛКМ: изучить за 1 очко";
      }
      if (branch != Branch.FRIEND && !SkillNetwork.clientAccess().allowed() && !state.equals("Изучено")) state = SkillNetwork.clientAccess().message();
      var lines = font.split(net.minecraft.network.chat.Component.literal(card.details()), 140);
      int width = font.width(state);
      for (net.minecraft.util.FormattedCharSequence line : lines) width = Math.max(width, font.width(line));
      width = Math.max(width, font.width(card.title()));
      int h = 24 + 10 * lines.size();
      int x = NODE_X[index] + 24;
      if (x + width > WIDTH - 12) x = NODE_X[index] - 24 - width;
      x = Math.clamp(x, 12, WIDTH - width - 12);
      int y = Math.clamp(NODE_Y[index] - h - 12, 54, HEIGHT - h - 12);
      var pose = g.pose();
      pose.pushMatrix();
      g.nextStratum();
      pose.translate(x + width / 2F, y);
      pose.scale((float)progress, (float)progress);
      pose.translate(-x - width / 2F, -y);
      net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil.extractTooltipBackground(g, x, y, width, h, null);
      g.text(font, card.title(), x, y, branch.accent, true);
      y += 12;
      for (net.minecraft.util.FormattedCharSequence line : lines) {
         g.text(font, line, x, y, MUTED, true);
         y += 10;
      }
      g.text(font, state, x, y + 2, 0xFFFFDA7E, true);
      pose.popMatrix();
   }

   private void center(net.minecraft.client.gui.GuiGraphicsExtractor g, String text, int x, int y, int color) {
      g.text(font, text, x - font.width(text) / 2, y, color, true);
   }

   private record Card(String title, String icon, String details) {}

   private static List<Card> farmCards(String branch) { return FarmRules.upgrades(branch).stream().map(u->new Card(u.title(),u.icon(),u.description())).toList(); }

   private enum Branch {
      GARDEN("Садовничество", 0xFFABD474, new int[]{0, 1, 1, 2, 1}, farmCards("garden")),
      HERD("Животноводство", 0xFFE4B36A, new int[]{0, 1, 4, 1, 4}, farmCards("herd")),
      FRIEND("Дружба", 0xFFFFA3B7, new int[]{0, 2, 3, 2, 3}, List.of(
         new Card("Доверие", "poppy",
            "Число показывает отношения ближайшего Бори. Если он далеко, подойди к нему."),
         new Card("Следование", "compass",
            "Выбери «Иди за мной» в колесе Бори (R). Для отмены выбери «Можешь не ходить за мной»."),
         new Card("Вместе на воде", "oak_boat",
            "Включи следование, сядь в обычную двухместную лодку и подожди у берега. Боря может занять второе место."),
         new Card("Прогулка", "map", "Иногда Боря сам зовёт пройтись. Ответь на приглашение, пока оно активно."),
         new Card("Рыбалка", "fishing_rod", "Дай Боре удочку и попроси его порыбачить рядом с открытой водой."),
         new Card("Отдых", "red_bed", "Когда Боря устал, дай ему отдохнуть. Спящий Боря просыпается, если его разбудить."),
         new Card("Мысли вслух", "paper", "Когда ты надолго уходишь, Боря иногда размышляет вслух или говорит с жителем поблизости."),
         new Card("Дела без тебя", "iron_pickaxe", "С навыком самостоятельной шахты и киркой Боря может сходить в знакомую шахту, пока тебя нет рядом."),
         new Card("Замена инструментов", "crafting_table", "С навыком добычи Боря крафтит замену сломанным инструментам из доступных материалов.")));

      final String title;
      final int accent;
      final int[] fabric;
      final List<Card> cards;

      Branch(String title, int accent, int[] fabric, List<Card> cards) {
         this.title = title;
         this.accent = accent;
         this.fabric = fabric;
         this.cards = cards;
      }
   }
}
