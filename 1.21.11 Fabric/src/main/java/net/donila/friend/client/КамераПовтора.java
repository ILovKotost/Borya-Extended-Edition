package net.donila.friend.client;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public final class КамераПовтора {
   private static boolean вкл;
   private static double даль = 6.0;

   private КамераПовтора() {
   }

   public static void init() {
      net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
         net.donila.friend.debug.BoryaCommand.Camera.TYPE, (packet, ctx) -> ctx.client().execute(() -> {
            if (packet.distance() == 0.0) {
               вкл = !вкл;
            } else {
               даль = packet.distance();
               вкл = true;
            }
            var игрок = ctx.player();
            if (игрок != null) {
               игрок.method_7353(class_2561.method_43470(
                  вкл ? "Камера за Ходоком: вкл, " + (int) даль + " бл." : "Камера за Ходоком: выкл"
               ), false);
            }
         })
      );
      net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> вкл = false);
      ClientTickEvents.END_CLIENT_TICK.register(КамераПовтора::тик);
   }

   private static void тик(class_310 mc) {
      if (вкл && mc.field_1724 != null && mc.field_1687 != null) {
         class_1297 актёр = null;
         double ближе = Double.MAX_VALUE;

         for (class_1297 e : mc.field_1687.method_18112()) {
            if (e instanceof WalkerEntity && !(e instanceof BoryaEntity)) {
               double д = e.method_5858(mc.field_1724);
               if (д < ближе) {
                  ближе = д;
                  актёр = e;
               }
            }
         }

         if (актёр != null) {
            class_243 середина = актёр.method_73189().method_1031(0.0, актёр.method_17682() * 0.8, 0.0);
            class_243 глаза = середина.method_1020(mc.field_1724.method_5720().method_1021(даль));
            mc.field_1724.method_5814(глаза.field_1352, глаза.field_1351 - mc.field_1724.method_5751(), глаза.field_1350);
            mc.field_1724.method_18799(class_243.field_1353);
         }
      }
   }
}
