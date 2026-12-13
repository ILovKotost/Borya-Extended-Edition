package net.donila.friend.debug;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.КопаетКамень;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.levelgen.Heightmap.Types;

final class ПроверкаКамень {
   static final net.minecraft.core.BlockPos ДОМ = ПроверкаДерево.ДОМ;
   static final int R = 3;
   static final int ПОЛЕ_X = 4491;
   static final int ПОЛЕ_Z = -3002;
   private static final Map<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState> ВЫКОПАЛ = new LinkedHashMap<>();
   private static final String[][] ВСЕ = new String[][]{
      {"borya", "добыча"},
      {"borya", "и1"},
      {"borya", "и2"},
      {"fight", "м1"},
      {"fight", "м2"},
      {"mine", "к1"},
      {"mine", "к2"},
      {"mine", "к3"},
      {"mine", "к4"},
      {"mine", "к5"}
   };
   static final List<Проверка.Пункт> ПУНКТЫ = List.of(
      new Проверка.Пункт(
         "Камень: из сундука",
         "Ты в домике у входа. Открой H. Все навыки на каменные открыты, у Бори все пять деревянных, в сундуке булыжник. Стой и смотри.",
         "В H «Берёт булыжник из сундука», потом у верстака делает каменные меч, кирку, топор, лопату, мотыгу, в H значок каменной вещи. «Сделал» говорит один раз. Деревянные остаются у него в инвентаре, в запасных ячейках.",
         с -> дома(
            основа(с, "добыча", "и1", "и2", "м1", "м2", "к1", "к2"),
            8,
            16,
            вещь(net.minecraft.world.item.Items.WOODEN_SWORD),
            вещь(net.minecraft.world.item.Items.WOODEN_PICKAXE),
            вещь(net.minecraft.world.item.Items.WOODEN_AXE),
            вещь(net.minecraft.world.item.Items.WOODEN_SHOVEL),
            вещь(net.minecraft.world.item.Items.WOODEN_HOE)
         )
      ),
      new Проверка.Пункт(
         "Камень: инструменты есть, кирки и боя нет",
         "Ты в домике у входа, в руке 6 булыжников. Открой H. Открыты «Добыча» и каменные инструменты, кирки и боя нет. Когда Боря попросит булыжник, кинь ему все (Ctrl+Q).",
         "Делает деревянные топор, лопату и мотыгу. Кирку и меч не делает, в H их значков нет. Просит булыжник один раз. Ты кинул: говорит спасибо и делает каменные топор, лопату, мотыгу.",
         с -> дома(основа(с, "добыча", "и1", "и2"), 8, 0)
            .через(1, б -> с.ты.getInventory().setItem(с.ты.getInventory().getSelectedSlot(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE, 6)))
      ),
      new Проверка.Пункт(
         "Камень: копает сам",
         "Ты в домике у входа. Открой H. У Бори деревянные кирка, топор, лопата, мотыга; в сундуке камня нет. Стой, потом выйди и смотри, куда он ушёл.",
         "Уходит, уже на бегу говорит, что идёт за камнем. В H «Идёт за камнем», потом «Копает себе камень»: на своём месте за домом копает лесенку вниз до камня, неглубоко. Возвращается и делает каменные топор, лопату, мотыгу.",
         с -> дома(
            основа(с, "добыча", "и1", "и2", "к1"),
            8,
            0,
            вещь(net.minecraft.world.item.Items.WOODEN_PICKAXE),
            вещь(net.minecraft.world.item.Items.WOODEN_AXE),
            вещь(net.minecraft.world.item.Items.WOODEN_SHOVEL),
            вещь(net.minecraft.world.item.Items.WOODEN_HOE)
         )
      ),
      new Проверка.Пункт(
         "Камень: без дома, рядом с тобой",
         "Дома нет, «Иди за мной» нажата. У Бори деревянные кирка, топор, лопата, мотыга и 8 брёвен. Стой рядом. Когда он начнёт копать, походи рядом с ямой и подойди к ней посмотреть. Потом отойди на 15 блоков и снова стой.",
         "Постоял ты: говорит, что накопает камня, копает рядом лесенку вниз. Ходишь рядом, подходишь к яме: копает дальше. Ты ушёл на 15: бросает, говорит своё и идёт за тобой, ямка остаётся. Ты встал: копает снова рядом, потом ставит верстак, делает каменные вещи и забирает верстак.",
         с -> {
            основа(с, "добыча", "и1", "и2", "к1");
            int y = земля(с.мир, 4491, -3002);
            с.наМесте(new net.minecraft.core.BlockPos(4491, y, -3002), 0.0F);
            с.заТобой();
            с.потом(
               б -> {
                  инвентарь(
                     б,
                     вещь(net.minecraft.world.item.Items.WOODEN_PICKAXE),
                     вещь(net.minecraft.world.item.Items.WOODEN_AXE),
                     вещь(net.minecraft.world.item.Items.WOODEN_SHOVEL),
                     вещь(net.minecraft.world.item.Items.WOODEN_HOE),
                     new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_LOG, 8)
                  );
                  б.teleportTo(4493.5, земля(с.мир, 4493, -3002), -3001.5);
               }
            );
         }
      ),
      new Проверка.Пункт(
         "Камень: кирка сломалась",
         "У Бори деревянная кирка, ей осталось 5 ударов, верстак и палки с собой, камня нет, навык «Шахта» открыт. Открой H, иди за ним и стой у его лесенки, пока он копает камень.",
         "Пятый камень ломает кирку. Ставит верстак рядом, говорит про кирку, делает новую каменную, верстак забирает и копает дальше. Ты стоишь у лесенки: он копает, к тебе туда-сюда не ходит. Потом дома делает каменные топор, лопату, мотыгу.",
         с -> {
            дома(
               основа(с, "добыча", "и1", "и2", "к1", "к2"),
               8,
               0,
               кирка(net.minecraft.world.item.Items.WOODEN_PICKAXE, 5),
               вещь(net.minecraft.world.item.Items.WOODEN_AXE),
               вещь(net.minecraft.world.item.Items.WOODEN_SHOVEL),
               вещь(net.minecraft.world.item.Items.WOODEN_HOE),
               вещь(net.minecraft.world.item.Items.CRAFTING_TABLE),
               new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK, 2)
            );
            открытьЕщё(с.мир, "borya", "шахта");
         }
      ),
      new Проверка.Пункт(
         "Камень: с нуля",
         "Ты в домике у входа. Открой H. Все навыки на каменные открыты, у Бори нет ни одной вещи, сундук пуст. Иди за ним и смотри.",
         "Уходит в рощу и рубит руками, топор там не делает. Дома делает одну деревянную кирку. Уходит за камнем, копает его и дома делает каменные меч, кирку, топор, лопату, мотыгу. Деревянных меча, топора, лопаты и мотыги не делает. Сделал каменную кирку: в H в ячейке кирки сразу она, не деревянная.",
         с -> {
            for (int[] д : ПроверкаДерево.РОЩА) {
               с.деревоНаЗемле(д[0], д[1]);
            }

            дома(основа(с, "добыча", "и1", "и2", "м1", "м2", "к1", "к2"), 0, 0);
         }
      )
   );

   private ПроверкаКамень() {
   }

   static void безСледов(net.minecraft.server.level.ServerLevel мир) {
      Path файл = файлНавыков(мир);
      if (Files.exists(файл)) {
         try {
            for (String строка : Files.readAllLines(файл)) {
               String[] вк = строка.strip().split(" ");
               if (вк.length == 2 && OpenSkills.открыт(вк[0], вк[1])) {
                  OpenSkills.переключить(вк[0], вк[1]);
               }
            }

            Files.delete(файл);
         } catch (IOException var7) {
            McFriend.LOGGER.warn("ПРОВЕРКА | камень: навыки не вернул", var7);
         }
      }

      КопаетКамень.копнул = null;
      List<Entry<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState>> было = new ArrayList<>(ВЫКОПАЛ.entrySet());
      Collections.reverse(было);

      for (Entry<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState> к : было) {
         мир.getChunk(к.getKey());
         мир.setBlock(к.getKey(), к.getValue(), 18);
      }

      for (net.minecraft.core.BlockPos p : ВЫКОПАЛ.keySet()) {
         for (net.minecraft.world.entity.item.ItemEntity e : мир.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(p).inflate(4.0))) {
            e.discard();
         }

         for (net.minecraft.core.BlockPos в : net.minecraft.core.BlockPos.betweenClosed(p.offset(-3, -2, -3), p.offset(3, 3, 3))) {
            if (мир.getBlockState(в).is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE)) {
               мир.setBlock(в, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
         }
      }

      if (!ВЫКОПАЛ.isEmpty()) {
         McFriend.LOGGER.info("ПРОВЕРКА | камень: засыпал {} клеток лесенки", ВЫКОПАЛ.size());
      }

      ВЫКОПАЛ.clear();
      int y = ПроверкаДерево.рельеф(мир, 4491, -3002);

      for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(4467, y - 4, -3026, 4515, y + 10, -2978)) {
         if (мир.getBlockState(p).is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE)) {
            мир.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
         }
      }

      for (net.minecraft.world.entity.item.ItemEntity e : мир.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(4465.0, y - 8, -3028.0, 4517.0, y + 20, -2976.0))) {
         e.discard();
      }
   }

   private static Path файлНавыков(net.minecraft.server.level.ServerLevel мир) {
      return мир.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("камень-навыки.txt");
   }

   private static void открытьЕщё(net.minecraft.server.level.ServerLevel мир, String ветка, String узел) {
      if (!OpenSkills.открыт(ветка, узел)) {
         OpenSkills.открыть(ветка, узел);

         try {
            Files.write(файлНавыков(мир), List.of(ветка + " " + узел), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
         } catch (IOException var4) {
            McFriend.LOGGER.warn("ПРОВЕРКА | камень: навык {} не записал", узел, var4);
         }
      }
   }

   private static void навыки(net.minecraft.server.level.ServerLevel мир, String... ид) {
      List<String> открыл = new ArrayList<>();
      List<String> нужны = List.of(ид);

      for (String[] вк : ВСЕ) {
         boolean нужен = нужны.contains(вк[1]);
         if (нужен && !OpenSkills.открыт(вк[0], вк[1])) {
            OpenSkills.открыть(вк[0], вк[1]);
            открыл.add(вк[0] + " " + вк[1]);
         } else if (!нужен && OpenSkills.открыт(вк[0], вк[1])) {
            OpenSkills.переключить(вк[0], вк[1]);
         }
      }

      try {
         Files.write(файлНавыков(мир), открыл);
      } catch (IOException var9) {
         McFriend.LOGGER.warn("ПРОВЕРКА | камень: список навыков не записал", var9);
      }
   }

   private static int земля(net.minecraft.server.level.ServerLevel мир, int x, int z) {
      мир.getChunk(x >> 4, z >> 4);
      return мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
   }

   private static Проверка.Сцена основа(Проверка.Сцена с, String... навыки) {
      навыки(с.мир, навыки);
      КопаетКамень.копнул = (где, что) -> ВЫКОПАЛ.putIfAbsent(где, что);
      return с;
   }

   private static void инвентарь(BoryaEntity б, net.minecraft.world.item.ItemStack... вещи) {
      б.bag().clearContent();
      б.bag().setItem(35, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT, 64));
      б.bag().setItem(36, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT, 64));

      for (net.minecraft.world.item.ItemStack s : вещи) {
         net.minecraft.world.item.ItemStack остаток = б.stow(s);
         if (!остаток.isEmpty()) {
            McFriend.LOGGER.warn("ПРОВЕРКА | камень: в инвентарь не влезло {}", остаток);
         }
      }

      б.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
      б.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, net.minecraft.world.item.ItemStack.EMPTY);
      б.flip("ходить за мной", false);
   }

   private static Проверка.Сцена дома(Проверка.Сцена с, int брёвен, int камня, net.minecraft.world.item.ItemStack... вещи) {
      net.minecraft.server.level.ServerLevel мир = с.мир;
      int x = ДОМ.getX();
      int z = ДОМ.getZ();
      int y = ПроверкаДерево.рельеф(мир, x, z);
      net.minecraft.core.BlockPos сундук = new net.minecraft.core.BlockPos(x + 2, y, z - 2);
      Placed.ставитНачал();

      try {
         с.домик(ДОМ, 3, true);
         мир.setBlock(new net.minecraft.core.BlockPos(x, y + 1, z + 3), net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState(), 2);
         мир.setBlock(new net.minecraft.core.BlockPos(x, y, z + 3), net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState(), 2);
         мир.setBlock(new net.minecraft.core.BlockPos(x - 3, y + 1, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
         мир.setBlock(new net.minecraft.core.BlockPos(x - 3, y, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
         net.minecraft.world.level.block.state.BlockState кровать = (net.minecraft.world.level.block.state.BlockState)net.minecraft.world.level.block.Blocks.BED.red().defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.NORTH);
         мир.setBlock(new net.minecraft.core.BlockPos(x - 2, y, z - 1), (net.minecraft.world.level.block.state.BlockState)кровать.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT), 2);
         мир.setBlock(new net.minecraft.core.BlockPos(x - 2, y, z - 2), (net.minecraft.world.level.block.state.BlockState)кровать.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 2);
         мир.setBlock(сундук, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 2);
         мир.setBlock(new net.minecraft.core.BlockPos(x + 2, y, z + 2), net.minecraft.world.level.block.Blocks.CRAFTING_TABLE.defaultBlockState(), 2);
      } finally {
         Placed.ставитКончил();
      }

      net.minecraft.world.Container ящик = Box.at(мир, сундук);
      if (ящик != null) {
         if (брёвен > 0) {
            ящик.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_LOG, брёвен));
         }

         if (камня > 0) {
            ящик.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE, камня));
         }
      }

      с.наМесте(new net.minecraft.core.BlockPos(x - 1, y, z + 1), -135.0F);
      net.minecraft.core.BlockPos кроватьБори = new net.minecraft.core.BlockPos(x - 2, y, z - 2);
      return с.потом(б -> {
         инвентарь(б, вещи);
         б.teleportTo(x + 0.5, y, z + 0.5);
         б.кровать().назначить(б, кроватьБори);
      });
   }

   private static net.minecraft.world.item.ItemStack вещь(net.minecraft.world.item.Item что) {
      return new net.minecraft.world.item.ItemStack(что);
   }

   private static net.minecraft.world.item.ItemStack кирка(net.minecraft.world.item.Item какая, int ударов) {
      net.minecraft.world.item.ItemStack к = new net.minecraft.world.item.ItemStack(какая);
      к.setDamageValue(к.getMaxDamage() - ударов);
      return к;
   }
}
