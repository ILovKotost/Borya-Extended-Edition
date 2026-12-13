package mcfriend.addons.recovery.mixin;

import mcfriend.addons.recovery.Recovery;

import net.donila.friend.wheel.Wheel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.world.entity.player.Player.class)
abstract class DeathDrops {
   @Unique private boolean mcfriend$markDeathDrops;

   @Inject(method = "dropEquipment", at = @At("HEAD"))
   private void mark(CallbackInfo ci) {
      if ((Object)this instanceof net.minecraft.server.level.ServerPlayer player) {
         var cat = Wheel.ближний(player);
         mcfriend$markDeathDrops = cat != null && cat.isCompanionOwner(player) && cat.relationship() >= 7;
      }
   }

   @Inject(method = "createItemStackToDrop", at = @At("RETURN"))
   private void dropped(net.minecraft.world.item.ItemStack stack, boolean scatter, boolean retainOwnership, CallbackInfoReturnable<net.minecraft.world.entity.item.ItemEntity> cir) {
      var drop = cir.getReturnValue();
      if (!mcfriend$markDeathDrops || drop == null) return;
      var player = (net.minecraft.world.entity.player.Player)(Object)this;
      drop.addTag(Recovery.tag(player));
      drop.setTarget(player.getUUID());
      if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) Recovery.remember(serverPlayer, drop.blockPosition());
   }

   @Inject(method = "dropEquipment", at = @At("RETURN"))
   private void unmark(CallbackInfo ci) {
      mcfriend$markDeathDrops = false;
   }
}
