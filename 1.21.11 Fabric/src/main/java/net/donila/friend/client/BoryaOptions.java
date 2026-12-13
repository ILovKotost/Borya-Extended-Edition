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
import net.minecraft.*;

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
         SkillNetwork.apply(new class_2487());
      });
      ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
         if (screen instanceof class_429) {
            var buttons = Screens.getButtons(screen);
            if (buttons.stream().anyMatch(widget -> widget.method_25369().getString().equals("Настройки Бори"))) return;
            var occupied=buttons.stream().filter(widget->widget.field_22764).map(widget->new CenteredOptions.Rect(widget.method_46426(),widget.method_46427(),widget.method_25368(),widget.method_25364())).toList();
            var placement=CenteredOptions.place(w,h,occupied);
            if(placement!=null){
               if(placement.shiftY()!=0)for(var widget:buttons)if(widget.field_22764)widget.method_46419(widget.method_46427()+placement.shiftY());
               buttons.add(button("Настройки Бори",placement.x(),placement.y(),placement.width(),()->client.method_1507(new Menu(screen))));
            }
         }
      });
   }

   public static boolean buy(String branch, String id) {
      if (!SkillNetwork.clientAccess().allowed()) {
         String message = SkillNetwork.clientAccess().message();
         SkillNetwork.localNotice(message);
         var player = class_310.method_1551().field_1724;
         if (player != null) player.method_7353(class_2561.method_43470("Боря: " + message), false);
         return false;
      }
      if (!ClientPlayNetworking.canSend(SkillNetwork.Buy.TYPE)) return false;
      ClientPlayNetworking.send(new SkillNetwork.Buy(branch, id));
      return true;
   }

   private static class_4185 button(String label, int x, int y, int width, Runnable action) {
      return WarmWidgets.button(class_2561.method_43470(label), b -> action.run()).method_46434(x, y, width, 20).method_46431();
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

   private static final class BlueprintMenu extends class_437 {
      private final class_437 parent;
      private class_342 input;

      BlueprintMenu(class_437 parent) {
         super(class_2561.method_43470("Litematica"));
         this.parent = parent;
      }

      @Override
      protected void method_25426() {
         int x = field_22789 / 2 - 90;
         int y = field_22790 / 2 - 12;
         String previous = input == null ? Integer.toString(blueprintLimit) : input.method_1882();
         input = new WarmWidgets.Field(field_22793, x, y, 180, 20, class_2561.method_43470("Лимит блоков"));
         input.method_1880(5);
         input.method_1890(value -> value.matches("[0-9]{0,5}"));
         input.method_1852(previous);
         method_37063(input);
         var apply = button("Сохранить", x, y + 27, 180, () -> {
            blueprintLimit = parsed();
            save();
            method_25419();
         });
         apply.field_22763 = parsed() > 0;
         input.method_1863(value -> apply.field_22763 = parsed() > 0);
         method_37063(apply);
      }

      @Override public void method_25420(class_332 g,int x,int y,float dt){g.method_25294(0,0,field_22789,field_22790,0xff171310);}

      private int parsed() {
         String value = input.method_1882();
         if (value.isEmpty()) return 0;
         int n = Integer.parseInt(value);
         return n <= net.donila.friend.blueprint.Blueprint.LIMIT ? n : 0;
      }

      @Override
      public void method_25419() { field_22787.method_1507(parent); }

      @Override
      public void method_25394(class_332 g, int x, int y, float dt) {
         super.method_25394(g, x, y, dt);
         g.method_27534(field_22793, field_22785, field_22789 / 2, 28, 0xffffff);
         g.method_25300(field_22793, "Максимум блоков в чертеже · 1–10 000", field_22789 / 2, field_22790 / 2 - 30, 0xffffff);
      }
   }

   private abstract static class SettingsPage extends class_437 {
      private final class_437 parent;

      SettingsPage(String title, class_437 parent) {
         super(class_2561.method_43470(title));
         this.parent = parent;
      }

      @Override public void method_25419() { field_22787.method_1507(parent); }
      @Override public void method_25420(class_332 g,int x,int y,float dt){g.method_25294(0,0,field_22789,field_22790,0xff171310);}

      @Override public void method_25394(class_332 graphics, int x, int y, float delta) {
         super.method_25394(graphics, x, y, delta);
         int width = Math.min(248, field_22789 - 8);
         int left = (field_22789 - width) / 2;
         BoryaUi.panel(graphics,left,7,left+width,29,0xff1d1918,0xffad8755);
         graphics.method_27534(field_22793, field_22785, field_22789 / 2, 14, 0xffffe4bf);
      }

      void row(String label, int n, Runnable action) {
         int width = Math.min(232, field_22789 - 12);
         method_37063(WarmWidgets.button(class_2561.method_43470(label),b->action.run()).method_46434((field_22789-width)/2,top()+n*step(),width,buttonHeight()).method_46431());
      }

      void toggle(java.util.function.Supplier<String> label, int n, Runnable change) {
         int width = Math.min(232, field_22789 - 12);
         method_37063(WarmWidgets.button(class_2561.method_43470(label.get()), widget -> {
            change.run();
            widget.method_25355(class_2561.method_43470(label.get()));
            save();
         }).method_46434((field_22789 - width) / 2, top() + n * step(), width, buttonHeight()).method_46431());
      }

      int step() { return Math.max(9, Math.min(23,(field_22790-36)/6)); }
      int buttonHeight() { return Math.max(8,step()-3); }
      int top() { return Math.max(31,(field_22790-6*step())/2); }
   }

   private static final class Menu extends SettingsPage {
      Menu(class_437 parent) { super("Настройки Бори", parent); }
      @Override protected void method_25426() {
         toggle(() -> "Телепортация через R: " + (showRecall ? "вкл." : "выкл."), 0, () -> showRecall = !showRecall);
         row("Скины, звуки и фразы…", 1, () -> field_22787.method_1507(new EditorMenu(this)));
         row("Реплики и анимации…", 2, () -> field_22787.method_1507(new SpeechMenu(this)));
         row("Настройки ИИ…", 3, () -> field_22787.method_1507(new DialogueScreen.Setup(this)));
         row("Готово", 4, this::method_25419);
      }
   }

   private static final class SpeechMenu extends SettingsPage {
      SpeechMenu(class_437 parent) { super("Реплики и анимации", parent); }
      @Override protected void method_25426() {
         toggle(() -> "Плавные анимации: " + (motions ? "вкл." : "выкл."), 0, () -> motions = !motions);
         toggle(() -> "Реплики над головой: " + (overhead ? "вкл." : "выкл."), 1, () -> overhead = !overhead);
         toggle(() -> "Реплики: " + (chatSpeech ? "чат" : "над хотбаром"), 2, () -> chatSpeech = !chatSpeech);
         toggle(() -> "Ответы: " + (chatAnswers ? "чат" : "колесо R"), 3, () -> chatAnswers = !chatAnswers);
         row("Назад", 4, this::method_25419);
      }
   }

   private static final class EditorMenu extends SettingsPage {
      private String notice = "";
      EditorMenu(class_437 parent) { super("Гардероб Бори", parent); }
      @Override protected void method_25426() {
         row("Редактор скина Бори", 0, () -> open("BoryaSkinScreen"));
         row("Косметика и примерочная", 1, () -> open("CosmeticScreen"));
         row("Звуки Бори", 2, () -> open("BoryaSoundScreen"));
         row("Фразы Бори", 3, () -> open("BoryaPhraseScreen"));
         row("Назад", 4, this::method_25419);
      }

      private void open(String name) {
         try {
            var type = Class.forName("ru.tixyyy.boryaskineditor." + name, true, getClass().getClassLoader());
            field_22787.method_1507((class_437)type.getConstructor(class_437.class).newInstance(this));
         } catch (ReflectiveOperationException | LinkageError e) {
            notice = "Не удалось открыть редактор. Проверь версию его JAR.";
            McFriend.LOGGER.warn("Could not open the Borya editor page {}", name, e);
         }
      }

      @Override public void method_25394(class_332 graphics, int x, int y, float delta) {
         super.method_25394(graphics, x, y, delta);
         if (!notice.isEmpty() && top()+5*step()+9<field_22790) graphics.method_25300(field_22793, field_22793.method_27523(notice,Math.max(1,field_22789-12)), field_22789 / 2, top()+5*step(), 0xffce88);
      }
   }
}
