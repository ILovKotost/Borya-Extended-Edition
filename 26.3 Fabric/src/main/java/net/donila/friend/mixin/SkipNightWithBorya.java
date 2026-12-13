package net.donila.friend.mixin;

import java.util.List;
import net.donila.friend.home.NightSkip;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.SleepStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({net.minecraft.server.level.ServerLevel.class})
public abstract class SkipNightWithBorya {
   @Redirect(
      method = {"tick"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/players/SleepStatus;areEnoughDeepSleeping(ILjava/util/List;)Z"
      )
   )
   private boolean mcfriend$иБоряСпит(net.minecraft.server.players.SleepStatus статус, int процент, List<net.minecraft.server.level.ServerPlayer> игроки) {
      boolean игрокиСпят = статус.areEnoughDeepSleeping(процент, игроки);
      boolean боряСпит = NightSkip.можно((net.minecraft.server.level.ServerLevel) (Object) this);
      return игрокиСпят && боряСпит;
   }
}
