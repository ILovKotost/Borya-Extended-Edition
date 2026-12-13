package net.donila.friend.wood;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents.Load;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.registries.BuiltInRegistries;

import net.minecraft.core.HolderLookup.Provider;

public final class Chops {
   static final int ПОМНИТ = 5;
   public static final long ПЕРЕРЫВ = 600L;
   private static volatile Chops.Помнит сейчас = new Chops.Помнит();

   private Chops() {
   }

   public static void register() {
      ServerLevelEvents.LOAD.register((Load)(сервер, мир) -> {
         if (мир.dimension() == net.minecraft.world.level.Level.OVERWORLD) {
            сейчас = Chops.Помнит.of(мир);
         }
      });
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)сервер -> сейчас = new Chops.Помнит());
      PlayerBlockBreakEvents.AFTER
         .register(
            (After)(мир, игрок, где, что, блок) -> {
               if (игрок instanceof net.minecraft.server.level.ServerPlayer кто && мир instanceof net.minecraft.server.level.ServerLevel сервер && Trees.бревно(что)) {
                  if (листваРядом(сервер, где)) {
                     Chops.Помнит.of(сервер)
                        .рубка(
                           кто.getUUID(), new Chops.Рубка(сервер.getGameTime(), где.immutable(), что.getBlock(), Axes.ступень(кто.getMainHandItem()))
                        );
                  }
               }
            }
         );
   }

   static boolean листваРядом(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(где.offset(-2, -1, -2), где.offset(2, 3, 2))) {
         if (Trees.живаяЛиства(мир.getBlockState(p))) {
            return true;
         }
      }

      return false;
   }

   public static Set<net.minecraft.world.level.block.Block> породы(net.minecraft.server.level.ServerLevel мир, UUID кто) {
      Set<net.minecraft.world.level.block.Block> породы = new LinkedHashSet<>(Chops.Помнит.of(мир).породы(кто));
      if (кто != null && мир.getPlayerByUUID(кто) instanceof net.minecraft.server.level.ServerPlayer игрок) {
         for (net.minecraft.world.item.ItemStack s : игрок.getInventory().getNonEquipmentItems()) {
            if (s.is(net.minecraft.tags.ItemTags.LOGS) && s.getItem() instanceof net.minecraft.world.item.BlockItem б) {
               породы.add(б.getBlock());
            }
         }
      }

      return породы;
   }

   public static long серия(UUID кто) {
      return сейчас.серия(кто);
   }

   public static void забыть(UUID кто) {
      сейчас.забыть(кто);
   }

   public static void рубил(net.minecraft.server.level.ServerPlayer кто, net.minecraft.core.BlockPos где, net.minecraft.world.level.block.Block порода, int топор) {
      Chops.Помнит.of(кто.level()).рубка(кто.getUUID(), new Chops.Рубка(кто.level().getGameTime(), где.immutable(), порода, топор));
   }

   public static Chops.Рубка последняя(UUID кто) {
      return сейчас.последняя(кто);
   }

   public static final class Помнит extends net.donila.friend.port.LegacyState {
      static final net.donila.friend.port.LegacyState.Factory<Chops.Помнит> FACTORY = new net.donila.friend.port.LegacyState.Factory<>(Chops.Помнит::new, Chops.Помнит::load, null);
      static final String ИМЯ = "mcfriend_chops";
      private final Map<UUID, Deque<net.minecraft.resources.Identifier>> породы = new HashMap<>();
      private final Map<UUID, Deque<Chops.Рубка>> рубки = new HashMap<>();
      private final Map<UUID, Long> серии = new HashMap<>();
      static final String РУБКИ = "рубки";
      static final String СЕРИИ = "серии";

      public static Chops.Помнит of(net.minecraft.server.level.ServerLevel мир) {
         return (Chops.Помнит)мир.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY.type("mcfriend_chops"));
      }

      void рубка(UUID кто, Chops.Рубка р) {
         Deque<Chops.Рубка> мои = this.рубки.computeIfAbsent(кто, к -> new ArrayDeque<>());
         if (мои.isEmpty() || р.когда() - мои.peekFirst().когда() > 600L) {
            this.серии.put(кто, р.когда());
         }

         мои.addFirst(р);

         while (мои.size() > 40) {
            мои.removeLast();
         }

         this.срубил(кто, р.порода());
         this.setDirty();
      }

      Chops.Рубка последняя(UUID кто) {
         Deque<Chops.Рубка> мои = this.рубки.get(кто);
         return мои != null && !мои.isEmpty() ? мои.peekFirst() : null;
      }

      long серия(UUID кто) {
         return this.серии.getOrDefault(кто, -1L);
      }

      void забыть(UUID кто) {
         boolean было = this.рубки.remove(кто) != null;
         было |= this.серии.remove(кто) != null;
         if (было) {
            this.setDirty();
         }
      }

      void срубил(UUID кто, net.minecraft.world.level.block.Block порода) {
         net.minecraft.resources.Identifier имя = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(порода);
         Deque<net.minecraft.resources.Identifier> мои = this.породы.computeIfAbsent(кто, к -> new ArrayDeque<>());
         if (!имя.equals(мои.peekFirst())) {
            мои.remove(имя);
            мои.addFirst(имя);

            while (мои.size() > 5) {
               мои.removeLast();
            }

            this.setDirty();
         }
      }

      public List<net.minecraft.world.level.block.Block> породы(UUID кто) {
         List<net.minecraft.world.level.block.Block> всё = new ArrayList<>();

         for (net.minecraft.resources.Identifier имя : this.породы.getOrDefault(кто, new ArrayDeque<>())) {
            net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOptional(имя).ifPresent(всё::add);
         }

         return всё;
      }

      public net.minecraft.nbt.CompoundTag method_75(net.minecraft.nbt.CompoundTag tag) {
         for (Entry<UUID, Deque<net.minecraft.resources.Identifier>> е : this.породы.entrySet()) {
            net.minecraft.nbt.ListTag список = new net.minecraft.nbt.ListTag();

            for (net.minecraft.resources.Identifier имя : е.getValue()) {
               список.add(net.minecraft.nbt.StringTag.valueOf(имя.toString()));
            }

            tag.put(е.getKey().toString(), список);
         }

         net.minecraft.nbt.CompoundTag рубки = new net.minecraft.nbt.CompoundTag();

         for (Entry<UUID, Deque<Chops.Рубка>> е : this.рубки.entrySet()) {
            net.minecraft.nbt.ListTag список = new net.minecraft.nbt.ListTag();

            for (Chops.Рубка р : е.getValue()) {
               net.minecraft.nbt.CompoundTag одна = new net.minecraft.nbt.CompoundTag();
               одна.putLong("когда", р.когда());
               одна.putLong("где", р.где().asLong());
               одна.putString("порода", net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(р.порода()).toString());
               одна.putInt("топор", р.топор());
               список.add(одна);
            }

            рубки.put(е.getKey().toString(), список);
         }

         tag.put("рубки", рубки);
         net.minecraft.nbt.CompoundTag серии = new net.minecraft.nbt.CompoundTag();
         this.серии.forEach((кто, с) -> серии.putLong(кто.toString(), с));
         tag.put("серии", серии);
         return tag;
      }

      public static Chops.Помнит load(net.minecraft.nbt.CompoundTag tag) {
         Chops.Помнит п = new Chops.Помнит();
         net.minecraft.nbt.CompoundTag рубки = tag.getCompoundOrEmpty("рубки");

         for (String кто : рубки.keySet()) {
            try {
               Deque<Chops.Рубка> мои = new ArrayDeque<>();

               for (net.minecraft.nbt.Tag т : рубки.getListOrEmpty(кто)) {
                  net.minecraft.nbt.CompoundTag одна = (net.minecraft.nbt.CompoundTag)т;
                  net.minecraft.resources.Identifier имя = net.minecraft.resources.Identifier.tryParse(одна.getString("порода").orElse(""));
                  net.minecraft.world.level.block.Block порода = имя == null ? null : (net.minecraft.world.level.block.Block)net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOptional(имя).orElse(null);
                  if (порода != null) {
                     мои.addLast(
                        new Chops.Рубка(одна.getLong("когда").orElse(0L), net.minecraft.core.BlockPos.of(одна.getLong("где").orElse(0L)), порода, одна.getInt("топор").orElse(0))
                     );
                  }
               }

               п.рубки.put(UUID.fromString(кто), мои);
            } catch (IllegalArgumentException var14) {
            }
         }

         net.minecraft.nbt.CompoundTag серии = tag.getCompoundOrEmpty("серии");

         for (String кто : серии.keySet()) {
            try {
               п.серии.put(UUID.fromString(кто), серии.getLong(кто).orElse(0L));
            } catch (IllegalArgumentException var12) {
            }
         }

         for (String кто : tag.keySet()) {
            try {
               Deque<net.minecraft.resources.Identifier> мои = new ArrayDeque<>();

               for (net.minecraft.nbt.Tag тx : tag.getListOrEmpty(кто)) {
                  net.minecraft.resources.Identifier имя = net.minecraft.resources.Identifier.tryParse(тx.asString().orElse(""));
                  if (имя != null) {
                     мои.addLast(имя);
                  }
               }

               п.породы.put(UUID.fromString(кто), мои);
            } catch (IllegalArgumentException var13) {
            }
         }

         return п;
      }
   }

   public record Рубка(long когда, net.minecraft.core.BlockPos где, net.minecraft.world.level.block.Block порода, int топор) {
   }
}
