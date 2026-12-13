package net.donila.friend.skills;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents.Load;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;

import net.minecraft.core.HolderLookup.Provider;

public final class WorldSkills extends net.donila.friend.port.LegacyState {
   private static final String ИМЯ = "mcfriend_skills";
   private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
   private static final List<String> ИНСТРУМЕНТЫ_НА_СТЕНДЕ = List.of("borya.и1", "borya.и2", "borya.и3", "borya.и4", "borya.и5");
   private static final net.donila.friend.port.LegacyState.Factory<WorldSkills> FACTORY = new net.donila.friend.port.LegacyState.Factory<>(WorldSkills::новая, WorldSkills::load, null);
   private static volatile WorldSkills сейчас = new WorldSkills();
   private static final ThreadLocal<WorldSkills> ACTIVE = new ThreadLocal<>();
   private static final ThreadLocal<WorldSkills> CLIENT = new ThreadLocal<>();
   volatile List<String> открытые = List.of();
   volatile int очкиБоя;
   volatile int уровеньБоя;
   volatile int опытБоя;
   volatile List<Integer> стенкиПоказаны;
   volatile List<String> узлыПоказаны;
   volatile Integer ступеньБояПоказана;
   volatile boolean замокБояСломан;
   volatile long прожито = -1L;
   volatile long часыБыли = -1L;
   volatile int очкиБориВзято;
   volatile int очкиБориПоказано;
   volatile Integer ступеньБориПоказана;
   volatile int gardenXp, herdXp;
   volatile int очкиШахты;
   volatile int уровеньШахты;
   volatile int опытШахты;
   volatile List<Integer> стенкиШахтыПоказаны;
   volatile List<String> узлыШахтыПоказаны;
   volatile Integer ступеньШахтыПоказана;
   volatile boolean киркаШахтыПоказана;
   volatile long вместеВШахте;
   volatile List<String> рудыУчёбы = List.of();
   volatile boolean первыйУголь;
   volatile boolean первоеЖелезо;
   volatile boolean первыйЛазурит;
   volatile List<String> первыеРуды = List.of();
   volatile boolean первоеКопаниеЖдёт;
   volatile long окноШахтыОткрылосьМс;
   volatile boolean вернулсяВИгру;
   volatile long первоеКопаниеЖдётСМс;

   private WorldSkills() {
   }

   private static WorldSkills новая() {
      WorldSkills п = new WorldSkills();
      if (СТЕНД) {
         п.открытые = ИНСТРУМЕНТЫ_НА_СТЕНДЕ;
      }

      return п;
   }

   public static WorldSkills get() {
      WorldSkills current = ACTIVE.get();
      if (current != null) return current;
      WorldSkills client = CLIENT.get();
      return client == null ? сейчас : client;
   }

   static WorldSkills clientState() {
      WorldSkills state = CLIENT.get();
      if (state == null) {
         state = new WorldSkills();
         CLIENT.set(state);
      }
      return state;
   }

   public static Scope forCat(net.donila.friend.entity.BoryaEntity cat) {
      if (cat != null && cat.companionOwner() != null && cat.level() instanceof net.minecraft.server.level.ServerLevel world) {
         return forOwner(world, cat.companionOwner());
      }
      return enter(сейчас);
   }

   static Scope forOwner(net.minecraft.server.level.ServerLevel world, java.util.UUID owner) {
      return enter(world.getServer().overworld().getDataStorage()
         .computeIfAbsent(FACTORY.type("mcfriend_skills_" + owner)));
   }

   private static Scope enter(WorldSkills selected) {
      var before = ACTIVE.get();
      ACTIVE.set(selected);
      return new Scope(before);
   }

   public static final class Scope implements AutoCloseable {
      private final WorldSkills before;
      private Scope(WorldSkills before) { this.before = before; }
      public void close() {
         if (before == null) ACTIVE.remove();
         else ACTIVE.set(before);
      }
   }

   public static void register() {
      ServerLevelEvents.LOAD.register((Load)(сервер, мир) -> {
         if (мир.dimension() == net.minecraft.world.level.Level.OVERWORLD) {
            открыт(мир);
         }
      });
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)сервер -> сейчас = new WorldSkills());
      ServerTickEvents.END_SERVER_TICK.register((EndTick)сервер -> BoryaProgress.тик(сервер.overworld()));
   }

   private static void открыт(net.minecraft.server.level.ServerLevel мир) {
      сейчас = (WorldSkills)мир.getDataStorage().computeIfAbsent(FACTORY.type("mcfriend_skills"));
   }

   void изменено() {
      this.setDirty();
   }

   private static WorldSkills load(net.minecraft.nbt.CompoundTag тег) {
      WorldSkills п = new WorldSkills();
      п.открытые = строки(тег, "открытые");
      п.gardenXp = FarmRules.clampXp(тег.getInt("gardenXp").orElse(0));
      п.herdXp = FarmRules.clampXp(тег.getInt("herdXp").orElse(0));
      п.очкиБоя = тег.getInt("очкиБоя").orElse(0);
      п.уровеньБоя = тег.getInt("уровеньБоя").orElse(0);
      п.опытБоя = тег.getInt("опытБоя").orElse(0);
      п.стенкиПоказаны = тег.contains("стенкиПоказаны") ? числа(тег, "стенкиПоказаны") : null;
      п.узлыПоказаны = тег.contains("узлыПоказаны") ? строки(тег, "узлыПоказаны") : null;
      п.ступеньБояПоказана = тег.contains("ступеньБояПоказана") ? тег.getInt("ступеньБояПоказана").orElse(0) : null;
      п.замокБояСломан = тег.getBoolean("замокБояСломан").orElse(false);
      п.прожито = тег.contains("прожито") ? тег.getLong("прожито").orElse(0L) : -1L;
      п.часыБыли = тег.contains("часыБыли") ? тег.getLong("часыБыли").orElse(0L) : -1L;
      п.очкиБориВзято = тег.getInt("очкиБориВзято").orElse(0);
      п.очкиБориПоказано = тег.getInt("очкиБориПоказано").orElse(0);
      п.ступеньБориПоказана = тег.contains("ступеньБориПоказана") ? тег.getInt("ступеньБориПоказана").orElse(0) : null;
      п.очкиШахты = тег.getInt("очкиШахты").orElse(0);
      п.уровеньШахты = тег.getInt("уровеньШахты").orElse(0);
      п.опытШахты = тег.getInt("опытШахты").orElse(0);
      п.стенкиШахтыПоказаны = тег.contains("стенкиШахтыПоказаны") ? числа(тег, "стенкиШахтыПоказаны") : null;
      п.узлыШахтыПоказаны = тег.contains("узлыШахтыПоказаны") ? строки(тег, "узлыШахтыПоказаны") : null;
      п.ступеньШахтыПоказана = тег.contains("ступеньШахтыПоказана") ? тег.getInt("ступеньШахтыПоказана").orElse(0) : null;
      п.киркаШахтыПоказана = тег.getBoolean("киркаШахтыПоказана").orElse(false);
      п.вместеВШахте = тег.getLong("вместеВШахте").orElse(0L);
      п.рудыУчёбы = тег.contains("рудыУчёбы") ? строки(тег, "рудыУчёбы") : List.of();
      п.первыйУголь = тег.getBoolean("первыйУголь").orElse(false);
      п.первоеЖелезо = тег.getBoolean("первоеЖелезо").orElse(false);
      п.первыйЛазурит = тег.getBoolean("первыйЛазурит").orElse(false);
      п.первыеРуды = тег.contains("первыеРуды") ? строки(тег, "первыеРуды") : List.of();
      п.первоеКопаниеЖдёт = тег.getBoolean("первоеКопаниеЖдёт").orElse(false);
      return п;
   }

   public net.minecraft.nbt.CompoundTag method_75(net.minecraft.nbt.CompoundTag тег) {
      net.minecraft.nbt.ListTag открытые = new net.minecraft.nbt.ListTag();
      this.открытые.forEach(s -> открытые.add(net.minecraft.nbt.StringTag.valueOf(s)));
      тег.put("открытые", открытые);
      тег.putInt("gardenXp", this.gardenXp);
      тег.putInt("herdXp", this.herdXp);
      тег.putInt("очкиБоя", this.очкиБоя);
      тег.putInt("уровеньБоя", this.уровеньБоя);
      тег.putInt("опытБоя", this.опытБоя);
      if (this.стенкиПоказаны != null) {
         net.minecraft.nbt.ListTag стенки = new net.minecraft.nbt.ListTag();
         this.стенкиПоказаны.forEach(i -> стенки.add(net.minecraft.nbt.IntTag.valueOf(i)));
         тег.put("стенкиПоказаны", стенки);
      }

      if (this.узлыПоказаны != null) {
         net.minecraft.nbt.ListTag узлы = new net.minecraft.nbt.ListTag();
         this.узлыПоказаны.forEach(s -> узлы.add(net.minecraft.nbt.StringTag.valueOf(s)));
         тег.put("узлыПоказаны", узлы);
      }

      if (this.ступеньБояПоказана != null) {
         тег.putInt("ступеньБояПоказана", this.ступеньБояПоказана);
      }

      тег.putBoolean("замокБояСломан", this.замокБояСломан);
      тег.putLong("прожито", this.прожито);
      тег.putLong("часыБыли", this.часыБыли);
      тег.putInt("очкиБориВзято", this.очкиБориВзято);
      тег.putInt("очкиБориПоказано", this.очкиБориПоказано);
      if (this.ступеньБориПоказана != null) {
         тег.putInt("ступеньБориПоказана", this.ступеньБориПоказана);
      }

      тег.putInt("очкиШахты", this.очкиШахты);
      тег.putInt("уровеньШахты", this.уровеньШахты);
      тег.putInt("опытШахты", this.опытШахты);
      if (this.стенкиШахтыПоказаны != null) {
         net.minecraft.nbt.ListTag стенки = new net.minecraft.nbt.ListTag();
         this.стенкиШахтыПоказаны.forEach(i -> стенки.add(net.minecraft.nbt.IntTag.valueOf(i)));
         тег.put("стенкиШахтыПоказаны", стенки);
      }

      if (this.узлыШахтыПоказаны != null) {
         net.minecraft.nbt.ListTag узлы = new net.minecraft.nbt.ListTag();
         this.узлыШахтыПоказаны.forEach(s -> узлы.add(net.minecraft.nbt.StringTag.valueOf(s)));
         тег.put("узлыШахтыПоказаны", узлы);
      }

      if (this.ступеньШахтыПоказана != null) {
         тег.putInt("ступеньШахтыПоказана", this.ступеньШахтыПоказана);
      }

      тег.putBoolean("киркаШахтыПоказана", this.киркаШахтыПоказана);
      тег.putLong("вместеВШахте", this.вместеВШахте);
      net.minecraft.nbt.ListTag руды = new net.minecraft.nbt.ListTag();
      this.рудыУчёбы.forEach(s -> руды.add(net.minecraft.nbt.StringTag.valueOf(s)));
      тег.put("рудыУчёбы", руды);
      тег.putBoolean("первыйУголь", this.первыйУголь);
      тег.putBoolean("первоеЖелезо", this.первоеЖелезо);
      тег.putBoolean("первыйЛазурит", this.первыйЛазурит);
      net.minecraft.nbt.ListTag первые = new net.minecraft.nbt.ListTag();
      this.первыеРуды.forEach(s -> первые.add(net.minecraft.nbt.StringTag.valueOf(s)));
      тег.put("первыеРуды", первые);
      тег.putBoolean("первоеКопаниеЖдёт", this.первоеКопаниеЖдёт);
      return тег;
   }

   private static List<String> строки(net.minecraft.nbt.CompoundTag тег, String ключ) {
      List<String> с = new ArrayList<>();
      net.minecraft.nbt.ListTag список = тег.getListOrEmpty(ключ);

      for (int i = 0; i < список.size(); i++) {
         с.add(список.getString(i).orElse(""));
      }

      return List.copyOf(с);
   }

   private static List<Integer> числа(net.minecraft.nbt.CompoundTag тег, String ключ) {
      List<Integer> с = new ArrayList<>();
      net.minecraft.nbt.ListTag список = тег.getListOrEmpty(ключ);

      for (int i = 0; i < список.size(); i++) {
         с.add(список.getInt(i).orElse(0));
      }

      return List.copyOf(с);
   }
}
