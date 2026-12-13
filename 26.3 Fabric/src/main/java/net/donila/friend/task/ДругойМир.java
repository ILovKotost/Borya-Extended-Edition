package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents.AfterPlayerChange;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Unload;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.entity.Entity.RemovalReason;

public final class ДругойМир {
   static final double ДОГНАЛ = 10.0;
   static final double ДОШЁЛ = 5.0;
   static final int ДЕРЖАТЬ = 1;
   private boolean домойПешком;
   private net.minecraft.core.BlockPos куда;
   private boolean тыВернулся;
   private final Set<Long> держу = new HashSet<>();
   private boolean драконПобеждён;
   public static boolean ТЫ_ВНЕ_ДЛЯ_СТЕНДА;

   public boolean домойПешком() {
      return this.домойПешком;
   }

   public net.minecraft.core.BlockPos куда() {
      return this.куда;
   }

   public static boolean верхний(net.minecraft.world.level.Level мир) {
      return ДругойМир.Мир.какой(мир) == ДругойМир.Мир.ВЕРХ;
   }

   public static void подключить() {
      ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((AfterPlayerChange)(ты, откуда, куда) -> {
         for (net.minecraft.server.level.ServerLevel мир : ты.level().getServer().getAllLevels()) {
            if (верхний(мир)) {
               for (BoryaEntity боря : мир.getEntities(ModEntities.BORYA, б -> б.isAlive())) {
                  боря.другойМир().тыПерешёл(боря, ДругойМир.Мир.какой(откуда), ДругойМир.Мир.какой(куда));
               }
            }
         }
      });
      ServerEntityEvents.ENTITY_UNLOAD
         .register(
            (Unload)(кто, край) -> {
               if (кто instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon
                  && кто.getRemovalReason() == net.minecraft.world.entity.Entity.RemovalReason.KILLED
                  && ДругойМир.Мир.какой(край) == ДругойМир.Мир.КРАЙ
                  && !край.players().isEmpty()) {
                  for (net.minecraft.server.level.ServerLevel мир : край.getServer().getAllLevels()) {
                     if (верхний(мир)) {
                        for (BoryaEntity боря : мир.getEntities(ModEntities.BORYA, б -> б.isAlive())) {
                           if (боря.met().встреч(Lines.ШАХТА_ДРАКОН) == 0) {
                              боря.другойМир().драконПобеждён = true;
                              McFriend.LOGGER.info("Боря: дракон в Крае убит, пока ты там — при встрече порадуюсь");
                           }
                        }
                     }
                  }
               }
            }
         );
   }

   public void тыПерешёл(BoryaEntity who, ДругойМир.Мир откуда, ДругойМир.Мир куда) {
      if (куда == ДругойМир.Мир.ВЕРХ) {
         if (this.домойПешком && откуда != ДругойМир.Мир.ВЕРХ) {
            this.тыВернулся = true;
            McFriend.LOGGER.info("Боря: ты вернулся из {}, я иду домой — догонишь, пойду с тобой", откуда == ДругойМир.Мир.АД ? "ада" : "Края");
         }
      } else if (откуда == ДругойМир.Мир.ВЕРХ) {
         boolean кнопка = who.switched("ходить за мной");
         boolean вместеВШахте = who.шахта().заперта();
         boolean провожали = who.проводить() != BoryaEntity.Проводить.НЕТ && Теснота.подЗемлёй(who.level(), who.blockPosition());
         if (кнопка) {
            who.flip("ходить за мной", false);
         }

         net.minecraft.core.BlockPos домой = this.домой(who);
         if (куда == ДругойМир.Мир.КРАЙ) {
            this.домойПешком = false;
            this.тыВернулся = false;
            boolean перенёс = Teleport.вМир(who, домой, "ты ушёл в Край — сразу " + (who.дом().дом() != null ? "домой" : "к точке появления мира"));
            McFriend.LOGGER.info("Боря: ты в Крае — кнопка {}, {}", кнопка ? "погасла" : "не была", перенёс ? "перенёсся" : "перенестись не вышло");
            this.держатьСразу(who);
         } else {
            if (!кнопка && !вместеВШахте && !провожали) {
               McFriend.LOGGER.info("Боря: ты ушёл в ад — живу, как жил");
            } else {
               this.домойПешком = true;
               this.куда = домой;
               this.тыВернулся = false;
               who.проводить(BoryaEntity.Проводить.НЕТ);
               who.stop();
               McFriend.LOGGER
                  .info(
                     "Боря: ты ушёл в ад ({}) — иду {} пешком, {}",
                     new Object[]{
                        кнопка ? "с кнопкой" : (вместеВШахте ? "шахта вместе" : "проводы"),
                        who.дом().дом() != null ? "домой" : "к точке появления",
                        домой.toShortString()
                     }
                  );
            }

            this.держатьСразу(who);
         }
      }
   }

   private void держатьСразу(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         this.держать(мир, who);
      }
   }

   private net.minecraft.core.BlockPos домой(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом != null ? net.minecraft.core.BlockPos.containing(дом.x(), дом.низ(), дом.z()) : who.level().getRespawnData().pos();
   }

   public void tick(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         if (who.tickCount % 10 == 0 && this.домойПешком) {
            this.дорогаДомой(мир, who);
         }

         if (who.tickCount % 20 == 0) {
            this.держать(мир, who);
            this.радоватьсяПобеде(мир, who);
         }
      }
   }

   private void радоватьсяПобеде(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      if (this.драконПобеждён) {
         if (who.met().встреч(Lines.ШАХТА_ДРАКОН) > 0) {
            this.драконПобеждён = false;
         } else if (!who.isSleeping() && !who.вОбмороке()) {
            net.minecraft.world.entity.player.Player ты = мир.getNearestPlayer(who, 10.0);
            if (ты != null && !ты.isSpectator() && ты.isAlive() && who.hasLineOfSight(ты)) {
               if (Remark.сказать(who, Lines.ШАХТА_ДРАКОН, null)) {
                  who.met().встретил(Lines.ШАХТА_ДРАКОН);
                  this.драконПобеждён = false;
                  McFriend.LOGGER.info("Боря: ты вернулся из Края с победой — радуюсь");
               }
            }
         }
      }
   }

   private void дорогаДомой(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      if (this.куда == null) {
         this.домойПешком = false;
      } else {
         double dx = this.куда.getX() + 0.5 - who.getX();
         double dz = this.куда.getZ() + 0.5 - who.getZ();
         if (Math.sqrt(dx * dx + dz * dz) <= 5.0) {
            this.домойПешком = false;
            this.тыВернулся = false;
            who.stop();
            McFriend.LOGGER.info("Боря: дошёл {} пешком", who.дом().дом() != null ? "домой" : "до точки появления");
         } else if (this.тыВернулся) {
            net.minecraft.world.entity.player.Player ты = мир.getNearestPlayer(who, 10.0);
            if (ты != null && !ты.isSpectator() && ты.isAlive() && who.hasLineOfSight(ты)) {
               this.домойПешком = false;
               this.тыВернулся = false;
               who.stop();
               who.flip("ходить за мной", true);
               who.заМнойОтсюда(ты.blockPosition(), мир.getGameTime());
               boolean сказал = Remark.сказать(who, Lines.ШАХТА_ВЕРНУЛСЯ, null);
               McFriend.LOGGER.info("Боря: ты догнал меня по дороге домой — снова «иди за мной»{}", сказал ? ", рад" : "");
            }
         }
      }
   }

   private void держать(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      boolean надо = this.домойПешком;

      for (net.minecraft.server.level.ServerPlayer игрок : мир.getServer().getPlayerList().getPlayers()) {
         if (!верхний(игрок.level())) {
            надо = true;
         }
      }

      if (ТЫ_ВНЕ_ДЛЯ_СТЕНДА) {
         надо = true;
      }

      Set<Long> куски = new HashSet<>();
      if (надо && верхний(мир)) {
         net.minecraft.world.level.ChunkPos ц = who.chunkPosition();

         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               куски.add(net.minecraft.world.level.ChunkPos.pack(ц.x() + dx, ц.z() + dz));
            }
         }
      }

      for (long к : куски) {
         if (!this.держу.contains(к) && !мир.getForceLoadedChunks().contains(к)) {
            мир.setChunkForced(net.minecraft.world.level.ChunkPos.getX(к), net.minecraft.world.level.ChunkPos.getZ(к), true);
            this.держу.add(к);
         }
      }

      for (long кx : Set.copyOf(this.держу)) {
         if (!куски.contains(кx)) {
            мир.setChunkForced(net.minecraft.world.level.ChunkPos.getX(кx), net.minecraft.world.level.ChunkPos.getZ(кx), false);
            this.держу.remove(кx);
         }
      }
   }

   public void отпустить(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         for (long к : this.держу) {
            мир.setChunkForced(net.minecraft.world.level.ChunkPos.getX(к), net.minecraft.world.level.ChunkPos.getZ(к), false);
         }

         this.держу.clear();
      }
   }

   public int держим() {
      return this.держу.size();
   }

   public void save(net.minecraft.nbt.CompoundTag tag) {
      net.minecraft.nbt.CompoundTag моё = new net.minecraft.nbt.CompoundTag();
      моё.putBoolean("домойПешком", this.домойПешком);
      моё.putBoolean("тыВернулся", this.тыВернулся);
      моё.putBoolean("драконПобеждён", this.драконПобеждён);
      if (this.куда != null) {
         моё.putLong("куда", this.куда.asLong());
      }

      моё.putLongArray("держу", this.держу.stream().mapToLong(Long::longValue).toArray());
      tag.put("mcfriend_другой_мир", моё);
   }

   public void load(net.minecraft.nbt.CompoundTag tag) {
      if (tag.contains("mcfriend_другой_мир")) {
         net.minecraft.nbt.CompoundTag моё = tag.getCompoundOrEmpty("mcfriend_другой_мир");
         this.домойПешком = моё.getBoolean("домойПешком").orElse(false);
         this.тыВернулся = моё.getBoolean("тыВернулся").orElse(false);
         this.драконПобеждён = моё.getBoolean("драконПобеждён").orElse(false);
         this.куда = моё.contains("куда") ? net.minecraft.core.BlockPos.of(моё.getLong("куда").orElse(0L)) : null;
         this.держу.clear();

         for (long к : моё.getLongArray("держу").orElse(new long[0])) {
            this.держу.add(к);
         }
      }
   }

   public static enum Мир {
      ВЕРХ,
      АД,
      КРАЙ;

      public static ДругойМир.Мир какой(net.minecraft.world.level.Level мир) {
         return мир.dimensionTypeRegistration().is(net.minecraft.world.level.dimension.BuiltinDimensionTypes.NETHER) ? АД : (мир.dimensionTypeRegistration().is(net.minecraft.world.level.dimension.BuiltinDimensionTypes.END) ? КРАЙ : ВЕРХ);
      }
   }
}
