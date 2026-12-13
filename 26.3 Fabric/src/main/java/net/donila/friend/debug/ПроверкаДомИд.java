package net.donila.friend.debug;

import java.util.List;
import java.util.function.Consumer;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Presence;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Teleport;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.server.MinecraftServer;

final class ПроверкаДомИд {
   static final net.minecraft.core.BlockPos ДОМИК = new net.minecraft.core.BlockPos(4423, 0, -3103);
   static final int X = 4650;
   static final int Z = -3100;
   static final net.minecraft.core.BlockPos НОВЫЙ = new net.minecraft.core.BlockPos(4658, 0, -3086);
   static final net.minecraft.core.BlockPos НОВЫЙ_БЫЛ = new net.minecraft.core.BlockPos(4658, 0, -3114);
   static final net.minecraft.core.BlockPos ПЕЩЕРА = new net.minecraft.core.BlockPos(4643, 30, -3103);
   static final net.minecraft.core.BlockPos РУЧЕЙ_НИЗ = new net.minecraft.core.BlockPos(4686, 2, -3025);
   static final net.minecraft.core.BlockPos РУЧЕЙ_ВЕРХ = new net.minecraft.core.BlockPos(4674, 17, -3040);
   static final int[][] ЗАГОНЫ = new int[][]{{4642, -3100}, {4575, -3100}};
   static final int[][] КРОВАТИ = new int[][]{{4648, -3098}, {4646, -3098}, {4625, -3097}};
   private static net.minecraft.core.BlockPos пруд;
   static final List<Проверка.Пункт> ПУНКТЫ = List.of(
      new Проверка.Пункт("Иди домой: кнопка", "Нажми R.", "В колесе есть «Иди домой», кнопка не серая.", с -> далеко(с, 5)),
      new Проверка.Пункт(
         "Иди домой: ты стоишь рядом", "Нажми R, потом «Иди домой». Стой на месте.", "Боря говорит фразу и уходит домой, хоть ты и рядом.", с -> далеко(с, 5)
      ),
      new Проверка.Пункт(
         "Иди домой: пешком, без переноса",
         "Нажми R, потом «Иди домой». Убеги на восток дальше 150 блоков и открой H.",
         "В окне H Боря идёт домой сам, не переносится.",
         с -> далеко(с, 5)
      ),
      new Проверка.Пункт(
         "Иди домой: снова с тобой",
         "Нажми R, потом «Иди домой». Жди. Сцена сама поставит тебя у него на дороге.",
         "Боря добегает до тебя на 20 блоков и дальше домой не идёт. Он снова с тобой.",
         с -> далеко(с, 5).через(20, ПроверкаДомИд::когдаУшёл)
      ),
      new Проверка.Пункт(
         "Иди домой: ночь, зомби",
         "Ночь. Нажми R, потом «Иди домой». Смотри издали.",
         "На дороге два зомби. Боря обходит их стороной и бежит домой.",
         с -> далеко(с, 5).ночью().через(20, послеКнопки(40, б -> {
            зверь(б, net.minecraft.world.entity.EntityTypes.ZOMBIE, -20, 0);
            зверь(б, net.minecraft.world.entity.EntityTypes.ZOMBIE, -24, 2);
         }))
      ),
      new Проверка.Пункт(
         "Иди домой: дождь",
         "Идёт дождь. Постой 10 секунд. Потом отойди на 20 блоков.",
         "Ты стоишь: Боря прячется под крышу рядом. Ты пошёл: он идёт за тобой.",
         с -> далеко(с, 5).через(1, ПроверкаДомИд::дождь)
      ),
      new Проверка.Пункт(
         "Иди домой: устал, кровать по пути",
         "Нажми R, потом «Иди домой».",
         "Боря устал: ложится в кровать по дороге, отдыхает и идёт домой.",
         с -> далеко(с, 5).через(1, б -> {
            б.meters().set("энергия", 2.0);
            net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
            кровать(мир, КРОВАТИ[2][0], рельеф(мир, КРОВАТИ[2][0], КРОВАТИ[2][1]), КРОВАТИ[2][1]);
         })
      ),
      new Проверка.Пункт(
         "Иди домой: голоден",
         "Боря попросит еды: ответь «Нет». Потом нажми R и «Иди домой».",
         "Идёт домой. Зверь ближе 16 блоков: поохотится. Кругами не ходит.",
         с -> далеко(с, 5).через(1, б -> ПроверкаГолод.сытость(б, 2.5))
      ),
      new Проверка.Пункт(
         "Иди домой: застрял в загоне",
         "Отойди на восток дальше 60 блоков. На загон не смотри.",
         "Через 15–30 секунд Боря не в загоне: он ближе к дому и идёт сам.",
         с -> далеко(с, 8).через(1, б -> {
            загон(б);
            б.flip("ходить за мной", false);
            б.домой();
         })
      ),
      new Проверка.Пункт(
         "Иди домой: застрял под землёй",
         "Открой H: Боря в пещере под землёй. Закрой H. Смотри на землю перед собой 10 секунд. Потом отвернись на 5 секунд и повернись обратно.",
         "Пока смотришь, Боря не появляется. Повернулся обратно: он наверху и бежит на запад, к дому.",
         с -> далеко(с, 8).через(1, б -> {
            вПещеру(б);
            б.flip("ходить за мной", false);
            б.домой();
         }).через(3, ПроверкаДомИд::послеОкна)
      ),
      new Проверка.Пункт(
         "Окно H: перенос к тебе",
         "В начале Боря стоит рядом с тобой, на земле. Открой H и держи 20 секунд. Потом закрой.",
         "Через 2 секунды после открытия Боря в окне оказывается в загоне далеко от тебя и стоит там. Закрыл окно: через пару секунд он рядом с тобой.",
         с -> чисто(с).домик(ДОМИК).поле(4650, -3100, 5).через(1, ПроверкаДомИд::ждатьОкно)
      ),
      new Проверка.Пункт(
         "Дома без тебя: жизнь",
         "Открой H и смотри минуту.",
         "Боря у своего дома: бродит, смотрит на коров и на солнце. Столбом не стоит.",
         с -> далеко(с, 5).через(1, б -> {
            уДома(б);
            зверь(б, net.minecraft.world.entity.EntityTypes.COW, 6, 6);
            зверь(б, net.minecraft.world.entity.EntityTypes.COW, 8, 4);
         })
      ),
      new Проверка.Пункт(
         "Дома без тебя: ночь",
         "Ночь. Ляг в кровать рядом с тобой.",
         "Ночь пропускается. Утром открой H: Боря у своего дома.",
         с -> чисто(с).домик(ДОМИК).кровати().поле(4650, -3100, 5).ночью().через(1, б -> {
            уДома(б);
            net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
            кровать(мир, КРОВАТИ[0][0], рельеф(мир, КРОВАТИ[0][0], КРОВАТИ[0][1]), КРОВАТИ[0][1]);
         })
      ),
      new Проверка.Пункт(
         "Дома без тебя: пчела",
         "Открой H и смотри 30 секунд.",
         "Боря у своего дома. Через 2 секунды рядом с ним появляется пчела. Он пугается и убегает от неё. Потом возвращается к дому. Пока пчела там, пугается снова.",
         с -> далеко(с, 5).через(1, б -> {
            уДома(б);
            пчелаПослеОкна(б);
         })
      ),
      new Проверка.Пункт(
         "Дома без тебя: дождь", "Идёт дождь. Открой H.", "Боря сидит в доме или под крышей. По двору не бегает.", с -> далеко(с, 5).через(1, б -> {
            уДома(б);
            дождь(б);
         })
      ),
      new Проверка.Пункт(
         "Дом: кровать в поле на одну ночь",
         "Ночь. Ляг в кровать и проспи до утра. Утром нажми F9.",
         "F9 показывает дом Бори на прежнем месте, а не у этих кроватей.",
         с -> далеко(с, 5).ночью().через(1, б -> {
            net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
            кровать(мир, КРОВАТИ[0][0], рельеф(мир, КРОВАТИ[0][0], КРОВАТИ[0][1]), КРОВАТИ[0][1]);
            кровать(мир, КРОВАТИ[1][0], рельеф(мир, КРОВАТИ[1][0], КРОВАТИ[1][1]), КРОВАТИ[1][1]);
         })
      ),
      new Проверка.Пункт(
         "Дом: переезд за две ночи",
         "Новый домик стоит на суше в 16 блоках слева позади тебя. Проспи в нём две ночи подряд. После каждой нажми F9. Вторую ночь можно ускорить: /time add 12000.",
         "После первой ночи дом Бори старый. После второй: этот новый.",
         с -> {
            с.домик(НОВЫЙ);
            чисто(с).домик(ДОМИК).поле(4650, -3100, 5).ночью().через(1, б -> {
               net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
               int y = рельеф(мир, НОВЫЙ.getX(), НОВЫЙ.getZ());
               кровать(мир, НОВЫЙ.getX() - 1, y, НОВЫЙ.getZ());
               кровать(мир, НОВЫЙ.getX() + 1, y, НОВЫЙ.getZ());
               обжить(мир, НОВЫЙ);
               Presence.of(мир).побыть(с.ты.getUUID(), ДОМИК.atY(y), 600.0, мир.getGameTime() - 80000L);
            });
         }
      ),
      new Проверка.Пункт(
         "Иди домой: злится",
         "Нажми R, потом «Иди домой».",
         "Боря зол: говорит злую фразу и всё равно идёт домой.",
         с -> далеко(с, 5).через(1, б -> б.обиделсяДо(б.level().getGameTime() + 2400L))
      ),
      new Проверка.Пункт(
         "Иди домой: без сил",
         "Нажми R, потом «Иди домой».",
         "Боря без сил: говорит усталую фразу и идёт домой шагом.",
         с -> далеко(с, 5).через(1, б -> б.meters().set("энергия", 1.0))
      ),
      new Проверка.Пункт(
         "Злые вокруг Бори без тебя",
         "Ночь. Открой H и смотри 2 минуты.",
         "Вокруг его дома появляются зомби, скелеты, пауки.",
         с -> далеко(с, 5).ночью().через(1, ПроверкаДомИд::уДома)
      ),
      new Проверка.Пункт(
         "Иди домой: зомби бьёт, есть меч", "Ночь. Нажми R, потом «Иди домой».", "Зомби бьёт Борю. У Бори меч: он отбивается и идёт домой.", с -> {
            Проверка.Сцена сц = далеко(с, 5);
            OpenSkills.открыть("borya", "бой");

            for (String н : List.of("м1", "м2", "м3", "м4", "б1", "б2", "б3")) {
               OpenSkills.открыть("fight", н);
            }

            сц.ночью().через(1, ПроверкаДомИд::вооружить).через(20, послеКнопки(40, ПроверкаДомИд::бьёт));
         }
      ),
      new Проверка.Пункт(
         "Иди домой: зомби сбил в воду",
         "Нажми R, потом «Иди домой».",
         "Зомби сбивает Борю в пруд. Он вылезает на берег подальше от зомби.",
         с -> далеко(с, 5).через(20, послеКнопки(40, ПроверкаДомИд::вПруд))
      ),
      new Проверка.Пункт(
         "Дом: свой блок в яме",
         "Стой на месте и смотри на яму перед собой. Жди минуту.",
         "Боря в яме на своём блоке. Он вылезает, ломает блок с края ямы и остаётся наверху. В яме не сидит.",
         с -> чисто(с).домик(ДОМИК).поле(ПроверкаДомИд.ЯМА_БЛОК.getX() + 7, ПроверкаДомИд.ЯМА_БЛОК.getZ(), 7).через(1, ПроверкаДомИд::вЯме)
      ),
      new Проверка.Пункт(
         "Иди домой: скелет стреляет",
         "Нажми R, потом «Иди домой». Смотри Боре вслед.",
         "Справа стоит скелет. В Борю дважды попадает стрела. Он не останавливается и бежит дальше домой.",
         с -> далеко(с, 5).через(20, послеКнопки(10, ПроверкаДомИд::когдаБежит))
      ),
      new Проверка.Пункт(
         "Течение: пещерный ручей",
         "Стой на месте и смотри вниз по ручью.",
         "Ты в пещере у истока ручья, Боря внизу. Примерно за 20 секунд он поднимается к тебе по ручью, против течения.",
         с -> {
            Проверка.Сцена сц = чисто(с).домик(ДОМИК).поле(4650, -3100, 5).заТобой();
            сц.через(1, б -> вРучей(сц, б));
         }
      ),
      new Проверка.Пункт(
         "Иди домой: под землёй, ты не смотришь",
         "Ты стоишь спиной к Боре, он в пещере под землёй. Подожди 5 секунд и повернись назад.",
         "Боря уже наверху и бежит на запад, к дому. На месте не стоит.",
         с -> {
            Проверка.Сцена сц = далеко(с, 8);
            сц.через(1, б -> {
               сц.ты.teleportTo((net.minecraft.server.level.ServerLevel)б.level(), сц.ты.getX(), сц.ты.getY(), сц.ты.getZ(), java.util.Set.of(), -90.0F, 0.0F, false);
               сц.ты.setYHeadRot(-90.0F);
               вПещеру(б);
               б.flip("ходить за мной", false);
               б.домой();
            });
         }
      )
   );
   static final net.minecraft.core.BlockPos ЯМА_БЛОК = new net.minecraft.core.BlockPos(4422, 65, -3109);

   private ПроверкаДомИд() {
   }

   private static int рельеф(net.minecraft.server.level.ServerLevel мир, int x, int z) {
      return мир.getChunkSource().getGenerator().getBaseHeight(x, z, net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, мир, мир.getChunkSource().randomState());
   }

   static void безСледов(net.minecraft.server.level.ServerLevel мир) {
      if (пруд != null) {
         for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
               for (int dy = -2; dy <= -1; dy++) {
                  net.minecraft.core.BlockPos где = пруд.offset(dx, dy, dz);
                  if (!мир.getFluidState(где).isEmpty()) {
                     мир.setBlock(где, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 2);
                  }
               }
            }
         }

         пруд = null;
      }

      for (int[] з : ЗАГОНЫ) {
         int y = рельеф(мир, з[0], з[1]);

         for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
               for (int h = -1; h <= 4; h++) {
                  net.minecraft.core.BlockPos где = new net.minecraft.core.BlockPos(з[0] + dx, y + h, з[1] + dz);
                  if (мир.getBlockState(где).is(net.minecraft.world.level.block.Blocks.BEDROCK)) {
                     мир.setBlock(где, h < 0 ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                  }
               }
            }
         }

         for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
               for (int hx = 0; hx <= 4; hx++) {
                  net.minecraft.core.BlockPos где = new net.minecraft.core.BlockPos(з[0] + dx, y + hx, з[1] + dz);
                  if (мир.getBlockState(где).is(net.minecraft.world.level.block.Blocks.STONE)) {
                     мир.setBlock(где, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                  }
               }
            }
         }
      }

      for (int[] к : КРОВАТИ) {
         int y = рельеф(мир, к[0], к[1]);

         for (int hxx = -1; hxx <= 3; hxx++) {
            for (int dz = -1; dz <= 0; dz++) {
               net.minecraft.core.BlockPos где = new net.minecraft.core.BlockPos(к[0], y + hxx, к[1] + dz);
               if (мир.getBlockState(где).getBlock() instanceof net.minecraft.world.level.block.BedBlock) {
                  мир.setBlock(где, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
               }
            }
         }
      }

      int[] к = ЗАГОНЫ[0];
      int верх = рельеф(мир, к[0], к[1]);

      for (int dx = -2; dx <= 2; dx++) {
         for (int dzx = -2; dzx <= 2; dzx++) {
            for (int вy = мир.getMinY() + 5; вy < верх; вy++) {
               net.minecraft.core.BlockPos где = new net.minecraft.core.BlockPos(к[0] + dx, вy, к[1] + dzx);
               if (мир.getBlockState(где).is(net.minecraft.world.level.block.Blocks.BEDROCK)) {
                  мир.setBlock(где, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
               }
            }
         }
      }

      for (net.minecraft.core.BlockPos домик : List.of(НОВЫЙ, НОВЫЙ_БЫЛ)) {
         int y = рельеф(мир, домик.getX(), домик.getZ());

         for (int dx = -3; dx <= 3; dx++) {
            for (int dzx = -3; dzx <= 4; dzx++) {
               for (int hxx = 0; hxx <= 6; hxx++) {
                  net.minecraft.core.BlockPos где = new net.minecraft.core.BlockPos(домик.getX() + dx, y + hxx, домик.getZ() + dzx);
                  net.minecraft.world.level.block.state.BlockState что = мир.getBlockState(где);
                  if (что.is(net.minecraft.world.level.block.Blocks.OAK_PLANKS)
                     || что.is(net.minecraft.world.level.block.Blocks.OAK_DOOR)
                     || что.getBlock() instanceof net.minecraft.world.level.block.BedBlock
                     || что.is(net.minecraft.world.level.block.Blocks.CHEST)
                     || что.is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE)
                     || что.is(net.minecraft.world.level.block.Blocks.FURNACE)
                     || что.is(net.minecraft.world.level.block.Blocks.TORCH)) {
                     мир.setBlock(где, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), домик == НОВЫЙ_БЫЛ ? 3 : 2);
                  }
               }
            }
         }
      }
   }

   private static Проверка.Сцена далеко(Проверка.Сцена с, int даль) {
      return чисто(с).домик(ДОМИК).поле(4650, -3100, даль).заТобой().через(1, BoryaEntity::заМнойДалекоСразу);
   }

   private static Проверка.Сцена чисто(Проверка.Сцена с) {
      if (OpenSkills.открыт("borya", "бой")) {
         OpenSkills.переключить("borya", "бой");
      }

      OpenSkills.закрытьВетку("fight");
      MineProgress.сброс();
      с.ты.removeEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);
      return с;
   }

   private static int земля(net.minecraft.server.level.ServerLevel мир, int x, int z) {
      return мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
   }

   private static void уДома(BoryaEntity б) {
      HomeMemory.Дом дом = б.дом().дом();
      б.flip("ходить за мной", false);
      б.teleportTo(дом.x(), дом.низ(), дом.z());
      б.домой();
   }

   private static void кровать(net.minecraft.server.level.ServerLevel мир, int x, int y, int z) {
      net.minecraft.world.level.block.state.BlockState к = (net.minecraft.world.level.block.state.BlockState)net.minecraft.world.level.block.Blocks.BED.red().defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.NORTH);
      мир.setBlock(new net.minecraft.core.BlockPos(x, y, z), (net.minecraft.world.level.block.state.BlockState)к.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT), 2);
      мир.setBlock(new net.minecraft.core.BlockPos(x, y, z - 1), (net.minecraft.world.level.block.state.BlockState)к.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 2);
      Placed.of(мир).отметить(new net.minecraft.core.BlockPos(x, y, z));
      Placed.of(мир).отметить(new net.minecraft.core.BlockPos(x, y, z - 1));
   }

   private static void поставить(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где, net.minecraft.world.level.block.state.BlockState что) {
      мир.setBlock(где, что, 2);
      Placed.of(мир).отметить(где);
   }

   private static void обжить(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos центр) {
      int x = центр.getX();
      int z = центр.getZ();
      int y = рельеф(мир, x, z);

      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            for (int h = 0; h <= 4; h++) {
               net.minecraft.core.BlockPos где = new net.minecraft.core.BlockPos(x + dx, y + h, z + dz);
               net.minecraft.world.level.block.state.BlockState что = мир.getBlockState(где);
               if (что.is(net.minecraft.world.level.block.Blocks.OAK_PLANKS) || что.is(net.minecraft.world.level.block.Blocks.OAK_DOOR)) {
                  Placed.of(мир).отметить(где);
               }
            }
         }
      }

      поставить(мир, new net.minecraft.core.BlockPos(x - 1, y, z + 1), net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
      поставить(мир, new net.minecraft.core.BlockPos(x + 1, y, z + 1), net.minecraft.world.level.block.Blocks.CRAFTING_TABLE.defaultBlockState());
      поставить(мир, new net.minecraft.core.BlockPos(x, y, z - 1), net.minecraft.world.level.block.Blocks.FURNACE.defaultBlockState());
      поставить(мир, new net.minecraft.core.BlockPos(x, y + 1, z - 1), net.minecraft.world.level.block.Blocks.TORCH.defaultBlockState());
   }

   private static void загон(BoryaEntity б) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
      net.minecraft.core.BlockPos у = new net.minecraft.core.BlockPos(б.getBlockX(), рельеф(мир, б.getBlockX(), б.getBlockZ()), б.getBlockZ());
      б.teleportTo(у.getX() + 0.5, у.getY(), у.getZ() + 0.5);

      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            мир.setBlock(у.offset(dx, -1, dz), net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState(), 2);
            boolean стена = Math.abs(dx) == 2 || Math.abs(dz) == 2;

            for (int h = 0; h <= 2; h++) {
               мир.setBlock(у.offset(dx, h, dz), стена ? net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
         }
      }
   }

   private static void вПещеру(BoryaEntity б) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
      net.minecraft.core.BlockPos лучше = null;
      double ближе = Double.MAX_VALUE;

      for (net.minecraft.core.BlockPos к : net.minecraft.core.BlockPos.betweenClosed(ПЕЩЕРА.offset(-4, -3, -4), ПЕЩЕРА.offset(4, 3, 4))) {
         boolean пол = !мир.getBlockState(к.below()).getCollisionShape(мир, к.below()).isEmpty() && мир.getFluidState(к.below()).isEmpty();
         boolean пусто = мир.getBlockState(к).isAir() && мир.getBlockState(к.above()).isAir();
         if (пол && пусто && к.distSqr(ПЕЩЕРА) < ближе) {
            ближе = к.distSqr(ПЕЩЕРА);
            лучше = к.immutable();
         }
      }

      net.minecraft.core.BlockPos тут = лучше == null ? ПЕЩЕРА : лучше;
      б.teleportTo(тут.getX() + 0.5, тут.getY(), тут.getZ() + 0.5);
      б.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
   }

   private static void послеОкна(BoryaEntity б) {
      Проверка.ждать(кто -> !кто.isAlive() || Teleport.окноОткрыто(кто), кто -> Проверка.ждать(к -> !к.isAlive() || !Teleport.окноОткрыто(к), к -> {
         if (к.isAlive() && к.getY() < к.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, к.getBlockX(), к.getBlockZ()) - 5) {
            к.tasks().прервать(к, "окно H закрыто");
         }
      }));
   }

   private static void скелет(BoryaEntity б) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
      net.minecraft.world.entity.Mob м = (net.minecraft.world.entity.Mob)net.minecraft.world.entity.EntityTypes.SKELETON.create(мир, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
      int x = б.getBlockX() + 4;
      int z = б.getBlockZ() - 12;
      м.snapTo(x + 0.5, земля(мир, x, z), z + 0.5, 0.0F, 0.0F);
      м.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LEATHER_HELMET));
      м.setNoAi(true);
      м.setPersistenceRequired();
      мир.addFreshEntity(м);
      м.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, б.position());
      стрела(б, м);
      Проверка.через(50, кто -> {
         if (кто.isAlive() && м.isAlive()) {
            стрела(кто, м);
         }
      });
   }

   private static void когдаБежит(BoryaEntity б) {
      double x = б.getX();
      double z = б.getZ();
      Проверка.ждать(кто -> !кто.isAlive() || Math.hypot(кто.getX() - x, кто.getZ() - z) >= 10.0, кто -> {
         if (кто.isAlive()) {
            скелет(кто);
         }
      });
   }

   private static void стрела(BoryaEntity б, net.minecraft.world.entity.Mob стрелок) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
      net.minecraft.world.entity.projectile.arrow.Arrow а = (net.minecraft.world.entity.projectile.arrow.Arrow)net.minecraft.world.entity.EntityTypes.ARROW.create(мир, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
      net.minecraft.world.phys.Vec3 от = стрелок.position().subtract(б.position()).multiply(1.0, 0.0, 1.0).normalize();
      net.minecraft.world.phys.Vec3 цель = б.position().add(б.getDeltaMovement()).add(0.0, б.getBbHeight() * 0.6, 0.0);
      net.minecraft.world.phys.Vec3 старт = цель.add(от.scale(2.0));
      а.setOwner(стрелок);
      а.setPos(старт.x, старт.y, старт.z);
      а.setBaseDamage(1.0);
      а.shoot(-от.x, 0.0, -от.z, 2.2F, 0.0F);
      мир.addFreshEntity(а);
   }

   private static void пчела(BoryaEntity б) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
      net.minecraft.world.entity.Mob м = (net.minecraft.world.entity.Mob)net.minecraft.world.entity.EntityTypes.BEE.create(мир, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
      м.snapTo(б.getX() + 1.5, б.getY() + 1.0, б.getZ(), 0.0F, 0.0F);
      м.setPersistenceRequired();
      мир.addFreshEntity(м);
   }

   private static void пчелаПослеОкна(BoryaEntity б) {
      if (б.isAlive()) {
         if (!Teleport.окноОткрыто(б)) {
            Проверка.через(5, ПроверкаДомИд::пчелаПослеОкна);
         } else {
            Проверка.через(40, кто -> {
               if (кто.isAlive()) {
                  пчела(кто);
               }
            });
         }
      }
   }

   private static void вРучей(Проверка.Сцена с, BoryaEntity б) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
      мир.getChunk(РУЧЕЙ_НИЗ.getX() >> 4, РУЧЕЙ_НИЗ.getZ() >> 4);
      мир.getChunk(РУЧЕЙ_ВЕРХ.getX() >> 4, РУЧЕЙ_ВЕРХ.getZ() >> 4);
      float поворот = (float)Math.toDegrees(
         Math.atan2(-(РУЧЕЙ_НИЗ.getX() - РУЧЕЙ_ВЕРХ.getX()), РУЧЕЙ_НИЗ.getZ() - РУЧЕЙ_ВЕРХ.getZ())
      );
      с.ты.teleportTo(мир, РУЧЕЙ_ВЕРХ.getX() + 0.5, РУЧЕЙ_ВЕРХ.getY(), РУЧЕЙ_ВЕРХ.getZ() + 0.5, java.util.Set.of(), поворот, 25.0F, false);
      с.ты.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 2400, 0, false, false));
      б.teleportTo(РУЧЕЙ_НИЗ.getX() + 0.5, РУЧЕЙ_НИЗ.getY(), РУЧЕЙ_НИЗ.getZ() + 0.5);
      б.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
      б.flip("ходить за мной", true);
   }

   private static void зверь(BoryaEntity б, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> вид, int dx, int dz) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
      net.minecraft.world.entity.Mob м = (net.minecraft.world.entity.Mob)вид.create(мир, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
      int x = б.getBlockX() + dx;
      int z = б.getBlockZ() + dz;
      м.snapTo(x + 0.5, земля(мир, x, z), z + 0.5, 0.0F, 0.0F);
      м.setPersistenceRequired();
      мир.addFreshEntity(м);
   }

   private static Consumer<BoryaEntity> послеКнопки(int тиков, Consumer<BoryaEntity> что) {
      return new Consumer<BoryaEntity>() {
         public void accept(BoryaEntity б) {
            if (б.isAlive()) {
               if (б.домойПоКнопке()) {
                  Проверка.через(тиков, что);
               } else {
                  Проверка.через(5, this);
               }
            }
         }
      };
   }

   private static void тыВпереди(BoryaEntity б) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
      HomeMemory.Дом дом = б.дом().дом();
      net.minecraft.server.level.ServerPlayer ты = (net.minecraft.server.level.ServerPlayer)мир.getServer().getPlayerList().getPlayers().stream().findFirst().orElse(null);
      if (дом != null && ты != null && б.домойПоКнопке()) {
         double dx = дом.x() - б.getX();
         double dz = дом.z() - б.getZ();
         double до = Math.hypot(dx, dz);
         if (!(до < 40.0)) {
            int x = (int)Math.floor(б.getX() + dx / до * 30.0);
            int z = (int)Math.floor(б.getZ() + dz / до * 30.0);

            label41:
            for (int r = 0; r <= 6; r++) {
               for (int ax = -r; ax <= r; ax++) {
                  for (int az = -r; az <= r; az++) {
                     мир.getChunk(x + ax >> 4, z + az >> 4);
                     net.minecraft.core.BlockPos к = new net.minecraft.core.BlockPos(x + ax, земля(мир, x + ax, z + az), z + az);
                     if (мир.getFluidState(к).isEmpty() && мир.getFluidState(к.below()).isEmpty()) {
                        x += ax;
                        z += az;
                        break label41;
                     }
                  }
               }
            }

            float поворот = (float)Math.toDegrees(Math.atan2(-(б.getX() - (x + 0.5)), б.getZ() - (z + 0.5)));
            ты.teleportTo(мир, x + 0.5, земля(мир, x, z), z + 0.5, java.util.Set.of(), поворот, 0.0F, false);
         }
      }
   }

   private static void когдаУшёл(BoryaEntity б) {
      if (б.isAlive()) {
         net.minecraft.server.level.ServerPlayer ты = (net.minecraft.server.level.ServerPlayer)((net.minecraft.server.level.ServerLevel)б.level()).getServer().getPlayerList().getPlayers().stream().findFirst().orElse(null);
         if (б.домойПоКнопке() && ты != null && б.distanceTo(ты) > 65.0) {
            тыВпереди(б);
         } else {
            Проверка.через(10, ПроверкаДомИд::когдаУшёл);
         }
      }
   }

   private static void ждатьОкно(BoryaEntity б) {
      if (б.isAlive()) {
         if (!Teleport.окноОткрыто(б)) {
            Проверка.через(5, ПроверкаДомИд::ждатьОкно);
         } else {
            Проверка.через(40, кто -> {
               net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)кто.level();
               int x = 4575;
               кто.teleportTo(x + 0.5, земля(мир, x, -3100), -3099.5);
               загон(кто);
               кто.flip("ходить за мной", true);
            });
         }
      }
   }

   private static void бьёт(BoryaEntity б) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
      net.minecraft.world.entity.Mob з = (net.minecraft.world.entity.Mob)net.minecraft.world.entity.EntityTypes.ZOMBIE.create(мир, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
      int x = б.getBlockX() - 2;
      int z = б.getBlockZ();
      з.snapTo(x + 0.5, земля(мир, x, z), z + 0.5, 0.0F, 0.0F);
      з.setPersistenceRequired();
      мир.addFreshEntity(з);
      б.hurtOrSimulate(б.damageSources().mobAttack(з), 2.0F);
   }

   private static void вооружить(BoryaEntity б) {
      б.bag().setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD));
      б.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_HELMET));
      б.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_CHESTPLATE));
      б.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_LEGGINGS));
      б.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_BOOTS));
   }

   private static void вПруд(BoryaEntity б) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
      int bx = б.getBlockX();
      int bz = б.getBlockZ();
      int y = земля(мир, bx, bz + 5);
      net.minecraft.core.BlockPos ц = new net.minecraft.core.BlockPos(bx, y, bz + 5);
      пруд = ц;

      for (int dx = -4; dx <= 4; dx++) {
         for (int dz = -4; dz <= 4; dz++) {
            for (int dy = -2; dy <= 3; dy++) {
               мир.setBlock(ц.offset(dx, dy, dz), dy < 0 ? net.minecraft.world.level.block.Blocks.WATER.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
         }
      }

      net.minecraft.world.entity.Mob первый = null;

      for (int dx : new int[]{-1, 1}) {
         net.minecraft.world.entity.Mob м = (net.minecraft.world.entity.Mob)net.minecraft.world.entity.EntityTypes.ZOMBIE.create(мир, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
         int x = bx + dx;
         int z = bz - 2;
         м.snapTo(x + 0.5, земля(мир, x, z), z + 0.5, 0.0F, 0.0F);
         м.setPersistenceRequired();
         мир.addFreshEntity(м);
         первый = первый == null ? м : первый;
      }

      б.teleportTo(bx + 0.5, y - 1, bz + 2.5);
      б.hurtOrSimulate(б.damageSources().mobAttack(первый), 3.0F);
   }

   private static void дождь(BoryaEntity б) {
      MinecraftServer сервер = б.level().getServer();
      net.donila.friend.port.WorldCycles.setWeather(сервер.overworld(), 0, 24000, true, false);
      Проверка.погодаТебе(сервер, true);
   }

   private static void вЯме(BoryaEntity б) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)б.level();
      мир.setBlock(ЯМА_БЛОК, net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState(), 3);
      б.постройка().положил(ЯМА_БЛОК);
      б.flip("ходить за мной", false);
      б.teleportTo(ЯМА_БЛОК.getX() + 0.5, ЯМА_БЛОК.getY() + 1.0, ЯМА_БЛОК.getZ() + 0.5);
      б.домой();
   }
}
