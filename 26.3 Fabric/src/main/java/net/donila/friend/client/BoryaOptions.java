package net.donila.friend.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.donila.friend.McFriend;
import net.donila.friend.skills.SkillNetwork;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
public final class BoryaOptions implements ClientModInitializer {
   private static boolean motions = true;
   private static boolean overhead = true;
   private static int blueprintLimit = net.donila.friend.blueprint.Blueprint.DEFAULT_LIMIT;
   public static int blueprintLimit() { return blueprintLimit; }
   private static boolean chatSpeech;
   private static boolean showRecall = true;
   public static boolean showRecall() { return showRecall; }
   private static boolean chatAnswers;
   private static boolean storyUi = false;
   public static boolean storyUi() { return false; }
   public static boolean chatSpeech() { return chatSpeech; }
   public static boolean chatAnswers() { return chatAnswers; }
   private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("mcfriend-appearance.properties"); }
   public static boolean motion() { return motions; }
   public static boolean overhead() { return overhead; }

   public void onInitializeClient() {
      WardrobeGuide.register();
      DialogueScreen.register();
      Properties props = new Properties();
      if (Files.exists(path())) {
         try (var stream = Files.newInputStream(path())) {
            props.load(stream);
         } catch (IOException e) {
            McFriend.LOGGER.warn("Could not read Borya appearance settings", e);
         }
      }
      try {
         blueprintLimit = Math.clamp(Integer.parseInt(props.getProperty("blueprintLimit", "512")), 1, net.donila.friend.blueprint.Blueprint.LIMIT);
      } catch (NumberFormatException ignored) {
         blueprintLimit = net.donila.friend.blueprint.Blueprint.DEFAULT_LIMIT;
      }
      motions = Boolean.parseBoolean(props.getProperty("animations", "true"));
      overhead = Boolean.parseBoolean(props.getProperty("bubbles", "true"));
      chatSpeech = Boolean.parseBoolean(props.getProperty("chatSpeech", "false"));
      chatAnswers = Boolean.parseBoolean(props.getProperty("chatAnswers", "false"));
      storyUi = false;
      showRecall = Boolean.parseBoolean(props.getProperty("showRecall", "true"));
      ClientPlayNetworking.registerGlobalReceiver(SkillNetwork.State.TYPE, (packet, ctx) -> ctx.client().execute(() -> {
         SkillNetwork.apply(packet.data());
      }));
      net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
         SkillNetwork.apply(new net.minecraft.nbt.CompoundTag());
      });
      ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
         if (screen instanceof net.minecraft.client.gui.screens.options.OptionsScreen) {
            var buttons = Screens.getWidgets(screen);
            if (buttons.stream().anyMatch(widget -> widget.getMessage().getString().equals("Настройки Бори"))) return;
            var occupied=buttons.stream().filter(widget->widget.visible).map(widget->new CenteredOptions.Rect(widget.getX(),widget.getY(),widget.getWidth(),widget.getHeight())).toList();
            var placement=CenteredOptions.place(w,h,occupied);
            if(placement!=null){
               if(placement.shiftY()!=0)for(var widget:buttons)if(widget.visible)widget.setY(widget.getY()+placement.shiftY());
               buttons.add(button("Настройки Бори",placement.x(),placement.y(),placement.width(),()->client.gui.setScreen(new Menu(screen))));
            }
         }
      });
   }

   public static boolean buy(String branch, String id) {
      if (!SkillNetwork.clientAccess().allowed()) {
         String message = SkillNetwork.clientAccess().message();
         SkillNetwork.localNotice(message);
         var player = net.minecraft.client.Minecraft.getInstance().player;
         if (player != null) player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Боря: " + message));
         return false;
      }
      if (!ClientPlayNetworking.canSend(SkillNetwork.Buy.TYPE)) return false;
      ClientPlayNetworking.send(new SkillNetwork.Buy(branch, id));
      return true;
   }

   private static net.minecraft.client.gui.components.Button button(String label, int x, int y, int width, Runnable action) {
      return WarmWidgets.button(net.minecraft.network.chat.Component.literal(label), b -> action.run()).bounds(x, y, width, 20).build();
   }

   private static void save() {
      Properties p = new Properties();
      p.setProperty("blueprintLimit", Integer.toString(blueprintLimit));
      p.setProperty("animations", Boolean.toString(motions));
      p.setProperty("bubbles", Boolean.toString(overhead));
      p.setProperty("chatSpeech", Boolean.toString(chatSpeech));
      p.setProperty("chatAnswers", Boolean.toString(chatAnswers));
      p.setProperty("storyUi", Boolean.toString(storyUi));
      p.setProperty("showRecall", Boolean.toString(showRecall));
      try (var stream = Files.newOutputStream(path())) {
         p.store(stream, "McFriend appearance");
      } catch (IOException e) {
         McFriend.LOGGER.warn("Could not save Borya appearance settings", e);
      }
   }

   private static final class BlueprintMenu extends net.minecraft.client.gui.screens.Screen {
      private final net.minecraft.client.gui.screens.Screen parent;
      private net.minecraft.client.gui.components.EditBox input;

      BlueprintMenu(net.minecraft.client.gui.screens.Screen parent) {
         super(net.minecraft.network.chat.Component.literal("Litematica"));
         this.parent = parent;
      }

      @Override
      protected void init() {
         int x = width / 2 - 90;
         int y = height / 2 - 12;
         String previous = input == null ? Integer.toString(blueprintLimit) : input.getValue();
         input = new WarmWidgets.Field(font, x, y, 180, 20, net.minecraft.network.chat.Component.literal("Лимит блоков"));
         input.setMaxLength(5);
         input.setMaxLength(5);
         input.setValue(previous);
         addRenderableWidget(input);
         var apply = button("Сохранить", x, y + 27, 180, () -> {
            blueprintLimit = parsed();
            save();
            onClose();
         });
         apply.active = parsed() > 0;
         input.setResponder(value -> apply.active = parsed() > 0);
         addRenderableWidget(apply);
      }

      @Override public void extractBackground(net.minecraft.client.gui.GuiGraphicsExtractor g,int x,int y,float dt){g.fill(0,0,width,height,0xff171310);}

      private int parsed() {
         String value = input.getValue();
         if (value.isEmpty()) return 0;
         int n = Integer.parseInt(value);
         return n <= net.donila.friend.blueprint.Blueprint.LIMIT ? n : 0;
      }

      @Override
      public void onClose() { minecraft.gui.setScreen(parent); }

      @Override
      public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor g, int x, int y, float dt) {
         super.extractRenderState(g, x, y, dt);
         g.centeredText(font, title, width / 2, 28, 0xffffff);
         g.centeredText(font, "Максимум блоков в чертеже · 1–10 000", width / 2, height / 2 - 30, 0xffffff);
      }
   }

   private abstract static class SettingsPage extends net.minecraft.client.gui.screens.Screen {
      private final net.minecraft.client.gui.screens.Screen parent;

      SettingsPage(String title, net.minecraft.client.gui.screens.Screen parent) {
         super(net.minecraft.network.chat.Component.literal(title));
         this.parent = parent;
      }

      @Override public void onClose() { minecraft.gui.setScreen(parent); }
      @Override public void extractBackground(net.minecraft.client.gui.GuiGraphicsExtractor g,int x,int y,float dt){g.fill(0,0,width,height,0xff171310);}

      @Override public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor graphics, int x, int y, float delta) {
         super.extractRenderState(graphics, x, y, delta);
         int width = Math.min(248, this.width - 8);
         int left = (this.width - width) / 2;
         BoryaUi.panel(graphics,left,7,left+width,29,0xff1d1918,0xffad8755);
         graphics.centeredText(font, title, width / 2, 14, 0xffffe4bf);
      }

      void row(String label, int n, Runnable action) {
         int width = Math.min(232, this.width - 12);
         addRenderableWidget(WarmWidgets.button(net.minecraft.network.chat.Component.literal(label),b->action.run()).bounds((this.width - width)/2,top()+n*step(),width,buttonHeight()).build());
      }

      void toggle(java.util.function.Supplier<String> label, int n, Runnable change) {
         int width = Math.min(232, this.width - 12);
         addRenderableWidget(WarmWidgets.button(net.minecraft.network.chat.Component.literal(label.get()), widget -> {
            change.run();
            widget.setMessage(net.minecraft.network.chat.Component.literal(label.get()));
            save();
         }).bounds((this.width - width) / 2, top() + n * step(), width, buttonHeight()).build());
      }

      int step() { return Math.max(9, Math.min(23,(height-36)/6)); }
      int buttonHeight() { return Math.max(8,step()-3); }
      int top() { return Math.max(31,(height-6*step())/2); }
   }

   private static final class Menu extends SettingsPage {
      Menu(net.minecraft.client.gui.screens.Screen parent) { super("Настройки Бори", parent); }
      @Override protected void init() {
         toggle(() -> "Телепортация через R: " + (showRecall ? "вкл." : "выкл."), 0, () -> showRecall = !showRecall);
         row("Скины, звуки и фразы…", 1, () -> minecraft.gui.setScreen(new EditorMenu(this)));
         row("Реплики и анимации…", 2, () -> minecraft.gui.setScreen(new SpeechMenu(this)));
         row("Настройки ИИ…", 3, () -> minecraft.gui.setScreen(new DialogueScreen.Setup(this)));
         row("Готово", 4, this::onClose);
      }
   }

   private static final class SpeechMenu extends SettingsPage {
      SpeechMenu(net.minecraft.client.gui.screens.Screen parent) { super("Реплики и анимации", parent); }
      @Override protected void init() {
         toggle(() -> "Плавные анимации: " + (motions ? "вкл." : "выкл."), 0, () -> motions = !motions);
         toggle(() -> "Реплики над головой: " + (overhead ? "вкл." : "выкл."), 1, () -> overhead = !overhead);
         toggle(() -> "Реплики: " + (chatSpeech ? "чат" : "над хотбаром"), 2, () -> chatSpeech = !chatSpeech);
         toggle(() -> "Ответы: " + (chatAnswers ? "чат" : "колесо R"), 3, () -> chatAnswers = !chatAnswers);
         row("Назад", 4, this::onClose);
      }
   }

   private static final class EditorMenu extends SettingsPage {
      private String notice = "";
      EditorMenu(net.minecraft.client.gui.screens.Screen parent) { super("Гардероб Бори", parent); }
      @Override protected void init() {
         row("Редактор скина Бори", 0, () -> open("BoryaSkinScreen"));
         row("Косметика и примерочная", 1, () -> open("CosmeticScreen"));
         row("Звуки Бори", 2, () -> open("BoryaSoundScreen"));
         row("Фразы Бори", 3, () -> open("BoryaPhraseScreen"));
         row("Назад", 4, this::onClose);
      }

      private void open(String name) {
         try {
            var type = Class.forName("ru.tixyyy.boryaskineditor." + name, true, getClass().getClassLoader());
            minecraft.gui.setScreen((net.minecraft.client.gui.screens.Screen)type.getConstructor(net.minecraft.client.gui.screens.Screen.class).newInstance(this));
         } catch (ReflectiveOperationException | LinkageError e) {
            notice = "Не удалось открыть редактор. Проверь версию его JAR.";
            McFriend.LOGGER.warn("Could not open the Borya editor page {}", name, e);
         }
      }

      @Override public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor graphics, int x, int y, float delta) {
         super.extractRenderState(graphics, x, y, delta);
         if (!notice.isEmpty() && top()+5*step()+9<height) graphics.centeredText(font, font.plainSubstrByWidth(notice,Math.max(1,width-12)), width / 2, top()+5*step(), 0xffce88);
      }
   }
}
