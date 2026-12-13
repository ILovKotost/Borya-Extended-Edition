package net.donila.friend.client.skills;

public final class UpdateCake extends net.minecraft.client.gui.screens.Screen {
   static final int RIGHT_INSET = 48;
   private static final String UPDATE = "7";
   private static boolean cakeVisible = true;

   public static void registerTestCommands() {
      net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) ->
         dispatcher.register(net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal("boryacake")
            .then(net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal("show").executes(context -> {
               cakeVisible = true;
               context.getSource().sendFeedback(net.minecraft.network.chat.Component.literal("Тортик показан в меню навыков."));
               return 1;
            }))
            .then(net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal("hide").executes(context -> {
               cakeVisible = false;
               context.getSource().sendFeedback(net.minecraft.network.chat.Component.literal("Тортик скрыт."));
               return 1;
            }))));
   }
   private final net.minecraft.client.gui.screens.Screen parent;
   private final long opened = net.minecraft.util.Util.getMillis();
   private int hover = -1;
   private boolean playedOpening;
   private int selected = -1;
   private long detailOpened;
   private final Hover[] lifts;
   private record Release(String title, String icon, String summary) {}
   private static final Release[] RELEASES = {
      new Release("Походы", "compass", "Совместные походы и самостоятельная шахта."),
      new Release("Огород", "wheat", "Начало работы с грядками и урожаем."),
      new Release("Жизнь Бори", "red_bed", "Повседневные дела у дома."),
      new Release("Вода", "oak_boat", "Рыбалка, улов в мешок и два места в лодке."),
      new Release("Движение", "leather_boots", "Плавное движение, падение и настройки анимаций."),
      new Release("Пасхалка", "bell", "Реакция на быстрые приседания у кровати."),
      new Release("Команды", "paper", "Команды и справка теперь под /borya."),
      new Release("Лестницы", "ladder", "Поправлен заход на спуск."),
      new Release("Занятия", "wheat_seeds", "Экраны садовничества, животноводства и дружбы."),
      new Release("Деревья навыков", "experience_bottle", "Круглые узлы, связи и анимация открытия."),
      new Release("Оформление веток", "gold_ingot", "Фактурные рамы, медальоны и звуки."),
      new Release("Подсказки", "book", "Подписи у узлов, состояния покупки и шкалы."),
      new Release("Пиксельные спрайты", "item_frame", "Двенадцать иллюстраций для трёх веток."),
      new Release("Наведение", "golden_hoe", "Веер мотыг и закрытие подсказки при уходе курсора."),
      new Release("Основные правки", "copper_ingot", "Медь, кровати, поиск дома и пересадка культур."),
      new Release("Торт и Незер", "cake", "Праздничный торт и отдельный аддон портала."),
      new Release("Анимация торта", "golden_apple", "Яблоко и печенье разлетаются при наведении."),
      new Release("Боря без игрока", "cookie", "Реплики, жители, самостоятельная шахта и поглаживание."),
      new Release("Ремонт дома", "bricks", "Боря восстанавливает блоки после взрыва крипера."),
      new Release("Сохранение ремонта", "chest", "Очередь хранится в мире, материалы можно подобрать с земли."),
      new Release("Чертежи", "map", "Экспорт из Litematica, стройка через R, приоритет железа."),
      new Release("Дружба и навыки", "jukebox", "Обморок, опыт за наблюдение, танцы и шутка про кота."),
      new Release("Дом и грядки", "oak_door", "Двери, кровати и сундуки в схемах. Разметка грядок по углам."),
      new Release("Настройки Бори", "comparator", "Отдельная кнопка в настройках Minecraft."),
      new Release("История выпусков", "cake", "Все выпуски в дереве и плавное возвращение предметов."),
      new Release("Личный Боря", "name_tag", "Личный напарник, грядки по клеткам и новые реплики."),
      new Release("Дом и путешествия", "campfire", "Своя мебель, лагерь, порталы и заселение во второй дом."),
      new Release("Возврат и гардероб", "ender_pearl", "Телепортация через R, отдельный гардероб и улучшения интерфейса."),
      new Release("Хозяйство", "golden_hoe", "Две ветки по 10 уровней: опыт садовода и животновода."),
      new Release("За своего!", "iron_sword", "Защита хозяина, совместный бой, рыбалка и единый тёплый гардероб."),
      new Release("В планах", "spyglass", "Следующие улучшения после проверки этого выпуска.")
   };
   private static final int CURRENT = RELEASES.length - 2;

   static final class Hover {
      private long previous = -1;
      private double value;

      double step(boolean active, long now) {
         long elapsed = previous < 0 ? 0 : Math.clamp(now - previous, 0, 50);
         previous = now;
         double goal = active ? 1 : 0;
         if (!net.donila.friend.client.BoryaOptions.motion()) value = goal;
         else if (active) value = Math.min(1, value + elapsed / 190.0);
         else value = Math.max(0, value - elapsed / 220.0);
         return MineScreen.плавно(value);
      }
   }

   UpdateCake(net.minecraft.client.gui.screens.Screen parent) {
      super(net.minecraft.network.chat.Component.literal("Что нового"));
      this.parent = parent;
      this.lifts = new Hover[RELEASES.length];
      for (int i = 0; i < lifts.length; i++) lifts[i] = new Hover();
   }

   static boolean visible() {
      return cakeVisible;
   }

   static void draw(net.minecraft.client.gui.GuiGraphicsExtractor g, net.minecraft.client.gui.Font font, int x, int y, double hover) {
      float animation = (float)hover;
      if (animation > 0.01F) {
         BranchScreen.предмет(g, item("cookie"), x - 30 * animation, y + 11 * animation, .55F, -34 * animation, -6, 8, 2, 1, 1, 1, animation);
         BranchScreen.предмет(g, item("golden_apple"), x + 30 * animation, y + 11 * animation, .55F, 34 * animation, 6, 8, 2, 1, 1, 1, animation);
      }
      g.nextStratum();
      g.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, net.donila.friend.McFriend.id("skills/branch_gold_" + MineScreen.рост(hover)), x - 24, y - 24, 48, 48);
      g.nextStratum();
      int size = 38 + Math.round(2 * animation);
      MineScreen.картинка(g, net.donila.friend.McFriend.id("textures/gui/skills/update_cake.png"),
         x - size / 2.0, y - size / 2.0, size, size, 0, 0, 48, 48, 48, 48);
      g.centeredText(font, UPDATE, x + 10, y + 9, 0xffff8c);
   }

   private static net.minecraft.world.item.ItemStack item(String name) {
      return new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(name)));
   }

   @Override
   public void onClose() { minecraft.gui.setScreen(parent); }

   private static final int WIDTH = 400;
   private static final int HEIGHT = 265;
   private static final int COLUMNS = 7;

   private double scale() { return Math.min(1.0, Math.min((width - 12) / (double)WIDTH, (height - 12) / (double)HEIGHT)); }

   private static int nodeX(int index) {
      int col = index % COLUMNS;
      return -162 + (index / COLUMNS % 2 == 0 ? col : COLUMNS - 1 - col) * 54;
   }

   private static int nodeY(int index) { return -65 + index / COLUMNS * 39; }

   private int hovered(double mouseX, double mouseY) {
      double x = (mouseX - width / 2.0) / scale();
      double y = (mouseY - height / 2.0) / scale();
      for (int i = 0; i < RELEASES.length; i++) if (Math.hypot(x - nodeX(i), y - nodeY(i)) <= 18) return i;
      return -1;
   }

   @Override
   public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean repeatedClick) {
      double x = event.x();
      double y = event.y();
      int button = net.donila.friend.client.BoryaMouseButtons.screenButton(event);

      if (button != 0) return false;
      if (selected < 0 && hovered(x, y) >= 0) {
         selected = hovered(x, y);
         detailOpened = net.minecraft.util.Util.getMillis();
      } else if (selected >= 0 && (y - height / 2.0) / scale() > 88) {
         selected = -1;
      } else return false;
      minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, .75F));
      return true;
   }

   @Override
   public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor g, int x, int y, float tick) {
      long now = net.minecraft.util.Util.getMillis();
      if (!playedOpening) {
         playedOpening = true;
         SkillSounds.звук(SkillSounds.РАЙЗЕР, .35, 1);
      }
      g.fill(0, 0, width, height, 0xff171310);
      double reveal = net.donila.friend.client.BoryaOptions.motion()
         ? MineScreen.плавно(Math.clamp((now - opened) / 260.0, 0, 1)) : 1;
      if (reveal < .02) return;
      var pose = g.pose();
      pose.pushMatrix();
      pose.translate(width / 2F, height / 2F);
      float zoom = (float)(scale() * (.96 + .04 * reveal));
      pose.scale(zoom, zoom);
      net.donila.friend.client.BoryaUi.panel(g,-200,-130,200,130,0xff211b16,0xffb58955);
      var wool=net.minecraft.resources.Identifier.withDefaultNamespace("textures/block/brown_wool.png");
      for(int i=0;i<12;i++){
         int bx=-192+i*32;
         net.donila.friend.client.BoryaUi.panel(g,bx-2,-126,bx+30,-94,0xff3a291d,0xffb88a4c);
         g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, wool, bx, -124, 0f, 0f, 28, 28, 16, 16, 16, 16);
      }
      net.donila.friend.client.BoryaUi.panel(g,-104,-122,104,-97,0xff39261d,0xffd5a361);
      g.centeredText(font, selected >= 0 ? "О выпуске" : "История обновлений", 0, -112, 0xfff1dbba);
      if (selected >= 0) drawDetails(g, now);
      else drawTree(g, x, y, now);
      pose.popMatrix();
      if (selected < 0 && hover >= 0) drawTooltip(g, x, y);
   }

   private void drawTooltip(net.minecraft.client.gui.GuiGraphicsExtractor g, int x, int y) {
      Release release = RELEASES[hover];
      var lines = new java.util.ArrayList<net.minecraft.util.FormattedCharSequence>();
      lines.add(net.minecraft.network.chat.Component.literal(release.title).getVisualOrderText());
      lines.addAll(font.split(net.minecraft.network.chat.Component.literal(release.summary).withStyle(net.minecraft.ChatFormatting.GRAY),
         Math.min(210, Math.max(80, width - 32))));
      var status = hover == CURRENT ? "Текущий выпуск · Нажми" : hover > CURRENT ? "Запланировано · Нажми" : "Прошлый выпуск · Нажми";
      lines.add(net.minecraft.network.chat.Component.literal(status).withStyle(hover == CURRENT ? net.minecraft.ChatFormatting.GREEN : net.minecraft.ChatFormatting.GRAY).getVisualOrderText());
      g.setTooltipForNextFrame(font, lines, net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner.INSTANCE, x, y, false);
   }

   private void drawTree(net.minecraft.client.gui.GuiGraphicsExtractor g, int x, int y, long now) {
      for (int col = 0; col < COLUMNS; col++) {
         int texture = (col % 3 + 1) * 280;
         MineScreen.картинка(g, MineScreen.СТУПЕНИ, -196 + col * 56, -88, 56, 214, texture, 0, 216, 720, 1408, 744);
      }
      for (int i = 1; i < RELEASES.length; i++) {
         int x1 = Math.min(nodeX(i - 1), nodeX(i));
         int x2 = Math.max(nodeX(i - 1), nodeX(i));
         int y1 = nodeY(i - 1), y2 = nodeY(i);
         g.fill(x1 - 2, y1 - 2, x2 + 3, y2 + 3, 0xff151315);
         g.fill(x1, y1, x2 + 1, y2 + 1, i > CURRENT ? 0xff9a8d80 : 0xfff1e1c2);
      }
      int next = hovered(x, y);
      if (next != hover && next >= 0) SkillSounds.звук(SkillSounds.АМЕТИСТ, .35, 1.12);
      hover = next;
      for (int order = 0; order < RELEASES.length; order++) {
         int i = hover < 0 || order < hover ? order
            : order == RELEASES.length - 1 ? hover : order + 1;
         if (i == hover) g.nextStratum();
         int nx = nodeX(i), ny = nodeY(i);
         float lift = (float)lifts[i].step(i == hover, now);
         var pose = g.pose();
         pose.pushMatrix();
         pose.translate(nx, ny);
         float size = 1 + .14F * lift;
         pose.scale(size, size);
         if (i == CURRENT) {
            pose.scale(.72F, .72F);
            draw(g, font, 0, 0, lift);
         } else {
            boolean past = i < CURRENT;
            String ring = past ? "skills/fight/ring_1_0_dark" : "skills/branch_gold_" + MineScreen.рост(lift);
            if (!past) {
               g.fill(-19, -1, 19, 1, 0xffaf8b55);
               g.fill(-1, -19, 1, 19, 0xffaf8b55);
            }
            MineScreen.спрайт(g, net.donila.friend.McFriend.id(ring), -17, -17, 34, 34);
            g.item(item(RELEASES[i].icon), -8, -8);
         }
         pose.popMatrix();
      }
   }

   private void drawDetails(net.minecraft.client.gui.GuiGraphicsExtractor g, long now) {
      var pose = g.pose();
      pose.pushMatrix();
      double progress = net.donila.friend.client.BoryaOptions.motion() ? Math.clamp((now - detailOpened) / 210.0, 0, 1) : 1;
      pose.translate((float)(12 * (1 - MineScreen.плавно(progress))), 0);
      draw(g, font, -152, -47, 0);
      g.nextStratum();
      var release = RELEASES[selected];
      g.centeredText(font, release.title, 15, -70, 0xffffdfad);
      int row = -47;
      var notes = selected == CURRENT ? java.util.List.of(
         "Личный Боря защищает хозяина и помогает в бою при достаточной дружбе.",
         "Рыбалка учитывает чары и прекращается при переполнении мешка.",
         "Животноводство повторяет маршрут к отошедшим животным.",
         "Тёплый гардероб, круглые панели и новая шапка истории."
      ) : selected>CURRENT ? java.util.List.of(
         "Рыбалка: настоящий поплавок, леска и более естественная анимация.",
         "Хозяйство: распределение грядок и продукты новых культур.",
         "Мультиплеер: настройки правил защиты владельца на сервере.",
         "Поведение: проверка маршрутов и нагрузок в больших поселениях."
      ) : java.util.List.of(release.summary);
      for (String note : notes) {
         for (var line : font.split(net.minecraft.network.chat.Component.literal("• " + note), 294)) {
            g.text(font, line, -115, row, 0xfff9efe0, true);
            row += 11;
         }
         row += 5;
      }
      pose.popMatrix();
      g.centeredText(font, "‹ К истории", 0, 107, 0xffe3bb75);
   }
}
