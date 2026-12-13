package net.donila.friend.item;

import java.util.Comparator;
import java.util.List;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item.Properties;

public class Call extends net.minecraft.world.item.Item {
   private static final double SEARCH = 1024.0;
   private static final double ASIDE = 1.0;

   public Call(net.minecraft.world.item.Item.Properties properties) {
      super(properties);
   }

   public net.minecraft.world.InteractionResult use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
      net.minecraft.world.item.ItemStack held = player.getItemInHand(hand);
      if (level.isClientSide()) {
         return net.minecraft.world.InteractionResult.SUCCESS.heldItemTransformedTo(held);
      } else {
         List<WalkerEntity> walkers = level.getEntitiesOfClass(WalkerEntity.class, player.getBoundingBox().inflate(1024.0));
         if (walkers.isEmpty()) {
            say(player, "Ходока поблизости нет — может, кусок мира не загружен");
            return net.minecraft.world.InteractionResult.FAIL;
         } else {
            walkers.sort(Comparator.comparingDouble(player::distanceToSqr));
            WalkerEntity walker = walkers.get(0);
            int away = (int)Math.round(Math.sqrt(player.distanceToSqr(walker)));
            if (player.isShiftKeyDown()) {
               this.bring(level, player, walker, away);
            } else {
               this.go(level, player, walker, away);
            }

            return net.minecraft.world.InteractionResult.SUCCESS.heldItemTransformedTo(held);
         }
      }
   }

   private void go(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, WalkerEntity walker, int away) {
      if (player instanceof net.minecraft.server.level.ServerPlayer server && level instanceof net.minecraft.server.level.ServerLevel world) {
         double x = walker.getX() + 1.0;
         double z = walker.getZ();
         server.teleportTo(world, x, walker.getY(), z, java.util.Set.of(), server.getYRot(), server.getXRot(), false);
         this.puff(level, walker.blockPosition());
         this.puff(level, net.minecraft.core.BlockPos.containing(x, walker.getY(), z));
         say(player, "Ты у Ходока (было " + away + " бл)");
      }
   }

   private void bring(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, WalkerEntity walker, int away) {
      net.minecraft.core.BlockPos where = player.blockPosition();
      walker.stop();
      walker.teleportTo(where.getX() + 0.5, where.getY(), where.getZ() + 0.5);
      this.puff(level, where);
      say(player, "Ходок здесь (был в " + away + " бл), приказ снят");
   }

   private void puff(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos where) {
      level.playSound(null, where, net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT, net.minecraft.sounds.SoundSource.PLAYERS, 0.6F, 1.4F);
   }

   private static void say(net.minecraft.world.entity.player.Player player, String text) {
      player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("[зов] " + text));
   }
}
