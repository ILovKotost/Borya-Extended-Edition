package net.donila.friend.task;

import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Load;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.server.MinecraftServer;

public final class Уход extends net.donila.friend.port.LegacyState {
   public static final boolean ВКЛЮЧЁН = true;
   static final int ЧАСТИЦ = 320;
   private static final String ИМЯ = "mcfriend_borya_left";
   private static final net.donila.friend.port.LegacyState.Factory<Уход> FACTORY = new net.donila.friend.port.LegacyState.Factory<>(Уход::new, Уход::load, null);
   private boolean ушёл;

   private Уход() {
   }

   private static Уход load(net.minecraft.nbt.CompoundTag тег) {
      Уход у = new Уход();
      у.ушёл = тег.getBoolean("ушёл").orElse(false);
      return у;
   }

   public net.minecraft.nbt.CompoundTag method_75(net.minecraft.nbt.CompoundTag тег) {
      тег.putBoolean("ушёл", this.ушёл);
      return тег;
   }

   private static Уход of(MinecraftServer сервер) {
      return (Уход)сервер.overworld().getDataStorage().computeIfAbsent(FACTORY.type("mcfriend_borya_left"));
   }

   public static boolean ушёл(net.minecraft.world.level.Level мир) {
      return мир instanceof net.minecraft.server.level.ServerLevel с && of(с.getServer()).ушёл;
   }

   public static void забытьДляПроверки(net.minecraft.server.level.ServerLevel мир) {
      Уход у = of(мир.getServer());
      у.ушёл = false;
      у.setDirty();
   }

   public static void register() {
      ServerEntityEvents.ENTITY_LOAD.register((Load)(сущность, мир) -> {
         if (сущность instanceof BoryaEntity cat && cat.companionOwner() == null && ушёл(мир)) {
            McFriend.LOGGER.info("Боря: он ушёл из этого мира навсегда — не появляется");
            сущность.discard();
         }
      });
   }

   static void предупредить(BoryaEntity who, net.minecraft.world.entity.player.Player ты) {
      McFriend.LOGGER.info("Боря: замуровал — ты снова заложил проход: предупреждаю");
      who.bubble().замолчать();
      if (ты != null) {
         who.ворчать(Lines.ЗАМУРОВАН_ПРЕДУПРЕЖДАЮ, Set.of(), ты);
         ты.sendSystemMessage(net.minecraft.network.chat.Component.translatable("mcfriend.walled.warn").withStyle(net.minecraft.ChatFormatting.RED));
      } else {
         who.ворчатьНеГлядя(Lines.ЗАМУРОВАН_ПРЕДУПРЕЖДАЮ);
      }
   }

   static void сказатьПрощай(BoryaEntity who, net.minecraft.world.entity.player.Player ты) {
      who.bubble().замолчать();
      if (ты != null) {
         who.ворчать(Lines.ЗАМУРОВАН_УХОЖУ, Set.of(), ты);
      } else {
         who.ворчатьНеГлядя(Lines.ЗАМУРОВАН_УХОЖУ);
      }
   }

   static void уйти(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (!who.isRemoved()) {
         net.minecraft.world.phys.Vec3 где = who.position();
         мир.sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL, false, false, где.x, где.y + who.getBbHeight() * 0.5, где.z, 320, 0.6, who.getBbHeight() * 0.5, 0.6, 0.8);
         мир.playSound(null, где.x, где.y, где.z, net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT, net.minecraft.sounds.SoundSource.NEUTRAL, 1.0F, 1.0F);
         net.minecraft.world.entity.LightningBolt молния = (net.minecraft.world.entity.LightningBolt)net.minecraft.world.entity.EntityTypes.LIGHTNING_BOLT.create(мир, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
         if (молния != null) {
            молния.snapTo(где.x, где.y, где.z);
            мир.addFreshEntity(молния);
         }

         for (net.minecraft.server.level.ServerPlayer игрок : мир.getServer().getPlayerList().getPlayers()) {
            if (!who.allowsCompanionUse(игрок)) continue;
            игрок.sendSystemMessage(net.minecraft.network.chat.Component.translatable("mcfriend.walled.left").withStyle(net.minecraft.ChatFormatting.RED));
         }

         if (who.companionOwner() == null) {
            Уход у = of(мир.getServer());
            у.ушёл = true;
            у.setDirty();
         } else {
            net.donila.friend.debug.PersonalCompanionCommand.forget(мир, who.companionOwner(), who.getUUID());
         }
         McFriend.LOGGER
            .info(
               "Боря: ушёл из этого мира навсегда, у {} {} {}",
               new Object[]{Math.round(где.x), Math.round(где.y), Math.round(где.z)}
            );
         who.discard();
      }
   }
}
