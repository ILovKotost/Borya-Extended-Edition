package net.donila.friend.task;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;

public final class Печка {
   public static final int ДАЛЬ = 32;
   public static final int БУЛЫЖНИКА = 8;
   static final int ВХОД = 0;
   static final int ТОПЛИВО = 1;
   static final int ВЫХОД = 2;
   static final int УГОЛЬ_ГОРИТ = 1600;
   static final int ДОСКА_ГОРИТ = 300;
   private static final Map<net.minecraft.core.BlockPos, Печка.Сломал> СЛОМАЛ = new HashMap<>();

   private Печка() {
   }

   static net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity тут(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos p) {
      if (p != null && мир.getBlockState(p).is(net.minecraft.world.level.block.Blocks.FURNACE)) {
         return мир.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity печь ? печь : null;
      } else {
         return null;
      }
   }

   static int руды(net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity печь) {
      net.minecraft.world.item.ItemStack s = печь.getItem(0);
      return ЖелезныеВещи.сырьё(s) ? s.getCount() : 0;
   }

   static int слитков(net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity печь) {
      net.minecraft.world.item.ItemStack s = печь.getItem(2);
      return ЖелезныеВещи.слиток(s) ? s.getCount() : 0;
   }

   static int горит(net.minecraft.server.level.ServerLevel мир, net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity печь) {
      return печь.saveWithoutMetadata(мир.registryAccess()).getInt("lit_time_remaining").orElse(0);
   }

   static int огня(net.minecraft.server.level.ServerLevel мир, net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity печь) {
      net.minecraft.world.item.ItemStack s = печь.getItem(1);
      return горит(мир, печь) + s.getCount() * ((net.donila.friend.mixin.FurnaceFuelAccess)печь).borya$burnDuration(мир, s);
   }

   static boolean свободна(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos p) {
      net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity печь = тут(мир, p);
      if (печь != null && печь.getItem(0).isEmpty() && печь.getItem(2).isEmpty()) {
         for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            if (мир.getBlockState(p.relative(d)).is(net.minecraft.world.level.block.Blocks.HOPPER)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   static net.minecraft.core.BlockPos свободнаяРядом(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где, net.minecraft.core.BlockPos кроме) {return свободнаяРядом(мир,где,кроме,p->true);}

   static net.minecraft.core.BlockPos свободнаяРядом(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где, net.minecraft.core.BlockPos кроме, java.util.function.Predicate<net.minecraft.core.BlockPos> allow) {
      net.minecraft.core.BlockPos лучшая = null;
      double ближе = 1024.0;

      for (int кx = net.minecraft.core.SectionPos.blockToSectionCoord(где.getX() - 32); кx <= net.minecraft.core.SectionPos.blockToSectionCoord(где.getX() + 32); кx++) {
         for (int кz = net.minecraft.core.SectionPos.blockToSectionCoord(где.getZ() - 32); кz <= net.minecraft.core.SectionPos.blockToSectionCoord(где.getZ() + 32); кz++) {
            net.minecraft.world.level.chunk.LevelChunk кусок = мир.getChunkSource().getChunkNow(кx, кz);
            if (кусок != null) {
               net.minecraft.world.level.chunk.LevelChunkSection[] части = кусок.getSections();

               for (int ч = 0; ч < части.length; ч++) {
                  net.minecraft.world.level.chunk.LevelChunkSection часть = части[ч];
                  int низЧасти = net.minecraft.core.SectionPos.sectionToBlockCoord(кусок.getMinSectionY() + ч);
                  if (часть != null
                     && !часть.hasOnlyAir()
                     && низЧасти <= где.getY()+32 && низЧасти+15 >= где.getY()-32
                     && часть.maybeHas(s -> s.is(net.minecraft.world.level.block.Blocks.FURNACE))) {
                     for (int x = 0; x < 16; x++) {
                        for (int y = 0; y < 16; y++) {
                           for (int z = 0; z < 16; z++) {
                              if (часть.getBlockState(x, y, z).is(net.minecraft.world.level.block.Blocks.FURNACE)) {
                                 net.minecraft.core.BlockPos p = new net.minecraft.core.BlockPos(net.minecraft.core.SectionPos.sectionToBlockCoord(кx) + x, низЧасти + y, net.minecraft.core.SectionPos.sectionToBlockCoord(кz) + z);
                                 double д = p.distSqr(где);
                                 if (д <= ближе && !p.equals(кроме) && allow.test(p) && свободна(мир, p)) {
                                    ближе = д;
                                    лучшая = p;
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

      return лучшая;
   }

   static net.minecraft.core.BlockPos выбрать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos уДома) {
      ЗапасЖелеза ж = who.запасЖелеза();
      if (ж.плавит() != null) {
         return тут(мир, ж.плавит()) != null ? ж.плавит() : null;
      } else {
         if (who.care().assigned("furnace")) {
            var assigned = who.care().assignedPosition(мир, "furnace");
            return assigned != null && свободна(мир, assigned) ? assigned : null;
         }
         net.minecraft.core.BlockPos своя = ж.печка();
         if (своя != null && мир.isLoaded(своя)) {
            if (тут(мир, своя) == null) {
               ж.печка(null, false);
            } else if (свободна(мир, своя)) {
               return своя;
            }
         }

         return свободнаяРядом(мир, уДома, null,p->!who.care().parallel.contains(мир,p));
      }
   }

   static boolean вМешке(BoryaEntity who) {
      return Box.has(who.bag(), s -> s.is(net.minecraft.world.item.Items.FURNACE));
   }

   static boolean сделать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (!ДеревянныеВещи.вынутьКамень(who, 8)) {
         return false;
      } else {
         net.minecraft.world.item.ItemStack остаток = who.stow(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.FURNACE));
         if (!остаток.isEmpty()) {
            if (who.level() instanceof net.minecraft.server.level.ServerLevel dropWorld) who.spawnAtLocation(dropWorld, остаток);
         }

         McFriend.LOGGER.info("Боря: железо — сделал печку из {} булыжника", 8);
         return true;
      }
   }

   static boolean поставить(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      if (ДеревянныеВещи.можноПоставить(мир, who, где) && !Toss.take(who.bag(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.FURNACE), 1).isEmpty()) {
         if (!мир.getBlockState(где).isAir()) {
            мир.destroyBlock(где, false, who);
         }

         net.minecraft.core.Direction к = net.minecraft.core.Direction.getApproximateNearest(who.getX() - (где.getX() + 0.5), 0.0, who.getZ() - (где.getZ() + 0.5));
         net.minecraft.world.level.block.state.BlockState s = (net.minecraft.world.level.block.state.BlockState)net.minecraft.world.level.block.Blocks.FURNACE
            .defaultBlockState()
            .setValue(net.minecraft.world.level.block.AbstractFurnaceBlock.FACING, к.getAxis().isHorizontal() ? к : net.minecraft.core.Direction.NORTH);
         мир.setBlock(где, s, 3);
         мир.playSound(null, где, s.getSoundType().getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.8F);
         мир.gameEvent(net.minecraft.world.level.gameevent.GameEvent.BLOCK_PLACE, где, net.minecraft.world.level.gameevent.GameEvent.Context.of(who, s));
         who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
         return true;
      } else {
         return false;
      }
   }

   static boolean забрать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity печь = тут(мир, где);
      if (печь != null && печь.isEmpty()) {
         who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
         мир.destroyBlock(где, false, who);
         net.minecraft.world.item.ItemStack остаток = who.stow(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.FURNACE));
         if (!остаток.isEmpty()) {
            if (who.level() instanceof net.minecraft.server.level.ServerLevel dropWorld) who.spawnAtLocation(dropWorld, остаток);
         }

         return true;
      } else {
         return false;
      }
   }

   static int положитьРуду(BoryaEntity who, net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity печь, int сколько) {
      net.minecraft.world.item.ItemStack вход = печь.getItem(0);
      if (!вход.isEmpty() && !ЖелезныеВещи.сырьё(вход)) {
         return 0;
      } else {
         net.minecraft.world.Container мешок = who.bag();
         net.minecraft.world.item.Item вид = вход.isEmpty() ? чегоБольше(мешок, ЖелезныеВещи::сырьё) : вход.getItem();
         if (вид == null) {
            return 0;
         } else {
            int место = вход.isEmpty() ? new net.minecraft.world.item.ItemStack(вид).getMaxStackSize() : вход.getMaxStackSize() - вход.getCount();
            net.minecraft.world.item.ItemStack взял = Toss.take(мешок, new net.minecraft.world.item.ItemStack(вид), Math.min(сколько, место));
            if (взял.isEmpty()) {
               return 0;
            } else {
               if (вход.isEmpty()) {
                  печь.setItem(0, взял);
               } else {
                  вход.grow(взял.getCount());
                  печь.setChanged();
               }

               return взял.getCount();
            }
         }
      }
   }

   private static net.minecraft.world.item.Item чегоБольше(net.minecraft.world.Container мешок, Predicate<net.minecraft.world.item.ItemStack> что) {
      Map<net.minecraft.world.item.Item, Integer> счёт = new HashMap<>();

      for (int i = 0; i < мешок.getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack s = мешок.getItem(i);
         if (!s.isEmpty() && что.test(s)) {
            счёт.merge(s.getItem(), s.getCount(), Integer::sum);
         }
      }

      return счёт.entrySet().stream().max(Entry.comparingByValue()).map(Entry::getKey).orElse(null);
   }

   static boolean топить(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity печь, int руды) {
      int надо = руды * 200 - огня(мир, печь);
      if (надо <= 0) {
         return true;
      } else {
         net.minecraft.world.Container мешок = who.bag();
         net.minecraft.world.item.ItemStack топка = печь.getItem(1);
         net.minecraft.world.item.Item уголь = топка.isEmpty() ? чегоБольше(мешок, ЖелезныеВещи::уголь) : (ЖелезныеВещи.уголь(топка) ? топка.getItem() : null);
         if (уголь != null) {
            надо -= доложить(who, мир, печь, уголь, (надо + 1600 - 1) / 1600) * 1600;
            топка = печь.getItem(1);
         }

         if (надо <= 0) {
            return true;
         } else {
            if (топка.isEmpty() || ДеревянныеВещи.доска(топка)) {
               int досок = (надо + 300 - 1) / 300;
               ДеревянныеВещи.вДоски(who, мир, досок);
               net.minecraft.world.item.Item доска = топка.isEmpty() ? чегоБольше(мешок, ДеревянныеВещи::доска) : топка.getItem();
               if (доска != null) {
                  надо -= доложить(who, мир, печь, доска, досок) * 300;
               }
            }

            return надо <= 0;
         }
      }
   }

   private static int доложить(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity печь, net.minecraft.world.item.Item что, int сколько) {
      net.minecraft.world.item.ItemStack топка = печь.getItem(1);
      if (!топка.isEmpty() && !топка.is(что)) {
         return 0;
      } else {
         int место = топка.isEmpty() ? new net.minecraft.world.item.ItemStack(что).getMaxStackSize() : топка.getMaxStackSize() - топка.getCount();
         net.minecraft.world.item.ItemStack взял = Toss.take(who.bag(), new net.minecraft.world.item.ItemStack(что), Math.min(сколько, место));
         if (взял.isEmpty()) {
            return 0;
         } else {
            if (топка.isEmpty()) {
               печь.setItem(1, взял);
            } else {
               топка.grow(взял.getCount());
               печь.setChanged();
            }

            who.запасЖелеза().положилТопливо(мир, что);
            McFriend.LOGGER.info("Боря: железо — положил в печку топливо: {} × {}", взял.getCount(), что);
            return взял.getCount();
         }
      }
   }

   static boolean естьЧемТопить(BoryaEntity who) {
      return ЖелезныеВещи.угляУНего(who) > 0 || ДеревянныеВещи.вМешке(who).вДосках() > 0;
   }

   static int взятьСлитки(BoryaEntity who, net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity печь, int сколько) {
      net.minecraft.world.item.ItemStack выход = печь.getItem(2);
      if (ЖелезныеВещи.слиток(выход) && сколько > 0) {
         int n = Math.min(сколько, выход.getCount());
         net.minecraft.world.item.ItemStack остаток = who.stow(выход.split(n));
         if (!остаток.isEmpty()) {
            выход.grow(остаток.getCount());
         }

         печь.setChanged();
         return n - остаток.getCount();
      } else {
         return 0;
      }
   }

   static void убратьМоё(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где, int сколько) {
      net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity печь = тут(мир, где);
      if (печь != null) {
         int осталось = сколько;
         net.minecraft.world.item.ItemStack выход = печь.getItem(2);
         if (ЖелезныеВещи.слиток(выход)) {
            int n = Math.min(сколько, выход.getCount());
            выход.shrink(n);
            осталось = сколько - n;
         }

         net.minecraft.world.item.ItemStack вход = печь.getItem(0);
         if (осталось > 0 && ЖелезныеВещи.сырьё(вход)) {
            вход.shrink(Math.min(осталось, вход.getCount()));
         }

         печь.setChanged();
      }
   }

   static net.minecraft.server.level.ServerPlayer ктоУПечки(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos p) {
      net.minecraft.world.phys.Vec3 центр = net.minecraft.world.phys.Vec3.atCenterOf(p);
      net.minecraft.server.level.ServerPlayer сМеню = null;
      net.minecraft.server.level.ServerPlayer ближний = null;
      double ближеМеню = 64.0;
      double ближе = 36.0;

      for (net.minecraft.server.level.ServerPlayer игрок : мир.players()) {
         if (!игрок.isSpectator() && игрок.isAlive()) {
            double д = игрок.distanceToSqr(центр);
            if (игрок.containerMenu instanceof net.minecraft.world.inventory.AbstractFurnaceMenu && д <= ближеМеню) {
               ближеМеню = д;
               сМеню = игрок;
            }

            if (д <= ближе) {
               ближе = д;
               ближний = игрок;
            }
         }
      }

      return сМеню != null ? сМеню : ближний;
   }

   static int отнять(net.minecraft.server.level.ServerPlayer игрок, ЗапасЖелеза.Что что, net.minecraft.world.item.Item вещь, int сколько) {
      int осталось = сколько;
      net.minecraft.world.item.ItemStack вРуке = игрок.containerMenu.getCarried();
      if (подходит(вРуке, что, вещь)) {
         int n = Math.min(сколько, вРуке.getCount());
         вРуке.shrink(n);
         осталось = сколько - n;
      }

      net.minecraft.world.Container инвентарь = игрок.getInventory();

      for (int круг = 0; круг < 2 && осталось > 0; круг++) {
         for (int i = 0; i < инвентарь.getContainerSize() && осталось > 0; i++) {
            net.minecraft.world.item.ItemStack s = инвентарь.getItem(i);
            boolean годится = круг == 0 ? подходит(s, что, вещь) : что != ЗапасЖелеза.Что.ТОПЛИВО && ЖелезныеВещи.железо(s);
            if (!s.isEmpty() && годится) {
               int n = Math.min(осталось, s.getCount());
               s.shrink(n);
               осталось -= n;
            }
         }
      }

      инвентарь.setChanged();
      игрок.containerMenu.broadcastChanges();
      игрок.inventoryMenu.broadcastChanges();
      return сколько - осталось;
   }

   private static boolean подходит(net.minecraft.world.item.ItemStack s, ЗапасЖелеза.Что что, net.minecraft.world.item.Item вещь) {
      if (s.isEmpty()) {
         return false;
      } else {
         return switch (что) {
            case СЛИТКИ -> ЖелезныеВещи.слиток(s);
            case РУДА -> ЖелезныеВещи.сырьё(s);
            case ТОПЛИВО -> s.is(вещь);
         };
      }
   }

   public static void сломал(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player игрок, net.minecraft.core.BlockPos где, net.minecraft.world.level.block.state.BlockState что) {
      if (level instanceof net.minecraft.server.level.ServerLevel мир && что.is(net.minecraft.world.level.block.Blocks.FURNACE)) {
         long сейчас = мир.getGameTime();
         СЛОМАЛ.values().removeIf(с -> сейчас - с.когда() > 200L || сейчас < с.когда());
         СЛОМАЛ.put(где.immutable(), new Печка.Сломал(игрок.getUUID(), сейчас));
      }
   }

   static UUID ктоСломал(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      Печка.Сломал с = СЛОМАЛ.remove(где);
      return с != null && мир.getGameTime() - с.когда() <= 200L && мир.getGameTime() >= с.когда() ? с.кто() : null;
   }

   private record Сломал(UUID кто, long когда) {
   }
}
