package net.donila.friend.client;

import net.donila.friend.client.okno.ОкноБориКлиент;
import net.donila.friend.client.skills.SkillsScreen;
import net.donila.friend.client.wheel.WheelScreen;
import net.donila.friend.debug.BoxReport;
import net.donila.friend.debug.ChiselMode;
import net.donila.friend.debug.HoldKeys;
import net.donila.friend.debug.PathReport;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.TraceMode;
import net.donila.friend.entity.BoryaBag;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.face.Peepers;
import net.donila.friend.home.BoryaBeds;
import net.donila.friend.home.HomeZones;
import net.donila.friend.home.PlacedMarks;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.ОкноШахты;
import net.donila.friend.task.ВерстакПоказ;
import net.donila.friend.wheel.WheelAsk;
import net.donila.friend.wheel.WheelShow;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2561;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3929;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3675.class_307;

@Environment(EnvType.CLIENT)
public class McFriendClient implements ClientModInitializer {
   public static final class_304.class_11900 KEY_CATEGORY =
      class_304.class_11900.method_74698(net.donila.friend.McFriend.id("controls"));
   private static class_304 toggleEyes;
   private static class_304 togglePaths;
   private static class_304 toggleRoute;
   private static class_304 togglePlaced;
   private static class_304 openSkills;
   private static class_304 openWheel;
   private static class_304 openMark;

   public void onInitializeClient() {
      net.donila.friend.client.skills.UpdateCake.registerTestCommands();
      BlueprintScreen.register();
      EntityRendererRegistry.register(ModEntities.FRIEND, FriendRenderer::new);
      EntityRendererRegistry.register(ModEntities.WALKER, WalkerRenderer::new);
      EntityRendererRegistry.register(ModEntities.BORYA, BoryaRenderer::new);
      EntityRendererRegistry.register(ModEntities.BOBBER,BoryaBobberRenderer::new);
      class_3929.method_17542(BoryaBag.ТИП, BoryaBagScreen::new);
      EntityRendererRegistry.register(Peepers.PEEPER, PeeperRenderer::new);
      if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
         toggleEyes = KeyBindingHelper.registerKeyBinding(new class_304("key.mcfriend.toggle_eyes", 295, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
         togglePaths = KeyBindingHelper.registerKeyBinding(new class_304("key.mcfriend.toggle_paths", 296, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
         toggleRoute = KeyBindingHelper.registerKeyBinding(new class_304("key.mcfriend.toggle_route", 297, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
         togglePlaced = KeyBindingHelper.registerKeyBinding(new class_304("key.mcfriend.toggle_placed", 298, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
      }

      openSkills = KeyBindingHelper.registerKeyBinding(new class_304("key.mcfriend.skills", 75, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
      SkillsScreen.клавиша = openSkills;
      openWheel = KeyBindingHelper.registerKeyBinding(new class_304("key.mcfriend.wheel", 82, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
      WheelScreen.клавиша = openWheel;
      ПроверкаКлиент.register();
      openMark = KeyBindingHelper.registerKeyBinding(new class_304("key.mcfriend.mark", 66, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
      ОкноБориКлиент.register();
      ClientPlayNetworking.registerGlobalReceiver(ОкноШахты.TYPE, (payload, context) -> context.client().execute(() -> SkillsScreen.шахтуСразу = true));
      ClientPlayNetworking.registerGlobalReceiver(WheelShow.TYPE, (payload, context) -> context.client().execute(() -> {
         if (context.client().field_1755 == null) {
            if (BoryaOptions.chatAnswers()) {
               var chat = context.client().field_1705.method_1743();
               chat.method_1812(class_2561.method_43470(payload.вопрос()));
               for (var answer : payload.ответы()) {
                  if (!answer.можно() || answer.папкаЛи() || !answer.id().matches("[\\p{L}0-9_:]+")) continue;
                  var text = class_2561.method_43470("[" + answer.текст() + "]").method_27692(net.minecraft.class_124.field_1054);
                  text.method_10862(text.method_10866().method_10958(
                     new net.minecraft.class_2558.class_10609(
                        "/borya reply \"" + answer.id() + "\" " + payload.кровать())));
                  chat.method_1812(text);
               }
            } else {
               context.client().method_1507(new WheelScreen(payload));
            }
         }
      }));
      ClientPlayNetworking.registerGlobalReceiver(PathReport.TYPE, (payload, context) -> PathDebugRenderer.accept(payload));
      ClientPlayNetworking.registerGlobalReceiver(RouteReport.TYPE, (payload, context) -> RouteDebugRenderer.accept(payload));
      ClientPlayNetworking.registerGlobalReceiver(ChiselMode.TYPE, (payload, context) -> context.client().execute(() -> ChiselRenderer.showing(payload.on())));
      ClientPlayNetworking.registerGlobalReceiver(
         TraceMode.TYPE, (payload, context) -> context.client().execute(() -> Tracer.set(context.client(), payload.on()))
      );
      ClientPlayNetworking.registerGlobalReceiver(BoxReport.TYPE, (payload, context) -> context.client().execute(() -> BoxRenderer.accept(payload)));
      ClientPlayNetworking.registerGlobalReceiver(PlacedMarks.TYPE, (payload, context) -> context.client().execute(() -> PlacedRenderer.accept(payload)));
      ClientPlayNetworking.registerGlobalReceiver(BoryaBeds.TYPE, (payload, context) -> context.client().execute(() -> BedPawRenderer.accept(payload)));
      ClientPlayNetworking.registerGlobalReceiver(
         ВерстакПоказ.TYPE, (payload, context) -> context.client().execute(() -> ВерстакПризрак.показ(payload.on(), payload.печка()))
      );
      ClientPlayNetworking.registerGlobalReceiver(HomeZones.TYPE, (payload, context) -> context.client().execute(() -> PlacedRenderer.accept(payload)));
      ClientPlayNetworking.registerGlobalReceiver(HoldKeys.TYPE, (payload, context) -> {
         class_310 client = class_310.method_1551();
         client.field_1690.field_1894.method_23481(payload.forward());
         client.field_1690.field_1867.method_23481(payload.sprint());
         client.field_1690.field_1903.method_23481(payload.jump());
         if (client.field_1724 != null) {
            client.field_1724.method_5728(payload.sprint());
         }
      });
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, client) -> {
         ServerSkinTextures.clear();
         PathDebugRenderer.forget();
         RouteDebugRenderer.forget();
         BoxRenderer.forget();
         PlacedRenderer.forget();
         BedPawRenderer.forget();
         ВерстакПризрак.forget();
         client.field_1690.field_1894.method_23481(false);
         client.field_1690.field_1867.method_23481(false);
         client.field_1690.field_1903.method_23481(false);
      });
      ClientTickEvents.END_CLIENT_TICK.register(Bubbles::слушать);
      ClientTickEvents.END_CLIENT_TICK.register(МирЗагруженКлиент::тик);
      КамераПовтора.init();
      HudRenderCallback.EVENT.register((HudRenderCallback)(холст, доля) -> BubbleHud.draw(холст));
      ClientTickEvents.END_CLIENT_TICK
         .register(
            (EndTick)client -> {
               WalkerWatch.tick(client);
               Tracer.tick(client);
               boolean можно = SkillsScreen.можноОткрыть(client);

               while (openSkills.method_1436()) {
                  if (можно && client.field_1755 == null) {
                     client.method_1507(new SkillsScreen());
                  }
               }

               if (client.field_1755 == null && client.field_1724 != null) {
                  MineProgress.вИгре();
               }

               if (SkillsScreen.шахтуСразу && client.field_1724 != null) {
                  if (client.field_1755 == null) {
                     client.method_1507(new SkillsScreen());
                  } else if (client.field_1755 instanceof SkillsScreen главный) {
                     главный.шахтуЕслиМожно();
                  }
               }

               while (openMark.method_1436()) {
                  if (client.field_1755 == null && client.field_1724 != null) {
                     MarkScreen.открыть(client);
                  }
               }

               boolean колесоМожно = WheelScreen.можноОткрыть(client);

               while (openWheel.method_1436()) {
                  if (колесоМожно && client.field_1755 == null && client.field_1724 != null) {
                     long смотрю = client.field_1765 instanceof class_3965 блок && блок.method_17783() == class_240.field_1332
                        ? блок.method_17777().method_10063()
                        : Long.MIN_VALUE;
                     ClientPlayNetworking.send(new WheelAsk(смотрю, BoryaOptions.showRecall()));
                  }
               }

               while (togglePlaced != null && togglePlaced.method_1436()) {
                  int режим = PlacedRenderer.toggle();
                  if (client.field_1724 != null) {
                     client.field_1724.method_7353(class_2561.method_43470(switch (режим) {
                        case 1 -> "[дом] поставленное игроком";
                        case 2 -> "[дом] примерная зона";
                        default -> "[дом] скрыто";
                     }), true);
                  }
               }

               PlacedRenderer.tick(client);

               while (toggleRoute != null && toggleRoute.method_1436()) {
                  int mode = RouteDebugRenderer.cycle();
                  FaceLayer.lasers(mode != 0);
                  if (client.field_1724 != null) {
                     client.field_1724.method_7353(class_2561.method_43470(switch (mode) {
                        case 1 -> "[маршрут] плитки";
                        case 2 -> "[маршрут] плитки с номерами";
                        default -> "[маршрут] выключено";
                     }), true);
                  }
               }

               while (togglePaths != null && togglePaths.method_1436()) {
                  PathDebugRenderer.toggle();
                  if (client.field_1724 != null) {
                     client.field_1724
                        .method_7353(class_2561.method_43470(PathDebugRenderer.isEnabled() ? "[маршруты] показ включён" : "[маршруты] показ выключен"), true);
                  }
               }

               while (toggleEyes != null && toggleEyes.method_1436()) {
                  EyesDebugRenderer.toggle();
                  if (client.field_1724 != null) {
                     client.field_1724
                        .method_7353(
                           class_2561.method_43470(EyesDebugRenderer.isEnabled() ? "[глаза] показ фильтров включён" : "[глаза] показ фильтров выключен"), true
                        );
                  }
               }
            }
         );
      WorldRenderEvents.AFTER_ENTITIES.register(FrameMeter::frame);
      WorldRenderEvents.AFTER_ENTITIES.register(ChiselRenderer::render);
      WorldRenderEvents.AFTER_ENTITIES.register(EyesDebugRenderer::render);
      WorldRenderEvents.AFTER_ENTITIES.register(PathDebugRenderer::render);
      WorldRenderEvents.AFTER_ENTITIES.register(BoxRenderer::render);
      WorldRenderEvents.AFTER_ENTITIES.register(RouteDebugRenderer::render);
      WorldRenderEvents.AFTER_ENTITIES.register(PlacedRenderer::render);
      WorldRenderEvents.AFTER_ENTITIES.register(BedPawRenderer::render);
      WorldRenderEvents.AFTER_ENTITIES.register(ВерстакПризрак::render);
   }
}
