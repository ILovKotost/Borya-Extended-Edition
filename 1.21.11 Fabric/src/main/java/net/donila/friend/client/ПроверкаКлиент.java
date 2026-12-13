package net.donila.friend.client;

import java.io.IOException;
import java.util.function.Function;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Проверка;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents.AfterKeyPress;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1132;
import net.minecraft.class_1267;
import net.minecraft.class_1928;
import net.minecraft.class_1934;
import net.minecraft.class_1940;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_5285;
import net.minecraft.class_5317;
import net.minecraft.class_5455;
import net.minecraft.class_7712;
import net.minecraft.class_7723;
import net.minecraft.class_32.class_5143;
import net.minecraft.class_3675.class_307;

@Environment(EnvType.CLIENT)
public final class ПроверкаКлиент {
   private static class_304 клавиша;
   private static int вошёлТиков = -1;
   private static final int ДАТЬ_ПРОГРУЗИТЬСЯ = 40;
   private static boolean удалитьУход;
   private static int удалитьЧерез;

   private ПроверкаКлиент() {
   }

   public static void register() {
      if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
         клавиша = KeyBindingHelper.registerKeyBinding(new class_304("key.mcfriend.check", 79, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
         ClientTickEvents.END_CLIENT_TICK.register(ПроверкаКлиент::тик);
         ScreenEvents.AFTER_INIT.register((AfterInit)(игра, экран, ширина, высота) -> {
            if (экран instanceof class_442) {
               ScreenKeyboardEvents.afterKeyPress(экран).register((AfterKeyPress)(э, event) -> {
                  if (клавиша.method_1417(event) && игра.field_1755 == э) {
                     if (игра.method_74188() && игра.method_74187()) {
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

   private static void тик(class_310 игра) {
      class_1132 идёт = игра.method_1576();
      if (идёт != null && Проверка.мусорный(идёт)) {
         удалитьУход = true;
      }

      if (удалитьУход && идёт == null && игра.field_1755 instanceof class_442 && --удалитьЧерез <= 0) {
         удалитьЧерез = 20;
         удалитьУход = !удалитьМирУхода(игра);
      }

      while (клавиша.method_1436()) {
         if (игра.field_1755 == null && игра.field_1724 != null) {
            поставить(игра, игра.method_74187());
         }
      }

      if (вошёлТиков >= 0 && игра.field_1724 != null && игра.field_1755 == null && ++вошёлТиков >= 40) {
         вошёлТиков = -1;
         поставить(игра, false);
      }
   }

   private static void поставить(class_310 игра, boolean дальше) {
      class_1132 сервер = игра.method_1576();
      if (сервер != null) {
         сервер.execute(() -> Проверка.клавиша(сервер, дальше));
      }
   }

   private static void открытьУход(class_310 игра) {
      if (удалитьМирУхода(игра)) {
         вошёлТиков = 0;
         class_1940 настройки = new class_1940(
            "Боря: проверка ухода", class_1934.field_9215, false, class_1267.field_5802, true, new class_1928(net.minecraft.class_7701.field_40183), class_7712.field_40260
         );
         Function<net.minecraft.class_7225.class_7874, class_7723> измерения = class_5317::method_41598;
         игра.method_41735().method_41895("borya-uhod-proverka", настройки, new class_5285(20261031L, true, false), измерения, new class_442());
      }
   }

   private static boolean удалитьМирУхода(class_310 игра) {
      if (!игра.method_1586().method_230("borya-uhod-proverka")) {
         return true;
      } else {
         try {
            class_5143 доступ = игра.method_1586().method_27002("borya-uhod-proverka");

            boolean var2;
            try {
               доступ.method_27015();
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

   private static void открыть(class_310 игра) {
      вошёлТиков = 0;
      if (игра.method_1586().method_230("Проверка")) {
         игра.method_41735().method_57784("Проверка", () -> игра.method_1507(new class_442()));
      } else {
         class_1940 настройки = new class_1940("Проверка", class_1934.field_9215, false, class_1267.field_5802, true, new class_1928(net.minecraft.class_7701.field_40183), class_7712.field_40260);
         Function<net.minecraft.class_7225.class_7874, class_7723> измерения = class_5317::method_41598;
         игра.method_41735().method_41895("Проверка", настройки, new class_5285(20261031L, true, false), измерения, new class_442());
      }
   }
}
