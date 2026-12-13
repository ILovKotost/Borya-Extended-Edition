package net.donila.friend.debug;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.server.MinecraftServer;

public final class ОтметкаМир {
   static final int КУСКОВ = 2;
   private static final DateTimeFormatter КОГДА = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

   private ОтметкаМир() {
   }

   public static Path папка() {
      return FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("отметки");
   }

   public static void сохранить(MinecraftServer сервер, int номер) {
      long начал = System.nanoTime();

      try {
         Path куда = папка().resolve(LocalDateTime.now().format(КОГДА) + "_" + номер);
         Files.createDirectories(куда);
         Map<net.minecraft.server.level.ServerLevel, Set<net.minecraft.world.level.ChunkPos>> куски = new LinkedHashMap<>();
         StringBuilder что = new StringBuilder();
         net.minecraft.server.level.ServerLevel верх = сервер.overworld();
         что.append(
            String.format(
               Locale.ROOT,
               "отметка %d; мир «%s», зерно %d; игровое время %d, день %d, время дня %d, %s%n",
               номер,
               сервер.getWorldData().getLevelName(),
               верх.getSeed(),
               верх.getGameTime(),
               верх.getOverworldClockTime() / 24000L,
               верх.getOverworldClockTime() % 24000L,
               верх.isThundering() ? "гроза" : (верх.isRaining() ? "дождь" : "ясно")
            )
         );

         for (net.minecraft.server.level.ServerPlayer игрок : сервер.getPlayerList().getPlayers()) {
            вокруг(куски, игрок.level(), игрок.chunkPosition());
            var playerData = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, игрок.level().registryAccess());
         игрок.saveWithoutId(playerData);
         net.minecraft.nbt.NbtIo.writeCompressed(playerData.buildResult(), куда.resolve("ты.nbt"));
            что.append(
               String.format(
                  Locale.ROOT,
                  "ты: %.2f %.2f %.2f, %s%n",
                  игрок.getX(),
                  игрок.getY(),
                  игрок.getZ(),
                  игрок.level().dimension().identifier()
               )
            );
         }

         int борь = 0;

         for (net.minecraft.server.level.ServerLevel мир : сервер.getAllLevels()) {
            for (BoryaEntity боря : мир.getEntities(ModEntities.BORYA, кто -> true)) {
               борь++;
               вокруг(куски, мир, боря.chunkPosition());
               var boryaData = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, боря.level().registryAccess());
      боря.saveWithoutId(boryaData);
      net.minecraft.nbt.CompoundTag весь = boryaData.buildResult();
               весь.putString("id", net.minecraft.world.entity.EntityType.getKey(боря.getType()).toString());
               net.minecraft.nbt.NbtIo.writeCompressed(весь, куда.resolve("боря-" + борь + ".nbt"));
               что.append(
                  String.format(
                     Locale.ROOT,
                     "Боря %d: %.2f %.2f %.2f, %s, дело «%s»%n",
                     борь,
                     боря.getX(),
                     боря.getY(),
                     боря.getZ(),
                     мир.dimension().identifier(),
                     боря.tasks().now()
                  )
               );
            }
         }

         int всего = 0;

         for (Entry<net.minecraft.server.level.ServerLevel, Set<net.minecraft.world.level.ChunkPos>> один : куски.entrySet()) {
            net.minecraft.server.level.ServerLevel мир = один.getKey();
            net.minecraft.nbt.ListTag список = new net.minecraft.nbt.ListTag();

            for (net.minecraft.world.level.ChunkPos p : один.getValue()) {
               net.minecraft.world.level.chunk.LevelChunk кусок = мир.getChunkSource().getChunkNow(p.x(), p.z());
               if (кусок != null) {
                  список.add(net.minecraft.world.level.chunk.storage.SerializableChunkData.copyOf(мир, кусок).write());
               }
            }

            net.minecraft.nbt.CompoundTag всё = new net.minecraft.nbt.CompoundTag();
            всё.putString("мир", мир.dimension().identifier().toString());
            всё.put("куски", список);
            net.minecraft.nbt.NbtIo.writeCompressed(всё, куда.resolve("куски-" + имяФайла(мир) + ".nbt"));
            всего += список.size();
            что.append(String.format(Locale.ROOT, "куски %s: %d из %d%n", мир.dimension().identifier(), список.size(), один.getValue().size()));
         }

         верх.getDataStorage().saveAndJoin();
         Path данные = сервер.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("data");
         Path данныеКуда = куда.resolve("данные");
         Files.createDirectories(данныеКуда);
         if (Files.isDirectory(данные)) {
            try (Stream<Path> файлы = Files.list(данные)) {
               for (Path ф : (Iterable<Path>) файлы::iterator) {
                  if (ф.getFileName().toString().startsWith("mcfriend_")) {
                     Files.copy(ф, данныеКуда.resolve(ф.getFileName()));
                  }
               }
            }
         }

         Files.writeString(куда.resolve("что.txt"), что.toString());

         long байт;
         try (Stream<Path> все = Files.walk(куда)) {
            байт = все.filter(x$0 -> Files.isRegularFile(x$0)).mapToLong(фx -> фx.toFile().length()).sum();
         }

         McFriend.LOGGER
            .info(
               "ОТМЕТКА {} | снимок мира: {} — кусков {}, Борь {}, {} КБ, {} мс",
               new Object[]{номер, куда.getFileName(), всего, борь, байт / 1024L, (System.nanoTime() - начал) / 1000000L}
            );
      } catch (Exception var21) {
         McFriend.LOGGER.warn("ОТМЕТКА {} | снимок мира не сохранился: {}", номер, var21.toString());
      }
   }

   private static void вокруг(Map<net.minecraft.server.level.ServerLevel, Set<net.minecraft.world.level.ChunkPos>> куски, net.minecraft.server.level.ServerLevel мир, net.minecraft.world.level.ChunkPos середина) {
      Set<net.minecraft.world.level.ChunkPos> свои = куски.computeIfAbsent(мир, м -> new LinkedHashSet<>());

      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            свои.add(new net.minecraft.world.level.ChunkPos(середина.x() + dx, середина.z() + dz));
         }
      }
   }

   private static String имяФайла(net.minecraft.server.level.ServerLevel мир) {
      return мир.dimension().identifier().toString().replace(':', '_').replace('/', '_');
   }
}
