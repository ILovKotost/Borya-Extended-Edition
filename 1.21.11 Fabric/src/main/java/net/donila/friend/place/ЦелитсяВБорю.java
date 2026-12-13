package net.donila.friend.place;

import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.minecraft.class_1269;
import net.minecraft.class_1747;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_3218;

public final class ЦелитсяВБорю {
   private ЦелитсяВБорю() {
   }

   public static void register() {
      UseBlockCallback.EVENT
         .register(
            (UseBlockCallback)(игрок, мир, рука, куда) -> {
               if (!мир.method_8608() && мир instanceof class_3218 сервер && игрок.method_5998(рука).method_7909() instanceof class_1747) {
                  class_2338 клетка = сервер.method_8320(куда.method_17777()).method_45474()
                     ? куда.method_17777()
                     : куда.method_17777().method_10093(куда.method_17780());

                  for (BoryaEntity боря : сервер.method_18467(BoryaEntity.class, new class_238(клетка))) {
                     боря.целишьсяВ(клетка);
                  }

                  return class_1269.field_5811;
               } else {
                  return class_1269.field_5811;
               }
            }
         );
      PlayerBlockBreakEvents.AFTER.register((After)(мир, игрок, где, что, блок) -> {
         if (мир instanceof class_3218 сервер) {
            for (BoryaEntity боря : сервер.method_18467(BoryaEntity.class, new class_238(где).method_1014(2.0))) {
               боря.сломалРядом(где);
            }
         }
      });
   }
}
