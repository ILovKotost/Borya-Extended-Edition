package net.donila.friend.okno;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.SynchedEntityData.DataItem;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record ОкноБориСущества(List<ОкноБориСущества.Существо> кто) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<ОкноБориСущества> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(McFriend.id("borya_window_beings"));
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ОкноБориСущества> CODEC = net.minecraft.network.codec.StreamCodec.of(ОкноБориСущества::записать, ОкноБориСущества::прочитать);
   public static final double ВОКРУГ = 30.0;
   public static final int НЕ_БОЛЬШЕ = 48;
   private static final int КОНЕЦ = 255;

   public static ОкноБориСущества из(BoryaEntity боря) {
      net.minecraft.world.phys.AABB где = боря.getBoundingBox().inflate(30.0);
      List<net.minecraft.world.entity.Entity> рядом = боря.level()
         .getEntities(
            боря,
            где,
            ex -> !ex.isRemoved()
               && !ex.isSpectator()
               && ex.getType() != net.minecraft.world.entity.EntityTypes.MARKER
               && ex.getType() != net.minecraft.world.entity.EntityTypes.INTERACTION
               && ex.getType() != net.minecraft.world.entity.EntityTypes.AREA_EFFECT_CLOUD
               && МирВокругБори.видноБоре(боря, ex.getX(), ex.getY() + 0.1, ex.getZ())
         );
      рядом.sort(Comparator.<net.minecraft.world.entity.Entity>comparingInt(ex -> ex instanceof net.minecraft.world.entity.LivingEntity ? 0 : 1).thenComparingDouble(боря::distanceToSqr));
      List<ОкноБориСущества.Существо> кто = new ArrayList<>();

      for (net.minecraft.world.entity.Entity e : рядом.subList(0, Math.min(48, рядом.size()))) {
         кто.add(снять(e));
      }

      return new ОкноБориСущества(кто);
   }

   static ОкноБориСущества.Существо снять(net.minecraft.world.entity.Entity e) {
      if (e instanceof net.minecraft.world.entity.LivingEntity живое) {
         return снятьЖивое(живое);
      } else {
         List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> числа = new ArrayList<>();

         for (net.minecraft.network.syncher.SynchedEntityData.DataItem<?> ч : ((SynchedEntityDataAccess)e.getEntityData()).mcfriend$все()) {
            if (ч != null) {
               числа.add(ч.value());
            }
         }

         List<net.minecraft.world.item.ItemStack> пусто = new ArrayList<>(ОкноБориФигура.МЕСТА.size());

         for (int i = 0; i < ОкноБориФигура.МЕСТА.size(); i++) {
            пусто.add(net.minecraft.world.item.ItemStack.EMPTY);
         }

         return new ОкноБориСущества.Существо(
            e.getId(),
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()),
            e.getX(),
            e.getY(),
            e.getZ(),
            e.getYRot(),
            e.getXRot(),
            e.getYRot(),
            e.getYRot(),
            e.tickCount,
            числа,
            пусто,
            0.0F,
            true,
            0,
            0,
            null,
            особое(e)
         );
      }
   }

   static int особое(net.minecraft.world.entity.Entity e) {
      if (e instanceof net.minecraft.world.entity.item.FallingBlockEntity падает) {
         return net.minecraft.world.level.block.Block.getId(падает.getBlockState());
      } else if (e instanceof net.minecraft.world.entity.decoration.HangingEntity висит) {
         return висит.getDirection().get3DDataValue();
      } else {
         return e instanceof net.minecraft.world.entity.ExperienceOrb шарик ? шарик.getValue() : 0;
      }
   }

   static ОкноБориСущества.Существо снятьЖивое(net.minecraft.world.entity.LivingEntity e) {
      List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> числа = new ArrayList<>();

      for (net.minecraft.network.syncher.SynchedEntityData.DataItem<?> ч : ((SynchedEntityDataAccess)e.getEntityData()).mcfriend$все()) {
         if (ч != null) {
            числа.add(ч.value());
         }
      }

      List<net.minecraft.world.item.ItemStack> вещи = new ArrayList<>(ОкноБориФигура.МЕСТА.size());

      for (net.minecraft.world.entity.EquipmentSlot место : ОкноБориФигура.МЕСТА) {
         вещи.add(e.getItemBySlot(место).copy());
      }

      return new ОкноБориСущества.Существо(
         e.getId(),
         net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()),
         e.getX(),
         e.getY(),
         e.getZ(),
         e.getYRot(),
         e.getXRot(),
         e.yBodyRot,
         e.yHeadRot,
         e.tickCount,
         числа,
         вещи,
         e.getSwingAnimation(1.0F),
         e.getCurrentSwing() == null || e.getCurrentSwing().hand() != net.minecraft.world.InteractionHand.OFF_HAND,
         e.hurtTime,
         e.deathTime,
         e instanceof net.minecraft.world.entity.player.Player игрок ? игрок.getGameProfile() : null,
         0
      );
   }

   private static void записать(net.minecraft.network.RegistryFriendlyByteBuf buf, ОкноБориСущества с) {
      buf.writeVarInt(с.кто.size());

      for (ОкноБориСущества.Существо к : с.кто) {
         buf.writeVarInt(к.номер);
         buf.writeIdentifier(к.вид);
         buf.writeDouble(к.x);
         buf.writeDouble(к.y);
         buf.writeDouble(к.z);
         buf.writeFloat(к.поворот);
         buf.writeFloat(к.наклон);
         buf.writeFloat(к.тело);
         buf.writeFloat(к.голова);
         buf.writeVarInt(к.тик);

         for (net.minecraft.network.syncher.SynchedEntityData.DataValue<?> ч : к.числа) {
            ч.write(buf);
         }

         buf.writeByte(255);

         for (net.minecraft.world.item.ItemStack вещь : к.вещи) {
            net.minecraft.world.item.ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, вещь);
         }

         buf.writeFloat(к.замах);
         buf.writeBoolean(к.правой);
         buf.writeVarInt(к.боль);
         buf.writeVarInt(к.смерть);
         buf.writeBoolean(к.профиль != null);
         if (к.профиль != null) {
            net.minecraft.network.codec.ByteBufCodecs.GAME_PROFILE.encode(buf, к.профиль);
         }

         buf.writeVarInt(к.особое);
      }
   }

   private static ОкноБориСущества прочитать(net.minecraft.network.RegistryFriendlyByteBuf buf) {
      int сколько = buf.readVarInt();
      List<ОкноБориСущества.Существо> кто = new ArrayList<>(сколько);

      for (int n = 0; n < сколько; n++) {
         int номер = buf.readVarInt();
         net.minecraft.resources.Identifier вид = buf.readIdentifier();
         double x = buf.readDouble();
         double y = buf.readDouble();
         double z = buf.readDouble();
         float поворот = buf.readFloat();
         float наклон = buf.readFloat();
         float тело = buf.readFloat();
         float голова = buf.readFloat();
         int тик = buf.readVarInt();
         List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> числа = new ArrayList<>();

         for (int номерЧисла = buf.readUnsignedByte(); номерЧисла != 255; номерЧисла = buf.readUnsignedByte()) {
            числа.add(net.minecraft.network.syncher.SynchedEntityData.DataValue.read(buf, номерЧисла));
         }

         List<net.minecraft.world.item.ItemStack> вещи = new ArrayList<>(ОкноБориФигура.МЕСТА.size());

         for (int i = 0; i < ОкноБориФигура.МЕСТА.size(); i++) {
            вещи.add((net.minecraft.world.item.ItemStack)net.minecraft.world.item.ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
         }

         float замах = buf.readFloat();
         boolean правой = buf.readBoolean();
         int боль = buf.readVarInt();
         int смерть = buf.readVarInt();
         GameProfile профиль = buf.readBoolean() ? (GameProfile)net.minecraft.network.codec.ByteBufCodecs.GAME_PROFILE.decode(buf) : null;
         int особое = buf.readVarInt();
         кто.add(
            new ОкноБориСущества.Существо(номер, вид, x, y, z, поворот, наклон, тело, голова, тик, числа, вещи, замах, правой, боль, смерть, профиль, особое)
         );
      }

      return new ОкноБориСущества(кто);
   }

   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
      return TYPE;
   }

   public record Существо(
      int номер,
      net.minecraft.resources.Identifier вид,
      double x,
      double y,
      double z,
      float поворот,
      float наклон,
      float тело,
      float голова,
      int тик,
      List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> числа,
      List<net.minecraft.world.item.ItemStack> вещи,
      float замах,
      boolean правой,
      int боль,
      int смерть,
      GameProfile профиль,
      int особое
   ) {
   }
}
