package net.donila.friend.entity;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Уход;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.server.MinecraftServer;

public final class Появление extends net.donila.friend.port.LegacyState {
   private static final String ИМЯ = "mcfriend_borya_appeared";
   private static final net.donila.friend.port.LegacyState.Factory<Появление> FACTORY = new net.donila.friend.port.LegacyState.Factory<>(Появление::new, Появление::load, null);
   private static final long ПЕРВЫЕ_ДНИ = 1L;
   public static boolean первыеДниНаСтенде;
   private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
   private static final long НОВЫЙ_МИР = 1200L;
   private boolean решено;
   private static final Set<UUID> ЗАГРУЖЕНЫ = ConcurrentHashMap.newKeySet();

   public static boolean первыеДни(net.minecraft.world.level.Level мир) {
      return (!СТЕНД || первыеДниНаСтенде) && мир.getOverworldClockTime() / 24000L < 1L;
   }

   private Появление() {
   }

   private static Появление load(net.minecraft.nbt.CompoundTag тег) {
      Появление память = new Появление();
      память.решено = тег.getBoolean("решено").orElse(false);
      return память;
   }

   public net.minecraft.nbt.CompoundTag method_75(net.minecraft.nbt.CompoundTag тег) {
      тег.putBoolean("решено", this.решено);
      return тег;
   }

   public static void register() {
      ServerPlayConnectionEvents.JOIN.register((Join)(связь, отправитель, сервер) -> вошёл(связь.getPlayer(), сервер));
      ServerPlayConnectionEvents.DISCONNECT.register((Disconnect)(связь, сервер) -> ЗАГРУЖЕНЫ.remove(связь.getPlayer().getUUID()));
      PayloadTypeRegistry.serverboundPlay().register(МирЗагружен.TYPE, МирЗагружен.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(МирЗагружен.TYPE, (знак, context) -> context.server().execute(() -> загрузился(context.player())));
   }

   public static void загрузился(net.minecraft.server.level.ServerPlayer игрок) {
      if (игрок != null) {
         ЗАГРУЖЕНЫ.add(игрок.getUUID());
      }
   }

   static boolean загружен(net.minecraft.world.entity.player.Player игрок) {
      return ЗАГРУЖЕНЫ.contains(игрок.getUUID());
   }

   public static void поздороваться(BoryaEntity боря) {
      if (!Lines.знаем(Lines.ПЕРВАЯ_ФРАЗА)) {
         боря.поздороваться(false);
      } else {
         for (net.minecraft.world.entity.player.Player игрок : боря.level().players()) {
            if (игрок.isAlive()
               && !игрок.isSpectator()
               && загружен(игрок)
               && Teleport.наЭкране(игрок, боря)
               && Remark.сказать(боря, Lines.ПЕРВАЯ_ФРАЗА, null)) {
               боря.поздороваться(false);
               McFriend.LOGGER.info("Боря: новый мир — ты меня увидел, первая фраза");
               return;
            }
         }
      }
   }

   private static void вошёл(net.minecraft.server.level.ServerPlayer игрок, MinecraftServer сервер) {
      ЗАГРУЖЕНЫ.remove(игрок.getUUID());
      if (System.getProperty("fabric-api.gametest") == null) {
         net.minecraft.server.level.ServerLevel мир = сервер.overworld();
         Появление память = (Появление)мир.getDataStorage().computeIfAbsent(FACTORY.type("mcfriend_borya_appeared"));
         if (!память.решено) {
            память.решено = true;
            память.setDirty();
            if (мир.getGameTime() < 1200L && игрок.level() == мир) {
               BoryaEntity боря = появиться(игрок);
               if (боря != null) {
                  боря.поздороваться(true);
               }
            }
         }
      }
   }

   public static BoryaEntity появиться(net.minecraft.server.level.ServerPlayer игрок) {
      return spawnFor(игрок, false);
   }

   public static BoryaEntity spawnFor(net.minecraft.server.level.ServerPlayer игрок, boolean personal) {
      net.minecraft.server.level.ServerLevel мир = игрок.level();
      if (!personal && Уход.ушёл(мир)) {
         McFriend.LOGGER.info("Боря: ушёл из этого мира навсегда — не появляюсь");
         return null;
      } else {
         BoryaEntity боря = (BoryaEntity)ModEntities.BORYA.create(мир, net.minecraft.world.entity.EntitySpawnReason.NATURAL);
         if (боря == null) {
            return null;
         } else {
            боря.bag().setItem(35, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT, 64));
            боря.bag().setItem(36, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT, 64));
            боря.bag().setItem(27, КиркаХозяйки.новая());
            net.minecraft.core.BlockPos я = игрок.blockPosition();
            net.minecraft.core.BlockPos место = Spots.near(мир, Spots.of(мир), я, 2, 4, 4, 3, я, боря.getBbHeight());
            net.minecraft.world.phys.Vec3 где = net.minecraft.world.phys.Vec3.atBottomCenterOf(место != null ? место : я);
            float поворот = (float)(Math.atan2(игрок.getZ() - где.z, игрок.getX() - где.x) * 180.0 / Math.PI) - 90.0F;
            боря.snapTo(где.x, где.y, где.z, поворот, 0.0F);
            боря.setYHeadRot(поворот);
            боря.finalizeSpawn(мир, мир.getCurrentDifficultyAt(боря.blockPosition()), net.minecraft.world.entity.EntitySpawnReason.COMMAND, null);
            if (personal) боря.bindCompanion(игрок.getUUID());
            if (!мир.addFreshEntity(боря)) return null;
            McFriend.LOGGER.info("Боря: новый мир — появился рядом с тобой, {}", боря.blockPosition().toShortString());
            return боря;
         }
      }
   }
}
