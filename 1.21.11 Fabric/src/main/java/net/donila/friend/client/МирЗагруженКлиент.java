package net.donila.friend.client;

import net.donila.friend.entity.МирЗагружен;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public final class МирЗагруженКлиент {
   private static Object сказано;

   private МирЗагруженКлиент() {
   }

   public static void тик(class_310 игра) {
      if (игра.field_1724 == null || игра.field_1687 == null) {
         сказано = null;
      } else if (сказано != игра.field_1687 && игра.field_1755 == null && ClientPlayNetworking.canSend(МирЗагружен.TYPE)) {
         сказано = игра.field_1687;
         ClientPlayNetworking.send(new МирЗагружен());
      }
   }
}
