package net.donila.friend.mixin;

import net.donila.friend.home.Placed;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({net.minecraft.world.item.BlockItem.class})
public abstract class BlockItemPlacing {
   @Inject(
      method = {"place"},
      at = {@At("HEAD")}
   )
   private void mcfriend$начал(net.minecraft.world.item.context.BlockPlaceContext context, CallbackInfoReturnable<net.minecraft.world.InteractionResult> cir) {
      if (context.getPlayer() != null && !context.getLevel().isClientSide()) {
         Placed.ставитНачал();
      }
   }

   @Inject(
      method = {"place"},
      at = {@At("RETURN")}
   )
   private void mcfriend$кончил(net.minecraft.world.item.context.BlockPlaceContext context, CallbackInfoReturnable<net.minecraft.world.InteractionResult> cir) {
      if (context.getPlayer() != null && !context.getLevel().isClientSide()) {
         Placed.ставитКончил();
         if (cir.getReturnValue().consumesAction() && context.getPlayer() instanceof net.minecraft.server.level.ServerPlayer player) {
            net.donila.friend.task.SecondHome.placed(player, context.getClickedPos());
         }
      }
   }
}
