package net.donila.friend.face;

import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item.Properties;

public class EyeWand extends net.minecraft.world.item.Item {
   private static volatile net.minecraft.world.phys.Vec3 target;
   private static volatile net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> where;
   private static volatile net.minecraft.world.entity.Entity живое;

   public EyeWand(net.minecraft.world.item.Item.Properties properties) {
      super(properties);
   }

   public static net.minecraft.world.phys.Vec3 target(net.minecraft.world.level.Level level) {
      net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> мир = where;
      if (мир != null && мир.equals(level.dimension())) {
         net.minecraft.world.entity.Entity кто = живое;
         if (кто != null) {
            if (!кто.isRemoved() && кто.level() == level) {
               return кто.getEyePosition();
            }

            живое = null;
         }

         return target;
      } else {
         return null;
      }
   }

   public static boolean alive() {
      net.minecraft.world.entity.Entity кто = живое;
      return кто != null && !кто.isRemoved();
   }

   public static void forget() {
      target = null;
      where = null;
      живое = null;
   }

   public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
      net.minecraft.world.level.Level level = context.getLevel();
      if (level.isClientSide()) {
         return net.minecraft.world.InteractionResult.SUCCESS;
      } else {
         target = context.getClickLocation();
         where = level.dimension();
         живое = null;
         сказать(context.getPlayer(), String.format("[глаза] смотрит сюда: %.1f %.1f %.1f", target.x, target.y, target.z));
         return net.minecraft.world.InteractionResult.CONSUME;
      }
   }

   public net.minecraft.world.InteractionResult interactLivingEntity(net.minecraft.world.item.ItemStack stack, net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.LivingEntity кто, net.minecraft.world.InteractionHand hand) {
      net.minecraft.world.level.Level level = player.level();
      if (level.isClientSide()) {
         return net.minecraft.world.InteractionResult.SUCCESS;
      } else {
         живое = кто;
         target = кто.getEyePosition();
         where = level.dimension();
         сказать(player, "[глаза] смотрит на " + кто.getName().getString() + " — цель живая, плавание слабее");
         return net.minecraft.world.InteractionResult.CONSUME;
      }
   }

   public net.minecraft.world.InteractionResult use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
      if (!level.isClientSide()) {
         forget();
         сказать(player, "[глаза] отпустил, взгляд снова по ползункам");
      }

      return (level.isClientSide() ? net.minecraft.world.InteractionResult.SUCCESS : net.minecraft.world.InteractionResult.CONSUME).heldItemTransformedTo(player.getItemInHand(hand));
   }

   private static void сказать(net.minecraft.world.entity.player.Player кому, String что) {
      if (кому != null) {
         кому.sendOverlayMessage(net.minecraft.network.chat.Component.literal(что).withStyle(net.minecraft.ChatFormatting.GRAY));
      }
   }

   public static float[] aim(net.minecraft.world.phys.Vec3 eye, net.minecraft.world.phys.Vec3 at, float headYaw, float headPitch, float sweep) {
      return Aim.pupil(eye.x, eye.y, eye.z, at.x, at.y, at.z, headYaw, headPitch, sweep);
   }
}
