package net.donila.friend.entity;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.mind.Settings;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity.RemovalReason;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.server.MinecraftServer;

public final class OwnLoading extends net.donila.friend.port.LegacyState {
   private static final String ИМЯ = "mcfriend_own_loading";
   public static final net.donila.friend.port.LegacyState.Factory<OwnLoading> FACTORY = new net.donila.friend.port.LegacyState.Factory<>(OwnLoading::new, OwnLoading::load, null);
   public static final net.minecraft.server.level.TicketType БИЛЕТ = net.donila.friend.port.CompanionTickets.type(0);
   private static final int БУДИТЬ = 1200;
   public static final net.minecraft.server.level.TicketType БУДИЛЬНИК = net.donila.friend.port.CompanionTickets.type(БУДИТЬ);
   private final Map<UUID, Long> где = new HashMap<>();
   private UUID sharedCompanion;

   public net.minecraft.world.level.ChunkPos lastChunk(UUID companion) {
      Long packed = где.get(companion);
      return packed == null ? null : net.minecraft.world.level.ChunkPos.unpack(packed);
   }

   public UUID sharedCompanion() { return sharedCompanion; }

   public static OwnLoading of(net.minecraft.server.level.ServerLevel level) {
      return (OwnLoading)level.getDataStorage().computeIfAbsent(FACTORY.type("mcfriend_own_loading"));
   }

   public static void register() {
      ServerLifecycleEvents.SERVER_STARTED.register(OwnLoading::разбудить);
   }

   private static void разбудить(MinecraftServer server) {
      int радиус = Settings.get().ownLoading();

      for (net.minecraft.server.level.ServerLevel level : server.getAllLevels()) {
         for (Entry<UUID, Long> е : of(level).где.entrySet()) {
            net.minecraft.world.level.ChunkPos кусок = net.minecraft.world.level.ChunkPos.unpack(е.getValue());
            level.getChunkSource().addTicketWithRadius(БУДИЛЬНИК, кусок, радиус);
            McFriend.LOGGER.info("Своя прогрузка: бужу место Бори {} в {}, кусок {}", new Object[]{е.getKey(), level.dimension().identifier(), кусок});
         }
      }
   }

   static void держать(BoryaEntity боря) {
      net.minecraft.server.level.ServerLevel level = (net.minecraft.server.level.ServerLevel)боря.level();
      net.minecraft.world.level.ChunkPos здесь = боря.chunkPosition();
      int радиус = Settings.get().ownLoading();
      if (!здесь.equals(боря.билетГде) || радиус != боря.билетРадиус) {
         net.minecraft.server.level.ServerChunkCache куски = level.getChunkSource();
         net.donila.friend.port.CompanionTickets.acquire(куски, БИЛЕТ, здесь, радиус);
         if (боря.билетГде != null) {
            net.donila.friend.port.CompanionTickets.release(куски, БИЛЕТ, боря.билетГде, боря.билетРадиус);
         }

         боря.билетГде = здесь;
         боря.билетРадиус = радиус;
         OwnLoading данные = of(level);
         данные.где.put(боря.getUUID(), здесь.pack());
         if (боря.companionOwner() == null && данные.sharedCompanion == null) {
            данные.sharedCompanion = боря.getUUID();
         }
         данные.setDirty();
      }
   }

   static void отпустить(BoryaEntity боря, net.minecraft.world.entity.Entity.RemovalReason почему) {
      net.minecraft.server.level.ServerLevel level = (net.minecraft.server.level.ServerLevel)боря.level();
      if (боря.билетГде != null) {
         net.donila.friend.port.CompanionTickets.release(level.getChunkSource(), БИЛЕТ, боря.билетГде, боря.билетРадиус);
         боря.билетГде = null;
      }

      if (почему != net.minecraft.world.entity.Entity.RemovalReason.UNLOADED_TO_CHUNK && почему != net.minecraft.world.entity.Entity.RemovalReason.UNLOADED_WITH_PLAYER) {
         OwnLoading данные = of(level);
         if (боря.getUUID().equals(данные.sharedCompanion)) {
            данные.sharedCompanion = null;
            данные.setDirty();
         }
         if (данные.где.remove(боря.getUUID()) != null) {
            данные.setDirty();
         }
      }
   }

   public net.minecraft.nbt.CompoundTag method_75(net.minecraft.nbt.CompoundTag tag) {
      net.minecraft.nbt.CompoundTag все = new net.minecraft.nbt.CompoundTag();

      for (Entry<UUID, Long> е : this.где.entrySet()) {
         все.putLong(е.getKey().toString(), е.getValue());
      }

      tag.put("borya", все);
      if (sharedCompanion != null) tag.store("recallShared", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC, sharedCompanion);
      return tag;
   }

   public static OwnLoading load(net.minecraft.nbt.CompoundTag tag) {
      OwnLoading данные = new OwnLoading();
      net.minecraft.nbt.CompoundTag все = tag.getCompoundOrEmpty("borya");
      данные.sharedCompanion = tag.read("recallShared", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).isPresent() ? tag.read("recallShared", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).orElseThrow() : null;

      for (String ключ : все.keySet()) {
         try {
            данные.где.put(UUID.fromString(ключ), все.getLong(ключ).orElse(0L));
         } catch (IllegalArgumentException var7) {
         }
      }

      return данные;
   }
}
