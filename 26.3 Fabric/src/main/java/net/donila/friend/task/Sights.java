package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BaseTorchBlock;
import net.minecraft.world.level.block.TransparentBlock;

public final class Sights {
   private static final int LIMIT = 256;
   static final double ПОЛЕ = 60.0;
   private static final double НЕБО_ДАЛЬ = 96.0;
   private static final int ЯРКО = 10;
   private static final int ПРИМЕТ_ВИДА = 12;

   private Sights() {
   }

   static boolean живое(net.minecraft.world.entity.Entity кто) {
      return кто.isAlive() && (кто instanceof net.minecraft.world.entity.animal.Animal || Lines.знаем(кто)) && !Threat.угроза(кто) && !Lines.боится(кто);
   }

   static boolean видно(net.minecraft.world.entity.Entity who, net.minecraft.world.entity.Entity кого) {
      return видно(who, who.getEyePosition(), кого);
   }

   public static boolean видитТебя(net.minecraft.world.entity.Entity who, net.minecraft.world.entity.Entity ты) {
      return видно(who, ты);
   }

   static net.minecraft.core.BlockPos откудаВидно(BoryaEntity who, net.minecraft.world.entity.Entity ты) {
      return Spots.near(
         who.level(),
         Spots.of(who.level()),
         ты.blockPosition(),
         2,
         4,
         4,
         3,
         who.blockPosition(),
         who.getBbHeight(),
         место -> видноОттуда(who, место, ты)
      );
   }

   public static boolean передГлазами(net.minecraft.world.entity.Entity who, net.minecraft.world.phys.Vec3 точка) {
      net.minecraft.world.phys.Vec3 до = точка.subtract(who.getEyePosition());
      double длина = до.length();
      return длина < 0.01 ? true : who.getViewVector(1.0F).dot(до) / длина >= Math.cos(Math.toRadians(60.0));
   }

   static boolean видит(net.minecraft.world.entity.Entity who, net.minecraft.world.entity.Entity кого) {
      return передГлазами(who, кого.getBoundingBox().getCenter()) && видно(who, кого);
   }

   static boolean видитЧасть(net.minecraft.world.entity.Entity who, net.minecraft.world.entity.Entity кого) {
      if (кого.level() != who.level()) {
         return false;
      } else {
         net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();

         for (net.minecraft.world.phys.Vec3 точка : точки(кого.getBoundingBox())) {
            if (передГлазами(who, точка) && видноТочку(who, глаза, точка)) {
               return true;
            }
         }

         return false;
      }
   }

   static boolean видноЧасть(net.minecraft.world.entity.Entity who, net.minecraft.world.entity.Entity кого) {
      if (кого.level() != who.level()) {
         return false;
      } else {
         net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();

         for (net.minecraft.world.phys.Vec3 точка : точки(кого.getBoundingBox())) {
            if (видноТочку(who, глаза, точка)) {
               return true;
            }
         }

         return false;
      }
   }

   static boolean видитЧастьСпереди(net.minecraft.world.entity.Entity who, net.minecraft.world.entity.Entity кого) {
      if (кого.level() != who.level()) {
         return false;
      } else {
         net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
         double смотритX = -Math.sin(Math.toRadians(who.getYHeadRot()));
         double смотритZ = Math.cos(Math.toRadians(who.getYHeadRot()));

         for (net.minecraft.world.phys.Vec3 точка : точки(кого.getBoundingBox())) {
            double dx = точка.x - глаза.x;
            double dz = точка.z - глаза.z;
            boolean спереди = dx * dx + dz * dz < 1.0E-4 || смотритX * dx + смотритZ * dz >= 0.0;
            if (спереди && видноТочку(who, глаза, точка)) {
               return true;
            }
         }

         return false;
      }
   }

   private static List<net.minecraft.world.phys.Vec3> точки(net.minecraft.world.phys.AABB коробка) {
      net.minecraft.world.phys.AABB внутри = коробка.deflate(0.1);
      net.minecraft.world.phys.Vec3 середина = коробка.getCenter();
      List<net.minecraft.world.phys.Vec3> точки = new ArrayList<>();
      точки.add(середина);
      точки.add(new net.minecraft.world.phys.Vec3(середина.x, внутри.maxY, середина.z));

      for (double x : new double[]{внутри.minX, внутри.maxX}) {
         for (double y : new double[]{внутри.minY, внутри.maxY}) {
            for (double z : new double[]{внутри.minZ, внутри.maxZ}) {
               точки.add(new net.minecraft.world.phys.Vec3(x, y, z));
            }
         }
      }

      return точки;
   }

   static boolean видитТочку(net.minecraft.world.entity.Entity who, net.minecraft.world.phys.Vec3 точка) {
      return передГлазами(who, точка) && видноКлетку(who, net.minecraft.core.BlockPos.containing(точка));
   }

   static boolean видноОттуда(net.minecraft.world.entity.Entity who, net.minecraft.core.BlockPos стоять, net.minecraft.world.entity.Entity кого) {
      return видно(who, new net.minecraft.world.phys.Vec3(стоять.getX() + 0.5, стоять.getY() + who.getEyeHeight(), стоять.getZ() + 0.5), кого);
   }

   private static boolean видно(net.minecraft.world.entity.Entity who, net.minecraft.world.phys.Vec3 от, net.minecraft.world.entity.Entity кого) {
      return кого.level() != who.level() ? false : видноТочку(who, от, кого.getEyePosition());
   }

   static boolean видноТочку(net.minecraft.world.entity.Entity who, net.minecraft.world.phys.Vec3 от, net.minecraft.world.phys.Vec3 до) {
      if (от.distanceToSqr(до) > 16384.0) {
         return false;
      } else {
         net.minecraft.world.level.Level мир = who.level();
         Boolean заслонило = (Boolean)net.minecraft.world.level.BlockGetter.traverseBlocks(от, до, net.minecraft.world.phys.shapes.CollisionContext.of(who), (тело, клетка) -> {
            net.minecraft.world.level.block.state.BlockState блок = мир.getBlockState(клетка);
            if (сквозной(блок)) {
               return null;
            } else {
               return блок.getVisualShape(мир, клетка, тело).clip(от, до, клетка) != null ? Boolean.TRUE : null;
            }
         }, тело -> Boolean.FALSE);
         return !заслонило;
      }
   }

   static boolean небоВидно(net.minecraft.world.entity.Entity who, net.minecraft.world.phys.Vec3 куда) {
      return открыто(who, куда, 96.0);
   }

   static boolean открыто(net.minecraft.world.entity.Entity who, net.minecraft.world.phys.Vec3 куда, double даль) {
      net.minecraft.world.level.Level мир = who.level();
      net.minecraft.world.phys.Vec3 от = who.getEyePosition();
      net.minecraft.world.phys.Vec3 до = от.add(куда.normalize().scale(даль));
      int верх = мир.getMaxY();
      Boolean заслонило = (Boolean)net.minecraft.world.level.BlockGetter.traverseBlocks(от, до, net.minecraft.world.phys.shapes.CollisionContext.of(who), (тело, клетка) -> {
         if (клетка.getY() < верх && мир.isLoaded(клетка)) {
            net.minecraft.world.level.block.state.BlockState блок = мир.getBlockState(клетка);
            if (сквозной(блок)) {
               return null;
            } else {
               return блок.getVisualShape(мир, клетка, тело).clip(от, до, клетка) != null ? Boolean.TRUE : null;
            }
         } else {
            return Boolean.FALSE;
         }
      }, тело -> Boolean.FALSE);
      return !заслонило;
   }

   static double открытоНа(net.minecraft.world.entity.Entity who, net.minecraft.world.phys.Vec3 куда, double даль) {
      net.minecraft.world.level.Level мир = who.level();
      net.minecraft.world.phys.Vec3 от = who.getEyePosition();
      net.minecraft.world.phys.Vec3 до = от.add(куда.normalize().scale(даль));
      int верх = мир.getMaxY();
      return (Double)net.minecraft.world.level.BlockGetter.traverseBlocks(от, до, net.minecraft.world.phys.shapes.CollisionContext.of(who), (тело, клетка) -> {
         if (клетка.getY() < верх && мир.isLoaded(клетка)) {
            net.minecraft.world.level.block.state.BlockState блок = мир.getBlockState(клетка);
            if (сквозной(блок)) {
               return null;
            } else {
               net.minecraft.world.phys.BlockHitResult попал = блок.getVisualShape(мир, клетка, тело).clip(от, до, клетка);
               return попал != null ? попал.getLocation().distanceTo(от) : null;
            }
         } else {
            return даль;
         }
      }, тело -> даль);
   }

   static boolean видноКлетку(net.minecraft.world.entity.Entity who, net.minecraft.core.BlockPos где) {
      return видноДоКлетки(who, где, net.minecraft.world.phys.Vec3.atCenterOf(где));
   }

   public static boolean видноВКлетке(net.minecraft.world.entity.Entity who, net.minecraft.core.BlockPos где) {
      net.minecraft.world.phys.Vec3 с = net.minecraft.world.phys.Vec3.atCenterOf(где);
      net.minecraft.world.phys.Vec3[] точки = new net.minecraft.world.phys.Vec3[]{
         с,
         с.add(0.0, 0.45, 0.0),
         с.add(0.45, 0.2, 0.0),
         с.add(-0.45, 0.2, 0.0),
         с.add(0.0, 0.2, 0.45),
         с.add(0.0, 0.2, -0.45)
      };

      for (net.minecraft.world.phys.Vec3 точка : точки) {
         if (видноДоКлетки(who, где, точка)) {
            return true;
         }
      }

      return false;
   }

   private static boolean видноДоКлетки(net.minecraft.world.entity.Entity who, net.minecraft.core.BlockPos где, net.minecraft.world.phys.Vec3 до) {
      net.minecraft.world.level.Level мир = who.level();
      net.minecraft.world.phys.Vec3 от = who.getEyePosition();
      if (от.distanceToSqr(до) > 2304.0) {
         return false;
      } else {
         Boolean заслонило = (Boolean)net.minecraft.world.level.BlockGetter.traverseBlocks(от, до, net.minecraft.world.phys.shapes.CollisionContext.of(who), (тело, клетка) -> {
            if (клетка.equals(где)) {
               return Boolean.FALSE;
            } else {
               net.minecraft.world.level.block.state.BlockState блок = мир.getBlockState(клетка);
               if (сквозной(блок)) {
                  return null;
               } else {
                  return блок.getVisualShape(мир, клетка, тело).clip(от, до, клетка) != null ? Boolean.TRUE : null;
               }
            }
         }, тело -> Boolean.FALSE);
         return !заслонило;
      }
   }

   static Sights.Примета примета(net.minecraft.world.level.block.state.BlockState state) {
      if (state.is(net.minecraft.tags.BlockTags.LEAVES)) {
         return Sights.Примета.ЛИСТВА;
      } else if (state.is(net.minecraft.world.level.block.Blocks.WATER)) {
         return Sights.Примета.ВОДА;
      } else if (state.getLightEmission() >= 10) {
         return Sights.Примета.СВЕТ;
      } else if (state.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS)
         || state.is(net.minecraft.tags.BlockTags.FLOWERS)
         || state.is(net.minecraft.world.level.block.Blocks.RED_MUSHROOM)
         || state.is(net.minecraft.world.level.block.Blocks.BROWN_MUSHROOM)) {
         return Sights.Примета.ЦВЕТОК;
      } else if (руда(state)) {
         return Sights.Примета.РУДА;
      } else {
         return curious(state) ? Sights.Примета.ВЕЩЬ : null;
      }
   }

   private static boolean руда(net.minecraft.world.level.block.state.BlockState state) {
      return state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("coal_ores")))
         || state.is(net.minecraft.tags.BlockTags.IRON_ORES)
         || state.is(net.minecraft.tags.BlockTags.COPPER_ORES)
         || state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("gold_ores")))
         || state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("redstone_ores")))
         || state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("lapis_ores")))
         || state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("diamond_ores")))
         || state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("emerald_ores")))
         || state.is(net.minecraft.world.level.block.Blocks.NETHER_QUARTZ_ORE)
         || state.is(net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS);
   }

   static List<Sights.Приметное> приметное(net.minecraft.world.level.Level level, net.minecraft.world.entity.Entity who, int radius, int height, net.minecraft.util.RandomSource жребий) {
      Sights.Примета[] все = Sights.Примета.values();
      List<List<Sights.Приметное>> по = new ArrayList<>();
      int[] всего = new int[все.length];

      for (int i = 0; i < все.length; i++) {
         по.add(new ArrayList<>());
      }

      net.minecraft.core.BlockPos centre = who.blockPosition();
      int minX = centre.getX() - radius;
      int maxX = centre.getX() + radius;
      int minZ = centre.getZ() - radius;
      int maxZ = centre.getZ() + radius;
      int minY = Math.max(level.getMinY(), centre.getY() - height);
      int maxY = Math.min(level.getMaxY() - 1, centre.getY() + height);

      for (int cx = minX >> 4; cx <= maxX >> 4; cx++) {
         for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++) {
            net.minecraft.world.level.chunk.LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
            if (chunk != null) {
               for (int sy = minY >> 4; sy <= maxY >> 4; sy++) {
                  int index = chunk.getSectionIndexFromSectionY(sy);
                  if (index >= 0 && index < chunk.getSections().length) {
                     net.minecraft.world.level.chunk.LevelChunkSection section = chunk.getSection(index);
                     if (!section.hasOnlyAir() && section.maybeHas(state -> примета(state) != null)) {
                        int x0 = Math.max(minX, net.minecraft.core.SectionPos.sectionToBlockCoord(cx));
                        int x1 = Math.min(maxX, net.minecraft.core.SectionPos.sectionToBlockCoord(cx) + 15);
                        int y0 = Math.max(minY, net.minecraft.core.SectionPos.sectionToBlockCoord(sy));
                        int y1 = Math.min(maxY, net.minecraft.core.SectionPos.sectionToBlockCoord(sy) + 15);
                        int z0 = Math.max(minZ, net.minecraft.core.SectionPos.sectionToBlockCoord(cz));
                        int z1 = Math.min(maxZ, net.minecraft.core.SectionPos.sectionToBlockCoord(cz) + 15);

                        for (int y = y0; y <= y1; y++) {
                           for (int x = x0; x <= x1; x++) {
                              for (int z = z0; z <= z1; z++) {
                                 Sights.Примета вид = примета(section.getBlockState(x & 15, y & 15, z & 15));
                                 if (вид != null) {
                                    int i = вид.ordinal();
                                    List<Sights.Приметное> взяли = по.get(i);
                                    Sights.Приметное это = new Sights.Приметное(вид, new net.minecraft.core.BlockPos(x, y, z));
                                    всего[i]++;
                                    if (взяли.size() < 12) {
                                       взяли.add(это);
                                    } else {
                                       int куда = жребий.nextInt(всего[i]);
                                       if (куда < 12) {
                                          взяли.set(куда, это);
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      List<Sights.Приметное> вышло = new ArrayList<>();

      for (List<Sights.Приметное> взяли : по) {
         вышло.addAll(взяли);
      }

      return вышло;
   }

   static boolean сквозной(net.minecraft.world.level.block.state.BlockState блок) {
      net.minecraft.world.level.block.Block b = блок.getBlock();
      return b instanceof net.minecraft.world.level.block.TransparentBlock || b instanceof net.minecraft.world.level.block.IronBarsBlock || b instanceof net.minecraft.world.level.block.FenceBlock || b instanceof net.minecraft.world.level.block.FenceGateBlock || b instanceof net.minecraft.world.level.block.WallBlock;
   }

   static List<Sights.Thing> around(net.minecraft.world.level.Level level, net.minecraft.world.entity.Entity who, int radius, int height) {
      List<Sights.Thing> found = new ArrayList<>();
      net.minecraft.core.BlockPos centre = who.blockPosition();
      net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(centre).inflate(radius, height, radius);

      for (net.minecraft.world.entity.Mob живой : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, box, кто -> живое(кто) && !Lines.издалека(кто))) {
         found.add(new Sights.Thing(живой.getType().getDescription().getString(), null, живой));
      }

      int minX = centre.getX() - radius;
      int maxX = centre.getX() + radius;
      int minZ = centre.getZ() - radius;
      int maxZ = centre.getZ() + radius;
      int minY = Math.max(level.getMinY(), centre.getY() - height);
      int maxY = Math.min(level.getMaxY() - 1, centre.getY() + height);

      for (int cx = minX >> 4; cx <= maxX >> 4; cx++) {
         for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++) {
            net.minecraft.world.level.chunk.LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
            if (chunk != null) {
               for (int sy = minY >> 4; sy <= maxY >> 4; sy++) {
                  int index = chunk.getSectionIndexFromSectionY(sy);
                  if (index >= 0 && index < chunk.getSections().length) {
                     net.minecraft.world.level.chunk.LevelChunkSection section = chunk.getSection(index);
                     if (!section.hasOnlyAir()
                        && section.maybeHas(Sights::curious)
                        && scan(
                           section,
                           found,
                           Math.max(minX, net.minecraft.core.SectionPos.sectionToBlockCoord(cx)),
                           Math.min(maxX, net.minecraft.core.SectionPos.sectionToBlockCoord(cx) + 15),
                           Math.max(minY, net.minecraft.core.SectionPos.sectionToBlockCoord(sy)),
                           Math.min(maxY, net.minecraft.core.SectionPos.sectionToBlockCoord(sy) + 15),
                           Math.max(minZ, net.minecraft.core.SectionPos.sectionToBlockCoord(cz)),
                           Math.min(maxZ, net.minecraft.core.SectionPos.sectionToBlockCoord(cz) + 15)
                        )) {
                        return found;
                     }
                  }
               }
            }
         }
      }

      return found;
   }

   private static boolean scan(net.minecraft.world.level.chunk.LevelChunkSection section, List<Sights.Thing> found, int x0, int x1, int y0, int y1, int z0, int z1) {
      for (int y = y0; y <= y1; y++) {
         for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
               net.minecraft.world.level.block.state.BlockState state = section.getBlockState(x & 15, y & 15, z & 15);
               if (curious(state)) {
                  found.add(new Sights.Thing(state.getBlock().getName().getString(), new net.minecraft.core.BlockPos(x, y, z), null));
                  if (found.size() >= 256) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   static boolean curious(net.minecraft.world.level.block.state.BlockState state) {
      net.minecraft.world.level.block.Block block = state.getBlock();
      if (block instanceof net.minecraft.world.level.block.AbstractChestBlock || block instanceof net.minecraft.world.level.block.AbstractFurnaceBlock || block instanceof net.minecraft.world.level.block.CraftingTableBlock || block instanceof net.minecraft.world.level.block.BaseTorchBlock) {
         return true;
      } else if (block instanceof net.minecraft.world.level.block.BedBlock) {
         return state.getValue(net.minecraft.world.level.block.BedBlock.PART) == net.minecraft.world.level.block.state.properties.BedPart.HEAD;
      } else {
         return block instanceof net.minecraft.world.level.block.DoorBlock ? state.getValue(net.minecraft.world.level.block.DoorBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER : false;
      }
   }

   record Thing(String what, net.minecraft.core.BlockPos cell, net.minecraft.world.entity.Entity animal) {
      net.minecraft.world.phys.Vec3 point() {
         return this.animal != null ? this.animal.getEyePosition() : net.minecraft.world.phys.Vec3.atCenterOf(this.cell);
      }

      net.minecraft.core.BlockPos where() {
         return this.animal != null ? this.animal.blockPosition() : this.cell;
      }

      Object key() {
         return this.animal != null ? this.animal.getUUID() : this.cell;
      }

      boolean still(net.minecraft.world.entity.Entity who, double reach) {
         return this.animal == null || this.animal.isAlive() && !this.animal.isRemoved() && this.animal.distanceTo(who) <= reach;
      }
   }

   static enum Примета {
      СВЕТ("на свет"),
      ЦВЕТОК("на цветок"),
      РУДА("на руду"),
      ВЕЩЬ("на вещь"),
      ЛИСТВА("на листву"),
      ВОДА("на воду");

      final String словами;

      private Примета(String словами) {
         this.словами = словами;
      }
   }

   record Приметное(Sights.Примета вид, net.minecraft.core.BlockPos где) {
   }
}
