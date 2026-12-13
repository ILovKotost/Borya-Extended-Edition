package net.donila.friend.client.okno;

import net.donila.friend.McFriend;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.okno.ОкноБориМир;
import net.donila.friend.okno.ОкноБориОткрыть;
import net.donila.friend.okno.ОкноБориСостояние;
import net.donila.friend.okno.ОкноБориСущества;
import net.donila.friend.okno.ОкноБориФигура;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.screens.MenuScreens;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;

@Environment(EnvType.CLIENT)
public final class ОкноБориКлиент {
   static net.minecraft.client.KeyMapping клавиша;
   static boolean зажатаБыла;

   private ОкноБориКлиент() {
   }

   static boolean зажата(net.minecraft.client.Minecraft игра) {
      com.mojang.blaze3d.platform.InputConstants.Key кнопка = KeyMappingHelper.getBoundKeyOf(клавиша);
      return кнопка.getType() == com.mojang.blaze3d.platform.InputConstants.Type.MOUSE
         ? net.donila.friend.client.BoryaMouseButtons.down(кнопка.getValue())
         : кнопка.getValue() != com.mojang.blaze3d.platform.InputConstants.UNKNOWN.getValue() && com.mojang.blaze3d.platform.InputConstants.isKeyDown(кнопка.getValue());
   }

   public static void register() {
      net.minecraft.client.gui.screens.MenuScreens.register(ОкноБори.ТИП, ОкноБориScreen::new);
      клавиша = KeyMappingHelper.registerKeyMapping(new net.minecraft.client.KeyMapping("key.mcfriend.borya_window", com.mojang.blaze3d.platform.InputConstants.KEY_H, net.donila.friend.client.McFriendClient.KEY_CATEGORY));
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         boolean было = зажатаБыла;
         зажатаБыла = зажата(client);
         boolean щёлкнули = false;

         while (клавиша.consumeClick()) {
            щёлкнули = true;
         }

         if (щёлкнули && !было && client.gui.screen() == null && client.player != null) {
            ClientPlayNetworking.send(new ОкноБориОткрыть());
         }
      });
      ClientPlayNetworking.registerGlobalReceiver(
         ОкноБориСостояние.TYPE, (состояние, context) -> context.client().execute(() -> ОкноБориScreen.состояние = состояние)
      );
      ClientPlayNetworking.registerGlobalReceiver(ОкноБориФигура.TYPE, (фигура, context) -> context.client().execute(() -> ОкноБориScreen.фигура(фигура)));
      ClientPlayNetworking.registerGlobalReceiver(ОкноБориМир.TYPE, (мир, context) -> context.client().execute(() -> МирКопия.принять(мир)));
      ClientPlayNetworking.registerGlobalReceiver(ОкноБориСущества.TYPE, (кто, context) -> context.client().execute(() -> СуществаВОкне.принять(кто)));
   }
}
