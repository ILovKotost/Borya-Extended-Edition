package net.donila.friend.place;

import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerLevel;

public final class ЦелитсяВБорю {
   private ЦелитсяВБорю() {
   }

   public static void register() {
      UseBlockCallback.EVENT
         .register(
            (UseBlockCallback)(игрок, мир, рука, куда) -> {
               if (!мир.isClientSide() && мир instanceof net.minecraft.server.level.ServerLevel сервер && игрок.getItemInHand(рука).getItem() instanceof net.minecraft.world.item.BlockItem) {
                  net.minecraft.core.BlockPos клетка = сервер.getBlockState(куда.getBlockPos()).canBeReplaced()
                     ? куда.getBlockPos()
                     : куда.getBlockPos().relative(куда.getDirection());

                  for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, new net.minecraft.world.phys.AABB(клетка))) {
                     боря.целишьсяВ(клетка);
                  }

                  return net.minecraft.world.InteractionResult.PASS;
               } else {
                  return net.minecraft.world.InteractionResult.PASS;
               }
            }
         );
      PlayerBlockBreakEvents.AFTER.register((After)(мир, игрок, где, что, блок) -> {
         if (мир instanceof net.minecraft.server.level.ServerLevel сервер) {
            for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, new net.minecraft.world.phys.AABB(где).inflate(2.0))) {
               боря.сломалРядом(где);
            }
         }
      });
   }
}
