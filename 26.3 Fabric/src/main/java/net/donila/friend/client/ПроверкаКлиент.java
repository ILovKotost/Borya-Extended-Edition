package net.donila.friend.client;

import java.io.IOException;
import java.util.function.Function;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Проверка;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents.AfterKeyPress;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;
import com.mojang.blaze3d.platform.InputConstants.Type;

@Environment(EnvType.CLIENT)
public final class ПроверкаКлиент {
   private static net.minecraft.client.KeyMapping клавиша;
   private static int вошёлТиков = -1;
   private static final int ДАТЬ_ПРОГРУЗИТЬСЯ = 40;
   private static boolean удалитьУход;
   private static int удалитьЧерез;

   private ПроверкаКлиент() {
   }

   public static void register() {
      if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
         клавиша = KeyMappingHelper.registerKeyMapping(new net.minecraft.client.KeyMapping("key.mcfriend.check", com.mojang.blaze3d.platform.InputConstants.KEY_O, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
         ClientTickEvents.END_CLIENT_TICK.register(ПроверкаКлиент::тик);
         ScreenEvents.AFTER_INIT.register((AfterInit)(игра, экран, ширина, высота) -> {
            if (экран instanceof net.minecraft.client.gui.screens.TitleScreen) {
               ScreenKeyboardEvents.afterKeyPress(экран).register((AfterKeyPress)(э, event) -> {
                  if (клавиша.matches(event) && игра.gui.screen() == э) {
                     if (игра.hasControlDown() && игра.hasShiftDown()) {
                        открытьУход(игра);
                     } else {
                        открыть(игра);
                     }
                  }
               });
            }
         });
      }
   }

   private static void тик(net.minecraft.client.Minecraft игра) {
      net.minecraft.client.server.IntegratedServer идёт = игра.getSingleplayerServer();
      if (идёт != null && Проверка.мусорный(идёт)) {
         удалитьУход = true;
      }

      if (удалитьУход && идёт == null && игра.gui.screen() instanceof net.minecraft.client.gui.screens.TitleScreen && --удалитьЧерез <= 0) {
         удалитьЧерез = 20;
         удалитьУход = !удалитьМирУхода(игра);
      }

      while (клавиша.consumeClick()) {
         if (игра.gui.screen() == null && игра.player != null) {
            поставить(игра, игра.hasShiftDown());
         }
      }

      if (вошёлТиков >= 0 && игра.player != null && игра.gui.screen() == null && ++вошёлТиков >= 40) {
         вошёлТиков = -1;
         поставить(игра, false);
      }
   }

   private static void поставить(net.minecraft.client.Minecraft игра, boolean дальше) {
      net.minecraft.client.server.IntegratedServer сервер = игра.getSingleplayerServer();
      if (сервер != null) {
         сервер.execute(() -> Проверка.клавиша(сервер, дальше));
      }
   }

   private static void открытьУход(net.minecraft.client.Minecraft игра) {
      if (удалитьМирУхода(игра)) {
         вошёлТиков = 0;
         net.minecraft.world.level.LevelSettings настройки = new net.minecraft.world.level.LevelSettings(
            "Боря: проверка ухода", net.minecraft.world.level.GameType.SURVIVAL, new net.minecraft.world.level.LevelSettings.DifficultySettings(net.minecraft.world.Difficulty.NORMAL, false, false), true, net.minecraft.world.level.WorldDataConfiguration.DEFAULT
         );
         Function<net.minecraft.core.HolderLookup.Provider, net.minecraft.world.level.levelgen.WorldDimensions> измерения = net.minecraft.world.level.levelgen.presets.WorldPresets::createNormalWorldDimensions;
         игра.createWorldOpenFlows().createFreshLevel("borya-uhod-proverka", настройки, new net.minecraft.world.level.levelgen.WorldOptions(20261031L, true, false), измерения, new net.minecraft.client.gui.screens.TitleScreen());
      }
   }

   private static boolean удалитьМирУхода(net.minecraft.client.Minecraft игра) {
      if (!игра.getLevelSource().levelExists("borya-uhod-proverka")) {
         return true;
      } else {
         try {
            net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess доступ = игра.getLevelSource().createAccess("borya-uhod-proverka");

            boolean var2;
            try {
               доступ.deleteLevel();
               McFriend.LOGGER.info("ПРОВЕРКА | мусорный мир «{}» удалён", "Боря: проверка ухода");
               var2 = true;
            } catch (Throwable var5) {
               if (доступ != null) {
                  try {
                     доступ.close();
                  } catch (Throwable var4) {
                     var5.addSuppressed(var4);
                  }
               }

               throw var5;
            }

            if (доступ != null) {
               доступ.close();
            }

            return var2;
         } catch (RuntimeException | IOException var6) {
            McFriend.LOGGER.warn("ПРОВЕРКА | мусорный мир «{}» не удалил: {}", "Боря: проверка ухода", var6.toString());
            return false;
         }
      }
   }

   private static void открыть(net.minecraft.client.Minecraft игра) {
      вошёлТиков = 0;
      if (игра.getLevelSource().levelExists("Проверка")) {
         игра.createWorldOpenFlows().openWorld("Проверка", () -> игра.gui.setScreen(new net.minecraft.client.gui.screens.TitleScreen()));
      } else {
         net.minecraft.world.level.LevelSettings настройки = new net.minecraft.world.level.LevelSettings("Проверка", net.minecraft.world.level.GameType.SURVIVAL, new net.minecraft.world.level.LevelSettings.DifficultySettings(net.minecraft.world.Difficulty.NORMAL, false, false), true, net.minecraft.world.level.WorldDataConfiguration.DEFAULT);
         Function<net.minecraft.core.HolderLookup.Provider, net.minecraft.world.level.levelgen.WorldDimensions> измерения = net.minecraft.world.level.levelgen.presets.WorldPresets::createNormalWorldDimensions;
         игра.createWorldOpenFlows().createFreshLevel("Проверка", настройки, new net.minecraft.world.level.levelgen.WorldOptions(20261031L, true, false), измерения, new net.minecraft.client.gui.screens.TitleScreen());
      }
   }
}
