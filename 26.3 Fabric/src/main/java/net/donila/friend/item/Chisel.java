package net.donila.friend.item;

import net.donila.friend.debug.ChiselTest;
import net.donila.friend.debug.Slice;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Item.Properties;

public class Chisel extends net.minecraft.world.item.Item {
   public Chisel(net.minecraft.world.item.Item.Properties properties) {
      super(properties);
   }

   public net.minecraft.world.InteractionResult use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
      net.minecraft.world.item.ItemStack held = player.getItemInHand(hand);
      if (!level.isClientSide()) {
         ChiselTest.toggle(player);
      }

      return net.minecraft.world.InteractionResult.SUCCESS.heldItemTransformedTo(held);
   }

   public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
      net.minecraft.world.entity.player.Player player = context.getPlayer();
      if (!context.getLevel().isClientSide() && player != null) {
         if (player.isShiftKeyDown()) {
            Slice.dump(player, context.getClickedPos());
         } else {
            ChiselTest.toggle(player);
         }

         return net.minecraft.world.InteractionResult.SUCCESS;
      } else {
         return net.minecraft.world.InteractionResult.SUCCESS;
      }
   }
}
