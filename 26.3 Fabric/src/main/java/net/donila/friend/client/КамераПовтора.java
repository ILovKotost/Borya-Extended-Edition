package net.donila.friend.client;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;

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
               игрок.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                  вкл ? "Камера за Ходоком: вкл, " + (int) даль + " бл." : "Камера за Ходоком: выкл"
               ));
            }
         })
      );
      net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> вкл = false);
      ClientTickEvents.END_CLIENT_TICK.register(КамераПовтора::тик);
   }

   private static void тик(net.minecraft.client.Minecraft mc) {
      if (вкл && mc.player != null && mc.level != null) {
         net.minecraft.world.entity.Entity актёр = null;
         double ближе = Double.MAX_VALUE;

         for (net.minecraft.world.entity.Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof WalkerEntity && !(e instanceof BoryaEntity)) {
               double д = e.distanceToSqr(mc.player);
               if (д < ближе) {
                  ближе = д;
                  актёр = e;
               }
            }
         }

         if (актёр != null) {
            net.minecraft.world.phys.Vec3 середина = актёр.position().add(0.0, актёр.getBbHeight() * 0.8, 0.0);
            net.minecraft.world.phys.Vec3 глаза = середина.subtract(mc.player.getLookAngle().scale(даль));
            mc.player.setPos(глаза.x, глаза.y - mc.player.getEyeHeight(), глаза.z);
            mc.player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
         }
      }
   }
}
