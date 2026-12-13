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
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;

@Environment(EnvType.CLIENT)
public class McFriendClient implements ClientModInitializer {
   public static final net.minecraft.client.KeyMapping.Category KEY_CATEGORY =
      net.minecraft.client.KeyMapping.Category.register(net.donila.friend.McFriend.id("controls"));
   private static net.minecraft.client.KeyMapping toggleEyes;
   private static net.minecraft.client.KeyMapping togglePaths;
   private static net.minecraft.client.KeyMapping toggleRoute;
   private static net.minecraft.client.KeyMapping togglePlaced;
   private static net.minecraft.client.KeyMapping openSkills;
   private static net.minecraft.client.KeyMapping openWheel;
   private static net.minecraft.client.KeyMapping openMark;

   public void onInitializeClient() {
      net.donila.friend.client.skills.UpdateCake.registerTestCommands();
      BlueprintScreen.register();
      EntityRendererRegistry.register(ModEntities.FRIEND, FriendRenderer::new);
      EntityRendererRegistry.register(ModEntities.WALKER, WalkerRenderer::new);
      EntityRendererRegistry.register(ModEntities.BORYA, BoryaRenderer::new);
      EntityRendererRegistry.register(ModEntities.BOBBER,BoryaBobberRenderer::new);
      net.minecraft.client.gui.screens.MenuScreens.register(BoryaBag.ТИП, BoryaBagScreen::new);
      EntityRendererRegistry.register(Peepers.PEEPER, PeeperRenderer::new);
      if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
         toggleEyes = KeyMappingHelper.registerKeyMapping(new net.minecraft.client.KeyMapping("key.mcfriend.toggle_eyes", com.mojang.blaze3d.platform.InputConstants.KEY_F6, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
         togglePaths = KeyMappingHelper.registerKeyMapping(new net.minecraft.client.KeyMapping("key.mcfriend.toggle_paths", com.mojang.blaze3d.platform.InputConstants.KEY_F7, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
         toggleRoute = KeyMappingHelper.registerKeyMapping(new net.minecraft.client.KeyMapping("key.mcfriend.toggle_route", com.mojang.blaze3d.platform.InputConstants.KEY_F8, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
         togglePlaced = KeyMappingHelper.registerKeyMapping(new net.minecraft.client.KeyMapping("key.mcfriend.toggle_placed", com.mojang.blaze3d.platform.InputConstants.KEY_F9, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
      }

      openSkills = KeyMappingHelper.registerKeyMapping(new net.minecraft.client.KeyMapping("key.mcfriend.skills", com.mojang.blaze3d.platform.InputConstants.KEY_K, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
      SkillsScreen.клавиша = openSkills;
      openWheel = KeyMappingHelper.registerKeyMapping(new net.minecraft.client.KeyMapping("key.mcfriend.wheel", com.mojang.blaze3d.platform.InputConstants.KEY_R, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
      WheelScreen.клавиша = openWheel;
      ПроверкаКлиент.register();
      openMark = KeyMappingHelper.registerKeyMapping(new net.minecraft.client.KeyMapping("key.mcfriend.mark", com.mojang.blaze3d.platform.InputConstants.KEY_B, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
      ОкноБориКлиент.register();
      ClientPlayNetworking.registerGlobalReceiver(ОкноШахты.TYPE, (payload, context) -> context.client().execute(() -> SkillsScreen.шахтуСразу = true));
      ClientPlayNetworking.registerGlobalReceiver(WheelShow.TYPE, (payload, context) -> context.client().execute(() -> {
         if (context.client().gui.screen() == null) {
            if (BoryaOptions.chatAnswers()) {
               var chat = context.client().gui.hud.getChat();
               chat.addClientSystemMessage(net.minecraft.network.chat.Component.literal(payload.вопрос()));
               for (var answer : payload.ответы()) {
                  if (!answer.можно() || answer.папкаЛи() || !answer.id().matches("[\\p{L}0-9_:]+")) continue;
                  var text = net.minecraft.network.chat.Component.literal("[" + answer.текст() + "]").withStyle(net.minecraft.ChatFormatting.YELLOW);
                  text.setStyle(text.getStyle().withClickEvent(
                     new net.minecraft.network.chat.ClickEvent.RunCommand(
                        "/borya reply \"" + answer.id() + "\" " + payload.кровать())));
                  chat.addClientSystemMessage(text);
               }
            } else {
               context.client().gui.setScreen(new WheelScreen(payload));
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
         net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
         client.options.keyUp.setDown(payload.forward());
         client.options.keySprint.setDown(payload.sprint());
         client.options.keyJump.setDown(payload.jump());
         if (client.player != null) {
            client.player.setSprinting(payload.sprint());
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
         client.options.keyUp.setDown(false);
         client.options.keySprint.setDown(false);
         client.options.keyJump.setDown(false);
      });
      ClientTickEvents.END_CLIENT_TICK.register(Bubbles::слушать);
      ClientTickEvents.END_CLIENT_TICK.register(МирЗагруженКлиент::тик);
      КамераПовтора.init();
      HudElementRegistry.attachElementAfter(net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements.CHAT, net.donila.friend.McFriend.id("dialogue_bubble"), (холст, доля) -> BubbleHud.draw(холст));
      ClientTickEvents.END_CLIENT_TICK
         .register(
            (EndTick)client -> {
               WalkerWatch.tick(client);
               Tracer.tick(client);
               boolean можно = SkillsScreen.можноОткрыть(client);

               while (openSkills.consumeClick()) {
                  if (можно && client.gui.screen() == null) {
                     client.gui.setScreen(new SkillsScreen());
                  }
               }

               if (client.gui.screen() == null && client.player != null) {
                  MineProgress.вИгре();
               }

               if (SkillsScreen.шахтуСразу && client.player != null) {
                  if (client.gui.screen() == null) {
                     client.gui.setScreen(new SkillsScreen());
                  } else if (client.gui.screen() instanceof SkillsScreen главный) {
                     главный.шахтуЕслиМожно();
                  }
               }

               while (openMark.consumeClick()) {
                  if (client.gui.screen() == null && client.player != null) {
                     MarkScreen.открыть(client);
                  }
               }

               boolean колесоМожно = WheelScreen.можноОткрыть(client);

               while (openWheel.consumeClick()) {
                  if (колесоМожно && client.gui.screen() == null && client.player != null) {
                     long смотрю = client.hitResult instanceof net.minecraft.world.phys.BlockHitResult блок && блок.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                        ? блок.getBlockPos().asLong()
                        : Long.MIN_VALUE;
                     ClientPlayNetworking.send(new WheelAsk(смотрю, BoryaOptions.showRecall()));
                  }
               }

               while (togglePlaced != null && togglePlaced.consumeClick()) {
                  int режим = PlacedRenderer.toggle();
                  if (client.player != null) {
                     client.player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(switch (режим) {
                        case 1 -> "[дом] поставленное игроком";
                        case 2 -> "[дом] примерная зона";
                        default -> "[дом] скрыто";
                     }));
                  }
               }

               PlacedRenderer.tick(client);

               while (toggleRoute != null && toggleRoute.consumeClick()) {
                  int mode = RouteDebugRenderer.cycle();
                  FaceLayer.lasers(mode != 0);
                  if (client.player != null) {
                     client.player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(switch (mode) {
                        case 1 -> "[маршрут] плитки";
                        case 2 -> "[маршрут] плитки с номерами";
                        default -> "[маршрут] выключено";
                     }));
                  }
               }

               while (togglePaths != null && togglePaths.consumeClick()) {
                  PathDebugRenderer.toggle();
                  if (client.player != null) {
                     client.player
                        .sendOverlayMessage(net.minecraft.network.chat.Component.literal(PathDebugRenderer.isEnabled() ? "[маршруты] показ включён" : "[маршруты] показ выключен"));
                  }
               }

               while (toggleEyes != null && toggleEyes.consumeClick()) {
                  EyesDebugRenderer.toggle();
                  if (client.player != null) {
                     client.player
                        .sendOverlayMessage(
                           net.minecraft.network.chat.Component.literal(EyesDebugRenderer.isEnabled() ? "[глаза] показ фильтров включён" : "[глаза] показ фильтров выключен"));
                  }
               }
            }
         );
      LevelRenderEvents.COLLECT_SUBMITS.register(FrameMeter::frame);
      LevelRenderEvents.COLLECT_SUBMITS.register(ChiselRenderer::render);
      LevelRenderEvents.COLLECT_SUBMITS.register(EyesDebugRenderer::render);
      LevelRenderEvents.COLLECT_SUBMITS.register(PathDebugRenderer::render);
      LevelRenderEvents.COLLECT_SUBMITS.register(BoxRenderer::render);
      LevelRenderEvents.COLLECT_SUBMITS.register(RouteDebugRenderer::render);
      LevelRenderEvents.COLLECT_SUBMITS.register(PlacedRenderer::render);
      LevelRenderEvents.COLLECT_SUBMITS.register(BedPawRenderer::render);
      LevelRenderEvents.COLLECT_SUBMITS.register(ВерстакПризрак::render);
   }
}
